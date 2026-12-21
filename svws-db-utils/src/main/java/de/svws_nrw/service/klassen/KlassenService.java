package de.svws_nrw.service.klassen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.asd.data.klassen.KlassenDaten;
import de.svws_nrw.asd.data.schule.Schuljahresabschnitt;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.utils.schule.PruefungsordnungUtils;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.klassen.DTOKlassen;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.klassen.KlassenMapper;
import de.svws_nrw.mapper.klassen.KlassenMappingContext;
import de.svws_nrw.repo.RepositoryException;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.schule.teilstandort.TeilstandortRepository;
import de.svws_nrw.service.schule.EigeneSchuleService;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import jakarta.ws.rs.core.Response;

/**
 * Service-Klasse für den Zugriff auf Klassen (Lesen, Anlegen, Ändern und Löschen) und für die Default-Sortierung.
 * <p>
 * Der Service bestimmt die Klassen und prüft die Eingaben. Das Laden der Daten, die für das Mapping benötigt werden
 * (Klassenleitungen, Schüler, Schuljahresabschnitte, Nachbarklassen), übernimmt der {@link KlassenMappingContextLoader}.
 * Beim Anlegen und Ändern prüft der Service die Attribute mit Datenbankbezug und setzt sie, alle übrigen Attribute überträgt der
 * {@link KlassenMapper}. Die Klassenleitungen ersetzt der {@link KlassenleitungService}, die Default-Sortierung setzt der {@link KlassenDefaultSorter}.
 * Geänderte Werte der Klassen übernimmt der {@link KlassenLernabschnittUpdater} in die Lernabschnitte der Schüler.
 */
public final class KlassenService {

	private static final String ID_NICHT_NULL = "Die ID für die Klasse darf nicht null sein.";
	private static final String IDS_NICHT_NULL = "Die IDs für die Klassen dürfen nicht null sein.";
	private static final String KLASSE_NICHT_GEFUNDEN = "Keine Klasse zur ID %d gefunden.";
	private static final String KLASSEN_NICHT_ALLE_GEFUNDEN = "Es wurden nicht alle Klassen zu den IDs gefunden.";
	private static final String ABSCHNITT_UNGUELTIG_BEIM_ANLEGEN =
			"Eine Klasse kann nur mit einem gültigen Schuljahresabschnitt angelegt werden. Die ID %d ist ungültig.";
	private static final String KEINE_KLASSEN_GEFUNDEN = "Es wurden keine Klassen zu den IDs gefunden.";
	private static final String KLASSE_HAT_SCHUELER = "Klasse %s (ID: %d) hat noch %d verknüpfte(n) Schüler.";
	private static final String KUERZEL_EXISTIERT_BEREITS = "Die Klasse %s existiert bereits im Schuljahresabschnitt %d";
	private static final String KUERZEL_DOPPELT = "Das Kürzel %s ist in den Änderungen mehrfach angegeben.";
	private static final String JAHRGANG_NICHT_GEFUNDEN = "Der Jahrgang mit der ID %d konnte nicht gefunden werden.";
	private static final String KEIN_TEILSTANDORT = "Es ist kein Teilstandort definiert, es muss mindestens ein Teilstandort hinterlegt sein.";
	private static final String TEILSTANDORT_NICHT_GEFUNDEN = "Der Teilstandort %s wurde nicht gefunden.";
	private static final String FACHKLASSE_NICHT_GEFUNDEN = "Es konnte keine Fachklasse für die ID %d gefunden werden.";
	private static final String PRUEFUNGSORDNUNG_UNZULAESSIG = "Die Prüfungsordnung %s ist im Schuljahr %d/%02d für die Schulform, die Schulgliederung "
			+ "und den Jahrgang der Klasse %s nicht zulässig.";
	private static final String PRUEFUNGSORDNUNG_UNZULAESSIG_SCHUELER = "Die Prüfungsordnung %s ist im Schuljahr %d/%02d für die Schulgliederung "
			+ "oder den Jahrgang von %d Schüler(n) der Klasse %s nicht zulässig.";
	private static final String VORGAENGERKLASSE_NICHT_GEFUNDEN = "Die Vorgängerklasse mit der ID %d wurde nicht gefunden.";
	private static final String FOLGEKLASSE_NICHT_GEFUNDEN = "Die Folgeklasse mit der ID %d wurde nicht gefunden.";
	private static final String VORGAENGERKLASSE_FALSCHER_ABSCHNITT =
			"Die ID für die Vorgängerklasse gehört nicht zu einer Klasse aus dem vorigen Schuljahresabschnitt.";
	private static final String FOLGEKLASSE_FALSCHER_ABSCHNITT =
			"Die ID für die Folgeklasse gehört nicht zu einer Klasse aus dem nachfolgenden Schuljahresabschnitt.";

	private final KlassenRepository klassenRepository;
	private final JahrgangRepository jahrgangRepository;
	private final TeilstandortRepository teilstandortRepository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final FachklasseRepository fachklasseRepository;
	private final SchuljahresabschnittService schuljahresabschnittService;
	private final KlassenMappingContextLoader kontextLoader;
	private final KlassenMapper klassenMapper;
	private final EigeneSchuleService eigeneSchuleService;
	private final KlassenleitungService klassenleitungService;
	private final KlassenDefaultSorter defaultSorter;
	private final KlassenLernabschnittUpdater lernabschnittUpdater;

	/**
	 * Eine Klasse mit den zu ändernden Attributen.
	 *
	 * @param klasse    die Klasse
	 * @param request   der Request mit den zu ändernden Attributen
	 */
	private record KlassenPatch(DTOKlassen klasse, KlassenPatchRequest request) { }

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param repositories                  die Repositories, die der Service benötigt
	 * @param schuljahresabschnittService   der Service für die Schuljahresabschnitte
	 * @param eigeneSchuleService           der Service für die Daten der eigenen Schule (Schulform)
	 * @param kontextLoader                 der Loader für die Daten, die für das Mapping der Klassen benötigt werden
	 * @param klassenMapper                 der Mapper für die Konvertierung der Klassen
	 * @param klassenleitungService         der Service, der die Klassenleitungen einer Klasse ersetzt
	 * @param defaultSorter                 der Sorter, der die Default-Sortierung der Klassen setzt
	 */
	KlassenService(
			final KlassenRepositories repositories,
			final SchuljahresabschnittService schuljahresabschnittService,
			final EigeneSchuleService eigeneSchuleService,
			final KlassenMappingContextLoader kontextLoader,
			final KlassenMapper klassenMapper,
			final KlassenleitungService klassenleitungService,
			final KlassenDefaultSorter defaultSorter) {
		this.klassenRepository = repositories.klassenRepository();
		this.jahrgangRepository = repositories.jahrgangRepository();
		this.teilstandortRepository = repositories.teilstandortRepository();
		this.lernabschnittRepository = repositories.lernabschnittRepository();
		this.fachklasseRepository = repositories.fachklasseRepository();
		this.schuljahresabschnittService = schuljahresabschnittService;
		this.eigeneSchuleService = eigeneSchuleService;
		this.kontextLoader = kontextLoader;
		this.klassenMapper = klassenMapper;
		this.klassenleitungService = klassenleitungService;
		this.defaultSorter = defaultSorter;
		this.lernabschnittUpdater = new KlassenLernabschnittUpdater(repositories.lernabschnittRepository());
	}

	/**
	 * Bestimmt die Daten einer Klasse inklusive der Schüler der Klasse.
	 *
	 * @param id   die ID der Klasse
	 *
	 * @return die Daten der Klasse
	 */
	public KlassenDaten getById(final Long id) {
		return toKlassenDaten(List.of(getDtoById(id)), true).getFirst();
	}

	/**
	 * Bestimmt die Daten aller Klassen eines Schuljahresabschnitts.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param mitSchueler              gibt an, ob die Schüler der Klassen mitgeliefert werden sollen
	 *
	 * @return die Daten der Klassen, bzw. eine leere Liste, wenn der Schuljahresabschnitt keine Klassen enthält
	 */
	public List<KlassenDaten> getListBySchuljahresabschnitt(final long idSchuljahresabschnitt, final boolean mitSchueler) {
		// Der Abschnitt wird auch dann geprüft, wenn er keine Klassen enthält. Der Loader lädt ihn später erneut, was durch den Cache der Verbindung nichts kostet.
		schuljahresabschnittService.getById(idSchuljahresabschnitt);
		return toKlassenDaten(klassenRepository.getListBySchuljahresabschnitt(idSchuljahresabschnitt), mitSchueler);
	}

	/**
	 * Bestimmt die Daten der Klassen zu den übergebenen IDs inklusive der Schüler der Klassen. Die Klassen werden in der
	 * Reihenfolge der IDs zurückgegeben, wobei doppelte IDs nur einmal berücksichtigt werden.
	 *
	 * @param ids   die IDs der Klassen
	 *
	 * @return die Daten der Klassen mit Schülern, bzw. eine leere Liste, wenn keine IDs übergeben wurden
	 */
	public List<KlassenDaten> getListByIdsMitSchueler(final List<Long> ids) {
		return getListByIds(ids, true);
	}

	/**
	 * Bestimmt die Daten der Klassen zu den übergebenen IDs. Die Klassen werden in der Reihenfolge der IDs
	 * zurückgegeben, wobei doppelte IDs nur einmal berücksichtigt werden.
	 *
	 * @param ids           die IDs der Klassen
	 * @param mitSchueler   gibt an, ob die Schüler der Klassen mitgeliefert werden sollen
	 *
	 * @return die Daten der Klassen, bzw. eine leere Liste, wenn keine IDs übergeben wurden
	 */
	public List<KlassenDaten> getListByIds(final List<Long> ids, final boolean mitSchueler) {
		return toKlassenDaten(getDtosByIds(ids), mitSchueler);
	}

	/**
	 * Legt eine neue Klasse an. Nicht angegebene Attribute werden mit den Standardwerten der Schulform vorbelegt. Angegebene
	 * Klassenleitungen werden in der Reihenfolge der Liste angelegt.
	 *
	 * @param request   der Request mit den Attributen der neuen Klasse
	 *
	 * @return die Daten der neuen Klasse
	 */
	public KlassenDaten create(final KlassenCreateRequest request) {
		return TransactionSupport.transactional(() -> {
			final var abschnitt = getAbschnittFuerNeueKlasse(request.idSchuljahresabschnitt);
			final var dto = createDto(request, abschnitt, eigeneSchuleService.getSchulform());
			klassenRepository.create(dto);
			createKlassenleitungen(dto.ID, request.klassenLeitungen);

			return toKlassenDaten(List.of(dto), true).getFirst();
		});
	}

	/**
	 * Ändert die Attribute einer Klasse. Nur die im Request gesetzten Attribute werden geändert. Geänderte Werte für Jahrgang,
	 * Schulgliederung, Fachklasse, Klassenart, Organisationsform, Reformpädagogik und Prüfungsordnung werden auch in die aktuellen Lernabschnitte der
	 * Schüler der Klasse übernommen.
	 *
	 * @param id        die ID der Klasse
	 * @param request   der Request mit den zu ändernden Attributen
	 *
	 * @return die Daten der geänderten Klasse
	 */
	public KlassenDaten patch(final Long id, final KlassenPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			final var dto = getDtoById(id);
			applyPatches(List.of(new KlassenPatch(dto, request)));

			return toKlassenDaten(List.of(dto), true).getFirst();
		});
	}

	/**
	 * Ändert die Attribute mehrerer Klassen wie {@link #patch(Long, KlassenPatchRequest)}. Die Operation läuft in einer Transaktion:
	 * Ist ein Request ungültig, so wird keine Klasse geändert.
	 *
	 * @param requests   die Requests mit den IDs der Klassen und den zu ändernden Attributen
	 *
	 * @return die Daten der geänderten Klassen einschließlich der Schüler in der Reihenfolge der Requests
	 */
	public List<KlassenDaten> patchMultiple(final List<KlassenBatchPatchRequest> requests) {
		return TransactionSupport.transactional(() -> {
			final var klassen = getDtosByIds(requests.stream()
					.map(request -> request.id)
					.toList());
			final var klassenById = klassen.stream()
					.collect(Collectors.toMap(klasse -> klasse.ID, Function.identity()));
			applyPatches(requests.stream()
					.map(request -> new KlassenPatch(klassenById.get(request.id), request))
					.toList());

			return toKlassenDaten(klassen, true);
		});
	}

	/**
	 * Löscht die Klassen zu den angegebenen IDs. Klassen, denen noch nicht gelöschte Schüler zugeordnet sind, werden nicht gelöscht.
	 * Für jede ID wird das Ergebnis der Löschoperation zurückgegeben.
	 *
	 * @param ids   die IDs der zu löschenden Klassen
	 *
	 * @return die Ergebnisse der Löschoperationen in der Reihenfolge der IDs, bzw. eine leere Liste, wenn keine IDs übergeben wurden
	 */
	public List<LongIdOperationResponse> delete(final List<Long> ids) {
		if (ids == null) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, IDS_NICHT_NULL);
		}
		if (ids.isEmpty()) {
			return Collections.emptyList();
		}
		return TransactionSupport.transactional(() -> deleteKlassen(ids));
	}

	/**
	 * Setzt für die Klassen eines Schuljahresabschnitts die Default-Sortierung anhand der Sortierung der Jahrgänge und der Parallelität.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 */
	public void setDefaultSortierung(final long idSchuljahresabschnitt) {
		TransactionSupport.transactional(() -> defaultSorter.apply(idSchuljahresabschnitt));
	}

	/**
	 * Löscht die Klassen zu den IDs. Klassen mit Schülern und nicht gefundene Klassen werden nicht gelöscht und mit einer Fehlermeldung
	 * zurückgegeben. Werden gar keine Klassen gefunden, so wird eine Exception geworfen.
	 *
	 * @param ids   die IDs der zu löschenden Klassen, nicht leer
	 *
	 * @return die Ergebnisse der Löschoperationen in der Reihenfolge der IDs, doppelte IDs nur einmal
	 */
	private List<LongIdOperationResponse> deleteKlassen(final List<Long> ids) {
		final var idsDistinct = ids.stream()
				.filter(Objects::nonNull)
				.distinct()
				.toList();
		final var klassen = klassenRepository.findListByIds(idsDistinct).stream()
				.collect(Collectors.toMap(klasse -> klasse.ID, Function.identity()));
		if (klassen.isEmpty()) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, KEINE_KLASSEN_GEFUNDEN);
		}
		final var anzahlSchuelerJeKlasse = lernabschnittRepository.getMapAnzahlSchuelerAktuell(klassen.keySet());

		return idsDistinct.stream()
				.map(id -> deleteKlasse(id, klassen, anzahlSchuelerJeKlasse))
				.toList();
	}

	private LongIdOperationResponse deleteKlasse(final long id, final Map<Long, DTOKlassen> klassen, final Map<Long, Long> anzahlSchuelerJeKlasse) {
		final var klasse = klassen.get(id);
		if (klasse == null) {
			return LongIdOperationResponse.ofError(id, KLASSE_NICHT_GEFUNDEN.formatted(id));
		}
		final var anzahlSchueler = anzahlSchuelerJeKlasse.getOrDefault(id, 0L);
		if (anzahlSchueler > 0) {
			return LongIdOperationResponse.ofError(id, KLASSE_HAT_SCHUELER.formatted(klasse.Klasse, id, anzahlSchueler));
		}
		return deleteDto(klasse);
	}

	private LongIdOperationResponse deleteDto(final DTOKlassen klasse) {
		try {
			klassenRepository.delete(klasse);
		} catch (final RepositoryException e) {
			return LongIdOperationResponse.ofError(klasse.ID, e.getMessage());
		}
		return LongIdOperationResponse.ofSuccess(klasse.ID);
	}

	// Anlegen und Ändern

	/**
	 * Erstellt die neue Klasse mit den Standardwerten und den Attributen aus dem Request. Die Klasse ist noch nicht persistiert.
	 *
	 * @param request     der Request
	 * @param abschnitt   der Schuljahresabschnitt der neuen Klasse
	 * @param schulform   die Schulform der Schule
	 *
	 * @return die neue Klasse
	 */
	private DTOKlassen createDto(final KlassenCreateRequest request, final Schuljahresabschnitt abschnitt, final Schulform schulform) {
		validateCreateRequest(request, abschnitt);

		final var jahrgang = loadJahrgang(request.idJahrgang);
		final var adrMerkmal = getAdrMerkmalDefault();

		final var dto = klassenMapper.toDomain(request, abschnitt, schulform, jahrgang, adrMerkmal);
		validatePruefungsordnung(dto, abschnitt.schuljahr, schulform, jahrgang);
		dto.VKlasse = loadKuerzelVorgaengerklasse(request.idVorgaengerklasse, abschnitt);
		dto.FKlasse = loadKuerzelFolgeklasse(request.idFolgeklasse, abschnitt);

		return dto;
	}

	private void createKlassenleitungen(final long idKlasse, final List<Long> idsLehrer) {
		if ((idsLehrer == null) || idsLehrer.isEmpty()) {
			return;
		}
		// Der KlassenleitungService prüft die Klasse per Abfrage, daher wird die neue Klasse zuvor geschrieben
		klassenRepository.flush();
		klassenleitungService.replace(Map.of(idKlasse, idsLehrer));
	}

	private void validateCreateRequest(final KlassenCreateRequest request, final Schuljahresabschnitt abschnitt) {
		validateKuerzelCreate(request.kuerzel, abschnitt.id);
		if (request.teilstandort != null) {
			validateTeilstandort(request.teilstandort);
		}
		validateFachklasse(request.idFachklasse);
	}

	/**
	 * Prüft alle Änderungen und wendet sie danach auf die Klassen und die Lernabschnitte der Schüler an. Gemeinsame Werte werden
	 * nur einmal geprüft bzw. geladen, damit die Anzahl der Datenbankzugriffe dafür nicht von der Anzahl der Klassen abhängt.
	 *
	 * @param patches   die Klassen mit ihren Änderungen
	 */
	private void applyPatches(final List<KlassenPatch> patches) {
		validatePatches(patches);
		final var jahrgaenge = getValues(patches, request -> request.idJahrgang).stream()
				.filter(Objects::nonNull)
				.collect(Collectors.toMap(Function.identity(), this::loadJahrgang));
		final var klassen = patches.stream()
				.map(KlassenPatch::klasse)
				.distinct()
				.toList();
		final var valuesBefore = KlassenLernabschnittUpdater.getValues(klassen);
		final var abschnitte = schuljahresabschnittService.getMapByIds(klassen.stream()
				.map(klasse -> klasse.Schuljahresabschnitts_ID)
				.distinct()
				.toList());

		final var schulform = eigeneSchuleService.getSchulform();
		final var idsLehrerByIdKlasse = new LinkedHashMap<Long, List<Long>>();
		for (final var patch : patches) {
			applyPatch(patch.klasse(), abschnitte.get(patch.klasse().Schuljahresabschnitts_ID), schulform, patch.request(), jahrgaenge);
			patch.request().klassenLeitungen.ifPresent(idsLehrer -> idsLehrerByIdKlasse.put(patch.klasse().ID, idsLehrer));
		}
		validateGeaendertePruefungsordnungen(klassen, valuesBefore, abschnitte, schulform, jahrgaenge);
		if (!idsLehrerByIdKlasse.isEmpty()) {
			klassenleitungService.replace(idsLehrerByIdKlasse);
		}
		klassenRepository.update(klassen);
		// Die Lernabschnitte werden mit Sammel-Anfragen sofort geändert, daher werden zuvor die Klassen geschrieben
		klassenRepository.flush();
		lernabschnittUpdater.update(klassen, valuesBefore, jahrgaenge);
	}

	private void applyPatch(final DTOKlassen dto, final Schuljahresabschnitt abschnitt, final Schulform schulform, final KlassenPatchRequest request,
			final Map<Long, DTOJahrgang> jahrgaenge) {
		klassenMapper.patch(request, dto, abschnitt, schulform);

		request.idJahrgang.ifPresent(idJahrgang -> klassenMapper.applyJahrgang(dto, jahrgaenge.get(idJahrgang)));
		request.idVorgaengerklasse.ifPresent(id -> dto.VKlasse = loadKuerzelVorgaengerklasse(id, abschnitt));
		request.idFolgeklasse.ifPresent(id -> dto.FKlasse = loadKuerzelFolgeklasse(id, abschnitt));
	}

	private static <T> List<T> getValues(final List<KlassenPatch> patches, final Function<KlassenPatchRequest, JsonNullable<T>> getAttribute) {
		final var values = new ArrayList<T>();
		patches.forEach(patch -> getAttribute.apply(patch.request()).ifPresent(values::add));
		return values.stream()
				.distinct()
				.toList();
	}

	/**
	 * Prüft die Prüfungsordnungen der Klassen, die sich durch die Patches geändert haben (siehe
	 * {@link #validatePruefungsordnung(DTOKlassen, int, Schulform, DTOJahrgang)}). Unveränderte Bestandswerte werden nicht geprüft.
	 *
	 * @param klassen        die bereits geänderten Klassen
	 * @param valuesBefore   die Werte der Klassen vor der Änderung
	 * @param abschnitte     die Schuljahresabschnitte der Klassen, zugeordnet zu ihrer ID
	 * @param schulform      die Schulform der Schule
	 * @param jahrgaenge     die in den Patches gesetzten Jahrgänge, zugeordnet zu ihrer ID. Die übrigen Jahrgänge der Klassen
	 *                       werden mit einer Abfrage geladen.
	 */
	private void validateGeaendertePruefungsordnungen(final List<DTOKlassen> klassen, final Map<Long, KlassenLernabschnittUpdater.Values> valuesBefore,
			final Map<Long, Schuljahresabschnitt> abschnitte, final Schulform schulform, final Map<Long, DTOJahrgang> jahrgaenge) {
		final var geaendert = klassen.stream()
				.filter(klasse -> (klasse.PruefOrdnung != null) && !Objects.equals(klasse.PruefOrdnung, valuesBefore.get(klasse.ID).pruefungsordnung()))
				.toList();
		final var idsWeitereJahrgaenge = geaendert.stream()
				.map(klasse -> klasse.Jahrgang_ID)
				.filter(id -> (id != null) && !jahrgaenge.containsKey(id))
				.collect(Collectors.toSet());
		final var weitereJahrgaenge = jahrgangRepository.findMapByIds(idsWeitereJahrgaenge);
		idsWeitereJahrgaenge.stream()
				.filter(id -> !weitereJahrgaenge.containsKey(id))
				.findFirst()
				.ifPresent(id -> {
					throw new ApiOperationException(Response.Status.NOT_FOUND, JAHRGANG_NICHT_GEFUNDEN.formatted(id));
				});
		final Map<Long, List<DTOSchuelerLernabschnittsdaten>> lernabschnitteByKlasse = geaendert.isEmpty() ? Map.of()
				: lernabschnittRepository.findListAktuellByKlassen(geaendert.stream().map(klasse -> klasse.ID).toList()).stream()
						.collect(Collectors.groupingBy(lernabschnitt -> lernabschnitt.Klassen_ID));
		for (final var klasse : geaendert) {
			final var jahrgang = jahrgaenge.containsKey(klasse.Jahrgang_ID) ? jahrgaenge.get(klasse.Jahrgang_ID) : weitereJahrgaenge.get(klasse.Jahrgang_ID);
			final int schuljahr = abschnitte.get(klasse.Schuljahresabschnitts_ID).schuljahr;
			validatePruefungsordnung(klasse, schuljahr, schulform, jahrgang);
			validatePruefungsordnungLernabschnitte(klasse, valuesBefore.get(klasse.ID), lernabschnitteByKlasse.getOrDefault(klasse.ID, List.of()),
					schuljahr, schulform, jahrgang);
		}
	}

	/**
	 * Prüft, ob die Prüfungsordnung der Klasse nach der Übernahme in die aktuellen Lernabschnitte (Wechsel-Nr. 0) für jeden dieser
	 * Lernabschnitte zulässig ist, mit derselben Regel wie beim Ändern eines Lernabschnitts. Übernimmt die Änderung auch die
	 * Schulgliederung oder den Jahrgang der Klasse, so werden diese Werte berücksichtigt, sonst die des Lernabschnitts. So wird
	 * z.B. bei einer jahrgangsübergreifenden Klasse der Jahrgang jedes Schülers geprüft.
	 *
	 * @param klasse           die Klasse mit der neuen Prüfungsordnung
	 * @param valuesBefore     die Werte der Klasse vor der Änderung
	 * @param lernabschnitte   die aktuellen Lernabschnitte der Schüler der Klasse
	 * @param schuljahr        das Schuljahr der Klasse
	 * @param schulform        die Schulform der Schule
	 * @param jahrgang         der Jahrgang der Klasse oder null
	 */
	private static void validatePruefungsordnungLernabschnitte(final DTOKlassen klasse, final KlassenLernabschnittUpdater.Values valuesBefore,
			final List<DTOSchuelerLernabschnittsdaten> lernabschnitte, final int schuljahr, final Schulform schulform, final DTOJahrgang jahrgang) {
		final boolean jahrgangUebernommen = (jahrgang != null) && !Objects.equals(klasse.Jahrgang_ID, valuesBefore.idJahrgang());
		final boolean gliederungUebernommen = !Objects.equals(klasse.ASDSchulformNr, valuesBefore.schulgliederung());
		final long anzahlSchueler = lernabschnitte.stream()
				.filter(lernabschnitt -> {
					final String kuerzelGliederung = gliederungUebernommen ? klasse.ASDSchulformNr : lernabschnitt.Schulgliederung;
					final String kuerzelJahrgang = jahrgangUebernommen ? jahrgang.ASDJahrgang : lernabschnitt.ASDJahrgang;
					final var gliederung = (kuerzelGliederung == null) ? null : Schulgliederung.data().getWertByKuerzel(kuerzelGliederung);
					final var asdJahrgang = (kuerzelJahrgang == null) ? null : Jahrgaenge.data().getWertBySchluessel(kuerzelJahrgang);
					return !PruefungsordnungUtils.istZulaessig(klasse.PruefOrdnung, schuljahr, schulform, gliederung, asdJahrgang);
				})
				.map(lernabschnitt -> lernabschnitt.Schueler_ID)
				.distinct()
				.count();
		if (anzahlSchueler > 0) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, PRUEFUNGSORDNUNG_UNZULAESSIG_SCHUELER.formatted(klasse.PruefOrdnung, schuljahr,
					(schuljahr + 1) % 100, anzahlSchueler, klasse.Klasse));
		}
	}

	/**
	 * Prüft, ob die Prüfungsordnung der Klasse bei der Schulform sowie der Schulgliederung und dem Jahrgang der Klasse im Schuljahr
	 * zulässig ist (siehe {@link PruefungsordnungUtils#istZulaessig}). Bei einer jahrgangsübergreifenden Klasse wird nicht nach dem
	 * Jahrgang eingeschränkt. Ist keine Prüfungsordnung gesetzt, so wird nichts geprüft.
	 *
	 * @param klasse      die Klasse mit der neuen Prüfungsordnung
	 * @param schuljahr   das Schuljahr der Klasse
	 * @param schulform   die Schulform der Schule
	 * @param jahrgang    der Jahrgang der Klasse oder null
	 */
	private static void validatePruefungsordnung(final DTOKlassen klasse, final int schuljahr, final Schulform schulform, final DTOJahrgang jahrgang) {
		if (klasse.PruefOrdnung == null) {
			return;
		}
		final var gliederung = (klasse.ASDSchulformNr == null) ? null : Schulgliederung.data().getWertByKuerzel(klasse.ASDSchulformNr);
		final var asdJahrgang = ((jahrgang == null) || (jahrgang.ASDJahrgang == null)) ? null : Jahrgaenge.data().getWertBySchluessel(jahrgang.ASDJahrgang);
		if (!PruefungsordnungUtils.istZulaessig(klasse.PruefOrdnung, schuljahr, schulform, gliederung, asdJahrgang)) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, PRUEFUNGSORDNUNG_UNZULAESSIG.formatted(klasse.PruefOrdnung, schuljahr,
					(schuljahr + 1) % 100, klasse.Klasse));
		}
	}

	private void validateKuerzelCreate(final String kuerzel, final long idAbschnitt) {
		if (klassenRepository.kuerzelIsAlreadyUsedCreate(kuerzel, idAbschnitt)) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, KUERZEL_EXISTIERT_BEREITS.formatted(kuerzel, idAbschnitt));
		}
	}

	private void validatePatches(final List<KlassenPatch> patches) {
		validateKuerzelUnique(patches);
		patches.forEach(patch -> patch.request().kuerzel.ifPresent(kuerzel -> validateKuerzelPatch(patch.klasse(), kuerzel)));
		getValues(patches, request -> request.teilstandort).forEach(this::validateTeilstandort);
		getValues(patches, request -> request.idFachklasse).forEach(this::validateFachklasse);
	}

	/**
	 * Prüft, ob mehrere Klassen eines Schuljahresabschnitts dasselbe neue Kürzel bekommen sollen.
	 *
	 * @param patches   die Klassen mit ihren Änderungen
	 */
	private static void validateKuerzelUnique(final List<KlassenPatch> patches) {
		final var kuerzelNeu = new HashSet<List<Object>>();
		for (final var patch : patches) {
			final var idAbschnitt = patch.klasse().Schuljahresabschnitts_ID;
			final var kuerzel = patch.request().kuerzel;
			if (kuerzel.isPresent() && !kuerzelNeu.add(List.of(idAbschnitt, kuerzel.get()))) {
				throw new ApiOperationException(Response.Status.BAD_REQUEST, KUERZEL_DOPPELT.formatted(kuerzel.get()));
			}
		}
	}

	private void validateKuerzelPatch(final DTOKlassen dto, final String kuerzel) {
		if (klassenRepository.kuerzelIsAlreadyUsedPatch(kuerzel, dto.Schuljahresabschnitts_ID, dto.ID)) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, KUERZEL_EXISTIERT_BEREITS.formatted(kuerzel, dto.Schuljahresabschnitts_ID));
		}
	}

	private DTOJahrgang loadJahrgang(final Long idJahrgang) {
		if (idJahrgang == null) {
			return null;
		}
		return jahrgangRepository.findById(idJahrgang)
				.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, JAHRGANG_NICHT_GEFUNDEN.formatted(idJahrgang)));
	}

	private String getAdrMerkmalDefault() {
		return teilstandortRepository.findFirst()
				.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, KEIN_TEILSTANDORT))
				.AdrMerkmal;
	}

	private void validateTeilstandort(final String adrMerkmal) {
		if (!teilstandortRepository.existsById(adrMerkmal)) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, TEILSTANDORT_NICHT_GEFUNDEN.formatted(adrMerkmal));
		}
	}

	/**
	 * Prüft, ob die Fachklasse im Fachklassen-Katalog der Schule (EigeneSchule_Fachklassen) existiert.
	 *
	 * @param idFachklasse   die ID der Fachklasse oder null, wenn keine Fachklasse gesetzt wird
	 */
	private void validateFachklasse(final Long idFachklasse) {
		if ((idFachklasse != null) && !fachklasseRepository.existsById(idFachklasse)) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, FACHKLASSE_NICHT_GEFUNDEN.formatted(idFachklasse));
		}
	}

	private String loadKuerzelVorgaengerklasse(final Long idVorgaengerklasse, final Schuljahresabschnitt abschnitt) {
		return loadKuerzelNachbarklasse(idVorgaengerklasse, abschnitt.idVorigerAbschnitt, VORGAENGERKLASSE_NICHT_GEFUNDEN, VORGAENGERKLASSE_FALSCHER_ABSCHNITT);
	}

	private String loadKuerzelFolgeklasse(final Long idFolgeklasse, final Schuljahresabschnitt abschnitt) {
		return loadKuerzelNachbarklasse(idFolgeklasse, abschnitt.idFolgeAbschnitt, FOLGEKLASSE_NICHT_GEFUNDEN, FOLGEKLASSE_FALSCHER_ABSCHNITT);
	}

	/**
	 * Bestimmt das Kürzel der Vorgänger- bzw. Folgeklasse. Die Klasse muss existieren und im erwarteten Schuljahresabschnitt liegen.
	 *
	 * @param idKlasse                   die ID der Vorgänger- bzw. Folgeklasse oder null
	 * @param idErwarteterAbschnitt      die ID des Schuljahresabschnitts, in dem die Klasse liegen muss
	 * @param meldungNichtGefunden       die Meldung, wenn die Klasse nicht existiert
	 * @param meldungFalscherAbschnitt   die Meldung, wenn die Klasse im falschen Schuljahresabschnitt liegt
	 *
	 * @return das Kürzel der Klasse oder null, wenn keine ID übergeben wurde
	 */
	private String loadKuerzelNachbarklasse(final Long idKlasse, final Long idErwarteterAbschnitt, final String meldungNichtGefunden,
			final String meldungFalscherAbschnitt) {
		if (idKlasse == null) {
			return null;
		}
		final var klasse = klassenRepository.findById(idKlasse)
				.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, meldungNichtGefunden.formatted(idKlasse)));
		if (!Objects.equals(klasse.Schuljahresabschnitts_ID, idErwarteterAbschnitt)) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, meldungFalscherAbschnitt);
		}
		return klasse.Klasse;
	}

	/**
	 * Bestimmt den Schuljahresabschnitt, in dem eine Klasse angelegt werden soll.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return der Schuljahresabschnitt
	 */
	private Schuljahresabschnitt getAbschnittFuerNeueKlasse(final Long idSchuljahresabschnitt) {
		return schuljahresabschnittService.findById(idSchuljahresabschnitt)
				.orElseThrow(() -> new ApiOperationException(Response.Status.BAD_REQUEST, ABSCHNITT_UNGUELTIG_BEIM_ANLEGEN.formatted(idSchuljahresabschnitt)));
	}

	/**
	 * Bestimmt die Klasse zu der ID.
	 *
	 * @param id   die ID der Klasse
	 *
	 * @return die Klasse
	 */
	private DTOKlassen getDtoById(final Long id) {
		if (id == null) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, ID_NICHT_NULL);
		}
		return klassenRepository.findById(id)
				.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, KLASSE_NICHT_GEFUNDEN.formatted(id)));
	}

	/**
	 * Bestimmt die Klassen zu den übergebenen IDs. Die Klassen werden in der Reihenfolge der IDs zurückgegeben,
	 * wobei doppelte IDs nur einmal berücksichtigt werden.
	 *
	 * @param ids   die IDs der Klassen
	 *
	 * @return die Klassen, bzw. eine leere Liste, wenn keine IDs übergeben wurden
	 */
	private List<DTOKlassen> getDtosByIds(final List<Long> ids) {
		if (ids == null) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, IDS_NICHT_NULL);
		}

		final var idsDistinct = new LinkedHashSet<>(ids);
		if (idsDistinct.isEmpty()) {
			return Collections.emptyList();
		}

		final Map<Long, DTOKlassen> klassen = klassenRepository.findMapByIds(idsDistinct);
		if (!klassen.keySet().containsAll(idsDistinct)) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, KLASSEN_NICHT_ALLE_GEFUNDEN);
		}

		return idsDistinct.stream()
				.map(klassen::get)
				.toList();
	}

	/**
	 * Konvertiert die Klassen in die Core-DTOs, wobei die benötigten Daten für alle Klassen gemeinsam geladen werden.
	 *
	 * @param klassen       die Klassen
	 * @param mitSchueler   gibt an, ob die Schüler der Klassen mitgeliefert werden sollen
	 *
	 * @return die Core-DTOs in der Reihenfolge der übergebenen Klassen
	 */
	private List<KlassenDaten> toKlassenDaten(final List<DTOKlassen> klassen, final boolean mitSchueler) {
		final Map<Long, KlassenMappingContext> kontexte = kontextLoader.load(klassen, mitSchueler);
		return klassen.stream()
				.map(klasse -> klassenMapper.toApi(klasse, kontexte.get(klasse.ID)))
				.toList();
	}

}
