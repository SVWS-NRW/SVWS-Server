package de.svws_nrw.controller.schueler.telefon;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonCreateRequest;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonPatchRequest;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Die Implementierung des Controllers für die Telefoneinträge der Schüler.
 */
public final class SchuelerTelefonControllerImpl implements SchuelerTelefonController {

	private final SchuelerTelefonService service;

	/**
	 * Erstellt einen neuen Controller mit dem angegebenen Service.
	 *
	 * @param service   der Service für die Telefoneinträge der Schüler
	 */
	public SchuelerTelefonControllerImpl(final SchuelerTelefonService service) {
		this.service = service;
	}

	@Override
	public Response getListBySchuelerId(final long idSchueler) {
		return Responses.ok(service.getListBySchuelerId(idSchueler));
	}

	@Override
	public Response getById(final long id) {
		return Responses.ok(service.getById(id));
	}

	@Override
	public Response create(final long idSchueler, final SchuelerTelefonCreateRequest request) {
		BeanValidator.validate(request);
		return Responses.created(service.create(idSchueler, request));
	}

	@Override
	public Response patch(final long id, final SchuelerTelefonPatchRequest patch) {
		BeanValidator.validate(patch);
		return Responses.ok(service.patch(id, patch));
	}

	@Override
	public Response deleteMultiple(final List<Long> ids) {
		return Responses.ok(service.deleteMultiple(ids));
	}

}
