package de.svws_nrw.api.server;

import java.util.List;

import de.svws_nrw.controller.lehrer.LehrerControllerFactory;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateResponse;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteResponse;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartResponse;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtLehrerRequest;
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
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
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
		return LehrerControllerFactory.withUnterrichtsdatenReadAccessStable(request)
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
		return LehrerControllerFactory.withUnterrichtsdatenReadAccessStable(request)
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
		return LehrerControllerFactory.withUnterrichtsdatenReadAccessStable(request)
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
		return LehrerControllerFactory.withUnterrichtCreateAccessStable(request)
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
		return LehrerControllerFactory.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtCreateController()
				.create(abschnitt, daten);
	}


	/**
	 * Die OpenAPI-Methode für das Austragen einer Lehrkraft aus einem Unterricht bzw. ihr Ersetzen durch eine andere Lehrkraft.
	 *
	 * @param schema      das Datenbankschema
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param daten       die Daten zum Austragen bzw. Ersetzen
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort
	 */
	@PATCH
	@Path("/{abschnitt : \\d+}/unterricht/lehrer")
	@Operation(summary = "Trägt eine Lehrkraft aus einem Unterricht aus oder ersetzt sie durch eine andere Lehrkraft.",
			description = "Trägt die Lehrkraft in einer Transaktion aus dem Klassen- bzw. Kursunterricht aus oder ersetzt sie, die Leistungsdaten und der Kurs bleiben bestehen. "
					+ "Bei Klassenunterricht werden die Leistungsdaten ohne Kurs in Fach und Kursart der Schüler der Klasse geändert, bei Kursunterricht die "
					+ "Kursleitung bzw. weitere Lehrkraft im Kurs und die Leistungsdaten des Kurses, in denen die Lehrkraft eingetragen ist. Beim Austragen einer "
					+ "Zusatzkraft werden auch ihre Wochenstunden zurückgesetzt. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern "
					+ "von Leistungsdaten und bei Änderungen am Kurs zum Ändern der Unterrichtsverteilung besitzt.")
	@ApiResponse(responseCode = "204", description = "Die Lehrkraft wurde ausgetragen bzw. ersetzt.")
	@ApiResponse(responseCode = "400", description = "Die Daten sind ungültig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten bzw. Kurse zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt, eine Lehrkraft oder der Kurs wurde nicht gefunden oder die Lehrkraft ist nicht in dem Unterricht eingetragen.")
	@ApiResponse(responseCode = "409", description = "Die neue Lehrkraft ist bereits in dem Unterricht eingetragen.")
	public Response patchLehrerUnterrichtLehrer(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Die Daten zum Austragen bzw. Ersetzen", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = LehrerUnterrichtLehrerRequest.class))) final LehrerUnterrichtLehrerRequest daten,
			@Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtLehrerController()
				.patch(abschnitt, daten);
	}


	/**
	 * Die OpenAPI-Methode für die Prüfung, bei welchen Schülern die Kursart eines Klassenunterrichts geändert würde.
	 *
	 * @param schema      das Datenbankschema
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param daten       die Daten zum Ändern der Kursart
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Prüfung
	 */
	@POST
	@Path("/{abschnitt : \\d+}/unterricht/kursart/check")
	@Operation(summary = "Prüft, bei welchen Schülern die Kursart eines Klassenunterrichts geändert würde.",
			description = "Prüft, bei welchen Schülern die Kursart geändert würde, ohne etwas zu ändern. "
					+ "Betroffen sind die Leistungsdaten ohne Kurs in Fach und Kursart der Schüler der Klasse, in denen die Lehrkraft Fachlehrer ist. Schüler, die das "
					+ "Fach in anderen Leistungsdaten bereits mit der neuen Kursart belegt haben, werden übersprungen. In der gymnasialen Oberstufe ist die Änderung "
					+ "nicht möglich. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Das Ergebnis der Prüfung",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LehrerUnterrichtKursartResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten sind ungültig, die Kursart ist nicht zulässig oder der Unterricht gehört zur gymnasialen Oberstufe.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt oder der Unterricht wurde nicht gefunden.")
	public Response checkLehrerUnterrichtKursart(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Die Daten zum Ändern der Kursart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = LehrerUnterrichtKursartRequest.class))) final LehrerUnterrichtKursartRequest daten,
			@Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtKursartController()
				.check(abschnitt, daten);
	}


	/**
	 * Die OpenAPI-Methode für das Ändern der Kursart eines Klassenunterrichts.
	 *
	 * @param schema      das Datenbankschema
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param daten       die Daten zum Ändern der Kursart
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis mit den geänderten und den übersprungenen Schülern
	 */
	@PATCH
	@Path("/{abschnitt : \\d+}/unterricht/kursart")
	@Operation(summary = "Ändert die Kursart eines Klassenunterrichts.",
			description = "Ändert die Kursart in einer Transaktion. "
					+ "Betroffen sind die Leistungsdaten ohne Kurs in Fach und Kursart der Schüler der Klasse, in denen die Lehrkraft Fachlehrer ist. Schüler, die das "
					+ "Fach in anderen Leistungsdaten bereits mit der neuen Kursart belegt haben, werden übersprungen. In der gymnasialen Oberstufe ist die Änderung "
					+ "nicht möglich. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Kursart wurde geändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LehrerUnterrichtKursartResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten sind ungültig, die Kursart ist nicht zulässig oder der Unterricht gehört zur gymnasialen Oberstufe.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt oder der Unterricht wurde nicht gefunden.")
	public Response patchLehrerUnterrichtKursart(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Die Daten zum Ändern der Kursart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = LehrerUnterrichtKursartRequest.class))) final LehrerUnterrichtKursartRequest daten,
			@Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtKursartController()
				.patch(abschnitt, daten);
	}


	/**
	 * Die OpenAPI-Methode für die Prüfung, welche Leistungsdaten beim Entfernen eines Unterrichts einer Lehrkraft entfernt würden.
	 *
	 * @param schema      das Datenbankschema
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param daten       die Daten des Unterrichts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Prüfung
	 */
	@POST
	@Path("/{abschnitt : \\d+}/unterricht/delete/check")
	@Operation(summary = "Prüft, welche Leistungsdaten beim Entfernen eines Unterrichts einer Lehrkraft entfernt würden.",
			description = "Prüft, welche Leistungsdaten entfernt würden und bei welchen Schülern bereits Daten erfasst sind, ohne etwas zu entfernen. "
					+ "Bei Klassenunterricht des Fachlehrers werden die Leistungsdaten ohne Kurs in Fach und Kursart der Schüler der Klasse entfernt, in denen die Lehrkraft Fachlehrer ist (bei allen oder nur bei den angegebenen Schülern), "
					+ "bei Kursunterricht der Kursleitung die Leistungsdaten aller Schüler des Kurses und der Kurs. Sind bei Schülern bereits Daten erfasst (Note, Quartalsnote, Note des "
					+ "Berufsabschlusses, benotete Teilleistungen, fachbezogene Bemerkungen, Mahnung oder Fehlstunden), so wird nichts entfernt. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von "
					+ "Leistungsdaten und bei Kursunterricht zum Ändern der Unterrichtsverteilung besitzt.")
	@ApiResponse(responseCode = "200", description = "Das Ergebnis der Prüfung",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LehrerUnterrichtDeleteResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten des Unterrichts sind ungültig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten bzw. Kurse zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt, die Lehrkraft oder der Kurs wurde nicht gefunden oder die Lehrkraft ist nicht Fachlehrer bzw. Kursleitung des Unterrichts oder ein angegebener Schüler hat ihn nicht.")
	@ApiResponse(responseCode = "409", description = "Zu dem Kurs gehören Schüler anderer Klassen als der angegebenen.")
	public Response checkDeleteLehrerUnterricht(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Die Daten des Unterrichts", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = LehrerUnterrichtDeleteRequest.class))) final LehrerUnterrichtDeleteRequest daten,
			@Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtDeleteController()
				.check(abschnitt, daten);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen eines Unterrichts einer Lehrkraft.
	 *
	 * @param schema      das Datenbankschema
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param daten       die Daten des Unterrichts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis mit den entfernten Leistungsdaten
	 */
	@DELETE
	@Path("/{abschnitt : \\d+}/unterricht/delete")
	@Operation(summary = "Entfernt einen Unterricht einer Lehrkraft.",
			description = "Entfernt den Unterricht in einer Transaktion. "
					+ "Bei Klassenunterricht des Fachlehrers werden die Leistungsdaten ohne Kurs in Fach und Kursart der Schüler der Klasse entfernt, in denen die Lehrkraft Fachlehrer ist (bei allen oder nur bei den angegebenen Schülern), "
					+ "bei Kursunterricht der Kursleitung die Leistungsdaten aller Schüler des Kurses und der Kurs. Sind bei Schülern bereits Daten erfasst (Note, Quartalsnote, Note des "
					+ "Berufsabschlusses, benotete Teilleistungen, fachbezogene Bemerkungen, Mahnung oder Fehlstunden), so wird nichts entfernt. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von "
					+ "Leistungsdaten und bei Kursunterricht zum Ändern der Unterrichtsverteilung besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Unterricht wurde entfernt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LehrerUnterrichtDeleteResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten des Unterrichts sind ungültig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten bzw. Kurse zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt, die Lehrkraft oder der Kurs wurde nicht gefunden oder die Lehrkraft ist nicht Fachlehrer bzw. Kursleitung des Unterrichts oder ein angegebener Schüler hat ihn nicht.")
	@ApiResponse(responseCode = "409", description = "Bei Schülern sind in dem Unterricht bereits Noten, Bemerkungen, Mahnungen oder Fehlstunden erfasst. Oder zu dem Kurs gehören Schüler anderer Klassen als der angegebenen.")
	public Response deleteLehrerUnterricht(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Die Daten des Unterrichts", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = LehrerUnterrichtDeleteRequest.class))) final LehrerUnterrichtDeleteRequest daten,
			@Context final HttpServletRequest request) {
		return LehrerControllerFactory.withUnterrichtCreateAccessStable(request)
				.getLehrerUnterrichtDeleteController()
				.delete(abschnitt, daten);
	}

}
