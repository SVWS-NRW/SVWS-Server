package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartRequest;
import de.svws_nrw.data.Responses;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtKursartService;
import jakarta.ws.rs.core.Response;

/**
 * Die Default-Implementierung des Controllers für das Ändern der Kursart eines Klassenunterrichts.
 */
public final class LehrerUnterrichtKursartControllerImpl implements LehrerUnterrichtKursartController {

	private final LehrerUnterrichtKursartService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für das Ändern der Kursart
	 */
	public LehrerUnterrichtKursartControllerImpl(final LehrerUnterrichtKursartService service) {
		this.service = service;
	}

	@Override
	public Response check(final long idSchuljahresabschnitt, final LehrerUnterrichtKursartRequest daten) {
		return Responses.ok(service.patch(idSchuljahresabschnitt, daten, true));
	}

	@Override
	public Response patch(final long idSchuljahresabschnitt, final LehrerUnterrichtKursartRequest daten) {
		return Responses.ok(service.patch(idSchuljahresabschnitt, daten, false));
	}

}
