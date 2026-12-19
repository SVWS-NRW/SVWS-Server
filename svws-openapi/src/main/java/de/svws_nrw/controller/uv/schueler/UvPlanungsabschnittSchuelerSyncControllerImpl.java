package de.svws_nrw.controller.uv.schueler;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.uv.schueler.UvPlanungsabschnittSchuelerSyncService;
import de.svws_nrw.service.uv.schueler.UvSchuelerSyncRequest;
import jakarta.ws.rs.core.Response;

/**
 * Controller-Implementierung für die Synchronisierung von Schülern in UV-Planungsabschnitte.
 */
public final class UvPlanungsabschnittSchuelerSyncControllerImpl implements UvPlanungsabschnittSchuelerSyncController {

	private final UvPlanungsabschnittSchuelerSyncService service;

	/**
	 * Erstellt eine neue Controller-Instanz.
	 *
	 * @param service   der Service für die Schülersynchronisierung
	 */
	public UvPlanungsabschnittSchuelerSyncControllerImpl(final UvPlanungsabschnittSchuelerSyncService service) {
		this.service = service;
	}

	/** {@inheritDoc} */
	@Override
	public Response synchronisiereSchueler(final long idPlanungsabschnitt, final UvSchuelerSyncRequest auftrag) {
		return Responses.ok(service.synchronisiereSchueler(idPlanungsabschnitt, auftrag));
	}

}
