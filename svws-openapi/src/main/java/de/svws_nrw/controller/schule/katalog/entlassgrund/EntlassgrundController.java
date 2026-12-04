package de.svws_nrw.controller.schule.katalog.entlassgrund;

import java.util.List;

import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundCreateRequest;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den schulinternen Entlassgrund-Katalog
 */
public interface EntlassgrundController {

	/**
	 * Ermittelt alle Entlassgründe
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Erstellt einen neuen Entlassgrund und gibt den erstellten Eintrag zurück.
	 *
	 * @param request das Request-Objekt mit den Daten des neuen Entlassgrundes
	 *
	 * @return die Response
	 */
	Response create(EntlassgrundCreateRequest request);

	/**
	 * Führt einen Patch für einen Entlassgrund aus.
	 *
	 * @param id    die ID des Eintrags
	 * @param patch der Patch
	 *
	 * @return die Response
	 */
	Response patch(long id, EntlassgrundPatchRequest patch);

	/**
	 * Löscht mehrere Entlassgründe anhand der IDs und gibt die Aktions-Logs zurück.
	 *
	 * @param ids die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

}
