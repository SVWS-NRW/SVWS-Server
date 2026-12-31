package de.svws_nrw.controller.abschluesse;

import jakarta.ws.rs.core.Response;

/**
 * Das Interface für den Controller mit den Methoden für die Fächer der Prognose- bzw. Abschlussberechnung an der Gesamtschule
 */
public interface GesamtschuleAbschlussFaecherController {

	/**
	 * Ermittelt die Fächer des Schülers in dem aktuellen Schuljahresabschnitt der Schule
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param istQuartal   gibt an, ob die Quartalsnoten statt der Noten des Halbjahres verwendet werden
	 *
	 * @return die Response
	 */
	Response getAktuell(long idSchueler, boolean istQuartal);

	/**
	 * Ermittelt die Fächer des Schülers in dem angegebenen Schuljahresabschnitt
	 *
	 * @param idSchueler               die ID des Schülers
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 * @param istQuartal               gibt an, ob die Quartalsnoten statt der Noten des Halbjahres verwendet werden
	 *
	 * @return die Response
	 */
	Response getBySchuljahresabschnitt(long idSchueler, long idSchuljahresabschnitt, boolean istQuartal);

}
