package de.svws_nrw.api.server;

import de.svws_nrw.controller.filter.FilterControllerFactory;
import de.svws_nrw.core.data.filter.FilterAttributeResponse;
import de.svws_nrw.core.data.filter.FilterCatalogValue;
import de.svws_nrw.core.data.filter.FilterCategoryResponse;
import de.svws_nrw.core.data.filter.FilterQueryRequest;
import de.svws_nrw.core.data.filter.FilterQueryResponse;
import de.svws_nrw.core.types.filter.FilterDomain;
import de.svws_nrw.db.utils.ApiOperationException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;


/**
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für die Filter-Metadaten (Filterkategorien und Filterattribute)
 * sowie für die Ausführung von Filterabfragen.
 */
@Path("/db/{schema}/v1/filter")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Server")
public class APIFilter {


	/**
	 * Die OpenAPI-Methode für die Abfrage einer Liste mit allen verfügbaren Filterkategorien einer Domäne.
	 *
	 * @param schema Das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param domain Der Schlüssel der Domäne, z. B. {@code schueler}
	 * @param request Der HTTP-Request
	 *
	 * @return Liste mit Filterkategorien
	 */
	@GET
	@Path("{domain}/categories")
	@Operation(
			summary = "Liefert eine Liste mit allen verfügbaren Filterkategorien einer Domäne.",
			description = """
					Liefert eine Liste mit allen verfügbaren Filterkategorien der angegebenen Domäne, z. B. schueler.
					Einer Kategorie können beliebig viele Filterattribute zugeordnet sein.
					"""
	)
	@ApiResponse(
			responseCode = "200",
			description = "Liste mit Filterkategorien der Domäne",
			content = @Content(
					mediaType = "application/json",
					array = @ArraySchema(
							schema = @Schema(
									implementation = FilterCategoryResponse.class
							)
					)
			)
	)
	@ApiResponse(
			responseCode = "403",
			description = "Der Benutzer hat keine Rechte, um die Filterkategorien der Domäne abzurufen."
	)
	@ApiResponse(
			responseCode = "404",
			description = "Es gibt keine Filterdomäne mit dem angegebenen Schlüssel."
	)
	public Response getFilterCategories(@PathParam("schema") final String schema, @PathParam("domain") final String domain,
			@Context final HttpServletRequest request) {
		final FilterDomain filterDomain = getDomain(domain);
		return FilterControllerFactory.withReadAccessByDomain(request, filterDomain)
				.getFilterCategoryController()
				.getByDomain(filterDomain);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage einer Liste mit allen verfügbaren Filterattributen einer Domäne.
	 *
	 * @param schema Das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param domain Der Schlüssel der Domäne, z. B. {@code schueler}
	 * @param request Der HTTP-Request
	 *
	 * @return Liste mit Filterattributen
	 */
	@GET
	@Path("{domain}/attributes")
	@Operation(
			summary = "Liefert eine Liste mit allen verfügbaren Filterattributen einer Domäne.",
			description = """
					Liefert eine Liste mit allen verfügbaren Filterattributen der angegebenen Domäne, z. B. schueler.
					Jedes Attribut verweist auf seine Filterkategorie und nennt seinen Typ sowie die Quelle der auswählbaren Werte.
					"""
	)
	@ApiResponse(
			responseCode = "200",
			description = "Liste mit Filterattributen der Domäne",
			content = @Content(
					mediaType = "application/json",
					array = @ArraySchema(
							schema = @Schema(
									implementation = FilterAttributeResponse.class
							)
					)
			)
	)
	@ApiResponse(
			responseCode = "403",
			description = "Der Benutzer hat keine Rechte, um die Filterattribute der Domäne abzurufen."
	)
	@ApiResponse(
			responseCode = "404",
			description = "Es gibt keine Filterdomäne mit dem angegebenen Schlüssel."
	)
	public Response getFilterAttributes(@PathParam("schema") final String schema, @PathParam("domain") final String domain,
			@Context final HttpServletRequest request) {
		final FilterDomain filterDomain = getDomain(domain);
		return FilterControllerFactory.withReadAccessByDomain(request, filterDomain)
				.getFilterAttributeController()
				.getByDomain(filterDomain);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage aller auswählbaren Werte eines Katalogs.
	 *
	 * @param schema Das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param name Der Name des Katalogs, z. B. {@code Orte}
	 * @param request Der HTTP-Request
	 *
	 * @return Liste der Werte des Katalogs
	 */
	@GET
	@Path("catalogs/{name}")
	@Operation(
			summary = "Liefert alle auswählbaren Werte eines Katalogs.",
			description = """
					Liefert alle auswählbaren Werte des Katalogs mit dem angegebenen Namen, z. B. Orte.
					Der Name entspricht der Quelle eines Filterattributs vom Typ catalog.
					Alle Kataloge werden mit demselben Schema aus ID und Bezeichnung ausgeliefert.
					"""
	)
	@ApiResponse(
			responseCode = "200",
			description = "Liste mit den Werten des Katalogs",
			content = @Content(
					mediaType = "application/json",
					array = @ArraySchema(
							schema = @Schema(
									implementation = FilterCatalogValue.class
							)
					)
			)
	)
	@ApiResponse(
			responseCode = "404",
			description = "Es gibt keinen Katalog mit dem angegebenen Namen."
	)
	public Response getFilterCatalogValues(@PathParam("schema") final String schema, @PathParam("name") final String name,
			@Context final HttpServletRequest request) {
		return FilterControllerFactory.withReadAccess(request)
				.getFilterCatalogController()
				.getByName(name);
	}

	/**
	 * Die OpenAPI-Methode für die Ausführung einer Filterabfrage auf einer Domäne.
	 *
	 * @param schema Das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param domain Der Schlüssel der Domäne, z. B. {@code schueler}
	 * @param input Die Filterabfrage mit dem Schuljahresabschnitt und den Filterbedingungen
	 * @param request Der HTTP-Request
	 *
	 * @return Die IDs der Datensätze, welche die Filterbedingungen erfüllen
	 */
	@POST
	@Path("{domain}/query")
	@Operation(
			summary = "Führt eine Filterabfrage auf einer Domäne aus und liefert die IDs der Treffer.",
			description = """
					Führt die übergebene Filterabfrage für die angegebene Domäne, z. B. schueler, im angegebenen Schuljahresabschnitt aus.
					Berücksichtigt werden alle Datensätze, die dem Schuljahresabschnitt zugeordnet sind, bei Schülern also alle Schüler mit
					Lernabschnittsdaten in diesem Abschnitt, auch wenn ihr aktueller Abschnitt ein anderer ist. Datensätze mit Löschvermerk
					werden nicht geliefert.
					Die Filterbedingungen sind in Gruppen organisiert, die ihre Bedingungen und Untergruppen mit and oder or verknüpfen.
					Eine Bedingung verweist über den Schlüssel auf ein Filterattribut und vergleicht dessen Wert mit den angegebenen Werten.
					Die Reihenfolge der IDs im Ergebnis ist nicht festgelegt.
					"""
	)
	@ApiResponse(
			responseCode = "200",
			description = "Die IDs der Datensätze, welche die Filterbedingungen erfüllen",
			content = @Content(
					mediaType = "application/json",
					schema = @Schema(
							implementation = FilterQueryResponse.class
					)
			)
	)
	@ApiResponse(
			responseCode = "400",
			description = "Die Filterabfrage ist ungültig, z. B. wegen eines unbekannten Attributes oder Komparators, "
					+ "eines nicht passenden Wertes oder einer Überschreitung der Grenzen für Verschachtelungstiefe und Anzahl der Bedingungen."
	)
	@ApiResponse(
			responseCode = "403",
			description = "Der Benutzer hat keine Rechte, um Filterabfragen auf der Domäne auszuführen."
	)
	@ApiResponse(
			responseCode = "404",
			description = "Es gibt keine Filterdomäne mit dem angegebenen Schlüssel."
	)
	public Response queryFilter(@PathParam("schema") final String schema, @PathParam("domain") final String domain,
			@RequestBody(description = "Die Filterabfrage", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = FilterQueryRequest.class))) final FilterQueryRequest input,
			@Context final HttpServletRequest request) {
		final FilterDomain filterDomain = getDomain(domain);

		return FilterControllerFactory.withReadAccessByDomain(request, filterDomain)
				.getFilterQueryController()
				.query(filterDomain, input);
	}

	/**
	 * Ermittelt die {@link FilterDomain} zu dem übergebenen Schlüssel. Die Groß- und Kleinschreibung wird dabei nicht beachtet.
	 *
	 * @param domainKey der Schlüssel der Domäne, z. B. {@code schueler}
	 *
	 * @return die {@link FilterDomain}
	 *
	 * @throws ApiOperationException mit dem Status NOT_FOUND, wenn es zu dem Schlüssel keine Domäne gibt
	 */
	private static FilterDomain getDomain(final String domainKey) throws ApiOperationException {
		final FilterDomain domain = FilterDomain.getByKey(domainKey);
		if (domain == null) {
			throw new ApiOperationException(Status.NOT_FOUND, "Die Filterdomäne '%s' ist unbekannt.".formatted(domainKey));
		}
		return domain;
	}
}
