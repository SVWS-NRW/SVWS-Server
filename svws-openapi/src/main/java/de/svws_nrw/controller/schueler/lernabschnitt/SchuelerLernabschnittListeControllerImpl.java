package de.svws_nrw.controller.schueler.lernabschnitt;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schueler.lernabschnitt.SchuelerLernabschnittListeService;
import jakarta.ws.rs.core.Response;

/**
 * Implementierung des Controllers für die Liste der Lernabschnitte eines Schülers.
 */
public final class SchuelerLernabschnittListeControllerImpl implements SchuelerLernabschnittListeController {

	private final SchuelerLernabschnittListeService service;

	/**
	 * Erstellt einen neuen {@code SchuelerLernabschnittListeController} mit dem angegebenen Service.
	 *
	 * @param service der {@link SchuelerLernabschnittListeService}
	 */
	public SchuelerLernabschnittListeControllerImpl(final SchuelerLernabschnittListeService service) {
		this.service = service;
	}

	@Override
	public Response getListByIdSchueler(final long idSchueler) {
		return Responses.ok(service.getListByIdSchueler(idSchueler));
	}

}
