package de.svws_nrw.controller.schule.katalog.betriebsart;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartCreateRequest;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartPatchRequest;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den schulinternen Betriebsarten-Katalog
 */
public final class BetriebsartControllerImpl implements BetriebsartController {

	private final BetriebsartService service;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param service {@link BetriebsartService}
	 */
	public BetriebsartControllerImpl(final BetriebsartService service) {
		this.service = service;
	}

	@Override
	public Response getAll() {
		return Responses.ok(service.getAll());
	}

	@Override
	public Response create(final BetriebsartCreateRequest request) {
		BeanValidator.validate(request);
		final var created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final BetriebsartPatchRequest patch) {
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
