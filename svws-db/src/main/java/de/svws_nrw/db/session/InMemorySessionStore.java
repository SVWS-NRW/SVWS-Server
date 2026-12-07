package de.svws_nrw.db.session;

import java.time.Clock;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Ein {@link SessionStore} im Hauptspeicher. Es werden keine Threads gestartet; abgelaufene Sessions
 * werden beim Zugriff oder durch einen expliziten Aufruf von {@link #evictExpired()} entfernt.
 * Alle verändernden Operationen laufen unter einem gemeinsamen Lock, damit Session-Map und
 * der Index der Zugangsschlüssel konsistent bleiben.
 *
 * @param <P>   der Typ des Payloads der Sessions
 */
public final class InMemorySessionStore<P> implements SessionStore<P> {

	/**
	 * Der Schlüssel des Index auf Scope und Zugangsschlüssel
	 *
	 * @param scope           der Scope
	 * @param credentialKey   der Zugangsschlüssel
	 */
	private record IndexKey(String scope, String credentialKey) {
	}

	/** Die Ablaufregeln */
	private final SessionPolicy policy;

	/** Die Uhr zur Bestimmung der aktuellen Zeit */
	private final Clock clock;

	/** Die Sessions nach Id */
	private final Map<SessionId, Session<P>> sessions = new ConcurrentHashMap<>();

	/** Der Index von Scope und Zugangsschlüssel auf die Session-Id */
	private final Map<IndexKey, SessionId> credentialKeyIndex = new ConcurrentHashMap<>();

	/** Das Lock für alle zusammengesetzten Operationen auf Map und Index */
	private final Object lock = new Object();

	/**
	 * Erzeugt einen neuen Store.
	 *
	 * @param policy   die Ablaufregeln
	 * @param clock    die Uhr zur Bestimmung der aktuellen Zeit
	 */
	public InMemorySessionStore(final SessionPolicy policy, final Clock clock) {
		this.policy = Objects.requireNonNull(policy);
		this.clock = Objects.requireNonNull(clock);
	}

	/**
	 * Prüft, ob eine Session abgelaufen ist (Idle-Timeout oder absolutes Limit erreicht).
	 *
	 * @param session   die Session
	 * @param now       der aktuelle Zeitpunkt
	 *
	 * @return true, falls die Session abgelaufen ist
	 */
	private boolean isExpired(final Session<P> session, final Instant now) {
		return !now.isBefore(session.lastAccessAt().plus(policy.idleTimeout())) || !now.isBefore(session.absoluteExpiresAt());
	}

	/**
	 * Entfernt die Session samt ihrem Eintrag im Index der Zugangsschlüssel. Der Aufrufer muss das Lock halten.
	 *
	 * @param session   die zu entfernende Session
	 */
	private void removeSession(final Session<P> session) {
		sessions.remove(session.id());
		if (session.credentialKey() != null) {
			credentialKeyIndex.remove(new IndexKey(session.scope(), session.credentialKey()), session.id());
		}
	}

	/**
	 * Liefert die nicht abgelaufene Session mit aktualisiertem Zugriffszeitpunkt. Eine abgelaufene Session wird
	 * entfernt. Der Aufrufer muss das Lock halten.
	 *
	 * @param scope   der Scope
	 * @param id      die Id der Session
	 *
	 * @return die Session oder ein leeres Optional
	 */
	private Optional<Session<P>> touch(final String scope, final SessionId id) {
		final Session<P> session = (id == null) ? null : sessions.get(id);
		if ((session == null) || !session.scope().equals(scope)) {
			return Optional.empty();
		}
		final Instant now = clock.instant();
		if (isExpired(session, now)) {
			removeSession(session);
			return Optional.empty();
		}
		final Session<P> touched = new Session<>(session.id(), session.scope(), session.subject(), session.credentialKey(), session.payload(),
				session.createdAt(), now, session.absoluteExpiresAt());
		sessions.put(touched.id(), touched);
		return Optional.of(touched);
	}

	/**
	 * Legt eine neue Session an. Der Aufrufer muss das Lock halten.
	 *
	 * @param scope           der Scope
	 * @param subject         das Subject
	 * @param credentialKey   der Zugangsschlüssel oder null
	 * @param payload         das Payload der Session
	 *
	 * @return die neue Session
	 */
	private Session<P> add(final String scope, final String subject, final String credentialKey, final P payload) {
		final Instant now = clock.instant();
		final Session<P> session = new Session<>(SessionId.generate(), scope, subject, credentialKey, payload, now, now,
				now.plus(policy.absoluteTimeout()));
		sessions.put(session.id(), session);
		if (credentialKey != null) {
			credentialKeyIndex.put(new IndexKey(scope, credentialKey), session.id());
		}
		return session;
	}

	@Override
	public Optional<Session<P>> byId(final String scope, final SessionId id) {
		synchronized (lock) {
			return touch(scope, id);
		}
	}

	@Override
	public Optional<Session<P>> byCredentialKey(final String scope, final String credentialKey) {
		if ((scope == null) || (credentialKey == null)) {
			return Optional.empty();
		}
		synchronized (lock) {
			return touch(scope, credentialKeyIndex.get(new IndexKey(scope, credentialKey)));
		}
	}

	@Override
	public Session<P> create(final String scope, final String subject, final P payload) {
		Objects.requireNonNull(scope);
		Objects.requireNonNull(subject);
		synchronized (lock) {
			return add(scope, subject, null, payload);
		}
	}

	@Override
	public Session<P> putForCredentialKey(final String scope, final String subject, final String credentialKey, final P payload) {
		Objects.requireNonNull(scope);
		Objects.requireNonNull(subject);
		Objects.requireNonNull(credentialKey);
		synchronized (lock) {
			final SessionId bisherige = credentialKeyIndex.remove(new IndexKey(scope, credentialKey));
			if (bisherige != null) {
				sessions.remove(bisherige);
			}
			return add(scope, subject, credentialKey, payload);
		}
	}

	@Override
	public void evict(final String scope, final SessionId id) {
		synchronized (lock) {
			final Session<P> session = (id == null) ? null : sessions.get(id);
			if ((session != null) && session.scope().equals(scope)) {
				removeSession(session);
			}
		}
	}

	@Override
	public int evictWhere(final String scope, final Predicate<Session<P>> filter) {
		synchronized (lock) {
			int anzahl = 0;
			final Iterator<Session<P>> it = sessions.values().iterator();
			while (it.hasNext()) {
				final Session<P> session = it.next();
				if (session.scope().equals(scope) && filter.test(session)) {
					removeSession(session);
					anzahl++;
				}
			}
			return anzahl;
		}
	}

	@Override
	public int evictScope(final String scope) {
		return evictWhere(scope, s -> true);
	}

	@Override
	public int evictExpired() {
		synchronized (lock) {
			final Instant now = clock.instant();
			int anzahl = 0;
			final Iterator<Session<P>> it = sessions.values().iterator();
			while (it.hasNext()) {
				final Session<P> session = it.next();
				if (isExpired(session, now)) {
					removeSession(session);
					anzahl++;
				}
			}
			return anzahl;
		}
	}

	@Override
	public int size() {
		return sessions.size();
	}

	/**
	 * Liefert die Anzahl der Einträge im Index der Zugangsschlüssel. Nur für Tests gedacht.
	 *
	 * @return die Anzahl
	 */
	int credentialKeyCount() {
		return credentialKeyIndex.size();
	}

}
