package de.svws_nrw.controller.schueler.abitur;

import java.util.List;

import de.svws_nrw.service.schueler.abitur.SchuelerAbiturFachPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPutRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Import und Export der Abiturdaten eines Schülers.
 */
public interface SchuelerAbiturController {

	/**
	 * Gibt die Abiturdaten des Schülers zurück.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Response mit den Abiturdaten
	 */
	Response get(long idSchueler);

	/**
	 * Erstellt die Abiturdaten des Schülers oder ersetzt sie vollständig.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die Abiturdaten
	 *
	 * @return die leere Response
	 */
	Response put(long idSchueler, SchuelerAbiturPutRequest request);

	/**
	 * Ändert die Abiturdaten des Schülers mit Ausnahme der Fächer.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die zu ändernden Attribute
	 *
	 * @return die Response mit den gespeicherten Abiturdaten
	 */
	Response patch(long idSchueler, SchuelerAbiturPatchRequest request);

	/**
	 * Ändert die Abiturdaten des Schülers zu einem Fach.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param idFach       die ID des Faches
	 * @param request      die zu ändernden Attribute
	 *
	 * @return die Response mit den gespeicherten Abiturdaten zu dem Fach
	 */
	Response patchFach(long idSchueler, long idFach, SchuelerAbiturFachPatchRequest request);

	/**
	 * Entfernt die Abiturdaten des Schülers mit allen Fächern.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Response mit den entfernten Abiturdaten
	 */
	Response delete(long idSchueler);

	/**
	 * Gibt die Abiturdaten aller Schüler zurück, deren Abiturprüfung dem Schuljahresabschnitt zugeordnet ist.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Response mit der Liste der Abiturdaten
	 */
	Response getList(long idSchuljahresabschnitt);

	/**
	 * Erstellt die Abiturdaten mehrerer Schüler oder ersetzt sie vollständig.
	 *
	 * @param requests   die Abiturdaten der Schüler
	 *
	 * @return die leere Response
	 */
	Response putMultiple(List<SchuelerAbiturPutRequest> requests);

	/**
	 * Entfernt die Abiturdaten mehrerer Schüler mit allen Fächern.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Response mit den entfernten Abiturdaten
	 */
	Response deleteMultiple(List<Long> idsSchueler);

}
