package de.svws_nrw.repo.schule.kataloge.stundentafel;

import java.util.Collection;
import java.util.List;

import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafelFaecher;
import de.svws_nrw.repo.Repository;

/**
 * Das Repository für den Zugriff auf die Fächer der Stundentafeln.
 */
public interface StundentafelFachRepository extends Repository<DTOStundentafelFaecher> {

	/**
	 * Gibt die Fächer der Stundentafeln zurück.
	 *
	 * @param idsStundentafeln   die IDs der Stundentafeln
	 *
	 * @return die Liste der Fächer
	 */
	List<DTOStundentafelFaecher> findListByStundentafeln(Collection<Long> idsStundentafeln);

	/**
	 * Prüft, ob das Fach bereits in der Stundentafel enthalten ist.
	 *
	 * @param idStundentafel   die ID der Stundentafel
	 * @param idFach           die ID des Faches
	 *
	 * @return true, wenn das Fach bereits enthalten ist
	 */
	boolean existsByStundentafelAndFach(long idStundentafel, long idFach);

}
