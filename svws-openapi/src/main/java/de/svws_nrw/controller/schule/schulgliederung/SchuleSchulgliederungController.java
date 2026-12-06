package de.svws_nrw.controller.schule.schulgliederung;

import java.util.List;

import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungCreateRequest;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Das Interface für den Controller der an der Schule vorhandenen Schulgliederungen. Die Schulgliederungen
 * selbst werden mit den Stammdaten der Schule abgerufen.
 */
public interface SchuleSchulgliederungController {

	/**
	 * Fügt der Schule eine Schulgliederung hinzu.
	 *
	 * @param request   der Request mit den Daten der Schulgliederung
	 *
	 * @return die HTTP-Antwort mit der neu angelegten Schulgliederung
	 */
	Response create(SchuleSchulgliederungCreateRequest request);

	/**
	 * Ändert eine Schulgliederung der Schule.
	 *
	 * @param id      die ID der Schulgliederung
	 * @param patch   der Request mit den zu ändernden Feldern
	 *
	 * @return die HTTP-Antwort mit der geänderten Schulgliederung
	 */
	Response patch(long id, SchuleSchulgliederungPatchRequest patch);

	/**
	 * Löscht die Schulgliederungen mit den angegebenen IDs.
	 *
	 * @param ids   die IDs der zu löschenden Schulgliederungen
	 *
	 * @return die HTTP-Antwort mit dem Ergebnis der Lösch-Operationen
	 */
	Response delete(List<Long> ids);

}
