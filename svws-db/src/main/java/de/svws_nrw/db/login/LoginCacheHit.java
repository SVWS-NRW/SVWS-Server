package de.svws_nrw.db.login;

import de.svws_nrw.base.crypto.AESCBC;

/**
 * Das Ergebnis eines Treffers im Anmelde-Cache: die Daten, mit denen der Benutzer ohne erneute Prüfung
 * des Kennworts angemeldet werden kann.
 *
 * @param idUser     die ID des Benutzers
 * @param username   der kanonische Benutzername aus der Datenbank
 * @param idLehrer   die aktuelle ID des zugeordneten Lehrers oder null
 * @param istAdmin   gibt an, ob der Benutzer aktuell administrative Rechte hat
 * @param aes        der AES-Schlüssel des Benutzers (kann null sein)
 */
public record LoginCacheHit(long idUser, String username, Long idLehrer, boolean istAdmin, AESCBC aes) {

	/**
	 * Liefert eine Textdarstellung ohne AES-Schlüssel, damit dieser nicht in Logs gelangt.
	 *
	 * @return die Textdarstellung
	 */
	@Override
	public String toString() {
		return "LoginCacheHit[idUser=" + idUser + ", username=" + username + ", idLehrer=" + idLehrer + ", istAdmin=" + istAdmin + "]";
	}

}
