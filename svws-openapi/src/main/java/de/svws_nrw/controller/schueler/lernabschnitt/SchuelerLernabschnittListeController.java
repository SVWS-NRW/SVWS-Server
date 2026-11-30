package de.svws_nrw.controller.schueler.lernabschnitt;

import jakarta.ws.rs.core.Response;

/**
 * Controller für die Liste der Lernabschnitte eines Schülers.
 */
public interface SchuelerLernabschnittListeController {

	/**
	 * Ermittelt die Liste der Lernabschnitte eines Schülers.
	 * Existieren keine Lernabschnitte, so wird eine leere Liste zurückgegeben.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Response mit der sortierten Liste der Lernabschnitte
	 */
	Response getListByIdSchueler(long idSchueler);

}
