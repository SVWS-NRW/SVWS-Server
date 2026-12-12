package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtLehrerRequest;
import de.svws_nrw.data.Responses;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtLehrerService;
import jakarta.ws.rs.core.Response;

/**
 * Die Default-Implementierung des Controllers für das Austragen einer Lehrkraft aus einem Unterricht bzw. ihr Ersetzen.
 */
public final class LehrerUnterrichtLehrerControllerImpl implements LehrerUnterrichtLehrerController {

	private final LehrerUnterrichtLehrerService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für das Austragen bzw. Ersetzen der Lehrkraft
	 */
	public LehrerUnterrichtLehrerControllerImpl(final LehrerUnterrichtLehrerService service) {
		this.service = service;
	}

	@Override
	public Response patch(final long idSchuljahresabschnitt, final LehrerUnterrichtLehrerRequest daten) {
		service.patch(idSchuljahresabschnitt, daten);
		return Responses.noContent();
	}

}
