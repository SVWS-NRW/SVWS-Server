package de.svws_nrw.controller.schule.schulinternefunktion;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionCreateRequest;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionPatchRequest;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der schulinternen Funktionen.
 */
public final class SchulinterneFunktionControllerImpl implements SchulinterneFunktionController {

	private final SchulinterneFunktionService service;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param service {@link SchulinterneFunktionService}
	 */
	public SchulinterneFunktionControllerImpl(final SchulinterneFunktionService service) {
		this.service = service;
	}

	@Override
	public Response getAll() {
		return Responses.ok(service.getAll());
	}

	@Override
	public Response create(final SchulinterneFunktionCreateRequest request) {
		BeanValidator.validate(request);
		final var created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final SchulinterneFunktionPatchRequest patch) {
		BeanValidator.validate(patch);
		final var updated = service.patch(id, patch);
		return Responses.ok(updated);
	}

	@Override
	public Response delete(final List<Long> ids) {
		final var deleted = service.delete(ids);
		return Responses.ok(deleted);
	}

}
