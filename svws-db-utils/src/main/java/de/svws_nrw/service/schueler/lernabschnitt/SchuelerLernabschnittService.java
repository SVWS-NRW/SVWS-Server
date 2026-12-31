package de.svws_nrw.service.schueler.lernabschnitt;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.LongPredicate;
import java.util.stream.Collectors;

import de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdaten;
import de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdatenMinimal;
import de.svws_nrw.asd.types.fach.BilingualeSprache;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.jahrgang.PrimarstufeSchuleingangsphaseBesuchsjahre;
import de.svws_nrw.asd.types.klassen.Klassenart;
import de.svws_nrw.asd.types.schueler.Betreuungsart;
import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.core.utils.CollectionUtils;
import de.svws_nrw.core.utils.schule.PruefungsordnungUtils;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerPSFachBemerkungen;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchuljahresabschnitte;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittBemerkungenMapper;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittsdatenMapper;
import de.svws_nrw.mapper.schueler.lernabschnittsdaten.SchuelerLernabschnittsdatenMappingContext;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittBemerkungRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.kataloge.fachklasse.FachklasseRepository;
import de.svws_nrw.repo.schule.kataloge.foerderschwerpunkt.FoerderschwerpunktRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.schuelerschwerpunkt.SchuelerschwerpunktRepository;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.schule.EigeneSchuleService;
import jakarta.ws.rs.core.Response.Status;
import org.apache.commons.lang3.StringUtils;


/**
 * Service für die Lernabschnittsdaten eines Schülers.
 */
public final class SchuelerLernabschnittService {

	private static final String DATEN_NOT_FOUND_BY_ID = "Keine Lernabschnittsdaten zur Abschnitt-ID %d gefunden.";

	/** Die Meldung für eine nicht existierende Referenz, z. B. "Es existiert kein Lehrer mit der ID 1." */
	private static final String REFERENZ_NOT_FOUND_BY_ID = "Es existiert %s mit der ID %d.";

	private final SchuelerLernabschnittRepository repository;
	private final SchuelerRepository schuelerRepository;
	private final SchuelerLernabschnittBemerkungRepository bemerkungRepository;
	private final SchuljahresabschnitteRepository schuljahresabschnitteRepo;
	private final LehrerRepository lehrerRepository;
	private final KlassenRepository klassenRepository;
	private final FoerderschwerpunktRepository foerderschwerpunktRepository;
	private final FachklasseRepository fachklasseRepository;
	private final JahrgangRepository jahrgangRepository;
	private final SchuelerschwerpunktRepository schuelerschwerpunktRepository;
	private final SchuelerLernabschnittsdatenMapper mapper;
	private final SchuelerLernabschnittBemerkungenMapper bemerkungenMapper;
	private final SchuelerLernabschnittMappingContextLoader kontextLoader;
	private final SchuelerLernabschnittEpJahre epJahre;
	private final EigeneSchuleService eigeneSchuleService;
	private final BenutzerKompetenzService benutzerKompetenzService;

	/**
	 * Erstellt einen neuen {@code SchuelerLernabschnittService}.
	 *
	 * @param repos                      die vom Service benötigten Repositories
	 * @param mapper                     der Mapper zur Konvertierung zwischen Entity und API-Modell
	 * @param bemerkungenMapper          der Mapper für den Patch der Bemerkungen
	 * @param kontextLoader              der Loader für die Zusatzdaten (Bemerkungen, Fachklassen, Leistungsdaten) beim Mapping
	 * @param epJahre                    die Regeln zu den EP-Jahren (Prüfung und Fortschreibung)
	 * @param eigeneSchuleService        der Service für die eigene Schule (liefert die Schulform)
	 * @param benutzerKompetenzService   der Service für die Benutzerkompetenzen
	 */
	public SchuelerLernabschnittService(
			final SchuelerLernabschnittsdatenRepos repos,
			final SchuelerLernabschnittsdatenMapper mapper,
			final SchuelerLernabschnittBemerkungenMapper bemerkungenMapper,
			final SchuelerLernabschnittMappingContextLoader kontextLoader,
			final SchuelerLernabschnittEpJahre epJahre,
			final EigeneSchuleService eigeneSchuleService,
			final BenutzerKompetenzService benutzerKompetenzService) {
		this.repository = repos.repository();
		this.schuelerRepository = repos.schuelerRepository();
		this.bemerkungRepository = repos.bemerkungRepository();
		this.schuljahresabschnitteRepo = repos.schuljahresabschnitteRepo();
		this.lehrerRepository = repos.lehrerRepository();
		this.klassenRepository = repos.klassenRepository();
		this.foerderschwerpunktRepository = repos.foerderschwerpunktRepository();
		this.fachklasseRepository = repos.fachklasseRepository();
		this.jahrgangRepository = repos.jahrgangRepository();
		this.schuelerschwerpunktRepository = repos.schuelerschwerpunktRepository();
		this.mapper = mapper;
		this.bemerkungenMapper = bemerkungenMapper;
		this.kontextLoader = kontextLoader;
		this.epJahre = epJahre;
		this.eigeneSchuleService = eigeneSchuleService;
		this.benutzerKompetenzService = benutzerKompetenzService;
	}

	/**
	 * Gibt die {@link SchuelerLernabschnittsdaten} inklusive Bemerkungen und Leistungsdaten anhand der ID des Lernabschnitts zurück.
	 *
	 * @param id   die ID des Lernabschnitts
	 *
	 * @return die {@link SchuelerLernabschnittsdaten} zu der ID
	 */
	public SchuelerLernabschnittsdaten get(final long id) {
		return toApi(loadLernabschnitt(id));
	}

	/**
	 * Gibt alle {@link SchuelerLernabschnittsdaten} eines Schülers in einem Schuljahresabschnitt zurück, d. h. alle Lernabschnitte
	 * unabhängig von der WechselNr, sortiert nach ihrer ID. Existieren keine Lernabschnitte oder existiert der Schüler nicht,
	 * so wird eine leere Liste zurückgegeben.
	 *
	 * @param idSchueler               die ID des Schülers
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Liste der {@link SchuelerLernabschnittsdaten}, ggf. leer
	 */
	public List<SchuelerLernabschnittsdaten> getListBySchuelerAndSchuljahresabschnitt(final long idSchueler, final long idSchuljahresabschnitt) {
		final var entities = repository.findListBySchuelerAndSchuljahresabschnitt(idSchueler, idSchuljahresabschnitt);
		return toApi(entities, true);
	}

	/**
	 * Gibt alle {@link SchuelerLernabschnittsdaten} eines Schuljahresabschnitts mit Bemerkungen und optionalen Leistungsdaten zurück.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param mitLeistungsdaten        gibt an, ob die Leistungsdaten geladen werden sollen
	 *
	 * @return die Liste der Lernabschnittsdaten, ggf. leer
	 */
	public List<SchuelerLernabschnittsdaten> getListBySchuljahresabschnitt(final long idSchuljahresabschnitt, final boolean mitLeistungsdaten) {
		return toApi(repository.findListBySchuljahresabschnitt(idSchuljahresabschnitt), mitLeistungsdaten);
	}

	/**
	 * Liefert die Minimaldaten aller Lernabschnitte einschließlich früherer Wechselstände.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Liste der Lernabschnittsdaten, ggf. leer
	 */
	public List<SchuelerLernabschnittsdatenMinimal> getListMinimalBySchuljahresabschnitt(final long idSchuljahresabschnitt) {
		final var lernabschnitte = repository.findListBySchuljahresabschnitt(idSchuljahresabschnitt);
		if (lernabschnitte.isEmpty()) {
			return List.of();
		}
		final int schuljahr = loadSchuljahr(idSchuljahresabschnitt);
		return lernabschnitte.stream().map(entity -> mapper.toApiMinimal(entity, schuljahr)).toList();
	}

	/**
	 * Gibt alle {@link SchuelerLernabschnittsdaten} der Schüler mit den übergebenen IDs über alle Schuljahresabschnitte zurück,
	 * sortiert nach Schüler-ID, Schuljahresabschnitt und Wechsel-Nr. Die Bemerkungen sind enthalten, die Leistungsdaten nicht,
	 * da diese z. B. vom Reporting separat nachgeladen werden. Existieren keine Lernabschnitte, so wird eine leere Liste zurückgegeben.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Liste der {@link SchuelerLernabschnittsdaten} ohne Leistungsdaten, ggf. leer
	 */
	public List<SchuelerLernabschnittsdaten> getListBySchuelerIDsOhneLeistungsdaten(final Collection<Long> idsSchueler) {
		final var entities = repository.findListBySchuelerIDs(idsSchueler);
		return toApi(entities, false);
	}

	/**
	 * Erstellt einen neuen Lernabschnitt (Wechsel-Nr. 0) für den Schüler im angegebenen Schuljahresabschnitt. Alle weiteren
	 * Attribute des Requests sind optional, nicht angegebene Attribute werden mit ihren Standardwerten angelegt.
	 *
	 * @param dto   der Request mit den Daten des neuen Lernabschnitts
	 *
	 * @return der neu angelegte {@link SchuelerLernabschnittsdaten}
	 */
	public SchuelerLernabschnittsdaten create(final SchuelerLernabschnittCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var abschnitte = loadAbschnitte(List.of(dto.schuljahresabschnitt));
			final int schuljahr = abschnitte.get(dto.schuljahresabschnitt).Jahr;
			checkKompetenz(dto);
			validateSchuelerOhneLernabschnitt(dto.schuelerID, dto.schuljahresabschnitt);
			final var schulform = eigeneSchuleService.getSchulform();
			final var context = SchuelerLernabschnittBulkValidationContext.load(dto, abschnitte, lehrerRepository, klassenRepository,
					foerderschwerpunktRepository, schuelerschwerpunktRepository, fachklasseRepository, jahrgangRepository);
			validateCreateRequest(dto, schuljahr, schulform, context);
			final var neu = createLernabschnitt(dto, schuljahr, schulform, context);
			epJahre.propagate(neu, schulform, hasLaufbahnChange(dto));
			return toApi(neu, schuljahr, schulform);
		});
	}

	/**
	 * Aktualisiert die {@link SchuelerLernabschnittsdaten} zu der übergebenen ID teilweise (PATCH). Es werden nur
	 * die Felder übernommen, die im Request enthalten sind. Ein enthaltener Wert {@code null} entfernt den Wert.
	 *
	 * @param id    die ID des Lernabschnitts
	 * @param dto   der Patch-Request mit den zu ändernden Feldern
	 *
	 * @return die aktualisierten {@link SchuelerLernabschnittsdaten}
	 */
	public SchuelerLernabschnittsdaten patch(final long id, final SchuelerLernabschnittsdatenPatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var entity = loadLernabschnitt(id);
			final var schulform = eigeneSchuleService.getSchulform();
			final var abschnitte = loadAbschnitte(List.of(entity.Schuljahresabschnitts_ID));
			final int schuljahr = abschnitte.get(entity.Schuljahresabschnitts_ID).Jahr;
			final var context = loadValidationContext(List.of(dto), List.of(entity), abschnitte);
			patchLernabschnitt(entity, dto, schuljahr, schulform, context);
			epJahre.propagate(entity, schulform, hasLaufbahnChange(dto));
			return toApi(entity, schuljahr, schulform);
		});
	}

	/**
	 * Aktualisiert mehrere {@link SchuelerLernabschnittsdaten} wie {@link #patch(long, SchuelerLernabschnittsdatenPatchRequest)}.
	 * Die Operation läuft in einer Transaktion: Ist ein Request ungültig, so wird kein Lernabschnitt geändert.
	 * Mehrere Requests zu demselben Lernabschnitt werden nacheinander angewendet. Die Lernabschnitte, ihre Schuljahre und ggf.
	 * die Lernabschnitte für die Fortschreibung der EP-Jahre sowie die Referenzen (siehe {@link SchuelerLernabschnittBulkValidationContext})
	 * werden gesammelt geladen, sodass die Anzahl der Datenbankzugriffe nicht von der Anzahl der Requests abhängt.
	 *
	 * @param requests   die Requests mit den IDs der Lernabschnitte und den zu ändernden Feldern
	 *
	 * @return die aktualisierten {@link SchuelerLernabschnittsdaten} in der Reihenfolge der Requests, wobei jeder
	 *         Lernabschnitt nur einmal enthalten ist
	 */
	public List<SchuelerLernabschnittsdaten> patchMultiple(final List<SchuelerLernabschnittsdatenBatchPatchRequest> requests) {
		if (requests.isEmpty()) {
			return Collections.emptyList();
		}
		return TransactionSupport.transactional(() -> {
			final var entitiesById = loadLernabschnitte(requests);
			final var abschnitte = loadAbschnitte(entitiesById.values().stream()
					.map(entity -> entity.Schuljahresabschnitts_ID)
					.toList());
			final var schuljahrByIdAbschnitt = getSchuljahrByIdAbschnitt(abschnitte);
			final var schulform = eigeneSchuleService.getSchulform();
			final var lernabschnitteBySchueler = loadLernabschnitteFuerEpJahre(requests, entitiesById, schulform);
			final var context = loadValidationContext(requests, entitiesById.values(), abschnitte);
			for (final var request : requests) {
				final var entity = entitiesById.get(request.id);
				patchLernabschnitt(entity, request, schuljahrByIdAbschnitt.get(entity.Schuljahresabschnitts_ID), schulform, context);
				if (hasLaufbahnChange(request) && lernabschnitteBySchueler.containsKey(entity.Schueler_ID)) {
					epJahre.propagate(lernabschnitteBySchueler.get(entity.Schueler_ID));
				}
			}
			final List<DTOSchuelerLernabschnittsdaten> entities = requests.stream()
					.map(request -> entitiesById.get(request.id))
					.distinct()
					.toList();
			return toApi(entities, schuljahrByIdAbschnitt, schulform, true);
		});
	}

	private SchuelerLernabschnittBulkValidationContext loadValidationContext(final List<? extends SchuelerLernabschnittsdatenPatchRequest> dtos,
			final Collection<DTOSchuelerLernabschnittsdaten> entities, final Map<Long, DTOSchuljahresabschnitte> abschnitte) {
		return SchuelerLernabschnittBulkValidationContext.load(dtos, entities, abschnitte, lehrerRepository, klassenRepository, foerderschwerpunktRepository,
				schuelerschwerpunktRepository, fachklasseRepository, jahrgangRepository);
	}

	/**
	 * Lädt die Lernabschnitte zu den Requests mit einer Abfrage.
	 *
	 * @param requests   die Requests
	 *
	 * @return die Lernabschnitte, zugeordnet zu ihrer ID
	 *
	 * @throws ApiOperationException (NOT_FOUND), wenn zu einer ID kein Lernabschnitt existiert (die erste in der Reihenfolge der Requests)
	 */
	private Map<Long, DTOSchuelerLernabschnittsdaten> loadLernabschnitte(final List<SchuelerLernabschnittsdatenBatchPatchRequest> requests) {
		final var ids = requests.stream()
				.map(request -> request.id)
				.distinct()
				.toList();
		final var entitiesById = repository.findListByIds(ids).stream()
				.collect(Collectors.toMap(entity -> entity.ID, Function.identity()));
		ids.stream()
				.filter(id -> !entitiesById.containsKey(id))
				.findFirst()
				.ifPresent(id -> {
					throw new ApiOperationException(Status.NOT_FOUND, DATEN_NOT_FOUND_BY_ID.formatted(id));
				});
		return entitiesById;
	}

	/**
	 * Lädt für die Fortschreibung der EP-Jahre alle Lernabschnitte der Schüler, deren Laufbahn durch einen Request geändert wird,
	 * mit einer Abfrage. Die zu ändernden Lernabschnitte werden durch die bereits geladenen Objekte ersetzt, damit die Fortschreibung
	 * den aktuellen Stand berücksichtigt und auf nachfolgende Requests wirkt. Ohne Primarbereich wird nichts fortgeschrieben.
	 *
	 * @param requests       die Requests
	 * @param entitiesById   die zu ändernden Lernabschnitte, zugeordnet zu ihrer ID
	 * @param schulform      die Schulform der eigenen Schule
	 *
	 * @return die Lernabschnitte zugeordnet zur ID des Schülers, leer wenn nichts fortzuschreiben ist
	 */
	private Map<Long, List<DTOSchuelerLernabschnittsdaten>> loadLernabschnitteFuerEpJahre(final List<SchuelerLernabschnittsdatenBatchPatchRequest> requests,
			final Map<Long, DTOSchuelerLernabschnittsdaten> entitiesById, final Schulform schulform) {
		if (!schulform.hatPrimarbereich()) {
			return Collections.emptyMap();
		}
		final var idsSchueler = requests.stream()
				.filter(SchuelerLernabschnittService::hasLaufbahnChange)
				.map(request -> entitiesById.get(request.id).Schueler_ID)
				.distinct()
				.toList();
		if (idsSchueler.isEmpty()) {
			return Collections.emptyMap();
		}
		return repository.findListBySchuelerIDs(idsSchueler).stream()
				.map(lernabschnitt -> entitiesById.getOrDefault(lernabschnitt.ID, lernabschnitt))
				.collect(Collectors.groupingBy(lernabschnitt -> lernabschnitt.Schueler_ID));
	}

	private void patchLernabschnitt(final DTOSchuelerLernabschnittsdaten entity, final SchuelerLernabschnittsdatenPatchRequest dto, final int schuljahr,
			final Schulform schulform, final SchuelerLernabschnittBulkValidationContext context) {
		checkKompetenz(dto, entity);
		validatePatchRequest(dto, schuljahr, schulform, entity, context);
		final String pruefungsordnungVorher = entity.PruefOrdnung;
		applyPatch(dto, entity, schuljahr, schulform, context);
		dto.pruefungsOrdnung.ifPresent(kuerzel -> {
			if (!Objects.equals(kuerzel, pruefungsordnungVorher)) {
				validatePruefungsordnung(kuerzel, entity, schuljahr, schulform);
			}
		});
	}

	/**
	 * Aktualisiert die Bemerkungen zu dem Lernabschnitt mit der übergebenen ID teilweise (PATCH). Die allgemeine
	 * Zeugnisbemerkung wird beim Lernabschnitt gespeichert, die weiteren Bemerkungen in den Fach-Bemerkungen.
	 * Existiert noch kein Datensatz mit Fach-Bemerkungen, so wird dieser angelegt, sofern der Patch eine dieser
	 * Bemerkungen enthält. Ein leerer Patch ändert nichts.
	 *
	 * @param id    die ID des Lernabschnitts
	 * @param dto   der Patch-Request mit den zu ändernden Bemerkungen
	 */
	public void patchBemerkungen(final long id, final SchuelerLernabschnittBemerkungenPatchRequest dto) {
		TransactionSupport.transactional(() -> {
			final var entity = loadLernabschnitt(id);
			checkKompetenz(entity);
			bemerkungenMapper.patchBemerkungen(dto, entity);
			if (containsFachBemerkungen(dto)) {
				patchFachBemerkungen(id, dto);
			}
		});
	}

	private DTOSchuelerLernabschnittsdaten loadLernabschnitt(final long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, DATEN_NOT_FOUND_BY_ID.formatted(id)));
	}

	private DTOSchuelerLernabschnittsdaten createLernabschnitt(final SchuelerLernabschnittCreateRequest dto, final int schuljahr,
			final Schulform schulform, final SchuelerLernabschnittBulkValidationContext context) {
		final var entity = mapper.toDomain(dto, schuljahr, schulform);
		validateAndResolveJahrgang(entity, isKlasseOderJahrgangGesetzt(dto), dto.jahrgangID != null, context);
		validatePruefungsordnung(dto.pruefungsOrdnung, entity, schuljahr, schulform);
		return repository.create(entity);
	}

	private void applyPatch(final SchuelerLernabschnittsdatenPatchRequest dto, final DTOSchuelerLernabschnittsdaten entity,
			final int schuljahr, final Schulform schulform, final SchuelerLernabschnittBulkValidationContext context) {
		mapper.patch(dto, entity, schuljahr, schulform);
		validateAndResolveJahrgang(entity, isKlasseOderJahrgangGesetzt(dto), dto.jahrgangID.isPresent(), context);
	}

	private void checkKompetenz(final SchuelerLernabschnittCreateRequest dto) {
		benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(dto.klassenID);
	}

	private void checkKompetenz(final SchuelerLernabschnittsdatenPatchRequest dto, final DTOSchuelerLernabschnittsdaten entity) {
		if (dto.klassenID.isPresent() && (dto.klassenID.get() != null)) {
			benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(entity.Klassen_ID, dto.klassenID.get());
		} else {
			checkKompetenz(entity);
		}
	}

	private void checkKompetenz(final DTOSchuelerLernabschnittsdaten entity) {
		benutzerKompetenzService.pruefeKompetenzLeistungsdatenAendernKlassen(entity.Klassen_ID);
	}

	private static boolean containsFachBemerkungen(final SchuelerLernabschnittBemerkungenPatchRequest dto) {
		return dto.zeugnisASV.isPresent()
				|| dto.zeugnisLELS.isPresent()
				|| dto.zeugnisAUE.isPresent()
				|| dto.uebergangESF.isPresent()
				|| dto.foerderschwerpunkt.isPresent()
				|| dto.versetzungsentscheidung.isPresent();
	}

	private void patchFachBemerkungen(final long idLernabschnitt, final SchuelerLernabschnittBemerkungenPatchRequest dto) {
		final var vorhanden = bemerkungRepository.findMapByLernabschnittID(List.of(idLernabschnitt)).get(idLernabschnitt);
		if (vorhanden == null) {
			createFachBemerkungen(idLernabschnitt, dto);
		} else {
			bemerkungenMapper.patchFachBemerkungen(dto, vorhanden);
		}
	}

	private void createFachBemerkungen(final long idLernabschnitt, final SchuelerLernabschnittBemerkungenPatchRequest dto) {
		final var neu = new DTOSchuelerPSFachBemerkungen(-1, idLernabschnitt);
		bemerkungenMapper.patchFachBemerkungen(dto, neu);
		bemerkungRepository.create(neu);
	}

	// Request-spezifische Einstiege: lesen nur aus, welche Felder gesetzt sind, und delegieren an die gemeinsamen Prüfungen

	private void validateCreateRequest(final SchuelerLernabschnittCreateRequest dto, final int schuljahr, final Schulform schulform,
			final SchuelerLernabschnittBulkValidationContext context) {
		validateReferenzen(dto, schuljahr, schulform, context);
		validateKlasseImSchuljahresabschnitt(dto.klassenID, dto.schuljahresabschnitt, context);
		validateFolgeklasseImFolgeabschnitt(dto.folgeklassenID, dto.schuljahresabschnitt, context);
		validateEpJahreAenderbar(dto, schulform, context);
		validateDatumEndeNichtVorAnfang(dto.datumAnfang, dto.datumEnde);
		validateFehlstundenUnentschuldigtNichtUeberGesamt(dto.fehlstundenGesamt, dto.fehlstundenUnentschuldigt);
	}

	private void validateEpJahreAenderbar(final SchuelerLernabschnittCreateRequest dto, final Schulform schulform, final SchuelerLernabschnittBulkValidationContext context) {
		if (dto.idEpJahre != null) {
			epJahre.validateAenderbar(dto.idEpJahre, null, schulform, () -> context.getASDJahrgang(dto.jahrgangID));
		}
	}

	private void validateReferenzen(final SchuelerLernabschnittCreateRequest dto, final int schuljahr, final Schulform schulform,
			final SchuelerLernabschnittBulkValidationContext context) {
		validateIdLehrer(dto.tutorID, context);
		validateIdLehrer(dto.sonderpaedagogeID, context);
		validateIdKlasse(dto.folgeklassenID, context);
		validateIdKlasse(dto.klassenID, context);
		validateIdFoerderschwerpunkt(dto.foerderschwerpunkt1ID, context);
		validateIdFoerderschwerpunkt(dto.foerderschwerpunkt2ID, context);
		validateIdSchuelerschwerpunkt(dto.schwerpunktID, context);
		validateIdKlassenart(dto.idKlassenart);
		validateIdBetreuung(dto.idBetreuung);
		validateIdSchulgliederung(dto.idSchulgliederung);
		validateIdOrganisationsform(dto.idOrganisationsform, schulform);
		validateIdEpJahre(dto.idEpJahre);
		validateIdFachklasse(dto.fachklasseID, context);
		validateIdVersetzungsvermerk(dto.idVersetzungsvermerk, schuljahr, schulform);
		validateBilingualerZweig(dto.bilingualerZweig, schuljahr, schulform);
		validateIdJahrgang(dto.jahrgangID, context);
	}

	private void validatePatchRequest(final SchuelerLernabschnittsdatenPatchRequest dto, final int schuljahr, final Schulform schulform,
			final DTOSchuelerLernabschnittsdaten entity, final SchuelerLernabschnittBulkValidationContext context) {
		validateReferenzen(dto, schuljahr, schulform, context);
		dto.klassenID.ifPresent(idKlasse -> validateKlasseImSchuljahresabschnitt(idKlasse, entity.Schuljahresabschnitts_ID, context));
		dto.folgeklassenID.ifPresent(idKlasse -> validateFolgeklasseImFolgeabschnitt(idKlasse, entity.Schuljahresabschnitts_ID, context));
		validateEpJahreAenderbar(dto, schulform, entity, context);
		validateDatum(dto, entity);
		validateFehlstunden(dto, entity);
	}

	private void validateEpJahreAenderbar(final SchuelerLernabschnittsdatenPatchRequest dto, final Schulform schulform,
			final DTOSchuelerLernabschnittsdaten entity, final SchuelerLernabschnittBulkValidationContext context) {
		dto.idEpJahre.ifPresent(idEpJahre -> epJahre.validateAenderbar(idEpJahre, entity.EPJahre, schulform,
				() -> getASDJahrgangNachPatch(dto, entity, context)));
	}

	private static void validateDatum(final SchuelerLernabschnittsdatenPatchRequest dto, final DTOSchuelerLernabschnittsdaten entity) {
		if (dto.datumAnfang.isPresent() || dto.datumEnde.isPresent()) {
			validateDatumEndeNichtVorAnfang(dto.datumAnfang.orElse(entity.DatumVon), dto.datumEnde.orElse(entity.DatumBis));
		}
	}

	private static void validateFehlstunden(final SchuelerLernabschnittsdatenPatchRequest dto, final DTOSchuelerLernabschnittsdaten entity) {
		if (dto.fehlstundenGesamt.isPresent() || dto.fehlstundenUnentschuldigt.isPresent()) {
			validateFehlstundenUnentschuldigtNichtUeberGesamt(dto.fehlstundenGesamt.orElse(entity.SumFehlStd),
					dto.fehlstundenUnentschuldigt.orElse(entity.SumFehlStdU));
		}
	}

	private void validateReferenzen(final SchuelerLernabschnittsdatenPatchRequest dto, final int schuljahr, final Schulform schulform,
			final SchuelerLernabschnittBulkValidationContext context) {
		dto.tutorID.ifPresent(id -> validateIdLehrer(id, context));
		dto.sonderpaedagogeID.ifPresent(id -> validateIdLehrer(id, context));
		dto.folgeklassenID.ifPresent(id -> validateIdKlasse(id, context));
		dto.klassenID.ifPresent(id -> validateIdKlasse(id, context));
		dto.foerderschwerpunkt1ID.ifPresent(id -> validateIdFoerderschwerpunkt(id, context));
		dto.foerderschwerpunkt2ID.ifPresent(id -> validateIdFoerderschwerpunkt(id, context));
		dto.schwerpunktID.ifPresent(id -> validateIdSchuelerschwerpunkt(id, context));
		dto.idKlassenart.ifPresent(SchuelerLernabschnittService::validateIdKlassenart);
		dto.idBetreuung.ifPresent(SchuelerLernabschnittService::validateIdBetreuung);
		dto.idSchulgliederung.ifPresent(SchuelerLernabschnittService::validateIdSchulgliederung);
		dto.idOrganisationsform.ifPresent(id -> validateIdOrganisationsform(id, schulform));
		dto.idEpJahre.ifPresent(SchuelerLernabschnittService::validateIdEpJahre);
		dto.fachklasseID.ifPresent(id -> validateIdFachklasse(id, context));
		dto.idVersetzungsvermerk.ifPresent(id -> validateIdVersetzungsvermerk(id, schuljahr, schulform));
		dto.bilingualerZweig.ifPresent(kuerzel -> validateBilingualerZweig(kuerzel, schuljahr, schulform));
		dto.jahrgangID.ifPresent(id -> validateIdJahrgang(id, context));
	}

	private static String getASDJahrgangNachPatch(final SchuelerLernabschnittsdatenPatchRequest dto, final DTOSchuelerLernabschnittsdaten entity,
			final SchuelerLernabschnittBulkValidationContext context) {
		return dto.jahrgangID.isPresent() ? context.getASDJahrgang(dto.jahrgangID.get()) : entity.ASDJahrgang;
	}

	private static boolean isKlasseOderJahrgangGesetzt(final SchuelerLernabschnittCreateRequest dto) {
		return (dto.klassenID != null) || (dto.jahrgangID != null);
	}

	private static boolean isKlasseOderJahrgangGesetzt(final SchuelerLernabschnittsdatenPatchRequest dto) {
		return dto.klassenID.isPresent() || dto.jahrgangID.isPresent();
	}

	private static boolean hasLaufbahnChange(final SchuelerLernabschnittCreateRequest dto) {
		return (dto.idEpJahre != null) || (dto.jahrgangID != null);
	}

	private static boolean hasLaufbahnChange(final SchuelerLernabschnittsdatenPatchRequest dto) {
		return dto.idEpJahre.isPresent() || dto.jahrgangID.isPresent();
	}

	// Gemeinsame Prüfungen für Create und Patch

	private void validateSchuelerOhneLernabschnitt(final Long idSchueler, final Long idSchuljahresabschnitt) {
		validateSchuelerExists(idSchueler);
		validateKeinLernabschnittVorhanden(idSchueler, idSchuljahresabschnitt);
	}

	private void validateSchuelerExists(final Long idSchueler) {
		if (!schuelerRepository.existsById(idSchueler)) {
			throw new ApiOperationException(Status.BAD_REQUEST, REFERENZ_NOT_FOUND_BY_ID.formatted("kein Schüler", idSchueler));
		}
	}

	private void validateKeinLernabschnittVorhanden(final long idSchueler, final long idSchuljahresabschnitt) {
		// Das Anlegen vergibt immer die Wechsel-Nr. 0, der Unique-Index auf Schüler, Abschnitt und Wechsel-Nr. würde sonst verletzt
		final boolean vorhanden = repository.findListBySchuelerAndSchuljahresabschnitt(idSchueler, idSchuljahresabschnitt).stream()
				.anyMatch(lernabschnitt -> (lernabschnitt.WechselNr != null) && (lernabschnitt.WechselNr == 0));
		if (vorhanden) {
			throw new ApiOperationException(Status.CONFLICT,
					"Der Schüler mit der ID %d hat im Schuljahresabschnitt mit der ID %d bereits einen Lernabschnitt.".formatted(idSchueler, idSchuljahresabschnitt));
		}
	}

	private static void validateKlasseImSchuljahresabschnitt(final Long idKlasse, final Long idSchuljahresabschnitt, final SchuelerLernabschnittBulkValidationContext context) {
		if (idKlasse == null) {
			return;
		}
		context.findKlasse(idKlasse)
				.filter(klasse -> klasse.Schuljahresabschnitts_ID != idSchuljahresabschnitt)
				.ifPresent(klasse -> {
					throw new ApiOperationException(Status.BAD_REQUEST,
							"Die Klasse mit der ID %d gehört nicht zum Schuljahresabschnitt des Lernabschnitts.".formatted(idKlasse));
				});
	}

	private static void validateFolgeklasseImFolgeabschnitt(final Long idFolgeklasse, final Long idSchuljahresabschnitt,
			final SchuelerLernabschnittBulkValidationContext context) {
		if (idFolgeklasse == null) {
			return;
		}
		final Long idFolgeabschnitt = context.abschnittById().get(idSchuljahresabschnitt).FolgeAbschnitt_ID;
		context.findKlasse(idFolgeklasse)
				.filter(klasse -> !Objects.equals(klasse.Schuljahresabschnitts_ID, idFolgeabschnitt))
				.ifPresent(klasse -> {
					throw new ApiOperationException(Status.BAD_REQUEST,
							"Die Folgeklasse mit der ID %d gehört nicht zum folgenden Schuljahresabschnitt des Lernabschnitts.".formatted(idFolgeklasse));
				});
	}

	/**
	 * Prüft nach der Anwendung des Requests, ob Klasse und Jahrgang zueinander passen, und übernimmt bei einem geänderten
	 * Jahrgang dessen ASD-Jahrgang in den Lernabschnitt.
	 *
	 * @param entity                       der Lernabschnitt nach der Anwendung des Requests
	 * @param isKlasseOderJahrgangGesetzt  gibt an, ob der Request die Klasse oder den Jahrgang enthält
	 * @param isJahrgangGesetzt            gibt an, ob der Request den Jahrgang enthält
	 * @param context                      die gesammelt geladenen Daten für die Prüfung der Referenzen
	 */
	private static void validateAndResolveJahrgang(final DTOSchuelerLernabschnittsdaten entity, final boolean isKlasseOderJahrgangGesetzt,
			final boolean isJahrgangGesetzt, final SchuelerLernabschnittBulkValidationContext context) {
		if (isKlasseOderJahrgangGesetzt) {
			validateKlasseUndJahrgangKompatibel(entity, context);
		}
		if (isJahrgangGesetzt) {
			entity.ASDJahrgang = context.getASDJahrgang(entity.Jahrgang_ID);
		}
	}

	/**
	 * Prüft, ob die Prüfungsordnung bei der Schulform sowie der Schulgliederung und dem ASD-Jahrgang des Lernabschnitts
	 * im Schuljahr zulässig ist (siehe {@link PruefungsordnungUtils#istZulaessig}). Klassenart und Fachklasse werden
	 * dabei nicht berücksichtigt. Ist keine Prüfungsordnung angegeben, so wird nichts geprüft.
	 *
	 * @param kuerzel     das Kürzel der Prüfungsordnung oder null
	 * @param entity      der Lernabschnitt nach der Anwendung des Requests
	 * @param schuljahr   das Schuljahr des Lernabschnitts
	 * @param schulform   die Schulform der Schule
	 */
	private static void validatePruefungsordnung(final String kuerzel, final DTOSchuelerLernabschnittsdaten entity, final int schuljahr,
			final Schulform schulform) {
		if (kuerzel == null) {
			return;
		}
		final Schulgliederung gliederung = (entity.Schulgliederung == null) ? null : Schulgliederung.data().getWertByKuerzel(entity.Schulgliederung);
		final Jahrgaenge jahrgang = (entity.ASDJahrgang == null) ? null : Jahrgaenge.data().getWertBySchluessel(entity.ASDJahrgang);
		if (!PruefungsordnungUtils.istZulaessig(kuerzel, schuljahr, schulform, gliederung, jahrgang)) {
			throw new ApiOperationException(Status.BAD_REQUEST, ("Die Prüfungsordnung %s ist im Schuljahr %d/%02d für die Schulform, "
					+ "die Schulgliederung und den Jahrgang des Lernabschnitts nicht zulässig.").formatted(kuerzel, schuljahr, (schuljahr + 1) % 100));
		}
	}

	private static void validateKlasseUndJahrgangKompatibel(final DTOSchuelerLernabschnittsdaten entity, final SchuelerLernabschnittBulkValidationContext context) {
		if ((entity.Klassen_ID == null) || (entity.Jahrgang_ID == null)) {
			return;
		}
		final var klasse = context.findKlasse(entity.Klassen_ID).orElse(null);
		if ((klasse == null) || (klasse.Jahrgang_ID == null)) {
			return;
		}
		// Derselbe Jahrgang ist immer kompatibel, dafür muss der Katalog nicht befragt werden
		if (Objects.equals(klasse.Jahrgang_ID, entity.Jahrgang_ID)) {
			return;
		}
		final var asdJahrgangKlasse = context.getASDJahrgang(klasse.Jahrgang_ID);
		final var asdJahrgangLernabschnitt = context.getASDJahrgang(entity.Jahrgang_ID);
		if (!Objects.equals(asdJahrgangKlasse, asdJahrgangLernabschnitt)) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Der Jahrgang mit der ID %d ist für die Klasse mit der ID %d nicht zulässig.".formatted(entity.Jahrgang_ID, entity.Klassen_ID));
		}
	}

	private static void validateIdLehrer(final Long idLehrer, final SchuelerLernabschnittBulkValidationContext context) {
		validateExists(idLehrer, context.existingLehrerIds()::contains, "kein Lehrer");
	}

	private static void validateIdKlasse(final Long idKlasse, final SchuelerLernabschnittBulkValidationContext context) {
		validateExists(idKlasse, context.klasseById()::containsKey, "keine Klasse");
	}

	private static void validateIdFoerderschwerpunkt(final Long idFoerderschwerpunkt, final SchuelerLernabschnittBulkValidationContext context) {
		validateExists(idFoerderschwerpunkt, context.existingFoerderschwerpunktIds()::contains, "kein Förderschwerpunkt");
	}

	private static void validateIdSchuelerschwerpunkt(final Long idSchuelerschwerpunkt, final SchuelerLernabschnittBulkValidationContext context) {
		validateExists(idSchuelerschwerpunkt, context.existingSchuelerschwerpunktIds()::contains, "kein Schülerschwerpunkt");
	}

	private static void validateIdFachklasse(final Long idFachklasse, final SchuelerLernabschnittBulkValidationContext context) {
		validateExists(idFachklasse, context.existingFachklasseIds()::contains, "keine Fachklasse");
	}

	private static void validateIdJahrgang(final Long idJahrgang, final SchuelerLernabschnittBulkValidationContext context) {
		validateExists(idJahrgang, context.jahrgangById()::containsKey, "kein Jahrgang");
	}

	private static void validateIdKlassenart(final Long idKlassenart) {
		validateKatalogEintrag(idKlassenart, id -> Klassenart.data().getEintragByID(id), "keine gültige Klassenart");
	}

	private static void validateIdBetreuung(final Long idBetreuung) {
		validateKatalogEintrag(idBetreuung, id -> Betreuungsart.data().getEintragByID(id), "keine gültige Betreuungsart");
	}

	private static void validateIdSchulgliederung(final Long idSchulgliederung) {
		validateKatalogEintrag(idSchulgliederung, id -> Schulgliederung.data().getEintragByID(id), "keine gültige Schulgliederung");
	}

	private static void validateIdEpJahre(final Long idEpJahre) {
		validateKatalogEintrag(idEpJahre, id -> PrimarstufeSchuleingangsphaseBesuchsjahre.data().getEintragByID(id),
				"keine gültige Anzahl an Besuchsjahren in der Schuleingangsphase");
	}

	/**
	 * Prüft, ob zu der ID ein Datensatz existiert. Bei der ID {@code null} gibt es nichts zu prüfen.
	 *
	 * @param id            die zu prüfende ID, ggf. {@code null}
	 * @param existsById    die Prüfung auf Existenz, i. d. R. die Methode {@code existsById} des Repositories
	 * @param bezeichnung   die Bezeichnung für die Fehlermeldung, z. B. "kein Lehrer"
	 */
	private static void validateExists(final Long id, final LongPredicate existsById, final String bezeichnung) {
		if ((id != null) && !existsById.test(id)) {
			throw new ApiOperationException(Status.BAD_REQUEST, REFERENZ_NOT_FOUND_BY_ID.formatted(bezeichnung, id));
		}
	}

	/**
	 * Prüft, ob zu der ID ein Eintrag im Core-Type-Katalog existiert. Bei der ID {@code null} gibt es nichts zu prüfen.
	 *
	 * @param id               die zu prüfende ID, ggf. {@code null}
	 * @param getEintragByID   liefert den Katalogeintrag zu der ID oder {@code null}
	 * @param bezeichnung      die Bezeichnung für die Fehlermeldung, z. B. "keine gültige Klassenart"
	 */
	private static void validateKatalogEintrag(final Long id, final LongFunction<?> getEintragByID, final String bezeichnung) {
		if ((id != null) && (getEintragByID.apply(id) == null)) {
			throw new ApiOperationException(Status.BAD_REQUEST, REFERENZ_NOT_FOUND_BY_ID.formatted(bezeichnung, id));
		}
	}

	private static void validateIdOrganisationsform(final Long idOrganisationsform, final Schulform schulform) {
		if (idOrganisationsform == null) {
			return;
		}
		final var organisationsform = SchuelerLernabschnittsdatenMapper.getOrganisationsformKatalog(schulform).getEintragByID(idOrganisationsform);
		if (organisationsform == null) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Es existiert keine gültige Organisationsform mit der ID %d für die Schulform %s.".formatted(idOrganisationsform, schulform.name()));
		}
	}

	private static void validateIdVersetzungsvermerk(final Long idVersetzungsvermerk, final int schuljahr, final Schulform schulform) {
		if (idVersetzungsvermerk == null) {
			return;
		}
		final var versetzungsvermerk = Versetzungsvermerk.data().getWertByIDOrNull(idVersetzungsvermerk);
		if ((versetzungsvermerk == null) || !(Versetzungsvermerk.data().hatSchulform(schuljahr, schulform, versetzungsvermerk))) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Es existiert kein gültiger Versetzungsvermerk mit der ID %d im Schuljahr %d für die Schulform %s."
							.formatted(idVersetzungsvermerk, schuljahr, schulform.name()));
		}
	}

	private static void validateBilingualerZweig(final String kuerzel, final int schuljahr, final Schulform schulform) {
		if (kuerzel == null) {
			return;
		}
		final var bilingualerZweig = BilingualeSprache.data().getWertByKuerzel(kuerzel);
		if ((bilingualerZweig == null) || !(BilingualeSprache.data().hatSchulform(schuljahr, schulform, bilingualerZweig))) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Es existiert kein gültiger bilingualer Zweig mit dem Kürzel %s im Schuljahr %d für die Schulform %s."
							.formatted(kuerzel, schuljahr, schulform.name()));
		}
	}

	private static void validateDatumEndeNichtVorAnfang(final String datumVon, final String datumBis) {
		if (StringUtils.isNotBlank(datumVon) && StringUtils.isNotBlank(datumBis) && (datumBis.compareTo(datumVon) < 0)) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Das Enddatum %s darf nicht vor dem Anfangsdatum %s liegen.".formatted(datumBis, datumVon));
		}
	}

	private static void validateFehlstundenUnentschuldigtNichtUeberGesamt(final Integer fehlstundenGesamt, final Integer fehlstundenUnentschuldigt) {
		if ((fehlstundenGesamt != null) && (fehlstundenUnentschuldigt != null) && (fehlstundenUnentschuldigt > fehlstundenGesamt)) {
			throw new ApiOperationException(Status.BAD_REQUEST,
					"Die unentschuldigten Fehlstunden (%d) dürfen die gesamten Fehlstunden (%d) nicht übersteigen."
							.formatted(fehlstundenUnentschuldigt, fehlstundenGesamt));
		}
	}

	// Schuljahr und Mapping ins API-Modell

	private int loadSchuljahr(final long idSchuljahresabschnitt) {
		return loadAbschnitte(List.of(idSchuljahresabschnitt)).get(idSchuljahresabschnitt).Jahr;
	}

	/**
	 * Ermittelt zu den übergebenen Schuljahresabschnitt-IDs das jeweilige Schuljahr. Alle Schuljahresabschnitte müssen existieren.
	 *
	 * @param idsSchuljahresabschnitte   die IDs der Schuljahresabschnitte (Duplikate sind erlaubt)
	 *
	 * @return die Map von der Schuljahresabschnitt-ID auf das Schuljahr (z. B. 2024)
	 */
	private Map<Long, Integer> loadSchuljahrByIdAbschnitt(final List<Long> idsSchuljahresabschnitte) {
		return getSchuljahrByIdAbschnitt(loadAbschnitte(idsSchuljahresabschnitte));
	}

	private static Map<Long, Integer> getSchuljahrByIdAbschnitt(final Map<Long, DTOSchuljahresabschnitte> abschnittById) {
		return abschnittById.values().stream().collect(Collectors.toMap(abschnitt -> abschnitt.ID, abschnitt -> abschnitt.Jahr));
	}

	private Map<Long, DTOSchuljahresabschnitte> loadAbschnitte(final List<Long> idsSchuljahresabschnitte) {
		if (CollectionUtils.isEmpty(idsSchuljahresabschnitte)) {
			return Collections.emptyMap();
		}

		final var uniqueIds = idsSchuljahresabschnitte.stream()
				.distinct()
				.toList();
		final var abschnittById = schuljahresabschnitteRepo.findListByIds(uniqueIds).stream()
				.collect(Collectors.toMap(abschnitt -> abschnitt.ID, Function.identity()));
		validateAllAbschnitteFound(uniqueIds, abschnittById);
		return abschnittById;
	}

	private static void validateAllAbschnitteFound(final List<Long> uniqueIds, final Map<Long, DTOSchuljahresabschnitte> abschnittById) {
		final var missing = uniqueIds.stream()
				.filter(id -> !abschnittById.containsKey(id))
				.toList();
		if (!missing.isEmpty()) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Keine Schuljahresabschnitte gefunden für IDs: " + missing);
		}
	}

	private SchuelerLernabschnittsdaten toApi(final DTOSchuelerLernabschnittsdaten entity) {
		return toApi(List.of(entity), true).getFirst();
	}

	/**
	 * Wandelt einen Lernabschnitt in das API-Modell um, wobei Schuljahr und Schulform bereits bekannt sind.
	 *
	 * @param entity      der Lernabschnitt
	 * @param schuljahr   das Schuljahr des Lernabschnitts
	 * @param schulform   die Schulform der Schule
	 *
	 * @return das API-Modell
	 */
	private SchuelerLernabschnittsdaten toApi(final DTOSchuelerLernabschnittsdaten entity, final int schuljahr, final Schulform schulform) {
		return toApi(List.of(entity), Map.of(entity.Schuljahresabschnitts_ID, schuljahr), schulform, true).getFirst();
	}

	/**
	 * Wandelt eine Liste von Entities in API-Modelle um. Schuljahre, Schulform und Zusatzdaten werden dabei gebündelt
	 * für alle Entities geladen, um einzelne Datenbankabfragen pro Lernabschnitt zu vermeiden.
	 *
	 * @param entities            die Entities der Lernabschnitte
	 * @param mitLeistungsdaten   gibt an, ob die Leistungsdaten geladen werden sollen
	 *
	 * @return die API-Modelle in der Reihenfolge der Entities, leer bei leerer Entity-Liste
	 */
	private List<SchuelerLernabschnittsdaten> toApi(final List<DTOSchuelerLernabschnittsdaten> entities, final boolean mitLeistungsdaten) {
		if (entities.isEmpty()) {
			return List.of();
		}

		final var idsSchuljahresabschnitte = entities.stream()
				.map(entity -> entity.Schuljahresabschnitts_ID)
				.toList();
		return toApi(entities, loadSchuljahrByIdAbschnitt(idsSchuljahresabschnitte), eigeneSchuleService.getSchulform(), mitLeistungsdaten);
	}

	/**
	 * Wandelt eine Liste von Entities wie {@link #toApi(List, boolean)} in API-Modelle um, wobei die Schuljahre und die Schulform
	 * bereits geladen sind.
	 *
	 * @param entities                 die Entities der Lernabschnitte
	 * @param schuljahrByIdAbschnitt   die Schuljahre zu den IDs der Schuljahresabschnitte, mindestens zu denen der Entities
	 * @param schulform                die Schulform der Schule
	 * @param mitLeistungsdaten        gibt an, ob die Leistungsdaten geladen werden sollen
	 *
	 * @return die API-Modelle in der Reihenfolge der Entities
	 */
	private List<SchuelerLernabschnittsdaten> toApi(final List<DTOSchuelerLernabschnittsdaten> entities, final Map<Long, Integer> schuljahrByIdAbschnitt,
			final Schulform schulform, final boolean mitLeistungsdaten) {
		final var kontextById = kontextLoader.load(entities, schuljahrByIdAbschnitt, mitLeistungsdaten);

		return entities.stream()
				.map(entity -> toApi(entity, schuljahrByIdAbschnitt, schulform, kontextById))
				.toList();
	}

	private SchuelerLernabschnittsdaten toApi(final DTOSchuelerLernabschnittsdaten entity, final Map<Long, Integer> schuljahrByIdAbschnitt,
			final Schulform schulform, final Map<Long, SchuelerLernabschnittsdatenMappingContext> kontextById) {
		final var schuljahr = schuljahrByIdAbschnitt.get(entity.Schuljahresabschnitts_ID);
		final var kontext = kontextById.getOrDefault(entity.ID, SchuelerLernabschnittsdatenMappingContext.empty());
		return mapper.toApi(entity, schuljahr, schulform, kontext);
	}

}
