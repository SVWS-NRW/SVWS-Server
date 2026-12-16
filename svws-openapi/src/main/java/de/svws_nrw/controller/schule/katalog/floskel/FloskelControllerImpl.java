package de.svws_nrw.controller.schule.katalog.floskel;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.katalog.floskel.FloskelCreateRequest;
import de.svws_nrw.service.schule.katalog.floskel.FloskelPatchRequest;
import de.svws_nrw.service.schule.katalog.floskel.FloskelService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der Floskeln.
 */
public final class FloskelControllerImpl implements FloskelController {

	private final FloskelService service;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param service {@link FloskelService}
	 */
	public FloskelControllerImpl(final FloskelService service) {
		this.service = service;
	}

	@Override
	public Response getAll() {
		return Responses.ok(service.getAll());
	}

	@Override
	public Response create(final FloskelCreateRequest request) {
		BeanValidator.validate(request);
		final var created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final FloskelPatchRequest patch) {
		BeanValidator.validate(patch);
		final var patched = service.patch(id, patch);
		return Responses.ok(patched);
	}

	@Override
	public Response delete(final List<Long> ids) {
		final var deleted = service.delete(ids);
		return Responses.ok(deleted);
	}

}
