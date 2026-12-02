package de.svws_nrw.controller.schule.katalog.betriebsart;

import java.util.List;

import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartCreateRequest;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den schulinternen Betriebsarten-Katalog
 */
public interface BetriebsartController {

	/**
	 * Ermittelt alle Betriebsarten
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Erstellt eine neue Betriebsart und gibt den erstellten Eintrag zurück.
	 *
	 * @param request das Request-Objekt mit den Daten der neuen Betriebsart
	 *
	 * @return die Response
	 */
	Response create(BetriebsartCreateRequest request);

	/**
	 * Führt einen Patch für eine Betriebsart aus.
	 *
	 * @param id    die ID des Eintrags
	 * @param patch der Patch
	 *
	 * @return die Response
	 */
	Response patch(long id, BetriebsartPatchRequest patch);

	/**
	 * Löscht mehrere Betriebsarten anhand der IDs und gibt die Aktions-Logs zurück.
	 *
	 * @param ids die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

}
