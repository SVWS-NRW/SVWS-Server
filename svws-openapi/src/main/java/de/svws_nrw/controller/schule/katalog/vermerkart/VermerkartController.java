package de.svws_nrw.controller.schule.katalog.vermerkart;

import java.util.List;

import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartCreateRequest;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den schulinternen Vermerkarten-Katalog.
 */
public interface VermerkartController {

	/**
	 * Ermittelt alle Vermerkarten.
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Erstellt eine neue Vermerkart und gibt den erstellten Eintrag zurück.
	 *
	 * @param request das Request-Objekt mit den Daten der neuen Vermerkart
	 *
	 * @return die Response
	 */
	Response create(VermerkartCreateRequest request);

	/**
	 * Führt einen Patch für eine Vermerkart aus.
	 *
	 * @param id    die ID des Eintrags
	 * @param patch der Patch
	 *
	 * @return die Response mit der geänderten Vermerkart
	 */
	Response patch(long id, VermerkartPatchRequest patch);

	/**
	 * Löscht mehrere Vermerkarten anhand der IDs und gibt die Aktions-Logs zurück.
	 *
	 * @param ids die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

}
