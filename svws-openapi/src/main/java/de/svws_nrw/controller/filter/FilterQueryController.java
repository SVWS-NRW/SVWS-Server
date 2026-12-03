package de.svws_nrw.controller.filter;

import de.svws_nrw.core.data.filter.FilterQueryRequest;
import de.svws_nrw.core.types.filter.FilterDomain;
import jakarta.ws.rs.core.Response;

/**
 * Der Controller für die Ausführung von Filterabfragen. Er enthält keine Fachlogik, sondern validiert den Request und delegiert an den Service.
 */
public interface FilterQueryController {

	/**
	 * Führt die Filterabfrage für die übergebene Domain aus.
	 *
	 * @param domain die Filterdomain, auf die sich die Abfrage bezieht
	 * @param request die Filterabfrage
	 *
	 * @return die Response mit den IDs der Datensätze, welche die Filterbedingungen erfüllen
	 */
	Response query(FilterDomain domain, FilterQueryRequest request);

}
