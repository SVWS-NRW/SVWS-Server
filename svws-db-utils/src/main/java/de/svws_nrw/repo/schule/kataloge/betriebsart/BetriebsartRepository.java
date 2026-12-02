package de.svws_nrw.repo.schule.kataloge.betriebsart;

import de.svws_nrw.db.dto.current.schild.katalog.DTOBetriebsart;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Betriebsarten-Tabelle der SVWS-Datenbank.
 */
public interface BetriebsartRepository extends Repository<DTOBetriebsart>, ReferencedBulkDeletionRepository<DTOBetriebsart, Long> {

	/**
	 * Prüft, ob eine Betriebsart mit der angegebenen Bezeichnung bereits in der Datenbank existiert.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param bezeichnung die zu prüfende Bezeichnung
	 *
	 * @return {@code true}, wenn eine Betriebsart mit dieser Bezeichnung existiert, sonst {@code false}
	 */
	boolean bezeichnungIsAlreadyUsedCreate(String bezeichnung);

	/**
	 * Prüft, ob eine Betriebsart mit der angegebenen Bezeichnung bereits in der Datenbank existiert,
	 * wobei die Betriebsart mit der angegebenen ID von der Prüfung ausgeschlossen wird.
	 * Die Prüfung erfolgt case-insensitiv.
	 * <p>
	 * Diese Methode ist für PATCH-Operationen gedacht, um zu verhindern, dass ein Objekt
	 * sich selbst als Duplikat erkennt.
	 *
	 * @param bezeichnung    die zu prüfende Bezeichnung
	 * @param id            die ID der Betriebsart, die von der Prüfung ausgeschlossen werden soll
	 *
	 * @return {@code true}, wenn eine andere Betriebsart mit dieser Bezeichnung existiert, sonst {@code false}
	 */
	boolean bezeichnungIsAlreadyUsedPatch(String bezeichnung, long id);

}
