package de.svws_nrw.db.login;

/**
 * Der aktuelle Stand eines Benutzers in der Datenbank, gegen den ein Eintrag des Anmelde-Caches geprüft wird.
 *
 * @param username       der kanonische Benutzername
 * @param passwordHash   der Passwort-Hash oder null, falls kein Kennwort gesetzt ist
 * @param idLehrer       die ID des zugeordneten Lehrers oder null, falls der Benutzer kein Lehrer-Benutzer ist
 * @param permissions    die Berechtigungen des Benutzers (Admin-Eigenschaft und Kompetenzen)
 */
public record UserState(String username, String passwordHash, Long idLehrer, UserPermissions permissions) {

	/**
	 * Liefert eine Textdarstellung ohne Passwort-Hash, damit dieser nicht in Logs gelangt.
	 *
	 * @return die Textdarstellung
	 */
	@Override
	public String toString() {
		return "UserState[username=" + username + ", idLehrer=" + idLehrer + ", permissions=" + permissions + "]";
	}

}
