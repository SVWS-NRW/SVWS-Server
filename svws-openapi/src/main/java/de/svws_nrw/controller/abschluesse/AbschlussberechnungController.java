package de.svws_nrw.controller.abschluesse;

import java.util.List;

import de.svws_nrw.core.data.abschluss.AbschlussberechnungRequest;
import jakarta.ws.rs.core.Response;

/**
 * Das Interface für den Controller mit den Methoden für die Abschlussberechnung
 */
public interface AbschlussberechnungController {

	/**
	 * Ermittelt die Informationen für die Abschlussberechnung eines Schülers in dem angegebenen Schuljahresabschnitt
	 *
	 * @param idSchueler               die ID des Schülers
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @return die Response
	 */
	Response getFaecher(long idSchueler, long idSchuljahresabschnitt);

	/**
	 * Ermittelt die Informationen für die Abschlussberechnung mehrerer Schüler in dem angegebenen Schuljahresabschnitt
	 *
	 * @param idsSchueler              die IDs der Schüler
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @return die Response
	 */
	Response getFaecherMultiple(List<Long> idsSchueler, long idSchuljahresabschnitt);

	/**
	 * Führt die Abschlussberechnung für mehrere Schüler in dem angegebenen Schuljahresabschnitt durch und speichert die Ergebnisse
	 *
	 * @param request                  der Auftrag mit den IDs der Schüler
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @return die Response
	 */
	Response berechneMultiple(AbschlussberechnungRequest request, long idSchuljahresabschnitt);

}
