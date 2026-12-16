package de.svws_nrw.repo.schule.kataloge.floskel;

import de.svws_nrw.db.dto.current.katalog.DTOFloskeln;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository der SVWS-Datenbank zum Zugriff auf den Katalog der Floskeln
 */
public interface FloskelRepository extends Repository<DTOFloskeln> {

	/**
	 * Prüft, ob eine Floskel mit dem angegebenen Kürzel bereits existiert.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param kuerzel   das zu prüfende Kürzel
	 *
	 * @return {@code true}, wenn eine Floskel mit diesem Kürzel existiert, sonst {@code false}
	 */
	boolean kuerzelIsAlreadyUsedCreate(String kuerzel);

	/**
	 * Prüft, ob eine andere Floskel als die mit der angegebenen ID das Kürzel bereits verwendet.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param kuerzel   das zu prüfende Kürzel
	 * @param id        die ID der Floskel, die von der Prüfung ausgeschlossen wird
	 *
	 * @return {@code true}, wenn eine andere Floskel mit diesem Kürzel existiert, sonst {@code false}
	 */
	boolean kuerzelIsAlreadyUsedPatch(String kuerzel, long id);

}
