package de.svws_nrw.api.server;

import java.io.InputStream;
import java.util.List;

import de.svws_nrw.asd.data.NoteKatalogEintrag;
import de.svws_nrw.asd.data.schueler.EinschulungsartKatalogEintrag;
import de.svws_nrw.asd.data.schueler.SchuelerStatusKatalogEintrag;
import de.svws_nrw.asd.data.schule.BerufskollegAnlageKatalogEintrag;
import de.svws_nrw.asd.data.schule.BerufskollegBerufsebeneKatalogEintrag;
import de.svws_nrw.asd.data.schule.FoerderschwerpunktKatalogEintrag;
import de.svws_nrw.asd.data.schule.KindergartenbesuchKatalogEintrag;
import de.svws_nrw.asd.data.schule.NationalitaetenKatalogEintrag;
import de.svws_nrw.asd.data.schule.OrganisationsformKatalogEintrag;
import de.svws_nrw.asd.data.schule.SchulabschlussAllgemeinbildendKatalogEintrag;
import de.svws_nrw.asd.data.schule.SchulabschlussBerufsbildendKatalogEintrag;
import de.svws_nrw.asd.data.schule.SchuleSchulgliederung;
import de.svws_nrw.asd.data.schule.SchuleStammdaten;
import de.svws_nrw.asd.data.schule.SchulformKatalogEintrag;
import de.svws_nrw.asd.data.schule.SchulgliederungKatalogEintrag;
import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.data.schule.Schulleitung;
import de.svws_nrw.asd.data.schule.VerkehrsspracheKatalogEintrag;
import de.svws_nrw.controller.schule.SchuleControllerFactory;
import de.svws_nrw.controller.schule.katalog.KatalogControllerFactory;
import de.svws_nrw.controller.schule.logoverwaltung.LogoverwaltungControllerFactory;
import de.svws_nrw.controller.schule.schuldatei.SchuldateiControllerFactory;
import de.svws_nrw.controller.schule.schuljahresabschnitt.SchuljahresabschnittControllerFactory;
import de.svws_nrw.controller.schule.schulleitung.SchulleitungControllerFactory;
import de.svws_nrw.controller.schule.teilstandort.TeilstandortControllerFactory;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.StringIdOperationResponse;
import de.svws_nrw.core.data.erzieher.Erzieherart;
import de.svws_nrw.core.data.kataloge.SchulEintrag;
import de.svws_nrw.core.data.schueler.SchuelerVermerkartZusammenfassung;
import de.svws_nrw.core.data.schule.AbgangsartKatalog;
import de.svws_nrw.core.data.schule.AllgemeineMerkmaleKatalogEintrag;
import de.svws_nrw.core.data.schule.Aufsichtsbereich;
import de.svws_nrw.core.data.schule.BerufskollegFachklassenKatalog;
import de.svws_nrw.core.data.schule.Betrieb;
import de.svws_nrw.core.data.schule.BetriebeAnsprechpartner;
import de.svws_nrw.core.data.schule.Betriebsart;
import de.svws_nrw.core.data.schule.Einwilligungsart;
import de.svws_nrw.core.data.schule.Floskel;
import de.svws_nrw.core.data.schule.Floskelgruppe;
import de.svws_nrw.core.data.schule.Lernplattform;
import de.svws_nrw.core.data.schule.Logo;
import de.svws_nrw.core.data.schule.PruefungsordnungKatalogEintrag;
import de.svws_nrw.core.data.schule.Raum;
import de.svws_nrw.core.data.schule.ReligionEintrag;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.core.data.schule.SchulinterneFunktion;
import de.svws_nrw.core.data.schule.SchultraegerKatalogEintrag;
import de.svws_nrw.core.data.schule.Teilstandort;
import de.svws_nrw.core.data.schule.Telefonart;
import de.svws_nrw.core.data.schule.VermerkartEintrag;
import de.svws_nrw.core.data.stundenplan.StundenplanPausenzeit;
import de.svws_nrw.core.data.stundenplan.StundenplanZeitraster;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.JSONMapper;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.data.erzieher.DataErzieherarten;
import de.svws_nrw.data.kataloge.DataKatalogAufsichtsbereiche;
import de.svws_nrw.data.kataloge.DataKatalogPausenzeiten;
import de.svws_nrw.data.kataloge.DataKatalogRaeume;
import de.svws_nrw.data.kataloge.DataKatalogZeitraster;
import de.svws_nrw.data.schueler.DataSchuelerVermerkartenZusammenfassung;
import de.svws_nrw.data.schule.DataBetriebAnsprechpartner;
import de.svws_nrw.data.schule.DataBetriebe;
import de.svws_nrw.data.schule.DataFloskelgruppen;
import de.svws_nrw.data.schule.DataFloskeln;
import de.svws_nrw.data.schule.DataKatalogAbgangsartenAllgemeinbildend;
import de.svws_nrw.data.schule.DataKatalogAbgangsartenBerufsbildend;
import de.svws_nrw.data.schule.DataKatalogAllgemeineMerkmale;
import de.svws_nrw.data.schule.DataKatalogBerufskollegAnlagen;
import de.svws_nrw.data.schule.DataKatalogBerufskollegBerufsebenen;
import de.svws_nrw.data.schule.DataKatalogBerufskollegFachklassen;
import de.svws_nrw.data.schule.DataKatalogEinschulungsarten;
import de.svws_nrw.data.schule.DataKatalogFoerderschwerpunkte;
import de.svws_nrw.data.schule.DataKatalogKindergartenbesuch;
import de.svws_nrw.data.schule.DataKatalogNationalitaeten;
import de.svws_nrw.data.schule.DataKatalogNoten;
import de.svws_nrw.data.schule.DataKatalogOrganisationsformen;
import de.svws_nrw.data.schule.DataKatalogPruefungsordnungen;
import de.svws_nrw.data.schule.DataKatalogSchulabschluesseAllgemeinbildend;
import de.svws_nrw.data.schule.DataKatalogSchulabschluesseBerufsbildend;
import de.svws_nrw.data.schule.DataKatalogSchulformen;
import de.svws_nrw.data.schule.DataKatalogSchulgliederungen;
import de.svws_nrw.data.schule.DataKatalogSchultraeger;
import de.svws_nrw.data.schule.DataKatalogVerkehrssprachen;
import de.svws_nrw.data.schule.DataSchuelerStatus;
import de.svws_nrw.data.schule.DataSchuleStammdaten;
import de.svws_nrw.data.schule.DataSchulen;
import de.svws_nrw.data.schule.DataSchulinterneFunktionen;
import de.svws_nrw.data.schule.DataTelefonarten;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import de.svws_nrw.service.schule.katalog.KatalogServiceFactory;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartCreateRequest;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartPatchRequest;
import de.svws_nrw.service.schule.katalog.einwilligungsart.EinwilligungsartCreateRequest;
import de.svws_nrw.service.schule.katalog.einwilligungsart.EinwilligungsartPatchRequest;
import de.svws_nrw.service.schule.katalog.lernplattform.LernplattformCreateRequest;
import de.svws_nrw.service.schule.katalog.lernplattform.LernplattformPatchRequest;
import de.svws_nrw.service.schule.katalog.religion.ReligionCreateRequest;
import de.svws_nrw.service.schule.katalog.religion.ReligionPatchRequest;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartCreateRequest;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartPatchRequest;
import de.svws_nrw.service.schule.logoverwaltung.LogoCreateRequest;
import de.svws_nrw.service.schule.logoverwaltung.LogoPatchRequest;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungCreateRequest;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungPatchRequest;
import de.svws_nrw.service.schule.schulleitung.SchulleitungCreateRequest;
import de.svws_nrw.service.schule.schulleitung.SchulleitungPatchRequest;
import de.svws_nrw.service.schule.teilstandort.TeilstandortCreateRequest;
import de.svws_nrw.service.schule.teilstandort.TeilstandortPatchRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityResult;
import jakarta.persistence.FieldResult;
import jakarta.persistence.SqlResultSetMapping;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;


/**
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für den Zugriff auf die grundlegenden Daten der Schule aus der SVWS-Datenbank.
 * Ein Zugriff erfolgt über den Pfad https://{Hostname}/db/{schema}/schule/...
 */
@Path("/db/{schema}/schule")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Server")
@SqlResultSetMapping(name = "SQLMappingSchuljahresabschnitte", entities = { @EntityResult(entityClass = Schuljahresabschnitt.class,
		fields = {
				@FieldResult(name = "schuljahr", column = "schuljahr"),
				@FieldResult(name = "abschnitt", column = "abschnitt")
		}) })
public class APISchule {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public APISchule() {
		// leer
	}

	/**
	 * Die OpenAPI-Methode für das Initialisieren des Schema mit einer Schulnummer.
	 * Es wird vorausgesetzt, dass bisher keine Schulnummer in dem Schema festgelegt wurde.
	 *
	 * @param schema       das Datenbankschema, in welchem die Schule angelegt wird
	 * @param schulnummer  die Schulnummer
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den neuen Schulstammdaten
	 */
	@POST
	@Path("/init/{schulnummer : \\d+}")
	@Operation(summary = "Legt die Daten für eine neue Schule an und gibt anschließend die Schulstammdaten zurück.",
			description = "Legt die Daten für eine neue Schule an und gibt anschließend die Schulstammdaten zurück."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Anlegen der Schule besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Schule wurde erfolgreich angelegt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuleStammdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Keine Schule mit der angegebenen Schulnummer gefunden")
	@ApiResponse(responseCode = "409", description = "Fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde, dies ist z.B. der "
			+ "Fall, falls zuvor schon eine Schule angelegt wurde.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response initSchule(@PathParam("schema") final String schema, @PathParam("schulnummer") final int schulnummer,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuleStammdaten(conn).init(schulnummer),
				request, ServerMode.STABLE,
				BenutzerKompetenz.ADMIN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Schulnummer der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Schulnummer
	 */
	@GET
	@Path("/nummer")
	@Operation(summary = "Gibt die Schulnummer der Schule zurück.",
			description = "Liefert die Schulnummer der Schule. Es wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen der Schuldaten"
					+ " besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Schulnummer", content = @Content(mediaType = MediaType.APPLICATION_JSON,
			schema = @Schema(implementation = Integer.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuldaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Schule in der Datenbank vorhanden")
	public Response getSchuleNummer(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuleStammdaten(conn).getSchulnummerResponse(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHULBEZOGENE_DATEN_ANSEHEN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Stammdaten der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den Stammdaten
	 */
	@GET
	@Path("/stammdaten")
	@Operation(summary = "Liefert zu der Schule mit dem angegebenen Schema die zugehörigen Stammdaten.",
			description = "Liest die Stammdaten der Schule zum angegebenen Schema aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schuldaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Stammdaten der Schule", content = @Content(mediaType = MediaType.APPLICATION_JSON,
			schema = @Schema(implementation = SchuleStammdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuldaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit dem angegebenen Schema gefunden")
	public Response getSchuleStammdaten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuleStammdaten(conn).get(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Anpassen der Stammdaten der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/stammdaten")
	@Operation(summary = "Liefert zu der Schule des Datenbank-Schemas die zugehörigen Stammdaten.",
			description = "Passt die Schul-Stammdaten an und speichert das Ergebnis in der Datenbank. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schuldaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Schul-Stammdaten integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuldaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Schüler-Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuleStammdaten(@PathParam("schema") final String schema,
			@RequestBody(description = "Der Patch für die Schul-Stammdaten", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuleStammdaten.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuleStammdaten(conn).patch(null, is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHULBEZOGENE_DATEN_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Schullogos der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Schullogo als Base64-kodierter String
	 */
	@GET
	@Path("/logo")
	@Operation(summary = "Liefert zu der Schule mit dem angegebenen Schema das zugehörige Schullogo.",
			description = "Liest das Logo der Schule zum angegebenen Schema aus der Datenbank und liefert dieses zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schuldaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Das Logo der Schule",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = String.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuldaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit dem angegebenen Schema gefunden")
	public Response getSchullogo(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuleStammdaten(conn).getSchullogo(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHULBEZOGENE_DATEN_ANSEHEN);
	}


	/**
	 * Die OpenAPI-Methode zum Setzen des Schullogos der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches die Anfrage ausgeführt werden soll
	 * @param is        der JSON-String mit dem Schullogo als Base64-kodiertem String
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Schullogo als Base64-kodierter String
	 */
	@PUT
	@Path("/logo")
	@Operation(summary = "Setzt das Logo der Schule.",
			description = "Setzt das Logo der Schule. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schuldaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Das Logo der Schule wurde gesetzt")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuldaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag für die Schule gefunden")
	public Response putSchullogo(@PathParam("schema") final String schema, @RequestBody(description = "Das Logo der Schule", required = false,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = String.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuleStammdaten(conn).putSchullogo(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHULBEZOGENE_DATEN_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für die allgemeinbildenden Schulabschlüsse.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der allgemeinbildenden Schulabschlüssen
	 */
	@GET
	@Path("/allgemein/schulabschluesse/allgemeinbildend")
	@Operation(summary = "Gibt den Katalog der allgemeinbildenden Schulabschlüsse zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden allgemeinbildenden Schulabschlüsse. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von allgemeinbildenden Abschlussart-Katalog-Einträgen",
			content = @Content(mediaType = "application/json",
					array = @ArraySchema(schema = @Schema(implementation = SchulabschlussAllgemeinbildendKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Abschlussart-Katalog-Einträge gefunden")
	public Response getSchulabschluesseAllgemeinbildend(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogSchulabschluesseAllgemeinbildend(null).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für die berufsbildenden Schulabschlüsse.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der berufsbildenden Schulabschlüssen
	 */
	@GET
	@Path("/allgemein/schulabschluesse/berufsbildend")
	@Operation(summary = "Gibt den Katalog der berufsbildenden Schulabschlüsse zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden berufsbildenden Schulabschlüsse. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von berufsbildenden Abschlussart-Katalog-Einträgen",
			content = @Content(mediaType = "application/json",
					array = @ArraySchema(schema = @Schema(implementation = SchulabschlussBerufsbildendKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Abschlussart-Katalog-Einträge gefunden")
	public Response getSchulabschluesseBerufsbildend(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogSchulabschluesseBerufsbildend(null).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für die Schulformen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Schulformen
	 */
	@GET
	@Path("/allgemein/schulformen")
	@Operation(summary = "Gibt den Katalog der Schulformen zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Schulformen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schulform-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchulformKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Schulform-Katalog-Einträge gefunden")
	public Response getSchulformen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogSchulformen(null).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für die Schulgliederungen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Schulgliederungen
	 */
	@GET
	@Path("/allgemein/schulgliederungen")
	@Operation(summary = "Gibt den Katalog der Schulgliederungen zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Schulgliederungen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schulgliederung-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchulgliederungKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Schulform-Katalog-Einträge gefunden")
	public Response getSchulgliederungen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogSchulgliederungen(null).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für die Anlagen am Berufskolleg.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Anlagen am Berufskolleg
	 */
	@GET
	@Path("/allgemein/berufskolleg/anlagen")
	@Operation(summary = "Gibt den Katalog der Anlagen am Berufskolleg zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Anlagen am Berufskolleg. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Berufskolleg-Anlagen-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = BerufskollegAnlageKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Berufskolleg-Anlagen-Katalog-Einträge gefunden")
	public Response getBerufskollegAnlagen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogBerufskollegAnlagen(null).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für die Berufsebenen am Berufskolleg.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Berufsebenen am Berufskolleg
	 */
	@GET
	@Path("/allgemein/berufskolleg/berufsebenen")
	@Operation(summary = "Gibt den Katalog der Berufsebenen am Berufskolleg zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Berufsebenen am Berufskolleg. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Berufskolleg-Berufsebenen-Katalog-Einträgen",
			content = @Content(mediaType = "application/json",
					array = @ArraySchema(schema = @Schema(implementation = BerufskollegBerufsebeneKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Berufskolleg-Berufsebenen-Katalog-Einträge gefunden")
	public Response getBerufskollegBerufsebenen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogBerufskollegBerufsebenen(null).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für die Fachklassen am Berufskolleg.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return der Katalog der Fachklassen am Berufskolleg
	 */
	@GET
	@Path("/allgemein/berufskolleg/fachklassen")
	@Operation(summary = "Gibt den Katalog der Fachklassen am Berufskolleg zurück.",
			description = "Gibt den Katalog der Fachklassen am Berufskolleg zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Fachklassen-Katalog für berufsbildende Schulen",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = BerufskollegFachklassenKatalog.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um den Katalog anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Berufskolleg-Fachklassen-Katalog gefunden")
	public Response getBerufskollegFachklassen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogBerufskollegFachklassen(null).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges der Ausbildungs- und Prüfungsordnungen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Ausbildungs- und Prüfungsordnungen
	 */
	@GET
	@Path("/allgemein/pruefungsordnungen")
	@Operation(summary = "Gibt den Katalog der Ausbildungs- und Prüfungsordnungen zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Ausbildungs- und Prüfungsordnungen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = PruefungsordnungKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getPruefungsordnungen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogPruefungsordnungen(null).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * DEPRECATED:
	 * Die OpenAPI-Methode für die Abfrage des Kataloges der Verkehrssprachen in einer Familie.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Verkehrssprachen in einer Familie
	 */
	@GET
	@Path("/allgemein/verkehrssprachen")
	@Operation(summary = "DEPRECATED: Gibt den Katalog der Verkehrssprachen in einer Familie zurück.",
			description = "DEPRECATED: Erstellt eine Liste aller in dem Katalog vorhanden der Verkehrssprachen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = VerkehrsspracheKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	@Deprecated
	public Response getVerkehrssprachen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogVerkehrssprachen(null).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Nationalitäten im angegebenen Schema.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              die Liste der Nationalitäten mit ID des Datenbankschemas
	 */
	@GET
	@Path("/allgemein/nationalitaeten")
	@Operation(summary = "Gibt den Katalog der Nationalitäten zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Nationalitäten. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Nationalitäten-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = NationalitaetenKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Nationalitäten-Katalog-Einträge gefunden")
	public Response getNationaelitaeten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> new DataKatalogNationalitaeten(null).getAll(), request,
				ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Katalogs der Einschulungsarten.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return der Katalog der Einschulungsarten
	 */
	@GET
	@Path("/allgemein/einschulungsarten")
	@Operation(summary = "Gibt den Katalog der Einschulungsarten zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Einschulungsarten. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Einschulungsart-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = EinschulungsartKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Einschulungsart-Katalog-Einträge gefunden")
	public Response getEinschulungsarten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> new DataKatalogEinschulungsarten(null).getAll(), request,
				ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Katalogs der Allgemeinen Merkmale bei Schulen und Schülern.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return der Katalog der Allgemeinen Merkmale bei Schulen und Schülern
	 */
	@GET
	@Path("/allgemein/allgemeine_merkmale")
	@Operation(summary = "Gibt den Katalog der Allgemeinen Merkmale bei Schulen und Schülern zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Allgemeinen Merkmale bei Schulen und Schülern. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Allgemeinen-Merkmal-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = AllgemeineMerkmaleKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Allgemeine-Merkmal-Katalog-Einträge gefunden")
	public Response getAllgemeineMerkmale(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> new DataKatalogAllgemeineMerkmale(null).getAll(), request,
				ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für die Förderschwerpunkte.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog der Förderschwerpunkte
	 */
	@GET
	@Path("/allgemein/foerderschwerpunkte")
	@Operation(summary = "Gibt den Katalog der Förderschwerpunkte zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Förderschwerpunkte. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Förderschwerpunkt-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = FoerderschwerpunktKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Förderschwerpunkt-Katalog-Einträge gefunden")
	public Response getFoerderschwerpunkte(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> new DataKatalogFoerderschwerpunkte().getList(), request,
				ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für das Erstellen einer neuen Religion.
	 *
	 * @param schema  das Datenbankschema, in welchem die Religion erstellt wird
	 * @param dto     das Create-Objekt
	 * @param request die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der erstellten Religion
	 */
	@POST
	@Path("/religionen/create")
	@Operation(summary = "Erstellt eine neue Religion und gibt das erstellte Objekt zurück.",
			description = "Erstellt eine neue Religion, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "201", description = "Die Religion wurde erfolgreich angelegt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = ReligionEintrag.class)))
	@ApiResponse(responseCode = "400", description = "Die übergebenen Daten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um eine Religion anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler, z. B. beim Datenbankzugriff.")
	public Response addReligion(
			@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Religion.", required = true,
					content = @Content(
							mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = ReligionEintrag.class))) final ReligionCreateRequest dto,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getReligionController()
				.create(dto);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Religion.
	 *
	 * @param schema  das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id      die ID zur Identifikation der Religion
	 * @param patch   das Patchobjekt
	 * @param request die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der aktualisierten Religion
	 */
	@PATCH
	@Path("/religionen/{id : \\d+}")
	@Operation(summary = "Passt die Religion mit der angegebenen ID an.",
			description = "Passt die Religion mit der angegebenen ID an, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "200", description = "Die Religion wurde erfolgreich aktualisiert.",
			content = @Content(
					mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = ReligionEintrag.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Religionen zu ändern.")
	@ApiResponse(responseCode = "404", description = "Keine Religion mit der angegebenen ID gefunden.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler, z. B. beim Datenbankzugriff.")
	public Response patchReligion(
			@PathParam("schema") final String schema,
			@PathParam("id") final long id,
			@RequestBody(description = "Der Patch der Religion.", required = true,
					content = @Content(
							mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = ReligionEintrag.class))) final ReligionPatchRequest patch,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getReligionController()
				.patch(id, patch);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Religionen im angegebenen Schema.
	 *
	 * @param schema  das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Religionen
	 */
	@GET
	@Path("/religionen")
	@Operation(summary = "Gibt eine Übersicht aller Religionen bzw. Konfessionen im Katalog zurück.",
			description = "Erstellt eine Liste aller im Katalog vorhandenen Religionen bzw. Konfessionen "
					+ "unter Angabe der ID, der Bezeichnung, der Zeugnisbezeichnung, des Statistik-Kürzels, "
					+ "der Sortierreihenfolge sowie der Sichtbarkeit und Änderbarkeit. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Religion-Katalog-Einträgen", content = @Content(
			mediaType = MediaType.APPLICATION_JSON,
			array = @ArraySchema(schema = @Schema(implementation = ReligionEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Religion-Katalog-Einträge gefunden")
	public Response getReligionen(
			@PathParam("schema") final String schema,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withReadAccessStable(request)
				.getReligionController()
				.getAll();
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Religionen.
	 *
	 * @param schema  das Datenbankschema
	 * @param ids     die IDs der zu löschenden Religionen
	 * @param request die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Löschoperationen
	 */
	@DELETE
	@Path("/religionen/delete/multiple")
	@Operation(summary = "Entfernt mehrere Religionen.", description = "Entfernt mehrere Religionen, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Löschoperationen wurden ausgeführt.",
			content = @Content(
					mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(
							schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Religionen zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Religionen nicht vorhanden.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler, z. B. beim Datenbankzugriff.")
	public Response deleteReligionen(
			@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Religionen.", required = true,
					content = @Content(
							mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getReligionController()
				.delete(ids);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des schulspezifischen Kataloges für die Vermerkarten.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return          die Liste mit dem Katalog der Vermerkarten
	 */
	@GET
	@Path("/vermerkarten")
	@Operation(summary = "Gibt eine Übersicht aller Vermerkarten im Katalog zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Vermerkarten unter Angabe der ID, der Bezeichnung sowie der Bezeichnung, "
					+ "einer Sortierreihenfolge und ob sie in der Anwendung sichtbar bzw. änderbar sein sollen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = VermerkartEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response getVermerkarten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withReadAccessStable(request)
				.getVermerkartController()
				.getAll();
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste aller Schüler.
	 *
	 * @param schema      das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param vermerkart   die ID des Schuljahresabschnitts dessen Schüler zurückgegeben werden sollen
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den einzelnen Schülern
	 */
	@GET
	@Path("/vermerkart/{vermerkart : \\d+}/schuelerinfos")
	@Operation(summary = "Gibt eine Übersicht von allen Schülern welche einen Vermerk mit der angegebenen Vermerkart haben zurück.",
			description = "Erstellt eine Liste aller Schüler der angegebenen Vermerkart unter Angabe der ID."
					+ "Es wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Schülerdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schüler-Listen-Einträgen",
			content = @Content(mediaType = "application/json",
					array = @ArraySchema(schema = @Schema(implementation = SchuelerVermerkartZusammenfassung.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schülerdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Schüler-Einträge gefunden")
	public Response getSchuelerByVermerkartID(@PathParam("schema") final String schema, @PathParam("vermerkart") final long vermerkart,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchuelerVermerkartenZusammenfassung(conn).getListByVermerkartIdAsResponse(vermerkart),
				request, ServerMode.STABLE,
				BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN);
	}


	/**
	 * Die OpenAPI-Methode für das Erstellen einer neuen Vermerkart.
	 *
	 * @param schema       das Datenbankschema, in welchem die Vermerkart erstellt wird
	 * @param request      die Informationen zur HTTP-Anfrage
	 * @param input        die Daten der neuen Vermerkart
	 *
	 * @return die HTTP-Antwort mit der neuen Vermerkart
	 */
	@POST
	@Path("/vermerkarten/new")
	@Operation(summary = "Erstellt eine neue Vermerkart und gibt sie zurück.",
			description = "Erstellt eine neue Vermerkart und gibt sie zurück."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Erstellen einer Vermerkart besitzt.")
	@ApiResponse(responseCode = "201", description = "Vermerkart wurde erfolgreich angelegt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = VermerkartEintrag.class)))
	@ApiResponse(responseCode = "400", description = "Die Daten der Vermerkart sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um eine Vermerkart anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response createVermerkart(@PathParam("schema") final String schema, @RequestBody(description = "Der Post für die Vermerkart-Daten", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = VermerkartEintrag.class))) final VermerkartCreateRequest input,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getVermerkartController()
				.create(input);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen einer Vermerkart im angegebenen Schema
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Vermerkart
	 * @param patch     der Patch mit den zu ändernden Daten
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/vermerkarten/{id : \\d+}")
	@Operation(summary = "Passt die zu der ID der Vermerkart zugehörigen Stammdaten an.",
			description = "Passt die Vermerkart-Stammdaten zu der angegebenen ID an und speichert das Ergebnis in der Datenbank. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern der Daten der Vermerkart besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Vermerkart-Daten integriert.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = VermerkartEintrag.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Vermerkart-Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Keine Vermerkart mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchVermerkart(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Vermerkart-Stammdaten", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = VermerkartEintrag.class))) final VermerkartPatchRequest patch,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getVermerkartController()
				.patch(id, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Vermerkart-Katalog-Einträge der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param ids          die IDs der Vermerkart-Katalog-Einträge
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/vermerkarten/delete/multiple")
	@Operation(summary = "Entfernt mehrere Vermerkart-Katalog-Einträge der Schule.",
			description = "Entfernt mehrere Vermerkart-Katalog-Einträge der Schule. Referenzierte Vermerkarten werden nicht gelöscht. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "400", description = "Es wurden keine IDs übergeben.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteVermerkartEintraege(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Vermerkart-Katalog-Einträge", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withDeleteAccessStable(request)
				.getVermerkartController()
				.delete(ids);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage des schulspezifischen Kataloges für die Einwilligungsarten.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return          die Liste mit dem Katalog der Einwilligungsarten
	 */
	@GET
	@Path("/einwilligungsarten")
	@Operation(summary = "Gibt eine Übersicht aller Einwilligungsarten im Katalog zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Einwilligungsarten unter Angabe der ID, der Bezeichnung sowie des Schlüssels, "
					+ "einer Sortierreihenfolge und des zugehörigen Personentyps (Schüler, Lehrer, Erzieher). "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen "
					+ "besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Einwilligungsart.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getEinwilligungsarten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withReadAccessStable(request)
				.getEinwilligungsartController()
				.getAll();
	}

	/**
	 * Die OpenAPI-Methode für das Erstellen einer neuen Einwilligungsart.
	 *
	 * @param schema       das Datenbankschema, in welchem die Einwilligungsart erstellt wird
	 * @param dto          die Daten der neuen Einwilligungsart
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der neuen Einwilligungsart
	 */
	@POST
	@Path("/einwilligungsarten/new")
	@Operation(summary = "Erstellt eine neue Einwilligungsart und gibt sie zurück.",
			description = "Erstellt eine neue Einwilligungsart und gibt sie zurück."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Erstellen einer Einwilligungsart besitzt.")
	@ApiResponse(responseCode = "201", description = "Einwilligungsart wurde erfolgreich angelegt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Einwilligungsart.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um eine Einwilligungsart anzulegen.")
	@ApiResponse(responseCode = "409", description = "Fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response createEinwilligungsart(@PathParam("schema") final String schema,
			@RequestBody(description = "Der initiale Patch für die neue Einwilligungsart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Einwilligungsart.class))) final EinwilligungsartCreateRequest dto,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getEinwilligungsartController()
				.create(dto);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen einer Einwilligungsart im angegebenen Schema
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Einwilligungsart
	 * @param patch     der Patch für die Einwilligungsart
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/einwilligungsarten/{id : \\d+}")
	@Operation(summary = "Passt die zu der ID der Einwilligungsart zugehörigen Stammdaten an.",
			description = "Passt die Einwilligungsart-Stammdaten zu der angegebenen ID an und speichert das Ergebnis in der Datenbank. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern der Daten der Einwilligungsart besitzt.")
	@ApiResponse(responseCode = "200", description = "Die aktualisierte Einwilligungsart",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Einwilligungsart.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Einwilligungsart-Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Keine Einwilligungsart mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchEinwilligungsart(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Einwilligungsart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Einwilligungsart.class))) final EinwilligungsartPatchRequest patch,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getEinwilligungsartController()
				.patch(id, patch);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Einwilligungsarten der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param ids          die IDs der Einwilligungsarten
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/einwilligungsarten/delete/multiple")
	@Operation(summary = "Entfernt mehrere Einwilligungsarten der Schule.",
			description = "Entfernt mehrere Einwilligungsarten der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Einwilligungsarten wurden erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Einwilligungsarten nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteEinwilligungsarten(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Einwilligungsarten", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withDeleteAccessStable(request)
				.getEinwilligungsartController()
				.deleteMultiple(ids);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges der Abgangsarten für
	 * allgemeinbildende Schulformen, welche im Rahmen der amtlichen
	 * Schulstatistik zulässig sind.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return der Katalog der Abgangsarten für allgemeinbildende Schulformen
	 */
	@GET
	@Path("/allgemein/abgangsarten/allgemeinbildend")
	@Operation(summary = "Gibt den Katalog der Katalog der Abgangsarten für allgemeinbildende Schulformen zurück.",
			description = "Gibt den Katalog der Abgangsarten für allgemeinbildende Schulformen zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Katalog",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = AbgangsartKatalog.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um den Katalog anzusehen.")
	@ApiResponse(responseCode = "404", description = "Katalog nicht gefunden")
	public Response getKatalogAbgangsartenAllgemeinbildend(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogAbgangsartenAllgemeinbildend().getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges der Abgangsarten für
	 * berufsbildende Schulformen, welche im Rahmen der amtlichen
	 * Schulstatistik zulässig sind.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return der Katalog der Abgangsarten für berufsbildende Schulformen
	 */
	@GET
	@Path("/allgemein/abgangsarten/berufsbildend")
	@Operation(summary = "Gibt den Katalog der Katalog der Abgangsarten für berufsbildende Schulformen zurück.",
			description = "Gibt den Katalog der Abgangsarten für berufsbildende Schulformen zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Katalog",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = AbgangsartKatalog.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um den Katalog anzusehen.")
	@ApiResponse(responseCode = "404", description = "Katalog nicht gefunden")
	public Response getKatalogAbgangsartenBerufsbildend(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogAbgangsartenBerufsbildend().getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für die Abfrage des Katalogs der gültigen Organisationsformen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return der Katalog der gültigen Organisationsformen
	 */
	@GET
	@Path("/allgemein/organisationsformen")
	@Operation(summary = "Gibt den Katalog der gültigen Organisationsformen zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden gültigen Organisationsformen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Organisationsform-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = OrganisationsformKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getKatalogOrganisationsformen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> new DataKatalogOrganisationsformen().getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Schulen-Kataloges.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Schulen
	 */
	@GET
	@Path("/allgemein/schulen")
	@Operation(summary = "Erstellt eine Liste aller in dem Katalog vorhandenen Schulen.",
			description = "Erstellt eine Liste aller in dem Katalog vorhandenen Schulen. Die Liste wird aus der Schuldatei erstellt, die für die Schule gilt, "
					+ "und enthält die im aktuellen Schuljahr nicht aufgelösten Schulen. Kann die Schuldatei nicht gelesen werden, wird der Katalog der Schulen "
					+ "aus der CSV-Datei (Schulverzeichnis) geliefert. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schulen-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchulenKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Schulen-Katalog-Einträge gefunden")
	public Response getKatalogSchulen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withReadAccess(request)
				.getController()
				.getSchulenKatalog();
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Schulträger-Kataloges.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Schulträger
	 */
	@GET
	@Path("/allgemein/schultraeger")
	@Operation(summary = "Erstellt eine Liste aller in dem Katalog vorhandenen Schulträger.",
			description = "Erstellt eine Liste aller in dem Katalog vorhandenen Schulträger. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schulträger-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchultraegerKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Schulträger-Katalog-Einträge gefunden")
	public Response getKatalogSchultraeger(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> new DataKatalogSchultraeger().getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges Schüler-Status.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return der Katalog
	 */
	@GET
	@Path("/schueler/status")
	@Operation(summary = "Die Liste der Einträge aus dem Katalog Schüler-Status.",
			description = "Die Liste der Einträge aus dem Katalog Schüler-Status. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen für den Katalog Schüler-Status",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchuelerStatusKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getKatalogSchuelerStatus(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> new DataSchuelerStatus().getAll(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges für Dauer des Kindergartenbesuchs.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit dem Katalog für die Dauer des Kindergartenbesuchs
	 */
	@GET
	@Path("/allgemein/kindergartenbesuch")
	@Operation(summary = "Gibt den Katalog für die Dauer des Kindergartenbesuchs.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Dauern des Kindergartenbesuchs, welche erfasst werden. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KindergartenbesuchKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getKatalogKindergartenbesuchsdauer(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogKindergartenbesuch().getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Kataloges der Noten.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den Einträgen des Noten-Kataloges
	 */
	@GET
	@Path("/allgemein/noten")
	@Operation(summary = "Gibt den Noten-Katalog zurück.",
			description = "Gibt den Noten-Katalog zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Noten-Katalog.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = NoteKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine gültige Anmeldung.")
	@ApiResponse(responseCode = "404", description = "Keine Noten-Einträge gefunden.")
	public Response getKatalogNoten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogNoten().getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Kataloges der Räume der Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den Einträgen des Raum-Kataloges
	 */
	@GET
	@Path("/raeume")
	@Operation(summary = "Gibt den Katalog der Räume der Schule zurück.",
			description = "Gibt den Katalog der Räume der Schule zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Katalog der Räume der Schule.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Raum.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine gültige Anmeldung.")
	@ApiResponse(responseCode = "404", description = "Keine Raum-Einträge gefunden.")
	public Response getRaeume(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogRaeume(conn).getList(),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage eines Raumes der Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id            die ID des Raumes
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              der Raum der Schule
	 */
	@GET
	@Path("/raeume/{id : \\d+}")
	@Operation(summary = "Gibt den Raum der Schule zurück.",
			description = "Gibt den Raum der Schule zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Raum der Schule",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Raum.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um den Katalog anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Raum bei der Schule gefunden")
	public Response getRaum(@PathParam("schema") final String schema, @PathParam("id") final long id, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogRaeume(conn).get(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen eines Raumes der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Raumes
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/raeume/{id : \\d+}")
	@Operation(summary = "Passt den Raum der Schule mit der angebenen ID an.",
			description = "Passt den Raum der Schule mit der angebenen ID an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Katalog-Daten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ "(z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchRaum(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für den Raum der Schule", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Raum.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogRaeume(conn).patch(id, is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines neuen Raumes zu der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten des Raums
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem neuen Raum
	 */
	@POST
	@Path("/raeume/create")
	@Operation(summary = "Erstellt einen neuen Raum für die Schule und gibt das zugehörige Objekt zurück.",
			description = "Erstellt einen neuen Raum für die Schule und gibt das zugehörige Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten eines Katalogs besitzt.")
	@ApiResponse(responseCode = "201", description = "Der Raum wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Raum.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Raum für die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Die Katalogdaten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addRaum(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden Raumes ohne ID, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Raum.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogRaeume(conn).add(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen mehrerer neuer Räume zu der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten der Räume
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den neuen Räumen
	 */
	@POST
	@Path("/raeume/create/multiple")
	@Operation(summary = "Erstellt neue Räume für die Schule und gibt die zugehörigen Objekt zurück.",
			description = "Erstellt neue Räume für die Schule und gibt die zugehörigen Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten eines Katalogs besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Räume wurden erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = Raum.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Räume für die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Die Katalogdaten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addRaeume(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Räume ohne IDs, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Raum.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogRaeume(conn).addMultiple(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen eines Raums der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param id           die ID des Raums
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. dem gelöschten Raum
	 */
	@DELETE
	@Path("/raeume/{id : \\d+}")
	@Operation(summary = "Entfernt einen Raum der Schule.",
			description = "Entfernt einen Raum der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Der Raum wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Raum.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Kein Raum vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteRaum(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogRaeume(conn).delete(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Räume der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           die IDs der Räume
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. den gelöschten Räumen
	 */
	@DELETE
	@Path("/raeume/delete/multiple")
	@Operation(summary = "Entfernt mehrere Räume der Schule.",
			description = "Entfernt mehrere Räume der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Räume wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Raum.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Räume nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteRaeume(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Räume", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogRaeume(conn).deleteMultiple(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Kataloges der Aufsichtsbereiche der Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den Einträgen des Aufsichtsbereichs-Kataloges
	 */
	@GET
	@Path("/aufsichtsbereiche")
	@Operation(summary = "Gibt den Katalog der Aufsichtsbereiche der Schule zurück.",
			description = "Gibt den Katalog der Aufsichtsbereiche der Schule zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Katalog der Aufsichtsbereiche der Schule.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Aufsichtsbereich.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine gültige Anmeldung.")
	@ApiResponse(responseCode = "404", description = "Keine Aufsichtsbereichs-Einträge gefunden.")
	public Response getAufsichtsbereiche(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogAufsichtsbereiche(conn).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für die Abfrage eines Aufsichtsbereichs der Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id            die ID des Aufsichtsbereichs
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              der Aufsichtsbereich der Schule
	 */
	@GET
	@Path("/aufsichtsbereiche/{id : \\d+}")
	@Operation(summary = "Gibt den Aufsichtsbereich der Schule zurück.",
			description = "Gibt den Aufsichtsbereich der Schule zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Aufsichtsbereich der Schule",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Aufsichtsbereich.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um den Katalog anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Aufsichtsbereich bei der Schule gefunden")
	public Response getAufsichtsbereich(@PathParam("schema") final String schema, @PathParam("id") final long id, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogAufsichtsbereiche(conn).get(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen eines Aufsichtsbereichs der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Aufsichtsbereichs
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/aufsichtsbereiche/{id : \\d+}")
	@Operation(summary = "Passt den Aufsichtsbereich der Schule mit der angebenen ID an.",
			description = "Passt den Aufsichtsbereich der Schule mit der angebenen ID an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Katalog-Daten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchAufsichtsbereich(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für den Aufsichtsbereich der Schule", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Aufsichtsbereich.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogAufsichtsbereiche(conn).patch(id, is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines neuen Aufsichtsbereichs zu der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten des Aufsichtsbereichs
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem neuen Aufsichtsbereich
	 */
	@POST
	@Path("/aufsichtsbereiche/create")
	@Operation(summary = "Erstellt einen neuen Aufsichtsbereich für die Schule und gibt das zugehörige Objekt zurück.",
			description = "Erstellt einen neuen Aufsichtsbereich für die Schule und gibt das zugehörige Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten eines Katalogs "
					+ "besitzt.")
	@ApiResponse(responseCode = "201", description = "Der Aufsichtsbereich wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Aufsichtsbereich.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Aufsichtsbereich für die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Die Katalogdaten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addAufsichtsbereich(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden Aufsichtsbereichs ohne ID, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Aufsichtsbereich.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogAufsichtsbereiche(conn).add(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen mehrere neuer Aufsichtsbereiche zu der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten der Aufsichtsbereiche
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den neuen Aufsichtsbereichen
	 */
	@POST
	@Path("/aufsichtsbereiche/create/multiple")
	@Operation(summary = "Erstellt neue Aufsichtsbereiche für die Schule und gibt die zugehörigen Objekte zurück.",
			description = "Erstellt neue Aufsichtsbereiche für die Schule und gibt die zugehörigen Objekte zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten eines Katalogs besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Aufsichtsbereiche wurden erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = Aufsichtsbereich.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Aufsichtsbereiche für die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Die Katalogdaten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addAufsichtsbereiche(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Aufsichtsbereiche ohne ID, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Aufsichtsbereich.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogAufsichtsbereiche(conn).addMultiple(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen eines Aufsichtsbereichs der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param id           die ID des Aufsichtsbereichs
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. dem gelöschten Aufsichtsbereich
	 */
	@DELETE
	@Path("/aufsichtsbereiche/{id : \\d+}")
	@Operation(summary = "Entfernt einen Aufsichtsbereich der Schule.",
			description = "Entfernt einen Aufsichtsbereich der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Der Aufsichtsbereich wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Aufsichtsbereich.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Kein Aufsichtsbereich vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteAufsichtsbereich(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogAufsichtsbereiche(conn).delete(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Aufsichtsbereiche der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           die IDs der Aufsichtsbereiche
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. den gelöschten Aufsichtsbereichen
	 */
	@DELETE
	@Path("/aufsichtsbereiche/delete/multiple")
	@Operation(summary = "Entfernt mehrere Aufsichtsbereiche der Schule.",
			description = "Entfernt mehrere Aufsichtsbereiche der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Aufsichtsbereiche wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Aufsichtsbereich.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Aufsichtsbereich nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteAufsichtsbereiche(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Aufsichtsbereiche", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogAufsichtsbereiche(conn).deleteMultiple(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Kataloges der Pausenzeiten der Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den Einträgen des Pausenzeiten-Kataloges
	 */
	@GET
	@Path("/pausenzeiten")
	@Operation(summary = "Gibt den Katalog der Pausenzeiten der Schule zurück.",
			description = "Gibt den Katalog der Pausenzeiten der Schule zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Katalog der Pausenzeiten der Schule.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StundenplanPausenzeit.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine gültige Anmeldung.")
	@ApiResponse(responseCode = "404", description = "Keine Pausenzeit-Einträge gefunden.")
	public Response getPausenzeiten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogPausenzeiten(conn).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für die Abfrage einer Pausenzeit der Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id            die ID der Pausenzeit
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Pausenzeit der Schule
	 */
	@GET
	@Path("/pausenzeiten/{id : \\d+}")
	@Operation(summary = "Gibt die Pausenzeit der Schule zurück.",
			description = "Gibt die Pausenzeit der Schule zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Pausenzeit der Schule",
			content = @Content(mediaType = "application/json",
					schema = @Schema(implementation = StundenplanPausenzeit.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um den Katalog anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Pausenzeit mit der angegebenen ID bei der Schule gefunden")
	public Response getPausenzeit(@PathParam("schema") final String schema, @PathParam("id") final long id, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogPausenzeiten(conn).get(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen einer Pausenzeit der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Pausenzeit
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/pausenzeiten/{id : \\d+}")
	@Operation(summary = "Passt die Pausenzeit der Schule mit der angebenen ID an.",
			description = "Passt die Pausenzeit der Schule mit der angebenen ID an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Katalog-Daten "
					+ "besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchPausenzeit(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Pausenzeit der Schule", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = StundenplanPausenzeit.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogPausenzeiten(conn).patch(id, is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen einer neuen Pausenzeit zu der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten der Pausenzeit
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der neuen Pausenzeit
	 */
	@POST
	@Path("/pausenzeiten/create")
	@Operation(summary = "Erstellt eine neue Pausenzeit für die Schule und gibt das zugehörige Objekt zurück.",
			description = "Erstellt eine neue Pausenzeit für die Schule und gibt das zugehörige Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten eines Katalogs besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Pausenzeit wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = StundenplanPausenzeit.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um eine Pausenzeit für die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Die Katalogdaten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addPausenzeit(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Pausenzeit ohne ID, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = StundenplanPausenzeit.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogPausenzeiten(conn).add(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen mehrerer neuer Pausenzeiten zu der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten der Pausenzeiten
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den neuen Pausenzeiten
	 */
	@POST
	@Path("/pausenzeiten/create/multiple")
	@Operation(summary = "Erstellt neue Pausenzeiten für die Schule und gibt die zugehörigen Objekt zurück.",
			description = "Erstellt neue Pausenzeiten für die Schule und gibt die zugehörigen Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten eines Katalogs besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Pausenzeiten wurden erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = StundenplanPausenzeit.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Pausenzeiten für die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Die Katalogdaten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addPausenzeiten(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Pausenzeiten ohne IDs, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = StundenplanPausenzeit.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogPausenzeiten(conn).addMultiple(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen einer Pausenzeit der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param id           die ID der Pausenzeit
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. der gelöschten Pausenzeit
	 */
	@DELETE
	@Path("/pausenzeiten/{id : \\d+}")
	@Operation(summary = "Entfernt eine Pausenzeit der Schule.",
			description = "Entfernt eine Pausenzeit der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Pausenzeit wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = StundenplanPausenzeit.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Keine Pausenzeit vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deletePausenzeit(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogPausenzeiten(conn).delete(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Pausenzeiten der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           die IDs der Pausenzeiten
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. den gelöschten Pausenzeiten
	 */
	@DELETE
	@Path("/pausenzeiten/delete/multiple")
	@Operation(summary = "Entfernt mehrere Pausenzeiten der Schule.",
			description = "Entfernt mehrere Pausenzeiten der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Pausenzeiten wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StundenplanPausenzeit.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Räume nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deletePausenzeiten(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Pausenzeiten", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogPausenzeiten(conn).deleteMultiple(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Zeitraster-Kataloges der Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den Einträgen des Zeitraster-Kataloges
	 */
	@GET
	@Path("/zeitraster")
	@Operation(summary = "Gibt den Zeitraster-Katalog der Schule zurück.",
			description = "Gibt den Zeitraster-Katalog der Schule zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Zeitraster-Katalog der Schule.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StundenplanZeitraster.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine gültige Anmeldung.")
	@ApiResponse(responseCode = "404", description = "Keine Zeitraster-Einträge gefunden.")
	public Response getZeitraster(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogZeitraster(conn).getList(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für die Abfrage eines Zeitraster-Eintrags der Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id            die ID des Zeitraster-Eintrags
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return der Zeitraster-Eintrags der Schule
	 */
	@GET
	@Path("/zeitraster/{id : \\d+}")
	@Operation(summary = "Gibt den Zeitraster-Eintrags der Schule zurück.",
			description = "Gibt den Zeitraster-Eintrag der Schule zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Zeitraster-Eintrag der Schule",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = StundenplanZeitraster.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um den Katalog anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Zeitraster-Eintrag bei der Schule gefunden")
	public Response getZeitrasterEintrag(@PathParam("schema") final String schema, @PathParam("id") final long id, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogZeitraster(conn).get(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen eines Zeitraster-Eintrags der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Zeitraster-Eintrags
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/zeitraster/{id : \\d+}")
	@Operation(summary = "Passt den Zeitraster-Eintrag der Schule mit der angebenen ID an.",
			description = "Passt den Zeitraster-Eintrag der Schule mit der angebenen ID an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Katalog-Daten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchZeitrasterEintrag(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für den Zeitraster-Eintrag der Schule", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = StundenplanZeitraster.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogZeitraster(conn).patch(id, is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen mehrerer Zeitraster-Einträge. Die IDs in dem Patch
	 * müssen vorhanden sein, damit die zu patchenden Daten in der DB gefunden werden können.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/zeitraster/patch/multiple")
	@Operation(summary = "Passt die Zeitrastereinträge an.",
			description = "Passt die Zeitrastereinträge an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Stundenplandaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag für mindestens eine der IDs der Daten gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchZeitrasterEintraege(@PathParam("schema") final String schema,
			@RequestBody(description = "Der Patch für den Zeitrastereintrag", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = StundenplanZeitraster.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogZeitraster(conn).patchMultiple(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines neuen Zeitraster-Eintrags zu der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten des Zeitraster-Eintrags
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem neuen Zeitraster-Eintrag
	 */
	@POST
	@Path("/zeitraster/create")
	@Operation(summary = "Erstellt einen neue Zeitraster-Eintrag für die Schule und gibt das zugehörige Objekt zurück.",
			description = "Erstellt einen neue Zeitraster-Eintrag für die Schule und gibt das zugehörige Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten eines Katalogs besitzt.")
	@ApiResponse(responseCode = "201", description = "Der Zeitraster-Eintrag wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = StundenplanZeitraster.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Zeitraster-Eintrag für die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Die Katalogdaten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addZeitrasterEintrag(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden Zeitraster-Eintrags ohne ID, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = StundenplanZeitraster.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogZeitraster(conn).add(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen mehrerer neuer Zeitraster-Einträge zu der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten der Zeitraster-Einträge
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den neuen Zeitraster-Einträgen
	 */
	@POST
	@Path("/zeitraster/create/multiple")
	@Operation(summary = "Erstellt neue Zeitraster-Einträge für die Schule und gibt die zugehörigen Objekt zurück.",
			description = "Erstellt neue Zeitraster-Einträge für die Schule und gibt die zugehörigen Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten eines Katalogs besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Pausenzeiten wurden erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = StundenplanZeitraster.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Zeitraster-Einträge für die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Die Katalogdaten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addZeitrasterEintraege(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Zeitraster-Einträge ohne IDs, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = StundenplanZeitraster.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogZeitraster(conn).addMultiple(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen eines Zeitraster-Eintrags der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param id           die ID des Zeitraster-Eintrags
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. des gelöschten Zeitraster-Eintrags
	 */
	@DELETE
	@Path("/zeitraster/{id : \\d+}")
	@Operation(summary = "Entfernt einen Zeitraster-Eintrag der Schule.",
			description = "Entfernt einen Zeitraster-Eintrag der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Der Zeitraster-Eintrag wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = StundenplanZeitraster.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Kein Zeitraster-Eintrag vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteZeitrasterEintrag(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogZeitraster(conn).delete(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Zeitraster-Einträge der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           die IDs der Zeitraster-Einträge
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. den gelöschten Zeitraster-Einträgen
	 */
	@DELETE
	@Path("/zeitraster/delete/multiple")
	@Operation(summary = "Entfernt mehrere Zeitraster-Einträge der Schule.",
			description = "Entfernt mehrere Zeitraster-Einträge der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Zeitraster-Einträge wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StundenplanZeitraster.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Zeitraster-Einträge nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteZeitrasterEintraege(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Zeitraster-Einträge", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataKatalogZeitraster(conn).deleteMultiple(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des schulspezifischen Kataloges für die Schulen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return          die Liste mit dem Katalog der Schulen
	 */
	@GET
	@Path("/schulen")
	@Operation(summary = "Gibt eine Übersicht aller Schulen im schul-spezifischen Katalog zurück.",
			description = "Erstellt eine Liste aller in dem schul-spezifischen Katalog vorhanden Schulen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchulEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getSchulen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchulen(conn).getAllAsResponse(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des schulspezifischen Kataloges für die Schulen,
	 * welche ein Kürzel gesetzt haben.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return          die Liste mit dem Katalog der Schulen, welche ein Kürzel gesetzt haben
	 */
	@GET
	@Path("/schulen/kuerzel")
	@Operation(summary = "Gibt eine Übersicht aller Schulen im schul-spezifischen Katalog zurück, welche ein Kürzel gesetzt haben.",
			description = "Erstellt eine Liste aller in dem schul-spezifischen Katalog vorhanden Schulen, welche ein Kürzel gesetzt haben. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchulEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getSchulenMitKuerzel(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchulen(conn).getListAsResponse(), request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage eines Eintrags des schulspezifischen Kataloges
	 * für die Schulen.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id            die ID des Eintrags
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Pausenzeit der Schule
	 */
	@GET
	@Path("/schulen/{id : \\d+}")
	@Operation(summary = "Gibt den Eintrag im schulspezifischen Katalog der Schulen zurück.",
			description = "Gibt den Eintrag im schulspezifischen Katalog der Schulen zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Eintrag im schulspezifischen Katalog der Schulen",
			content = @Content(mediaType = "application/json",
					schema = @Schema(implementation = SchulEintrag.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um den Katalog anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	public Response getSchuleAusKatalog(@PathParam("schema") final String schema, @PathParam("id") final long id, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchulen(conn).getByIdAsResponse(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen eines Eintrags des schulspezifischen Kataloges.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Eintrags
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/schulen/{id : \\d+}")
	@Operation(summary = "Passt den Eintrag des schulspezifischen Kataloges der Schulen mit der angebenen ID an.",
			description = "Passt den Eintrag des schulspezifischen Kataloges der Schulen mit der angebenen ID an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Katalog-Daten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchuleAusKatalog(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für den Eintrag", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchulEintrag.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchulen(conn).patchAsResponse(id, is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}



	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines Eintrags zum schulspezifischen Katalog der Schulen.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten des Eintrags
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem neuen Eintrag
	 */
	@POST
	@Path("/schulen/create")
	@Operation(summary = "Erstellt einen neuen Eintrag für den schulspezifischen Katalog der Schulen und gibt das zugehörige Objekt zurück.",
			description = "Erstellt einen neuen Eintrag für den schulspezifischen Katalog der Schulen und gibt das zugehörige Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten eines Katalogs besitzt.")
	@ApiResponse(responseCode = "201", description = "Der Eintrag wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchulEintrag.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Eintrag für die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Die Katalogdaten wurden nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchuleZuKatalog(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden Eintrags ohne ID, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchulEintrag.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchulen(conn).addAsResponse(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen eines Eintrags aus dem schulspezifischen Katalog der Schulen.
	 *
	 * @param schema       das Datenbankschema
	 * @param id           die ID des Eintrags
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. dem gelöschten Eintrag
	 */
	@DELETE
	@Path("/schulen/{id : \\d+}")
	@Operation(summary = "Entfernt einen Eintrag aus dem schulspezifischen Katalog der Schulen.",
			description = "aus dem schulspezifischen Katalog der Schulen."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Der Eintrag wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchulEintrag.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchuleVonKatalog(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchulen(conn).deleteAsResponse(id),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Einträge aus dem schulspezifischen Katalog der Schulen.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           die IDs der Einträge
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status und ggf. den gelöschten Einträgen
	 */
	@DELETE
	@Path("/schulen/delete/multiple")
	@Operation(summary = "Entfernt mehrere Einträge aus dem schulspezifischen Katalog der Schulen.",
			description = "Entfernt mehrere Einträge aus dem schulspezifischen Katalog der Schulen."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Einträge wurde erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Räume nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchulenVonKatalog(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Schulen", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchulen(conn).deleteMultipleAsSimpleResponseList(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage aller Leitungsfunktionen der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Leitungsfunktionen der Schule
	 */
	@GET
	@Path("/leitungsfunktion/alle")
	@Operation(summary = "Gibt die Leitungsfunktionen der Schule zurück.",
			description = "Gibt die Leitungsfunktionen der Schule zurück. Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Leitungsfunktionen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Schulleitung.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Leitungsfunktionen der Schule anzusehen.")
	public Response getSchulleitungsfunktionen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchulleitungControllerFactory
				.withReadAccess(request)
				.getSchulleitungController()
				.getAll();
	}


	/**
	 * Die OpenAPI-Methode für das Patchen einer Leitungsfunktion der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Leitungsfunktion der Schule
	 * @param patch     das partielle Update als {@link SchulleitungPatchRequest}
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/leitungsfunktion/{id : \\d+}")
	@Operation(summary = "Passt die Leitungsfunktion der Schule mit der angebenen ID an.",
			description = "Passt die Leitungsfunktion der Schule mit der angebenen ID an. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Schulleitung.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. Enddatum liegt vor Startdatum)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchSchulleitungsfunktion(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Leitungsfunktion der Schule", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Schulleitung.class))) final SchulleitungPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchulleitungControllerFactory
				.withWriteAccess(request)
				.getSchulleitungController()
				.patch(id, patch);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen einer Leitungsfunktion zu der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches die Operation ausgeführt werden soll
	 * @param input     die Daten der neuen Leitungsfunktion als {@link SchulleitungCreateRequest}
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der neu erstellten Leitungsfunktion
	 */
	@POST
	@Path("/leitungsfunktion/create")
	@Operation(summary = "Erstellt einen neue Leitungsfunktion der Schule und gibt das zugehörige Objekt zurück.",
			description = "Erstellt einen neue Leitungsfunktion der Schule und gibt das zugehörige Objekt zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern besitzt.")
	@ApiResponse(responseCode = "201", description = "Die Leitungsfunktion der Schule wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Schulleitung.class)))
	@ApiResponse(responseCode = "400", description = "Die Eingabedaten sind fehlerhaft (z.B. ungültiges Datumsformat oder unbekannte Leitungsfunktion).")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Es wurde kein Lehrer mit der angegebenen ID gefunden.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchulleitungsfunktion(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Leitungsfunktion ohne ID, welche automatisch generiert wird", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Schulleitung.class))) final SchulleitungCreateRequest input,
			@Context final HttpServletRequest request) {
		return SchulleitungControllerFactory
				.withWriteAccess(request)
				.getSchulleitungController()
				.create(input);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Leitungsfunktionen der Schule.
	 *
	 * @param schema    das Datenbankschema, auf welches die Operation ausgeführt werden soll
	 * @param ids       die IDs der zu löschenden Leitungsfunktionen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Ergebnissen der Löschoperationen
	 */
	@DELETE
	@Path("/leitungsfunktion/delete/multiple")
	@Operation(summary = "Entfernt mehrere Leitungsfunktionen der Schule.",
			description = "Entfernt mehrere Leitungsfunktionen der Schule. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Ergebnisse der Löschoperationen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Mindestens eine Leitungsfunktion der Schule ist nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchulleitungsfunktionen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Leitungsfunktionen der Schule", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchulleitungControllerFactory
				.withDeleteAccess(request)
				.getSchulleitungController()
				.delete(ids);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des schulspezifischen Kataloges für die Lernplattformen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return          die Liste mit dem Katalog der Lernplattformen
	 */
	@GET
	@Path("/lernplattformen")
	@Operation(summary = "Gibt eine Übersicht aller Lernplattformen im Katalog zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Lernplattformen unter Angabe der ID und der Bezeichnung. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Lernplattform.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getLernplattformen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withReadAccessStable(request)
				.getLernplattformController()
				.getAll();
	}

	/**
	 * Die OpenAPI-Methode für das Erstellen einer neuen Lernplattform.
	 *
	 * @param schema       das Datenbankschema, in welchem die Lernplattform erstellt wird
	 * @param dto          die Daten der neuen Lernplattform
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der neuen Lernplattform
	 */
	@POST
	@Path("/lernplattformen/create")
	@Operation(summary = "Erstellt eine neue Lernplattform und gibt sie zurück.",
			description = "Erstellt eine neue Lernplattform und gibt sie zurück."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Erstellen einer Lernplattform besitzt.")
	@ApiResponse(responseCode = "201", description = "Lernplattform wurde erfolgreich angelegt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Lernplattform.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um eine Lernplattform anzulegen.")
	@ApiResponse(responseCode = "409", description = "Fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addLernplattform(@PathParam("schema") final String schema,
			@RequestBody(description = "Der initiale Patch für die neue Lernplattform", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Lernplattform.class))) final LernplattformCreateRequest dto,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getLernplattformController()
				.create(dto);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Lernplattform im angegebenen Schema
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Lernplattform
	 * @param patch     der Patch für die Lernplattform
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/lernplattformen/{id : \\d+}")
	@Operation(summary = "Passt die zu der ID der Lernplattform zugehörigen Stammdaten an.",
			description = "Passt die Lernplattform-Stammdaten zu der angegebenen ID an und speichert das Ergebnis in der Datenbank. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern der Daten der Lernplattform besitzt.")
	@ApiResponse(responseCode = "200", description = "Die aktualisierte Lernplattform",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Lernplattform.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Lernplattform-Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Keine Lernplattform mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchLernplattform(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Lernplattform", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Lernplattform.class))) final LernplattformPatchRequest patch,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getLernplattformController()
				.patch(id, patch);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Lernplattformen der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param ids          die IDs der Lernplattformen
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/lernplattformen/delete/multiple")
	@Operation(summary = "Entfernt mehrere Lernplattformen der Schule.",
			description = "Entfernt mehrere Lernplattformen der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Lernplattformen wurden erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Lernplattformen nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteLernplattformen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Lernplattformen", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withDeleteAccessStable(request)
				.getLernplattformController()
				.deleteMultiple(ids);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage des schulspezifischen Kataloges für die Telefonarten.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return          die Liste mit dem Katalog der Telefonarten
	 */
	@GET
	@Path("/telefonarten")
	@Operation(summary = "Gibt eine Übersicht aller Telefonarten im Katalog zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden Telefonarten unter Angabe der ID und der Bezeichnung. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Telefonart.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getTelefonarten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataTelefonarten(conn).getAllAsResponse(),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Erstellen einer neuen Telefonart.
	 *
	 * @param schema       das Datenbankschema, in welchem die Telefonart erstellt wird
	 * @param request      die Informationen zur HTTP-Anfrage
	 * @param is           das JSON-Objekt
	 *
	 * @return die HTTP-Antwort mit der neuen Telefonart
	 */
	@POST
	@Path("/telefonarten/create")
	@Operation(summary = "Erstellt eine neue Telefonart und gibt sie zurück.",
			description = "Erstellt eine neue Telefonart und gibt sie zurück."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Erstellen einer Telefonart besitzt.")
	@ApiResponse(responseCode = "201", description = "Telefonart wurde erfolgreich angelegt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Telefonart.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um eine Telefonart anzulegen.")
	@ApiResponse(responseCode = "409", description = "Fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addTelefonart(@PathParam("schema") final String schema,
			@RequestBody(description = "Der initiale Patch für die neue Telefonart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Telefonart.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataTelefonarten(conn).addAsResponse(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Telefonart im angegebenen Schema
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Telefonart
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/telefonarten/{id : \\d+}")
	@Operation(summary = "Passt die zu der ID der Telefonart zugehörigen Stammdaten an.",
			description = "Passt die Telefonart-Stammdaten zu der angegebenen ID an und speichert das Ergebnis in der Datenbank. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern der Daten der Telefonart besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Telefonart-Daten integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Telefonart-Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Keine Telefonart mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchTelefonart(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Telefonart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Telefonart.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataTelefonarten(conn).patchAsResponse(id, is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Telefonarten der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           die IDs der Telefonarten
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/telefonarten/delete/multiple")
	@Operation(summary = "Entfernt mehrere Telefonarten der Schule.",
			description = "Entfernt mehrere Telefonarten der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Telefonarten wurden erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Telefonarten nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteTelefonarten(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Telefonarten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataTelefonarten(conn).deleteMultipleAsSimpleResponseList(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste aller Erzieherarten.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste mit den einzelnen Erzieherarten
	 */
	@GET
	@Path("/erzieherarten")
	@Operation(summary = "Gibt eine Übersicht von allen Erzieherarten zurück.",
			description = "Erstellt eine Liste aller in der Datenbank vorhandenen Erzieherarten unter Angabe der ID, der Beschreibung, "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Erzieherarten",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Erzieherart.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalogdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Erzieherart-Einträge gefunden")
	public Response getErzieherArten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataErzieherarten(conn).getAllAsResponse(),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage einer Erzieherart.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Erzieherart
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Daten zur Erzieherart
	 */
	@GET
	@Path("/erzieherart/{id : \\d+}")
	@Operation(summary = "Liefert zu der ID der Erzieherart die zugehörigen Daten.",
			description = "Liest die Daten der Erzieherart zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Daten der Erzieherart",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Erzieherart.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalogdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Erzieherart mit der angegebenen ID gefunden")
	public Response getErzieherart(@PathParam("schema") final String schema, @PathParam("id") final long id, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataErzieherarten(conn).getByIdAsResponse(id),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für das Erstellen einer neuen Erzieherart.
	 *
	 * @param schema       das Datenbankschema, in welchem die Erzieherart erstellt wird
	 * @param request      die Informationen zur HTTP-Anfrage
	 * @param is           das JSON-Objekt
	 *
	 * @return die HTTP-Antwort mit der neuen Erzieherart
	 */
	@POST
	@Path("/erzieherart/new")
	@Operation(summary = "Erstellt eine neue Erzieherart und gibt sie zurück.",
			description = "Erstellt eine neue Erzieherart und gibt sie zurück."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Erstellen einer Erzieherart besitzt.")
	@ApiResponse(responseCode = "201", description = "Telefonart wurde erfolgreich angelegt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Erzieherart.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um eine Erzieherart anzulegen.")
	@ApiResponse(responseCode = "409", description = "Fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addErzieherart(@PathParam("schema") final String schema,
			@RequestBody(description = "Der initiale Patch für die neue Erzieherart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Erzieherart.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataErzieherarten(conn).addAsResponse(is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Erzieherart im angegebenen Schema
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation der Erzieherart
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/erzieherart/{id : \\d+}")
	@Operation(summary = "Passt die zu der ID der Erzieherart zugehörigen Stammdaten an.",
			description = "Passt die Erzieherart-Stammdaten zu der angegebenen ID an und speichert das Ergebnis in der Datenbank. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern der Daten der Erzieherart besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich in die Erzieherart-Daten integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Erzieherart-Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Keine Erzieherart mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchErzieherart(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Erzieherart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Erzieherart.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataErzieherarten(conn).patchAsResponse(id, is),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Erzieherarten der Schule.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           die IDs der Erzieherarten
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/erzieherarten/delete/multiple")
	@Operation(summary = "Entfernt mehrere Erzieherarten der Schule.",
			description = "Entfernt mehrere Erzieherarten der Schule."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Bearbeiten von Katalogen hat.")
	@ApiResponse(responseCode = "200", description = "Die Erzieherarten wurden erfolgreich entfernt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Katalog zu bearbeiten.")
	@ApiResponse(responseCode = "404", description = "Erzieherarten nicht vorhanden")
	@ApiResponse(responseCode = "409", description = "Die übergebenen Daten sind fehlerhaft")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteErzieherarten(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Erzieherarten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataErzieherarten(conn).deleteMultipleAsSimpleResponseList(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Floskelgruppen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Floskelgruppen
	 */
	@GET
	@Path("/floskelgruppen")
	@Operation(summary = "Gibt eine Liste der Floskelgruppen im Katalog zurück.",
			description = "Gibt die Floskelgruppen zurück, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste der Floskelgruppen.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Floskelgruppe.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getFloskelgruppen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataFloskelgruppen(conn).getAllAsResponse(),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Floskelgruppe.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die ID zur Identifikation der Floskelgruppe
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/floskelgruppen/{id : \\d+}")
	@Operation(summary = "Patched die Floskelgruppe mit der angegebenen ID.",
			description = "Patched die Floskelgruppe mit der angegebenen ID, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchFloskelgruppe(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch einer Floskelgruppe", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Floskelgruppe.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> new DataFloskelgruppen(conn).patchAsResponse(id, is), request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen einer Floskelgruppe.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten der Floskelgruppe
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der erstellten Floskelgruppe
	 */
	@POST
	@Path("/floskelgruppen/create")
	@Operation(summary = "Erstellt eine neue Floskelgruppe und gibt das erstellte Objekt zurück.",
			description = "Erstellt eine neue Floskelgruppe, insofern die notwendigen Berechtigungen vorliegen")
	@ApiResponse(responseCode = "201", description = "Die Floskelgruppe wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Floskelgruppe.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Floskelgruppen anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addFloskelgruppe(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Floskelgruppe", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Floskelgruppe.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> new DataFloskelgruppen(conn).addAsResponse(is), request, ServerMode.STABLE, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Floskelgruppen.
	 *
	 * @param schema    das Datenbankschema
	 * @param is        der InputStream, mit der Liste der zu löschenden ids
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/floskelgruppen/delete/multiple")
	@Operation(summary = "Entfernt mehrere Floskelgruppen.",
			description = "Entfernt mehrere Floskelgruppen, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Floskelgruppen zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Floskelgruppen nicht vorhanden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteFloskelgruppen(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Floskelgruppen",
			required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
			array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransactionOnErrorSimpleResponse(
				conn -> new DataFloskelgruppen(conn).deleteMultipleAsSimpleResponseList(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}


	private static DataFloskeln createDataFloskeln(final DBEntityManager conn) {
		final var serviceFactory = KatalogServiceFactory.getNewInstance(
				KatalogRepositoryFactory.getNewInstance(),
				EigeneSchuleServiceFactory.getNewInstance(EigeneSchuleRepositoryFactory.getNewInstance()));
		return new DataFloskeln(conn, serviceFactory.getFloskelJahrgangZuordnungService());
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Floskeln.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Floskeln
	 */
	@GET
	@Path("/floskeln")
	@Operation(summary = "Gibt eine Liste der Floskeln im Katalog zurück.",
			description = "Gibt die Floskeln zurück, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste der Floskeln.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Floskel.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getFloskeln(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> createDataFloskeln(conn).getAllAsResponse(),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Floskeln.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die ID zur Identifikation der Floskeln
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/floskeln/{id : \\d+}")
	@Operation(summary = "Patched die Floskeln mit der angegebenen ID",
			description = "Patched die Floskeln mit der angegebenen ID, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchFloskeln(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch einer Floskeln", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Floskel.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> createDataFloskeln(conn).patchAsResponse(id, is), request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen einer Floskel.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten der Floskel
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der erstellten Floskel
	 */
	@POST
	@Path("/floskeln/create")
	@Operation(summary = "Erstellt einer neue Floskel und gibt das erstellte Objekt zurück.",
			description = "Erstellt eine neue Floskel, insofern die notwendigen Berechtigungen vorliegen")
	@ApiResponse(responseCode = "201", description = "Die Floskel wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Floskel.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Floskeln anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addFloskel(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Floskel.", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Floskel.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> createDataFloskeln(conn).addAsResponse(is), request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Floskeln.
	 *
	 * @param schema    das Datenbankschema
	 * @param is        der InputStream, mit der Liste der zu löschenden IDs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/floskeln/delete/multiple")
	@Operation(summary = "Entfernt mehrere Floskeln.", description = "Entfernt mehrere Floskeln, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Floskeln zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Floskeln nicht vorhanden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteFloskeln(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Floskeln",
			required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
			array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransactionOnErrorSimpleResponse(
				conn -> createDataFloskeln(conn).deleteMultipleAsSimpleResponseList(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Betriebe.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Betriebe
	 */
	@GET
	@Path("/betriebe")
	@Operation(summary = "Gibt eine Liste der Betriebe im Katalog zurück.",
			description = "Gibt die Betriebe zurück, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste der Betriebe.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Betrieb.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getBetriebe(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataBetriebe(conn, new DataBetriebAnsprechpartner(conn)).getAllAsResponse(),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Betriebe.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die ID zur Identifikation der Betriebe
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/betriebe/{id : \\d+}")
	@Operation(summary = "Patched die Betriebe mit der angegebenen ID",
			description = "Patched die Betriebe mit der angegebenen ID, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchBetrieb(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch eines Betriebs", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Betrieb.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataBetriebe(conn, new DataBetriebAnsprechpartner(conn)).patchAsResponse(id, is),
				request, ServerMode.STABLE, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines Betriebs.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten des Betriebs
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem erstellten Betrieb
	 */
	@POST
	@Path("/betriebe/create")
	@Operation(summary = "Erstellt einen neuen Betrieb und gibt das erstellte Objekt zurück.",
			description = "Erstellt einen neuen Betrieb, insofern die notwendigen Berechtigungen vorliegen")
	@ApiResponse(responseCode = "201", description = "Der Betrieb wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Betrieb.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Betriebe anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addBetrieb(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden Betriebs.", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Betrieb.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataBetriebe(conn, new DataBetriebAnsprechpartner(conn)).addAsResponse(is),
				request, ServerMode.STABLE, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Betriebe.
	 *
	 * @param schema    das Datenbankschema
	 * @param is        der InputStream, mit der Liste der zu löschenden IDs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/betriebe/delete/multiple")
	@Operation(summary = "Entfernt mehrere Betriebe.", description = "Entfernt mehrere Betriebe, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Betriebe zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Betriebe nicht vorhanden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteBetriebe(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Betriebe",
			required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
			array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransactionOnErrorSimpleResponse(
				conn -> new DataBetriebe(conn, new DataBetriebAnsprechpartner(conn)).deleteMultipleAsSimpleResponseList(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Ansprechpartner.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Ansprechpartner
	 */
	@GET
	@Path("/betriebe-ansprechpartner")
	@Operation(summary = "Gibt eine Liste der Ansprechpartner im Katalog zurück.",
			description = "Gibt die Ansprechpartner zurück, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste der Ansprechpartner.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = BetriebeAnsprechpartner.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getBetriebAnsprechpartner(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataBetriebAnsprechpartner(conn).getAllAsResponse(),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Ansprechpartner.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die ID zur Identifikation der Ansprechpartner
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/betriebe-ansprechpartner/{id : \\d+}")
	@Operation(summary = "Patched die Ansprechpartner mit der angegebenen ID",
			description = "Patched die Ansprechpartner mit der angegebenen ID, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchBetriebAnsprechpartner(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch eines Betriebs", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = BetriebeAnsprechpartner.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> new DataBetriebAnsprechpartner(conn).patchAsResponse(id, is), request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines Betriebs.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten des Betriebs
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem erstellten Betrieb
	 */
	@POST
	@Path("/betriebe-ansprechpartner/create")
	@Operation(summary = "Erstellt einen neuen Betrieb und gibt das erstellte Objekt zurück.",
			description = "Erstellt einen neuen Betrieb, insofern die notwendigen Berechtigungen vorliegen")
	@ApiResponse(responseCode = "201", description = "Der Betrieb wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = BetriebeAnsprechpartner.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Ansprechpartner anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addBetriebAnsprechpartner(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden Betriebs.", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = BetriebeAnsprechpartner.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> new DataBetriebAnsprechpartner(conn).addAsResponse(is), request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Ansprechpartner.
	 *
	 * @param schema    das Datenbankschema
	 * @param is        der InputStream, mit der Liste der zu löschenden IDs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/betriebe-ansprechpartner/delete/multiple")
	@Operation(summary = "Entfernt mehrere Ansprechpartner.",
			description = "Entfernt mehrere Ansprechpartner, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Ansprechpartner zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Ansprechpartner nicht vorhanden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteBetriebAnsprechpartner(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Ansprechpartner",
					required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransactionOnErrorSimpleResponse(
				conn -> new DataBetriebAnsprechpartner(conn).deleteMultipleAsSimpleResponseList(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Betriebsarten.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Betriebsarten
	 */
	@GET
	@Path("/betriebsarten")
	@Operation(summary = "Gibt eine Liste der Betriebsarten im Katalog zurück.",
			description = "Gibt die Betriebsarten zurück, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste der Betriebsarten.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Betriebsart.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getBetriebsarten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withReadAccessStable(request)
				.getBetriebsartController()
				.getAll();
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer Betriebsart.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die ID zur Identifikation der Betriebsart
	 * @param patch     das Patch-Objekt mit den zu ändernden Werten
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/betriebsarten/{id : \\d+}")
	@Operation(summary = "Patched die Betriebsart mit der angegebenen ID",
			description = "Patched die Betriebsart mit der angegebenen ID, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "200", description = "Die aktualisierte Betriebsart",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Betriebsart.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchBetriebsart(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch einer Betriebsart", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Betriebsart.class))) final BetriebsartPatchRequest patch,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getBetriebsartController()
				.patch(id, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen einer Betriebsart.
	 *
	 * @param schema       das Datenbankschema
	 * @param input        die Daten der zu erstellenden Betriebsart
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der erstellten Betriebsart
	 */
	@POST
	@Path("/betriebsarten/create")
	@Operation(summary = "Erstellt eine neue Betriebsart und gibt das erstellte Objekt zurück.",
			description = "Erstellt eine neue Betriebsart, insofern die notwendigen Berechtigungen vorliegen")
	@ApiResponse(responseCode = "201", description = "Die Betriebsart wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Betriebsart.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Betriebsarten anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addBetriebsart(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden Betriebsart.", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Betriebsart.class))) final BetriebsartCreateRequest input,
			@Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withWriteAccessStable(request)
				.getBetriebsartController()
				.create(input);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Betriebsarten.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die Liste der zu löschenden IDs
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/betriebsarten/delete/multiple")
	@Operation(summary = "Entfernt mehrere Betriebsarten.",
			description = "Entfernt mehrere Betriebsarten, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Betriebsarten zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Betriebsarten nicht vorhanden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteBetriebsarten(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Betriebsarten",
			required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
			array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids, @Context final HttpServletRequest request) {
		return KatalogControllerFactory
				.withDeleteAccessStable(request)
				.getBetriebsartController()
				.delete(ids);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der schulinternen Funktionen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der schulinternen Funktionen
	 */
	@GET
	@Path("/schulinterne-funktionen")
	@Operation(summary = "Gibt eine Liste der schulinternen Funktionen im Katalog zurück.",
			description = "Gibt die schulinternen Funktionen zurück, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste der schulinternen Funktionen.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchulinterneFunktion.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Katalog-Einträge gefunden")
	public Response getSchulinterneFunktionen(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> new DataSchulinterneFunktionen(conn).getAllAsResponse(),
				request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer schulinternen Funktion.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die ID zur Identifikation der schulinternen Funktion
	 * @param is        der InputStream, mit dem JSON-Patch-Objekt nach RFC 7386
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/schulinterne-funktionen/{id : \\d+}")
	@Operation(summary = "Patched die schulinterne Funktion mit der angegebenen ID.",
			description = "Patched die schulinterne Funktion mit der angegebenen ID, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "204", description = "Der Patch wurde erfolgreich integriert.")
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchSchulinterneFunktion(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch einer schulinternen Funktion", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchulinterneFunktion.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> new DataSchulinterneFunktionen(conn).patchAsResponse(id, is), request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen einer schulinternen Funktion.
	 *
	 * @param schema       das Datenbankschema
	 * @param is           der Input-Stream mit den Daten der schulinternen Funktion
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der erstellten schulinternen Funktion
	 */
	@POST
	@Path("/schulinterne-funktionen/create")
	@Operation(summary = "Erstellt eine neue schulinterne Funktion und gibt das erstellte Objekt zurück.",
			description = "Erstellt eine neue schulinterne Funktion, insofern die notwendigen Berechtigungen vorliegen")
	@ApiResponse(responseCode = "201", description = "Die schulinterne Funktion wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchulinterneFunktion.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um schulinterne Funktionen anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchulinterneFunktion(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden schulinternen Funktion", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchulinterneFunktion.class))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(
				conn -> new DataSchulinterneFunktionen(conn).addAsResponse(is), request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer schulinterner Funktionen.
	 *
	 * @param schema    das Datenbankschema
	 * @param is        der InputStream, mit der Liste der zu löschenden ids
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/schulinterne-funktionen/delete/multiple")
	@Operation(summary = "Entfernt mehrere schulinterne Funktionen.",
			description = "Entfernt mehrere schulinterne Funktionen, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um schulinterne Funktionen zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Schulinterne Funktionen nicht vorhanden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchulinterneFunktionen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden schulinternen Funktionen",
					required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransactionOnErrorSimpleResponse(
				conn -> new DataSchulinterneFunktionen(conn).deleteMultipleAsSimpleResponseList(JSONMapper.toListOfLong(is)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Teilstandorte.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Teilstandorte
	 */
	@GET
	@Path("/teilstandorte")
	@Operation(summary = "Gibt eine Liste der Teilstandorte zurück.",
			description = "Gibt die Teilstandorte zurück, insofern der SVWS-Benutzer die erforderliche Berechtigung besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste der Teilstandorte.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Teilstandort.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Teilstandorte-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Teilstandorte-Einträge gefunden")
	public Response getTeilstandorte(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return TeilstandortControllerFactory
				.withReadAccess(request)
				.getController()
				.getAll();
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines Teilstandorts.
	 *
	 * @param schema       das Datenbankschema
	 * @param create       der Request mit den Daten des Teilstandorts
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem erstellten Teilstandort
	 */
	@POST
	@Path("/teilstandort/create")
	@Operation(summary = "Erstellt einen neuen Teilstandort und gibt das erstellte Objekt zurück.",
			description = "Erstellt einen neuen Teilstandort, insofern die notwendigen Berechtigungen vorliegen")
	@ApiResponse(responseCode = "201", description = "Der Teilstandort wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Teilstandort.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Teilstandorte anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addTeilstandort(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten des zu erstellenden Teilstandorts", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Teilstandort.class))) final TeilstandortCreateRequest create,
			@Context final HttpServletRequest request) {
		return TeilstandortControllerFactory
				.withWriteAccess(request)
				.getController()
				.create(create);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen eines Teilstandortes.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die ID zur Identifikation des Teilstandortes
	 * @param patch     das Patchobjekt
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/teilstandort/{id}")
	@Operation(summary = "Patched den Teilstandort mit der angegebenen ID.",
			description = "Patched den Teilstandort mit der angegebenen ID, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Teilstandort.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchTeilstandort(@PathParam("schema") final String schema, @PathParam("id") final String id,
			@RequestBody(description = "Der Patch eines Teilstandortes", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = Teilstandort.class))) final TeilstandortPatchRequest patch,
			@Context final HttpServletRequest request) {
		return TeilstandortControllerFactory
				.withWriteAccess(request)
				.getController()
				.patch(id, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Teilstandorte.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die Liste der zu löschenden Adressmerkmale
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/teilstandorte/delete/multiple")
	@Operation(summary = "Entfernt mehrere Teilstandorte.",
			description = "Entfernt mehrere Teilstandorte, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StringIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Teilstandorte zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Teilstandorte nicht vorhanden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteTeilstandorte(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu löschenden Teilstandorte",
					required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = String.class)))) final List<String> ids,
			@Context final HttpServletRequest request) {
		return TeilstandortControllerFactory
				.withDeleteAccess(request)
				.getController()
				.delete(ids);
	}

	/**
	 * Die OpenAPI-Methode für das Hinzufügen einer Schulgliederung zu den an der Schule vorhandenen Schulgliederungen.
	 *
	 * @param schema       das Datenbankschema
	 * @param create       der Request mit den Daten der Schulgliederung
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der hinzugefügten Schulgliederung
	 */
	@POST
	@Path("/schulgliederungen/create")
	@Operation(summary = "Fügt der Schule eine Schulgliederung hinzu und gibt das erstellte Objekt zurück.",
			description = "Fügt der Schule eine Schulgliederung hinzu, insofern die notwendigen Berechtigungen vorliegen. "
					+ "Die Schulgliederung muss im Schuljahr der Schule für deren Schulform gültig und an der Schule noch nicht vorhanden sein.")
	@ApiResponse(responseCode = "201", description = "Die Schulgliederung wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuleSchulgliederung.class)))
	@ApiResponse(responseCode = "400", description = "Die Schulgliederung ist nicht zulässig oder bereits vorhanden.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schulgliederungen hinzuzufügen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addSchuleSchulgliederung(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der hinzuzufügenden Schulgliederung", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuleSchulgliederung.class))) final SchuleSchulgliederungCreateRequest create,
			@Context final HttpServletRequest request) {
		return SchuleControllerFactory
				.withWriteAccess(request)
				.getSchulgliederungController()
				.create(create);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen einer an der Schule vorhandenen Schulgliederung.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die ID der Schulgliederung
	 * @param patch     das Patchobjekt
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return das Ergebnis der Patch-Operation
	 */
	@PATCH
	@Path("/schulgliederungen/{id : \\d+}")
	@Operation(summary = "Patched die Schulgliederung der Schule mit der angegebenen ID.",
			description = "Patched die Schulgliederung der Schule mit der angegebenen ID, insofern die notwendigen Berechtigungen vorliegen. "
					+ "Änderbar sind nur die Doppelqualifikation (nur bei den Schulformen BK und SB), die Sortierung und die Sichtbarkeit.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuleSchulgliederung.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchSchuleSchulgliederung(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch einer Schulgliederung der Schule", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = SchuleSchulgliederung.class))) final SchuleSchulgliederungPatchRequest patch,
			@Context final HttpServletRequest request) {
		return SchuleControllerFactory
				.withWriteAccess(request)
				.getSchulgliederungController()
				.patch(id, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer an der Schule vorhandener Schulgliederungen.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die Liste der IDs der zu entfernenden Schulgliederungen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/schulgliederungen/delete/multiple")
	@Operation(summary = "Entfernt mehrere Schulgliederungen der Schule.",
			description = "Entfernt mehrere Schulgliederungen der Schule, insofern die notwendigen Berechtigungen vorhanden sind. "
					+ "Schulgliederungen, die in anderen Tabellen verwendet werden, und die letzte Schulgliederung der Schule werden nicht entfernt.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "400", description = "Die letzte Schulgliederung der Schule kann nicht entfernt werden.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schulgliederungen zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteSchuleSchulgliederungen(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der zu entfernenden Schulgliederungen", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return SchuleControllerFactory
				.withWriteAccess(request)
				.getSchulgliederungController()
				.delete(ids);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Logos für die Logoverwaltung.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Logos
	 */
	@GET
	@Path("/logoverwaltung/logos")
	@Operation(summary = "Gibt eine Übersicht aller Logos für die Logoverwaltung zurück.",
			description = "Erstellt eine Liste aller vorhandenen Logos. Es wird keine besondere Berechtigung benötigt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Logo.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer ist nicht angemeldet oder hat keinen Zugriff auf das Schema.")
	@ApiResponse(responseCode = "404", description = "Keine Logo-Einträge gefunden")
	public Response getLogos(
			@PathParam("schema") final String schema,
			@Context final HttpServletRequest request
	) {
		return LogoverwaltungControllerFactory.withReadAccess(request)
				.getController()
				.getAll();
	}

	/**
	 * Eine OpenAPI-Methode für die Abfrage von Logos als ZIP-Archiv.
	 *
	 * @param schema das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param ids Liste der Logo IDs
	 * @param request die Informationen zur HTTP-Anfrage
	 *
	 * @return Logos als ZIP-Archiv
	 */
	@POST
	@Path("/logoverwaltung/logos")
	@Produces("application/zip")
	@Operation(summary = "Liefert ein ZIP-Archiv mit Logos.",
			description = "Liefert ein ZIP-Archiv mit Logos. Es wird keine besondere Berechtigung benötigt.")
	@ApiResponse(responseCode = "200", description = "Alle verfügbaren Logos als ZIP-Archiv konnten erfolgreich abgerufen werden",
			content = @Content(mediaType = "application/zip", schema = @Schema(type = "string", format = "binary")))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer ist nicht angemeldet oder hat keinen Zugriff auf das Schema.")
	@ApiResponse(responseCode = "404", description = "Keine Logo-Einträge gefunden")
	public Response getLogosAsZip(
			@PathParam("schema") final String schema,
			@RequestBody(
					description = "Die IDs der Logos",
					required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = Long.class)))
			) final List<Long> ids,
			@Context final HttpServletRequest request
	) {
		return LogoverwaltungControllerFactory.withReadAccess(request)
				.getController()
				.getByIdsAsZip(ids);
	}

	/**
	 * Die OpenAPI-Methode zum Hinzufügen eines Logos.
	 *
	 * @param schema das Datenbankschema, auf welches die Anfrage ausgeführt werden soll
	 * @param create die Daten des anzulegenden Logos
	 * @param request die Informationen zur HTTP-Anfrage
	 *
	 * @return das neu hinzugefügte Logo
	 */
	@POST
	@Path("/logoverwaltung/logos")
	@Operation(summary = "Fügt ein neues Logos inklusive der zugehörigen Daten hinzu.",
			description = "Fügt ein neues Logo inklusive Base64-kodiertem Bild sowie der zugehörigen Daten hinzu."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schuldaten besitzt.")
	@ApiResponse(responseCode = "201", description = "Das neu hinzugefügte Logo",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Logo.class)))
	@ApiResponse(responseCode = "400", description = "Die Anfrage enthält ungültige oder fehlende Daten.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuldaten zu ändern.")
	public Response addLogo(
			@PathParam("schema") final String schema,
			@RequestBody(
					description = "Die initialen Daten des Logos",
					required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Logo.class))
			) final LogoCreateRequest create,
			@Context final HttpServletRequest request
	) {
		return LogoverwaltungControllerFactory.withWriteAccess(request)
				.getController()
				.create(create);
	}

	/**
	 * Die OpenAPI-Methode zum Aktualisieren des Base64-Bildes und der zugehörigen Daten eines Logos.
	 *
	 * @param schema das Datenbankschema, auf welches die Anfrage ausgeführt werden soll
	 * @param id die ID des zu aktualisierenden Logos
	 * @param patch der JSON-Body mit den zu aktualisierenden Daten des Logos
	 * @param request die Informationen zur HTTP-Anfrage
	 *
	 * @return das aktualisierte Logo
	 */
	@PATCH
	@Path("/logoverwaltung/logos/{id : \\d+}")
	@Operation(summary = "Aktualisiert das Bild und die zugehörigen Daten eines Logos.",
			description = "Aktualisiert das Base64-kodierte Bild sowie die zugehörigen Daten des Logos mit der angegebenen ID. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schuldaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Das aktualisierte Logo",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Logo.class)))
	@ApiResponse(responseCode = "400", description = "Die Anfrage enthält ungültige oder fehlende Daten.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuldaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Logo mit der angegebenen ID gefunden.")
	public Response patchLogo(
			@PathParam("schema") final String schema,
			@PathParam("id") final long id,
			@RequestBody(
					description = "Die zu aktualisierenden Felder des Logos",
					required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Logo.class))
			) final LogoPatchRequest patch,
			@Context final HttpServletRequest request
	) {
		return LogoverwaltungControllerFactory.withWriteAccess(request)
				.getController()
				.patch(id, patch);
	}

	/**
	 * Die OpenAPI-Methode zum Löschen eines hochgeladenen Logos.
	 *
	 * @param schema das Datenbankschema, auf welches die Anfrage ausgeführt werden soll
	 * @param id die ID des zu löschenden Logos
	 * @param request die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operation
	 */
	@DELETE
	@Path("/logoverwaltung/logos/{id : \\d+}")
	@Operation(summary = "Löscht ein hochgeladenes Logo.",
			description = "Löscht das Logo mit der angegebenen ID. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Schuldaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Löschoperation wurde ausgeführt",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = LongIdOperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuldaten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Logo mit der angegebenen ID gefunden.")
	public Response deleteLogo(
			@PathParam("schema") final String schema,
			@PathParam("id") final long id,
			@Context final HttpServletRequest request
	) {
		return LogoverwaltungControllerFactory.withWriteAccess(request)
				.getController()
				.delete(id);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Teilstandorte.
	 *
	 * @param schema das Datenbankschema
	 * @param ids Liste der IDs der zu löschenden Logos
	 * @param request die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/logoverwaltung/logos")
	@Operation(summary = "Entfernt mehrere Logos.", description = "Entfernt mehrere Logos, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Logos zu entfernen.")
	@ApiResponse(responseCode = "404", description = "Logos nicht vorhanden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteLogos(
			@PathParam("schema") final String schema,
			@RequestBody(
					description = "Die IDs der zu löschenden Logos",
					required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = Long.class)))
			) final List<Long> ids,
			@Context final HttpServletRequest request
	) {
		return LogoverwaltungControllerFactory.withWriteAccess(request)
				.getController()
				.delete(ids);
	}

	/**
	 * Die OpenAPI-Methode zum Anlegen eines Schuljahresabschnitts am Anfang der Zeitachse. Der neue Abschnitt wird unmittelbar vor dem zeitlich ersten
	 * (ältesten) vorhandenen Abschnitt angelegt, also vor dem Abschnitt mit dem kleinsten Schuljahr und dem kleinsten Halbjahresabschnitt.
	 * Liegt der erste Abschnitt z.B. im Schuljahr 2025 im Halbjahresabschnitt 1, wird der Halbjahresabschnitt 2 des Schuljahres 2024 angelegt.
	 *
	 * @param schema    das Datenbankschema, auf welches die Anfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return der angelegte Schuljahresabschnitt
	 */
	@POST
	@Path("/schuljahresabschnitte/vor-erstem")
	@Operation(summary = "Legt den Schuljahresabschnitt vor dem ersten vorhandenen Schuljahresabschnitt an.",
			description = "Legt den Schuljahresabschnitt direkt vor dem ersten vorhandenen Schuljahresabschnitt an und verknüpft beide Schuljahresabschnitte. "
					+ "Schuljahr, Halbjahresabschnitt und Verknüpfung werden vom Server bestimmt, sodass keine Lücken entstehen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung besitzt.")
	@ApiResponse(responseCode = "201", description = "Der angelegte Schuljahresabschnitt",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Schuljahresabschnitt.class)))
	@ApiResponse(responseCode = "400",
			description = "Der Schuljahresabschnitt kann nicht angelegt werden (z.B. weil noch kein Schuljahresabschnitt existiert).")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuljahresabschnitte anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response createVorErstemSchuljahresabschnitt(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchuljahresabschnittControllerFactory.withWriteAccess(request)
				.getController()
				.createVorErstem();
	}

	/**
	 * Die OpenAPI-Methode zum Anlegen eines Schuljahresabschnitts am Ende der Zeitachse. Der neue Abschnitt wird unmittelbar nach dem zeitlich
	 * letzten (jüngsten) vorhandenen Abschnitt angelegt, also nach dem Abschnitt mit dem größten Schuljahr und dem größten Halbjahresabschnitt.
	 * Liegt der letzte Abschnitt z.B. im Schuljahr 2026 im Halbjahresabschnitt 2, wird der Halbjahresabschnitt 1 des Schuljahres 2027 angelegt.
	 * Hinter dem aktiven Schuljahresabschnitt dürfen dabei höchstens 3 Abschnitte liegen.
	 *
	 * @param schema    das Datenbankschema, auf welches die Anfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return der angelegte Schuljahresabschnitt
	 */
	@POST
	@Path("/schuljahresabschnitte/nach-letztem")
	@Operation(summary = "Legt den Schuljahresabschnitt nach dem letzten vorhandenen Schuljahresabschnitt an.",
			description =
					"Legt den Schuljahresabschnitt direkt nach dem letzten vorhandenen Schuljahresabschnitt an und verknüpft beide Schuljahresabschnitte. "
							+ "Schuljahr, Halbjahresabschnitt und Verknüpfung werden vom Server bestimmt, sodass keine Lücken entstehen. "
							+ "Es dürfen höchstens 3 Schuljahresabschnitte hinter dem aktiven Schuljahresabschnitt angelegt werden. "
							+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung besitzt.")
	@ApiResponse(responseCode = "201", description = "Der angelegte Schuljahresabschnitt",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Schuljahresabschnitt.class)))
	@ApiResponse(responseCode = "400", description = "Der Schuljahresabschnitt kann nicht angelegt werden "
			+ "(z.B. weil kein aktiver Schuljahresabschnitt gesetzt ist oder die Zukunftsgrenze erreicht wurde).")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Schuljahresabschnitte anzulegen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response createNachLetztemSchuljahresabschnitt(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchuljahresabschnittControllerFactory.withWriteAccess(request)
				.getController()
				.createNachLetztem();
	}
}
