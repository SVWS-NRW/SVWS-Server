package de.svws_nrw.controller.schueler.sprachpruefung;

import java.util.List;

import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungCreateRequest;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Der Controller für die Sprachprüfungen der Schüler. Er enthält keine Fachlogik und delegiert an den Service.
 */
public interface SchuelerSprachpruefungController {

	/**
	 * Liefert alle Sprachprüfungen eines Schülers.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Response mit den Sprachprüfungen
	 */
	Response getList(long idSchueler);

	/**
	 * Liefert eine Sprachprüfung eines Schülers.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param id           die ID der Sprachprüfung
	 *
	 * @return die Response mit der Sprachprüfung
	 */
	Response get(long idSchueler, long id);

	/**
	 * Legt eine Sprachprüfung für einen Schüler an.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die Daten der neuen Sprachprüfung
	 *
	 * @return die Response mit der angelegten Sprachprüfung
	 */
	Response create(long idSchueler, SchuelerSprachpruefungCreateRequest request);

	/**
	 * Ändert eine Sprachprüfung eines Schülers teilweise.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param id           die ID der Sprachprüfung
	 * @param patch        die zu ändernden Felder
	 *
	 * @return die Response mit der aktualisierten Sprachprüfung
	 */
	Response patch(long idSchueler, long id, SchuelerSprachpruefungPatchRequest patch);

	/**
	 * Löscht mehrere Sprachprüfungen anhand ihrer IDs.
	 *
	 * @param ids   die IDs der zu löschenden Sprachprüfungen
	 *
	 * @return die Response mit dem Status jeder Löschoperation
	 */
	Response deleteMultiple(List<Long> ids);

}
