package de.svws_nrw.controller.schueler.sprachenfolge;

import java.util.List;

import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeCreateRequest;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgePatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Der Controller für die Sprachenfolge der Schüler. Er enthält keine Fachlogik und delegiert an den Service.
 */
public interface SchuelerSprachenfolgeController {

	/**
	 * Liefert alle Sprachbelegungen eines Schülers.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Response mit den Sprachbelegungen
	 */
	Response getList(long idSchueler);

	/**
	 * Liefert die Sprachbelegung eines Schülers zu einem Sprachkürzel.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param sprache      das Sprachkürzel
	 *
	 * @return die Response mit der Sprachbelegung
	 */
	Response get(long idSchueler, String sprache);

	/**
	 * Legt eine Sprachbelegung für einen Schüler an.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die Daten der neuen Sprachbelegung
	 *
	 * @return die Response mit der angelegten Sprachbelegung
	 */
	Response create(long idSchueler, SchuelerSprachenfolgeCreateRequest request);

	/**
	 * Ändert die Sprachbelegung eines Schülers zu einem Sprachkürzel teilweise.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param sprache      das Sprachkürzel
	 * @param patch        die zu ändernden Felder
	 *
	 * @return die Response mit der aktualisierten Sprachbelegung
	 */
	Response patch(long idSchueler, String sprache, SchuelerSprachenfolgePatchRequest patch);

	/**
	 * Löscht mehrere Sprachbelegungen anhand ihrer IDs.
	 *
	 * @param ids   die IDs der zu löschenden Sprachbelegungen
	 *
	 * @return die Response mit dem Status jeder Löschoperation
	 */
	Response deleteMultiple(List<Long> ids);

}
