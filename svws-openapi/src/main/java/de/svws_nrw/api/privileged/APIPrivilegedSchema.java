package de.svws_nrw.api.privileged;

import java.io.IOException;
import java.io.InputStream;

import org.jboss.resteasy.annotations.providers.multipart.MultipartForm;

import de.svws_nrw.api.utils.FramedPayload;
import de.svws_nrw.api.utils.FramedStreamParser;
import de.svws_nrw.asd.data.schule.SchuleStammdaten;
import de.svws_nrw.config.LogConsumerLogfile;
import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.config.SVWSKonfigurationException;
import de.svws_nrw.core.data.BenutzerKennwort;
import de.svws_nrw.core.data.OperationResponse;
import de.svws_nrw.core.data.benutzer.BenutzerListeEintrag;
import de.svws_nrw.core.data.db.MigrateBody;
import de.svws_nrw.core.data.db.SchemaListeEintrag;
import de.svws_nrw.core.data.schema.DatenbankVerbindungsdaten;
import de.svws_nrw.core.data.schule.SchuleInfo;
import de.svws_nrw.core.data.schule.SchulenKatalogEintrag;
import de.svws_nrw.core.logger.LogConsumerList;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.data.schema.APITempDBFile;
import de.svws_nrw.data.schema.DBUtilsSchema;
import de.svws_nrw.data.schema.DataMigration;
import de.svws_nrw.data.schema.DataSQLite;
import de.svws_nrw.data.schule.DataKatalogSchulen;
import de.svws_nrw.data.schule.DataSchuleStammdaten;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBDriver;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.PersistenceUnits;
import de.svws_nrw.db.schema.SchemaRevisionen;
import de.svws_nrw.db.schema.dto.DTOInformationSchema;
import de.svws_nrw.db.schema.dto.DTOInformationUser;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.db.utils.ApiUtils;
import de.svws_nrw.db.utils.schema.DBMigrationManager;
import de.svws_nrw.db.utils.schema.DBRootManager;
import de.svws_nrw.db.utils.schema.DBSchemaManager;
import de.svws_nrw.db.utils.schema.DBSourceException;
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
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für den Zugriff auf Schemaoperationen mit Root-Rechten.
 * Ein Zugriff erfolgt über den Pfad https://{Hostname}/db/{schema}/api/schema/root/...
 */
@Path("")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Privileged")
public class APIPrivilegedSchema {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public APIPrivilegedSchema() {
		// leer
	}

	/**
	 * Erzeugt eine einfache Antwort mit der Angabe, ob die Operation erfolgreich war und
	 * mit dem Log der Operation.
	 *
	 * @param status    der Status der zu erzeugenden HTTP-Response
	 * @param success   gibt an, ob die Operation erfolgreich war oder nicht
	 * @param log       der Log der Operation
	 *
	 * @return das Response-Objekt
	 */
	private static Response simpleResponse(final Status status, final boolean success, final LogConsumerList log) {
		final OperationResponse response = new OperationResponse();
		response.success = success;
		response.log = log.getStrings();
		return new ApiOperationException(status, null, response, MediaType.APPLICATION_JSON).getResponse();
	}


	/**
	 * Prüft den Namen eines Ziel-Schemas, bevor bei einem Import oder einer Migration etwas angelegt, ersetzt oder
	 * gelöscht wird. Der Name darf nicht reserviert sein und keine Zeichen enthalten, mit denen keine Verbindung zu dem
	 * Schema aufgebaut werden kann (siehe {@link DBDriver#isValidSchemaName(String)}).
	 *
	 * @param schemaname   der Name des Ziel-Schemas
	 * @param logger       der Logger für die Meldung, falls der Name ungültig ist
	 * @param log          der Log der Operation
	 *
	 * @return null, wenn der Name gültig ist, und ansonsten die Response mit dem Status 400 und dem Log
	 */
	private static Response pruefeZielSchema(final String schemaname, final Logger logger, final LogConsumerList log) {
		if (!DBRootManager.isReservedSchemaName(schemaname)) {
			return null;
		}
		logger.logLn("Der Name des Ziel-Schemas ist ungültig oder reserviert. Es wurden keine Daten verändert.");
		return simpleResponse(Status.BAD_REQUEST, false, log);
	}


	/**
	 * Prüft, ob der angemeldete Datenbank-Benutzer die übergebenen Zugangsdaten prüfen lassen darf. Dies ist nur für die eigenen Zugangsdaten
	 * oder als privilegierter Datenbank-Benutzer erlaubt, da sonst jeder Datenbank-Benutzer die Kennwörter anderer Benutzer durchprobieren könnte.
	 *
	 * @param conn       die Datenbank-Verbindung des angemeldeten Benutzers
	 * @param kennwort   die zu prüfenden Zugangsdaten
	 *
	 * @throws ApiOperationException   mit dem Status 403, wenn die Prüfung nicht erlaubt ist
	 */
	private static void pruefeKennwortAbfrage(final DBEntityManager conn, final BenutzerKennwort kennwort) throws ApiOperationException {
		if ((kennwort == null) || conn.isPrivilegedDatabaseUser()) {
			return;
		}
		if (!conn.getUser().getUsername().equals(kennwort.user)) {
			throw new ApiOperationException(Status.FORBIDDEN, "Es dürfen nur die eigenen Zugangsdaten geprüft werden.");
		}
	}


	/**
	 * Prüft die Zugangsdaten des Datenbank-Benutzers für ein Ziel-Schema, bevor bei einem Import oder einer Migration etwas angelegt, ersetzt
	 * oder gelöscht wird.
	 *
	 * @param username   der Benutzername
	 * @param password   das Kennwort
	 * @param logger     der Logger für die Meldung, falls die Zugangsdaten ungültig sind
	 * @param log        der Log der Operation
	 *
	 * @return null, wenn die Zugangsdaten zulässig sind, und ansonsten die Response mit dem Status 400 und dem Log
	 */
	private static Response pruefeZielBenutzer(final String username, final String password, final Logger logger, final LogConsumerList log) {
		if (!DBRootManager.isReservedUserName(username) && !username.isBlank() && (password != null)) {
			return null;
		}
		logger.logLn("Der Benutzername für das Ziel-Schema fehlt oder ist reserviert oder es wurde kein Kennwort angegeben. Es wurden keine Daten verändert.");
		return simpleResponse(Status.BAD_REQUEST, false, log);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste aller SVWS-Schemata im DBMS.
	 *
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der vorhandenen SVWS-Schemata in der Datenbank
	 */
	@GET
	@Path("/api/schema/liste/svws")
	@Operation(summary = "Liefert eine Liste der SVWS-Schemata.",
			description = "Liefert eine Liste der SVWS-Schemata. Hierfür werden root-Rechte auf der Datenbank benötigt.")
	@ApiResponse(responseCode = "200", description = "Die Schema-Liste mit den Namen und den Versionsinformationen der Schemata",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchemaListeEintrag.class))))
	@ApiResponse(responseCode = "403",
			description = "Der angegebene Benutzer besitzt nicht die Rechte, um die SVWS-Schema-Liste der Datenbank auszulesen. Hierfür werden root-Rechte benötigt")
	public Response getSVWSSchemaListe(@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> ApiUtils.getResponse(DBUtilsSchema.getSVWSSchemaListe(conn, true)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste aller Schemas im DBMS.
	 *
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return          die Liste der vorhandenen Schemas in der Datenbank
	 */
	@GET
	@Path("/api/schema/liste/alle")
	@Operation(summary = "Liefert eine Liste der Schemas.",
			description = "Liefert eine Liste der Schemas. Hierfür werden root-Rechte auf der Datenbank benötigt.")
	@ApiResponse(responseCode = "200", description = "Die Liste mit allen sichtbaren Schemas in der Datenbank",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchemaListeEintrag.class))))
	@ApiResponse(responseCode = "403",
			description = "Der angegebene Benutzer besitzt nicht die Rechte, um die Schema-Liste der Datenbank auszulesen. Hierfür werden root-Rechte benötigt")
	public Response getSchemaListe(@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> ApiUtils.getResponse(DBUtilsSchema.getSVWSSchemaListe(conn, false)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Schulen-Kataloges.
	 *
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Schulen
	 */
	@GET
	@Path("/api/schema/liste/kataloge/schulen")
	@Operation(summary = "Erstellt eine Liste aller in dem Katalog vorhandenen Schulen.",
			description = "Erstellt eine Liste aller in dem Katalog vorhandenen Schulen. Der Katalog wird aus der mit dem Server ausgelieferten Schuldatei "
					+ "erstellt und enthält die Schulen, die im aktuellen Schuljahr nicht aufgelöst sind und mit denen ein Schema initialisiert werden kann. "
					+ "Kann die Schuldatei nicht gelesen werden, wird der Katalog aus der CSV-Datei (Schulverzeichnis) geliefert.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Schulen-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SchulenKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der angegebene Benutzer besitzt nicht die Rechte, um den Katalog anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Schulen-Katalog-Einträge gefunden")
	public Response getAllgemeinenKatalogSchulen(@Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> (new DataKatalogSchulen()).getAll(),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Informationen eines SVWS-Schemas bezüglich
	 * der Schule.
	 *
	 * @param schemaname   der Name des SVWS-Schemas
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return          die Informationen zur Schule
	 */
	@GET
	@Path("/api/schema/liste/info/{schema}/schule")
	@Operation(summary = "Liefert die Informationen zu einer Schule eines SVWS-Schemas.",
			description = "Liefert die Informationen zu einer Schule eines SVWS-Schemas. Hierfür werden Datenbank-Rechte auf dem Schema benötigt.")
	@ApiResponse(responseCode = "200", description = "Die Informationen zur Schule",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = SchuleInfo.class)))
	@ApiResponse(responseCode = "400", description = "Das angegebene Schema ist kein SVWS-Schema")
	@ApiResponse(responseCode = "403", description = "Der angegebene Benutzer besitzt nicht die Rechte, um die Schul-Informationen abzufragen.")
	@ApiResponse(responseCode = "404", description = "Es wurden keine Schul-Informationen in dem SVWS-Schema gefunden.")
	public Response getSchuleInfo(@PathParam("schema") final String schemaname, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> ApiUtils.getResponse(DBUtilsSchema.getSchuleInfo(conn, schemaname)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der administrativen Benutzer in einem aktuellen SVWS-Schema.
	 *
	 * @param schemaname   der Name des SVWS-Schemas
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return          die Liste der administrativen Benutzer
	 */
	@GET
	@Path("/api/schema/liste/info/{schema}/admins")
	@Operation(summary = "Liefert die Informationen zu den administrativen Benutzern in einem aktuellen SVWS-Schema.",
			description = "Liefert die Informationen zu den administrativen Benutzern in einem aktuellen SVWS-Schema.")
	@ApiResponse(responseCode = "200", description = "Die Informationen zu den administrativen Benutzern",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = BenutzerListeEintrag.class))))
	@ApiResponse(responseCode = "400", description = "Das angegebene Schema ist kein aktuelles SVWS-Schema")
	@ApiResponse(responseCode = "403", description = "Der angegebene Benutzer besitzt nicht die Rechte, um die Schul-Informationen abzufragen.")
	public Response getSchemaAdmins(@PathParam("schema") final String schemaname, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> ApiUtils.getResponse(DBUtilsSchema.getAdmins(conn, schemaname)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage ob ein Datenbankschema mit bestimmtem Namen bereits existiert.
	 *
	 * @param schemaname    das Datenbankschema, auf das geprüft werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              Rückmeldung, ob das angegebene Schema existiert
	 */
	@GET
	@Path("/api/schema/root/exists/{schema}")
	@Operation(summary = "Liefert die Information, ob ein Schema existiert.",
			description = "Liefert die Information, ob ein Schema existiert. Hierfür werden root-Rechte auf der Datenbank benötigt.")
	@ApiResponse(responseCode = "200", description = "true, wenn das Schema existiert",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Boolean.class)))
	@ApiResponse(responseCode = "403",
			description = "Der angegebene Benutzer besitzt nicht die Rechte, um die Schema-Liste der Datenbank auszulesen. Hierfür werden root-Rechte benötigt")
	public Response existsSchema(@PathParam("schema") final String schemaname, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> ApiUtils.getResponse(DTOInformationSchema.queryNames(conn).contains(schemaname.toLowerCase())),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für die Abfrage ob ein Datenbankuser mit bestimmtem Namen bereits existiert.
	 *
	 * @param username    der Datenbankusername, auf den geprüft werden soll
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return            Rückmeldung, ob der angegebene User existiert
	 */
	@GET
	@Path("/api/schema/root/user/{user}/exists")
	@Operation(summary = "Liefert die Information, ob ein DBMS-User existiert.",
			description = "Liefert die Information, ob ein DBMS-User existiert. Hierfür werden root-Rechte auf der Datenbank benötigt.")
	@ApiResponse(responseCode = "200", description = "true, wenn der Benutzer existiert",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Boolean.class)))
	@ApiResponse(responseCode = "403",
			description = "Der angegebene Benutzer besitzt nicht die Rechte, um die Schema-Liste der Datenbank auszulesen. Hierfür werden root-Rechte benötigt")
	public Response existsUser(@PathParam("user") final String username, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithTransaction(conn -> ApiUtils.getResponse(DTOInformationUser.queryNames(conn).contains(username)),
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode prüft, ob das angegebene Password für einen Datenbankuser korrekt ist.
	 *
	 * @param kennwort    der Username und das Kennwort im json, das überprüft werden soll
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return Rückmeldung, ob das angegebene Kennwort korrekt ist
	 */
	@POST
	@Path("/api/schema/root/user/checkpwd")
	@Operation(summary = "Prüft, ob das übergebene Kennwort für den Datenbankbenutzer gültig ist.",
			description = "Prüft, ob das übergebene Kennwort für den Datenbankbenutzer gültig ist. Zur Prüfung der Zugangsdaten anderer Benutzer"
					+ " werden die Rechte des privilegierten Datenbankbenutzers benötigt.")
	@ApiResponse(responseCode = "200",
			description = "true, wenn das Kennwort und der Benutzername korrekt sind und den Zugriff auf das Datenbankschema erlauben.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Boolean.class)))
	@ApiResponse(responseCode = "403",
			description = "Der angemeldete Benutzer darf nur seine eigenen Zugangsdaten prüfen.")
	public Response checkDBPassword(
			@RequestBody(description = "Der Benutzername und das Kennwort für den Datenbankbenutzer", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = BenutzerKennwort.class))) final BenutzerKennwort kennwort,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			pruefeKennwortAbfrage(conn, kennwort);
			return ApiUtils.getResponse(DBUtilsSchema.checkDBPassword(kennwort));
		}, request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode prüft, ob das angegebene Password für einen Datenbankuser korrekt ist und der Benutzer erweiterte Rechte für
	 * das Anlegen von weiteren Datenbank-Schemata hat.
	 *
	 * @param kennwort    der Username und das Kennwort im json, das überprüft werden soll
	 * @param request     die Informationen zur HTTP-Anfrage
	 *
	 * @return Rückmeldung, ob das angegebene Kennwort korrekt ist
	 */
	@POST
	@Path("/api/schema/root/user/checkrootprivs")
	@Operation(summary = "Prüft, ob das übergebene Kennwort für den Datenbankbenutzer gültig ist.",
			description = "Prüft, ob das übergebene Kennwort für den Datenbankbenutzer gültig ist. Zur Prüfung der Zugangsdaten anderer Benutzer"
					+ " werden die Rechte des privilegierten Datenbankbenutzers benötigt.")
	@ApiResponse(responseCode = "200",
			description = "true, wenn das Kennwort und der Benutzername korrekt sind und der privilegierte Zugriff auf die Datenbank erlaubt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = Boolean.class)))
	@ApiResponse(responseCode = "403",
			description = "Der angemeldete Benutzer darf nur seine eigenen Zugangsdaten prüfen.")
	public Response checkDBPrivPassword(
			@RequestBody(description = "Der Benutzername und das Kennwort für den Datenbankbenutzer", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = BenutzerKennwort.class))) final BenutzerKennwort kennwort,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			pruefeKennwortAbfrage(conn, kennwort);
			return ApiUtils.getResponse(DBUtilsSchema.checkDBRootUser(kennwort));
		}, request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Anlegen eines Schemas mit angegebenem Namen und in der angegebenen Revision.
	 *
	 * @param schemaname    der Name des Schemas, das angelegt werden soll
	 * @param revision      die Revisionsnummer, auf die das Schema angehoben werden soll
	 * @param kennwort      Benutzername und Kennwort mit Root-Rechten
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              Rückmeldung, ob das angegebene Kennwort korrekt ist
	 */
	@POST
	@Path("/api/schema/root/create/{schema}/{revision : \\d+}")
	@Operation(summary = "Erstellt ein neues Schema der angegebenen Revision und dem angegebenen Namen.",
			description = "Erstellt ein neues Schema der angegebenen Revision und dem angegebenen Namen, falls kein Schema mit dem angegebenen Namen bereits existiert.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Anlegen des Schemas",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Es wurde ein nicht erlaubter Schema-Name, Benutzername oder eine ungültige Revision angegeben.")
	@ApiResponse(responseCode = "403", description = "Der angemeldete Benutzer verfügt nicht über die notwendigen Rechte zum Anlegen eines Schemas.")
	@ApiResponse(responseCode = "404", description = "Die Schema-Datenbank konnte nicht geladen werden. Die Server-Konfiguration ist fehlerhaft.")
	@ApiResponse(responseCode = "500",
			description = "Der Datenbankzugriff auf das neue Schema mit dem neuen zugehörigen Admin-Benutzer ist fehlgeschlagen oder das SVWS-Schema mit der Revision konnte nicht angelegt werden.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response createSchema(@PathParam("schema") final String schemaname, @PathParam("revision") final long revision,
			@RequestBody(description = "Der Benutzername und das Kennwort für den administrativen Zugang zum Schema", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = BenutzerKennwort.class))) final BenutzerKennwort kennwort,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			final Logger logger = new Logger();
			logger.copyConsumer(Logger.global());
			final LogConsumerList log = new LogConsumerList();
			logger.addConsumer(log);
			try {
				if (SVWSKonfiguration.get().isLoggingEnabled()) {
					logger.addConsumer(new LogConsumerLogfile("svws_schema_" + schemaname + ".log", true, true));
				}
			} catch (final IOException e) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Fehler beim Erstellen einer Log-Datei für das Schema");
			}

			final long max_revision = SchemaRevisionen.maxRevision.revision;
			long rev = revision;
			if (rev < 0) {
				rev = max_revision;
			}
			if (rev > max_revision) {
				return simpleResponse(Status.BAD_REQUEST, false, log);
			}

			final DBRootManager root_manager = DBRootManager.create(conn);
			if (root_manager == null) {
				return simpleResponse(Status.FORBIDDEN, false, log);
			}

			if (DBRootManager.isReservedSchemaName(schemaname) || !DBDriver.isValidNewSchemaName(schemaname) || (kennwort == null)
					|| DBRootManager.isReservedUserName(kennwort.user) || (kennwort.password == null)) {
				return simpleResponse(Status.BAD_REQUEST, false, log);
			}

			logger.logLn("Prüfe, ob das Schema bereits existiert...");
			logger.modifyIndent(2);
			if (root_manager.dbSchemaExists(schemaname)) {
				logger.logLn("Fehler: Schema ist bereits vorhanden und kann deswegen nicht neu angelegt werden!");
				return simpleResponse(Status.OK, false, log);
			}
			logger.logLn("ist noch nicht vorhanden");
			logger.modifyIndent(-2);

			final DBConfig dbconfig = new DBConfig(PersistenceUnits.SVWS_ROOT, conn.getDBDriver(), conn.getDBLocation(), schemaname, conn.useDBLogin(),
					kennwort.user, kennwort.password, true, true);
			final boolean success = DBSchemaManager.createNewSchema(dbconfig, conn.getUser().getUsername(), conn.getUser().getPassword(), revision, logger);
			return simpleResponse(Status.OK, success, log);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für das Anlegen eines Schemas mit angegebenem Namen und in der aktuellen Revision.
	 *
	 * @param schemaname    der Name des Schemas, das angelegt werden soll
	 * @param kennwort      Benutzername und Kennwort mit Root-Rechten
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Path("/api/schema/root/create/{schema}")
	@Operation(summary = "Erstellt ein neues Schema der aktuellen Revision mit dem angegebenen Namen.",
			description = "Erstellt ein neues Schema der aktuellen Revision mit dem angegebenen Namen, falls keines mit dem angegebenen Namen bereits existiert.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Anlegen des Schemas",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Es wurde ein nicht erlaubter Schema-Name oder Benutzername angegeben.")
	@ApiResponse(responseCode = "403", description = "Der angemeldete Benutzer verfügt nicht über die notwendigen Rechte zum Anlegen eines Schemas.")
	@ApiResponse(responseCode = "404", description = "Die Schema-Datenbank konnte nicht geladen werden. Die Server-Konfiguration ist fehlerhaft.")
	@ApiResponse(responseCode = "500",
			description = "Der Datenbankzugriff auf das neue Schema mit dem neuen zugehörigen Admin-Benutzer ist fehlgeschlagen oder das SVWS-Schema mit der aktuellen Revision konnte nicht angelegt werden.")
	public Response createSchemaCurrent(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Der Benutzername und das Kennwort für den administrativen Zugang zum Schema", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = BenutzerKennwort.class))) final BenutzerKennwort kennwort,
			@Context final HttpServletRequest request) {
		return createSchema(schemaname, -1, kennwort, request);
	}



	/**
	 * Die OpenAPI-Methode für das Löschen eines Schemas mit angegebenem Namen, wenn es existiert.
	 *
	 * @param schemaname    der Name des Schemas, das gelöscht werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Path("/api/schema/root/destroy/{schema}")
	@Operation(summary = "Entfernt das bestehende Schema mit dem angegebenen Namen.",
			description = "Entfernt das Schema mit dem angegebenen Namen, falls es existiert.")
	@ApiResponse(responseCode = "204", description = "Das Schema wurde gelöscht oder es existiert kein Schema mit dem angegebenen Namen.")
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht gelöscht werden.")
	@ApiResponse(responseCode = "404", description = "Das Schema konnte nicht gelöscht werden.")
	public Response destroySchema(@PathParam("schema") final String schemaname, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			// Erzeuge einen Root-Manager zum Löschen des Schemas
			final DBRootManager root_manager = DBRootManager.create(conn);
			if (root_manager == null) {
				return new ApiOperationException(Status.FORBIDDEN).getResponse();
			}

			// Prüfe ob das Schema existiert und lösche das Schema mit dem Root-Manager
			if (!root_manager.dropDBSchemaIfExists(schemaname)) {
				return new ApiOperationException(Status.NOT_FOUND).getResponse();
			}

			return Response.status(Status.NO_CONTENT).build();
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Setzen des Flags, ob ein Schema deaktiviert wurde oder nicht.
	 * Der angemeldete Datenbankbenutzer muss dafür privilegierte Rechte für die Bearbeitung der
	 * SVWS-Konfiguration haben.
	 *
	 * @param schemaname    der Name des Schemas, dessen Flag angepasst werden soll
	 * @param state         der Status, auf den das Schema gesetzt werden soll (1=deaktiviert, 0=aktiv)
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Path("/api/schema/root/schema/{schema}/deactivated/{state: [0-1]}")
	@Operation(summary = "Setzt das Flag, ob das Schema mit dem angegebenen Namen in der SVWS-Konfiguration deaktiviert ist.",
			description = "Setzt das Flag, ob das Schema mit dem angegebenen Namen in der SVWS-Konfiguration deaktiviert ist, insofern der angemeldete Benutzer"
					+ " die benötigten Rechte besitzt.")
	@ApiResponse(responseCode = "204", description = "Das Flag des Schemas wurde erfolgreich angepasst.")
	@ApiResponse(responseCode = "400", description = "Der Schema-Name darf nicht null oder leer sein.")
	@ApiResponse(responseCode = "403", description = "Das Flag des Schemas darf nicht angepasst werden.")
	@ApiResponse(responseCode = "404", description = "Das Schema ist in der Konfiguration nicht vorhanden.")
	public Response deactivateSchema(@PathParam("schema") final String schemaname, @PathParam("state") final int state,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			// Prüfe, ob der Datenbank-Benutzer privilegiert ist
			if (!conn.isPrivilegedDatabaseUser()) {
				throw new ApiOperationException(Status.FORBIDDEN);
			}

			// Prüfe, ob der Schema-Name gültig ist
			if ((schemaname == null) || schemaname.isBlank()) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Der Schema-Name darf nicht null oder leer sein.");
			}

			// Prüfe, ob das Schema in der Konfiguration vorhanden ist oder nicht
			final SVWSKonfiguration config = SVWSKonfiguration.get();
			final String schemanameConfig = config.getSchemanameCaseConfig(schemaname);
			if (schemanameConfig == null) {
				throw new ApiOperationException(Status.NOT_FOUND,
						"Das Schema mit dem Namen %s konnte in der Konfiguration nicht gefunden werden.".formatted(schemaname));
			}
			final boolean success = (state == 1)
					? config.deactivateSchema(schemanameConfig)
					: config.activateSchema(schemanameConfig);
			if (!success) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Der Status konnte nicht angepasst werden.");
			}
			return Response.status(Status.NO_CONTENT).build();
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer MDB in ein Schema mit angegebenen Namen.
	 *
	 * @param multipart     Daten der MDB, MDB-Datenbankkennwort, DB-Username und Passwort
	 * @param schemaname    Name des Schemas, in das hinein migriert werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Path("/api/schema/root/migrate/mdb/{schema}")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. Sollte "
					+ "ein Schema mit dem Namen bereits bestehen, so wird es ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der Access-MDB-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	public Response migrateMDB2Schema(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die MDB-Datei", required = true,
					content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA)) @MultipartForm final DBMultipartBody multipart,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			final Logger logger = new Logger();
			logger.copyConsumer(Logger.global());
			final LogConsumerList log = new LogConsumerList();
			logger.addConsumer(log);
			try {
				if (SVWSKonfiguration.get().isLoggingEnabled()) {
					logger.addConsumer(new LogConsumerLogfile("svws_schema_" + schemaname + ".log", true, true));
				}
			} catch (final IOException e) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Fehler beim Erstellen einer Log-Datei für das Schema");
			}

			// Prüfe den Namen des Ziel-Schemas, bevor etwas angelegt oder gelöscht wird
			final Response fehlerZielSchema = pruefeZielSchema(schemaname, logger, log);
			if (fehlerZielSchema != null) {
				return fehlerZielSchema;
			}
			final Response fehlerZielBenutzer = pruefeZielBenutzer(multipart.schemaUsername, multipart.schemaUserPassword, logger, log);
			if (fehlerZielBenutzer != null) {
				return fehlerZielBenutzer;
			}
			if (multipart.database == null) {
				logger.logLn("Es wurde keine Datenbank übergeben. Es wurden keine Daten verändert.");
				return simpleResponse(Status.BAD_REQUEST, false, log);
			}

			try (APITempDBFile mdb = new APITempDBFile(DBDriver.MDB, conn.getDBSchema(), logger, log, multipart.database, true)) {
				logger.logLn("Migriere in die " + conn.getDBDriver() + "-Datenbank unter " + conn.getDBLocation() + ":");
				logger.logLn(2, "- verwende den root-benutzer: " + conn.getUser().getUsername());
				logger.logLn(2, "- erstelle das DB-Schema: " + schemaname);
				logger.logLn(2, "- erstelle den Benutzer \"" + multipart.schemaUsername + "\" für den administrativen Zugriff auf das DB-Schema.");

				final DBConfig srcConfig = mdb.getConfig();
				final DBConfig tgtConfig = new DBConfig(PersistenceUnits.SVWS_DB, conn.getDBDriver(), conn.getDBLocation(), schemaname, false,
						multipart.schemaUsername, multipart.schemaUserPassword, true, true);
				try {
					if (!DBMigrationManager.migrate(srcConfig, tgtConfig, conn.getUser().getUsername(), conn.getUser().getPassword(), -1, false, null, logger)) {
						logger.logLn(LogLevel.ERROR, 2, "Fehler bei der Migration (driver='" + tgtConfig.getDBDriver() + "', location='" + tgtConfig.getDBLocation()
								+ "', user='" + tgtConfig.getUsername() + "')");
						return simpleResponse(Status.INTERNAL_SERVER_ERROR, false, log);
					}
				} catch (@SuppressWarnings("unused") final DBSourceException e) {
					return simpleResponse(Status.BAD_REQUEST, false, log);
				}
			}

			logger.logLn("Migration abgeschlossen.");
			return simpleResponse(Status.OK, true, log);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer MDB in ein Schema mit angegebenen Namen mithilfe eines Framed Streams.
	 *
	 * @param is            die Daten der MDB, MDB-Datenbankkennwort, DB-Username und Passwort
	 * @param schemaname    Name des Schemas, in das hinein migriert werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Consumes(MediaType.APPLICATION_OCTET_STREAM)
	@Path("/api/schema/root/migrate/mdb/{schema}/v2")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. Sollte "
					+ "ein Schema mit dem Namen bereits bestehen, so wird es ersetzt. Es wird ein Framed Octet-Stream mit Metadaten bestehend aus einem 4 Byte Längenpräfix (BigEndian) und eine JSON-String dieser Länge verwendet.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der Access-MDB-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "413", description = "Die hochgeladene Datei ist zu groß und überschreitet das Limit.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMDB2SchemaFramedPayload(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die MDB-Datei", required = true, content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM,
					schema = @Schema(type = "string", format = "binary"))) final InputStream is,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			final Logger logger = new Logger();
			logger.copyConsumer(Logger.global());
			final LogConsumerList log = new LogConsumerList();
			logger.addConsumer(log);
			try {
				if (SVWSKonfiguration.get().isLoggingEnabled()) {
					logger.addConsumer(new LogConsumerLogfile("svws_schema_" + schemaname + ".log", true, true));
				}
			} catch (final IOException e) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Fehler beim Erstellen einer Log-Datei für das Schema");
			}

			// Prüfe den Namen des Ziel-Schemas, bevor etwas angelegt oder gelöscht wird
			final Response fehlerZielSchema = pruefeZielSchema(schemaname, logger, log);
			if (fehlerZielSchema != null) {
				return fehlerZielSchema;
			}

			// die maximale Größe einer Datenbank (1GB)
			final long maxSize = 1024L * 1024 * 1024;
			logger.logLn("Migriere in die " + conn.getDBDriver() + "-Datenbank unter " + conn.getDBLocation() + ":");
			logger.logLn(2, "- verwende den root-benutzer: " + conn.getUser().getUsername());
			try (FramedPayload<BenutzerKennwort> payload =
					FramedStreamParser.parse(logger, log, is, BenutzerKennwort.class, maxSize, conn.getDBSchema(), DBDriver.MDB.getFileSuffix())) {
				final Response fehlerZielBenutzer = pruefeZielBenutzer(payload.metadata().user, payload.metadata().password, logger, log);
				if (fehlerZielBenutzer != null) {
					return fehlerZielBenutzer;
				}
				logger.logLn(2, "- erstelle das DB-Schema: " + schemaname);
				logger.logLn(2, "- erstelle den Benutzer \"" + payload.metadata().user + "\" für den administrativen Zugriff auf das DB-Schema.");


				final DBConfig srcConfig =
						new DBConfig(PersistenceUnits.SVWS_DB, DBDriver.MDB, payload.path().toString(), "PUBLIC", false, "admin", null, true, false);
				final DBConfig tgtConfig = new DBConfig(PersistenceUnits.SVWS_DB, conn.getDBDriver(), conn.getDBLocation(), schemaname, false,
						payload.metadata().user, payload.metadata().password, true, true);
				try {
					if (!DBMigrationManager.migrate(srcConfig, tgtConfig, conn.getUser().getUsername(), conn.getUser().getPassword(), -1, false, null, logger)) {
						logger.logLn(LogLevel.ERROR, 2, "Fehler bei der Migration (driver='" + tgtConfig.getDBDriver() + "', location='" + tgtConfig.getDBLocation()
								+ "', user='" + tgtConfig.getUsername() + "')");
						return simpleResponse(Status.INTERNAL_SERVER_ERROR, false, log);
					}
				} catch (@SuppressWarnings("unused") final DBSourceException e) {
					return simpleResponse(Status.BAD_REQUEST, false, log);
				}
			}
			logger.logLn("Migration abgeschlossen.");
			return simpleResponse(Status.OK, true, log);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für den Import einer SQLite-Datenbank in ein Schema mit dem angegebenen Namen.
	 * Die Datenbank kann auch als ZIP-Datei übergeben werden, die genau eine SQLite-Datei enthält.
	 *
	 * @param multipart     SQLite-Datenbank (oder ZIP-Datei) im Binärformat, DB-Username und Passwort für das neue Schema
	 * @param schemaname    Name des Schemas, in das hinein migriert werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Path("/api/schema/root/import/sqlite/{schema}")
	@Operation(summary = "Importiert die übergebene SQLite-Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Importiert die übergebene SQLite-Datenbank in das Schema mit dem angegebenen Namen. Sollte "
					+ "ein Schema mit dem Namen bereits bestehen, so wird es ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Import der SQLite-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht importiert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei dem Import der SQLite-Datenbank mit dem Log des fehlgeschlagenen Imports.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response importSQLite2Schema(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die SQLite-Datei", required = true,
					content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA)) @MultipartForm final DBMultipartBody multipart,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			final Logger logger = new Logger();
			logger.copyConsumer(Logger.global());
			final LogConsumerList log = new LogConsumerList();
			logger.addConsumer(log);
			try {
				if (SVWSKonfiguration.get().isLoggingEnabled()) {
					logger.addConsumer(new LogConsumerLogfile("svws_schema_" + schemaname + ".log", true, true));
				}
			} catch (final IOException e) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Fehler beim Erstellen einer Log-Datei für das Schema");
			}

			// Prüfe den Namen des Ziel-Schemas, bevor etwas angelegt oder gelöscht wird
			final Response fehlerZielSchema = pruefeZielSchema(schemaname, logger, log);
			if (fehlerZielSchema != null) {
				return fehlerZielSchema;
			}
			final Response fehlerZielBenutzer = pruefeZielBenutzer(multipart.schemaUsername, multipart.schemaUserPassword, logger, log);
			if (fehlerZielBenutzer != null) {
				return fehlerZielBenutzer;
			}

			// Entpacke ggf. die SQLite-Datei aus einer ZIP-Datei und erstelle daraus temporär eine SQLite-Datei
			final byte[] sqliteData = DataSQLite.getSQLiteData(multipart.database);
			try (APITempDBFile sqlite = new APITempDBFile(DBDriver.SQLITE, conn.getDBSchema(), logger, log, sqliteData, true)) {
				logger.logLn("Importiere in die " + conn.getDBDriver() + "-Datenbank unter " + conn.getDBLocation() + ":");
				logger.logLn(2, "- verwende den root-benutzer: " + conn.getUser().getUsername());
				logger.logLn(2, "- erstelle das DB-Schema: " + schemaname);
				logger.logLn(2, "- erstelle den Benutzer \"" + multipart.schemaUsername + "\" für den administrativen Zugriff auf das DB-Schema.");

				final long maxUpdateRevision = -1;
				final DBConfig srcConfig = sqlite.getConfig();
				final DBConfig tgtConfig = new DBConfig(PersistenceUnits.SVWS_ROOT, conn.getDBDriver(), conn.getDBLocation(), schemaname, false,
						multipart.schemaUsername, multipart.schemaUserPassword, true, true);

				try {
					logger.log(2, "-> Verbinde zur Quell-Datenbank...");
					final Benutzer srcUser = Benutzer.create(srcConfig);
					try (DBEntityManager srcConn = srcUser.getEntityManager()) {
						if (srcConn == null) {
							logger.logLn(0, " [Fehler]");
							throw new DBException("Fehler beim Verbinden zur SQLite-Export-Datenbank");
						}
						logger.logLn(0, " [OK]");

						final DBSchemaManager srcManager = DBSchemaManager.create(srcConn, true, logger);
						logger.modifyIndent(2);
						if (!srcManager.backup.importDB(tgtConfig, conn.getUser().getUsername(), conn.getUser().getPassword(), maxUpdateRevision, false,
								logger)) {
							return simpleResponse(Status.INTERNAL_SERVER_ERROR, false, log);
						}
						logger.modifyIndent(-2);
					}
				} catch (@SuppressWarnings("unused") final DBException e) {
					// Die Quell-Datenbank kann nicht verwendet werden, das Ziel-Schema wurde nicht verändert
					return simpleResponse(Status.BAD_REQUEST, false, log);
				}
			}

			logger.logLn("Import abgeschlossen.");
			return simpleResponse(Status.OK, true, log);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer bestehenden MariaDB in ein Schema mit angegebenen Namen.
	 *
	 * @param dbMigrationInfos   Zugangsdaten zur MariaDB, Name des Schemas, das angelegt werden soll, Schema-Username und Passwort
	 * @param schemaname         Name des Schemas, in das hinein migriert werden soll
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return                   Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Path("/api/schema/root/migrate/mariadb/{schema}")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. Sollte "
					+ "ein Schema mit dem Namen bereits bestehen, so wird es ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MariaDB-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMariaDB2Schema(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = MigrateBody.class))) final MigrateBody dbMigrationInfos,
			@Context final HttpServletRequest request) {
		return migrate2Schema(schemaname, DBDriver.MARIA_DB, dbMigrationInfos, request, null);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren aus einer Schild2-MariaDB-Datenbank
	 * in ein Schema mit angegebenen Namen, wobei nur Daten für die angegebene Schulnummer
	 * übertragen werden.
	 *
	 * @param dbMigrationInfos   Zugangsdaten zur MariaDB, Name des Schemas, das angelegt werden soll, Schema-Username und Passwort
	 * @param schemaname         Name des Schemas, in das hinein migriert werden soll
	 * @param request            die Informationen zur HTTP-Anfrage
	 * @param schulnummer        die Schulnummer, für die die Migration durchgeführt wird.
	 *
	 * @return                   Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Path("/api/schema/root/migrate/mariadb/{schema}/{schulnummer:\\d{6}}")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. Sollte "
					+ "ein Schema mit dem Namen bereits bestehen, so wird es ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MariaDB-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMariaDB2SchemaSchulnummer(@PathParam("schema") final String schemaname, @PathParam("schulnummer") final int schulnummer,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = MigrateBody.class))) final MigrateBody dbMigrationInfos,
			@Context final HttpServletRequest request) {
		return migrate2Schema(schemaname, DBDriver.MARIA_DB, dbMigrationInfos, request, schulnummer);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer bestehenden MySQL in ein Schema mit angegebenen Namen.
	 *
	 * @param dbMigrationInfos   Zugangsdaten zur MySQL, Name des Schemas, das angelegt werden soll, Schema-Username und Passwort
	 * @param schemaname         Name des Schemas, in das hinein migriert werden soll
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return                   Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Path("/api/schema/root/migrate/mysql/{schema}")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. Sollte "
					+ "ein Schema mit dem Namen bereits bestehen, so wird es ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MySQL-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMySQL2Schema(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = MigrateBody.class))) final MigrateBody dbMigrationInfos,
			@Context final HttpServletRequest request) {
		return migrate2Schema(schemaname, DBDriver.MYSQL, dbMigrationInfos, request, null);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren aus einer Schild2-MySQL-Datenbank
	 * in ein Schema mit angegebenen Namen, wobei nur Daten für die angegebene Schulnummer
	 * übertragen werden.
	 *
	 * @param dbMigrationInfos   Zugangsdaten zur MySQL, Name des Schemas, das angelegt werden soll, Schema-Username und Passwort
	 * @param schemaname         Name des Schemas, in das hinein migriert werden soll
	 * @param request            die Informationen zur HTTP-Anfrage
	 * @param schulnummer        die Schulnummer, für die die Migration durchgeführt wird.
	 *
	 * @return                   Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Path("/api/schema/root/migrate/mysql/{schema}/{schulnummer:\\d{6}}")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. Sollte "
					+ "ein Schema mit dem Namen bereits bestehen, so wird es ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MySQL-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMySQL2SchemaSchulnummer(@PathParam("schema") final String schemaname, @PathParam("schulnummer") final int schulnummer,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = MigrateBody.class))) final MigrateBody dbMigrationInfos,
			@Context final HttpServletRequest request) {
		return migrate2Schema(schemaname, DBDriver.MYSQL, dbMigrationInfos, request, schulnummer);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer bestehenden MSSQL in ein Schema mit angegebenen Namen.
	 *
	 * @param dbMigrationInfos   Zugangsdaten zur MSSQL, Name des Schemas, das angelegt werden soll, Schema-Username und Passwort
	 * @param schemaname         Name des Schemas, in das hinein migriert werden soll
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return                   Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Path("/api/schema/root/migrate/mssql/{schema}")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. Sollte "
					+ "ein Schema mit dem Namen bereits bestehen, so wird es ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MS-SQL-Server-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMSSQL2Schema(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = MigrateBody.class))) final MigrateBody dbMigrationInfos,
			@Context final HttpServletRequest request) {
		return migrate2Schema(schemaname, DBDriver.MSSQL, dbMigrationInfos, request, null);
	}



	/**
	 * Die OpenAPI-Methode für das Migrieren aus einer Schild2-MSSQL-Datenbank
	 * in ein Schema mit angegebenen Namen, wobei nur Daten für die angegebene Schulnummer
	 * übertragen werden.
	 *
	 * @param dbMigrationInfos   Zugangsdaten zur MSSQL, Name des Schemas, das angelegt werden soll, Schema-Username und Passwort
	 * @param schemaname         Name des Schemas, in das hinein migriert werden soll
	 * @param request            die Informationen zur HTTP-Anfrage
	 * @param schulnummer        die Schulnummer, für die die Migration durchgeführt wird.
	 *
	 * @return                   Rückmeldung, ob die Operation erfolgreich war
	 */
	@POST
	@Path("/api/schema/root/migrate/mssql/{schema}/{schulnummer:\\d{6}}")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. Sollte "
					+ "ein Schema mit dem Namen bereits bestehen, so wird es ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MS-SQL-Server-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMSSQL2SchemaSchulnummer(@PathParam("schema") final String schemaname, @PathParam("schulnummer") final int schulnummer,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = MigrateBody.class))) final MigrateBody dbMigrationInfos,
			@Context final HttpServletRequest request) {
		return migrate2Schema(schemaname, DBDriver.MSSQL, dbMigrationInfos, request, schulnummer);
	}



	/**
	 * Führt eine Migration in das angegebene Ziel-Schema mit den übergebenen Migrations-Informationen durch.
	 *
	 * @param schemaname         der Name des Ziel-Schemas, in welches migriert wird
	 * @param srcDbDriver        das DBMS der Quell-Datenbank
	 * @param dbMigrationInfos   die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration
	 * @param request            der HTTP-Request
	 * @param schulnummer        die Schulnummer, für die die Migration durchgeführt wird oder null, falls keine Filterung bezüglich
	 *                           der Schulnummer erfolgen soll
	 *
	 * @return die Antwort auf die Migrationsanfrage, mit der Information, ob die Migration erfolgreich war oder nicht und dem Log zur Migration
	 */
	private static Response migrate2Schema(final String schemaname, final DBDriver srcDbDriver, final MigrateBody dbMigrationInfos,
			@Context final HttpServletRequest request, final Integer schulnummer) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			final Logger logger = new Logger();
			logger.copyConsumer(Logger.global());
			final LogConsumerList log = new LogConsumerList();
			logger.addConsumer(log);
			try {
				if (SVWSKonfiguration.get().isLoggingEnabled()) {
					logger.addConsumer(new LogConsumerLogfile("svws_schema_" + schemaname + ".log", true, true));
				}
			} catch (final IOException e) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Fehler beim Erstellen einer Log-Datei für das Schema");
			}

			// Prüfe das angegebene Datenbanksystem für die Quelldatenbank
			switch (srcDbDriver) {
				case MARIA_DB, MSSQL, MYSQL:
					logger.logLn("Es wird aus dem Datenbankformat '" + srcDbDriver + "' migriert.");
					break;
				case MDB, SQLITE:
				default:
					logger.logLn("Eine Migration aus dem angegebenen Datenbankformat '" + srcDbDriver + "' wird über diese Schnittstelle nicht unterstützt.");
					return simpleResponse(Status.BAD_REQUEST, false, log);
			}

			// Prüfe die Verbindungsdaten der Quell-Datenbank und den Namen des Ziel-Schemas
			if (dbMigrationInfos == null) {
				logger.logLn("Es sind keine Verbindungsdaten angegeben.");
				return simpleResponse(Status.BAD_REQUEST, false, log);
			}
			if (!srcDbDriver.isValidConnection(dbMigrationInfos.srcLocation, dbMigrationInfos.srcSchema)) {
				logger.logLn("Der Ort oder der Schema-Name der Quell-Datenbank ist ungültig.");
				return simpleResponse(Status.BAD_REQUEST, false, log);
			}
			final Response fehlerZielSchema = pruefeZielSchema(schemaname, logger, log);
			if (fehlerZielSchema != null) {
				return fehlerZielSchema;
			}
			final Response fehlerZielBenutzer = pruefeZielBenutzer(dbMigrationInfos.schemaUsername, dbMigrationInfos.schemaUserPassword, logger, log);
			if (fehlerZielBenutzer != null) {
				return fehlerZielBenutzer;
			}

			logger.logLn("Migriere in die " + conn.getDBDriver() + "-Datenbank unter " + conn.getDBLocation() + ":");
			logger.logLn(2, "- verwende den root-benutzer: " + conn.getUser().getUsername());
			logger.logLn(2, "- erstelle das DB-Schema: " + schemaname);
			logger.logLn(2, "- erstelle den Benutzer \"" + dbMigrationInfos.schemaUsername + "\" für den administrativen Zugriff auf das DB-Schema.");

			final DBConfig srcConfig = new DBConfig(PersistenceUnits.SVWS_DB, srcDbDriver, dbMigrationInfos.srcLocation, dbMigrationInfos.srcSchema, false,
					dbMigrationInfos.srcUsername, dbMigrationInfos.srcPassword, true, false);
			final DBConfig tgtConfig = new DBConfig(PersistenceUnits.SVWS_DB, conn.getDBDriver(), conn.getDBLocation(), schemaname, false,
					dbMigrationInfos.schemaUsername, dbMigrationInfos.schemaUserPassword, true, true);
			try {
				if (!DBMigrationManager.migrate(srcConfig, tgtConfig, conn.getUser().getUsername(), conn.getUser().getPassword(), -1, false, schulnummer, logger)) {
					logger.logLn(LogLevel.ERROR, 2, "Fehler bei der Migration (driver='" + tgtConfig.getDBDriver() + "', location='" + tgtConfig.getDBLocation()
							+ "', user='" + tgtConfig.getUsername() + "')");
					return simpleResponse(Status.INTERNAL_SERVER_ERROR, false, log);
				}
			} catch (@SuppressWarnings("unused") final DBSourceException e) {
				return simpleResponse(Status.BAD_REQUEST, false, log);
			}

			logger.logLn("Migration abgeschlossen.");
			return simpleResponse(Status.OK, true, log);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für den Export einer SQLite-Datenbank aus einem Schema. Der Aufruf erfordert
	 * einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname    Name des Schemas, welches exportiert werden soll.
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return Die SQLite-Datenbank
	 */
	@GET
	@Produces("application/vnd.sqlite3")
	@Path("/api/schema/export/{schema}/sqlite")
	@Operation(summary = "Exportiert das angegebene Schema in eine neu erstellte SQLite-Datenbank.",
			description = "Exportiert das angegebene Schema in eine neu erstellte SQLite-Datenbank. Der Aufruf erfordert "
					+ "einen Datenbank-Benutzer mit den entsprechenden Rechten.")
	@ApiResponse(responseCode = "200", description = "Der Export der SQLite-Datenbank",
			content = @Content(mediaType = "application/vnd.sqlite3", schema = @Schema(type = "string", format = "binary", description = "Die SQLite-Datei")))
	@ApiResponse(responseCode = "400", description = "Das Schema ist kein gültiges SVWS-Schema.")
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht exportiert werden.")
	public Response exportSQLiteFrom(@PathParam("schema") final String schemaname, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> DataSQLite.exportSQLite(conn, schemaname), request,
				ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für den Export einer ZIP-Datei aus einem Schema. Der Aufruf erfordert
	 * einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname    Name des Schemas, welches exportiert werden soll.
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return Die ZIP-Datei der SQLite-Datei
	 */
	@GET
	@Produces("application/zip")
	@Path("/api/schema/export/{schema}/zip")
	@Operation(summary = "Exportiert das angegebene Schema in eine ZIP-Datei.",
			description = "Exportiert das angegebene Schema in eine ZIP-Datei. Der Aufruf erfordert "
					+ "einen Datenbank-Benutzer mit den entsprechenden Rechten.")
	@ApiResponse(responseCode = "200", description = "Der Export der ZIP-Datei der SQLite-Datenbank",
			content = @Content(mediaType = "application/zip", schema = @Schema(type = "string", format = "binary", description = "Die ZIP-Datei")))
	@ApiResponse(responseCode = "400", description = "Das Schema ist kein gültiges SVWS-Schema.")
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht exportiert werden.")
	public Response exportZipFrom(@PathParam("schema") final String schemaname, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> DataSQLite.exportZip(conn, schemaname), request,
				ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für den Import einer SQLite-Datenbank aus dem angegebenen Schema. Der Aufruf erfordert
	 * einen Datenbank-Benutzer mit den entsprechenden Rechten. Die existierenden Daten in diesem Schema werden dabei entfernt
	 * und durch die Daten der SQLite-Datenbank ersetzt.
	 *
	 * @param schemaname    Name des Schemas, auf welches die Abfrage ausgeführt wird und in das importiert werden soll
	 * @param multipart     Die SQLite-Datenbank
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Path("/api/schema/import/{schema}/sqlite")
	@Operation(summary = "Importiert die übergebene Datenbank in dieses Schema.",
			description = "Importiert die übergebene Datenbank in dieses Schema. Das "
					+ "Schema wird dabei zunächst geleert und vorhandene Daten gehen dabei verloren.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Importieren der SQLite-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "500", description = "Fehler beim Importieren mit dem Log des fehlgeschlagenen Imports.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "In das Schema darf nicht importiert werden.")
	public Response importSQLiteInto(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die SQLite-Datenbank-Datei", required = true,
					content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA)) @MultipartForm final DBMultipartBodyDataOnly multipart,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			return DataSQLite.importSQLite(conn, multipart.database);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer MDB in das angegebene Schema. Die existierenden Daten in diesem Schema
	 * werden dabei entfernt. Der Aufruf erfordert einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname    Name des Schemas, auf welches die Abfrage ausgeführt wird und in das hinein migriert werden soll
	 * @param multipart     die Daten der MDB und das zugehörige Datenbankkennwort
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Path("/api/schema/migrate/{schema}/mdb")
	@Operation(summary = "Migriert die übergebene Datenbank in das angegebene Schema.",
			description = "Migriert die übergebene Datenbank in das angegebene Schema. Das "
					+ "Schema wird dabei geleert und vorhandene Daten gehen dabei verloren.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der Access-MDB-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	public Response migrateMDBInto(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die MDB-Datei", required = true,
					content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA)) @MultipartForm final DBMultipartBodyDataOnly multipart,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			return DataMigration.migrateMDB(conn, multipart.database);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer MDB in das angegebene Schema. Die existierenden Daten in diesem Schema
	 * werden dabei entfernt. Der Aufruf erfordert einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname    Name des Schemas, auf welches die Abfrage ausgeführt wird und in das hinein migriert werden soll
	 * @param data          die MDB-Datei
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Consumes(MediaType.APPLICATION_OCTET_STREAM)
	@Path("/api/schema/migrate/{schema}/mdb/v2")
	@Operation(summary = "Migriert die übergebene Datenbank in das angegebene Schema.",
			description = "Migriert die übergebene Datenbank in das angegebene Schema. Das "
					+ "Schema wird dabei geleert und vorhandene Daten gehen dabei verloren. Es wird ein Octet-Stream verwendet.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der Access-MDB-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "413", description = "Die hochgeladene Datei ist zu groß und überschreitet das Limit.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMDBIntoPayload(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die MDB-Datei", required = true, content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM,
			schema = @Schema(type = "string", format = "binary"))) final byte[] data,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			return DataMigration.migrateMDB(conn, data);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer bestehenden MariaDB in ein Schema mit angegebenen Namen.
	 * Die existierenden Daten in diesem Schema werden dabei entfernt.
	 * Der Aufruf erfordert einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname         Name des Schemas, auf welches die Abfrage ausgeführt wird und in das hinein migriert werden soll
	 * @param verbindungsdaten   Die Verbindungsdaten zur MariaDB
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return die Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Path("/api/schema/migrate/{schema}/mariadb")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. "
					+ "Die Daten in diesem Schema werden ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MariaDB-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMariaDBInto(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = DatenbankVerbindungsdaten.class))) final DatenbankVerbindungsdaten verbindungsdaten,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			return DataMigration.migrateDBMS(conn, DBDriver.MARIA_DB, verbindungsdaten, null);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer bestehenden MariaDB in das angegebene Schema,
	 * wobei nur Daten für die angegebene Schulnummer übertragen werden.
	 * Die existierenden Daten in diesem Schema werden dabei entfernt.
	 * Der Aufruf erfordert einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname         Name des Schemas, auf welches die Abfrage ausgeführt wird und in das hinein migriert werden soll
	 * @param verbindungsdaten   Die Verbindungsdaten zur MariaDB
	 * @param schulnummer        die Schulnummer, für die die Migration durchgeführt wird.
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return die Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Path("/api/schema/migrate/{schema}/mariadb/{schulnummer:\\d{6}}")
	@Operation(summary = "Migriert die Daten für die übergebene Schulnummer aus der übergebenen Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die Daten für die übergebene Schulnummer aus der übergebenen Datenbank in das Schema mit dem angegebenen Namen. "
					+ "Die Daten in diesem Schema werden ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MariaDB-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMariaDBSchulnummerInto(@PathParam("schema") final String schemaname,
			@PathParam("schulnummer") final int schulnummer,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = DatenbankVerbindungsdaten.class))) final DatenbankVerbindungsdaten verbindungsdaten,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			return DataMigration.migrateDBMS(conn, DBDriver.MARIA_DB, verbindungsdaten, schulnummer);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer bestehenden MySQL-Datenbank in das angegebene Schema.
	 * Die existierenden Daten in diesem Schema werden dabei entfernt.
	 * Der Aufruf erfordert einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname         Name des Schemas, auf welches die Abfrage ausgeführt wird und in das hinein migriert werden soll
	 * @param verbindungsdaten   Die Verbindungsdaten zur MySQL-Datenbank
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return die Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Path("/api/schema/migrate/{schema}/mysql")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. "
					+ "Die Daten in diesem Schema werden ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MySQL-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMySqlInto(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = DatenbankVerbindungsdaten.class))) final DatenbankVerbindungsdaten verbindungsdaten,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			return DataMigration.migrateDBMS(conn, DBDriver.MYSQL, verbindungsdaten, null);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer bestehenden MySQL-Datenbank in das angegebene Schema,
	 * wobei nur Daten für die angegebene Schulnummer übertragen werden.
	 * Die existierenden Daten in diesem Schema werden dabei entfernt.
	 * Der Aufruf erfordert einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname         Name des Schemas, auf welches die Abfrage ausgeführt wird und in das hinein migriert werden soll
	 * @param verbindungsdaten   Die Verbindungsdaten zur MySQL-Datenbank
	 * @param schulnummer        die Schulnummer, für die die Migration durchgeführt wird.
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return die Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Path("/api/schema/migrate/{schema}/mysql/{schulnummer:\\d{6}}")
	@Operation(summary = "Migriert die Daten für die übergebene Schulnummer aus der übergebenen Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die Daten für die übergebene Schulnummer aus der übergebenen Datenbank in das Schema mit dem angegebenen Namen. "
					+ "Die Daten in diesem Schema werden ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der MySQL-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMySqlSchulnummerInto(@PathParam("schema") final String schemaname,
			@PathParam("schulnummer") final int schulnummer,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = DatenbankVerbindungsdaten.class))) final DatenbankVerbindungsdaten verbindungsdaten,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			return DataMigration.migrateDBMS(conn, DBDriver.MYSQL, verbindungsdaten, schulnummer);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer bestehenden SQL-Server-Datenbank in das angegebene Schema.
	 * Die existierenden Daten in diesem Schema werden dabei entfernt.
	 * Der Aufruf erfordert einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname         Name des Schemas, auf welches die Abfrage ausgeführt wird und in das hinein migriert werden soll
	 * @param verbindungsdaten   Die Verbindungsdaten zur SQL-Server-Datenbank
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return die Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Path("/api/schema/migrate/{schema}/mssql")
	@Operation(summary = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die übergebene Datenbank in das Schema mit dem angegebenen Namen. "
					+ "Die Daten in diesem Schema werden ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der SQL-Server-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMsSqlServerInto(@PathParam("schema") final String schemaname,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = DatenbankVerbindungsdaten.class))) final DatenbankVerbindungsdaten verbindungsdaten,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			return DataMigration.migrateDBMS(conn, DBDriver.MSSQL, verbindungsdaten, null);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Migrieren einer bestehenden SQL-Server-Datenbank in ein Schema mit angegebenen Namen,
	 * wobei nur Daten für die angegebene Schulnummer übertragen werden.
	 * Die existierenden Daten in diesem Schema werden dabei entfernt.
	 * Der Aufruf erfordert einen Datenbank-Benutzer mit den entsprechenden Rechten.
	 *
	 * @param schemaname         Name des Schemas, auf welches die Abfrage ausgeführt wird und in das hinein migriert werden soll
	 * @param verbindungsdaten   Die Verbindungsdaten zur SQL-Server-Datenbank
	 * @param schulnummer        die Schulnummer, für die die Migration durchgeführt wird.
	 * @param request            die Informationen zur HTTP-Anfrage
	 *
	 * @return die Rückmeldung, ob die Operation erfolgreich war mit dem Log der Operation
	 */
	@POST
	@Path("/api/schema/migrate/{schema}/mssql/{schulnummer:\\d{6}}")
	@Operation(summary = "Migriert die Daten für die übergebene Schulnummer aus der übergebenen Datenbank in das Schema mit dem angegebenen Namen.",
			description = "Migriert die Daten für die übergebene Schulnummer aus der übergebenen Datenbank in das Schema mit dem angegebenen Namen. "
					+ "Die Daten in diesem Schema werden ersetzt.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Migrieren der SQL-Server-Datenbank",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Die Quell-Datenbank ist ungültig oder nicht erreichbar oder eine Angabe ist fehlerhaft. Das Ziel-Schema wurde nicht verändert.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Das Schema darf nicht migriert werden.")
	@ApiResponse(responseCode = "500", description = "Fehler bei der Migration mit dem Log der fehlgeschlagenen Migration.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response migrateMsSqlServerSchulnummerInto(@PathParam("schema") final String schemaname,
			@PathParam("schulnummer") final int schulnummer,
			@RequestBody(description = "Die Informationen zum Zugriff auf die Quell- und Zieldatenbank bei der Migration", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = DatenbankVerbindungsdaten.class))) final DatenbankVerbindungsdaten verbindungsdaten,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			return DataMigration.migrateDBMS(conn, DBDriver.MSSQL, verbindungsdaten, schulnummer);
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Anlegen eines SVWS-Schemas in der angegebenen Revision in dem Schema mit angegebenem Namen.
	 * Der zur Authentifizierung verwendete Datenbank-Benutzer muss die nötigen Rechte haben.
	 *
	 * @param schemaname    der Name des Schemas, das angelegt werden soll
	 * @param revision      die Revisionsnummer, auf die das Schema angehoben werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Response
	 */
	@POST
	@Path("/api/schema/create/{schema}/{revision : \\d+}")
	@Operation(summary = "Erstellt ein neues leeres SVWS-Schema der angegebenen Revision in dem angegebenen existierenden Schema.",
			description = "Erstellt ein neues leeres SVWS-Schema der angegebenen Revision in dem angegebenen existierenden Schema.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Anlegen des Schemas",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Es wurde eine ungültige Revision angegeben.")
	@ApiResponse(responseCode = "403", description = "Der angemeldete Benutzer verfügt nicht über die notwendigen Rechte zum Anlegen eines Schemas.")
	@ApiResponse(responseCode = "404", description = "Die Schema-Datenbank konnte nicht geladen werden. Die Server-Konfiguration ist fehlerhaft.")
	@ApiResponse(responseCode = "500",
			description = "Der Datenbankzugriff auf das neue Schema mit dem neuen zugehörigen Admin-Benutzer ist fehlgeschlagen oder das SVWS-Schema mit der Revision konnte nicht angelegt werden.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response createSchemaInto(@PathParam("schema") final String schemaname,
			@PathParam("revision") final long revision,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkReplaceAccess(conn);
			final Logger logger = new Logger();
			logger.copyConsumer(Logger.global());
			final LogConsumerList log = new LogConsumerList();
			logger.addConsumer(log);
			try {
				if (SVWSKonfiguration.get().isLoggingEnabled()) {
					logger.addConsumer(new LogConsumerLogfile("svws_schema_" + schemaname + ".log", true, true));
				}
			} catch (final IOException e) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Fehler beim Erstellen einer Log-Datei für das Schema");
			}

			final long max_revision = SchemaRevisionen.maxRevision.revision;
			long rev = revision;
			if (rev < 0) {
				rev = max_revision;
			}
			if (rev > max_revision) {
				return simpleResponse(Status.BAD_REQUEST, false, log);
			}

			final DBConfig dbconfig = new DBConfig(PersistenceUnits.SVWS_ROOT, conn.getDBDriver(), conn.getDBLocation(), conn.getDBSchema(), conn.useDBLogin(),
					conn.getUser().getUsername(), conn.getUser().getPassword(), true, true);
			final boolean success = DBSchemaManager.recycleSchema(dbconfig, revision, logger);
			return simpleResponse(Status.OK, success, log);
		}, request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}



	/**
	 * Die OpenAPI-Methode für das Anlegen eines SVWS-Schemas in der aktuellen Revision in dem Schema mit angegebenem Namen.
	 * Der zur Authentifizierung verwendete Datenbank-Benutzer muss die nötigen Rechte haben.
	 *
	 * @param schemaname    der Name des Schemas, das angelegt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Response
	 */
	@POST
	@Path("/api/schema/create/{schema}")
	@Operation(summary = "Erstellt ein neues leeres SVWS-Schema der aktuellen Revision in dem angegebenen existierenden Schema.",
			description = "Erstellt ein neues leeres SVWS-Schema der aktuellen Revision in dem angegebenen existierenden Schema.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Anlegen des Schemas",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "403", description = "Der angemeldete Benutzer verfügt nicht über die notwendigen Rechte zum Anlegen eines Schemas.")
	@ApiResponse(responseCode = "404", description = "Die Schema-Datenbank konnte nicht geladen werden. Die Server-Konfiguration ist fehlerhaft.")
	@ApiResponse(responseCode = "500",
			description = "Der Datenbankzugriff auf das neue Schema mit dem neuen zugehörigen Admin-Benutzer ist fehlgeschlagen oder das SVWS-Schema mit der aktuellen Revision konnte nicht angelegt werden.")
	public Response createSchemaCurrentInto(@PathParam("schema") final String schemaname, @Context final HttpServletRequest request) {
		return createSchemaInto(schemaname, -1, request);
	}


	/**
	 * Die OpenAPI-Methode um ein Datenbankschema auf eine bestimmte Revision upzudaten.
	 *
	 * @param schemaname    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param revision      die Revision, auf die angehoben werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return Logmeldung über den Updatevorgang
	 */
	@POST
	@Path("/api/schema/update/{schema}/{revision : \\d+}")
	@Operation(summary = "Aktualisiert das angegebene Schema auf die angegebene Revision.",
			description = "Prüft das Schema bezüglich der aktuellen Revision und aktualisiert das Schema ggf. auf die übergebene Revision, sofern "
					+ "diese in der Schema-Definition existiert.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Verlauf des Updates",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Es wurde ein ungültiger Schema-Name oder eine ungültige Revision angegeben.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "404", description = "Die Schema-Datenbank konnte nicht geladen werden. Die Server-Konfiguration ist fehlerhaft.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "500", description = "Es ist ein interner Server-Fehler aufgetreten.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response updateSchema(@PathParam("schema") final String schemaname, @PathParam("revision") final long revision,
			@Context final HttpServletRequest request) {
		try {
			// Bestimme den angemeldeten privilegierten Benutzer ...
			final Benutzer user = DBBenutzerUtils.getSVWSUser(request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
			final LogConsumerList log;
			try (DBEntityManager conn = user.getEntityManager()) {
				// ... führe das Update aus ...
				log = DBUtilsSchema.updateSchema(conn, revision);
			} catch (final DBException e) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Fehler bei der Datenbank-Verbindung: " + e.getMessage());
			}
			// ... und gebe den Log zurück
			return simpleResponse(Status.OK, true, log);
		} catch (final ApiOperationException aoe) {
			final OperationResponse response = new OperationResponse();
			response.success = false;
			response.log.add("Fehler beim Aktualisieren des Schemas.");
			aoe.printStackTrace();
			return Response.status(aoe.getStatus()).type(MediaType.APPLICATION_JSON).entity(response).build();
		}
	}


	/**
	 * Die OpenAPI-Methode um ein Datenbankschema auf die neueste Revision upzudaten.
	 *
	 * @param schemaname    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return Logmeldung über den Updatevorgang
	 */
	@POST
	@Path("/api/schema/update/{schema}")
	@Operation(summary = "Aktualisiert das angegebene Schema auf die neueste Revision.",
			description = "Prüft das Schema bezüglich der aktuellen Revision und aktualisiert das Schema ggf. auf die neueste Revision.")
	@ApiResponse(responseCode = "200", description = "Der Log vom Verlauf des Updates",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "400", description = "Es wurde ein ungültiger Schema-Name oder eine ungültige Revision angegeben.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "404", description = "Die Schema-Datenbank konnte nicht geladen werden. Die Server-Konfiguration ist fehlerhaft.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	@ApiResponse(responseCode = "500", description = "Es ist ein interner Server-Fehler aufgetreten.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = OperationResponse.class)))
	public Response updateSchemaToCurrent(@PathParam("schema") final String schemaname, @Context final HttpServletRequest request) {
		return updateSchema(schemaname, -1, request);
	}


	/**
	 * Die OpenAPI-Methode für das Initialisieren des Schema mit einer Schulnummer.
	 * Es wird vorausgesetzt, dass bisher keine Schulnummer in dem Schema festgelegt wurde
	 * und dass es sich um ein SVWS-Schema handelt.
	 *
	 * @param schema       das SVWS-Datenbankschema, in welchem die Schule angelegt wird
	 * @param schulnummer  die Schulnummer
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den neuen Schulstammdaten
	 */
	@POST
	@Path("/api/schema/create/{schema}/init/{schulnummer : \\d+}")
	@Operation(summary = "Legt die Daten für eine neue Schule in einem SVWS-Schema an und gibt anschließend die Schulstammdaten zurück.",
			description = "Legt die Daten für eine neue Schule in einem SVWS-Schema an und gibt anschließend die Schulstammdaten zurück."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Anlegen der Schule besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Schule wurde erfolgreich angelegt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = SchuleStammdaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Schule anzulegen.")
	@ApiResponse(responseCode = "404", description = "Keine Schule mit der angegebenen Schulnummer gefunden")
	@ApiResponse(responseCode = "409",
			description = "Fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde, dies ist z.B. der Fall, falls zuvor schon eine Schule angelegt wurde.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response initSchemaMitSchule(@PathParam("schema") final String schema, @PathParam("schulnummer") final int schulnummer,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			DBUtilsSchema.checkWriteAccess(conn);
			final Benutzer schemaUser = DBUtilsSchema.getBenutzerFuerSVWSSchema(conn, schema, PersistenceUnits.SVWS_DB);
			try (DBEntityManager conn2 = schemaUser.getEntityManager()) {
				return DBBenutzerUtils.runWithTransaction(c2 -> new DataSchuleStammdaten(c2).init(schulnummer), conn2);
			}
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}


	/**
	 * Die OpenAPI-Methode für das Hinzufügen eines bestehenden SVWS-Schemas zu der SVWS-Konfiguration.
	 *
	 * @param schema     das SVWS-Datenbankschema, welches hinzugefügt wird
	 * @param kennwort   Benutzername und Kennwort eines Benutzers mit vollen Rechten auf das Schema
	 * @param request    die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort
	 */
	@POST
	@Path("/api/schema/root/import/existing/{schema}")
	@Operation(summary = "Fügt ein bestehendes SVWS-Schema zu der SVWS-Konfiguration hinzu.",
			description = "Fügt ein bestehendes SVWS-Schema zu der SVWS-Konfiguration hinzu."
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Hinzufügen besitzt.")
	@ApiResponse(responseCode = "204", description = "Das Schema wurde erfolgreich hinzugefügt")
	@ApiResponse(responseCode = "400", description = "Der Name des Schemas oder die Zugangsdaten sind ungültig oder das Schema ist bereits eingetragen.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um das Schema hinzuzufügen oder der "
			+ "angegebene Benutzer hat nicht ausreichend Rechte, um auf das Schema zuzugreifen.")
	@ApiResponse(responseCode = "404", description = "Kein Schema mit dem angegebenen Namen gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response importExistingSchema(@PathParam("schema") final String schema,
			@RequestBody(description = "Der Benutzername und das Kennwort für den DB-Zugriff auf das Schema", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = BenutzerKennwort.class))) final BenutzerKennwort kennwort,
			@Context final HttpServletRequest request) {
		return DBBenutzerUtils.runWithoutTransaction(conn -> {
			// Prüfe den Namen des Schemas, bevor Benutzer oder Rechte angelegt werden
			if (DBRootManager.isReservedSchemaName(schema)) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Der Name des Schemas ist ungültig oder reserviert.");
			}
			if ((kennwort == null) || (kennwort.user == null) || kennwort.user.isBlank() || (kennwort.password == null)) {
				throw new ApiOperationException(Status.BAD_REQUEST, "Es müssen ein Benutzername und ein Kennwort angegeben werden.");
			}
			// Die Zugangsdaten werden in der SVWS-Konfiguration im Klartext gespeichert
			if (DBRootManager.isReservedUserName(kennwort.user)) {
				throw new ApiOperationException(Status.BAD_REQUEST,
						"Für das Schema muss ein eigener Datenbank-Benutzer angegeben werden, ein privilegierter Benutzer wie root ist nicht zulässig.");
			}
			try {
				// Prüfe zunächst, ob das Schema existiert, und verwende im Folgenden die Schreibweise des Namens in der Datenbank
				final String nameSchema = DTOInformationSchema.getSchemanameCaseDB(conn, schema);
				if (nameSchema == null) {
					throw new ApiOperationException(Status.NOT_FOUND,
							"Ein Schema mit dem Namen %s konnte in der Datenbank nicht gefunden werden.".formatted(schema));
				}
				// Prüfe, ob das Schema bereits in der Konfiguration vorhanden ist
				final SVWSKonfiguration config = SVWSKonfiguration.get();
				if (config.getSchemanameCaseConfig(nameSchema) != null) {
					throw new ApiOperationException(Status.BAD_REQUEST,
							"Ein Schema mit dem Namen %s existiert bereits in der Konfiguration!".formatted(nameSchema));
				}
				// Prüfe das Kennwort eines bereits vorhandenen Datenbank-Benutzers, bevor diesem Rechte zugewiesen werden
				final DBConfig dbconfig = new DBConfig(PersistenceUnits.SVWS_ROOT, conn.getDBDriver(), conn.getDBLocation(), nameSchema, conn.useDBLogin(),
						kennwort.user, kennwort.password, true, true);
				if (!DBRootManager.create(conn).checkUserNotExistsOrCredentialsValid(dbconfig)) {
					throw new ApiOperationException(Status.BAD_REQUEST,
							"Der Datenbank-Benutzer existiert bereits und das angegebene Kennwort passt nicht dazu.");
				}
				// Lege den Datenbank-Benutzer an, falls er noch nicht existiert, und weise ihm die administrativen Rechte auf dem Schema zu. Ein Fehler
				// wird nicht geprüft, da ein vorhandener Benutzer die Rechte bereits auf andere Weise besitzen kann. Entscheidend ist, ob im Anschluss
				// eine Verbindung mit den Zugangsdaten möglich ist. Dann kann das Schema zu der Konfiguration hinzugefügt werden.
				DBRootManager.createDBAdminUser(conn, kennwort.user, kennwort.password, nameSchema);
				final Benutzer user2 = Benutzer.create(dbconfig);
				try (DBEntityManager conn2 = user2.getEntityManager()) {
					try {
						config.createOrUpdateSchema(nameSchema, kennwort.user, kennwort.password, false);
					} catch (final SVWSKonfigurationException ske) {
						throw new ApiOperationException(Status.BAD_REQUEST,
								"Benutzername oder Kennwort konnten für das Schema nicht gesetzt werden: " + ske.getMessage());
					}
					return Response.status(Status.NO_CONTENT).build();
				}
			} catch (final DBException e) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e,
						"Mit den angegebenen Zugangsdaten konnte keine Verbindung zu dem Schema aufgebaut werden.");
			}
		},
				request, ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}

}
