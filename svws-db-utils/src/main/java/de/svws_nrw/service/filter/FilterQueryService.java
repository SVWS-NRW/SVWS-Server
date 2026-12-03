package de.svws_nrw.service.filter;

import java.util.Objects;

import de.svws_nrw.core.data.filter.FilterQueryRequest;
import de.svws_nrw.core.data.filter.FilterQueryResponse;
import de.svws_nrw.core.types.filter.FilterDomain;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.filter.FilterEntityDescriptor;
import de.svws_nrw.repo.filter.FilterQueryRepository;
import jakarta.ws.rs.core.Response.Status;

/**
 * Service für die Ausführung von Filterabfragen. Er validiert die Anfrage, übersetzt sie in das interne Filtermodell und liefert die IDs
 * der Datensätze, welche die Filterbedingungen erfüllen.
 */
public final class FilterQueryService {

	private final FilterRegistry filterRegistry;
	private final FilterQueryRepository repository;
	private final FilterQueryTranslator translator;

	/**
	 * Erzeugt einen neuen Service.
	 *
	 * @param filterRegistry die Registry mit den Filterattributen und den Entity-Zuordnungen
	 * @param repository das Repository zur Ausführung der Filterabfragen
	 *
	 * @throws NullPointerException wenn einer der Parameter {@code null} ist
	 */
	FilterQueryService(final FilterRegistry filterRegistry, final FilterQueryRepository repository) {
		this.filterRegistry = Objects.requireNonNull(filterRegistry, "Die FilterRegistry darf nicht null sein.");
		this.repository = Objects.requireNonNull(repository, "Das FilterQueryRepository darf nicht null sein.");
		this.translator = new FilterQueryTranslator(filterRegistry);
	}

	/**
	 * Führt die Filterabfrage für die übergebene Domäne aus.
	 *
	 * @param domain die Filterdomäne, z. B. {@link FilterDomain#SCHUELER}
	 * @param request die Filterabfrage
	 *
	 * @return die IDs der Datensätze, welche die Filterbedingungen erfüllen
	 *
	 * @throws NullPointerException wenn die Domäne {@code null} ist
	 */
	public FilterQueryResponse query(final FilterDomain domain, final FilterQueryRequest request) {
		Objects.requireNonNull(domain, "Die Domäne darf nicht null sein.");
		final var descriptor = getEntityDescriptor(domain);
		final var query = translator.translate(domain, descriptor, request);
		final var response = new FilterQueryResponse();
		response.ids = repository.findIds(descriptor, query);

		return response;
	}

	private FilterEntityDescriptor getEntityDescriptor(final FilterDomain domain) {
		return filterRegistry.getEntityDescriptor(domain)
				.orElseThrow(() -> new ApiOperationException(Status.INTERNAL_SERVER_ERROR,
						"Für die Filterdomäne '%s' ist keine Entity für Filterabfragen konfiguriert.".formatted(domain.getKey())));
	}
}
