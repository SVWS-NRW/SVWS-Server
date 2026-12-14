package de.svws_nrw.controller.schule.katalog.kindergarten;

import java.util.List;

import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenCreateRequest;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der Kindergärten.
 */
public interface KindergartenController {

	/**
	 * Ermittelt alle Kindergärten.
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Erstellt einen neuen Kindergarten und gibt den erstellten Eintrag zurück.
	 *
	 * @param request die Daten des neuen Kindergartens
	 *
	 * @return die Response
	 */
	Response create(KindergartenCreateRequest request);

	/**
	 * Führt einen Patch für einen Kindergarten aus.
	 *
	 * @param id    die ID des Eintrags
	 * @param patch der Patch
	 *
	 * @return die Response
	 */
	Response patch(long id, KindergartenPatchRequest patch);

	/**
	 * Löscht mehrere Kindergärten anhand der IDs und gibt die Ergebnisse je ID zurück.
	 *
	 * @param ids die IDs der Einträge
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

}
