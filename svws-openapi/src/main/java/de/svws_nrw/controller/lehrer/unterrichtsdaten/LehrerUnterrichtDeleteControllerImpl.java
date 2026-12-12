package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteRequest;
import de.svws_nrw.data.Responses;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtDeleteService;
import jakarta.ws.rs.core.Response;

/**
 * Die Default-Implementierung des Controllers für das komplette Entfernen eines Unterrichts einer Lehrkraft.
 */
public final class LehrerUnterrichtDeleteControllerImpl implements LehrerUnterrichtDeleteController {

	private final LehrerUnterrichtDeleteService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für das Entfernen von Unterricht
	 */
	public LehrerUnterrichtDeleteControllerImpl(final LehrerUnterrichtDeleteService service) {
		this.service = service;
	}

	@Override
	public Response check(final long idSchuljahresabschnitt, final LehrerUnterrichtDeleteRequest daten) {
		return Responses.ok(service.delete(idSchuljahresabschnitt, daten, true));
	}

	@Override
	public Response delete(final long idSchuljahresabschnitt, final LehrerUnterrichtDeleteRequest daten) {
		return Responses.ok(service.delete(idSchuljahresabschnitt, daten, false));
	}

}
