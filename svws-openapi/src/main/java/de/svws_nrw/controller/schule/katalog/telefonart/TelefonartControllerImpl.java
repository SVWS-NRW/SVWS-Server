package de.svws_nrw.controller.schule.katalog.telefonart;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartCreateRequest;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartPatchRequest;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der Telefonarten.
 */
public final class TelefonartControllerImpl implements TelefonartController {

	private final TelefonartService service;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param service {@link TelefonartService}
	 */
	public TelefonartControllerImpl(final TelefonartService service) {
		this.service = service;
	}

	@Override
	public Response getAll() {
		return Responses.ok(service.getAll());
	}

	@Override
	public Response create(final TelefonartCreateRequest request) {
		BeanValidator.validate(request);
		final var created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final TelefonartPatchRequest patch) {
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
