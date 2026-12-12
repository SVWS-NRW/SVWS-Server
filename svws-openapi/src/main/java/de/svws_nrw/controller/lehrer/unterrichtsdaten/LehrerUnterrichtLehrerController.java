package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtLehrerRequest;
import jakarta.ws.rs.core.Response;

/**
 * Die Schnittstelle des Controllers für das Austragen einer Lehrkraft aus einem Unterricht bzw. ihr Ersetzen durch eine andere Lehrkraft.
 */
public interface LehrerUnterrichtLehrerController {

	/**
	 * Trägt die Lehrkraft aus dem Unterricht aus oder ersetzt sie durch eine andere Lehrkraft.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten zum Austragen bzw. Ersetzen
	 *
	 * @return die HTTP-Antwort (204 No Content)
	 */
	Response patch(long idSchuljahresabschnitt, LehrerUnterrichtLehrerRequest daten);

}
