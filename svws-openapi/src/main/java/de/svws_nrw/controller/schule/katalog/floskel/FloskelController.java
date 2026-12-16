package de.svws_nrw.controller.schule.katalog.floskel;

import java.util.List;

import de.svws_nrw.service.schule.katalog.floskel.FloskelCreateRequest;
import de.svws_nrw.service.schule.katalog.floskel.FloskelPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der Floskeln.
 */
public interface FloskelController {

	/**
	 * Ermittelt alle Floskeln.
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Erstellt eine neue Floskel und gibt den erstellten Eintrag zurück.
	 *
	 * @param request das Request-Objekt mit den Daten der neuen Floskel
	 *
	 * @return die Response
	 */
	Response create(FloskelCreateRequest request);

	/**
	 * Führt einen Patch für eine Floskel aus.
	 *
	 * @param id    die ID des Eintrags
	 * @param patch der Patch
	 *
	 * @return die Response mit der geänderten Floskel
	 */
	Response patch(long id, FloskelPatchRequest patch);

	/**
	 * Löscht mehrere Floskeln anhand der IDs und gibt die Aktions-Logs zurück.
	 *
	 * @param ids die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

}
