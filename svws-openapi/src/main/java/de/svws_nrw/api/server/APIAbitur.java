package de.svws_nrw.api.server;

import java.util.List;

import de.svws_nrw.controller.schueler.abitur.SchuelerAbiturControllerFactory;
import de.svws_nrw.core.data.schueler.SchuelerAbitur;
import de.svws_nrw.core.data.schueler.SchuelerAbiturFach;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturFachPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPutRequest;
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
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für den Zugriff auf die Abiturdaten unabhängig von der Prüfungsordnung.
 * Ein Zugriff erfolgt über den Pfad https://{Hostname}/db/{schema}/abitur/...
 */
@Path("/db/{schema}/abitur")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Server")
public class APIAbitur {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public APIAbitur() {
		// leer
	}

	/**
	 * Die OpenAPI-Methode für den Export der Abiturdaten eines Schülers.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die ID des Schülers
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Abiturdaten des Schülers
	 */
	@GET
	@Path("/schueler/{id : \\d+}")
	@Operation(summary = "Gibt die gespeicherten Abiturdaten des Schülers zurück.",
			description = "Gibt die gespeicherten Abiturdaten des Schülers unabhängig von der Prüfungsordnung zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Abiturdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Abiturdaten des Schülers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerAbitur.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Abiturdaten des Schülers anzusehen.")
	@ApiResponse(responseCode = "404", description = "Der Schüler existiert nicht oder hat keine Abiturdaten")
	public Response getAbiturSchueler(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return SchuelerAbiturControllerFactory.withReadAccess(request).getSchuelerAbiturController().get(id);
	}


	/**
	 * Die OpenAPI-Methode für den Import der Abiturdaten eines Schülers.
	 *
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id           die ID des Schülers
	 * @param abiturdaten  die Abiturdaten
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die leere HTTP-Antwort
	 */
	@PUT
	@Path("/schueler/{id : \\d+}")
	@Operation(summary = "Erstellt die Abiturdaten des Schülers oder ersetzt sie vollständig.",
			description = "Erstellt die Abiturdaten des Schülers unabhängig von der Prüfungsordnung oder ersetzt sie vollständig. Die Ergebnisse werden "
					+ "nicht nachgerechnet. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Abiturdaten besitzt.")
	@ApiResponse(responseCode = "204", description = "Die Abiturdaten wurden gespeichert")
	@ApiResponse(responseCode = "400", description = "Die Abiturdaten sind nicht zulässig")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Abiturdaten des Schülers zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schüler existiert nicht")
	public Response putAbiturSchueler(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Die Abiturdaten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerAbitur.class))) final SchuelerAbiturPutRequest abiturdaten,
			@Context final HttpServletRequest request) {
		return SchuelerAbiturControllerFactory.withWriteAccess(request).getSchuelerAbiturController().put(id, abiturdaten);
	}


	/**
	 * Die OpenAPI-Methode für das Ändern der Abiturdaten eines Schülers mit Ausnahme der Fächer.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die ID des Schülers
	 * @param patch     die zu ändernden Attribute
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die gespeicherten Abiturdaten des Schülers
	 */
	@PATCH
	@Path("/schueler/{id : \\d+}")
	@Operation(summary = "Ändert die Abiturdaten des Schülers mit Ausnahme der Fächer.", description = "Ändert die Abiturdaten des Schülers mit Ausnahme der Fächer. "
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Abiturdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die gespeicherten Abiturdaten des Schülers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerAbitur.class)))
	@ApiResponse(responseCode = "400", description = "Die Änderungen sind nicht zulässig")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Abiturdaten des Schülers zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schüler existiert nicht oder hat keine Abiturdaten")
	public Response patchAbiturSchueler(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Die zu ändernden Attribute", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerAbitur.class))) final SchuelerAbiturPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerAbiturControllerFactory.withWriteAccess(request).getSchuelerAbiturController().patch(id, patch);
	}


	/**
	 * Die OpenAPI-Methode für das Ändern der Abiturdaten eines Schülers zu einem Fach.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die ID des Schülers
	 * @param idFach    die ID des Faches
	 * @param patch     die zu ändernden Attribute
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die gespeicherten Abiturdaten zu dem Fach
	 */
	@PATCH
	@Path("/schueler/{id : \\d+}/faecher/{idFach : \\d+}")
	@Operation(summary = "Ändert die Abiturdaten des Schülers zu einem Fach.", description = "Ändert die Abiturdaten des Schülers zu einem Fach. "
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Abiturdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die gespeicherten Abiturdaten zu dem Fach",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerAbiturFach.class)))
	@ApiResponse(responseCode = "400", description = "Die Änderungen sind nicht zulässig")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Abiturdaten des Schülers zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schüler existiert nicht oder hat zu dem Fach keine Abiturdaten")
	public Response patchAbiturSchuelerFach(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@PathParam("idFach") final long idFach,
			@RequestBody(description = "Die zu ändernden Attribute", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerAbiturFach.class))) final SchuelerAbiturFachPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerAbiturControllerFactory.withWriteAccess(request).getSchuelerAbiturController().patchFach(id, idFach, patch);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen der Abiturdaten eines Schülers.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die ID des Schülers
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die entfernten Abiturdaten des Schülers
	 */
	@DELETE
	@Path("/schueler/{id : \\d+}")
	@Operation(summary = "Entfernt die Abiturdaten des Schülers mit allen Fächern.",
			description = "Entfernt die Abiturdaten des Schülers mit allen Fächern, unabhängig davon, ob sie importiert oder im SVWS-Server berechnet "
					+ "wurden. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Abiturdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die entfernten Abiturdaten des Schülers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerAbitur.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Abiturdaten des Schülers zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Der Schüler existiert nicht oder hat keine Abiturdaten")
	public Response deleteAbiturSchueler(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return SchuelerAbiturControllerFactory.withWriteAccess(request).getSchuelerAbiturController().delete(id);
	}


	/**
	 * Die OpenAPI-Methode für den Export der Abiturdaten aller Schüler mit einer Abiturprüfung in einem Schuljahresabschnitt.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idAbschnitt   die ID des Schuljahresabschnitts
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Abiturdaten
	 */
	@GET
	@Path("/abschnitt/{idAbschnitt : \\d+}")
	@Operation(summary = "Gibt die Abiturdaten aller Schüler mit einer Abiturprüfung in dem Schuljahresabschnitt zurück.",
			description = "Gibt die Abiturdaten aller Schüler mit einer Abiturprüfung in dem Schuljahresabschnitt zurück. Bei einer nur funktionsbezogenen "
					+ "Kompetenz sind das die Schüler, für die der SVWS-Benutzer zuständig ist. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Abiturdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Liste der Abiturdaten",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerAbitur.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Abiturdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt existiert nicht")
	public Response getAbiturSchuelerListe(@PathParam("schema") final String schema, @PathParam("idAbschnitt") final long idAbschnitt,
			@Context final HttpServletRequest request) {
		return SchuelerAbiturControllerFactory.withReadAccess(request).getSchuelerAbiturController().getList(idAbschnitt);
	}


	/**
	 * Die OpenAPI-Methode für den Import der Abiturdaten mehrerer Schüler.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param abiturdaten   die Abiturdaten der Schüler
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die leere HTTP-Antwort
	 */
	@PUT
	@Path("/")
	@Operation(summary = "Erstellt die Abiturdaten mehrerer Schüler oder ersetzt sie vollständig.",
			description = "Erstellt die Abiturdaten mehrerer Schüler oder ersetzt sie vollständig. Ist ein Eintrag nicht zulässig, so wird keiner gespeichert. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Abiturdaten besitzt.")
	@ApiResponse(responseCode = "204", description = "Die Abiturdaten wurden gespeichert")
	@ApiResponse(responseCode = "400", description = "Die Abiturdaten eines Schülers sind nicht zulässig")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Abiturdaten eines der Schüler zu ändern.")
	@ApiResponse(responseCode = "404", description = "Einer der Schüler existiert nicht")
	public Response putAbiturSchuelerListe(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Abiturdaten der Schüler", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = SchuelerAbitur.class)))) final List<SchuelerAbiturPutRequest> abiturdaten,
			@Context final HttpServletRequest request) {
		return SchuelerAbiturControllerFactory.withWriteAccess(request).getSchuelerAbiturController().putMultiple(abiturdaten);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen der Abiturdaten mehrerer Schüler.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param ids       die IDs der Schüler
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die entfernten Abiturdaten der Schüler
	 */
	@DELETE
	@Path("/")
	@Operation(summary = "Entfernt die Abiturdaten mehrerer Schüler mit allen Fächern.",
			description = "Entfernt die Abiturdaten mehrerer Schüler mit allen Fächern, unabhängig davon, ob sie importiert oder im SVWS-Server berechnet "
					+ "wurden. Ist das bei einem Schüler nicht möglich, so wird nichts entfernt. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Abiturdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die entfernten Abiturdaten der Schüler",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerAbitur.class))))
	@ApiResponse(responseCode = "400", description = "Die Liste der Schüler-IDs ist nicht zulässig")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Abiturdaten eines der Schüler zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Einer der Schüler existiert nicht oder hat keine Abiturdaten")
	public Response deleteAbiturSchuelerListe(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der Schüler", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerAbiturControllerFactory.withWriteAccess(request).getSchuelerAbiturController().deleteMultiple(ids);
	}

}
