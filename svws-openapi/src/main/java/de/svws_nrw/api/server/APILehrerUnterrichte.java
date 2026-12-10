package de.svws_nrw.api.server;

import java.util.List;

import de.svws_nrw.controller.lehrer.LehrerControllerFactory;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateResponse;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtsdaten;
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
import org.jboss.resteasy.annotations.GZIP;

/**
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für den Zugriff auf die Unterrichtsdaten von Lehrern
 * und das Anlegen von Unterricht für Lehrer.
 * Ein Zugriff erfolgt über den Pfad https://{hostname}/db/{schema}/lehrer/unterrichtsdaten/.
 */
@Path("/db/{schema}/lehrer/unterrichtsdaten")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Server")
public class APILehrerUnterrichte {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public APILehrerUnterrichte() {
		// leer
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Unterrichtsdaten eines Lehrers in einem Schuljahresabschnitt.
	 *
	 * @param schema      das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id          die ID des Lehrers
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die Unterrichtsdaten des Lehrers
	 */
	@GET
	@GZIP
	@Path("/{abschnitt : \\d+}/{id : \\d+}")
	@Operation(summary = "Liefert die Unterrichtsdaten eines Lehrers in einem Schuljahresabschnitt.",
			description = "Liefert die Klassen, Kurse, Lernabschnitte und Leistungsdaten zum Unterricht des Lehrers in dem Schuljahresabschnitt "
					+ "sowie seine Abteilungs- und Schulleitungsfunktionen. Dabei wird geprüft, ob der SVWS-Benutzer die notwendigen "
					+ "Berechtigungen zum Ansehen von Lehrerpersonaldaten und der Unterrichtsverteilung besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Unterrichtsdaten des Lehrers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LehrerUnterrichtsdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Unterrichtsdaten von Lehrern anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Lehrer oder kein Schuljahresabschnitt mit der angegebenen ID gefunden")
	public Response getLehrerUnterrichtsdaten(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@PathParam("abschnitt") final long abschnitt, @Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtsdatenReadAccessDev(request)
				.getLehrerUnterrichtsdatenController()
				.get(id, abschnitt);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Unterrichtsdaten mehrerer Lehrer in einem Schuljahresabschnitt.
	 *
	 * @param schema      das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param ids         die IDs der Lehrer
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die Unterrichtsdaten der Lehrer
	 */
	@POST
	@GZIP
	@Path("/{abschnitt : \\d+}/multiple")
	@Operation(summary = "Liefert die Unterrichtsdaten mehrerer Lehrer in einem Schuljahresabschnitt.",
			description = "Liefert die Klassen, Kurse, Lernabschnitte und Leistungsdaten zum Unterricht der Lehrer in dem Schuljahresabschnitt "
					+ "sowie ihre Abteilungs- und Schulleitungsfunktionen. Daten, die mehrere Lehrer betreffen, sind nur einmal enthalten. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendigen Berechtigungen zum Ansehen von Lehrerpersonaldaten und der "
					+ "Unterrichtsverteilung besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Unterrichtsdaten der Lehrer",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LehrerUnterrichtsdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Unterrichtsdaten von Lehrern anzusehen.")
	@ApiResponse(responseCode = "404", description = "Ein Lehrer oder der Schuljahresabschnitt wurde nicht gefunden")
	public Response getLehrerUnterrichtsdatenMultiple(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Die IDs der Lehrer", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtsdatenReadAccessDev(request)
				.getLehrerUnterrichtsdatenController()
				.getList(ids, abschnitt);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Unterrichtsdaten aller Lehrer in einem Schuljahresabschnitt.
	 *
	 * @param schema      das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die Unterrichtsdaten aller Lehrer
	 */
	@GET
	@GZIP
	@Path("/{abschnitt : \\d+}")
	@Operation(summary = "Liefert die Unterrichtsdaten aller Lehrer in einem Schuljahresabschnitt.",
			description = "Liefert die Klassen, Kurse, Lernabschnitte und Leistungsdaten zum Unterricht aller Lehrer in dem Schuljahresabschnitt "
					+ "sowie ihre Abteilungs- und Schulleitungsfunktionen. Dabei wird geprüft, ob der SVWS-Benutzer die notwendigen "
					+ "Berechtigungen zum Ansehen von Lehrerpersonaldaten und der Unterrichtsverteilung besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Unterrichtsdaten aller Lehrer",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LehrerUnterrichtsdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Unterrichtsdaten von Lehrern anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schuljahresabschnitt mit der angegebenen ID gefunden")
	public Response getLehrerUnterrichtsdatenAlle(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtsdatenReadAccessDev(request)
				.getLehrerUnterrichtsdatenController()
				.getAll(abschnitt);
	}


	/**
	 * Die OpenAPI-Methode für die Prüfung, für welche Schüler ein Unterricht einer Lehrkraft angelegt würde.
	 *
	 * @param schema      das Datenbankschema
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param daten       die Daten des Unterrichts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Prüfung
	 */
	@POST
	@Path("/{abschnitt : \\d+}/unterricht/check")
	@Operation(summary = "Prüft, für welche Schüler ein Unterricht einer Lehrkraft angelegt würde.",
			description = "Prüft, für welche Schüler der Unterricht angelegt würde, ohne Daten anzulegen. "
					+ "Für jeden Schüler werden Leistungsdaten in seinem Lernabschnitt mit der Wechselnummer 0 im Schuljahresabschnitt angelegt. Schüler ohne einen solchen Lernabschnitt und Schüler, die bereits Leistungsdaten zu dem Unterricht haben (Klassenunterricht: im Fach ohne Kurs, Kursunterricht: zu dem Kurs), werden übersprungen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Das Ergebnis der Prüfung",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LehrerUnterrichtCreateResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten des Unterrichts sind ungültig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt, die Lehrkraft oder der Kurs wurde nicht gefunden.")
	public Response checkLehrerUnterricht(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Die Daten des Unterrichts", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = LehrerUnterrichtCreateRequest.class))) final LehrerUnterrichtCreateRequest daten,
			@Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtCreateAccessDev(request)
				.getLehrerUnterrichtCreateController()
				.check(abschnitt, daten);
	}


	/**
	 * Die OpenAPI-Methode für das Anlegen eines Unterrichts einer Lehrkraft für mehrere Schüler.
	 *
	 * @param schema      das Datenbankschema
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param daten       die Daten des Unterrichts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis mit den angelegten Leistungsdaten
	 */
	@POST
	@Path("/{abschnitt : \\d+}/unterricht/create")
	@Operation(summary = "Legt einen Unterricht einer Lehrkraft für mehrere Schüler an.",
			description = "Legt den Unterricht für die Schüler in einer Transaktion an. "
					+ "Für jeden Schüler werden Leistungsdaten in seinem Lernabschnitt mit der Wechselnummer 0 im Schuljahresabschnitt angelegt. Schüler ohne einen solchen Lernabschnitt und Schüler, die bereits Leistungsdaten zu dem Unterricht haben (Klassenunterricht: im Fach ohne Kurs, Kursunterricht: zu dem Kurs), werden übersprungen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Der Unterricht wurde angelegt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LehrerUnterrichtCreateResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten des Unterrichts sind ungültig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt, die Lehrkraft oder der Kurs wurde nicht gefunden.")
	@ApiResponse(responseCode = "409", description = "Daten für die Leistungsdaten (z.B. Fächer) wurden nicht gefunden.")
	public Response addLehrerUnterricht(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Die Daten des Unterrichts", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = LehrerUnterrichtCreateRequest.class))) final LehrerUnterrichtCreateRequest daten,
			@Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtCreateAccessDev(request)
				.getLehrerUnterrichtCreateController()
				.create(abschnitt, daten);
	}

}
