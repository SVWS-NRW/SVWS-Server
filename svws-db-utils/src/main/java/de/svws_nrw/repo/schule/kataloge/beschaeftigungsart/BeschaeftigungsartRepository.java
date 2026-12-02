package de.svws_nrw.repo.schule.kataloge.beschaeftigungsart;

import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOBeschaeftigungsart;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Beschäftigungsarten-Tabelle der SVWS-Datenbank.
 */
public interface BeschaeftigungsartRepository extends Repository<DTOBeschaeftigungsart>, ReferencedBulkDeletionRepository<DTOBeschaeftigungsart, Long> {

	/**
	 * Prüft, ob eine Beschäftigungsart mit der angegebenen Bezeichnung bereits in der Datenbank existiert.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param bezeichnung die zu prüfende Bezeichnung
	 *
	 * @return {@code true}, wenn eine Beschäftigungsart mit dieser Bezeichnung existiert, sonst {@code false}
	 */
	boolean bezeichnungIsAlreadyUsedCreate(String bezeichnung);

	/**
	 * Prüft, ob eine Beschäftigungsart mit der angegebenen Bezeichnung bereits in der Datenbank existiert,
	 * wobei die Beschäftigungsart mit der angegebenen ID von der Prüfung ausgeschlossen wird.
	 * Die Prüfung erfolgt case-insensitiv.
	 * <p>
	 * Diese Methode ist für PATCH-Operationen gedacht, um zu verhindern, dass ein Objekt
	 * sich selbst als Duplikat erkennt.
	 *
	 * @param bezeichnung die zu prüfende Bezeichnung
	 * @param id die ID der Beschäftigungsart, die von der Prüfung ausgeschlossen werden soll
	 *
	 * @return {@code true}, wenn eine andere Beschäftigungsart mit dieser Bezeichnung existiert, sonst {@code false}
	 */
	boolean bezeichnungIsAlreadyUsedPatch(String bezeichnung, long id);

}
