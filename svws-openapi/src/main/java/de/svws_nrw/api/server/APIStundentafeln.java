package de.svws_nrw.api.server;

import java.util.List;

import de.svws_nrw.controller.schule.katalog.stundentafel.StundentafelControllerFactory;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.jahrgang.Stundentafel;
import de.svws_nrw.core.data.jahrgang.StundentafelFach;
import de.svws_nrw.core.data.jahrgang.StundentafelTransferRequest;
import de.svws_nrw.core.data.jahrgang.StundentafelTransferResponse;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachPatchRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelPatchRequest;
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

/**
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für den Zugriff auf die Stundentafeln der Jahrgänge.
 * Ein Zugriff erfolgt über den Pfad https://{Hostname}/db/{schema}/stundentafeln/...
 */
@Path("/db/{schema}/stundentafeln")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Server")
public class APIStundentafeln {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public APIStundentafeln() {
		// leer
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage aller Stundentafeln.
	 *
	 * @param schema    das Datenbankschema
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Stundentafeln mit ihren Fächern
	 */
	@GET
	@Path("/")
	@Operation(summary = "Gibt alle Stundentafeln mit ihren Fächern zurück.",
			description = "Gibt die Stundentafeln der Jahrgänge und die allgemeinen Stundentafeln ohne Jahrgang mit ihren Fächern zurück, "
					+ "jeweils sortiert nach Sortierung und ID.")
	@ApiResponse(responseCode = "200", description = "Die Stundentafeln",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = Stundentafel.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Kataloge anzusehen.")
	public Response getStundentafeln(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return StundentafelControllerFactory.withReadAccessStable(request).getStundentafelController().getAll();
	}

	/**
	 * Die OpenAPI-Methode für das Anlegen einer Stundentafel.
	 *
	 * @param schema    das Datenbankschema
	 * @param input     die Daten der Stundentafel
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die angelegte Stundentafel
	 */
	@POST
	@Path("/create")
	@Operation(summary = "Legt eine neue Stundentafel an.",
			description = "Legt eine neue Stundentafel in einer Transaktion mit den ggf. angegebenen Fächern an. ASD-Jahrgang und Schulgliederung werden aus dem Jahrgang übernommen.")
	@ApiResponse(responseCode = "201", description = "Die Stundentafel wurde angelegt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Stundentafel.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalogeinträge zu ändern.")
	public Response addStundentafel(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der Stundentafel", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Stundentafel.class))) final StundentafelCreateRequest input,
			@Context final HttpServletRequest request) {
		return StundentafelControllerFactory.withWriteAccessStable(request).getStundentafelController().create(input);
	}

	/**
	 * Die OpenAPI-Methode für das Ändern einer Stundentafel.
	 *
	 * @param schema    das Datenbankschema
	 * @param id        die ID der Stundentafel
	 * @param input     die zu ändernden Felder
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die geänderte Stundentafel
	 */
	@PATCH
	@Path("/{id : \\d+}")
	@Operation(summary = "Passt die Stundentafel mit der angegebenen ID an.",
			description = "Passt die Stundentafel mit der angegebenen ID an. Der Jahrgang kann nicht geändert werden.")
	@ApiResponse(responseCode = "200", description = "Die geänderte Stundentafel",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Stundentafel.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalogeinträge zu ändern.")
	@ApiResponse(responseCode = "404", description = "Die Stundentafel wurde nicht gefunden.")
	public Response patchStundentafel(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Stundentafel", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Stundentafel.class))) final StundentafelPatchRequest input,
			@Context final HttpServletRequest request) {
		return StundentafelControllerFactory.withWriteAccessStable(request).getStundentafelController().patch(id, input);
	}

	/**
	 * Die OpenAPI-Methode für das Löschen mehrerer Stundentafeln.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der Stundentafeln
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Löschoperationen
	 */
	@DELETE
	@Path("/delete/multiple")
	@Operation(summary = "Entfernt mehrere Stundentafeln.", description = "Entfernt mehrere Stundentafeln einschließlich ihrer Fächer.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalogeinträge zu entfernen.")
	public Response deleteStundentafeln(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Stundentafeln", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return StundentafelControllerFactory.withDeleteAccessStable(request).getStundentafelController().delete(ids);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines Faches zu einer Stundentafel.
	 *
	 * @param schema    das Datenbankschema
	 * @param id        die ID der Stundentafel
	 * @param input     die Daten des Faches
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das angelegte Fach der Stundentafel
	 */
	@POST
	@Path("/{id : \\d+}/faecher/create")
	@Operation(summary = "Fügt einer Stundentafel ein Fach hinzu.", description = "Fügt einer Stundentafel ein Fach hinzu, das noch nicht in ihr enthalten ist.")
	@ApiResponse(responseCode = "201", description = "Das Fach wurde hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = StundentafelFach.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalogeinträge zu ändern.")
	@ApiResponse(responseCode = "404", description = "Die Stundentafel wurde nicht gefunden.")
	public Response addStundentafelFach(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Die Daten des Faches", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = StundentafelFach.class))) final StundentafelFachCreateRequest input,
			@Context final HttpServletRequest request) {
		return StundentafelControllerFactory.withWriteAccessStable(request).getStundentafelController().createFach(id, input);
	}

	/**
	 * Die OpenAPI-Methode für das Ändern eines Faches einer Stundentafel.
	 *
	 * @param schema    das Datenbankschema
	 * @param id        die ID des Faches der Stundentafel
	 * @param input     die zu ändernden Felder
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das geänderte Fach der Stundentafel
	 */
	@PATCH
	@Path("/faecher/{id : \\d+}")
	@Operation(summary = "Passt das Fach einer Stundentafel mit der angegebenen ID an.",
			description = "Passt das Fach einer Stundentafel mit der angegebenen ID an.")
	@ApiResponse(responseCode = "200", description = "Das geänderte Fach der Stundentafel",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = StundentafelFach.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalogeinträge zu ändern.")
	@ApiResponse(responseCode = "404", description = "Das Fach der Stundentafel wurde nicht gefunden.")
	public Response patchStundentafelFach(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für das Fach der Stundentafel", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = StundentafelFach.class))) final StundentafelFachPatchRequest input,
			@Context final HttpServletRequest request) {
		return StundentafelControllerFactory.withWriteAccessStable(request).getStundentafelController().patchFach(id, input);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Fächer aus Stundentafeln.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der Fächer der Stundentafeln
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Löschoperationen
	 */
	@DELETE
	@Path("/faecher/delete/multiple")
	@Operation(summary = "Entfernt mehrere Fächer aus Stundentafeln.", description = "Entfernt mehrere Fächer aus Stundentafeln.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalogeinträge zu entfernen.")
	public Response deleteStundentafelFaecher(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu entfernenden Fächer", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return StundentafelControllerFactory.withDeleteAccessStable(request).getStundentafelController().deleteFaecher(ids);
	}

	/**
	 * Die OpenAPI-Methode für die Übernahme der Fächer einer Stundentafel in die Leistungsdaten der Schüler von Klassen.
	 *
	 * @param schema      das Datenbankschema
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param input       die Stundentafel und die Klassen
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Übernahme
	 */
	@POST
	@Path("/transfer/abschnitt/{abschnitt : \\d+}")
	@Operation(summary = "Überträgt die Fächer einer Stundentafel in die Leistungsdaten der Schüler von Klassen.",
			description = "Für jeden Schüler mit einem Lernabschnitt (Wechselnummer 0) in einer der Klassen im Schuljahresabschnitt werden Leistungsdaten "
					+ "zu den sichtbaren Fächern der Stundentafel angelegt. Hat ein Schüler ein Fach bereits in den Leistungsdaten, so wird das Fach bei ihm "
					+ "übersprungen. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Fächer wurden übertragen.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = StundentafelTransferResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt, die Stundentafel oder eine Klasse wurde nicht gefunden.")
	public Response transferStundentafel(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Die Stundentafel und die Klassen", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = StundentafelTransferRequest.class))) final StundentafelTransferRequest input,
			@Context final HttpServletRequest request) {
		return StundentafelControllerFactory.withTransferAccessStable(request).getStundentafelController().transfer(abschnitt, input);
	}

	/**
	 * Die OpenAPI-Methode für die Übernahme der Fächer einer Stundentafel in die Leistungsdaten eines Lernabschnitts.
	 *
	 * @param schema            das Datenbankschema
	 * @param id                die ID der Stundentafel
	 * @param idLernabschnitt   die ID des Lernabschnitts
	 * @param request           die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Übernahme
	 */
	@POST
	@Path("/{id : \\d+}/transfer/lernabschnitt/{idLernabschnitt : \\d+}")
	@Operation(summary = "Überträgt die Fächer einer Stundentafel in die Leistungsdaten eines Lernabschnitts.",
			description = "Für den Lernabschnitt werden Leistungsdaten zu den sichtbaren Fächern der Stundentafel angelegt. Fächer, die bereits in den "
					+ "Leistungsdaten vorhanden sind, werden übersprungen. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern "
					+ "von Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Fächer wurden übertragen.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = StundentafelTransferResponse.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Die Stundentafel oder der Lernabschnitt wurde nicht gefunden.")
	public Response transferStundentafelToLernabschnitt(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@PathParam("idLernabschnitt") final long idLernabschnitt, @Context final HttpServletRequest request) {
		return StundentafelControllerFactory.withTransferAccessStable(request).getStundentafelController().transferToLernabschnitt(id, idLernabschnitt);
	}

}
