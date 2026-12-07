package de.svws_nrw.db.session;

import java.time.Instant;

/**
 * Eine Session mit einem fachlichen Payload. Das Objekt ist unveränderlich; Änderungen
 * (z.B. Zugriffszeit oder Payload) werden vom {@link SessionStore} durch Ersetzen
 * mit einer neuen Instanz umgesetzt.
 *
 * @param <P>                 der Typ des Payloads
 * @param id                  die Id der Session
 * @param scope               der Geltungsbereich der Session (z.B. das Schema)
 * @param subject             der Benutzer, dem die Session gehört
 * @param credentialKey       der Schlüssel, unter dem die Session zusätzlich zu ihrer Id gefunden wird (z.B. ein HMAC
 *                             der Zugangsdaten), oder null
 * @param payload             die fachlichen Daten der Session
 * @param createdAt           der Zeitpunkt der Anlage
 * @param lastAccessAt        der Zeitpunkt des letzten Zugriffs
 * @param absoluteExpiresAt   der Zeitpunkt, zu dem die Session spätestens abläuft
 */
public record Session<P>(SessionId id, String scope, String subject, String credentialKey, P payload, Instant createdAt, Instant lastAccessAt, Instant absoluteExpiresAt) {

}
