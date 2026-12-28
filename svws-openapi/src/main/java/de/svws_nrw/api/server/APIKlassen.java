package de.svws_nrw.api.server;

import java.util.List;

import de.svws_nrw.asd.data.klassen.KlassenDatenMinimal;
import de.svws_nrw.asd.data.klassen.KlassenListeEintrag;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.klassen.KlassenUnterrichtsdaten;
import de.svws_nrw.data.klassen.DataKlassenliste;
import org.jboss.resteasy.annotations.GZIP;
import de.svws_nrw.asd.data.klassen.KlassenDaten;
import de.svws_nrw.asd.data.klassen.KlassenartKatalogEintrag;
import de.svws_nrw.controller.klassen.KlassenControllerFactory;
import de.svws_nrw.service.klassen.KlassenBatchPatchRequest;
import de.svws_nrw.service.klassen.KlassenCreateRequest;
import de.svws_nrw.service.klassen.KlassenPatchRequest;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.data.klassen.DataKatalogKlassenarten;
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
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für den Zugriff auf die grundlegenden Klassendaten aus der SVWS-Datenbank.
 * Ein Zugriff erfolgt über den Pfad https://{Hostname}/db/{schema}/klassen/...
 */
@Path("/db/{schema}/klassen")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Server")
public class APIKlassen {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public APIKlassen() {
		// leer
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Klassen im angegebenen Schema.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchuljahresabschnitt     die ID des Schuljahresabschnitts
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              die Liste der Klassen mit ID des Datenbankschemas
	 */
	@GET
	@GZIP
	@Path("/details/abschnitt/{idSchuljahresabschnitt : \\d+}")
	@Operation(summary = "Gibt eine Übersicht von allen Klassen zurück.",
			description = "Erstellt eine Liste aller in der Datenbank vorhanden Klassen unter Angabe der ID, des Kürzels, der Parallelität, der Kürzel des "
					+ "Klassenlehrers und des zweiten Klassenlehrers, einer Sortierreihenfolge und ob sie in der Anwendung sichtbar sein sollen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Klassendaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Klassen-Listen-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KlassenDaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Klassendaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Klassen-Einträge gefunden")
	public Response getListKlassenDatenBySchuljahresabschnitt(@PathParam("schema") final String schema,
			@PathParam("idSchuljahresabschnitt") final long idSchuljahresabschnitt, @Context final HttpServletRequest request) {
		return KlassenControllerFactory
				.withNoAccess(request)
				.getKlassenController()
				.getListBySchuljahresabschnitt(idSchuljahresabschnitt);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Klassen im angegebenen Schema.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchuljahresabschnitt     die ID des Schuljahresabschnitts
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              die Liste der Klassen mit ID des Datenbankschemas
	 */
	@GET
	@GZIP
	@Path("/list-item/abschnitt/{idSchuljahresabschnitt : \\d+}")
	@Operation(summary = "Gibt eine Übersicht von allen Klassen zurück.",
			description = "Erstellt eine Liste aller in der Datenbank vorhanden Klassen unter Angabe der ID, des Kürzels, der Parallelität, der Kürzel des "
					+ "Klassenlehrers und des zweiten Klassenlehrers, einer Sortierreihenfolge und ob sie in der Anwendung sichtbar sein sollen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Klassendaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Klassen-Listen-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KlassenListeEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Klassendaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Klassen-Einträge gefunden")
	public Response getListKlassenListeEintragBySchuljahresabschnitt(@PathParam("schema") final String schema,
			@PathParam("idSchuljahresabschnitt") final long idSchuljahresabschnitt, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKlassenliste(conn).getListBySchuljahresabschnittIDAsResponse(idSchuljahresabschnitt),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Klassen (Minimalvariante) im angegebenen Schema.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchuljahresabschnitt     die ID des Schuljahresabschnitts
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              die Liste der Klassen (Minimalvariante) mit ID des Datenbankschemas
	 */
	@GET
	@GZIP
	@Path("/minimal/abschnitt/{idSchuljahresabschnitt : \\d+}")
	@Operation(summary = "Gibt eine Übersicht von allen Klassen (Minimalvariante) zurück.",
			description = "Erstellt eine Liste aller in der Datenbank vorhanden Klassen (Minimalvariante).")
	@ApiResponse(responseCode = "200", description = "Eine Liste von KlassenDatenMinimal-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KlassenDatenMinimal.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Klassendaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Klassen-Einträge gefunden")
	public Response getKlassenDatenMinimalBySchuljahresabschnitt(@PathParam("schema") final String schema,
			@PathParam("idSchuljahresabschnitt") final long idSchuljahresabschnitt, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKlassenliste(conn)
						.getKlassenDatenMinimalByIdSchuljahresabschnitt(idSchuljahresabschnitt),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Daten einer Klasse.
	 *
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id           die Datenbank-ID zur Identifikation der Klasse
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die Daten der Klasse
	 */
	@GET
	@GZIP
	@Path("/{id : \\d+}")
	@Operation(summary = "Liefert zu der ID der Klasse die zugehörigen Daten.",
			description = "Liest die Daten der Klasse zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Klassendaten "
					+ "besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Daten der Klasse",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KlassenDaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Klassendaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Klassen-Eintrag mit der angegebenen ID gefunden")
	public Response getKlasse(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return KlassenControllerFactory
				.withReadAccess(request)
				.getKlassenController()
				.get(id);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Klassen- und Kursunterrichts der Schüler einer Klasse.
	 *
	 * @param schema    das Datenbankschema
	 * @param id        die ID der Klasse
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Unterrichtsdaten der Klasse
	 */
	@GET
	@GZIP
	@Path("/{id : \\d+}/unterricht")
	@Operation(summary = "Liefert den Klassen- und Kursunterricht der Schüler einer Klasse.",
			description = "Liefert die Schüler der Klasse, die Angaben zum Unterricht aus ihren Leistungsdaten im Schuljahresabschnitt der Klasse und die zugehörigen Kurse. "
					+ "Bewertungen sind nicht enthalten. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen der Unterrichtsverteilung besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Unterrichtsdaten der Klasse",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KlassenUnterrichtsdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Unterrichtsverteilung anzusehen.")
	@ApiResponse(responseCode = "404", description = "Es wurde keine Klasse mit der angegebenen ID gefunden.")
	public Response getKlassenUnterrichtsdaten(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return KlassenControllerFactory
				.withUnterrichtReadAccess(request)
				.getKlassenUnterrichtsdatenController()
				.get(id);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Daten mehrerer Klassen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param ids       die Datenbank-IDs zur Identifikation der Klassen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Daten der Klassen in der Reihenfolge der IDs
	 */
	@POST
	@GZIP
	@Path("/multiple")
	@Operation(summary = "Liefert zu den IDs der Klassen die zugehörigen Daten.",
			description = "Liest die Daten der Klassen zu den angegebenen IDs inklusive der Schüler aus der Datenbank und liefert diese in der Reihenfolge der IDs "
					+ "zurück. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Klassendaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Daten der Klassen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KlassenDaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Klassendaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Zu mindestens einer der angegebenen IDs wurde keine Klasse gefunden")
	public Response getKlassenMultiple(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der Klassen", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return KlassenControllerFactory
				.withReadAccess(request)
				.getKlassenController()
				.getList(ids);
	}


	/**
	 * Die API-Methode für das Patchen einer Klasse.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id             die Datenbank-ID zur Identifikation der Klasse
	 * @param patchRequest   der Patch mit den zu ändernden Attributen der Klasse
	 * @param request        die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Daten der geänderten Klasse
	 */
	@PATCH
	@Path("/{id : \\d+}")
	@Operation(summary = "Passt die Daten der Klasse mit der angebenen ID an.",
			description = "Passt die Daten der Klasse mit der angebenen ID an und gibt die geänderten Daten zurück. "
					+ "Geänderte Werte für Jahrgang, Schulgliederung, Fachklasse, Klassenart, Organisationsform, Reformpädagogik und Prüfungsordnung werden auch in die "
					+ "aktuellen Lernabschnitte der Schüler der Klasse übernommen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Klassendaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert. Die Daten der geänderten Klasse werden zurückgegeben.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KlassenDaten.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchKlasse(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Daten der Klasse", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = KlassenDaten.class))) final KlassenPatchRequest patchRequest,
			@Context final HttpServletRequest request) {
		return KlassenControllerFactory
				.withWriteAccess(request)
				.getKlassenController()
				.patch(id, patchRequest);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen mehrerer Klassen.
	 *
	 * @param schema          das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param patchRequests   die zu ändernden Attribute der Klassen mit den IDs der Klassen
	 * @param request         die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Daten der geänderten Klassen
	 */
	@PATCH
	@Path("/")
	@Operation(summary = "Passt die Daten mehrerer Klassen an.",
			description = "Passt die Daten der Klassen mit den angegebenen IDs an. Ist ein Patch ungültig, so wird kein Patch ausgeführt. "
					+ "Geänderte Werte für Jahrgang, Schulgliederung, Fachklasse, Klassenart, Organisationsform, Reformpädagogik und Prüfungsordnung werden auch in die "
					+ "aktuellen Lernabschnitte der Schüler der Klassen übernommen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Klassendaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Patches wurden erfolgreich integriert. Die Antwort enthält die Daten der geänderten Klassen.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KlassenDaten.class))))
	@ApiResponse(responseCode = "400", description = "Ein Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag zu einer der angegebenen IDs gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchKlassen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Patches für die Daten der Klassen", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = KlassenDaten.class)))) final List<KlassenBatchPatchRequest> patchRequests,
			@Context final HttpServletRequest request) {
		return KlassenControllerFactory
				.withWriteAccess(request)
				.getKlassenController()
				.patchMultiple(patchRequests);
	}


	/**
	 * Die OpenAPI-Methode für das Erstellen einer neuen Klasse mit den angegebenen Klassendaten.
	 *
	 * @param schema          das Datenbankschema
	 * @param createRequest   der Request mit den Attributen der neuen Klasse
	 * @param request         die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Daten der Klasse
	 */
	@POST
	@Path("/create")
	@Operation(summary = "Erstellt eine neue Klasse und gibt die zugehörigen Daten zurück.",
			description = "Erstellt eine neue Klasse und gibt die zugehörigen Daten zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Erstellen einer Klasse besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Klasse wurde erfolgreich erstellt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KlassenDaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um eine Klasse anzulegen.")
	@ApiResponse(responseCode = "404", description = "Benötigte Daten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addKlasse(@PathParam("schema") final String schema, @RequestBody(description = "Die Daten der Klasse", required = true,
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = KlassenDaten.class))) final KlassenCreateRequest createRequest,
			@Context final HttpServletRequest request) {
		return KlassenControllerFactory
				.withWriteAccess(request)
				.getKlassenController()
				.create(createRequest);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Klassen.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der zu löschenden Klassen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/delete/multiple")
	@Operation(summary = "Entfernt mehrere Klassen.", description = "Entfernt mehrere Klassen. Dabei wird geprüft, ob alle Vorbedingungen zum Entfernen"
			+ "der Klassen erfüllt sind und der SVWS-Benutzer die notwendige Berechtigung hat.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Klassen zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteKlassen(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Klassen", required = true,
			content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return KlassenControllerFactory
				.withWriteAccess(request)
				.getKlassenController()
				.delete(ids);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Katalogs der gültigen Klassenarten.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return der Katalog der gültigen Klassenarten
	 */
	@GET
	@GZIP
	@Path("/allgemein/klassenarten")
	@Operation(summary = "Gibt den Katalog der gültigen Klassenarten zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden gültigen Klassenarten. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Klassenart-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KlassenartKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Klassenart-Katalog-Einträge gefunden")
	public Response getKatalogKlassenarten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> (new DataKatalogKlassenarten()).getAll(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Setzen einer Default-Sortierung bei der Liste der Klassen im angegebenen Schema.
	 *
	 * @param schema      das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Response
	 */
	@POST
	@Path("/abschnitt/{abschnitt : \\d+}/sortierung/setdefault")
	@Operation(summary = "Setzte eine Default-Sortierung für die Klassen.",
			description = "Setzte eine Default-Sortierung für die Klassen anhand der Sortierung der Jahrgänge und der Parallelität der Klassen."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Anpassen von Klassendaten "
					+ "besitzt.")
	@ApiResponse(responseCode = "204", description = "Die Default-Sortierung wurde erfolgreich gesetzt.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Klassendaten anzupassen.")
	@ApiResponse(responseCode = "404", description = "Keine Jahrgangs- oder Klassen-Einträge gefunden")
	public Response setKlassenSortierungFuerAbschnitt(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@Context final HttpServletRequest request) {
		return KlassenControllerFactory
				.withWriteAccess(request)
				.getKlassenController()
				.setDefaultSortierung(abschnitt);
	}

}
