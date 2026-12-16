package de.svws_nrw.controller.kurse;

import java.util.List;
import java.util.Map;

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

	private static KursSchuelerZuordnungRequest validate(final KursSchuelerZuordnungRequest request) {
		if ((request == null) || request.idsSchueler.stream().anyMatch(id -> id == null)) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Liste der Schüler ist ungültig.");
		}
		return request;
	}

}
