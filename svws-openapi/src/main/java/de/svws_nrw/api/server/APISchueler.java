package de.svws_nrw.api.server;

import java.io.InputStream;
import java.util.List;

import de.svws_nrw.asd.data.schueler.HerkunftsartenKatalogEintrag;
import de.svws_nrw.asd.data.schueler.SchuelerBetrieb;
import de.svws_nrw.asd.data.schueler.SchuelerFoerderempfehlung;
import de.svws_nrw.asd.data.schueler.SchuelerLeistungsdaten;
import de.svws_nrw.asd.data.schueler.SchuelerLernabschnittBemerkungen;
import de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdaten;
import de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdatenMinimal;
import de.svws_nrw.asd.data.schueler.SchuelerNeu;
import de.svws_nrw.asd.data.schueler.SchuelerSchulbesuchMerkmal;
import de.svws_nrw.asd.data.schueler.SchuelerSchulbesuchSchule;
import de.svws_nrw.asd.data.schueler.SchuelerSchulbesuchsdaten;
import de.svws_nrw.asd.data.schueler.SchuelerStammdaten;
import de.svws_nrw.asd.data.schueler.Sprachbelegung;
import de.svws_nrw.asd.data.schueler.Sprachpruefung;
import de.svws_nrw.asd.data.schueler.UebergangsempfehlungKatalogEintrag;
import de.svws_nrw.controller.schueler.SchuelerControllerFactory;
import de.svws_nrw.controller.schule.katalog.KatalogControllerFactory;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.StringIdOperationResponse;
import de.svws_nrw.core.data.erzieher.ErzieherStammdaten;
import de.svws_nrw.core.data.schueler.SchuelerEinwilligung;
import de.svws_nrw.core.data.schueler.SchuelerKAoADaten;
import de.svws_nrw.core.data.schueler.SchuelerLernabschnittListeEintrag;
import de.svws_nrw.core.data.schueler.SchuelerLernplattform;
import de.svws_nrw.core.data.schueler.SchuelerListe;
import de.svws_nrw.core.data.schueler.SchuelerListeEintrag;
import de.svws_nrw.core.data.schueler.SchuelerTelefon;
import de.svws_nrw.core.data.schueler.SchuelerVermerke;
import de.svws_nrw.core.data.schule.Fahrschuelerart;
import de.svws_nrw.core.data.schule.HerkunftKatalogEintrag;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.JSONMapper;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.data.erzieher.DataErzieherStammdaten;
import de.svws_nrw.data.schueler.DataKatalogHerkuenfte;
import de.svws_nrw.data.schueler.DataKatalogHerkunftsarten;
import de.svws_nrw.data.schueler.DataKatalogUebergangsempfehlung;
import de.svws_nrw.data.schueler.DataSchuelerVermerke;
import de.svws_nrw.data.schueler.betriebe.DataSchuelerBetriebe;
import de.svws_nrw.service.schueler.create.SchuelerCreateRequest;
import de.svws_nrw.service.schueler.einwilligung.SchuelerEinwilligungPatchRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungCreateRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungPatchRequest;
import de.svws_nrw.service.schueler.kaoa.SchuelerKAoACreateRequest;
import de.svws_nrw.service.schueler.kaoa.SchuelerKAoAPatchRequest;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenCreateRequest;
import de.svws_nrw.service.schueler.leistungsdaten.SchuelerLeistungsdatenPatchRequest;
import de.svws_nrw.service.schueler.lernabschnitt.SchuelerLernabschnittBemerkungenPatchRequest;
import de.svws_nrw.service.schueler.lernabschnitt.SchuelerLernabschnittCreateRequest;
import de.svws_nrw.service.schueler.lernabschnitt.SchuelerLernabschnittsdatenBatchPatchRequest;
import de.svws_nrw.service.schueler.lernabschnitt.SchuelerLernabschnittsdatenPatchRequest;
import de.svws_nrw.service.schueler.lernplattform.SchuelerLernplattformPatchRequest;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerBisherigeSchuleCreateRequest;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerBisherigeSchulePatchRequest;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerMerkmalCreateRequest;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerMerkmalPatchRequest;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerSchulbesuchBatchPatchRequest;
import de.svws_nrw.service.schueler.schulbesuch.SchuelerSchulbesuchPatchRequest;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeCreateRequest;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgePatchRequest;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungCreateRequest;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungPatchRequest;
import de.svws_nrw.service.schueler.stammdaten.SchuelerStammdatenBatchPatchRequest;
import de.svws_nrw.service.schueler.stammdaten.SchuelerStammdatenPatchRequest;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonCreateRequest;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonPatchRequest;
import de.svws_nrw.service.schule.katalog.fahrschuelerart.FahrschuelerartCreateRequest;
import de.svws_nrw.service.schule.katalog.fahrschuelerart.FahrschuelerartPatchRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;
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
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für den Zugriff auf die grundlegenden Schülerdaten aus der SVWS-Datenbank.
 * Ein Zugriff erfolgt über den Pfad https://{Hostname}/db/{schema}/schueler/...
 */
@Path("/db/{schema}/schueler")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Server")
public class APISchueler {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public APISchueler() {
		// leer
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste aller Schüler.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den einzelnen Schülern
	 */
	@GET
	@GZIP
	@Path("/aktuell")
	@Operation(summary = "Gibt eine sortierte Übersicht von allen Schülern des aktuellen Schuljahresabschnitts zurück.",
			description = "Erstellt eine Liste aller im aktuellen Schuljahresabschnitt vorhanden Schüler unter Angabe der ID, des Vor- und Nachnamens, "
					+ "der Klasse, des Jahrgangs, sein Status (z.B. aktiv), einer Sortierreihenfolge, ob sie in der Anwendung "
					+ "sichtbar bzw. änderbar sein sollen. Die schüler sind anhand der Klasse, des Nachnamens und des Vornamens sortiert."
					+ "Es wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schüler-Listen-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerListeEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Schüler-Einträge gefunden")
	public Response getSchuelerAktuell(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerListeEintragController()
				.getListeAktuell(false);
	}



	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste aller Schüler mit Daten in Bezug auf den angegebenen Schuljahresabschnitt.
	 *
	 * @param schema      das Datenbankschema, auf welchem die Abfrage ausgeführt wird.
	 * @param abschnitt   die ID des Schuljahresabschnitts, dessen Daten zurückgegeben werden.
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den einzelnen Schülern
	 */
	@GET
	@GZIP
	@Path("/abschnitt/{abschnitt : \\d+}")
	@Operation(summary = "Gibt eine sortierte Übersicht von allen Schülern zurück, zusammen mit deren Daten zum angegebenen Schuljahresabschnitt.",
			description = "Erstellt eine Liste aller Schüler mit deren Daten zum angegebenen Schuljahresabschnitt u. a. unter Angabe der ID, des Vor- und "
					+ "Nachnamens, der Klasse, des Jahrgangs, sein Status (z.B. aktiv), einer Sortierreihenfolge, ob sie in der Anwendung "
					+ "sichtbar bzw. änderbar sein sollen. Die schüler sind anhand der Klasse, des Nachnamens und des Vornamens sortiert."
					+ "Es wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schüler-Listen-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerListeEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Schüler-Einträge gefunden")
	public Response getSchuelerFuerAbschnitt(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerListeEintragController()
				.getListe(abschnitt, false);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Informationen zur Verwaltung einer Schüler-Auswahlliste
	 * mit Filterfunktionen in Bezug auf einen Schuljahresabschnitt (GZip-komprimiert).
	 *
	 * @param schema      das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param abschnitt   die ID des Schuljahresabschnitts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die GZip-komprimierten Daten zur Schüler-Auswahlliste
	 */
	@GET
	@GZIP
	@Produces(MediaType.APPLICATION_JSON)
	@Path("/abschnitt/{abschnitt : \\d+}/auswahlliste")
	@Operation(
			summary = "Gibt die Informationen zur Verwaltung einer Schüler-Auswahlliste mit Filterfunktionen in Bezug auf einen Schuljahresabschnitt zurück.",
			description =
					"Gibt die Informationen zur Verwaltung einer Schüler-Auswahlliste mit Filterfunktionen in Bezug auf einen Schuljahresabschnitt zurück."
							+ "Es wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schüler-Listen-Einträgen",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerListe.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Nicht alle Daten wurden gefunden, z.B. Schüler-Einträge")
	public Response getSchuelerAuswahllisteFuerAbschnitt(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerListeController()
				.getBySchuljahresabschnitt(abschnitt);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Stammdaten eines Schülers.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Schülers
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Stammdaten des Schülers
	 */
	@GET
	@GZIP
	@Path("/{id : \\d+}/stammdaten")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Stammdaten.",
			description = "Liest die Stammdaten des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Stammdaten des Schülers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerStammdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden")
	public Response getSchuelerStammdaten(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerStammdatenController()
				.get(id);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Stammdaten mehrerer Schüler.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param ids       eine Liste von Schüler IDs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Stammdaten der Schüler
	 */
	@POST
	@GZIP
	@Path("/stammdaten")
	@Operation(summary = "Liefert zu den Schüler IDs die zugehörigen Stammdaten.",
			description = "Liest die Stammdaten der Schüler zu der angegebenen IDs aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Stammdaten des Schülers",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerStammdaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden")
	public Response getSchuelerStammdatenMultiple(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der Schüler", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerStammdatenController()
				.getList(ids);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Stammdaten mehrerer Schüler ohne die Fotos.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param ids       eine Liste von Schüler IDs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Stammdaten der Schüler ohne Fotos
	 */
	@POST
	@GZIP
	@Path("/stammdaten/ohnefotos")
	@Operation(summary = "Liefert zu den Schüler IDs die zugehörigen Stammdaten ohne Fotos.",
			description = "Liest die Stammdaten der Schüler zu der angegebenen IDs aus der Datenbank und liefert diese ohne die Fotos zurück. "
					+ "Das Feld foto ist dabei immer null. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Stammdaten der Schüler ohne Fotos",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerStammdaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	public Response getSchuelerStammdatenMultipleOhneFotos(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der Schüler", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerStammdatenController()
				.getListOhneFotos(ids);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines neuen Schülers mit Lernabschnitt.
	 *
	 * @param schema    das Datenbankschema
	 * @param input     die Daten des neuen Schülers mit Lernabschnitt und Schulbesuch
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den erstellen SchülerStammdaten
	 */
	@POST
	@Path("/create")
	@Operation(summary = "Fügt eine neuen Schülers mit Lernabschnitt hinzu.",
			description = "Fügt eine neuen Schülers mit Lernabschnitt hinzu, insofern die notwendigen Berechtigungen vorliegen")
	@ApiResponse(responseCode = "201", description = "Der Schüler und Lernabschnitt wurden erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerStammdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um SchülerStammdaten anzulegen.")
	@ApiResponse(responseCode = "400", description = "Die Daten sind nicht korrekt.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchueler(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden Schülers und dem dazugehörigen Lernabschnitt", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerNeu.class))) final SchuelerCreateRequest input,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerCreateController()
				.create(input);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen der Stammdaten eines Schülers.
	 *
	 * @param schema         das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id             die Datenbank-ID zur Identifikation des Schülers
	 * @param patchRequest   das Patch-Objekt
	 * @param request        die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/{id : \\d+}/stammdaten")
	@Operation(summary = "Patch für eines Schüler Stammdaten Objektes.",
			description = "Passt die Schüler-Stammdaten zu der angegebenen ID an und speichert das Ergebnis in der Datenbank. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Schülerstammdaten integriert. "
			+ "Die aktualisierten Schülerstammdaten werden zurückgegeben.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerStammdaten.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden "
			+ "oder der angegebene Ort bzw. Ortsteil existiert nicht")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerStammdaten(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Schüler-Stammdaten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerStammdaten.class))) final SchuelerStammdatenPatchRequest patchRequest,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerStammdatenController()
				.patch(id, patchRequest);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen der Stammdaten mehrerer Schüler.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param dtos      die zu aktualisierenden SchülerStammdaten
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/stammdaten")
	@Operation(summary = "Aktualisiert mehrere bestehende SchülerStammdaten.",
			description = "Aktualisiert die SchülerStammdaten mit den angegebenen IDs. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülern besitzt.")
	@ApiResponse(responseCode = "200", description = "Die aktualisierten SchülerStammdaten", content = @Content(mediaType = "application/json",
			array = @ArraySchema(schema = @Schema(implementation = SchuelerStammdaten.class))))
	@ApiResponse(responseCode = "400", description = "Die Eingabedaten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "SchülerStammdaten mit einer angegebenen ID wurde nicht gefunden.")
	public Response patchSchuelerStammdatenMultiple(@PathParam("schema") final String schema,
			@RequestBody(description = "Die zu aktualisierenden SchülerStammdaten", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(
									implementation = SchuelerStammdaten.class)))) final List<SchuelerStammdatenBatchPatchRequest> dtos,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerStammdatenController()
				.patchMultiple(dtos);
	}

	/**
	 * Die OpenAPI-Methode für das Setzen des Löschvermerks bei mehreren Schülern.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die Liste der IDs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@DELETE
	@Path("/softdelete/multiple")
	@Operation(summary = "Setzt den Löschvermerk bei mehreren Schülern.",
			description = "Setzt den Löschvermerk bei mehreren Schülern, insofern der SVWS-Benutzer die notwendige Berechtigung hat.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schüler zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response softDeleteSchuelerStammdatenMultiple(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Schüler", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withDeleteAccess(request)
				.getSchuelerStammdatenController()
				.softDelete(ids);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Schüler.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die Liste von zu löschenden IDs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/delete/multiple")
	@Operation(summary = "Entfernt mehrere Schüler.",
			description = "Entfernt mehrere Schüler. Dabei wird geprüft, ob alle Vorbedingungen zum Entfernen"
					+ "der Schüler erfüllt sind und der SVWS-Benutzer die notwendige Berechtigung hat.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schüler zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchueler(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Schüler", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withDeleteAccess(request)
				.getSchuelerStammdatenController()
				.delete(ids);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen der bisher besuchten Schule eines Schülers
	 *
	 * @param schema    das Datenbankschema
	 * @param input     {@link SchuelerSchulbesuchSchule}
	 * @param request   die Information zur HTTP-Anfrage
	 *
	 * @return die HTTP-Anwort mit einer neuen bisher besuchen Schule
	 */
	@POST
	@Path("/bisherigeSchule")
	@Operation(summary = "Erstellt eine neue bisherige Schule und gibt das zugehörige Objekt zurück.",
			description = "Erstellt eine bisherige Schule, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "201", description = "Die bisher besuchte Schule wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerSchulbesuchSchule.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um bisherige Schulen hinzuzufügen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addBisherigeSchule(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Schule ohne die ID, da diese automatisch generiert wird.", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerSchulbesuchSchule.class))) final SchuelerBisherigeSchuleCreateRequest input,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerBisherigeSchuleController()
				.create(input);
	}

	/**
	 * Die OpenAPI-Methode für das Erstellen mehrerer bisher besuchter Schulen.
	 *
	 * @param schema    das Datenbankschema
	 * @param dtos      die Daten der zu erstellenden Einträge
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die erstellten Einträge
	 */
	@POST
	@Path("/bisherigeSchule/multiple")
	@Operation(summary = "Erstellt mehrere bisher besuchte Schulen und gibt sie zurück.",
			description = "Erstellt bisher besuchte Schulen, z.B. für mehrere Schüler. Ist ein Eintrag ungültig, so wird keiner erstellt. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Die erstellten bisher besuchten Schulen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerSchulbesuchSchule.class))))
	@ApiResponse(responseCode = "400", description = "Die Eingabedaten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Eine angegebene Schule wurde nicht gefunden.")
	public Response addBisherigeSchulen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Schulen ohne die IDs, da diese automatisch generiert werden.", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(
							schema = @Schema(implementation = SchuelerSchulbesuchSchule.class)))) final List<SchuelerBisherigeSchuleCreateRequest> dtos,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerBisherigeSchuleController()
				.createMultiple(dtos);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen von bisher besuchten Schulen.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der bisher besuchten Schule
	 * @param patch     das partielle Update als {@link SchuelerBisherigeSchulePatchRequest}
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/bisherigeSchule/{id : \\d+}")
	@Operation(summary = "Patcht und Persistiert die zur ID zugehörige bisher besuchte Schule.",
			description = "Patcht und Persistiert eine bisher besuchte Schule, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich ausgeführt.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um bisher besuchte Schulen zu ändern.")
	@ApiResponse(responseCode = "404", description = "Keine bisher besuchte Schule mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchBisherigeSchule(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die bisher besuchte Schule", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerSchulbesuchSchule.class))) final SchuelerBisherigeSchulePatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerBisherigeSchuleController()
				.patch(id, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen von bisher besuchten Schulen.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der bisher besuchten Schulen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. der gelöschten bisherigen Schule
	 */
	@DELETE
	@Path("/bisherigeSchule/multiple")
	@Operation(summary = "Entfernt bisher besuchte Schulen.",
			description = "Entfernt bisher besuchte Schulen, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine bisher besuchte Schule wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um bisher besuchte Schulen zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Die bisher besuchten Schulen sind nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteBisherigeSchulen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden bisher besuchten Schulen", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerBisherigeSchuleController()
				.delete(ids);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen von SchuelerMerkmalen.
	 *
	 * @param schema    das Datenbankschema
	 * @param input     {@link SchuelerSchulbesuchMerkmal}
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem neuen SchuelerMerkmal
	 */
	@POST
	@Path("/merkmal")
	@Operation(summary = "Erstellt ein neues SchuelerMerkmal und gibt das zugehörige Objekt zurück.",
			description = "Erstellt neue SchuelerMerkmale, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "201", description = "Das SchuelerMerkmal wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerSchulbesuchMerkmal.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um SchuelerMerkmale hinzuzufügen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchuelerMerkmal(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden SchuelerMerkmal ohne ID, die automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerSchulbesuchMerkmal.class))) final SchuelerMerkmalCreateRequest input,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerMerkmalController()
				.create(input);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen von SchuelerMerkmalen.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Schülermerkmals
	 * @param patch     das partielle Update als {@link SchuelerMerkmalPatchRequest}
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/merkmal/{id : \\d+}")
	@Operation(summary = "Patcht und Persistiert das zur ID zugehörige SchuelerMerkmal.",
			description = "Patcht und Persistiert SchuelerMerkmale, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich ausgeführt.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um SchuelerMerkmale zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein SchuelerMerkmal mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerMerkmal(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für das SchuelerMerkmal", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerSchulbesuchMerkmal.class))) final SchuelerMerkmalPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerMerkmalController()
				.patch(id, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen von SchuelerMerkmalen.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der SchuelerMerkmale
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. dem gelöschten SchuelerMerkmal
	 */
	@DELETE
	@Path("/merkmal/multiple")
	@Operation(summary = "Entfernt SchuelerMerkmale.",
			description = "Entfernt SchuelerMerkmale, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Ein SchuelerMerkmal wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um SchuelerMerkmale zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Die SchuelerMerkmale sind nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchuelerMerkmale(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Merkmale",
					required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerMerkmalController()
				.delete(ids);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Schulbesuchsdaten eines Schülers.
	 *
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchueler   die Datenbank-ID zur Identifikation des Schülers
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die Schulbesuchsdaten des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/schulbesuch")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Schulbesuchsdaten.",
			description = "Liest die Schulbesuchsdaten des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Schulbesuchsdaten des Schülers", content = @Content(mediaType = "application/json",
			schema = @Schema(implementation = SchuelerSchulbesuchsdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden.")
	public Response getSchuelerSchulbesuch(@PathParam("schema") final String schema, @PathParam("id") final long idSchueler,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerSchulbesuchController()
				.getByIdSchueler(idSchueler);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen der Stammdaten eines Schülers.
	 *
	 * @param schema          das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param idSchulbesuch   die Datenbank-ID zur Identifikation der Schulbesuch Entität
	 * @param patch           der Request Body
	 * @param request         die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/{id : \\d+}/schulbesuch")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Schulbesuchsdaten.",
			description = "Passt die Schüler-Schulbesuchsdaten zu der angegebenen ID an und speichert das Ergebnis in der Datenbank. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Schüler-Schulbesuchsdaten integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerSchulbesuch(@PathParam("schema") final String schema, @PathParam("id") final long idSchulbesuch,
			@RequestBody(description = "Der Patch für die Schulbesuchsdaten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerSchulbesuchsdaten.class))) final SchuelerSchulbesuchPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerSchulbesuchController()
				.patch(idSchulbesuch, patch);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Schulbesuchsdaten mehrerer Schüler.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der Schüler
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Schulbesuchsdaten der Schüler
	 */
	@POST
	@GZIP
	@Path("/schulbesuch")
	@Operation(summary = "Liefert zu den IDs der Schüler die zugehörigen Schulbesuchsdaten.",
			description = "Liest die Schulbesuchsdaten der Schüler zu den angegebenen IDs aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Schulbesuchsdaten der Schüler",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerSchulbesuchsdaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	public Response getSchuelerSchulbesuchMultiple(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der Schüler", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerSchulbesuchController()
				.getListByIdsSchueler(ids);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen der Schulbesuchsdaten mehrerer Schüler.
	 *
	 * @param schema    das Datenbankschema
	 * @param dtos      die Patches, jeweils mit der ID des Schülers
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die geänderten Schulbesuchsdaten
	 */
	@PATCH
	@Path("/schulbesuch")
	@Operation(summary = "Passt die Schulbesuchsdaten mehrerer Schüler an.",
			description = "Passt die Schulbesuchsdaten der Schüler mit den angegebenen IDs an. Ist ein Patch ungültig, so wird keiner ausgeführt. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die geänderten Schulbesuchsdaten",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerSchulbesuchsdaten.class))))
	@ApiResponse(responseCode = "400", description = "Die Eingabedaten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Ein Schüler zu einer der angegebenen IDs wurde nicht gefunden.")
	public Response patchSchuelerSchulbesuchMultiple(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Patches für die Schulbesuchsdaten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(
							implementation = SchuelerSchulbesuchsdaten.class)))) final List<SchuelerSchulbesuchBatchPatchRequest> dtos,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerSchulbesuchController()
				.patchMultiple(dtos);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste von Lernabschnitten eines Schülers.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Schülers
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Lernabschnittsdaten des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/lernabschnitte")
	@Operation(summary = "Liefert zu der ID des Schülers eine Liste der zugehörigen Lernabschnitte.",
			description = "Liest eine Lister der Lernabschnitte des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schüler-Lernabschnitt-Listeneinträgen", content = @Content(mediaType = "application/json",
			array = @ArraySchema(schema = @Schema(implementation = SchuelerLernabschnittListeEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden")
	public Response getSchuelerLernabschnittsliste(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withReadAccess(request)
				.getSchuelerLernabschnittListeController()
				.getListByIdSchueler(id);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Lernabschnittsdaten eines Schülers.
	 *
	 * @param schema      das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param abschnitt   die ID des Schülerlernabschnitts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die Lernabschnittsdaten des Schülers
	 */
	@GET
	@Path("/lernabschnittsdaten/{abschnitt : \\d+}")
	@Operation(summary = "Liefert zu der ID des Schülerlernabschnittes die zugehörigen Lernabschnittsdaten.",
			description = "Liest die Schüler-Lernabschnittsdaten zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Lernabschnittsdaten des Schülers", content = @Content(mediaType = "application/json",
			schema = @Schema(implementation = SchuelerLernabschnittsdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit Schüler-Lernabschnittsdaten mit der angegebenen ID gefunden")
	public Response getSchuelerLernabschnittsdatenByID(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenReadAccess(request)
				.getSchuelerLernabschnittController()
				.get(abschnitt);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Lernabschnittsdaten eines Schülers.
	 *
	 * @param schema                   das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchueler               die ID des Schülers
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param request                  die Informationen zur HTTP-Anfrage
	 *
	 * @return die Lernabschnittsdaten des Schülers
	 */
	@GET
	@Path("/lernabschnittsdaten/{idSchueler : \\d+}/{idSchuljahresabschnitt : \\d+}")
	@Operation(summary = "Liefert zu der ID des Schülers und Schuljahresabschnitt die zugehörigen Lernabschnittsdaten.",
			description = "Liefert die zugehörigen Lernabschnittsdaten, insofern der SVWS-Benutzer die notwendige Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Lernabschnittsdaten des Schülers", content = @Content(mediaType = "application/json",
			array = @ArraySchema(schema = @Schema(implementation = SchuelerLernabschnittsdaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit Schüler-Lernabschnittsdaten mit der angegebenen ID gefunden")
	public Response getSchuelerLernabschnittsdatenByIdSchuelerAndIdJahresabschnitt(@PathParam("schema") final String schema,
			@PathParam("idSchueler") final long idSchueler,
			@PathParam("idSchuljahresabschnitt") final long idSchuljahresabschnitt,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenReadAccess(request)
				.getSchuelerLernabschnittController()
				.getListBySchuelerAndSchuljahresabschnitt(idSchueler, idSchuljahresabschnitt);
	}


	/**
	 * Liefert die Minimaldaten aller Lernabschnitte eines Schuljahresabschnitts einschließlich früherer Wechselstände.
	 *
	 * @param schema                   das Datenbankschema
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param request                  die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Lernabschnittsdaten
	 */
	@GET
	@GZIP
	@Path("/abschnitt/{idSchuljahresabschnitt : \\d+}/lernabschnittsdaten")
	@Operation(summary = "Liefert die Minimaldaten aller Lernabschnitte eines Schuljahresabschnitts.",
			description = "Liefert Zuordnungen und Versetzungsvermerke einschließlich früherer Wechselstände ohne Bemerkungen und Leistungsdaten. "
					+ "Der Zugriff erfordert die Berechtigung zum Ansehen von Schülerleistungsdaten.")
	@ApiResponse(responseCode = "200", description = "Die Lernabschnittsdaten des Schuljahresabschnitts.",
			content = @Content(mediaType = "application/json",
					array = @ArraySchema(schema = @Schema(implementation = SchuelerLernabschnittsdatenMinimal.class))))
	@ApiResponse(responseCode = "403", description = "Keine Berechtigung zum Ansehen von Schülerleistungsdaten.")
	public Response getSchuelerLernabschnittsdatenMinimalFuerAbschnitt(@PathParam("schema") final String schema,
			@PathParam("idSchuljahresabschnitt") final long idSchuljahresabschnitt,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenReadAccess(request)
				.getSchuelerLernabschnittController()
				.getListMinimalBySchuljahresabschnitt(idSchuljahresabschnitt);
	}


	/**
	 * Die OpenAPI-Methode für das Anlegen eines neuen Schülerlernabschnitts.
	 *
	 * @param schema    das Datenbankschema, auf welches die Operation ausgeführt werden soll
	 * @param dto       die Daten des neuen Schülerlernabschnitts
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die angelegten Schülerlernabschnittsdaten
	 */
	@POST
	@Path("/lernabschnittsdaten")
	@Operation(summary = "Legt einen neuen Schülerlernabschnitt an.",
			description = "Legt einen neuen Schülerlernabschnitt für den Schüler im angegebenen Schuljahresabschnitt an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerlernabschnittsdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Der Schülerlernabschnitt wurde erfolgreich angelegt.", content = @Content(mediaType = "application/json",
			schema = @Schema(implementation = SchuelerLernabschnittsdaten.class)))
	@ApiResponse(responseCode = "400", description = "Die Eingabedaten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerlernabschnittsdaten anzulegen.")
	@ApiResponse(responseCode = "409", description = "Der Schüler hat in dem Schuljahresabschnitt bereits einen Lernabschnitt.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response createSchuelerLernabschnittsdaten(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des neuen Schülerlernabschnitts", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerLernabschnittsdaten.class))) final SchuelerLernabschnittCreateRequest dto,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenWriteAccess(request)
				.getSchuelerLernabschnittController()
				.create(dto);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen von Schülerlernabschnittsdaten.
	 *
	 * @param schema      das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param abschnitt   die ID des Schülerlernabschnitts
	 * @param dto         die zu ändernden Felder der Schülerlernabschnittsdaten
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/lernabschnittsdaten/{abschnitt : \\d+}")
	@Operation(summary = "Passt die Schülerlernabschnittsdaten mit der angegebenen ID an.",
			description = "Passt die Schülerlernabschnittsdaten mit der angegebenen ID an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerlernabschnittsdaten besitzt.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerLernabschnittsdaten(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Der Patch für die Schülerlernabschnittsdaten", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerLernabschnittsdaten.class))) final SchuelerLernabschnittsdatenPatchRequest dto,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenWriteAccess(request)
				.getSchuelerLernabschnittController()
				.patch(abschnitt, dto);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen mehrerer Schülerlernabschnittsdaten.
	 *
	 * @param schema          das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param patchRequests   die zu ändernden Felder der Schülerlernabschnittsdaten mit den IDs der Lernabschnitte
	 * @param request         die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den geänderten Schülerlernabschnittsdaten
	 */
	@PATCH
	@Path("/lernabschnittsdaten")
	@Operation(summary = "Passt mehrere Schülerlernabschnittsdaten an.",
			description = "Passt die Schülerlernabschnittsdaten mit den angegebenen IDs an. Ist ein Patch ungültig, so wird kein Patch ausgeführt. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerlernabschnittsdaten besitzt.")
	@ApiResponse(responseCode = "200",
			description = "Die Patches wurden erfolgreich integriert. Die Antwort enthält die geänderten Schülerlernabschnittsdaten.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerLernabschnittsdaten.class))))
	@ApiResponse(responseCode = "400", description = "Ein Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag zu einer der angegebenen IDs gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerLernabschnittsdatenMultiple(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Patches für die Schülerlernabschnittsdaten", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(
									implementation = SchuelerLernabschnittsdaten.class)))) final List<SchuelerLernabschnittsdatenBatchPatchRequest> patchRequests,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenWriteAccess(request)
				.getSchuelerLernabschnittController()
				.patchMultiple(patchRequests);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen von Bemerkungen in Schülerlernabschnittsdaten.
	 *
	 * @param schema      das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param abschnitt   die ID des Schülerlernabschnitts
	 * @param dto         die zu ändernden Bemerkungen
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/lernabschnittsdaten/{abschnitt : \\d+}/bemerkungen")
	@Operation(summary = "Passt die Bemerkungen von Schülerlernabschnittsdaten mit der angegebenen ID an.",
			description = "Passt die Bemerkungen von Schülerlernabschnittsdaten mit der angegebenen ID an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerlernabschnittsdaten besitzt.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerLernabschnittsdatenBemerkungen(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@RequestBody(description = "Der Patch für die Schülerlernabschnittsdaten", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerLernabschnittBemerkungen.class))) final SchuelerLernabschnittBemerkungenPatchRequest dto,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenWriteAccess(request)
				.getSchuelerLernabschnittController()
				.patchBemerkungen(abschnitt, dto);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Leistungsdaten eines Schülers.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Datenbank-ID der Schülerleistungsdaten
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Leistungsdaten des Schülers
	 */
	@GET
	@Path("/leistungsdaten/{id : \\d+}")
	@Operation(summary = "Liefert die Schülerleistungsdaten zu der angegebenen ID.",
			description = "Liest die Schülerleistungsdaten zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerleistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Leistungsdaten des Schülers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerLeistungsdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerleistungsdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schülerleistungsdaten-Eintrag mit der angegebenen ID gefunden")
	public Response getSchuelerLeistungsdatenByID(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenReadAccess(request)
				.getSchuelerLeistungsdatenController()
				.get(id);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen von Schülerleistungsdaten.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Schülerleistungsdaten
	 * @param dto       die zu ändernden Felder der Schülerleistungsdaten
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die aktualisierten Schülerleistungsdaten
	 */
	@PATCH
	@Path("/leistungsdaten/{id : \\d+}")
	@Operation(summary = "Passt die Schülerleistungsdaten mit der angegebenen ID an.",
			description = "Passt die Schülerleistungsdaten mit der angegebenen ID an und liefert die aktualisierten Leistungsdaten zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerleistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert. Die aktualisierten Leistungsdaten werden zurückgegeben.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerLeistungsdaten.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine nicht vorhandene ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerLeistungsdaten(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Schülerleistungsdaten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerLeistungsdaten.class))) final SchuelerLeistungsdatenPatchRequest dto,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenWriteAccess(request)
				.getSchuelerLeistungsdatenController()
				.patch(id, dto);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen von Leistungsdaten.
	 *
	 * @param schema    das Datenbankschema
	 * @param dto       die Daten der neuen Leistungsdaten
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den neuen Leistungsdaten
	 */
	@POST
	@Path("/leistungsdaten/create")
	@Operation(summary = "Erstellt neue Leistungsdaten und gibt das zugehörige Objekt zurück.",
			description = "Erstellt neue Leistungsdaten und gibt das zugehörige Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Hinzufügen von Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Leistungsdaten wurden erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerLeistungsdaten.class)))
	@ApiResponse(responseCode = "400", description = "Die Eingabedaten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten hinzuzufügen.")
	@ApiResponse(responseCode = "409", description = "Daten für die Leistungsdaten (z.B. Fächer) wurden nicht gefunden und konnten nicht zugeordnet werden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchuelerLeistungsdaten(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Leistungsdaten ohne ID, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerLeistungsdaten.class))) final SchuelerLeistungsdatenCreateRequest dto,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenWriteAccess(request)
				.getSchuelerLeistungsdatenController()
				.create(dto);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen mehrerer Leistungsdaten in einer Transaktion.
	 *
	 * @param schema    das Datenbankschema
	 * @param dtos      die Daten der neuen Leistungsdaten
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den neuen Leistungsdaten
	 */
	@POST
	@Path("/leistungsdaten/create/multiple")
	@Operation(summary = "Erstellt mehrere neue Leistungsdaten und gibt die zugehörigen Objekte zurück.",
			description = "Erstellt mehrere neue Leistungsdaten in einer Transaktion und gibt die zugehörigen Objekte in der Reihenfolge der "
					+ "Anfrage zurück. Schlägt das Anlegen eines Eintrags fehl, so werden keine Leistungsdaten angelegt. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Hinzufügen von Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Leistungsdaten wurden erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = SchuelerLeistungsdaten.class))))
	@ApiResponse(responseCode = "400", description = "Die Eingabedaten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten hinzuzufügen.")
	@ApiResponse(responseCode = "409", description = "Daten für die Leistungsdaten (z.B. Fächer) wurden nicht gefunden und konnten nicht zugeordnet werden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchuelerLeistungsdatenMultiple(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Leistungsdaten ohne ID, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(
									schema = @Schema(implementation = SchuelerLeistungsdaten.class)))) final List<SchuelerLeistungsdatenCreateRequest> dtos,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenWriteAccess(request)
				.getSchuelerLeistungsdatenController()
				.createMultiple(dtos);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Leistungsdaten.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der Leistungsdaten
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/leistungsdaten/delete/multiple")
	@Operation(summary = "Entfernt mehrere Leistungsdaten.",
			description = "Entfernt mehrere Leistungsdaten. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Entfernen von Leistungsdaten hat.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "400", description = "Die Liste der IDs ist null oder enthält null-Werte.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Leistungsdaten zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchuelerLeistungsdatenMultiple(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Leistungsdaten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withLeistungsdatenWriteAccess(request)
				.getSchuelerLeistungsdatenController()
				.deleteMultiple(ids);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste aller Erzieher.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 * @param id        die ID des Schülers, dessen Erzieher zurückgegeben werden.
	 *
	 * @return die Liste mit den einzelnen Erziehern
	 */
	@GET
	@Path("/{id : \\d+}/erzieher")
	@Operation(summary = "Gibt die Stammdaten der Erzieher zurück.",
			description = "Erstellt eine Liste aller in der Datenbank vorhandenen Erzieher unter Angabe der Schüler-ID"
					+ "des Vor- und Nachnamens, Erzieherart, Kontaktdaten, ob sie in der Anwendung sichtbar bzw. änderbar sein sollen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Erzieherdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Erzieherstammdaten",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ErzieherStammdaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Erzieherdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Erzieher-Einträge gefunden")
	public Response getSchuelerErzieher(@PathParam("schema") final String schema, @PathParam("id") final long id, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> (new DataErzieherStammdaten(conn)).getListBySchuelerIdAsResponse(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN);
	}



	/**
	 *
	 * Erzeugt einen Erzieher-Eintrag und gibt diesen zurück
	 *
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchueler   die ID des Schülers, bei dem der Erziehungsberechtigte angelegt werden soll
	 * @param pos          die Position, an der die Daten in die Datenbank gespeichert werden sollen
	 * @param is           der InputStream, mit dem JSON-Patch-Objekt der Erzieherdaten
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return HTTP_201 und die angelegten Erzieherdaten, wenn erfolgreich.
	 *         HTTP_400, wenn Fehler bei der Validierung auftreten HTTP_403 bei fehlender Berechtigung,
	 *         HTTP_404, wenn der Eintrag nicht gefunden wurde
	 *
	 */
	@POST
	@Path("/erzieher/new/{idSchueler : \\d+}/{pos : [12]}")
	@Operation(summary = "Erstellt einen neuen Erziehereintrag (Position 1 oder Position 2) für einen Schüler.",
			description = "Erstellt einen neuen Erziehereintrag einen Schüler. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern"
					+ " von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Erzieherdaten des Schülers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErzieherStammdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzulegen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Erzieher-Eintrag mit der angegebenen ID gefunden")
	public Response addSchuelerErzieher(@PathParam("schema") final String schema, @PathParam("idSchueler") final long idSchueler,
			@PathParam("pos") final int pos,
			@RequestBody(description = "Die Erzieherdaten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = ErzieherStammdaten.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataErzieherStammdaten(conn, idSchueler, pos).addAsResponse(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage des Katalogs der Übergangsempfehlungen der
	 * Grundschule für die Sekundarstufe I.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Übergangsempfehlungen der Grundschule für die Sekundarstufe I.
	 */
	@GET
	@GZIP
	@Path("/allgemein/uebergangsempfehlung")
	@Operation(summary = "Gibt den Katalog der Übergangsempfehlungen der Grundschule für die Sekundarstufe I zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhandenen Übergangsempfehlungen der Grundschule für die Sekundarstufe I. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen", content = @Content(mediaType = "application/json",
			array = @ArraySchema(schema = @Schema(implementation = UebergangsempfehlungKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getKatalogUebergangsempfehlung(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogUebergangsempfehlung().getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Katalogs der Herkünfte von Schülern.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Herkünfte von Schülern.
	 */
	@GET
	@GZIP
	@Path("/allgemein/herkuenfte")
	@Operation(summary = "Gibt den Katalog der Herkünfte von Schülern zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhandenen Herkünfte von Schülern. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HerkunftKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getKatalogHerkuenfte(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogHerkuenfte().getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Katalogs der Herkunftsarten bei Schülern.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Herkunftsarten bei Schülern.
	 */
	@GET
	@GZIP
	@Path("/allgemein/herkunftsarten")
	@Operation(summary = "Gibt den Katalog der Herkunftsarten bei Schülern zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhandenen Herkunftsarten bei Schülern. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = HerkunftsartenKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getKatalogHerkunftsarten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogHerkunftsarten().getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Vermerke eines Schülers.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden
	 *                soll
	 * @param id        die Datenbank-ID zur Identifikation des Schülers
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Vermerkdaten des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/vermerke")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Vermerkdaten.",
			description = "Liest die Vermerkdaten des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten und Vermerke besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Vermerkdaten des Schülers",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerVermerke.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Vermerk-Eintrag mit der angegebenen ID gefunden")
	public Response getVermerkdaten(@PathParam("schema") final String schema, @PathParam("id") final long id, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuelerVermerke(conn).getBySchuelerIdAsResponse(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Vermerke eines Schülers.
	 *
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden
	 *                soll
	 * @param vermerkArt   die Datenbank-ID zur Identifikation des Vermerart
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die Vermerkdaten des Schülers
	 */
	@GET
	@Path("/vermerke/vermerkart/{vermerkArt : \\d+}")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Vermerkdaten.",
			description = "Liest die Vermerkdaten des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten und Vermerke besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Vermerkdaten des Schülers",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerVermerke.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Vermerk-Eintrag mit der angegebenen ID gefunden")
	public Response getVermerkdatenByVermerkArt(@PathParam("schema") final String schema, @PathParam("vermerkArt") final long vermerkArt,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuelerVermerke(conn).getListByVermerkartIdAsResponse(vermerkArt),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen der Vermerke eines Schülers.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param vid       die ID des Vermerkes welcher gepatches wird
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/vermerke/{vid : \\d+}")
	@Operation(summary = "Liefert zu der ID des Schülers.",
			description = "Passt die Vermerke zu der angegebenen Schüler-ID und der angegeben VermerkeId an und speichert das Ergebnis in der Datenbank."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Sprachbelegungen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Vermerke integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Vermerkdaten der Schüler zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden oder keine Sprachbelegung für die Sprache gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerVermerke(@PathParam("schema") final String schema, @PathParam("vid") final long vid,
			@RequestBody(description = "Der Patch für die Vermerke", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerVermerke.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuelerVermerke(conn).patchAsResponse(vid, is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_VERMERKE_AENDERN);
	}


	/**
	 *
	 * Erzeugt einen Schüler-Vermerk und gibt diesen zurück
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return HTTP_201 und der angelegte Schüler-Vermerk, wenn erfolgreich. <br>
	 *         HTTP_400, wenn Fehler bei der Validierung auftreten HTTP_403 bei fehlender Berechtigung,<br>
	 *         HTTP_404, wenn der Eintrag nicht gefunden wurde
	 */
	@POST
	@Path("/vermerke")
	@Operation(summary = "Erstellt einen neuen Vermerk Eintrag", description = "Erstellt einen neuen Vermerk Eintrag"
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Vermerkdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Vermerke des Schülers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerVermerke.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Vermerke anzulegen.")
	public Response addVermerk(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des Vermerks", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerVermerke.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuelerVermerke(conn).addAsResponse(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_VERMERKE_AENDERN);
	}


	/**
	 * Löscht ein SchülerVermerk-Eintrag anhand dessen Id
	 *
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param schuelerID   die Schüler-ID
	 * @param idVermerk    die Datenbank-ID des Schüler-Vermerks
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return HTTP_204, wenn erfolgreich. <br>
	 *         HTTP_403 bei fehlender Berechtigung,<br>
	 *         HTTP_404, wenn der Eintrag nicht gefunden wurde
	 */
	@DELETE
	@Path("/{id : \\d+}/vermerke/{idVermerk : \\d+}")
	@Operation(summary = "Löscht einen Schüler-Vermerk", description = "Löscht einen Schüler-Vermerk"
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schüler-Vermerken besitzt.")
	@ApiResponse(responseCode = "204", description = "Der Vermerk des Schülers wurde gelöscht")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzulegen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Vermerk mit der angegebenen ID gefunden")
	public Response deleteSchuelerVermerk(@PathParam("schema") final String schema, @PathParam("id") final long schuelerID,
			@PathParam("idVermerk") final long idVermerk, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuelerVermerke(conn).deleteAsResponse(idVermerk),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_VERMERKE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Vermerkeinträge von Schülern.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der Vermerkeinträge
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. der gelöschten Vermerkeinträge
	 */
	@DELETE
	@Path("/vermerk/multiple")
	@Operation(summary = "Entfernt einen oder mehrerer Vermerkeinträge bei Schülern.",
			description = "Entfernt einen oder mehrerer Vermerkeinträge bei Schülern, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Vermerkeinträge wurden erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Long.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Vermerkeinträge zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Mindestens ein Vermerkeintrag ist nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchuelerVermerke(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Vermerkeinträge",
					required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream ids,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuelerVermerke(conn).deleteMultipleAsResponse(JSONMapper.toListOfLong(ids)),
				request, ServerMode.STABLE, BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_VERMERKE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Einwilligungen eines Schülers.
	 *
	 * @param schema       das Datenbankschema, auf welchem die Abfrage ausgeführt werden soll
	 * @param idSchueler   die Datenbank-ID zur Identifikation des Schülers
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die Einwilligungen des Schülers
	 */
	@GET
	@Path("/{idSchueler : \\d+}/einwilligungen")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Einwilligungen.",
			description = "Liest die Einwilligungen des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Einwilligungen des Schülers",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerEinwilligung.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Einwilligungen für den Schüler mit der angegebenen ID gefunden")
	public Response getSchuelerEinwilligungen(@PathParam("schema") final String schema, @PathParam("idSchueler") final long idSchueler,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerEinwilligungController()
				.getListByIdSchueler(idSchueler);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Einwilligung.
	 *
	 * @param schema               das Datenbankschema, auf welchem der Patch ausgeführt werden soll
	 * @param idSchueler           die Schüler-ID
	 * @param idEinwilligungsart   die ID der Einwilligungsart, zu welcher die zu patchende Einwilligung gehört
	 * @param patch                das partielle Update als {@link SchuelerEinwilligungPatchRequest}
	 * @param request              die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/{idSchueler : \\d+}/einwilligungen/{idEinwilligungsart : \\d+}")
	@Operation(summary = "Passt die Einwilligung zu der angegebenen Schüler- und Einwilligungsart-ID an.",
			description = "Passt die Einwilligung zu der angegebenen Schüler- und Einwilligungsart-ID an und speichert das Ergebnis in der Datenbank."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schüler-Einwilligungen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Einwilligung integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Einwilligungen der Schüler zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler oder keine Einwilligung der angegebenen Art gefunden.")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde."
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerEinwilligung(@PathParam("schema") final String schema, @PathParam("idSchueler") final long idSchueler,
			@PathParam("idEinwilligungsart") final long idEinwilligungsart,
			@RequestBody(description = "Der Patch für die Einwilligung", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerEinwilligung.class))) final SchuelerEinwilligungPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withEinwilligungenWriteAccess(request)
				.getSchuelerEinwilligungController()
				.patch(idSchueler, idEinwilligungsart, patch);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der KAOADaten eines Schülers.
	 *
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchueler   die Datenbank-ID zur Identifikation des Schülers
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die KAOADaten des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/kaoa")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen KAOADaten.",
			description = "Liest die KAOADaten des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die KAOADaten des Schülers",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerKAoADaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-KAoA-Eintrag mit der angegebenen ID gefunden")
	public Response getKAoAdaten(@PathParam("schema") final String schema, @PathParam("id") final long idSchueler,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerKAoAController()
				.getList(idSchueler);
	}


	/**
	 *
	 * Erzeugt einen SchuelerKAoADaten-Eintrag und gibt diesen zurück
	 *
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchueler   die Schüler-ID
	 * @param input        die Daten der neuen KAoA-Daten
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return HTTP_201 und die angelegten SchuelerKAoADaten, wenn erfolgreich. <br>
	 *         HTTP_400, wenn Fehler bei der Validierung auftreten HTTP_403 bei
	 *         fehlender Berechtigung,<br>
	 *         HTTP_404, wenn der Eintrag nicht gefunden wurde
	 *
	 */
	@POST
	@Path("/{id : \\d+}/kaoa/create")
	@Operation(summary = "Erstellt einen neuen SchuelerKAoADaten Eintrag", description = "Erstellt einen neuen SchuelerKAoADaten Eintrag"
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von SchülerKAoADaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Die KAOADaten des Schülers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerKAoADaten.class)))
	@ApiResponse(responseCode = "400", description = "Fehler bei der Datenvalidierung")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzulegen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-KAoA-Eintrag mit der angegebenen ID gefunden")
	public Response addKAoAdaten(@PathParam("schema") final String schema, @PathParam("id") final long idSchueler,
			@RequestBody(description = "Die KAoa Daten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerKAoADaten.class))) final SchuelerKAoACreateRequest input,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withKAoAWriteAccess(request)
				.getSchuelerKAoAController()
				.create(idSchueler, input);
	}


	/**
	 * Ändert einen SchuelerKAoADaten-Eintrag anhand seiner ID
	 *
	 * @param schema           das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchueler       die Schüler-ID
	 * @param schuelerKAoAId   die Datenbank-ID der Schüler-KAoA-Daten
	 * @param patch            das partielle Update als {@link SchuelerKAoAPatchRequest}
	 * @param request          die Informationen zur HTTP-Anfrage
	 *
	 * @return HTTP_200 und die aktualisierten SchuelerKAoADaten, wenn erfolgreich
	 *
	 */
	@PATCH
	@Path("/{id : \\d+}/kaoa/{skid : \\d+}")
	@Operation(summary = "Ändert einen SchuelerKAoADaten Eintrag", description = "Ändert einen SchuelerKAoADaten Eintrag"
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von SchülerKAoADaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die aktualisierten KAOADaten des Schülers",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerKAoADaten.class)))
	@ApiResponse(responseCode = "400", description = "Fehler bei der Datenvalidierung")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzulegen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-KAoA-Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchKAoADaten(@PathParam("schema") final String schema, @PathParam("id") final long idSchueler,
			@PathParam("skid") final long schuelerKAoAId,
			@RequestBody(description = "Die KAoA Daten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerKAoADaten.class))) final SchuelerKAoAPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withKAoAWriteAccess(request)
				.getSchuelerKAoAController()
				.patch(idSchueler, schuelerKAoAId, patch);
	}


	/**
	 * Löscht ein SchuelerKAoADaten-Eintrag anhand dessen Id
	 *
	 * @param schema           das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchueler       die Schüler-ID
	 * @param schuelerKAoAID   die Datenbank-ID der Schüler-KAoA-Daten
	 * @param request          die Informationen zur HTTP-Anfrage
	 *
	 * @return HTTP_200 und die LongIdOperationResponse, wenn erfolgreich. <br>
	 *         HTTP_403 bei fehlender Berechtigung,<br>
	 *         HTTP_404, wenn der Eintrag nicht gefunden wurde
	 */
	@DELETE
	@Path("/{id : \\d+}/kaoa/{skid : \\d+}")
	@Operation(summary = "Löscht einen SchuelerKAoADaten Eintrag", description = "Löscht einen SchuelerKAoADaten Eintrag"
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von SchülerKAoADaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die KAOADaten des Schülers wurden gelöscht",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LongIdOperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzulegen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-KAoA-Eintrag mit der angegebenen ID gefunden")
	public Response deleteKAoAdaten(@PathParam("schema") final String schema, @PathParam("id") final long idSchueler,
			@PathParam("skid") final long schuelerKAoAID, @Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withKAoAWriteAccess(request)
				.getSchuelerKAoAController()
				.delete(idSchueler, schuelerKAoAID);
	}



	/**
	 * Die OpenAPI-Methode für die Abfrage der Sprachbelegungen eines Schülers.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Schülers
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Spachbelegungen des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/sprachen/belegungen")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Sprachbelegungen.",
			description = "Liest die Spachbelegungen des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Spachbelegungen des Schülers",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = Sprachbelegung.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Spachbelegungen anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler mit der angegebenen ID gefunden")
	public Response getSchuelerSprachbelegungen(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenReadAccess(request)
				.getSchuelerSprachenfolgeController()
				.getList(id);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Sprachbelegung eines Schülers in einer Sprache.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Schülers
	 * @param sprache   das Sprachkürzel der Sprache
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Spachbelegungen des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/sprache/{sprache : [A-Z]+}/belegung")
	@Operation(summary = "Liefert zu der ID des Schülers und dem Sprachkürzel die zugehörige Sprachbelegung.",
			description =
					"Liest die Spachbelegungen zu der Sprache mit dem angegebenen Sprachkürzel des Schülers mit der angegebenen ID aus der Datenbank und liefert diese zurück. "
							+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Spachbelegung des Schülers",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Sprachbelegung.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Spachbelegung anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler mit der angegebenen ID gefunden")
	public Response getSchuelerSprachbelegung(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@PathParam("sprache") final @NotNull String sprache, @Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenReadAccess(request)
				.getSchuelerSprachenfolgeController()
				.get(id, sprache);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen der Sprachbelegung eines Schülers in einer Sprache.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Schülers
	 * @param sprache   das Sprachkürzel der Sprache
	 * @param patch     der Patch für die Sprachbelegung
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Response mit der aktualisierten Sprachbelegung
	 */
	@PATCH
	@Path("/{id : \\d+}/sprache/{sprache : [A-Z]+}/belegung")
	@Operation(summary = "Liefert zu der ID des Schülers und dem Sprachkürzel die zugehörige Sprachbelegung.",
			description =
					"Passt die Sprachbelegung zu der angegebenen Schüler-ID und dem angegebenen Sprachkürzel an und speichert das Ergebnis in der Datenbank. "
							+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Sprachbelegungen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Sprachbelegung integriert.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Sprachbelegung.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Sprachbelegungen zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden oder keine Sprachbelegung für die Sprache gefunden")
	@ApiResponse(responseCode = "409",
			description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerSprachbelegung(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@PathParam("sprache") final @NotNull String sprache, @RequestBody(description = "Der Patch für die Sprachbelegung", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Sprachbelegung.class))) final SchuelerSprachenfolgePatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenWriteAccess(request)
				.getSchuelerSprachenfolgeController()
				.patch(id, sprache, patch);
	}


	/**
	 * Erzeugt eine Sprachbelegung für den Schüler mit der angegebenen ID.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Schüler-ID
	 * @param input     die Daten der neuen Sprachbelegung
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Response im Erfolgsfall mit der neuen Sprachbelegung
	 */
	@POST
	@Path("/{id : \\d+}/sprachen/belegungen")
	@Operation(summary = "Erstellt einen neuen Sprachbelegung für einen Schüler", description = "Erstellt eine neuen Sprachbelegung "
			+ "für den Schüler mit der angegebenen ID. "
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Sprachbelegungen besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Sprachbelegung des Schülers",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Sprachbelegung.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Sprachbelegung anzulegen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler mit der angegebenen ID oder keine Sprache mit dem Kürzel gefunden.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchuelerSprachbelegung(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Die Sprachbelegung", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Sprachbelegung.class))) final SchuelerSprachenfolgeCreateRequest input,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenWriteAccess(request)
				.getSchuelerSprachenfolgeController()
				.create(id, input);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Sprachbelegungen.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der zu löschenden Sprachbelegungen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/sprachen/belegungen/delete/multiple")
	@Operation(summary = "Entfernt mehrere Sprachbelegungen.",
			description = "Entfernt mehrere Sprachbelegungen. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern "
					+ "der Sprachbelegungen der betroffenen Schüler besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "400", description = "Die Liste der IDs ist null oder enthält null-Werte.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Sprachbelegungen zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchuelerSprachbelegungen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Sprachbelegungen", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenWriteAccess(request)
				.getSchuelerSprachenfolgeController()
				.deleteMultiple(ids);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Sprachprüfungen eines Schülers.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Schülers
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Spachprüfungen des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/sprachen/pruefungen")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Sprachprüfungen.",
			description = "Liest die Sprachprüfungen des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Sprachprüfungen des Schülers",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = Sprachpruefung.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Sprachprüfungen anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler mit der angegebenen ID gefunden")
	public Response getSchuelerSprachpruefungen(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenReadAccess(request)
				.getSchuelerSprachpruefungController()
				.getList(id);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Sprachprüfung eines Schülers in einer Sprache.
	 *
	 * @param schema      das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id          die Datenbank-ID zur Identifikation des Schülers
	 * @param idEintrag   die ID des Eintrages der Sprachprüfung
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die Spachprüfung des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/sprache/{idEintrag : \\d+}/pruefung")
	@Operation(summary = "Liefert zu der ID des Schülers und der ID des Eintrages die zugehörige Sprachprüfung.",
			description =
					"Liest die Sprachprüfung mit der angegebenen Eintrag-ID des Schülers mit seiner angegebenen ID aus der Datenbank und liefert diese zurück. "
							+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Sprachprüfung des Schülers",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Sprachpruefung.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Sprachprüfung anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler mit der angegebenen ID oder kein Sprachprüfungs-Eintrag mit der angegebenen Eintrags-ID "
			+ "für diesen Schüler gefunden")
	public Response getSchuelerSprachpruefung(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@PathParam("idEintrag") final long idEintrag, @Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenReadAccess(request)
				.getSchuelerSprachpruefungController()
				.get(id, idEintrag);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen der Sprachprüfung eines Schülers in einer Sprache.
	 *
	 * @param schema      das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id          die Datenbank-ID zur Identifikation des Schülers
	 * @param idEintrag   die ID des Eintrages der Sprachprüfung
	 * @param patch       der Patch für die Sprachprüfung
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die Response mit der aktualisierten Sprachprüfung
	 */
	@PATCH
	@Path("/{id : \\d+}/sprache/{idEintrag : \\d+}/pruefung")
	@Operation(summary = "Passt die zu der ID des Schülers und der ID des Eintrages zugehörige Sprachprüfung an.",
			description =
					"Passt die Sprachprüfung zu der angegebenen Schüler-ID und der angegebenen Eintrags-ID an und speichert das Ergebnis in der Datenbank. "
							+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Sprachprüfungen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Sprachprüfung integriert.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Sprachpruefung.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Sprachprüfungen zu ändern.")
	@ApiResponse(responseCode = "404",
			description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden oder kein Sprachprüfungs-Eintrag mit der angegebenen "
					+ "Eintrags-ID für diesen Schüler gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerSprachpruefung(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@PathParam("idEintrag") final long idEintrag, @RequestBody(description = "Der Patch für die Sprachprüfung", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Sprachpruefung.class))) final SchuelerSprachpruefungPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenWriteAccess(request)
				.getSchuelerSprachpruefungController()
				.patch(id, idEintrag, patch);
	}


	/**
	 * Erzeugt eine Sprachprüfung für den Schüler mit der angegebenen ID.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Schüler-ID
	 * @param input     die Daten der neuen Sprachprüfung
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Response im Erfolgsfall mit der neuen Sprachprüfung
	 */
	@POST
	@Path("/{id : \\d+}/sprachen/pruefungen")
	@Operation(summary = "Erstellt eine neue Sprachprüfung für einen Schüler", description = "Erstellt eine neue Sprachprüfung "
			+ "für den Schüler mit der angegebenen ID. "
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Sprachprüfungen besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Sprachprüfung des Schülers",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Sprachpruefung.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten der Sprachprüfung sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Sprachprüfung anzulegen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler mit der angegebenen ID gefunden.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchuelerSprachpruefung(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Die Sprachprüfung", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Sprachpruefung.class))) final SchuelerSprachpruefungCreateRequest input,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenWriteAccess(request)
				.getSchuelerSprachpruefungController()
				.create(id, input);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Sprachprüfungen.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der zu löschenden Sprachprüfungen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/sprachen/pruefungen/delete/multiple")
	@Operation(summary = "Entfernt mehrere Sprachprüfungen.",
			description = "Entfernt mehrere Sprachprüfungen. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern "
					+ "der Sprachprüfungen der betroffenen Schüler besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "400", description = "Die Liste der IDs ist null oder enthält null-Werte.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Sprachprüfungen zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchuelerSprachpruefungen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Sprachprüfungen", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withLeistungsdatenWriteAccess(request)
				.getSchuelerSprachpruefungController()
				.deleteMultiple(ids);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Lernplattformen eines Schülers.
	 *
	 * @param schema       das Datenbankschema, auf welchem die Abfrage ausgeführt werden soll
	 * @param idSchueler   die Datenbank-ID zur Identifikation des Schülers
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die Lernplattformen des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/lernplattformen")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Lernplattformen.",
			description = "Liest die Lernplattformen des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Lernplattformen des Schülers",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerLernplattform.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Lernplattform für den Schüler mit der angegebenen ID gefunden")
	public Response getSchuelerLernplattformen(@PathParam("schema") final String schema, @PathParam("id") final long idSchueler,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withReadAccess(request)
				.getSchuelerLernplattformController()
				.getListByIdSchueler(idSchueler);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Lernplattform.
	 *
	 * @param schema            das Datenbankschema, auf welchem der Patch ausgeführt werden soll
	 * @param idSchueler        die Schüler-ID
	 * @param idLernplattform   die ID der Lernplattform, zu welcher die zu patchende Einwilligung gehört
	 * @param patch             das partielle Update als {@link SchuelerLernplattformPatchRequest}
	 * @param request           die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/{id : \\d+}/lernplattformen/{idLernplattform : \\d+}")
	@Operation(summary = "Passt die Einwilligung zu der angegebenen Schüler- und Einwilligungsart-ID an.",
			description = "Passt die Einwilligung zu der angegebenen Schüler- und Einwilligungsart-ID an und speichert das Ergebnis in der Datenbank."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schüler-Einwilligungen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Lernplattform integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Lernplattform der Schüler zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler oder keine Lernplattform der angegebenen Art gefunden.")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde."
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerLernplattform(@PathParam("schema") final String schema, @PathParam("id") final long idSchueler,
			@PathParam("idLernplattform") final long idLernplattform,
			@RequestBody(description = "Der Patch für die Lernplattformen eines Schülers", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerLernplattform.class))) final SchuelerLernplattformPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory
				.withWriteAccess(request)
				.getSchuelerLernplattformController()
				.patch(idSchueler, idLernplattform, patch);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Telefoneinträge eines Schülers.
	 *
	 * @param schema       das Datenbankschema, auf welchem die Abfrage ausgeführt werden soll
	 * @param idSchueler   die Datenbank-ID zur Identifikation des Schülers
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die Telefoneinträge des Schülers
	 */
	@GET
	@Path("/{id : \\d+}/telefone")
	@Operation(summary = "Liefert zu der ID des Schülers die zugehörigen Telefoneinträge.",
			description = "Liest die Telefoneinträge des Schülers zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Telefoneinträge des Schülers, ggf. eine leere Liste",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerTelefon.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schülerdaten anzusehen.")
	public Response getSchuelerTelefone(@PathParam("schema") final String schema, @PathParam("id") final long idSchueler,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withReadAccess(request)
				.getSchuelerTelefonController()
				.getListBySchuelerId(idSchueler);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage eines Telefoneintrags eines Schülers.
	 *
	 * @param schema             das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idTelefoneintrag   die Datenbank-ID zur Identifikation des Schülertelefons
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return die Daten zu dem Telefoneintrag
	 */
	@GET
	@Path("/telefon/{id : \\d+}")
	@Operation(summary = "Liefert zu der ID des Telefoneintrags die zugehörigen Daten.",
			description = "Liest die Daten des Telefoneintrags zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Daten des Schülertelefons",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerTelefon.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Telefoneintrag mit der angegebenen ID gefunden")
	public Response getSchuelerTelefon(@PathParam("schema") final String schema, @PathParam("id") final long idTelefoneintrag,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withReadAccess(request)
				.getSchuelerTelefonController()
				.getById(idTelefoneintrag);
	}

	/**
	 * Erzeugt einen neuen Telefoneintrag für den Schüler mit der übergebenen ID und gibt den Eintrag zurück.
	 *
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idSchueler   die ID des Schülers bei dem der Eintrag erzeugt werden soll
	 * @param dto          die Daten des neuen Telefoneintrags
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return HTTP_201, bei Erfolg und Rückgabe des angelegten Schülertelefoneintrags <br>
	 *         HTTP_400, wenn Fehler bei der Validierung auftreten oder die ID der Telefonart ungültig ist <br>
	 *         HTTP_403, bei einer fehlenden Berechtigung<br>
	 *         HTTP_404, wenn kein Schüler oder keine Telefonart zu der ID gefunden wurde
	 */
	@POST
	@Path("/{idSchueler : \\d+}/telefon")
	@Operation(summary = "Erstellt einen neuen Schülertelefoneintrag", description = "Erstellt einen neuen Schülertelefoneintrag. "
			+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Der neue Telefoneintrag für den Schüler",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerTelefon.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten sind fehlerhaft oder die ID der Telefonart ist ungültig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Telefoneinträge für Schüler anzulegen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler oder keine Telefonart mit der angegebenen ID gefunden")
	public Response addSchuelerTelefon(@PathParam("schema") final String schema, @PathParam("idSchueler") final long idSchueler,
			@RequestBody(description = "Der zu erstellende Telefoneintrag für den Schüler", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerTelefon.class))) final SchuelerTelefonCreateRequest dto,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withWriteAccess(request)
				.getSchuelerTelefonController()
				.create(idSchueler, dto);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen eines Telefoneintrags eines Schülers.
	 *
	 * @param schema             das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param idTelefoneintrag   die ID des Telefoneintrags der gepatcht werden soll
	 * @param patch              der Patch für den Telefoneintrag
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return HTTP_200, bei Erfolg und Rückgabe des geänderten Telefoneintrags <br>
	 *         HTTP_400, wenn der Patch fehlerhaft ist oder die ID der Telefonart ungültig ist <br>
	 *         HTTP_403, bei einer fehlenden Berechtigung<br>
	 *         HTTP_404, wenn kein Telefoneintrag oder keine Telefonart zu der ID gefunden wurde
	 */
	@PATCH
	@Path("/telefon/{id : \\d+}")
	@Operation(summary = "Passt einen Telefoneintrag eines Schülers an.",
			description = "Passt die Telefoneintrag mit der angegeben Telefon-ID an und speichert das Ergebnis in der Datenbank."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Telefoneinträgen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in den Telefoneintrag integriert.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerTelefon.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut oder die ID der Telefonart ist ungültig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Telefondaten der Schüler zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Schülertelefoneintrag oder keine Telefonart mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuelerTelefon(@PathParam("schema") final String schema, @PathParam("id") final long idTelefoneintrag,
			@RequestBody(description = "Der Patch für den Telefoneintrag", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerTelefon.class))) final SchuelerTelefonPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withWriteAccess(request)
				.getSchuelerTelefonController()
				.patch(idTelefoneintrag, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Telefoneinträge von Schülern.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der Telefoneinträge
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Ergebnissen der Lösch-Operationen
	 */
	@DELETE
	@Path("/telefon/multiple")
	@Operation(summary = "Entfernt einen oder mehrerer Telefoneinträge bei Schülern.",
			description = "Entfernt einen oder mehrerer Telefoneinträge bei Schülern, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "400", description = "Die Liste der IDs ist null oder enthält null-Werte.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Telefoneinträge zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchuelerTelefone(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Telefoneinträge",
					required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withWriteAccess(request)
				.getSchuelerTelefonController()
				.deleteMultiple(ids);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für die Fahrschülerarten.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Fahrschülerarten
	 */
	@GET
	@GZIP
	@Path("/fahrschuelerarten")
	@Operation(summary = "Gibt den Katalog der Fahrschülerarten zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Fahrschülerarten unter Angabe der ID, eines Kürzels und der Bezeichnung. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Fahrschülerarten-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Fahrschuelerart.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Fahrschülerart-Katalog-Einträge gefunden")
	public Response getFahrschuelerarten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withReadAccessStable(request)
				.getFahrschuelerartController()
				.getAll();
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen einer neuen Fahrschülerart.
	 *
	 * @param schema    das Datenbankschema
	 * @param dto       die Daten der neuen Fahrschülerart
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der erstellten Fahrschülerart
	 */
	@POST
	@Path("/fahrschuelerarten/create")
	@Operation(summary = "Erstellt einer neuen Fahrschülerart und gibt das erstellte Objekt zurück.",
			description = "Erstellt einer neuen Fahrschülerart und gibt das erstellte Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Erstellen neuer Fahrschülerarten besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Fahrschülerart wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Fahrschuelerart.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Fahrschülerarten anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addFahrschuelerart(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Fahrschülerart ohne ID, da diese automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Fahrschuelerart.class))) final FahrschuelerartCreateRequest dto,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getFahrschuelerartController()
				.create(dto);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Fahrschülerart.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Fahrschülerart
	 * @param patch     der Patch für die Fahrschülerart
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/{id : \\d+}/fahrschuelerarten")
	@Operation(summary = "Patched Fahrschülerart.",
			description = "Passt die Fahrschülerart zu der angegebenen ID an und speichert das Ergebnis in der Datenbank. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Fahrschülerarten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die aktualisierte Fahrschülerart",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Fahrschuelerart.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Fahrschülerarten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Keine Fahrschülerart mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchFahrschuelerart(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Fahrschülerart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Fahrschuelerart.class))) final FahrschuelerartPatchRequest patch,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getFahrschuelerartController()
				.patch(id, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Fahrschülerarten.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der Fahrschülerarten
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/fahrschuelerarten/delete/multiple")
	@Operation(summary = "Entfernt mehrere Fahrschülerarten.",
			description = "Entfernt mehrere Fahrschülerarten, insofern, die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Fahrschülerarten wurden erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "400", description = "Die Liste der IDs ist null oder enthält null-Werte.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteFahrschuelerarten(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Fahrschülerarten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids, @Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withDeleteAccessStable(request)
				.getFahrschuelerartController()
				.deleteMultiple(ids);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Förderempfehlungen eines Schüler-Lernabschnitts.
	 *
	 * @param schema      das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param abschnitt   die ID des Schüler-Lernabschnitts
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die Förderempfehlungen des Schüler-Lernabschnitts
	 */
	@GET
	@Path("/lernabschnittsdaten/{abschnitt : \\d+}/foerderempfehlungen")
	@Operation(summary = "Liefert zu der ID des Schüler-Lernabschnitts die zugehörigen Förderempfehlungen.",
			description = "Liest die Förderempfehlungen des Schüler-Lernabschnitts zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Förderempfehlungen des Schüler-Lernabschnitts, ggf. eine leere Liste",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerFoerderempfehlung.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Lernabschnitt mit der angegebenen ID gefunden")
	public Response getFoerderempfehlungenByIdLernabschnittsdaten(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withReadAccess(request)
				.getSchuelerFoerderempfehlungController()
				.getListByLernabschnitt(abschnitt);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen einer Förderempfehlung für einen Schüler-Lernabschnitt.
	 *
	 * @param schema    das Datenbankschema
	 * @param dto       die Daten der Förderempfehlung
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der erstellten Förderempfehlung
	 */
	@POST
	@Path("/lernabschnittsdaten/foerderempfehlung/create")
	@Operation(summary = "Erstellt eine neue Förderempfehlung für einen Schüler-Lernabschnitt und gibt das erstellte Objekt zurück.",
			description = "Erstellt eine neue Förderempfehlung für einen Schüler-Lernabschnitt und gibt das erstellte Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Erstellen neuer Förderempfehlungen besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Förderempfehlung wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerFoerderempfehlung.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten sind fehlerhaft oder der Lernabschnitt bzw. der Lehrer existiert nicht.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Förderempfehlungen anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addFoerderempfehlung(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Förderempfehlung ohne GUID, da diese automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuelerFoerderempfehlung.class))) final SchuelerFoerderempfehlungCreateRequest dto,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withWriteAccess(request)
				.getSchuelerFoerderempfehlungController()
				.create(dto);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage einer Förderempfehlung mit der angegebenen GUID.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param guid      die GUID zur Identifikation der Förderempfehlung
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Förderempfehlung mit der angegebenen GUID
	 */
	@GET
	@Path("/foerderempfehlung/{guid}")
	@Operation(summary = "Liefert die Förderempfehlung mit der angegebenen GUID.",
			description = "Liest die Förderempfehlung mit der angegebenen GUID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Förderempfehlung",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuelerFoerderempfehlung.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Förderempfehlung mit der angegebenen GUID gefunden")
	public Response getFoerderempfehlungById(@PathParam("schema") final String schema, @PathParam("guid") final String guid,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withReadAccess(request)
				.getSchuelerFoerderempfehlungController()
				.getByGuid(guid);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Förderempfehlung.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param guid      die GUID zur Identifikation der Förderempfehlung
	 * @param patch     der Patch für die Förderempfehlung
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/foerderempfehlung/{guid}")
	@Operation(summary = "Passt die Förderempfehlung mit der angegebenen GUID an.",
			description = "Passt die Förderempfehlung mit der angegebenen GUID an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Förderempfehlungen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerFoerderempfehlung.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut oder der Lehrer existiert nicht.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Förderempfehlungen zu ändern.")
	@ApiResponse(responseCode = "404", description = "Keine Förderempfehlung mit der angegebenen GUID gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchFoerderempfehlung(@PathParam("schema") final String schema, @PathParam("guid") final String guid,
			@RequestBody(description = "Der Patch für die Förderempfehlung", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuelerFoerderempfehlung.class))) final SchuelerFoerderempfehlungPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withWriteAccess(request)
				.getSchuelerFoerderempfehlungController()
				.patch(guid, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Förderempfehlungen.
	 *
	 * @param schema    das Datenbankschema
	 * @param guids     die GUIDs der zu löschenden Förderempfehlungen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/foerderempfehlung/delete/multiple")
	@Operation(summary = "Entfernt mehrere Förderempfehlungen.",
			description = "Entfernt mehrere Förderempfehlungen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Entfernen von Förderempfehlungen hat.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StringIdOperationResponse.class))))
	@ApiResponse(responseCode = "400", description = "Die Liste der GUIDs ist null oder enthält null-Werte.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Förderempfehlungen zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteFoerderempfehlungen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die GUIDs der zu löschenden Förderempfehlungen", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = String.class)))) final List<String> guids,
			@Context final HttpServletRequest request) {
		return SchuelerControllerFactory.withWriteAccess(request)
				.getSchuelerFoerderempfehlungController()
				.deleteMultiple(guids);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der SchuelerBetriebe.
	 *
	 * @param idSchueler   die Id des Schülers
	 * @param schema       das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der SchuelerBetriebe
	 */
	@GET
	@Path("/schueler-betriebe/{idSchueler: \\d+}")
	@Operation(summary = "Gibt eine Liste der SchuelerBetriebe zurück.",
			description = "Gibt die SchuelerBetriebe zurück, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste der SchuelerBetriebe.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerBetrieb.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getSchuelerBetriebe(@PathParam("schema") final String schema, @PathParam("idSchueler") final long idSchueler,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuelerBetriebe(conn).getAllAsResponseByIdSchueler(idSchueler),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen eines SchuelerBetriebs.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die ID zur Identifikation des SchuelerBetriebs
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/schueler-betriebe/{id : \\d+}")
	@Operation(summary = "Patched den SchuelerBetrieb mit der angegebenen ID",
			description = "Patched den SchuelerBetrieb mit der angegebenen ID, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchSchuelerBetrieb(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch eines SchuelerBetriebs", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerBetrieb.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> new DataSchuelerBetriebe(conn).patchAsResponse(id, is), request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines Betriebs.
	 *
	 * @param schema    das Datenbankschema
	 * @param is        der Input-Stream mit den Daten des Betriebs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem erstellten Betrieb
	 */
	@POST
	@Path("/schueler-betriebe/create")
	@Operation(summary = "Erstellt einen neuen SchuelerBetrieb und gibt das erstellte Objekt zurück.",
			description = "Erstellt einen neuen SchuelerBetrieb, insofern die notwendigen Berechtigungen vorliegen")
	@ApiResponse(responseCode = "201", description = "Der SchuelerBetrieb wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerBetrieb.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um SchuelerBetriebe anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchuelerBetrieb(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden SchuelerBetriebs.", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuelerBetrieb.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> new DataSchuelerBetriebe(conn).addAsResponse(is), request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer SchuelerBetriebe.
	 *
	 * @param schema    das Datenbankschema
	 * @param is        der InputStream, mit der Liste der zu löschenden IDs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/schueler-betriebe/delete/multiple")
	@Operation(summary = "Entfernt mehrere SchuelerBetriebe.",
			description = "Entfernt mehrere SchuelerBetriebe, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um SchuelerBetriebe zu entfernen.")
	@ApiResponse(responseCode = "404", description = "SchuelerBetriebe nicht vorhanden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchuelerBetriebe(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden SchuelerBetriebe",
					required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransactionOnErrorSimpleResponse(
				conn -> new DataSchuelerBetriebe(conn).deleteMultipleAsSimpleResponseList(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_AENDERN);
	}

}

