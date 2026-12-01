package de.svws_nrw.controller.schule.katalog.beschaeftigungsart;

import java.util.List;

import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartCreateRequest;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den schulinternen Beschäftigungsart-Katalog
 */
public interface BeschaeftigungsartController {

	/**
	 * Ermittelt alle Beschäftigungsarten
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Erstellt eine neue Beschäftigungsart und gibt den erstellten Eintrag zurück.
	 *
	 * @param request das Request-Objekt mit den Daten der neuen Beschäftigungsart
	 *
	 * @return die Response
	 */
	Response create(BeschaeftigungsartCreateRequest request);

	/**
	 * Führt einen Patch für eine Beschäftigungsart aus.
	 *
	 * @param id    die ID des Eintrags
	 * @param patch der Patch
	 *
	 * @return die Response
	 */
	Response patch(long id, BeschaeftigungsartPatchRequest patch);

	/**
	 * Löscht mehrere Beschäftigungsarten anhand der IDs und gibt die Aktions-Logs zurück.
	 *
	 * @param ids die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

}
