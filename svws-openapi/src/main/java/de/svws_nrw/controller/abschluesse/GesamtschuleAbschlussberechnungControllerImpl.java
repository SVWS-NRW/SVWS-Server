package de.svws_nrw.controller.abschluesse;

import java.util.Objects;

import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.data.Responses;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.abschluesse.GesamtschuleAbschlussberechnungService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Die Implementierung für den Controller mit den Methoden für die Abschlussberechnung an der Gesamtschule anhand übergebener Fächer
 */
public final class GesamtschuleAbschlussberechnungControllerImpl implements GesamtschuleAbschlussberechnungController {

	private final GesamtschuleAbschlussberechnungService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für die Abschlussberechnung
	 */
	public GesamtschuleAbschlussberechnungControllerImpl(final GesamtschuleAbschlussberechnungService service) {
		this.service = service;
	}

	@Override
	public Response berechneHA9(final AbschlussFaecher faecher) {
		validate(faecher);
		return Responses.ok(service.berechneHA9(faecher));
	}

	@Override
	public Response berechneHA10(final AbschlussFaecher faecher) {
		validate(faecher);
		return Responses.ok(service.berechneHA10(faecher));
	}

	@Override
	public Response berechneMSA(final AbschlussFaecher faecher) {
		validate(faecher);
		return Responses.ok(service.berechneMSA(faecher));
	}

	@Override
	public Response berechneMSAQ(final AbschlussFaecher faecher) {
		validate(faecher);
		return Responses.ok(service.berechneMSAQ(faecher));
	}

	@Override
	public Response berechnePrognose(final AbschlussFaecher faecher) {
		validate(faecher);
		return Responses.ok(service.berechnePrognose(faecher));
	}

	private static void validate(final AbschlussFaecher faecher) {
		if (faecher == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Es wurden keine Fächer für die Abschlussberechnung übergeben.");
		}
		if ((faecher.faecher != null) && faecher.faecher.stream().anyMatch(Objects::isNull)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Liste der Fächer für die Abschlussberechnung ist ungültig.");
		}
	}

}
