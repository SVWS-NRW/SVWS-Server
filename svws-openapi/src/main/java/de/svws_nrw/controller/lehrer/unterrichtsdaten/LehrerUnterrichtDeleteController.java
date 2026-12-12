package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteRequest;
import jakarta.ws.rs.core.Response;

/**
 * Die Schnittstelle des Controllers für das komplette Entfernen eines Unterrichts einer Lehrkraft.
 */
public interface LehrerUnterrichtDeleteController {

	/**
	 * Prüft, welche Leistungsdaten entfernt würden und bei welchen Schülern bereits Daten erfasst sind, ohne etwas zu entfernen.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten des Unterrichts
	 *
	 * @return die HTTP-Antwort (200 OK) mit dem Ergebnis der Prüfung
	 */
	Response check(long idSchuljahresabschnitt, LehrerUnterrichtDeleteRequest daten);

	/**
	 * Entfernt den Unterricht.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten des Unterrichts
	 *
	 * @return die HTTP-Antwort (200 OK) mit dem Ergebnis
	 */
	Response delete(long idSchuljahresabschnitt, LehrerUnterrichtDeleteRequest daten);

}
