package de.svws_nrw.data.lernplattformen;


import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import de.svws_nrw.asd.data.kurse.ZulaessigeKursartKatalogEintrag;
import de.svws_nrw.asd.data.schule.SchuleStammdaten;
import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.core.data.lernplattform.v1.LernplattformV1;
import de.svws_nrw.core.data.lernplattform.v1.LernplattformV1Export;
import de.svws_nrw.core.data.lernplattform.v1.LernplattformV1Fach;
import de.svws_nrw.core.data.lernplattform.v1.LernplattformV1Jahrgang;
import de.svws_nrw.core.data.lernplattform.v1.LernplattformV1Klasse;
import de.svws_nrw.core.data.lernplattform.v1.LernplattformV1Lehrer;
import de.svws_nrw.core.data.lernplattform.v1.LernplattformV1Lerngruppe;
import de.svws_nrw.core.data.lernplattform.v1.LernplattformV1Schueler;
import de.svws_nrw.core.data.schule.Lernplattform;
import de.svws_nrw.data.JSONMapper;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassenLeitung;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.lehrer.DTOLehrer;
import de.svws_nrw.db.dto.current.schild.lehrer.DTOLehrerLernplattform;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernplattform;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.svws.auth.DTOCredentialsLernplattformen;
import de.svws_nrw.db.dto.current.svws.auth.DTOLernplattformen;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.lernplattform.LernplattformService;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Diese Klasse ist der DataManager für die Lernplattformen und stellt die gesammelten Daten bereit. Das zugehörige Core-DTO ist {@link LernplattformV1Export}.
 */
public class DataLernplattformenV1 {

	/** Die Datenbank-Verbindung zum Aggregieren der Informationen aus der DB und zum Schreiben der Informationen bzw. Teilinformationen */
	private final @NotNull DBEntityManager conn;
	private final LernplattformService lernplattformService;

	/** Die ID des Schuljahresabschnitts zu dem die Lernplattform Daten ermittelt werden. */
	private final long idSchuljahresabschnitt;
	private final Clock clock;

	/**
	 * Erstellt einen neuen Datenmanager mit der angegebenen Verbindung
	 *
	 * @param conn                     die Datenbank-Verbindung, welche vom Daten-Manager benutzt werden soll
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param lernplattformService       der Service für den Lernplattformen-Katalog
	 * @param clock                       die Clock, welche für die Zeitmessung verwendet werden soll
	 */
	public DataLernplattformenV1(final @NotNull DBEntityManager conn,
			final long idSchuljahresabschnitt,
			final LernplattformService lernplattformService,
			final Clock clock) {
		this.conn = conn;
		this.idSchuljahresabschnitt = idSchuljahresabschnitt;
		this.lernplattformService = lernplattformService;
		this.clock = clock;
	}

	/**
	 * Gibt die Lernplattform-Daten als mit JSON-Objekt zurück.
	 *
	 * @param idLernplattform ID der Lernplattform
	 *
	 * @return das GZIP-komprimierte JSON-Objekt.
	 */
	public Response getByIdAsResponse(final long idLernplattform) {
		return Response.status(Response.Status.OK).type(MediaType.APPLICATION_JSON).entity(getById(idLernplattform)).build();
	}

	/**
	 * Gibt die Lernplattform-Daten als mit GZIP komprimiertes JSON-Objekt zurück.
	 *
	 * @param idLernplattform ID der Lernplattform
	 *
	 * @return das GZIP-komprimierte JSON-Objekt.
	 *
	 * @throws ApiOperationException   im Fehlerfall
	 */
	public Response getByIdAsGzipResponse(final long idLernplattform) {
		return JSONMapper.gzipFileResponseFromObject(getById(idLernplattform), "lernplattform.json.gz");
	}

	/**
	 * Gibt eine Liste der Lernplattformen als Response zurück
	 *
	 * @return    eine Liste der Lernplattformen als Response
	 */
	public Response getAllAsResponse() {
		final List<LernplattformV1> lernplattformen = Optional.of(this.lernplattformService.getAll())
				.orElse(Collections.emptyList())
				.stream()
				.map(this::map)
				.toList();
		return Response
				.status(Response.Status.OK)
				.type(MediaType.APPLICATION_JSON)
				.entity(lernplattformen)
				.build();
	}

	private LernplattformV1 map(final Lernplattform dto) {
		final LernplattformV1 result = new LernplattformV1();
		result.id = dto.id;
		result.bezeichnung = dto.bezeichnung;
		return result;
	}

	private LernplattformV1Export getById(final long idLernplattform) {
		final LernplattformV1Export lernplattformExport = new LernplattformV1Export();
		// Zeitpunkt der API Anfrage
		lernplattformExport.anfrageZeitpunkt = LocalDateTime.now(clock).toString();

		// Lese Daten zum angefragten Schuljahresabschnitt aus der Datenbank
		final Schuljahresabschnitt schuljahresabschnitt = conn.getUser().schuleGetAbschnittById(idSchuljahresabschnitt);
		if (schuljahresabschnitt == null) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, "Schuljahresabschnitt mit ID %d nicht vorhanden.".formatted(idSchuljahresabschnitt));
		}
		final Map<Long, DTOSchueler> schuelerById = getSchuelerById();
		final Map<Long, DTOCredentialsLernplattformen> mapLernplattformenCredentials = getLernplattformenCredentialsMap(idLernplattform);
		final Map<Long, DTOSchuelerLernplattform> lernplattformByIdSchueler = getLernplattformByIdSchueler(idLernplattform);
		final Map<Long, DTOLehrerLernplattform> lernplattformByIdLehrer = getLernplattformByIdLehrer(idLernplattform);
		final Map<Long, DTOFach> mapFaecher = getFaecherMap();
		final Map<Long, DTOJahrgang> mapJahrgaenge = getJahrgangsMap();
		final Map<Long, DTOKlassen> mapKlassen = getKlassenMap(schuljahresabschnitt);
		final Map<Long, List<DTOKlassenLeitung>> mapKlassenleitungen = getKlassenleitungenMap(mapKlassen);
		final Map<Long, DTOKurs> mapKurse = getKurseMap(schuljahresabschnitt);

		final Map<Long, LernplattformV1Jahrgang> jahrgaengeToExport = new HashMap<>();
		final Map<Long, LernplattformV1Klasse> klassenToExport = new HashMap<>();
		final Map<Long, LernplattformV1Schueler> schuelerToExport = new HashMap<>();
		final Map<Long, LernplattformV1Fach> faecherToExport = new HashMap<>();
		final Map<Long, LernplattformV1Lehrer> lehrerToExport = new HashMap<>();
		final Map<String, LernplattformV1Lerngruppe> lerngruppenToExport = new HashMap<>();

		final AtomicInteger lerngruppenIDZaehler = new AtomicInteger(1);

		// Bestimme alle aktuellen Lernabschnitte des aktuellen Schuljahresabschnittes
		final List<DTOSchuelerLernabschnittsdaten> schuelerLernabschnitte =
				conn.queryList("SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.WechselNr = 0",
								DTOSchuelerLernabschnittsdaten.class, schuljahresabschnitt.id).stream()
						.filter(la -> schuelerById.containsKey(la.Schueler_ID))
						.toList();
		final Set<Long> idsLernabschnitte = schuelerLernabschnitte.stream().map(la -> la.ID).collect(Collectors.toSet());

		// Bestimme die relevanten Schüler Leistungsdaten zu den Lernabschnitten
		final Map<Long, List<DTOSchuelerLeistungsdaten>> mapSchuelerLeistungsdaten = new HashMap<>();
		if (!idsLernabschnitte.isEmpty()) {
			mapSchuelerLeistungsdaten.putAll(conn.queryList(DTOSchuelerLeistungsdaten.QUERY_LIST_BY_ABSCHNITT_ID,
					DTOSchuelerLeistungsdaten.class, idsLernabschnitte).stream().collect(Collectors.groupingBy(l -> l.Abschnitt_ID)));
		}

		// setze Headerdaten im Exportobjekt
		addExportHeaderdaten(lernplattformExport, idLernplattform, schuljahresabschnitt);

		addLehrerToExport(lehrerToExport, lernplattformByIdLehrer, mapLernplattformenCredentials);

		for (final DTOSchuelerLernabschnittsdaten schuelerLernabschnitt : schuelerLernabschnitte) {
			if ((schuelerLernabschnitt.Klassen_ID == null) || (schuelerLernabschnitt.Jahrgang_ID == null)) {
				continue;
			}

			if (zustimmungSchuelerIstVorhanden(lernplattformByIdSchueler, schuelerLernabschnitt.Schueler_ID)) {
				addSchuelerToExport(schuelerToExport, schuelerLernabschnitt, schuelerById, lernplattformByIdSchueler, mapLernplattformenCredentials);
			}
			addFaecherAndLerngruppenToExport(lerngruppenToExport, schuelerToExport, faecherToExport, schuelerLernabschnitt, mapSchuelerLeistungsdaten,
					mapFaecher, schuelerById, schuljahresabschnitt, lerngruppenIDZaehler, mapKurse);
			addKlasseToExport(klassenToExport, schuelerLernabschnitt, mapKlassen, mapKlassenleitungen);
			addJahrgangToExport(jahrgaengeToExport, schuelerLernabschnitt, mapJahrgaenge);


		}

		// Alle Daten dem Exportobjekt hinzufügen
		lernplattformExport.jahrgaenge.addAll(jahrgaengeToExport.values());
		lernplattformExport.klassen.addAll(klassenToExport.values());
		lernplattformExport.lehrer.addAll(lehrerToExport.values());
		lernplattformExport.faecher.addAll(faecherToExport.values());
		lernplattformExport.lerngruppen.addAll(lerngruppenToExport.values());
		lernplattformExport.schueler.addAll(schuelerToExport.values());

		// Alle Listen im resultierenden Exportobjekt nach ID aufsteigend sortieren
		lernplattformExport.jahrgaenge.sort(Comparator.comparingLong(jahrgang -> jahrgang.id));
		lernplattformExport.klassen.sort(Comparator.comparingLong(klasse -> klasse.id));
		lernplattformExport.lehrer.sort(Comparator.comparingLong(lehrer -> lehrer.id));
		lernplattformExport.faecher.sort(Comparator.comparingLong(faecher -> faecher.id));
		lernplattformExport.lerngruppen.sort(Comparator.comparingLong(lerngruppe -> lerngruppe.id));
		lernplattformExport.schueler.sort(Comparator.comparingLong(schueler -> schueler.id));

		// Zeitpunkt der API Antwort
		lernplattformExport.antwortZeitpunkt = LocalDateTime.now(clock).toString();

		return lernplattformExport;
	}

	private Map<Long, DTOLehrerLernplattform> getLernplattformByIdLehrer(final long idLernplattform) {
		return conn
				.queryList(DTOLehrerLernplattform.QUERY_BY_LERNPLATTFORMID, DTOLehrerLernplattform.class, idLernplattform)
				.stream()
				.collect(Collectors.toMap(lernplattform -> lernplattform.LehrerID, lernplattform -> lernplattform));
	}

	private Map<Long, DTOCredentialsLernplattformen> getLernplattformenCredentialsMap(final long idLernplattform) {
		return conn.queryList(DTOCredentialsLernplattformen.QUERY_BY_LERNPLATTFORMID, DTOCredentialsLernplattformen.class, idLernplattform)
				.stream()
				.collect(Collectors.toMap(credentials -> credentials.ID, credentials -> credentials));
	}

	private Map<Long, DTOSchuelerLernplattform> getLernplattformByIdSchueler(final long idLernplattform) {
		return conn.queryList(DTOSchuelerLernplattform.QUERY_BY_LERNPLATTFORMID, DTOSchuelerLernplattform.class, idLernplattform).stream()
				.collect(Collectors.toMap(lernplattform -> lernplattform.SchuelerID, lernplattform -> lernplattform));
	}

	private void addExportHeaderdaten(final LernplattformV1Export lernplattformExport, final long idLernplattform,
			final Schuljahresabschnitt schuljahresabschnitt) {
		final DTOLernplattformen lernplattformDto = getLernplattform(idLernplattform);
		final SchuleStammdaten schuleStammdaten = conn.getUser().schuleGetStammdaten(); // geht das wirklich über den Nutzer? Wie wird der Nutzer erstellt?
		lernplattformExport.schulnummer = schuleStammdaten.schulNr;
		lernplattformExport.schuljahr = schuljahresabschnitt.schuljahr;
		lernplattformExport.idSchuljahresabschnitt = schuljahresabschnitt.id;
		lernplattformExport.mailadresse = schuleStammdaten.email;
		lernplattformExport.schulbezeichnung = schuleStammdaten.bezeichnung1 + schuleStammdaten.bezeichnung2 + schuleStammdaten.bezeichnung3;
		lernplattformExport.idLernplattform = lernplattformDto.id;
		lernplattformExport.lernplattformBezeichnung = lernplattformDto.bezeichnung;
	}

	private void addFaecherAndLerngruppenToExport(final Map<String, LernplattformV1Lerngruppe> lerngruppenToExport,
			final Map<Long, LernplattformV1Schueler> schuelerToExport,
			final Map<Long, LernplattformV1Fach> faecherToExport,
			final DTOSchuelerLernabschnittsdaten schuelerLernabschnittsdaten,
			final Map<Long, List<DTOSchuelerLeistungsdaten>> mapSchuelerLeistungsdaten,
			final Map<Long, DTOFach> mapFaecher,
			final Map<Long, DTOSchueler> mapSchueler,
			final Schuljahresabschnitt abschnitt,
			final AtomicInteger lerngruppenIDZaehler,
			final Map<Long, DTOKurs> mapKurse) {
		final DTOSchueler schuelerDto = mapSchueler.get(schuelerLernabschnittsdaten.Schueler_ID);
		if (schuelerDto == null) {
			throw new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR,
					"Schueler mit ID %d nicht vorhanden.".formatted(schuelerLernabschnittsdaten.Schueler_ID));
		}

		final List<DTOSchuelerLeistungsdaten> schuelerLeistungsdatenList =
				mapSchuelerLeistungsdaten.getOrDefault(schuelerLernabschnittsdaten.ID, Collections.emptyList());
		for (final DTOSchuelerLeistungsdaten schuelerLeistungsdaten : schuelerLeistungsdatenList) {
			if (schuelerLeistungsdaten.Fachlehrer_ID == null) {
				continue;
			}

			final DTOFach fachDto = mapFaecher.get(schuelerLeistungsdaten.Fach_ID);
			if (fachDto == null) {
				throw new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR,
						"Fach mit ID %d nicht vorhanden.".formatted(schuelerLeistungsdaten.Fach_ID));
			}

			addFachToExport(faecherToExport, fachDto);
			final Optional<LernplattformV1Lerngruppe> lernplattformLerngruppe =
					addLerngruppeToExport(lerngruppenToExport, abschnitt, lerngruppenIDZaehler, mapKurse,
							schuelerLeistungsdaten, fachDto, schuelerLernabschnittsdaten.Klassen_ID);

			lernplattformLerngruppe.ifPresent(lerngruppe -> addLerngruppeToSchuelerExport(schuelerToExport, schuelerDto, lerngruppe));
		}
	}

	private static void addLerngruppeToSchuelerExport(final Map<Long, LernplattformV1Schueler> schuelerToExport, final DTOSchueler schuelerDto,
			final LernplattformV1Lerngruppe lernplattformLerngruppe) {
		final LernplattformV1Schueler lernplattformSchueler = schuelerToExport.get(schuelerDto.ID);
		if (lernplattformSchueler != null) {
			lernplattformSchueler.idsLerngruppen.add(lernplattformLerngruppe.id);
		}
	}

	private void addFachToExport(final Map<Long, LernplattformV1Fach> faecherToExport, final DTOFach fachDto) {
		// Prüfen, ob Fach bereits im Export enthalten ist
		if (faecherToExport.containsKey(fachDto.ID)) {
			return;
		}

		final LernplattformV1Fach lernplattformFach = new LernplattformV1Fach();
		lernplattformFach.id = fachDto.ID;
		lernplattformFach.kuerzel = fachDto.StatistikKuerzel;
		lernplattformFach.kuerzelAnzeige = fachDto.Kuerzel;
		lernplattformFach.istFremdsprache = fachDto.IstFremdsprache;

		faecherToExport.put(lernplattformFach.id, lernplattformFach);
	}

	private Optional<LernplattformV1Lerngruppe> addLerngruppeToExport(final Map<String, LernplattformV1Lerngruppe> lerngruppenToExport,
			final Schuljahresabschnitt abschnitt,
			final AtomicInteger lerngruppenIDZaehler,
			final Map<Long, DTOKurs> mapKurse,
			final DTOSchuelerLeistungsdaten schuelerLeistungsdaten,
			final DTOFach fachDto,
			final long klassenId) {
		// Epochalfächer sollen nicht im zweiten Schuljahresabschnitt exportiert werden
		if (istEpochalfach(schuelerLeistungsdaten) && (abschnitt.abschnitt == 2)) {
			return Optional.empty();
		}

		// Hier wird die temporäre LerngruppenID erstellt, mit der in der Klasse Lernplattformdaten gearbeitet wird.
		// Es wird eine eindeutige ID benötigt, die Kurs- und Klassenübergreifend diese Lerngruppe identifiziert.
		final String lerngruppenID = buildLerngruppenID(schuelerLeistungsdaten, klassenId);

		// Prüfen, ob Lerngruppe bereits im Export enthalten ist
		if (lerngruppenToExport.containsKey(lerngruppenID)) {
			return Optional.of(lerngruppenToExport.get(lerngruppenID));
		}

		final ZulaessigeKursart kursart = getKursart(schuelerLeistungsdaten);
		final String kursartAllg = getKursartAllg(abschnitt, kursart);

		final LernplattformV1Lerngruppe lernplattformLerngruppe = new LernplattformV1Lerngruppe();
		// Unterscheidung zwischen den beiden Lerngruppen-Typen (Klasse / Kurs)
		if (schuelerLeistungsdaten.Kurs_ID == null) {
			lernplattformLerngruppe.id = lerngruppenIDZaehler.getAndIncrement();
			lernplattformLerngruppe.idIntern = klassenId;
			lernplattformLerngruppe.idFach = schuelerLeistungsdaten.Fach_ID;
			lernplattformLerngruppe.idKursart = null;
			lernplattformLerngruppe.bezeichnung = fachDto.Kuerzel;
			lernplattformLerngruppe.kursartKuerzel = kursartAllg;
			lernplattformLerngruppe.bilingualeSprache = fachDto.schluesselBilingualeSprache;
			lernplattformLerngruppe.wochenstunden = (schuelerLeistungsdaten.Wochenstunden == null) ? null : schuelerLeistungsdaten.Wochenstunden;
			lernplattformLerngruppe.idsLehrer.add(schuelerLeistungsdaten.Fachlehrer_ID);
		} else {
			final DTOKurs kurs = mapKurse.get(schuelerLeistungsdaten.Kurs_ID);
			if (kurs == null) {
				throw new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR,
						"Kurs mit ID %d nicht vorhanden.".formatted(schuelerLeistungsdaten.Kurs_ID));
			}
			lernplattformLerngruppe.id = lerngruppenIDZaehler.getAndIncrement();
			lernplattformLerngruppe.idIntern = schuelerLeistungsdaten.Kurs_ID;
			lernplattformLerngruppe.idFach = schuelerLeistungsdaten.Fach_ID;
			lernplattformLerngruppe.idKursart = (kursart == null) ? null : Integer.parseInt(kursart.daten(abschnitt.schuljahr).nummer);
			lernplattformLerngruppe.bezeichnung = kurs.KurzBez;
			lernplattformLerngruppe.kursartKuerzel = kursartAllg;
			lernplattformLerngruppe.bilingualeSprache = fachDto.schluesselBilingualeSprache;
			lernplattformLerngruppe.wochenstunden = kurs.WochenStd;
			lernplattformLerngruppe.idsLehrer.add(kurs.Lehrer_ID);
		}

		lerngruppenToExport.put(lerngruppenID, lernplattformLerngruppe);

		return Optional.of(lernplattformLerngruppe);
	}

	@Nonnull
	private static String buildLerngruppenID(final DTOSchuelerLeistungsdaten schuelerLeistungsdaten, final long klassenId) {
		return (schuelerLeistungsdaten.Kurs_ID == null)
				? ("Klasse:" + klassenId + "/" + schuelerLeistungsdaten.Fach_ID)
				: ("Kurs:" + schuelerLeistungsdaten.Kurs_ID);
	}

	private static boolean istEpochalfach(final DTOSchuelerLeistungsdaten schuelerLeistungsdaten) {
		return Boolean.TRUE.equals(schuelerLeistungsdaten.VorherAbgeschl);
	}

	private String getKursartAllg(final Schuljahresabschnitt abschnitt, final ZulaessigeKursart kursart) {
		if (kursart == null) {
			return null;
		}

		final ZulaessigeKursartKatalogEintrag kursartEintrag = kursart.daten(abschnitt.schuljahr);
		return ((kursartEintrag.kuerzelAllg == null) || kursartEintrag.kuerzelAllg.isEmpty()) ? kursartEintrag.kuerzel : kursartEintrag.kuerzelAllg;
	}

	private ZulaessigeKursart getKursart(final DTOSchuelerLeistungsdaten schuelerLeistungsdaten) {
		return (schuelerLeistungsdaten.Kurs_ID == null) ? null : ZulaessigeKursart.data().getWertByKuerzel(schuelerLeistungsdaten.Kursart);
	}

	private void addSchuelerToExport(final Map<Long, LernplattformV1Schueler> schuelerToExport,
			final DTOSchuelerLernabschnittsdaten schuelerLernabschnittsdaten,
			final Map<Long, DTOSchueler> mapSchueler,
			final Map<Long, DTOSchuelerLernplattform> mapSchuelerLernplattformen,
			final Map<Long, DTOCredentialsLernplattformen> mapLernplattformenCredentials) {
		final DTOSchueler schuelerDto = mapSchueler.get(schuelerLernabschnittsdaten.Schueler_ID);
		final DTOSchuelerLernplattform schuelerLernplattformenDto = mapSchuelerLernplattformen.get(schuelerDto.ID);
		final DTOCredentialsLernplattformen schuelerCredentialsDto =
				(schuelerLernplattformenDto != null) ? mapLernplattformenCredentials.get(schuelerLernplattformenDto.CredentialID) : null;

		final LernplattformV1Schueler lernplattformSchueler = new LernplattformV1Schueler();
		lernplattformSchueler.id = schuelerDto.ID;
		lernplattformSchueler.geschlecht = schuelerDto.Geschlecht.kuerzel;
		lernplattformSchueler.geburtsdatum = schuelerDto.Geburtsdatum;
		lernplattformSchueler.vorname = schuelerDto.Vorname;
		lernplattformSchueler.nachname = schuelerDto.Nachname;
		lernplattformSchueler.idJahrgang = schuelerLernabschnittsdaten.Jahrgang_ID;
		lernplattformSchueler.idKlasse = schuelerLernabschnittsdaten.Klassen_ID;
		lernplattformSchueler.status = schuelerDto.idStatus;

		if (schuelerCredentialsDto != null) {
			lernplattformSchueler.lernplattformlogin.benutzername = schuelerCredentialsDto.Benutzername;
			lernplattformSchueler.lernplattformlogin.initialpasswort = schuelerCredentialsDto.Initialkennwort;
		}

		schuelerToExport.put(lernplattformSchueler.id, lernplattformSchueler);
	}

	private void addJahrgangToExport(final Map<Long, LernplattformV1Jahrgang> jahrgaengeToExport,
			final DTOSchuelerLernabschnittsdaten lernabschnittsdaten,
			final Map<Long, DTOJahrgang> mapJahrgaenge) {
		// Prüfen, ob Jahrgang bereits im Export enthalten ist
		if (jahrgaengeToExport.containsKey(lernabschnittsdaten.Jahrgang_ID)) {
			return;
		}

		final DTOJahrgang jahrgang = mapJahrgaenge.get(lernabschnittsdaten.Jahrgang_ID);
		if (jahrgang == null) {
			throw new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR,
					"Jahrgang mit ID %d nicht vorhanden.".formatted(lernabschnittsdaten.Jahrgang_ID));
		}

		final LernplattformV1Jahrgang lernplattformJahrgang = new LernplattformV1Jahrgang();
		lernplattformJahrgang.id = jahrgang.ID;
		lernplattformJahrgang.kuerzelAnzeige = jahrgang.InternKrz;
		lernplattformJahrgang.kuerzel = jahrgang.ASDJahrgang;
		lernplattformJahrgang.bezeichnung = jahrgang.ASDBezeichnung;

		jahrgaengeToExport.put(lernplattformJahrgang.id, lernplattformJahrgang);
	}

	private void addKlasseToExport(final Map<Long, LernplattformV1Klasse> klassenToExport,
			final DTOSchuelerLernabschnittsdaten lernabschnittsdaten,
			final Map<Long, DTOKlassen> mapKlassen,
			final Map<Long, List<DTOKlassenLeitung>> mapKlassenleitungen) {
		// Prüfen, ob Klasse bereits im Export enthalten ist
		if (klassenToExport.containsKey(lernabschnittsdaten.Klassen_ID)) {
			return;
		}

		final DTOKlassen dtoKlasse = mapKlassen.get(lernabschnittsdaten.Klassen_ID);
		if (dtoKlasse == null) {
			throw new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR,
					"Klasse mit ID %d nicht vorhanden.".formatted(lernabschnittsdaten.Klassen_ID));
		}

		final LernplattformV1Klasse lernplattformKlasse = new LernplattformV1Klasse();
		lernplattformKlasse.id = dtoKlasse.ID;
		lernplattformKlasse.idJahrgang = dtoKlasse.Jahrgang_ID;
		lernplattformKlasse.kuerzel = dtoKlasse.ASDKlasse;
		lernplattformKlasse.kuerzelAnzeige = dtoKlasse.Klasse;

		final List<DTOKlassenLeitung> klassenleitungen = mapKlassenleitungen.getOrDefault(lernplattformKlasse.id, Collections.emptyList());
		for (final DTOKlassenLeitung klassenleitungDto : klassenleitungen) {
			lernplattformKlasse.idsKlassenlehrer.add(klassenleitungDto.Lehrer_ID);
		}

		klassenToExport.put(dtoKlasse.ID, lernplattformKlasse);
	}

	private void addLehrerToExport(final Map<Long, LernplattformV1Lehrer> lehrerToExport,
			final Map<Long, DTOLehrerLernplattform> lernplattformByLehrerId,
			final Map<Long, DTOCredentialsLernplattformen> mapLernplattformenCredentials) {
		this.conn
				.queryList(DTOLehrer.QUERY_BY_SICHTBAR, DTOLehrer.class, true).stream()
				.filter(zustimmungLehrerIstVorhanden(lernplattformByLehrerId))
				.map(lehrer -> mapLehrer(lernplattformByLehrerId, mapLernplattformenCredentials, lehrer))
				.forEach(lernplattformV1Lehrer -> lehrerToExport.put(lernplattformV1Lehrer.id, lernplattformV1Lehrer));
	}

	private static LernplattformV1Lehrer mapLehrer(final Map<Long, DTOLehrerLernplattform> lernplattformByLehrerId,
			final Map<Long, DTOCredentialsLernplattformen> mapLernplattformenCredentials, final DTOLehrer lehrer) {
		final LernplattformV1Lehrer lernplattformLehrer = new LernplattformV1Lehrer();
		lernplattformLehrer.id = lehrer.ID;
		lernplattformLehrer.vorname = lehrer.Vorname;
		lernplattformLehrer.nachname = lehrer.Nachname;
		lernplattformLehrer.geschlecht = lehrer.Geschlecht.kuerzel;
		lernplattformLehrer.kuerzel = lehrer.Kuerzel;
		lernplattformLehrer.emailDienstlich = lehrer.eMailDienstlich;

		final DTOLehrerLernplattform dtoLehrerLernplattform = lernplattformByLehrerId.get(lernplattformLehrer.id);
		final DTOCredentialsLernplattformen lehrerCredentials =
				(dtoLehrerLernplattform != null) ? mapLernplattformenCredentials.get(dtoLehrerLernplattform.CredentialID) : null;
		if (lehrerCredentials != null) {
			lernplattformLehrer.lernplattformlogin.benutzername = lehrerCredentials.Benutzername;
			lernplattformLehrer.lernplattformlogin.initialpasswort = lehrerCredentials.Initialkennwort;
		}
		return lernplattformLehrer;
	}

	private static Predicate<DTOLehrer> zustimmungLehrerIstVorhanden(final Map<Long, DTOLehrerLernplattform> lernplattformByLehrerId) {
		return lehrer -> {
			final DTOLehrerLernplattform dto = lernplattformByLehrerId.get(lehrer.ID);
			if (dto == null) {
				return false;
			}

			return Boolean.TRUE.equals(dto.EinwilligungNutzung);
		};
	}

	private static boolean zustimmungSchuelerIstVorhanden(final Map<Long, DTOSchuelerLernplattform> lernplattformBySchuelerId, final Long idSchueler) {
		final DTOSchuelerLernplattform dto = lernplattformBySchuelerId.get(idSchueler);
		if (dto == null) {
			return false;
		}

		return Boolean.TRUE.equals(dto.EinwilligungNutzung);
	}


	private DTOLernplattformen getLernplattform(final Long idLernplattform) {
		final DTOLernplattformen dtoLernplattform = conn.queryByKey(DTOLernplattformen.class, idLernplattform);
		if (dtoLernplattform == null) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, "Lernplattform mit ID %d nicht vorhanden.".formatted(idLernplattform));
		}
		return dtoLernplattform;
	}

	private Map<Long, DTOKurs> getKurseMap(final Schuljahresabschnitt abschnitt) {
		final List<DTOKurs> kurse = conn.queryList(DTOKurs.QUERY_BY_SCHULJAHRESABSCHNITTS_ID, DTOKurs.class, abschnitt.id);
		return kurse.stream().collect(Collectors.toMap(k -> k.ID, k -> k));
	}

	private Map<Long, List<DTOKlassenLeitung>> getKlassenleitungenMap(final Map<Long, DTOKlassen> mapKlassen) {
		if (mapKlassen.isEmpty()) {
			return new HashMap<>();
		}
		return conn.queryList(DTOKlassenLeitung.QUERY_LIST_BY_KLASSEN_ID, DTOKlassenLeitung.class, mapKlassen.keySet()).stream()
				.collect(Collectors.groupingBy(kl -> kl.Klassen_ID));
	}

	private Map<Long, DTOSchueler> getSchuelerById() {
		final Schuljahresabschnitt aktuellerSchuljahresabschnitt = conn.getUser().schuleGetSchuljahresabschnitt();
		return conn.queryList(DTOSchueler.QUERY_BY_SCHULJAHRESABSCHNITTS_ID, DTOSchueler.class, aktuellerSchuljahresabschnitt.id)
				.stream()
				.filter(s -> Boolean.FALSE.equals(s.hatLoeschvermerk) && schuelerStatusIsValid(s.idStatus, aktuellerSchuljahresabschnitt))
				.collect(Collectors.toMap(s -> s.ID, s -> s));
	}

	private static boolean schuelerStatusIsValid(final Integer idStatus, final Schuljahresabschnitt aktuellerSchuljahresabschnitt) {
		return (idStatus == SchuelerStatus.AKTIV.daten(aktuellerSchuljahresabschnitt.schuljahr).id)
				|| (idStatus == SchuelerStatus.EXTERN.daten(aktuellerSchuljahresabschnitt.schuljahr).id)
				|| (idStatus == SchuelerStatus.BEURLAUBT.daten(aktuellerSchuljahresabschnitt.schuljahr).id);
	}

	private Map<Long, DTOFach> getFaecherMap() {
		final List<DTOFach> faecher = conn.queryAll(DTOFach.class);
		return faecher.stream().collect(Collectors.toMap(f -> f.ID, f -> f));
	}

	private Map<Long, DTOJahrgang> getJahrgangsMap() {
		final List<DTOJahrgang> jahrgaenge = conn.queryAll(DTOJahrgang.class);
		return jahrgaenge.stream().collect(Collectors.toMap(j -> j.ID, j -> j));
	}

	private Map<Long, DTOKlassen> getKlassenMap(final Schuljahresabschnitt abschnitt) {
		final List<DTOKlassen> klassen = conn.queryList(DTOKlassen.QUERY_BY_SCHULJAHRESABSCHNITTS_ID, DTOKlassen.class, abschnitt.id);
		return klassen.stream().collect(Collectors.toMap(e -> e.ID, e -> e));
	}

}
