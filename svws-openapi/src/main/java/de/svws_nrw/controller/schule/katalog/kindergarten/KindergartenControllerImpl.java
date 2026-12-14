package de.svws_nrw.controller.schule.katalog.kindergarten;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenCreateRequest;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenPatchRequest;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der Kindergärten.
 */
public final class KindergartenControllerImpl implements KindergartenController {

	private final KindergartenService service;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param service {@link KindergartenService}
	 */
	public KindergartenControllerImpl(final KindergartenService service) {
		this.service = service;
	}

	@Override
	public Response getAll() {
		return Responses.ok(service.getAll());
	}

	@Override
	public Response create(final KindergartenCreateRequest request) {
		BeanValidator.validate(request);
		final var created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final KindergartenPatchRequest patch) {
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
