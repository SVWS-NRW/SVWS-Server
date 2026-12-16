package de.svws_nrw.db.login;

import de.svws_nrw.base.crypto.AESCBC;

/**
 * Ein Eintrag im Anmelde-Cache: das Ergebnis einer erfolgreichen Anmeldung, das unabhängig vom Kennwort
 * wiederverwendet werden kann. Das Kennwort selbst wird nicht gespeichert.
 * <p>
 * Sicherheit: Der Eintrag enthält den benutzerspezifischen AES-Schlüssel und liegt damit bis zum Ablauf
 * (30 Minuten ohne Zugriff, spätestens 16 Stunden, siehe {@link LoginCache#POLICY}) im Speicher. Derzeit
 * schützt der Schlüssel ausschließlich das SMTP-Kennwort des Benutzers. Wird er künftig für weitere
 * benutzerbezogene Geheimnisse verwendet, wächst die Reichweite eines kompromittierten Speichers mit; das ist
 * dann bei der Laufzeit der Einträge zu berücksichtigen.
 *
 * @param idUser         die ID des Benutzers
 * @param username       der kanonische Benutzername aus der Datenbank zum Zeitpunkt der Anmeldung
 * @param aes            der aus Benutzername und Kennwort abgeleitete AES-Schlüssel des Benutzers (kann null sein)
 * @param passwordHash   der Passwort-Hash aus der Datenbank zum Zeitpunkt der Anmeldung (null, falls kein Kennwort gesetzt ist)
 */
public record LoginCacheEntry(long idUser, String username, AESCBC aes, String passwordHash) {

	/**
	 * Liefert eine Textdarstellung ohne Passwort-Hash und AES-Schlüssel, damit diese nicht in Logs gelangen.
	 *
	 * @return die Textdarstellung
	 */
	@Override
	public String toString() {
		return "LoginCacheEntry[idUser=" + idUser + ", username=" + username + "]";
	}

}
