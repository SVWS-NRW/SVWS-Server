package de.svws_nrw.repo.schule.kataloge.vermerkart;

import de.svws_nrw.db.dto.current.schild.katalog.DTOVermerkArt;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Vermerkarten-Tabelle der SVWS-Datenbank.
 */
public interface VermerkartRepository extends Repository<DTOVermerkArt>, ReferencedBulkDeletionRepository<DTOVermerkArt, Long> {

	/**
	 * Prüft, ob eine Vermerkart mit der angegebenen Bezeichnung bereits in der Datenbank existiert.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param bezeichnung die zu prüfende Bezeichnung
	 *
	 * @return {@code true}, wenn eine Vermerkart mit dieser Bezeichnung existiert, sonst {@code false}
	 */
	boolean bezeichnungIsAlreadyUsedCreate(String bezeichnung);

	/**
	 * Prüft, ob eine andere Vermerkart als die mit der angegebenen ID die Bezeichnung bereits verwendet.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param bezeichnung die zu prüfende Bezeichnung
	 * @param id          die ID der Vermerkart, die von der Prüfung ausgeschlossen wird
	 *
	 * @return {@code true}, wenn eine andere Vermerkart mit dieser Bezeichnung existiert, sonst {@code false}
	 */
	boolean bezeichnungIsAlreadyUsedPatch(String bezeichnung, long id);

}
