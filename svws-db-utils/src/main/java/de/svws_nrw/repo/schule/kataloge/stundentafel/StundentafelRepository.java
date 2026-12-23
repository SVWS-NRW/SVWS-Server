package de.svws_nrw.repo.schule.kataloge.stundentafel;

import de.svws_nrw.db.dto.current.schild.schule.DTOStundentafel;
import de.svws_nrw.repo.Repository;

/**
 * Das Repository für den Zugriff auf die Stundentafeln der Jahrgänge.
 */
public interface StundentafelRepository extends Repository<DTOStundentafel> {

	/**
	 * Setzt ASD-Jahrgang und Schulgliederung aller Stundentafeln des Jahrgangs mit einer Anweisung auf die übergebenen Werte.
	 *
	 * @param idJahrgang    die ID des Jahrgangs
	 * @param asdJahrgang   der ASD-Jahrgang des Jahrgangs
	 * @param sgl           das Kürzel der Schulgliederung des Jahrgangs oder null
	 */
	void updateJahrgangsdatenByJahrgang(long idJahrgang, String asdJahrgang, String sgl);

}
