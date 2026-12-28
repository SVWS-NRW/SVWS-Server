package de.svws_nrw.api.server;

import java.util.List;

import de.svws_nrw.asd.data.kurse.KursDaten;
import de.svws_nrw.asd.data.kurse.KursLehrer;
import de.svws_nrw.asd.data.schueler.Schueler;
import de.svws_nrw.asd.data.kurse.ZulaessigeKursartKatalogEintrag;
import de.svws_nrw.controller.kurse.KursControllerFactory;
import de.svws_nrw.controller.kurse.KurslehrerControllerFactory;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnung;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.data.kurse.DataKatalogKursarten;
import de.svws_nrw.service.kurse.KursBatchPatchRequest;
import de.svws_nrw.service.kurse.KursCreateRequest;
import de.svws_nrw.service.kurse.KursPatchRequest;
import de.svws_nrw.service.kurse.KurslehrerBatchCreateRequest;
import de.svws_nrw.service.kurse.KurslehrerBatchPatchRequest;
import de.svws_nrw.service.kurse.KurslehrerCreateRequest;
import de.svws_nrw.service.kurse.KurslehrerIdRequest;
import de.svws_nrw.service.kurse.KurslehrerPatchRequest;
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
 * Die Klasse spezifiziert die OpenAPI-Schnittstelle für den Zugriff auf die grundlegenden Daten von Kursen aus der SVWS-Datenbank.
 * Ein Zugriff erfolgt über den Pfad https://{Hostname}/db/{schema}/api/kurse/...
 */
@Path("/db/{schema}/kurse")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Server")
public class APIKurse {

	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Kurse aller Schuljahresabschniite
	 * im angegebenen Schema.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return die Liste der Kurse aller Schuljahresabschniite
	 */
	@GET
	@GZIP
	@Path("/")
	@Operation(summary = "Gibt eine Übersicht von allen Kursen zurück.",
			description = "Erstellt eine Liste aller in der Datenbank vorhanden Kurse unter Angabe der ID, des Kürzels, "
					+ "der Parallelität, der Kürzel des Klassenlehrers und des zweiten Klassenlehrers, "
					+ "einer Sortierreihenfolge und ob sie in der Anwendung sichtbar sein sollen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Klassendaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Kurs-Listen-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KursDaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Kursdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Kurs-Einträge gefunden")
	public Response getKurse(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return KursControllerFactory
				.withReadAccessStable(request)
				.getKursController()
				.getListBySchuljahresabschnitt(null);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Liste der Kurse im angegebenen Schema.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param abschnitt     die ID des Schuljahresabschnitts
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              die Liste der Kurse mit der jeweiligen ID im Datenbankschema
	 */
	@GET
	@GZIP
	@Path("/abschnitt/{abschnitt : \\d+}")
	@Operation(summary = "Gibt eine Übersicht von allen Kursen eines Schuljahresabschnittes zurück.",
			description = "Erstellt eine Liste aller in der Datenbank vorhanden Kurse eines Schuljahresabschnittes unter "
					+ "Angabe der ID, des Kürzels, der Parallelität, der Kürzel des Klassenlehrers und des zweiten "
					+ "Klassenlehrers, einer Sortierreihenfolge und ob sie in der Anwendung sichtbar sein sollen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Klassendaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Kurs-Listen-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KursDaten.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Kursdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Kurs-Einträge gefunden")
	public Response getKurseFuerAbschnitt(@PathParam("schema") final String schema, @PathParam("abschnitt") final long abschnitt,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withNoAccess(request)
				.getKursController()
				.getListBySchuljahresabschnitt(abschnitt);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Daten eines Kurses.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Kurses
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die Daten des Kurses
	 */
	@GET
	@Path("/{id : \\d+}")
	@Operation(summary = "Liefert zu der ID des Kurses die zugehörigen Daten.",
			description = "Liest die Daten des Kurses zu der angegebenen ID aus der Datenbank und liefert diese zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Kursdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Daten des Kurses",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KursDaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Kursdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Kurs-Eintrag mit der angegebenen ID gefunden")
	public Response getKurs(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withReadAccessStable(request)
				.getKursController()
				.get(id);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen eines Kurses.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param id        die Datenbank-ID zur Identifikation des Kurses
	 * @param patch     die zu ändernden Attribute des Kurses
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Daten des geänderten Kurses
	 */
	@PATCH
	@Path("/{id : \\d+}")
	@Operation(summary = "Passt die Daten des Kurses mit der angebenen ID an.",
			description = "Passt die Daten des Kurses mit der angebenen ID an. "
					+ "Lehrer, Fach, Kursart und Schulnummer werden auch in die Leistungsdaten der Schüler des Kurses übernommen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Kursdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert. Die Antwort enthält die Daten des geänderten Kurses.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KursDaten.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "409", description = "Der Patch ist fehlerhaft, da zumindest eine Rahmenbedingung für einen Wert nicht erfüllt wurde"
			+ " (z.B. eine negative ID)")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchKurs(@PathParam("schema") final String schema, @PathParam("id") final long id,
			@RequestBody(description = "Der Patch für die Daten des Kurses", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = KursDaten.class))) final KursPatchRequest patch,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withWriteAccessStable(request)
				.getKursController()
				.patch(id, patch);
	}


	/**
	 * Die OpenAPI-Methode für das Patchen mehrerer Kurse.
	 *
	 * @param schema    das Datenbankschema, auf welches der Patch ausgeführt werden soll
	 * @param patches   die zu ändernden Attribute der Kurse mit den IDs der Kurse
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Daten der geänderten Kurse
	 */
	@PATCH
	@Path("/")
	@Operation(summary = "Passt die Daten mehrerer Kurse an.",
			description = "Passt die Daten der Kurse mit den angegebenen IDs an. Ist ein Patch ungültig, so wird kein Patch ausgeführt. "
					+ "Lehrer, Fach, Kursart und Schulnummer werden auch in die Leistungsdaten der Schüler der Kurse übernommen. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Kursdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Patches wurden erfolgreich integriert. Die Antwort enthält die Daten der geänderten Kurse.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KursDaten.class))))
	@ApiResponse(responseCode = "400", description = "Ein Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag zu einer der angegebenen IDs gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchKurse(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Patches für die Daten der Kurse", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = KursDaten.class)))) final List<KursBatchPatchRequest> patches,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withWriteAccessStable(request)
				.getKursController()
				.patchMultiple(patches);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Schüler, die ein Fach nach einer Änderung von Kursen doppelt hätten.
	 *
	 * @param schema     das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idFach     die ID des Faches, das die Kurse bekommen sollen
	 * @param idsKurse   die IDs der Kurse
	 * @param request    die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Schülern
	 */
	@POST
	@Path("/fach/{idFach : \\d+}/schueler/doppelt")
	@Operation(summary = "Gibt die Schüler zurück, die ein Fach nach einer Änderung der Kurse doppelt hätten.",
			description = "Gibt die Schüler zurück, die das Fach in einem Lernabschnitt mehrfach hätten, wenn alle angegebenen Kurse dieses Fach bekommen. "
					+ "Es werden keine Daten geändert. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Kursdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Liste der Schüler, ggf. leer",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Schueler.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Kursdaten anzusehen.")
	public Response getKurseSchuelerMitDoppeltemFach(@PathParam("schema") final String schema, @PathParam("idFach") final long idFach,
			@RequestBody(description = "Die IDs der Kurse", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> idsKurse,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withReadAccessStable(request)
				.getKursController()
				.getSchuelerMitDoppeltemFach(idFach, idsKurse);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Schülerzuordnung eines Kurses.
	 *
	 * @param schema    das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idKurs    die ID des Kurses
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der Schülerzuordnung
	 */
	@GET
	@Path("/{idKurs : \\d+}/schueler/zuordnung")
	@Operation(summary = "Liefert die Schülerzuordnung des Kurses.",
			description = "Liefert die Schüler des Kurses und die Schüler, die dem Kurs zugeordnet werden können, weil sie im Schuljahresabschnitt "
					+ "des Kurses einen aktuellen Lernabschnitt in einem der Jahrgänge des Kurses haben. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Kursdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Schülerzuordnung des Kurses",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KursSchuelerZuordnung.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Kursdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Kein Kurs mit der angegebenen ID gefunden")
	public Response getKursSchuelerZuordnung(@PathParam("schema") final String schema, @PathParam("idKurs") final long idKurs,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withReadAccessStable(request)
				.getKursSchuelerZuordnungController()
				.get(idKurs);
	}


	/**
	 * Die OpenAPI-Methode für das Zuordnen von Schülern zu einem Kurs.
	 *
	 * @param schema    das Datenbankschema
	 * @param idKurs    die ID des Kurses
	 * @param daten     die IDs der Schüler und die Einstellungen für das Zuordnen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der geänderten Schülerzuordnung
	 */
	@POST
	@Path("/{idKurs : \\d+}/schueler/assign")
	@Operation(summary = "Ordnet Schüler dem Kurs zu.",
			description = "Ordnet die Schüler dem Kurs zu. Leistungsdaten im Fach ohne Kurs erhalten den Kurs, Leistungsdaten in einem anderen Kurs "
					+ "wechseln den Kurs oder es werden zusätzliche Leistungsdaten angelegt, sonst werden neue Leistungsdaten angelegt. "
					+ "Angegebene Kurse mit gemeinsamer Schiene verlassen die Schüler dabei (Schienenkonflikt). "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Kursdaten und Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die geänderte Schülerzuordnung des Kurses",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KursSchuelerZuordnung.class)))
	@ApiResponse(responseCode = "400", description = "Die Anfrage ist fehlerhaft, die angegebene Kursart ist beim Kurs nicht zulässig oder ein angegebener "
			+ "Kurs hat keine gemeinsame Schiene mit dem Kurs.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Kurs oder ein Schüler wurde nicht gefunden oder der Schüler hat einen Löschvermerk.")
	@ApiResponse(responseCode = "409", description = "Ein Schüler hat keinen aktuellen Lernabschnitt in einem Jahrgang des Kurses oder keine passende Fachwahl "
			+ "oder im bisherigen Kurs bzw. in einem Kurs mit gemeinsamer Schiene sind bei gesperrtem Entfernen bereits Daten erfasst.")
	public Response assignKursSchueler(@PathParam("schema") final String schema, @PathParam("idKurs") final long idKurs,
			@RequestBody(description = "Die Schüler und die Einstellungen", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = KursSchuelerZuordnungRequest.class))) final KursSchuelerZuordnungRequest daten,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withSchuelerzuordnungWriteAccessStable(request)
				.getKursSchuelerZuordnungController()
				.assign(idKurs, daten);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen von Schülern aus einem Kurs.
	 *
	 * @param schema    das Datenbankschema
	 * @param idKurs    die ID des Kurses
	 * @param daten     die IDs der Schüler und die Angabe, ob das Entfernen bei erfassten Daten gesperrt ist
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der geänderten Schülerzuordnung
	 */
	@POST
	@Path("/{idKurs : \\d+}/schueler/remove")
	@Operation(summary = "Entfernt Schüler aus dem Kurs.",
			description = "Entfernt die Schüler aus dem Kurs. Die Leistungsdaten bleiben erhalten, es wird nur der Kurs gelöst, sofern nicht das Löschen der Leistungsdaten angegeben ist. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Kursdaten und Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die geänderte Schülerzuordnung des Kurses",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KursSchuelerZuordnung.class)))
	@ApiResponse(responseCode = "400", description = "Die Anfrage ist fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Kurs oder ein Schüler wurde nicht gefunden oder der Schüler hat einen Löschvermerk.")
	@ApiResponse(responseCode = "409", description = "Ein Schüler ist nicht im Kurs oder es sind bei gesperrtem Entfernen bereits Daten erfasst.")
	public Response removeKursSchueler(@PathParam("schema") final String schema, @PathParam("idKurs") final long idKurs,
			@RequestBody(description = "Die Schüler und die Einstellungen", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = KursSchuelerZuordnungRequest.class))) final KursSchuelerZuordnungRequest daten,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withSchuelerzuordnungWriteAccessStable(request)
				.getKursSchuelerZuordnungController()
				.remove(idKurs, daten);
	}


	/**
	 * Die OpenAPI-Methode für das Setzen der Kursart von Schülern eines Kurses.
	 *
	 * @param schema    das Datenbankschema
	 * @param idKurs    die ID des Kurses
	 * @param daten     die IDs der Schüler und die Kursart
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit der geänderten Schülerzuordnung
	 */
	@POST
	@Path("/{idKurs : \\d+}/schueler/kursart")
	@Operation(summary = "Setzt die Kursart von Schülern des Kurses.",
			description = "Setzt die Kursart der angegebenen Schüler des Kurses: E oder G bei einem Differenzierungskurs, GKM, GKS, AB3, AB4 oder "
					+ "AB5 bei einem Grundkurs (AB3 bis AB5 nur in der Q2) und LK1 oder LK2 bei einem Leistungskurs der gymnasialen Oberstufe. Dort "
					+ "wird das Abiturfach der Leistungsdaten angepasst, die Fachwahl in der Laufbahnplanung bleibt unverändert. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Kursdaten und Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die geänderte Schülerzuordnung des Kurses",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KursSchuelerZuordnung.class)))
	@ApiResponse(responseCode = "400", description = "Die Kursart ist beim Kurs oder im Halbjahr eines Schülers nicht zulässig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Der Kurs oder ein Schüler wurde nicht gefunden oder der Schüler hat einen Löschvermerk.")
	@ApiResponse(responseCode = "409", description = "Ein Schüler ist nicht im Kurs oder die Kursart passt nicht zur Fachwahl.")
	public Response setKursSchuelerKursart(@PathParam("schema") final String schema, @PathParam("idKurs") final long idKurs,
			@RequestBody(description = "Die Schüler und die Kursart", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(implementation = KursSchuelerZuordnungRequest.class))) final KursSchuelerZuordnungRequest daten,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withSchuelerzuordnungWriteAccessStable(request)
				.getKursSchuelerZuordnungController()
				.setKursart(idKurs, daten);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage der Schülerzuordnungen mehrerer Kurse.
	 *
	 * @param schema     das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param idsKurse   die IDs der Kurse
	 * @param request    die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Schülerzuordnungen
	 */
	@POST
	@Path("/schueler/zuordnung")
	@Operation(summary = "Liefert die Schülerzuordnungen mehrerer Kurse.",
			description = "Liefert zu jedem der Kurse in der Reihenfolge der IDs die Schüler des Kurses und die Schüler, die dem Kurs zugeordnet werden "
					+ "können. Es werden keine Daten geändert. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Kursdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Schülerzuordnungen der Kurse",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KursSchuelerZuordnung.class))))
	@ApiResponse(responseCode = "400", description = "Die Liste der Kurse ist ungültig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Kursdaten anzusehen.")
	@ApiResponse(responseCode = "404", description = "Ein Kurs wurde nicht gefunden.")
	public Response getKurseSchuelerZuordnung(@PathParam("schema") final String schema,
			@RequestBody(description = "Die IDs der Kurse", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> idsKurse,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withReadAccessStable(request)
				.getKursSchuelerZuordnungController()
				.getMultiple(idsKurse);
	}


	/**
	 * Die OpenAPI-Methode für das Zuordnen von Schülern zu mehreren Kursen.
	 *
	 * @param schema    das Datenbankschema
	 * @param daten     je Kurs die ID des Kurses, die IDs der Schüler und die Einstellungen für das Zuordnen
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den geänderten Schülerzuordnungen
	 */
	@POST
	@Path("/schueler/assign")
	@Operation(summary = "Ordnet Schüler mehreren Kursen zu.",
			description = "Ordnet die Schüler den Kursen zu, je Kurs wie beim Zuordnen zu einem einzelnen Kurs. Alle Kurse werden in einer Transaktion geändert. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Kursdaten und Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die geänderten Schülerzuordnungen der Kurse",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KursSchuelerZuordnung.class))))
	@ApiResponse(responseCode = "400", description = "Die Anfrage ist fehlerhaft, ein Kurs kommt mehrfach vor, eine Kursart ist nicht zulässig oder ein angegebener Kurs hat keine gemeinsame Schiene mit dem Kurs.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Ein Kurs oder ein Schüler wurde nicht gefunden oder der Schüler hat einen Löschvermerk.")
	@ApiResponse(responseCode = "409", description = "Ein Schüler hat keinen aktuellen Lernabschnitt in einem Jahrgang des Kurses oder keine passende Fachwahl, soll mehreren Kursen desselben Fachs zugeordnet werden "
			+ "oder bei gesperrtem Entfernen sind bereits Daten erfasst.")
	public Response assignKurseSchueler(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Kurse, die Schüler und die Einstellungen", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = KursSchuelerZuordnungRequest.class)))) final List<KursSchuelerZuordnungRequest> daten,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withSchuelerzuordnungWriteAccessStable(request)
				.getKursSchuelerZuordnungController()
				.assignMultiple(daten);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen von Schülern aus mehreren Kursen.
	 *
	 * @param schema    das Datenbankschema
	 * @param daten     je Kurs die ID des Kurses, die IDs der Schüler und die Angabe, ob das Entfernen bei erfassten Daten gesperrt ist
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den geänderten Schülerzuordnungen
	 */
	@POST
	@Path("/schueler/remove")
	@Operation(summary = "Entfernt Schüler aus mehreren Kursen.",
			description = "Entfernt die Schüler aus den Kursen, je Kurs wie beim Entfernen aus einem einzelnen Kurs. Alle Kurse werden in einer Transaktion geändert. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Kursdaten und Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die geänderten Schülerzuordnungen der Kurse",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KursSchuelerZuordnung.class))))
	@ApiResponse(responseCode = "400", description = "Die Anfrage ist fehlerhaft oder ein Kurs kommt mehrfach vor.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Ein Kurs oder ein Schüler wurde nicht gefunden oder der Schüler hat einen Löschvermerk.")
	@ApiResponse(responseCode = "409", description = "Ein Schüler ist nicht im Kurs oder es sind bei gesperrtem Entfernen bereits Daten erfasst.")
	public Response removeKurseSchueler(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Kurse, die Schüler und die Einstellungen", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = KursSchuelerZuordnungRequest.class)))) final List<KursSchuelerZuordnungRequest> daten,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withSchuelerzuordnungWriteAccessStable(request)
				.getKursSchuelerZuordnungController()
				.removeMultiple(daten);
	}


	/**
	 * Die OpenAPI-Methode für das Setzen der Kursart von Schülern mehrerer Kurse.
	 *
	 * @param schema    das Datenbankschema
	 * @param daten     je Kurs die ID des Kurses, die IDs der Schüler und die Kursart
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den geänderten Schülerzuordnungen
	 */
	@POST
	@Path("/schueler/kursart")
	@Operation(summary = "Setzt die Kursart von Schülern mehrerer Kurse.",
			description = "Setzt je Kurs die Kursart der angegebenen Schüler, wie beim Setzen der Kursart in einem einzelnen Kurs. Alle Kurse werden in einer Transaktion geändert. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ändern von Kursdaten und Leistungsdaten besitzt.")
	@ApiResponse(responseCode = "200", description = "Die geänderten Schülerzuordnungen der Kurse",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KursSchuelerZuordnung.class))))
	@ApiResponse(responseCode = "400", description = "Die Anfrage ist fehlerhaft, ein Kurs kommt mehrfach vor oder eine Kursart ist beim Kurs nicht zulässig.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Ein Kurs oder ein Schüler wurde nicht gefunden oder der Schüler hat einen Löschvermerk.")
	@ApiResponse(responseCode = "409", description = "Ein Schüler ist nicht im Kurs oder die Kursart passt nicht zur Fachwahl.")
	public Response setKurseSchuelerKursart(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Kurse, die Schüler und die Kursarten", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = KursSchuelerZuordnungRequest.class)))) final List<KursSchuelerZuordnungRequest> daten,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withSchuelerzuordnungWriteAccessStable(request)
				.getKursSchuelerZuordnungController()
				.setKursartMultiple(daten);
	}


	/**
	 * Die OpenAPI-Methode für das Erstellen eines neuen Kurses mit den angegebenen Kursdaten.
	 *
	 * @param schema                   das Datenbankschema
	 * @param input                    die Daten des neuen Kurses
	 * @param request                  die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den Daten des Kurses
	 */
	@POST
	@Path("/create")
	@Operation(summary = "Erstellt einen neuen Kurs und gibt die zugehörigen Daten zurück.",
			description = "Erstellt einen neuen Kurs und gibt die zugehörigen Daten zurück. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Erstellen eines Kurses besitzt.")
	@ApiResponse(responseCode = "201", description = "Der Kurs wurde erfolgreich erstellt.",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = KursDaten.class)))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um einen Kurs anzulegen.")
	@ApiResponse(responseCode = "404", description = "Der Schuljahresabschnitt, das Fach oder der Lehrer wurde nicht gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addKurs(@PathParam("schema") final String schema, @RequestBody(description = "Die Daten des Kurses", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = KursDaten.class))) final KursCreateRequest input,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withWriteAccessStable(request)
				.getKursController()
				.create(input);
	}


	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer Kurse.
	 *
	 * @param schema    das Datenbankschema
	 * @param ids       die IDs der zu löschenden Kurse
	 * @param request   die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/delete/multiple")
	@Operation(summary = "Entfernt mehrere Kurse.", description = "Entfernt mehrere Kurse. Dabei wird geprüft, ob alle Vorbedingungen zum Entfernen"
			+ "der Kurse erfüllt sind und der SVWS-Benutzer die notwendige Berechtigung hat.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Kurse zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteKurse(@PathParam("schema") final String schema, @RequestBody(description = "Die IDs der zu löschenden Kurse", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> ids,
			@Context final HttpServletRequest request) {
		return KursControllerFactory
				.withDeleteAccessStable(request)
				.getKursController()
				.delete(ids);
	}


	/**
	 * Die OpenAPI-Methode für die Abfrage des Katalogs der gültigen Kursarten.
	 *
	 * @param schema        das Datenbankschema, auf welches die Abfrage ausgeführt werden soll
	 * @param request       die Informationen zur HTTP-Anfrage
	 *
	 * @return              der Katalog der gültigen Kursarten
	 */
	@GET
	@GZIP
	@Path("/allgemein/kursarten")
	@Operation(summary = "Gibt den Katalog der gültigen Kursarten zurück.",
			description = "Erstellt eine Liste aller in dem Katalog vorhanden gültigen Kursarten. "
					+ "Dabei wird geprüft, ob der SVWS-Benutzer die notwendige Berechtigung zum Ansehen von Katalogen besitzt.")
	@ApiResponse(responseCode = "200", description = "Eine Liste von Kursart-Katalog-Einträgen",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ZulaessigeKursartKatalogEintrag.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um Katalog-Einträge anzusehen.")
	@ApiResponse(responseCode = "404", description = "Keine Kursart-Katalog-Einträge gefunden")
	public Response getKatalogKursarten(@PathParam("schema") final String schema, @Context final HttpServletRequest request) {
		return DBBenutzerUtils.run(() -> (new DataKatalogKursarten()).getAll(), request,
				ServerMode.STABLE,
				BenutzerKompetenz.KEINE);
	}

	/**
	 * Die OpenAPI-Methode für die Abfrage der Kurslehrer.
	 *
	 * @param schema       das Datenbankschema, auf welchem die Abfrage ausgeführt werden soll
	 * @param idKurs       die Datenbank-ID zur Identifikation des Kurses
	 * @param request      die Informationen zur HTTP-Anfrage
	 *
	 * @return die Kurslehrer
	 */
	@GET
	@Path("/{idKurs : \\d+}/kursLehrer")
	@Operation(summary = "Liefert zu der ID des Kurses die zugehörigen Kurslehrer.",
			description = "Liefert zu der ID des Kurses die zugehörigen Kurslehrer, insofern der Benutzer die notwendigen Berechtigungen besitzt.")
	@ApiResponse(responseCode = "200", description = "Die Kurslehrer des Kurses",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = KursLehrer.class))))
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Kursdaten anzusehen.")
	public Response getKursLehrer(@PathParam("schema") final String schema, @PathParam("idKurs") final long idKurs, @Context final HttpServletRequest request) {
		return KurslehrerControllerFactory
				.withReadAccessStable(request)
				.getKurslehrerController()
				.getListByIdKurs(idKurs);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen eines Kurslehrers.
	 *
	 * @param schema        das Datenbankschema, auf welchem der Patch ausgeführt werden soll
	 * @param idKurs        Kurs ID
	 * @param idLehrer        Lehrer ID
	 * @param patch         die zu ändernden Attribute des Kurslehrers
	 * @param request        die Informationen zur HTTP-Anfrage
	 *
	 * @return                die HTTP-Antwort mit dem geänderten KursLehrer
	 */
	@PATCH
	@Path("/{idKurs: \\d+}/kursLehrer/{idLehrer: \\d+}")
	@Operation(summary = "Patched den Kurslehrer mit der angegebenen ID.",
			description = "Patched den Kurslehrer mit der angegeben ID, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "200", description = "Der Patch wurde erfolgreich integriert. Der geänderte KursLehrer wird zurückgegeben.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = KursLehrer.class)))
	@ApiResponse(responseCode = "400", description = "Der Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um die Daten zu ändern.")
	@ApiResponse(responseCode = "404", description = "Kein Eintrag mit der angegebenen ID gefunden")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z. B. beim Datenbankzugriff)")
	public Response patchKursLehrer(@PathParam("schema") final String schema, @PathParam("idKurs") final long idKurs,
			@PathParam("idLehrer") final long idLehrer,
			@RequestBody(description = "Der Patch des KursLehrers", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = KursLehrer.class))) final KurslehrerPatchRequest patch,
			@Context final HttpServletRequest request) {
		return KurslehrerControllerFactory
				.withWriteAccessStable(request)
				.getKurslehrerController()
				.patch(idKurs, idLehrer, patch);
	}

	/**
	 * Die OpenAPI-Methode für das Erstellen eines KursLehrers.
	 *
	 * @param schema        das Datenbankschema
	 * @param idKurs        Kurs ID
	 * @param input         die Daten des zu erstellenden KursLehrers
	 * @param request        die Informationen zur HTTP-Anfrage
	 * @return                die HTTP-Antwort mit dem erstellten KursLehrer
	 */
	@POST
	@Path("/{idKurs: \\d+}/kursLehrer/create")
	@Operation(summary = "Erstellt einen neuen KursLehrer und gibt das erstellte Objekt zurück.",
			description = "Erstellt einen neuen Kurslehrer, insofern die notwendigen Berechtigungen vorliegen.")
	@ApiResponse(responseCode = "201", description = "Der KursLehrer wurde erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(implementation = KursLehrer.class)))
	@ApiResponse(responseCode = "400", description = "Der KursLehrer existiert bereits oder die Daten sind fehlerhaft.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um KursLehrer anzulegen.")
	@ApiResponse(responseCode = "404", description = "Der Kurs oder der Lehrer wurde nicht gefunden.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addKursLehrer(@PathParam("schema") final String schema, @PathParam("idKurs") final long idKurs,
			@RequestBody(description = "Die Daten des zu erstellenden KursLehrers.", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							schema = @Schema(implementation = KursLehrer.class))) final KurslehrerCreateRequest input,
			@Context final HttpServletRequest request) {
		return KurslehrerControllerFactory
				.withWriteAccessStable(request)
				.getKurslehrerController()
				.create(idKurs, input);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen mehrerer KursLehrer
	 *
	 * @param schema        das Datenbankschema
	 * @param idKurs        Kurs ID
	 * @param idsLehrer     die IDs der Lehrer, deren Kurslehrer-Eintrag gelöscht werden soll
	 * @param request        die Informationen zur HTTP-Anfrage
	 * @return                die HTTP-Antwort mit dem Status der Lösch-Operationen
	 */
	@DELETE
	@Path("/{idKurs: \\d+}/kursLehrer/delete/multiple")
	@Operation(summary = "Entfernt mehrere KursLehrer.", description = "Entfernt mehrere KursLehrer, insofern die notwendigen Berechtigungen vorhanden sind.")
	@ApiResponse(responseCode = "200", description = "Die Lösch-Operationen wurden ausgeführt. Nicht vorhandene KursLehrer werden je ID in der Antwort als Fehler gemeldet.",
			content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LongIdOperationResponse.class))))
	@ApiResponse(responseCode = "400", description = "Die Liste der IDs ist null oder enthält null-Werte.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat keine Rechte, um KursLehrer zu entfernen.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteKursLehrer(@PathParam("schema") final String schema, @PathParam("idKurs") final long idKurs,
			@RequestBody(description = "Die IDs der zu löschenden Kurslehrer",
					required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON,
					array = @ArraySchema(schema = @Schema(implementation = Long.class)))) final List<Long> idsLehrer,
			@Context final HttpServletRequest request) {
		return KurslehrerControllerFactory
				.withDeleteAccessStable(request)
				.getKurslehrerController()
				.delete(idKurs, idsLehrer);
	}

	/**
	 * Die OpenAPI-Methode für das Erstellen von KursLehrern bei mehreren Kursen.
	 *
	 * @param schema     das Datenbankschema
	 * @param requests   die Daten der zu erstellenden KursLehrer
	 * @param request    die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den betroffenen KursLehrern
	 */
	@POST
	@Path("/kursLehrer/create/multiple")
	@Operation(summary = "Erstellt KursLehrer bei mehreren Kursen.", description = "Erstellt KursLehrer bei mehreren Kursen, insofern die notwendigen Berechtigungen vorliegen. Ist ein Eintrag ungültig, so wird keiner angelegt.")
	@ApiResponse(responseCode = "201", description = "Die KursLehrer wurden erfolgreich hinzugefügt.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = KursLehrer.class))))
	@ApiResponse(responseCode = "400", description = "Ein KursLehrer existiert bereits oder die Daten sind fehlerhaft.")
	@ApiResponse(responseCode = "404", description = "Ein Kurs oder ein Lehrer wurde nicht gefunden.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat nicht die notwendigen Rechte.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response addKurseLehrer(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Daten der zu erstellenden KursLehrer", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = KursLehrer.class)))) final List<KurslehrerBatchCreateRequest> requests,
			@Context final HttpServletRequest request) {
		return KurslehrerControllerFactory
				.withWriteAccessStable(request)
				.getKurslehrerController()
				.createMultiple(requests);
	}

	/**
	 * Die OpenAPI-Methode für das Patchen von KursLehrern mehrerer Kurse.
	 *
	 * @param schema     das Datenbankschema
	 * @param requests   die Patches mit den IDs der Kurse und Lehrer
	 * @param request    die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den betroffenen KursLehrern
	 */
	@PATCH
	@Path("/kursLehrer")
	@Operation(summary = "Patched KursLehrer mehrerer Kurse.", description = "Patched KursLehrer mehrerer Kurse, insofern die notwendigen Berechtigungen vorliegen. Ist ein Patch ungültig, so wird keiner ausgeführt.")
	@ApiResponse(responseCode = "200", description = "Die Patches wurden erfolgreich integriert.",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = KursLehrer.class))))
	@ApiResponse(responseCode = "400", description = "Ein Patch ist fehlerhaft aufgebaut.")
	@ApiResponse(responseCode = "404", description = "Ein KursLehrer wurde nicht gefunden.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat nicht die notwendigen Rechte.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response patchKurseLehrer(@PathParam("schema") final String schema,
			@RequestBody(description = "Die Patches mit den IDs der Kurse und Lehrer", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = KursLehrer.class)))) final List<KurslehrerBatchPatchRequest> requests,
			@Context final HttpServletRequest request) {
		return KurslehrerControllerFactory
				.withWriteAccessStable(request)
				.getKurslehrerController()
				.patchMultiple(requests);
	}

	/**
	 * Die OpenAPI-Methode für das Entfernen von KursLehrern mehrerer Kurse.
	 *
	 * @param schema     das Datenbankschema
	 * @param requests   die zu entfernenden KursLehrer, nur die IDs der Kurse und Lehrer werden verwendet
	 * @param request    die Informationen zur HTTP-Anfrage
	 *
	 * @return die HTTP-Antwort mit den betroffenen KursLehrern
	 */
	@DELETE
	@Path("/kursLehrer/delete/multiple")
	@Operation(summary = "Entfernt KursLehrer mehrerer Kurse.", description = "Entfernt KursLehrer mehrerer Kurse, insofern die notwendigen Berechtigungen vorliegen. Nicht vorhandene KursLehrer werden ignoriert.")
	@ApiResponse(responseCode = "200", description = "Die entfernten KursLehrer",
			content = @Content(mediaType = MediaType.APPLICATION_JSON, array = @ArraySchema(schema = @Schema(implementation = KursLehrer.class))))
	@ApiResponse(responseCode = "400", description = "Eine ID fehlt.")
	@ApiResponse(responseCode = "403", description = "Der SVWS-Benutzer hat nicht die notwendigen Rechte.")
	@ApiResponse(responseCode = "500", description = "Unspezifizierter Fehler (z.B. beim Datenbankzugriff)")
	public Response deleteKurseLehrer(@PathParam("schema") final String schema,
			@RequestBody(description = "Die zu entfernenden KursLehrer, nur die IDs der Kurse und Lehrer werden verwendet", required = true,
					content = @Content(mediaType = MediaType.APPLICATION_JSON,
							array = @ArraySchema(schema = @Schema(implementation = KursLehrer.class)))) final List<KurslehrerIdRequest> requests,
			@Context final HttpServletRequest request) {
		return KurslehrerControllerFactory
				.withDeleteAccessStable(request)
				.getKurslehrerController()
				.deleteMultiple(requests);
	}

}
