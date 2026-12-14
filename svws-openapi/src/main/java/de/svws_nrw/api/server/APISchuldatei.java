package de.svws_nrw.api.server;

import org.jboss.resteasy.annotations.GZIP;

import de.svws_nrw.controller.schule.schuldatei.SchuldateiControllerFactory;
import de.svws_nrw.core.data.schule.SchuldateiInfo;
import de.svws_nrw.core.data.schule.SchuldateiTeilstandort;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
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
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.InputStream;


/**
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für den Zugriff einer Schule auf die Schuldatei des Landes NRW. Dies ist entweder die mit dem Server
 * ausgelieferte Schuldatei oder ein von der Schule abgerufener bzw. hochgeladener Stand. Ein Zugriff erfolgt über den Pfad
 * https://{Hostname}/db/{schema}/schuldatei/...
 */
@Path("/db/{schema}/schuldatei")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Server")
public class APISchuldatei {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public APISchuldatei() {
		// leer
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage des Datenstandes der Schuldatei, welcher für die Schule gilt.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Beschreibung des Datenstandes
	 */
	@GET
	@Path("/info")
	@Operation(summary = "Gibt den Datenstand der Schuldatei zurück, welcher für die Schule gilt.",
			description = "Gibt den Datenstand der Schuldatei zurück, welcher für die Schule gilt. Dies ist entweder die mit dem Server ausgelieferte "
					+ "Schuldatei oder ein von der Schule abgerufener bzw. hochgeladener Stand. Ein veralteter Stand der Schule, z.B. nach einem neuen Release mit "
					+ "jüngerer ausgelieferter Schuldatei, wird dabei aus der Datenbank entfernt. Dabei wird geprüft, ob der SVWS-Benutzer Admin-Rechte besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Datenstand der Schuldatei",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiInfo.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Admin-Rechte.")
	public Response getSchuldateiInfo(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withAdminAccess(request)
				.getController()
				.getInfo();
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Teilstandorte einer Schule aus der Schuldatei, welche in dem Schuljahr eines Schuljahresabschnitts gültig sind.
	 *
	 * @param schema                   das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param schulnummer              die Schulnummer der Schule
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param request                  die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Teilstandorte
	 */
	@GET
	@Path("/teilstandorte/{schulnummer : \\d+}/{idSchuljahresabschnitt : \\d+}")
	@Operation(summary = "Gibt die Teilstandorte einer Schule aus der Schuldatei zurück, welche in dem Schuljahr des Schuljahresabschnitts gültig sind.",
			description = "Gibt die Teilstandorte der Schule mit der angegebenen Schulnummer aus der Schuldatei zurück, welche für die Schule gilt. Teilstandorte sind die "
					+ "gültigen Adressen der Schule, auch der Hauptstandort ist ein Teilstandort und mit istHauptstandort gekennzeichnet. Ist die Kennzeichnung des "
					+ "Hauptstandortes in der Schuldatei fehlerhaft, ist kein Teilstandort gekennzeichnet. Die Gültigkeit wird für das Schuljahr des "
					+ "Schuljahresabschnitts bestimmt, der Halbjahresabschnitt spielt keine Rolle. Die Datumsangaben haben das Format yyyy-MM-dd (ISO 8601).")
	@ApiResponse(responseCode = "200", description = "Die Liste der Teilstandorte",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = SchuldateiTeilstandort.class))))
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt oder die Schulnummer wurde nicht gefunden bzw. die Schule hat in dem Schuljahr keine Adressen.")
	public Response getSchuldateiTeilstandorte(@PathParam("schema") final String schema, @PathParam("schulnummer") final String schulnummer,
			@PathParam("idSchuljahresabschnitt") final long idSchuljahresabschnitt, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withReadAccess(request)
				.getController()
				.getTeilstandorte(schulnummer, idSchuljahresabschnitt);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage einer Organisationseinheit aus der Schuldatei, welche für die Schule gilt.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param schulnummer   die Schulnummer der Organisationseinheit
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Organisationseinheit
	 */
	@GET
	@Path("/organisationseinheit/{schulnummer : \\d+}")
	@Operation(summary = "Gibt die Organisationseinheit zu einer Schulnummer aus der Schuldatei zurück.",
			description = "Gibt die Organisationseinheit (z.B. Schule, Schulträger oder Schulaufsichtsbehörde) zu der angegebenen Schulnummer aus der Schuldatei "
					+ "zurück, welche für die Schule gilt. Es wird nur diese Organisationseinheit gelesen, nicht die gesamte Schuldatei.")
	@ApiResponse(responseCode = "200", description = "Die Organisationseinheit",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiOrganisationseinheit.class)))
	@ApiResponse(responseCode = "404", description = "Die Schulnummer ist in der Schuldatei nicht vorhanden.")
	public Response getSchuldateiOrganisationseinheit(@PathParam("schema") final String schema, @PathParam("schulnummer") final String schulnummer,
			@Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withReadAccess(request)
				.getController()
				.getOrganisationseinheit(schulnummer);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Organisationseinheit einer Schule aus der Schuldatei.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Organisationseinheit
	 */
	@GET
	@Path("/schule/{schulnummer : \\d{6}}")
	@Operation(summary = "Gibt die Organisationseinheit einer Schule aus der Schuldatei zurück.",
			description = "Gibt die Organisationseinheit der Schule mit der angegebenen Schulnummer (100000 bis 199999 oder SVWS-Testschule) aus der Schuldatei zurück, welche für die Schule gilt. Es wird nur diese Organisationseinheit gelesen, nicht die gesamte Schuldatei.")
	@ApiResponse(responseCode = "200", description = "Die Organisationseinheit",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiOrganisationseinheit.class)))
	@ApiResponse(responseCode = "400", description = "Die Schulnummer gehört nicht zum Bereich der Schulen (100000 bis 199999 oder SVWS-Testschule).")
	@ApiResponse(responseCode = "404", description = "Die Schule ist in der Schuldatei nicht vorhanden.")
	public Response getSchuldateiSchule(@PathParam("schema") final String schema, @PathParam("schulnummer") final String schulnummer, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withReadAccess(request)
				.getController()
				.getSchule(schulnummer);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Organisationseinheit des Schulträgers einer Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Organisationseinheit
	 */
	@GET
	@Path("/schule/{schulnummer : \\d{6}}/schultraeger")
	@Operation(summary = "Gibt die Organisationseinheit des Schulträgers einer Schule zurück.",
			description = "Gibt die Organisationseinheit des Schulträgers der Schule mit der angegebenen Schulnummer (100000 bis 199999 oder SVWS-Testschule) aus der Schuldatei zurück, welche für die Schule gilt.")
	@ApiResponse(responseCode = "200", description = "Die Organisationseinheit",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiOrganisationseinheit.class)))
	@ApiResponse(responseCode = "400", description = "Die Schulnummer gehört nicht zum Bereich der Schulen (100000 bis 199999 oder SVWS-Testschule).")
	@ApiResponse(responseCode = "404", description = "Die Schule oder die Organisationseinheit ist in der Schuldatei nicht vorhanden.")
	public Response getSchuldateiSchultraeger(@PathParam("schema") final String schema, @PathParam("schulnummer") final String schulnummer, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withReadAccess(request)
				.getController()
				.getSchultraeger(schulnummer);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Organisationseinheit der zuständigen Schulaufsicht einer Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Organisationseinheit
	 */
	@GET
	@Path("/schule/{schulnummer : \\d{6}}/schulaufsicht")
	@Operation(summary = "Gibt die Organisationseinheit der zuständigen Schulaufsicht einer Schule zurück.",
			description = "Gibt die Organisationseinheit der zuständigen Schulaufsicht der Schule mit der angegebenen Schulnummer (100000 bis 199999 oder SVWS-Testschule) aus der Schuldatei zurück, welche für die Schule gilt.")
	@ApiResponse(responseCode = "200", description = "Die Organisationseinheit",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiOrganisationseinheit.class)))
	@ApiResponse(responseCode = "400", description = "Die Schulnummer gehört nicht zum Bereich der Schulen (100000 bis 199999 oder SVWS-Testschule).")
	@ApiResponse(responseCode = "404", description = "Die Schule oder die Organisationseinheit ist in der Schuldatei nicht vorhanden.")
	public Response getSchuldateiSchulaufsicht(@PathParam("schema") final String schema, @PathParam("schulnummer") final String schulnummer, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withReadAccess(request)
				.getController()
				.getSchulaufsicht(schulnummer);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Organisationseinheit der zuständigen Bezirksregierung einer Schule.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param schulnummer   die Schulnummer der Schule (100000 bis 199999 oder SVWS-Testschule)
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Organisationseinheit
	 */
	@GET
	@Path("/schule/{schulnummer : \\d{6}}/bezirksregierung")
	@Operation(summary = "Gibt die Organisationseinheit der zuständigen Bezirksregierung als obere Schulaufsicht einer Schule zurück.",
			description = "Gibt die Organisationseinheit der zuständigen Bezirksregierung als obere Schulaufsicht der Schule mit der angegebenen Schulnummer (100000 bis 199999 oder SVWS-Testschule) aus der Schuldatei zurück, welche für die Schule gilt.")
	@ApiResponse(responseCode = "200", description = "Die Organisationseinheit",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiOrganisationseinheit.class)))
	@ApiResponse(responseCode = "400", description = "Die Schulnummer gehört nicht zum Bereich der Schulen (100000 bis 199999 oder SVWS-Testschule).")
	@ApiResponse(responseCode = "404", description = "Die Schule oder die Organisationseinheit ist in der Schuldatei nicht vorhanden.")
	public Response getSchuldateiBezirksregierung(@PathParam("schema") final String schema, @PathParam("schulnummer") final String schulnummer, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withReadAccess(request)
				.getController()
				.getBezirksregierung(schulnummer);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Organisationseinheit des Ministeriums.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Organisationseinheit
	 */
	@GET
	@Path("/ministerium")
	@Operation(summary = "Gibt die Organisationseinheit des Ministeriums als oberste Schulaufsichtsbehörde zurück.",
			description = "Gibt die Organisationseinheit des Ministeriums für Schule und Bildung als oberste Schulaufsichtsbehörde aus der Schuldatei zurück, welche für die Schule gilt.")
	@ApiResponse(responseCode = "200", description = "Die Organisationseinheit",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiOrganisationseinheit.class)))
	@ApiResponse(responseCode = "404", description = "Das Ministerium ist in der Schuldatei nicht vorhanden.")
	public Response getSchuldateiMinisterium(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withReadAccess(request)
				.getController()
				.getMinisterium();
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Konten der Schuldatei, welche für die Schule gilt.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Konten der Schuldatei
	 */
	@GET
	@GZIP
	@Path("/konten")
	@Operation(summary = "Gibt die Konten der Schuldatei zurück, welche für die Schule gelten.",
			description = "Gibt die Konten (Organisationseinheiten) der Schuldatei zurück, welche für die Schule gelten. Der Text wird aus den einzelnen "
					+ "Organisationseinheiten zusammengesetzt und ist daher nicht Zeichen für Zeichen die abgerufene Datei, der Hashwert hashSchuldatei des "
					+ "Datenstandes gilt für die abgerufene Datei. Dabei wird geprüft, ob der SVWS-Benutzer Admin-Rechte besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Konten der Schuldatei",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = Schuldatei.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Admin-Rechte.")
	public Response getSchuldateiKonten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withAdminAccess(request)
				.getController()
				.getKonten();
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Kataloge der Schuldatei, welche für die Schule gilt.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Kataloge der Schuldatei
	 */
	@GET
	@GZIP
	@Path("/kataloge")
	@Operation(summary = "Gibt die Kataloge der Schuldatei zurück, welche für die Schule gelten.",
			description = "Gibt die Kataloge der Schuldatei zurück, welche für die Schule gelten. Der Hashwert des Textes ist der "
					+ "Wert hashSchuldateiKataloge des Datenstandes.")
	@ApiResponse(responseCode = "200", description = "Die Kataloge der Schuldatei",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiKataloge.class)))
	public Response getSchuldateiKataloge(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withReadAccess(request)
				.getController()
				.getKatalog();
	}

	/**
	 * Die OpenAPI-Methode für den Abruf der Schuldatei beim Webservice des Landes NRW.
	 *
	 * @param schema    das Datenbankschema, auf welches die Anfrage ausgeführt werden soll
	 * @param force     1, wenn die Mindestwartezeit seit dem letzten Abruf bewusst umgangen werden soll, sonst 0
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Beschreibung des neuen Datenstandes
	 */
	@POST
	@Path("/abruf/{force : [0-1]}")
	@Operation(summary = "Ruft die Schuldatei beim Webservice ab und speichert sie als Stand der Schule.",
			description = "Ruft die Schuldatei beim Webservice des Landes NRW ab, prüft sie auf Kompatibilität und speichert sie als Stand der Schule. "
					+ "Zwischen zwei Abrufen muss eine Mindestwartezeit von 24 Stunden liegen, welche mit dem Parameter force (1) bewusst umgangen werden kann. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer Admin-Rechte besitzt.")
	@ApiResponse(responseCode = "200", description = "Der neue Datenstand der Schuldatei",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiInfo.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Admin-Rechte.")
	@ApiResponse(responseCode = "429", description = "Die Mindestwartezeit seit dem letzten Abruf ist noch nicht abgelaufen.")
	@ApiResponse(responseCode = "502", description = "Der Webservice ist nicht erreichbar oder liefert Daten, die nicht zum Format der Schuldatei passen.")
	public Response fetchSchuldatei(@PathParam("schema") final String schema,
			@PathParam("force") final int force, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withAdminAccess(request)
				.getController()
				.fetch(force == 1);
	}

	/**
	 * Die OpenAPI-Methode für das Hochladen einer zuvor außerhalb des Servers abgerufenen Schuldatei.
	 *
	 * @param schema    das Datenbankschema, auf welches die Anfrage ausgeführt werden soll
	 * @param is        der Framed Octet-Stream mit den Metadaten und den beiden JSON-Dateien
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Beschreibung des neuen Datenstandes
	 */
	@POST
	@Path("/upload")
	@Consumes(MediaType.APPLICATION_OCTET_STREAM)
	@Operation(summary = "Speichert hochgeladene Dateien der Schuldatei als Stand der Schule.",
			description = "Prüft die hochgeladenen Dateien der Schuldatei auf Kompatibilität und speichert sie als Stand der Schule. Der Abrufzeitpunkt der "
					+ "Dateien muss angegeben werden und jünger sein als der Stand der Schuldatei, die für die Schule gilt (die mit dem Server ausgelieferte Schuldatei oder der Stand der Schule). "
					+ "Es wird ein Framed Octet-Stream verwendet: Er besteht aus einem 4 Byte Längenpräfix (BigEndian), einem JSON-String dieser Länge mit den "
					+ "Metadaten (Abrufzeitpunkt und Länge der Konten in Bytes) und den Binärdaten, dem JSON-Text der Konten gefolgt vom JSON-Text der Kataloge. "
					+ "Der Request kann mit gzip komprimiert werden (Header Content-Encoding: gzip), er wird vom Server transparent entpackt. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer Admin-Rechte besitzt.")
	@ApiResponse(responseCode = "200", description = "Der neue Datenstand der Schuldatei",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiInfo.class)))
	@ApiResponse(responseCode = "400", description = "Der Abrufzeitpunkt fehlt oder ist ungültig bzw. die Dateien passen nicht zum Format der Schuldatei.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Admin-Rechte.")
	@ApiResponse(responseCode = "409", description = "Der Abrufzeitpunkt ist nicht jünger als der Stand der Schuldatei, die für die Schule gilt.")
	@ApiResponse(responseCode = "413", description = "Die hochgeladenen Daten sind zu groß und überschreiten das Limit.")
	public Response uploadSchuldatei(@PathParam("schema") final String schema,
			@RequestBody(description = "Die beiden JSON-Dateien der Schuldatei und ihr Abrufzeitpunkt", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM, schema = @Schema(type = "string", format = "binary"))) final InputStream is,
			@Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withAdminAccess(request)
				.getController()
				.upload(is);
	}

	/**
	 * Die OpenAPI-Methode zum Zurücksetzen auf die mit dem Server ausgelieferte Schuldatei (entfernt den Stand der Schule).
	 *
	 * @param schema    das Datenbankschema, auf welches die Anfrage ausgeführt werden soll
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Beschreibung des dann geltenden Datenstandes
	 */
	@DELETE
	@Path("/stand")
	@Operation(summary = "Setzt die Schuldatei der Schule auf die mit dem Server ausgelieferte Schuldatei zurück.",
			description = "Entfernt den von der Schule abgerufenen oder hochgeladenen Stand der Schuldatei, sodass wieder die mit dem Server ausgelieferte "
					+ "Schuldatei gilt. Dabei wird geprüft, ob der SVWS-Benutzer Admin-Rechte besitzt.")
	@ApiResponse(responseCode = "200", description = "Der dann geltende Datenstand der Schuldatei",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = SchuldateiInfo.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Admin-Rechte.")
	public Response resetSchuldatei(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return SchuldateiControllerFactory.withAdminAccess(request)
				.getController()
				.reset();
	}

}
