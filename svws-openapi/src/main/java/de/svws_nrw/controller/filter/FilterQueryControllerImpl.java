package de.svws_nrw.controller.filter;

import de.svws_nrw.core.data.filter.FilterQueryRequest;
import de.svws_nrw.core.types.filter.FilterDomain;
import de.svws_nrw.data.Responses;
import de.svws_nrw.service.filter.FilterQueryService;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response;

/**
 * Die Implementierung des {@link FilterQueryController}.
 */
public final class FilterQueryControllerImpl implements FilterQueryController {

	private final FilterQueryService service;

	/**
	 * Erzeugt einen neuen Controller.
	 *
	 * @param service der Service für die Ausführung der Filterabfragen
	 */
	public FilterQueryControllerImpl(final FilterQueryService service) {
		this.service = service;
	}

	@Override
	public Response query(final FilterDomain domain, final FilterQueryRequest request) {
		BeanValidator.validate(request);

		return Responses.ok(service.query(domain, request));
	}

}
