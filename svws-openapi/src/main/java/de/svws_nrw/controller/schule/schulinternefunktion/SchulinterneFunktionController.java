package de.svws_nrw.controller.schule.schulinternefunktion;

import java.util.List;

import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionCreateRequest;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der schulinternen Funktionen.
 */
public interface SchulinterneFunktionController {

	/**
	 * Ermittelt alle schulinternen Funktionen.
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Erstellt eine neue schulinterne Funktion und gibt den erstellten Eintrag zurück.
	 *
	 * @param request die Daten der neuen schulinternen Funktion
	 *
	 * @return die Response
	 */
	Response create(SchulinterneFunktionCreateRequest request);

	/**
	 * Führt einen Patch für eine schulinterne Funktion aus.
	 *
	 * @param id    die ID des Eintrags
	 * @param patch der Patch
	 *
	 * @return die Response
	 */
	Response patch(long id, SchulinterneFunktionPatchRequest patch);

	/**
	 * Löscht mehrere schulinterne Funktionen anhand ihrer IDs und gibt die Aktions-Logs zurück.
	 *
	 * @param ids die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

}
