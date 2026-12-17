package de.svws_nrw.repo.schule.schulinternefunktion;

import de.svws_nrw.db.dto.current.schild.katalog.DTOSchulinterneFunktion;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

public interface SchulinterneFunktionRepository extends Repository<DTOSchulinterneFunktion>,
		ReferencedBulkDeletionRepository<DTOSchulinterneFunktion, Long> {

	/**
	 * Prüft, ob die Bezeichnung bereits verwendet wird, ohne Beachtung der Groß-/Kleinschreibung.
	 *
	 * @param bezeichnung  die zu prüfende Bezeichnung
	 *
	 * @return true, wenn die Bezeichnung vergeben ist
	 */
	boolean bezeichnungIsAlreadyUsedCreate(String bezeichnung);

	/**
	 * Prüft, ob eine andere schulinterne Funktion die Bezeichnung bereits verwendet, ohne Beachtung der Groß-/Kleinschreibung.
	 *
	 * @param bezeichnung    die zu prüfende Bezeichnung
	 * @param id            die ID der schulinternen Funktion, die nicht mitgeprüft wird
	 *
	 * @return true, wenn die Bezeichnung vergeben ist
	 */
	boolean bezeichnungIsAlreadyUsedPatch(String bezeichnung, long id);

}
