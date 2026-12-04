package de.svws_nrw.controller.schule.katalog.entlassgrund;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundCreateRequest;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundPatchRequest;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den schulinternen Entlassgrund-Katalog
 */
public final class EntlassgrundControllerImpl implements EntlassgrundController {

	private final EntlassgrundService service;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param service {@link EntlassgrundService}
	 */
	public EntlassgrundControllerImpl(final EntlassgrundService service) {
		this.service = service;
	}

	@Override
	public Response getAll() {
		return Responses.ok(service.getAll());
	}

	@Override
	public Response create(final EntlassgrundCreateRequest request) {
		BeanValidator.validate(request);
		final var created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final EntlassgrundPatchRequest patch) {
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
