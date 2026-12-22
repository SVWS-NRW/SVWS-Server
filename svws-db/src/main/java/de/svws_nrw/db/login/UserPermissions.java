package de.svws_nrw.db.login;

import java.util.Set;

/**
 * Die Berechtigungen eines Benutzers, wie sie bei der Anmeldung aus der Datenbank gelesen werden.
 *
 * @param istAdmin         gibt an, ob der Benutzer administrative Rechte hat
 * @param idsKompetenzen   die IDs der Kompetenzen, die dem Benutzer direkt oder über Benutzergruppen zugeordnet sind
 */
public record UserPermissions(boolean istAdmin, Set<Long> idsKompetenzen) {

	/** Keine Berechtigungen: kein Admin und keine Kompetenzen */
	public static final UserPermissions NONE = new UserPermissions(false, Set.of());

}
