package de.svws_nrw.repo.schule.kataloge.floskel;

import java.util.List;

import de.svws_nrw.db.dto.current.katalog.DTOFloskelnJahrgaenge;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository der SVWS-Datenbank zum Zugriff auf die Jahrgangszuordnung von Floskeln
 */
public interface FloskelJahrgangRepository extends Repository<DTOFloskelnJahrgaenge> {

	/**
	 * Liefert die Jahrgangszuordnungen der Floskel mit der angegebenen ID.
	 *
	 * @param idFloskel die ID der Floskel
	 *
	 * @return die Jahrgangszuordnungen, leer wenn keine vorhanden sind
	 */
	List<DTOFloskelnJahrgaenge> getListByIdFloskel(long idFloskel);

}
