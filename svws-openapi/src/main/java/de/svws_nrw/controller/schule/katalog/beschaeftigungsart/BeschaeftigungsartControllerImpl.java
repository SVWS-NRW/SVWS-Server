package de.svws_nrw.controller.schule.katalog.beschaeftigungsart;

import java.util.List;

import de.svws_nrw.core.data.SimpleOperationResponse;
import de.svws_nrw.core.data.schule.Beschaeftigungsart;
import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartCreateRequest;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartPatchRequest;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den schulinternen Beschäftigungsart-Katalog
 */
public final class BeschaeftigungsartControllerImpl implements BeschaeftigungsartController {

	private final BeschaeftigungsartService service;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param service {@link BeschaeftigungsartService}
	 */
	public BeschaeftigungsartControllerImpl(final BeschaeftigungsartService service) {
		this.service = service;
	}

	@Override
	public Response getAll() {
		final var daten = service.getAll();

		return Responses.ok(daten);
	}

	@Override
	public Response create(final BeschaeftigungsartCreateRequest request) {
		BeanValidator.validate(request);
		final var created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final BeschaeftigungsartPatchRequest patch) {
		BeanValidator.validate(patch);
		final Beschaeftigungsart updated = service.patch(id, patch);
		return Responses.ok(updated);
	}

	@Override
	public Response delete(final List<Long> ids) {
		final List<SimpleOperationResponse> deleted = service.delete(ids);
		return Responses.ok(deleted);
	}

}
