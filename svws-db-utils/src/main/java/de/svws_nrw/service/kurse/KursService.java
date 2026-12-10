package de.svws_nrw.service.kurse;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.svws_nrw.asd.data.kurse.KursDaten;
import de.svws_nrw.asd.data.kurse.ZulaessigeKursartKatalogEintrag;
import de.svws_nrw.asd.data.schueler.Schueler;
import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.faecher.DTOFach;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKursLehrer;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKursSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schule.DTOJahrgang;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.kurse.KursMapper;
import de.svws_nrw.mapper.schueler.SchuelerMapper;
import de.svws_nrw.repo.kurse.KursSchuelerRepository;
import de.svws_nrw.repo.kurse.KurseRepository;
import de.svws_nrw.repo.kurse.KurslehrerRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.leistungsdaten.SchuelerLeistungsdatenRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.schule.SchuleRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response.Status;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Ein Service für den Zugriff auf Kurse mit den Core-DTOs {@link KursDaten}. Er liest, legt an, ändert und löscht Kurse.
 */
public final class KursService {

	private static final String KEIN_KURS_GEFUNDEN = "Kein Kurs mit der ID %d gefunden.";
	private static final String KURSE_NICHT_GEFUNDEN = "Kein Kurs zu folgenden IDs gefunden: %s";
	private static final String KEIN_ABSCHNITT_GEFUNDEN = "Es konnte kein Schuljahresabschnitt mit der ID %d gefunden werden.";
	private static final String KURSART_NICHT_ZULAESSIG = "Die Kursart %s ist im Schuljahr %d/%02d an der Schulform %s nicht zulässig.";
	private static final String FACH_FEHLT = "Die ID des Faches darf nicht null sein.";
	private static final String KEIN_FACH_GEFUNDEN = "Es konnte kein Fach mit der ID %d gefunden werden.";
	private static final String KEIN_LEHRER_GEFUNDEN = "Es konnte kein Lehrer mit der angegebenen ID %d gefunden werden.";
	private static final String KEINE_SCHULE_GEFUNDEN = "Für die Schulnummer %d konnte keine passende Schule gefunden werden.";
	private static final String JAHRGANG_NICHT_GEFUNDEN = "Mindestens einer der angegebenen Jahrgang-IDs existiert nicht in der SVWS-Datenbank";
	private static final String ENTITAET_KURS = "Kurs";

	private final KurseRepository kurseRepository;
	private final KursSchuelerRepository kursSchuelerRepository;
	private final KurslehrerRepository kurslehrerRepository;
	private final SchuelerRepository schuelerRepository;
	private final JahrgangRepository jahrgangRepository;
	private final FachRepository fachRepository;
	private final LehrerRepository lehrerRepository;
	private final SchuleRepository schuleRepository;
	private final SchuljahresabschnitteRepository schuljahresabschnitteRepository;
	private final SchuelerLeistungsdatenRepository schuelerLeistungsdatenRepository;
	private final EigeneSchuleRepository eigeneSchuleRepository;
	private final KursLeistungsdatenUpdater leistungsdatenUpdater;
	private final KursMapper kursMapper;

	/**
	 * Ein Kurs mit den Änderungen, die an ihm vorgenommen werden.
	 *
	 * @param kurs      der Kurs
	 * @param request   die zu ändernden Attribute
	 */
	private record KursPatch(DTOKurs kurs, KursPatchRequest request) { }

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param repositories   die Repositories, die der Service benötigt
	 * @param kursMapper     der Mapper für die Konvertierung der Kurse einschließlich ihrer Zusatzkräfte
	 */
	public KursService(final KursRepositories repositories, final KursMapper kursMapper) {
		this.kurseRepository = repositories.kurseRepository();
		this.kursSchuelerRepository = repositories.kursSchuelerRepository();
		this.kurslehrerRepository = repositories.kurslehrerRepository();
		this.schuelerRepository = repositories.schuelerRepository();
		this.jahrgangRepository = repositories.jahrgangRepository();
		this.fachRepository = repositories.fachRepository();
		this.lehrerRepository = repositories.lehrerRepository();
		this.schuleRepository = repositories.schuleRepository();
		this.schuljahresabschnitteRepository = repositories.schuljahresabschnitteRepository();
		this.schuelerLeistungsdatenRepository = repositories.schuelerLeistungsdatenRepository();
		this.eigeneSchuleRepository = repositories.eigeneSchuleRepository();
		this.leistungsdatenUpdater = new KursLeistungsdatenUpdater(schuelerLeistungsdatenRepository, schuljahresabschnitteRepository);
		this.kursMapper = kursMapper;
	}

	/**
	 * Gibt die Daten des Kurses mit der angegebenen ID einschließlich der Schüler zurück.
	 *
	 * @param id   die ID des Kurses
	 *
	 * @return die Daten des Kurses
	 */
	public KursDaten getById(final long id) {
		final var kurs = loadKurs(id);
		return mapKurse(List.of(kurs), true).getFirst();
	}

	/**
	 * Gibt die Kurse des Schuljahresabschnitts mit der angegebenen ID zurück. Ist der Abschnitt null, so
	 * werden die Kurse aller Abschnitte zurückgegeben. Die Kurse sind nach ihrer Sortierung sortiert und
	 * enthalten nur Jahrgänge, die noch existieren.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts oder null für alle Abschnitte
	 * @param mitSchueler              gibt an, ob die Schüler der Kurse mit geladen werden sollen
	 *
	 * @return die Liste der Kurse, ggf. leer
	 */
	public List<KursDaten> getListBySchuljahresabschnitt(final Long idSchuljahresabschnitt, final boolean mitSchueler) {
		final var kurse = mapKurse(loadKurse(idSchuljahresabschnitt), mitSchueler);
		removeUnbekannteJahrgaenge(kurse);
		kurse.sort(Comparator.comparingInt(k -> k.sortierung));

		return kurse;
	}

	/**
	 * Gibt die Kurse mit den angegebenen IDs zurück. Zu unbekannten IDs wird kein Kurs geliefert.
	 *
	 * @param ids             die IDs der Kurse, null wird wie eine leere Liste behandelt
	 * @param mitSchueler     gibt an, ob die Schüler der Kurse mit geladen werden sollen
	 *
	 * @return die Liste der Kurse, ggf. leer
	 */
	public List<KursDaten> getListByIds(final Collection<Long> ids, final boolean mitSchueler) {
		if ((ids == null) || ids.isEmpty()) {
			return new ArrayList<>();
		}
		return mapKurse(kurseRepository.findListByIds(ids), mitSchueler);
	}

	/**
	 * Legt einen neuen Kurs an. Nicht angegebene optionale Felder werden mit den Standardwerten belegt.
	 * Die Operation läuft in einer Transaktion.
	 *
	 * @param request   die Daten des neuen Kurses
	 *
	 * @return die Daten des angelegten Kurses ohne Schüler
	 */
	public KursDaten create(final KursCreateRequest request) {
		return TransactionSupport.transactional(() -> {
			validateCreate(request);
			final var jahrgaenge = loadJahrgaenge(request.idJahrgaenge);
			final var kurs = kursMapper.toDomain(request, jahrgaenge);
			return mapKurse(List.of(kurseRepository.create(kurs)), false).getFirst();
		});
	}

	/**
	 * Ändert die im Request gesetzten Attribute des Kurses mit der angegebenen ID. Lehrer, Fach, Kursart und Schulnummer werden auch in
	 * die Leistungsdaten des Kurses übernommen. Die Operation läuft in einer Transaktion.
	 *
	 * @param id        die ID des Kurses
	 * @param request   die zu ändernden Attribute
	 *
	 * @return die Daten des geänderten Kurses einschließlich der Schüler
	 */
	public KursDaten patch(final long id, final KursPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			final var kurs = loadKurs(id);
			applyPatches(List.of(new KursPatch(kurs, request)));
			return mapKurse(List.of(kurs), true).getFirst();
		});
	}

	/**
	 * Ändert die in den Requests gesetzten Attribute mehrerer Kurse. Lehrer, Fach, Kursart und Schulnummer werden auch in die
	 * Leistungsdaten der Kurse übernommen. Die Operation läuft in einer Transaktion: Ist ein Request ungültig, so wird kein
	 * Kurs geändert.
	 *
	 * @param requests   die Requests mit den IDs der Kurse und den zu ändernden Attributen
	 *
	 * @return die Daten der geänderten Kurse einschließlich der Schüler in der Reihenfolge der Requests
	 */
	public List<KursDaten> patchMultiple(final List<KursBatchPatchRequest> requests) {
		return TransactionSupport.transactional(() -> {
			final var ids = requests.stream()
					.map(request -> request.id)
					.distinct()
					.toList();
			final var kurseById = kurseRepository.findMapByIds(ids);
			assertKurseExist(ids, kurseById);
			applyPatches(requests.stream()
					.map(request -> new KursPatch(kurseById.get(request.id), request))
					.toList());
			return mapKurse(ids.stream()
					.map(kurseById::get)
					.toList(), true);
		});
	}

	/**
	 * Ermittelt die Schüler, die ein Fach in einem Lernabschnitt mehrfach hätten, wenn alle Kurse mit den angegebenen IDs
	 * dieses Fach bekommen.
	 *
	 * @param idFach     die ID des Faches
	 * @param idsKurse   die IDs der Kurse
	 *
	 * @return die Schüler ohne Löschvermerk, sortiert nach Nachname und Vorname
	 */
	public List<Schueler> getSchuelerMitDoppeltemFach(final long idFach, final List<Long> idsKurse) {
		final var idsSchueler = schuelerLeistungsdatenRepository.findIdsSchuelerMitDoppeltemFach(idsKurse, idFach);
		return schuelerRepository.findListByIds(idsSchueler).stream()
				.filter(dto -> !hatSchuelerLoeschvermerk(dto))
				.map(SchuelerMapper.INSTANCE::toSchueler)
				.sorted(Comparator.comparing((Schueler schueler) -> schueler.nachname).thenComparing(schueler -> schueler.vorname))
				.toList();
	}

	/**
	 * Löscht die Kurse mit den angegebenen IDs. Abhängige Daten werden von der Datenbank mit gelöscht bzw. auf null gesetzt.
	 * Die Operation läuft in einer Transaktion.
	 *
	 * @param ids   die IDs der zu löschenden Kurse
	 *
	 * @return je ID das Ergebnis der Löschoperation, aufsteigend nach ID sortiert
	 */
	public List<LongIdOperationResponse> delete(final List<Long> ids) {
		return TransactionSupport.transactional(() -> BulkDeleteUtils.delete(ids, kurseRepository, k -> k.ID, ENTITAET_KURS, BulkDeleteUtils.LONG_ID));
	}

	private DTOKurs loadKurs(final long id) {
		return kurseRepository.findById(id)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, KEIN_KURS_GEFUNDEN.formatted(id)));
	}

	private void validateCreate(final KursCreateRequest request) {
		final var abschnitt = loadSchuljahresabschnitt(request.idSchuljahresabschnitt);
		validateKursart(request.kursartAllg, abschnitt.Jahr, eigeneSchuleRepository.getSchulform());
		validateFach(request.idFach);
		validateLehrer(request.idLehrer);
		validateSchulnummer(request.schulnummer);
	}

	private DTOSchuljahresabschnitte loadSchuljahresabschnitt(final Long idSchuljahresabschnitt) {
		return schuljahresabschnitteRepository.findById(idSchuljahresabschnitt)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, KEIN_ABSCHNITT_GEFUNDEN.formatted(idSchuljahresabschnitt)));
	}

	/**
	 * Prüft, ob die allgemeine Kursart eines Kurses im Schuljahr gültig und an der Schulform zulässig ist. Zulässig ist
	 * das allgemeine Kürzel oder das Kürzel einer Kursart, die im Schuljahr existiert und für die Schulform erlaubt ist.
	 *
	 * @param kursartAllg   die allgemeine Kursart des Kurses
	 * @param schuljahr     das Schuljahr des Kurses
	 * @param schulform     die Schulform der Schule
	 */
	private static void validateKursart(final String kursartAllg, final int schuljahr, final Schulform schulform) {
		final boolean zulaessig = (kursartAllg != null) && (schulform != null) && ZulaessigeKursart.data().getWerteBySchuljahr(schuljahr).stream()
				.anyMatch(kursart -> isKursart(kursart.daten(schuljahr), kursartAllg) && kursart.hatSchulform(schuljahr, schulform));
		if (!zulaessig) {
			throw new ApiOperationException(Status.BAD_REQUEST, KURSART_NICHT_ZULAESSIG.formatted(kursartAllg, schuljahr, (schuljahr + 1) % 100,
					(schulform == null) ? "-" : schulform.name()));
		}
	}

	private static boolean isKursart(final ZulaessigeKursartKatalogEintrag daten, final String kursartAllg) {
		return (daten != null) && (kursartAllg.equals(daten.kuerzelAllg) || kursartAllg.equals(daten.kuerzel));
	}

	/**
	 * Prüft die Kursarten der Änderungen. Unveränderte Kursarten werden nicht geprüft, damit Kurse mit einer bereits
	 * gespeicherten, unzulässigen Kursart weiterhin bearbeitet werden können.
	 *
	 * @param patches   die Kurse mit ihren Änderungen
	 */
	private void validateKursarten(final List<KursPatch> patches) {
		final var geaendert = patches.stream()
				.filter(patch -> patch.request().kursartAllg.isPresent()
						&& !Objects.equals(patch.request().kursartAllg.get(), patch.kurs().KursartAllg))
				.toList();
		if (geaendert.isEmpty()) {
			return;
		}
		final var abschnitte = schuljahresabschnitteRepository.findMapByIds(geaendert.stream()
				.map(patch -> patch.kurs().Schuljahresabschnitts_ID)
				.distinct()
				.toList());
		final var schulform = eigeneSchuleRepository.getSchulform();
		for (final var patch : geaendert) {
			final var abschnitt = abschnitte.get(patch.kurs().Schuljahresabschnitts_ID);
			if (abschnitt == null) {
				throw new ApiOperationException(Status.NOT_FOUND, KEIN_ABSCHNITT_GEFUNDEN.formatted(patch.kurs().Schuljahresabschnitts_ID));
			}
			validateKursart(patch.request().kursartAllg.get(), abschnitt.Jahr, schulform);
		}
	}

	private void validateFach(final Long idFach) {
		if (idFach == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, FACH_FEHLT);
		}
		if (fachRepository.findById(idFach).isEmpty()) {
			throw new ApiOperationException(Status.NOT_FOUND, KEIN_FACH_GEFUNDEN.formatted(idFach));
		}
	}

	private void validateLehrer(final Long idLehrer) {
		if ((idLehrer != null) && !lehrerRepository.existsById(idLehrer)) {
			throw new ApiOperationException(Status.NOT_FOUND, KEIN_LEHRER_GEFUNDEN.formatted(idLehrer));
		}
	}

	private void validateSchulnummer(final Integer schulnummer) {
		if ((schulnummer != null) && !schuleRepository.existsBySchulnummer(String.valueOf(schulnummer))) {
			throw new ApiOperationException(Status.NOT_FOUND, KEINE_SCHULE_GEFUNDEN.formatted(schulnummer));
		}
	}

	private List<DTOJahrgang> loadJahrgaenge(final List<Long> idsJahrgaenge) {
		return (idsJahrgaenge == null) ? List.of() : getJahrgaenge(idsJahrgaenge, jahrgangRepository.findMapByIds(idsJahrgaenge));
	}

	private static List<DTOJahrgang> getJahrgaenge(final List<Long> idsJahrgaenge, final Map<Long, DTOJahrgang> jahrgaengeById) {
		final var ids = new HashSet<>(idsJahrgaenge);
		if ((ids.size() != idsJahrgaenge.size()) || !jahrgaengeById.keySet().containsAll(ids)) {
			throw new ApiOperationException(Status.BAD_REQUEST, JAHRGANG_NICHT_GEFUNDEN);
		}
		return idsJahrgaenge.stream()
				.map(jahrgaengeById::get)
				.toList();
	}

	private static void assertKurseExist(final List<Long> ids, final Map<Long, DTOKurs> kurseById) {
		final var idsUnbekannt = ids.stream()
				.filter(id -> !kurseById.containsKey(id))
				.toList();
		if (!idsUnbekannt.isEmpty()) {
			throw new ApiOperationException(Status.NOT_FOUND, KURSE_NICHT_GEFUNDEN.formatted(idsUnbekannt));
		}
	}

	/**
	 * Prüft alle Änderungen und wendet sie danach auf die Kurse und deren Leistungsdaten an. Die referenzierten Daten werden
	 * für alle Änderungen gemeinsam geladen, damit die Anzahl der Datenbankzugriffe nicht von der Anzahl der Kurse abhängt.
	 *
	 * @param patches   die Kurse mit ihren Änderungen
	 */
	private void applyPatches(final List<KursPatch> patches) {
		final var faecher = loadAndValidateFaecher(getValues(patches, request -> request.idFach));
		validateLehrer(getValues(patches, request -> request.idLehrer));
		validateSchulnummern(getValues(patches, request -> request.schulnummer));
		final var jahrgaenge = loadAndValidateJahrgaenge(getValues(patches, request -> request.idJahrgaenge));
		validateKursarten(patches);

		final var kurse = patches.stream()
				.map(KursPatch::kurs)
				.distinct()
				.toList();
		final var idFachVorher = new HashMap<Long, Long>();
		final var kursartVorher = new HashMap<Long, String>();
		final var schulnummerVorher = new HashMap<Long, Integer>();
		kurse.forEach(kurs -> {
			idFachVorher.put(kurs.ID, kurs.Fach_ID);
			kursartVorher.put(kurs.ID, kurs.KursartAllg);
			schulnummerVorher.put(kurs.ID, kurs.SchulNr);
		});

		patches.forEach(patch -> kursMapper.patch(patch.request(), patch.kurs(),
				patch.request().idJahrgaenge.map(ids -> getJahrgaenge(ids, jahrgaenge)).orElse(List.of())));
		kurseRepository.update(kurse);
		// Die Leistungsdaten werden mit Sammel-Anfragen sofort geändert, daher werden zuvor die Kurse geschrieben
		kurseRepository.flush();

		leistungsdatenUpdater.updateFachlehrer(patches.stream()
				.filter(patch -> patch.request().idLehrer.isPresent())
				.map(KursPatch::kurs)
				.distinct()
				.toList());
		leistungsdatenUpdater.updateFach(kurse.stream()
				.filter(kurs -> !Objects.equals(kurs.Fach_ID, idFachVorher.get(kurs.ID)))
				.toList(), faecher);
		leistungsdatenUpdater.updateKursart(kurse.stream()
				.filter(kurs -> !Objects.equals(kurs.KursartAllg, kursartVorher.get(kurs.ID)))
				.toList());
		leistungsdatenUpdater.updateSchulnummer(kurse.stream()
				.filter(kurs -> !Objects.equals(kurs.SchulNr, schulnummerVorher.get(kurs.ID)))
				.toList());
	}

	private static <T> List<T> getValues(final List<KursPatch> patches, final Function<KursPatchRequest, JsonNullable<T>> getAttribute) {
		final var values = new ArrayList<T>();
		patches.forEach(patch -> getAttribute.apply(patch.request()).ifPresent(values::add));
		return values.stream()
				.distinct()
				.collect(Collectors.toCollection(ArrayList::new));
	}

	private Map<Long, DTOFach> loadAndValidateFaecher(final List<Long> idsFaecher) {
		if (idsFaecher.isEmpty()) {
			return Map.of();
		}
		if (idsFaecher.contains(null)) {
			throw new ApiOperationException(Status.BAD_REQUEST, FACH_FEHLT);
		}
		final var faecher = fachRepository.findMapByIds(idsFaecher);
		assertAllKnown(idsFaecher, faecher.keySet(), KEIN_FACH_GEFUNDEN);
		return faecher;
	}

	private void validateLehrer(final List<Long> idsLehrer) {
		idsLehrer.removeIf(Objects::isNull);
		if (!idsLehrer.isEmpty()) {
			assertAllKnown(idsLehrer, lehrerRepository.existsByIds(idsLehrer), KEIN_LEHRER_GEFUNDEN);
		}
	}

	private void validateSchulnummern(final List<Integer> schulnummern) {
		schulnummern.removeIf(Objects::isNull);
		if (schulnummern.isEmpty()) {
			return;
		}
		final var bekannt = schuleRepository.existsBySchulnummern(schulnummern.stream()
				.map(String::valueOf)
				.toList());
		assertAllKnown(schulnummern, bekannt.stream()
				.map(Integer::valueOf)
				.collect(Collectors.toSet()), KEINE_SCHULE_GEFUNDEN);
	}

	private Map<Long, DTOJahrgang> loadAndValidateJahrgaenge(final List<List<Long>> listen) {
		if (listen.isEmpty()) {
			return Map.of();
		}
		final var jahrgaenge = jahrgangRepository.findMapByIds(listen.stream()
				.flatMap(List::stream)
				.distinct()
				.toList());
		listen.forEach(ids -> getJahrgaenge(ids, jahrgaenge));
		return jahrgaenge;
	}

	private static <T> void assertAllKnown(final List<T> values, final Set<T> known, final String message) {
		values.stream()
				.filter(value -> !known.contains(value))
				.findFirst()
				.ifPresent(value -> {
					throw new ApiOperationException(Status.NOT_FOUND, message.formatted(value));
				});
	}

	private List<DTOKurs> loadKurse(final Long idSchuljahresabschnitt) {
		return (idSchuljahresabschnitt == null)
				? kurseRepository.getAll()
				: kurseRepository.getListBySchuljahresabschnitt(idSchuljahresabschnitt);
	}

	private List<KursDaten> mapKurse(final List<DTOKurs> kurse, final boolean mitSchueler) {
		if (kurse.isEmpty()) {
			return new ArrayList<>();
		}

		final var idsKurse = kurse.stream()
				.map(k -> k.ID)
				.toList();
		final var zusatzkraefte = kurslehrerRepository.getMapZusatzkraefte(idsKurse);
		final var schueler = mitSchueler ? loadSchueler(idsKurse) : Map.<Long, List<Schueler>>of();

		return kurse.stream()
				.map(kurs -> mapKurs(
						kurs,
						zusatzkraefte.getOrDefault(kurs.ID, Collections.emptyList()),
						schueler.getOrDefault(kurs.ID, Collections.emptyList())))
				.collect(Collectors.toCollection(ArrayList::new));
	}

	private KursDaten mapKurs(final DTOKurs dtoKurs, final List<DTOKursLehrer> zusatzkraefte, final List<Schueler> schueler) {
		final var kurs = kursMapper.toApi(dtoKurs, zusatzkraefte);
		kurs.schueler.addAll(schueler);

		return kurs;
	}

	private Map<Long, List<Schueler>> loadSchueler(final List<Long> idsKurse) {
		final var zuordnung = kursSchuelerRepository.getMapByKurse(idsKurse);
		final var idsSchueler = zuordnung.values().stream()
				.flatMap(List::stream)
				.map(ks -> ks.Schueler_ID)
				.distinct()
				.toList();
		final var dtosSchueler = schuelerRepository.findMapByIds(idsSchueler);

		return zuordnung.entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, e -> mapSchueler(e.getValue(), dtosSchueler)));
	}

	private List<Schueler> mapSchueler(final List<DTOKursSchueler> kursSchueler, final Map<Long, DTOSchueler> dtosSchueler) {
		return kursSchueler.stream()
				.map(ks -> dtosSchueler.get(ks.Schueler_ID))
				.filter(Objects::nonNull)
				.filter(dto -> !hatSchuelerLoeschvermerk(dto))
				// TODO Abschlussjahrgang bestimmen
				.map(SchuelerMapper.INSTANCE::toSchueler)
				.toList();
	}

	private boolean hatSchuelerLoeschvermerk(final DTOSchueler schueler) {
		return Boolean.TRUE.equals(schueler.hatLoeschvermerk);
	}

	private void removeUnbekannteJahrgaenge(final List<KursDaten> kurse) {
		final var idsJahrgaenge = jahrgangRepository.getAll().stream()
				.map(j -> j.ID)
				.collect(Collectors.toSet());
		kurse.forEach(kurs -> kurs.idJahrgaenge.removeIf(id -> !idsJahrgaenge.contains(id)));
	}

}
