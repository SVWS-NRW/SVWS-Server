package de.svws_nrw.controller.schule.katalog.telefonart;

import java.util.List;

import de.svws_nrw.service.schule.katalog.telefonart.TelefonartCreateRequest;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der Telefonarten.
 */
public interface TelefonartController {

	/**
	 * Ermittelt alle Telefonarten.
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Erstellt eine neue Telefonart und gibt den erstellten Eintrag zurück.
	 *
	 * @param request die Daten der neuen Telefonart
	 *
	 * @return die Response
	 */
	Response create(TelefonartCreateRequest request);

	/**
	 * Führt einen Patch für eine Telefonart aus.
	 *
	 * @param id    die ID des Eintrags
	 * @param patch der Patch
	 *
	 * @return die Response
	 */
	Response patch(long id, TelefonartPatchRequest patch);

	/**
	 * Löscht mehrere Telefonarten anhand der IDs und gibt die Aktions-Logs zurück.
	 *
	 * @param ids die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

}
