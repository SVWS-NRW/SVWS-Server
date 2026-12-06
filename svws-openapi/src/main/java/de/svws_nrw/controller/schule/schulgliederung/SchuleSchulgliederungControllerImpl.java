package de.svws_nrw.controller.schule.schulgliederung;

import java.util.List;

import de.svws_nrw.asd.data.schule.SchuleSchulgliederung;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungCreateRequest;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungPatchRequest;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Die Implementierung des Controllers für die an der Schule vorhandenen Schulgliederungen.
 */
public final class SchuleSchulgliederungControllerImpl implements SchuleSchulgliederungController {

	private final SchuleSchulgliederungService service;

	/**
	 * Initialisiert einen neuen Controller
	 *
	 * @param service   der Service für die Schulgliederungen der Schule
	 */
	public SchuleSchulgliederungControllerImpl(final SchuleSchulgliederungService service) {
		this.service = service;
	}

	@Override
	public Response create(final SchuleSchulgliederungCreateRequest request) {
		BeanValidator.validate(request);
		final SchuleSchulgliederung created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final SchuleSchulgliederungPatchRequest patch) {
		BeanValidator.validate(patch);
		final SchuleSchulgliederung updated = service.patch(id, patch);
		return Responses.ok(updated);
	}

	@Override
	public Response delete(final List<Long> ids) {
		final List<LongIdOperationResponse> deleted = service.deleteMultiple(ids);
		return Responses.ok(deleted);
	}

}
