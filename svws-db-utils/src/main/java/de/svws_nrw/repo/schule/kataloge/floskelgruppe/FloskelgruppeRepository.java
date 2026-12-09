package de.svws_nrw.repo.schule.kataloge.floskelgruppe;

import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository der SVWS-Datenbank zum Zugriff auf den Katalog der Floskelgruppen
 */
public interface FloskelgruppeRepository extends Repository<DTOFloskelgruppen>, ReferencedBulkDeletionRepository<DTOFloskelgruppen, Long> {

	/**
	 * Prüft, ob eine Floskelgruppe mit dem angegebenen Kürzel bereits existiert.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param kuerzel   das zu prüfende Kürzel
	 *
	 * @return {@code true}, wenn eine Floskelgruppe mit diesem Kürzel existiert, sonst {@code false}
	 */
	boolean kuerzelIsAlreadyUsedCreate(String kuerzel);

	/**
	 * Prüft, ob eine andere Floskelgruppe als die mit der angegebenen ID das Kürzel bereits verwendet.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param kuerzel   das zu prüfende Kürzel
	 * @param id        die ID der Floskelgruppe, die von der Prüfung ausgeschlossen wird
	 *
	 * @return {@code true}, wenn eine andere Floskelgruppe mit diesem Kürzel existiert, sonst {@code false}
	 */
	boolean kuerzelIsAlreadyUsedPatch(String kuerzel, long id);

	/**
	 * Prüft, ob eine Floskelgruppe mit der angegebenen Bezeichnung bereits existiert.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param bezeichnung   die zu prüfende Bezeichnung
	 *
	 * @return {@code true}, wenn eine Floskelgruppe mit dieser Bezeichnung existiert, sonst {@code false}
	 */
	boolean bezeichnungIsAlreadyUsedCreate(String bezeichnung);

	/**
	 * Prüft, ob eine andere Floskelgruppe als die mit der angegebenen ID die Bezeichnung bereits verwendet.
	 * Die Prüfung erfolgt case-insensitiv.
	 *
	 * @param bezeichnung   die zu prüfende Bezeichnung
	 * @param id            die ID der Floskelgruppe, die von der Prüfung ausgeschlossen wird
	 *
	 * @return {@code true}, wenn eine andere Floskelgruppe mit dieser Bezeichnung existiert, sonst {@code false}
	 */
	boolean bezeichnungIsAlreadyUsedPatch(String bezeichnung, long id);

}
