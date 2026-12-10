package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import java.util.List;

import jakarta.ws.rs.core.Response;

/**
 * Die Schnittstelle des Controllers für die Unterrichtsdaten von Lehrkräften.
 */
public interface LehrerUnterrichtsdatenController {

	/**
	 * Gibt die Unterrichtsdaten der Lehrkraft im Schuljahresabschnitt zurück.
	 *
	 * @param idLehrer                 die ID der Lehrkraft
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die HTTP-Antwort mit den Unterrichtsdaten
	 */
	Response get(long idLehrer, long idSchuljahresabschnitt);

	/**
	 * Gibt die Unterrichtsdaten der Lehrkräfte im Schuljahresabschnitt zurück.
	 *
	 * @param idsLehrer                die IDs der Lehrkräfte
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die HTTP-Antwort mit den Unterrichtsdaten
	 */
	Response getList(List<Long> idsLehrer, long idSchuljahresabschnitt);

	/**
	 * Gibt die Unterrichtsdaten aller Lehrkräfte im Schuljahresabschnitt zurück.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die HTTP-Antwort mit den Unterrichtsdaten
	 */
	Response getAll(long idSchuljahresabschnitt);

}
