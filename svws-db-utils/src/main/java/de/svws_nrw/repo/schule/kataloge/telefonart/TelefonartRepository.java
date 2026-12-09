package de.svws_nrw.repo.schule.kataloge.telefonart;

import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf den Katalog der Telefonarten in der SVWS-Datenbank.
 */
public interface TelefonartRepository extends Repository<DTOTelefonArt>, ReferencedBulkDeletionRepository<DTOTelefonArt, Long> {

	/**
	 * Prüft, ob eine Telefonart mit der übergebenen ID existiert.
	 *
	 * @param idTelefonart   die ID der Telefonart
	 *
	 * @return true, wenn die Telefonart existiert, sonst false
	 */
	boolean existsById(long idTelefonart);

	/**
	 * Prüft, ob die Bezeichnung bereits verwendet wird, ohne Beachtung der Groß-/Kleinschreibung.
	 *
	 * @param bezeichnung   die zu prüfende Bezeichnung
	 *
	 * @return true, wenn die Bezeichnung vergeben ist
	 */
	boolean bezeichnungIsAlreadyUsedCreate(String bezeichnung);

	/**
	 * Prüft, ob eine andere Telefonart die Bezeichnung bereits verwendet, ohne Beachtung der Groß-/Kleinschreibung.
	 *
	 * @param bezeichnung   die zu prüfende Bezeichnung
	 * @param id            die ID der Telefonart, die nicht mitgeprüft wird
	 *
	 * @return true, wenn die Bezeichnung vergeben ist
	 */
	boolean bezeichnungIsAlreadyUsedPatch(String bezeichnung, long id);

}
