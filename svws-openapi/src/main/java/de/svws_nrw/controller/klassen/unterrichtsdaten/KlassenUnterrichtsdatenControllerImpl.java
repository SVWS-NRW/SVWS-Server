package de.svws_nrw.controller.klassen.unterrichtsdaten;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.klassen.unterrichtsdaten.KlassenUnterrichtsdatenService;
import jakarta.ws.rs.core.Response;

/**
 * Die Default-Implementierung des Controllers für den Unterricht der Schüler einer Klasse.
 */
public final class KlassenUnterrichtsdatenControllerImpl implements KlassenUnterrichtsdatenController {

	private final KlassenUnterrichtsdatenService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für die Unterrichtsdaten
	 */
	public KlassenUnterrichtsdatenControllerImpl(final KlassenUnterrichtsdatenService service) {
		this.service = service;
	}

	@Override
	public Response get(final long idKlasse) {
		return Responses.ok(service.getByIdKlasse(idKlasse));
	}

}
