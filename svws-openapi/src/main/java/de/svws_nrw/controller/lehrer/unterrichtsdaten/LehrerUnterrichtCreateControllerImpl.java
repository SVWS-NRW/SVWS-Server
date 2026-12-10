package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest;
import de.svws_nrw.data.Responses;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtCreateService;
import jakarta.ws.rs.core.Response;

/**
 * Die Default-Implementierung des Controllers für das Anlegen von Unterricht einer Lehrkraft für mehrere Schüler.
 */
public final class LehrerUnterrichtCreateControllerImpl implements LehrerUnterrichtCreateController {

	private final LehrerUnterrichtCreateService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für das Anlegen von Unterricht
	 */
	public LehrerUnterrichtCreateControllerImpl(final LehrerUnterrichtCreateService service) {
		this.service = service;
	}

	@Override
	public Response check(final long idSchuljahresabschnitt, final LehrerUnterrichtCreateRequest daten) {
		return Responses.ok(service.create(idSchuljahresabschnitt, daten, true));
	}

	@Override
	public Response create(final long idSchuljahresabschnitt, final LehrerUnterrichtCreateRequest daten) {
		return Responses.created(service.create(idSchuljahresabschnitt, daten, false));
	}

}
