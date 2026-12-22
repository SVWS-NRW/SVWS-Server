package de.svws_nrw.data.benutzer;

import java.util.Optional;

import de.svws_nrw.core.types.benutzer.BenutzerTyp;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.dto.current.views.benutzer.DTOViewBenutzerAnmeldung;
import de.svws_nrw.db.login.UserState;
import de.svws_nrw.db.login.UserStateSource;
import jakarta.persistence.PersistenceException;

/**
 * Die {@link UserStateSource}, die den Stand eines Benutzers aus der Datenbank des Schemas liest.
 * Der Zugriff erfolgt mit den Datenbank-Zugangsdaten des Servers.
 */
public final class DbUserStateSource implements UserStateSource {

	@Override
	public Optional<UserState> load(final DBConfig config, final long idUser) throws DBException {
		try (DBEntityManager conn = Benutzer.create(config).getEntityManager()) {
			return load(conn, idUser);
		} catch (final PersistenceException e) {
			throw new DBException("Fehler beim Lesen der Benutzertabelle: " + e.getMessage(), e);
		}
	}


	/**
	 * Lädt den Stand des Benutzers über die übergebene Datenbankverbindung.
	 *
	 * @param conn     die Datenbankverbindung
	 * @param idUser   die ID des Benutzers
	 *
	 * @return der Stand oder ein leeres Optional, falls der Benutzer nicht existiert
	 */
	static Optional<UserState> load(final DBEntityManager conn, final long idUser) {
		final DTOViewBenutzerAnmeldung dbBenutzer = conn.queryByKey(DTOViewBenutzerAnmeldung.class, idUser);
		if (dbBenutzer == null) {
			return Optional.empty();
		}
		final Long idLehrer = (dbBenutzer.Typ == BenutzerTyp.LEHRER) ? dbBenutzer.TypID : null;
		return Optional.of(new UserState(dbBenutzer.Benutzername, dbBenutzer.PasswordHash, idLehrer, DBBenutzerUtils.getPermissions(dbBenutzer)));
	}

}
