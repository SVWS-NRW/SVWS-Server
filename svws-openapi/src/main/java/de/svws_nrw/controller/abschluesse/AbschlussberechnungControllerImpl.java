package de.svws_nrw.controller.abschluesse;

import java.util.List;
import java.util.Objects;

import de.svws_nrw.core.data.abschluss.AbschlussberechnungRequest;
import de.svws_nrw.data.Responses;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.abschluesse.AbschlussberechnungService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Die Implementierung für den Controller mit den Methoden für die Abschlussberechnung
 */
public final class AbschlussberechnungControllerImpl implements AbschlussberechnungController {

	private final AbschlussberechnungService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für die Abschlussberechnung
	 */
	public AbschlussberechnungControllerImpl(final AbschlussberechnungService service) {
		this.service = service;
	}

	@Override
	public Response getFaecher(final long idSchueler, final long idSchuljahresabschnitt) {
		return Responses.ok(service.getFaecher(List.of(idSchueler), idSchuljahresabschnitt).getFirst());
	}

	@Override
	public Response getFaecherMultiple(final List<Long> idsSchueler, final long idSchuljahresabschnitt) {
		validateIds(idsSchueler);
		return Responses.ok(service.getFaecher(idsSchueler, idSchuljahresabschnitt));
	}

	@Override
	public Response berechneMultiple(final AbschlussberechnungRequest request, final long idSchuljahresabschnitt) {
		validateIds((request == null) ? null : request.idsSchueler);
		return Responses.ok(service.berechne(request, idSchuljahresabschnitt));
	}

	private static void validateIds(final List<Long> idsSchueler) {
		if ((idsSchueler == null) || idsSchueler.stream().anyMatch(Objects::isNull)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Liste der Schüler ist ungültig.");
		}
	}

}
