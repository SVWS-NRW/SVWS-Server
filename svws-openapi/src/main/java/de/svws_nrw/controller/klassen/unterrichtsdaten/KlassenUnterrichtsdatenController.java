package de.svws_nrw.controller.klassen.unterrichtsdaten;

import jakarta.ws.rs.core.Response;

/**
 * Die Schnittstelle des Controllers für den Unterricht der Schüler einer Klasse.
 */
public interface KlassenUnterrichtsdatenController {

	/**
	 * Gibt die Unterrichtsdaten der Klasse zurück.
	 *
	 * @param idKlasse   die ID der Klasse
	 *
	 * @return die HTTP-Antwort mit den Unterrichtsdaten
	 */
	Response get(long idKlasse);

}
