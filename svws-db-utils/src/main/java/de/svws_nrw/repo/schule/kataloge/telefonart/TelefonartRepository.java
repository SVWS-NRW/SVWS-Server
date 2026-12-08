package de.svws_nrw.repo.schule.kataloge.telefonart;

import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf den Katalog der Telefonarten in der SVWS-Datenbank.
 */
public interface TelefonartRepository extends Repository<DTOTelefonArt> {

	/**
	 * Prüft, ob eine Telefonart mit der übergebenen ID existiert.
	 *
	 * @param idTelefonart   die ID der Telefonart
	 *
	 * @return true, wenn die Telefonart existiert, sonst false
	 */
	boolean existsById(long idTelefonart);

}
