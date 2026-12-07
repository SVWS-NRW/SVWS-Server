package de.svws_nrw.db.session;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Ein Speicher für Sessions. Sessions sind einem Scope zugeordnet und werden dort
 * über ihre Id gefunden. Zusätzlich kann eine Session über einen Zugangsschlüssel gefunden
 * werden, wobei ein Zugangsschlüssel im Scope höchstens zu einer Session gehört.
 * <p>
 * Derzeit wird der Speicher nur vom Anmelde-Cache ({@code de.svws_nrw.db.login.LoginCache}) genutzt, der
 * Ergebnisse von Anmeldungen zwischenspeichert. Er verwendet ausschließlich die Suche über den Zugangsschlüssel,
 * das Anlegen unter einem Zugangsschlüssel, das gezielte Entfernen sowie das Entfernen abgelaufener Sessions.
 * Die übrigen Operationen (Sessions mit zufälliger Id, Entfernen nach Filter oder Scope) sind für spätere
 * echte Sitzungen (z. B. mit Login, Logout und Token) vorgesehen und bisher nur durch Tests abgesichert.
 * Stellen echte Sitzungen andere Anforderungen, so ist dieser Teil der Schnittstelle dann anzupassen.
 *
 * @param <P>   der Typ des Payloads der Sessions
 */
public interface SessionStore<P> {

	/**
	 * Sucht eine Session anhand ihrer Id. Abgelaufene Sessions werden dabei entfernt.
	 * Bei einem Treffer wird der Zeitpunkt des letzten Zugriffs aktualisiert.
	 * <p>
	 * Vorgesehen für spätere echte Sitzungen, vom Anmelde-Cache nicht genutzt.
	 *
	 * @param scope   der Scope
	 * @param id      die Id der Session
	 *
	 * @return die Session (mit aktualisiertem Zugriffszeitpunkt) oder ein leeres Optional
	 */
	Optional<Session<P>> byId(String scope, SessionId id);

	/**
	 * Sucht eine Session anhand ihres Zugangsschlüssels. Abgelaufene Sessions werden dabei entfernt.
	 * Bei einem Treffer wird der Zeitpunkt des letzten Zugriffs aktualisiert.
	 *
	 * @param scope           der Scope
	 * @param credentialKey   der Zugangsschlüssel
	 *
	 * @return die Session (mit aktualisiertem Zugriffszeitpunkt) oder ein leeres Optional
	 */
	Optional<Session<P>> byCredentialKey(String scope, String credentialKey);

	/**
	 * Legt eine neue Session mit einer neuen, zufälligen Id und ohne Zugangsschlüssel an.
	 * <p>
	 * Vorgesehen für spätere echte Sitzungen, vom Anmelde-Cache nicht genutzt.
	 *
	 * @param scope     der Scope
	 * @param subject   das Subject
	 * @param payload   das Payload der Session
	 *
	 * @return die neue Session
	 */
	Session<P> create(String scope, String subject, P payload);

	/**
	 * Legt unter dem Zugangsschlüssel eine neue Session mit einer neuen, zufälligen Id an. Eine Session, die
	 * bisher unter diesem Zugangsschlüssel abgelegt war, wird dabei entfernt.
	 *
	 * @param scope           der Scope
	 * @param subject         das Subject
	 * @param credentialKey   der Zugangsschlüssel
	 * @param payload         das Payload der Session
	 *
	 * @return die neue Session
	 */
	Session<P> putForCredentialKey(String scope, String subject, String credentialKey, P payload);

	/**
	 * Entfernt die Session mit der angegebenen Id, falls sie existiert.
	 *
	 * @param scope   der Scope
	 * @param id      die Id der Session
	 */
	void evict(String scope, SessionId id);

	/**
	 * Entfernt alle Sessions des Scopes, die dem Filter entsprechen.
	 * <p>
	 * Vorgesehen für spätere echte Sitzungen, vom Anmelde-Cache nicht genutzt.
	 *
	 * @param scope    der Scope
	 * @param filter   der Filter
	 *
	 * @return die Anzahl der entfernten Sessions
	 */
	int evictWhere(String scope, Predicate<Session<P>> filter);

	/**
	 * Entfernt alle Sessions des Scopes.
	 * <p>
	 * Vorgesehen für spätere echte Sitzungen, vom Anmelde-Cache nicht genutzt.
	 *
	 * @param scope   der Scope
	 *
	 * @return die Anzahl der entfernten Sessions
	 */
	int evictScope(String scope);

	/**
	 * Entfernt alle abgelaufenen Sessions.
	 *
	 * @return die Anzahl der entfernten Sessions
	 */
	int evictExpired();

	/**
	 * Liefert die Anzahl der gespeicherten Sessions (inklusive noch nicht entfernter, abgelaufener).
	 *
	 * @return die Anzahl
	 */
	int size();

}
