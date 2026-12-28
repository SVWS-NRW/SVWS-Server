package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartRequest;
import jakarta.ws.rs.core.Response;

/**
 * Die Schnittstelle des Controllers für das Ändern der Kursart eines Klassenunterrichts.
 */
public interface LehrerUnterrichtKursartController {

	/**
	 * Prüft, bei welchen Schülern die Kursart geändert würde, ohne etwas zu ändern.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten zum Ändern der Kursart
	 *
	 * @return die HTTP-Antwort (200 OK) mit dem Ergebnis der Prüfung
	 */
	Response check(long idSchuljahresabschnitt, LehrerUnterrichtKursartRequest daten);

	/**
	 * Ändert die Kursart.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten zum Ändern der Kursart
	 *
	 * @return die HTTP-Antwort (200 OK) mit dem Ergebnis
	 */
	Response patch(long idSchuljahresabschnitt, LehrerUnterrichtKursartRequest daten);

}
