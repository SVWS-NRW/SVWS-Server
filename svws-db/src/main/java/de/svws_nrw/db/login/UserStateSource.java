package de.svws_nrw.db.login;

import java.util.Optional;

import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBException;

/**
 * Liefert den aktuellen Stand eines Benutzers aus der Datenbank, gegen den ein Eintrag des Anmelde-Caches
 * bei jedem Treffer geprüft wird.
 */
@FunctionalInterface
public interface UserStateSource {

	/**
	 * Lädt den aktuellen Stand des Benutzers.
	 *
	 * @param config   die Datenbank-Konfiguration des Schemas
	 * @param idUser   die ID des Benutzers
	 *
	 * @return der Stand oder ein leeres Optional, falls der Benutzer nicht (mehr) existiert
	 *
	 * @throws DBException   falls beim Zugriff auf die Datenbank ein Fehler auftritt
	 */
	Optional<UserState> load(DBConfig config, long idUser) throws DBException;

}
