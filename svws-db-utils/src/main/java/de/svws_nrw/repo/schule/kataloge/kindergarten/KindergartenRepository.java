package de.svws_nrw.repo.schule.kataloge.kindergarten;

import de.svws_nrw.db.dto.current.schild.grundschule.DTOKindergarten;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf den Katalog der Kindergärten in der SVWS-Datenbank.
 */
public interface KindergartenRepository extends Repository<DTOKindergarten>, ReferencedBulkDeletionRepository<DTOKindergarten, Long> {

	/**
	 * Prüft, ob die Bezeichnung bereits verwendet wird, ohne Beachtung der Groß-/Kleinschreibung.
	 *
	 * @param bezeichnung   die zu prüfende Bezeichnung
	 *
	 * @return true, wenn die Bezeichnung bereits verwendet wird, sonst false
	 */
	boolean bezeichnungIsAlreadyUsedCreate(String bezeichnung);

	/**
	 * Prüft, ob die Bezeichnung bereits bei einem anderen Kindergarten verwendet wird, ohne Beachtung der Groß-/Kleinschreibung.
	 *
	 * @param bezeichnung   die zu prüfende Bezeichnung
	 * @param id            die ID des Kindergartens, der von der Prüfung ausgenommen wird
	 *
	 * @return true, wenn die Bezeichnung bereits bei einem anderen Kindergarten verwendet wird, sonst false
	 */
	boolean bezeichnungIsAlreadyUsedPatch(String bezeichnung, long id);

}
