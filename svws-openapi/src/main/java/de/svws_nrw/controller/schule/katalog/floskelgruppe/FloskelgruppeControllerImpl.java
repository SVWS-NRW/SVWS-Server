package de.svws_nrw.controller.schule.katalog.floskelgruppe;

import java.util.List;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppeCreateRequest;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppePatchRequest;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppeService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Controller für den Katalog der Floskelgruppen.
 */
public final class FloskelgruppeControllerImpl implements FloskelgruppeController {

	private final FloskelgruppeService service;

	/**
	 * Initialisiert einen neuen Controller.
	 *
	 * @param service {@link FloskelgruppeService}
	 */
	public FloskelgruppeControllerImpl(final FloskelgruppeService service) {
		this.service = service;
	}

	@Override
	public Response getAll() {
		return Responses.ok(service.getAll());
	}

	@Override
	public Response create(final FloskelgruppeCreateRequest request) {
		BeanValidator.validate(request);
		final var created = service.create(request);
		return Responses.created(created);
	}

	@Override
	public Response patch(final long id, final FloskelgruppePatchRequest patch) {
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
