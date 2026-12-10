package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtsdatenService;
import jakarta.ws.rs.core.Response;

/**
 * Die Default-Implementierung des Controllers für die Unterrichtsdaten von Lehrkräften.
 */
public final class LehrerUnterrichtsdatenControllerImpl implements LehrerUnterrichtsdatenController {

	private final LehrerUnterrichtsdatenService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für die Unterrichtsdaten
	 */
	public LehrerUnterrichtsdatenControllerImpl(final LehrerUnterrichtsdatenService service) {
		this.service = service;
	}

	@Override
	public Response get(final long idLehrer, final long idSchuljahresabschnitt) {
		return Responses.ok(service.getByIdLehrer(idLehrer, idSchuljahresabschnitt));
	}

	@Override
	public Response getList(final List<Long> idsLehrer, final long idSchuljahresabschnitt) {
		return Responses.ok(service.getByIdsLehrer(idsLehrer, idSchuljahresabschnitt));
	}

	@Override
	public Response getAll(final long idSchuljahresabschnitt) {
		return Responses.ok(service.getAll(idSchuljahresabschnitt));
	}

}
