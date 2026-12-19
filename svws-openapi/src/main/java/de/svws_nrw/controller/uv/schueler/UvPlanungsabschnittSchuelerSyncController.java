package de.svws_nrw.controller.uv.schueler;

import de.svws_nrw.service.uv.schueler.UvSchuelerSyncRequest;
import jakarta.ws.rs.core.Response;

/**
 * Ein Controller für die Synchronisierung von Schülern in UV-Planungsabschnitte.
 */
public interface UvPlanungsabschnittSchuelerSyncController {

	/**
	 * Synchronisiert die Schülerzuordnungen anhand der bestätigten Änderungen.
	 *
	 * @param idPlanungsabschnitt   die ID des Planungsabschnitts
	 * @param auftrag               die bestätigten Zuordnungen
	 *
	 * @return die Response
	 */
	Response synchronisiereSchueler(long idPlanungsabschnitt, UvSchuelerSyncRequest auftrag);

}
