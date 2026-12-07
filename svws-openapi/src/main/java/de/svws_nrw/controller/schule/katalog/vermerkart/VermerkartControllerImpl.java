package de.svws_nrw.controller.schule.katalog.vermerkart;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartCreateRequest;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartPatchRequest;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den schulinternen Vermerkarten-Katalog.
 */
public final class VermerkartControllerImpl implements VermerkartController {

	private final VermerkartService service;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param service {@link VermerkartService}
	 */
	public VermerkartControllerImpl(final VermerkartService service) {
		this.service = service;
	}

	@Override
	public Response getAll() {
		return Responses.ok(service.getAll());
	}

	@Override
	public Response create(final VermerkartCreateRequest request) {
		BeanValidator.validate(request);
		final var created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final VermerkartPatchRequest patch) {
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
