package de.svws_nrw.controller.lehrer.unterrichtsfach;

import java.util.Collection;
import java.util.List;

import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachBatchPatchRequest;
import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachCreateRequest;
import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Ein Controller für den Zugriff auf die Unterrichtsfächer von Lehrern
 */
public interface LehrerUnterrichtsfachController {

	/**
	 * Ermittelt die Unterrichtsfächer eines Lehrers anhand der Lehrer-ID.
	 *
	 * @param idLehrer   die ID des Lehrers
	 *
	 * @return die Response
	 */
	Response getListByLehrerId(long idLehrer);

	/**
	 * Ermittelt die Unterrichtsfächer für mehrere Lehrer anhand ihrer IDs.
	 *
	 * @param idsLehrer   die IDs der Lehrer
	 *
	 * @return die Response
	 */
	Response getListByLehrerIds(Collection<Long> idsLehrer);

	/**
	 * Ermittelt die Unterrichtsfächer für mehrere Lehrer anhand ihrer IDs, gruppiert nach Lehrer-ID.
	 *
	 * @param idsLehrer   die IDs der Lehrer
	 *
	 * @return die Response
	 */
	Response getMapByLehrerIds(Collection<Long> idsLehrer);

	/**
	 * Ermittelt ein Unterrichtsfach anhand der ID.
	 *
	 * @param id   die ID des Eintrages
	 *
	 * @return die Response
	 */
	Response get(long id);

	/**
	 * Erstellt ein neues Unterrichtsfach.
	 *
	 * @param createRequest   die Daten für den neuen Eintrag
	 *
	 * @return die Response
	 */
	Response create(LehrerUnterrichtsfachCreateRequest createRequest);

	/**
	 * Führt auf dem Unterrichtsfach mit der angegebenen ID einen Patch aus.
	 *
	 * @param id      die ID des Eintrages
	 * @param patch   der Patch
	 *
	 * @return die Response
	 */
	Response patch(long id, LehrerUnterrichtsfachPatchRequest patch);

	/**
	 * Löscht das Unterrichtsfach mit der angegebenen ID.
	 *
	 * @param id   die ID des Eintrags
	 *
	 * @return die Response
	 */
	Response delete(long id);

	/**
	 * Erstellt mehrere neue Unterrichtsfächer.
	 *
	 * @param createRequests   die Daten für die neuen Einträge
	 *
	 * @return die Response
	 */
	Response createMultiple(List<LehrerUnterrichtsfachCreateRequest> createRequests);

	/**
	 * Führt auf mehreren Unterrichtsfächern Patches aus.
	 *
	 * @param patches   die Patches mit den IDs der Einträge
	 *
	 * @return die Response
	 */
	Response patchMultiple(List<LehrerUnterrichtsfachBatchPatchRequest> patches);

	/**
	 * Löscht die Unterrichtsfächer mit den angegebenen IDs.
	 *
	 * @param ids   die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response deleteMultiple(List<Long> ids);

}
