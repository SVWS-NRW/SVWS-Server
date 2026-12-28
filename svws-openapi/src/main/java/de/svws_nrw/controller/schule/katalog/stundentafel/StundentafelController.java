package de.svws_nrw.controller.schule.katalog.stundentafel;

import java.util.List;

import de.svws_nrw.core.data.jahrgang.StundentafelTransferRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachPatchRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelPatchRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für die Stundentafeln der Jahrgänge.
 */
public interface StundentafelController {

	/**
	 * Ermittelt alle Stundentafeln mit ihren Fächern.
	 *
	 * @return die Response
	 */
	Response getAll();

	/**
	 * Legt eine neue Stundentafel an.
	 *
	 * @param request   die Daten der Stundentafel
	 *
	 * @return die Response
	 */
	Response create(StundentafelCreateRequest request);

	/**
	 * Ändert eine Stundentafel.
	 *
	 * @param id        die ID der Stundentafel
	 * @param request   die zu ändernden Felder
	 *
	 * @return die Response
	 */
	Response patch(long id, StundentafelPatchRequest request);

	/**
	 * Löscht mehrere Stundentafeln einschließlich ihrer Fächer.
	 *
	 * @param ids   die IDs der Stundentafeln
	 *
	 * @return die Response
	 */
	Response delete(List<Long> ids);

	/**
	 * Fügt einer Stundentafel ein Fach hinzu.
	 *
	 * @param idStundentafel   die ID der Stundentafel
	 * @param request          die Daten des Faches
	 *
	 * @return die Response
	 */
	Response createFach(long idStundentafel, StundentafelFachCreateRequest request);

	/**
	 * Ändert ein Fach einer Stundentafel.
	 *
	 * @param id        die ID des Faches der Stundentafel
	 * @param request   die zu ändernden Felder
	 *
	 * @return die Response
	 */
	Response patchFach(long id, StundentafelFachPatchRequest request);

	/**
	 * Entfernt mehrere Fächer aus Stundentafeln.
	 *
	 * @param ids   die IDs der Fächer der Stundentafeln
	 *
	 * @return die Response
	 */
	Response deleteFaecher(List<Long> ids);

	/**
	 * Überträgt die Fächer einer Stundentafel in die Leistungsdaten der Schüler der Klassen.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param request                  die Stundentafel und die Klassen
	 *
	 * @return die Response
	 */
	Response transfer(long idSchuljahresabschnitt, StundentafelTransferRequest request);

	/**
	 * Überträgt die Fächer einer Stundentafel in die Leistungsdaten eines Lernabschnitts.
	 *
	 * @param idStundentafel    die ID der Stundentafel
	 * @param idLernabschnitt   die ID des Lernabschnitts
	 *
	 * @return die Response
	 */
	Response transferToLernabschnitt(long idStundentafel, long idLernabschnitt);

}
