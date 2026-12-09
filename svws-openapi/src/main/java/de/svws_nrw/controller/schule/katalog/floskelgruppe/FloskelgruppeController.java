package de.svws_nrw.controller.schule.katalog.floskelgruppe;

import java.util.List;

import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppeCreateRequest;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppePatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der Floskelgruppen.
 */
public interface FloskelgruppeController {

	/**
	 * Ermittelt alle Floskelgruppen.
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Erstellt eine neue Floskelgruppe und gibt den erstellten Eintrag zurück.
	 *
	 * @param request das Request-Objekt mit den Daten der neuen Floskelgruppe
	 *
	 * @return die Response
	 */
	Response create(FloskelgruppeCreateRequest request);

	/**
	 * Führt einen Patch für eine Floskelgruppe aus.
	 *
	 * @param id    die ID des Eintrags
	 * @param patch der Patch
	 *
	 * @return die Response mit der geänderten Floskelgruppe
	 */
	Response patch(long id, FloskelgruppePatchRequest patch);

	/**
	 * Löscht mehrere Floskelgruppen anhand der IDs und gibt die Aktions-Logs zurück.
	 *
	 * @param ids die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

}
