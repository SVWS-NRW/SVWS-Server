package de.svws_nrw.controller.schueler.foerderempfehlung;

import java.util.List;

import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungCreateRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Der Controller für die Förderempfehlungen der Schüler. Er enthält keine Fachlogik und delegiert an den Service.
 */
public interface SchuelerFoerderempfehlungController {

	/**
	 * Liefert die Förderempfehlungen eines Lernabschnitts.
	 *
	 * @param idLernabschnitt   die ID des Lernabschnitts
	 *
	 * @return die Response mit den Förderempfehlungen
	 */
	Response getListByLernabschnitt(long idLernabschnitt);

	/**
	 * Liefert die Förderempfehlung mit der angegebenen GUID.
	 *
	 * @param guid   die GUID der Förderempfehlung
	 *
	 * @return die Response mit der Förderempfehlung
	 */
	Response getByGuid(String guid);

	/**
	 * Legt eine neue Förderempfehlung an.
	 *
	 * @param request   die Daten der neuen Förderempfehlung
	 *
	 * @return die Response mit der angelegten Förderempfehlung
	 */
	Response create(SchuelerFoerderempfehlungCreateRequest request);

	/**
	 * Ändert eine Förderempfehlung teilweise.
	 *
	 * @param guid    die GUID der Förderempfehlung
	 * @param patch   der Patch
	 *
	 * @return die Response mit der geänderten Förderempfehlung
	 */
	Response patch(String guid, SchuelerFoerderempfehlungPatchRequest patch);

	/**
	 * Löscht die Förderempfehlungen mit den angegebenen GUIDs.
	 *
	 * @param guids   die GUIDs der zu löschenden Förderempfehlungen
	 *
	 * @return die Response mit den Ergebnissen der Lösch-Operationen
	 */
	Response deleteMultiple(List<String> guids);

}
