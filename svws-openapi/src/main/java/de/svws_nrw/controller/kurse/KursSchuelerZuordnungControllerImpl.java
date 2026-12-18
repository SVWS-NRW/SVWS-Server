package de.svws_nrw.controller.kurse;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest;
import de.svws_nrw.data.Responses;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.kurse.KursSchuelerZuordnungService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Die Implementierung des {@link KursSchuelerZuordnungController}.
 */
public final class KursSchuelerZuordnungControllerImpl implements KursSchuelerZuordnungController {

	private final KursSchuelerZuordnungService service;

	/**
	 * Erstellt einen neuen Controller.
	 *
	 * @param service   der Service für die Schülerzuordnung
	 */
	public KursSchuelerZuordnungControllerImpl(final KursSchuelerZuordnungService service) {
		this.service = service;
	}

	@Override
	public Response get(final long idKurs) {
		return Responses.ok(service.getByKursIds(List.of(idKurs)).getFirst());
	}

	@Override
	public Response assign(final long idKurs, final KursSchuelerZuordnungRequest request) {
		return Responses.ok(service.assign(Map.of(idKurs, validate(request))).getFirst());
	}

	@Override
	public Response remove(final long idKurs, final KursSchuelerZuordnungRequest request) {
		return Responses.ok(service.remove(Map.of(idKurs, validate(request))).getFirst());
	}

	@Override
	public Response setKursart(final long idKurs, final KursSchuelerZuordnungRequest request) {
		return Responses.ok(service.setKursart(Map.of(idKurs, validate(request))).getFirst());
	}

	@Override
	public Response getMultiple(final List<Long> idsKurse) {
		if ((idsKurse == null) || idsKurse.stream().anyMatch(Objects::isNull)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Liste der Kurse ist ungültig.");
		}
		return Responses.ok(service.getByKursIds(idsKurse));
	}

	@Override
	public Response assignMultiple(final List<KursSchuelerZuordnungRequest> requests) {
		return Responses.ok(service.assign(validateMultiple(requests)));
	}

	@Override
	public Response removeMultiple(final List<KursSchuelerZuordnungRequest> requests) {
		return Responses.ok(service.remove(validateMultiple(requests)));
	}

	@Override
	public Response setKursartMultiple(final List<KursSchuelerZuordnungRequest> requests) {
		return Responses.ok(service.setKursart(validateMultiple(requests)));
	}

	private static KursSchuelerZuordnungRequest validate(final KursSchuelerZuordnungRequest request) {
		if ((request == null) || request.idsSchueler.stream().anyMatch(id -> id == null)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Liste der Schüler ist ungültig.");
		}
		return request;
	}

	/**
	 * Prüft die Anfragen für mehrere Kurse und ordnet sie der ID ihres Kurses zu.
	 *
	 * @param requests   die Anfragen
	 *
	 * @return die Anfragen je ID des Kurses in der Reihenfolge der Liste
	 *
	 * @throws ApiOperationException   (BAD_REQUEST) wenn die Liste oder eine Anfrage ungültig ist oder ein Kurs mehrfach vorkommt
	 */
	private static Map<Long, KursSchuelerZuordnungRequest> validateMultiple(final List<KursSchuelerZuordnungRequest> requests) {
		if (requests == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Liste der Anfragen ist ungültig.");
		}
		final Map<Long, KursSchuelerZuordnungRequest> result = new LinkedHashMap<>();
		for (final KursSchuelerZuordnungRequest request : requests) {
			if (result.put(validate(request).idKurs, request) != null) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Der Kurs mit der ID %d kommt mehrfach vor.".formatted(request.idKurs));
			}
		}
		return result;
	}

}
