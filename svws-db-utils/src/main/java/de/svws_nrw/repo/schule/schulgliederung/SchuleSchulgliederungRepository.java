package de.svws_nrw.repo.schule.schulgliederung;

import de.svws_nrw.db.dto.current.schild.schule.DTOSchulformen;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Tabelle der an der Schule vorhandenen Schulgliederungen
 * (EigeneSchule_Schulformen) der SVWS-Datenbank.
 */
public interface SchuleSchulgliederungRepository extends Repository<DTOSchulformen>, ReferencedBulkDeletionRepository<DTOSchulformen, Long> {

	/**
	 * Prüft, ob eine Schulgliederung mit dem angegebenen Kürzel bereits in der Datenbank existiert.
	 *
	 * @param kuerzel   das zu prüfende Kürzel der Schulgliederung
	 *
	 * @return {@code true}, wenn ein Eintrag gefunden wurde, sonst {@code false}
	 */
	boolean existsByKuerzel(String kuerzel);

}
