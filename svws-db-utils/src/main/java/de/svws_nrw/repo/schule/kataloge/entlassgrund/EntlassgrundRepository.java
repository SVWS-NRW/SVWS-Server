package de.svws_nrw.repo.schule.kataloge.entlassgrund;

import java.util.List;

import de.svws_nrw.db.dto.current.schild.schueler.DTOEntlassarten;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Entlassgrund-Tabelle der SVWS-Datenbank.
 */
public interface EntlassgrundRepository extends Repository<DTOEntlassarten>, ReferencedBulkDeletionRepository<DTOEntlassarten, Long> {

	/**
	 * Prüft, ob ein Entlassgrund mit der angegebenen Bezeichnung bereits in der Datenbank existiert.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param bezeichnung die zu prüfende Bezeichnung
	 *
	 * @return {@code true}, wenn ein Entlassgrund mit dieser Bezeichnung existiert, sonst {@code false}
	 */
	boolean bezeichnungIsAlreadyUsedCreate(String bezeichnung);

	/**
	 * Liefert alle Entlassgründe mit der angegebenen Bezeichnung.
	 *
	 * @param bezeichnung die Bezeichnung
	 *
	 * @return die gefundenen Entlassgründe, ggf. eine leere Liste
	 */
	List<DTOEntlassarten> getListByBezeichnung(String bezeichnung);

}
