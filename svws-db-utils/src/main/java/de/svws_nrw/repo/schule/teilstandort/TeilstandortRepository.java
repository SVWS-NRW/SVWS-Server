package de.svws_nrw.repo.schule.teilstandort;

import de.svws_nrw.db.dto.current.schild.schule.DTOTeilstandorte;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Teilstandorttabelle der SVWS-Datenbank. Die IDs sind die
 * Adressmerkmale der Teilstandorte.
 */
public interface TeilstandortRepository extends ReferencedBulkDeletionRepository<DTOTeilstandorte, String> {

	/**
	 * Prüft, ob ein Teilstandort mit dem angegebenen Adressmerkmal bereits in der Datenbank existiert.
	 *
	 * @param adrMerkmal   das zu prüfende Adressmerkmal
	 *
	 * @return {@code true}, wenn ein Eintrag gefunden wurde, sonst {@code false}
	 */
	boolean existsById(String adrMerkmal);

}
