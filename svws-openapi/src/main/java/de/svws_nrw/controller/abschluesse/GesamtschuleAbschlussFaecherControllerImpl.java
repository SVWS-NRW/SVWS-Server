package de.svws_nrw.controller.abschluesse;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.abschluesse.GesamtschuleAbschlussFaecherService;
import jakarta.ws.rs.core.Response;

/**
 * Die Implementierung für den Controller mit den Methoden für die Fächer der Prognose- bzw. Abschlussberechnung an der Gesamtschule
 */
public final class GesamtschuleAbschlussFaecherControllerImpl implements GesamtschuleAbschlussFaecherController {

	private final GesamtschuleAbschlussFaecherService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für die Fächer der Abschlussberechnung
	 */
	public GesamtschuleAbschlussFaecherControllerImpl(final GesamtschuleAbschlussFaecherService service) {
		this.service = service;
	}

	@Override
	public Response getAktuell(final long idSchueler, final boolean istQuartal) {
		return Responses.ok(service.getAktuell(idSchueler, istQuartal));
	}

	@Override
	public Response getBySchuljahresabschnitt(final long idSchueler, final long idSchuljahresabschnitt, final boolean istQuartal) {
		return Responses.ok(service.getBySchuljahresabschnitt(idSchueler, idSchuljahresabschnitt, istQuartal));
	}

}
