package de.svws_nrw.controller.schueler.telefon;

import java.util.List;

import de.svws_nrw.service.schueler.telefon.SchuelerTelefonCreateRequest;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Der Controller für die Telefoneinträge der Schüler. Er enthält keine Fachlogik und delegiert an den Service.
 */
public interface SchuelerTelefonController {

	/**
	 * Liefert die Telefoneinträge eines Schülers.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Response mit den Telefoneinträgen
	 */
	Response getListBySchuelerId(long idSchueler);

	/**
	 * Liefert den Telefoneintrag mit der angegebenen ID.
	 *
	 * @param id   die ID des Telefoneintrags
	 *
	 * @return die Response mit dem Telefoneintrag
	 */
	Response getById(long id);

	/**
	 * Legt einen neuen Telefoneintrag für einen Schüler an.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die Daten des neuen Telefoneintrags
	 *
	 * @return die Response mit dem angelegten Telefoneintrag
	 */
	Response create(long idSchueler, SchuelerTelefonCreateRequest request);

	/**
	 * Ändert einen Telefoneintrag teilweise.
	 *
	 * @param id      die ID des Telefoneintrags
	 * @param patch   der Patch
	 *
	 * @return die Response mit dem geänderten Telefoneintrag
	 */
	Response patch(long id, SchuelerTelefonPatchRequest patch);

	/**
	 * Löscht die Telefoneinträge mit den angegebenen IDs.
	 *
	 * @param ids   die IDs der zu löschenden Telefoneinträge
	 *
	 * @return die Response mit den Ergebnissen der Lösch-Operationen
	 */
	Response deleteMultiple(List<Long> ids);

}
