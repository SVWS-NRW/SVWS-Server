package de.svws_nrw.db.login;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.session.Session;
import de.svws_nrw.db.session.SessionPolicy;
import de.svws_nrw.db.session.SessionStore;

/**
 * Der Anmelde-Cache speichert das Ergebnis erfolgreicher Anmeldungen, damit bei Folge-Requests mit denselben
 * Zugangsdaten die aufwendige Prüfung des Kennworts (BCrypt) und die Ableitung des AES-Schlüssels entfallen.
 * Ein Eintrag wird über einen HMAC der Zugangsdaten gefunden ({@link CredentialKeyGenerator}) und bei jedem Treffer
 * gegen den aktuellen Stand des Benutzers in der Datenbank geprüft: Fehlt der Benutzer oder haben sich sein
 * Name oder sein Passwort-Hash geändert, so wird der Eintrag verworfen. Dadurch wirken auch Änderungen, die nicht
 * über den SVWS-Server erfolgen, sofort.
 */
public final class LoginCache {

	/** Die Zeitspanne ohne Zugriff, nach der ein Eintrag verworfen wird */
	private static final Duration IDLE_TIMEOUT = Duration.ofMinutes(30);

	/** Die maximale Lebensdauer eines Eintrags ab der Anmeldung (ein langer Arbeitstag) */
	private static final Duration ABSOLUTE_TIMEOUT = Duration.ofHours(16);

	/** Die Ablaufregeln für die Einträge */
	public static final SessionPolicy POLICY = new SessionPolicy(IDLE_TIMEOUT, ABSOLUTE_TIMEOUT);

	/** Der Speicher der Einträge */
	private final SessionStore<LoginCacheEntry> store;

	/** Die Berechnung der Schlüssel aus den Zugangsdaten */
	private final CredentialKeyGenerator credentialKeyGenerator;

	/** Die Quelle für den aktuellen Stand der Benutzer */
	private final UserStateSource source;


	/**
	 * Erzeugt einen neuen Anmelde-Cache.
	 *
	 * @param store                    der Speicher der Einträge
	 * @param credentialKeyGenerator   die Berechnung der Schlüssel aus den Zugangsdaten
	 * @param source                   die Quelle für den aktuellen Stand der Benutzer
	 */
	public LoginCache(final SessionStore<LoginCacheEntry> store, final CredentialKeyGenerator credentialKeyGenerator,
			final UserStateSource source) {
		this.store = Objects.requireNonNull(store);
		this.credentialKeyGenerator = Objects.requireNonNull(credentialKeyGenerator);
		this.source = Objects.requireNonNull(source);
	}


	/**
	 * Prüft, ob für die Zugangsdaten im Schema ein gültiger Eintrag vorliegt. Bei einem Eintrag wird der aktuelle
	 * Stand des Benutzers aus der Datenbank geladen. Weichen Name oder Passwort-Hash ab oder existiert der Benutzer
	 * nicht mehr, so wird der Eintrag entfernt.
	 *
	 * @param config        die Datenbank-Konfiguration des Schemas
	 * @param credentials   die Bytes der Zugangsdaten des Requests
	 *
	 * @return der Treffer oder ein leeres Optional
	 *
	 * @throws DBException   falls der Stand des Benutzers nicht geladen werden kann; der Eintrag bleibt dann erhalten
	 */
	public Optional<LoginCacheHit> check(final DBConfig config, final byte[] credentials) throws DBException {
		final String scope = (config == null) ? null : config.getDBSchema();
		final String schluessel = credentialKeyGenerator.compute(credentials);
		if ((scope == null) || (schluessel == null)) {
			return Optional.empty();
		}
		final Optional<Session<LoginCacheEntry>> session = store.byCredentialKey(scope, schluessel);
		if (session.isEmpty()) {
			return Optional.empty();
		}
		final LoginCacheEntry entry = session.get().payload();
		final Optional<UserState> stand = source.load(config, entry.idUser()).filter(current -> isEntryCurrent(entry, current));
		if (stand.isEmpty()) {
			store.evict(scope, session.get().id());
			return Optional.empty();
		}
		return Optional.of(new LoginCacheHit(entry.idUser(), stand.get().username(), stand.get().idLehrer(), stand.get().permissions(), entry.aes()));
	}


	/**
	 * Prüft, ob der Eintrag noch zum aktuellen Stand des Benutzers in der Datenbank passt: Name und Passwort-Hash
	 * sind seit der Anmeldung unverändert. Existiert der Benutzer nicht mehr, so liegt kein Stand vor und der
	 * Eintrag ist ebenfalls ungültig.
	 *
	 * @param entry   der Eintrag aus dem Cache
	 * @param state   der aktuelle Stand des Benutzers in der Datenbank
	 *
	 * @return true, wenn der Eintrag noch gültig ist
	 */
	private static boolean isEntryCurrent(final LoginCacheEntry entry, final UserState state) {
		return entry.username().equals(state.username()) && Objects.equals(entry.passwordHash(), state.passwordHash());
	}


	/**
	 * Trägt das Ergebnis einer erfolgreichen Anmeldung ein. Ein vorhandener Eintrag mit denselben Zugangsdaten wird
	 * dabei ersetzt. Einträge desselben Benutzers mit anderen Zugangsdaten bleiben bestehen, bis sie ablaufen oder bei
	 * einem Treffer an der Prüfung gegen die Datenbank scheitern. Ohne Zugangsdaten wird nichts eingetragen.
	 *
	 * @param config        die Datenbank-Konfiguration des Schemas
	 * @param credentials   die Bytes der Zugangsdaten des Requests
	 * @param entry         das Ergebnis der Anmeldung
	 */
	public void put(final DBConfig config, final byte[] credentials, final LoginCacheEntry entry) {
		final String scope = (config == null) ? null : config.getDBSchema();
		final String schluessel = credentialKeyGenerator.compute(credentials);
		if ((scope == null) || (schluessel == null) || (entry == null)) {
			return;
		}
		store.putForCredentialKey(scope, String.valueOf(entry.idUser()), schluessel, entry);
	}


	/**
	 * Entfernt alle abgelaufenen Einträge.
	 *
	 * @return die Anzahl der entfernten Einträge
	 */
	public int evictExpired() {
		return store.evictExpired();
	}

}
