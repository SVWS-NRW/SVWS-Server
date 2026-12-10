package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest;
import jakarta.ws.rs.core.Response;

/**
 * Die Schnittstelle des Controllers für das Anlegen von Unterricht einer Lehrkraft für mehrere Schüler.
 */
public interface LehrerUnterrichtCreateController {

	/**
	 * Prüft, für welche Schüler der Unterricht angelegt würde, ohne etwas anzulegen.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten des Unterrichts
	 *
	 * @return die HTTP-Antwort (200 OK) mit dem Ergebnis der Prüfung
	 */
	Response check(long idSchuljahresabschnitt, LehrerUnterrichtCreateRequest daten);

	/**
	 * Legt den Unterricht für die Schüler an.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param daten                    die Daten des Unterrichts
	 *
	 * @return die HTTP-Antwort (201 Created) mit dem Ergebnis
	 */
	Response create(long idSchuljahresabschnitt, LehrerUnterrichtCreateRequest daten);

}
