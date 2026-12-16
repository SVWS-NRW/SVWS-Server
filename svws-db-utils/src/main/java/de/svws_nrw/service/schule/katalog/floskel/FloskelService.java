package de.svws_nrw.service.schule.katalog.floskel;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Floskel;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.katalog.DTOFloskeln;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelnJahrgaenge;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.floskel.FloskelMapper;
import de.svws_nrw.repo.schule.kataloge.fach.FachRepository;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelJahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelRepository;
import de.svws_nrw.repo.schule.kataloge.floskelgruppe.FloskelgruppeRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service für die Verwaltung des Katalogs der Floskeln.
 * <p>
 * Stellt das Lesen, Anlegen, Ändern und Löschen von Floskeln bereit und führt die Validierungen durch.
 */
public final class FloskelService {

	private static final String ENTITY_LABEL = "Floskel";

	private static final String ID_NOT_FOUND = "Es wurde keine Floskel mit der ID %d gefunden.";

	private static final String KUERZEL_EXISTS = "Das Kürzel %s wird bereits verwendet.";

	private static final String FLOSKELGRUPPE_NOT_FOUND = "Keine Floskelgruppe mit der ID %d vorhanden.";

	private static final String FACH_NOT_FOUND = "Kein Fach mit der ID %d gefunden.";

	private static final String DUPLICATE_JAHRGAENGE = "Die Liste der neuen JahrgangIDs darf keine Duplikate enthalten.";

	private final FloskelRepository repository;
	private final FloskelJahrgangRepository floskelJahrgangRepository;
	private final FloskelJahrgangZuordnungService zuordnungService;
	private final FloskelgruppeRepository floskelgruppeRepository;
	private final FachRepository fachRepository;
	private final FloskelMapper mapper;

	/**
	 * Erstellt einen neuen FloskelService.
	 *
	 * @param repository                das Repository für die Floskeln
	 * @param floskelJahrgangRepository das Repository für die Jahrgangszuordnungen
	 * @param zuordnungService          der Service zum Anlegen und Löschen von Jahrgangszuordnungen
	 * @param floskelgruppeRepository   das Repository für die Floskelgruppen
	 * @param fachRepository            das Repository für die Fächer
	 * @param mapper                    der Mapper zur Konvertierung zwischen Domain- und API-Modellen
	 */
	public FloskelService(
			final FloskelRepository repository,
			final FloskelJahrgangRepository floskelJahrgangRepository,
			final FloskelJahrgangZuordnungService zuordnungService,
			final FloskelgruppeRepository floskelgruppeRepository,
			final FachRepository fachRepository,
			final FloskelMapper mapper) {
		this.repository = repository;
		this.floskelJahrgangRepository = floskelJahrgangRepository;
		this.zuordnungService = zuordnungService;
		this.floskelgruppeRepository = floskelgruppeRepository;
		this.fachRepository = fachRepository;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Floskeln mit ihren Jahrgängen zurück, aufsteigend nach ID sortiert.
	 *
	 * @return eine Liste aller Floskeln
	 */
	public List<Floskel> getAll() {
		final var idsJahrgaenge = getIdsJahrgaengeByIdFloskel();
		return repository.getAll().stream()
				.map(e -> mapWithIdsJahrgaenge(e, idsJahrgaenge.getOrDefault(e.id, List.of())))
				.sorted(Comparator.comparingLong(f -> f.id))
				.toList();
	}

	/**
	 * Erstellt eine neue Floskel mit ihren Jahrgangszuordnungen. Das Kürzel muss (ohne Beachtung der Groß-/Kleinschreibung)
	 * eindeutig sein. Floskelgruppe, Fach und Jahrgänge müssen existieren.
	 *
	 * @param dto die Daten der neuen Floskel
	 *
	 * @return die erstellte Floskel
	 */
	public Floskel create(final FloskelCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateKuerzelUnused(dto.kuerzel);
			validateFloskelgruppeExists(dto.idFloskelgruppe);
			validateFachExists(dto.idFach);
			validateNoDuplicates(dto.idsJahrgaenge);

			final var created = repository.create(mapper.toDomain(dto));
			repository.flush();
			createZuordnungen(created.id, dto.idsJahrgaenge);

			return mapWithIdsJahrgaenge(created, dto.idsJahrgaenge);
		});
	}

	/**
	 * Aktualisiert eine bestehende Floskel teilweise (PATCH). Nur die im Request gesetzten Felder werden geändert.
	 *
	 * @param id  die ID der zu aktualisierenden Floskel
	 * @param dto die zu ändernden Felder
	 *
	 * @return die aktualisierte Floskel
	 */
	public Floskel patch(final long id, final FloskelPatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var entity = repository.findById(id)
					.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, ID_NOT_FOUND.formatted(id)));
			validatePatch(id, dto);

			mapper.patch(dto, entity);
			dto.idsJahrgaenge.ifPresent(ids -> updateZuordnungen(id, ids));

			return mapWithIdsJahrgaenge(entity, getIdsJahrgaenge(id));
		});
	}

	/**
	 * Löscht mehrere Floskeln anhand ihrer IDs. Nicht gefundene IDs werden als Fehler in der Antwort markiert.
	 *
	 * @param idsToDelete die IDs der zu löschenden Floskeln
	 *
	 * @return eine Liste mit dem Ergebnis je ID, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() ->
				BulkDeleteUtils.delete(
						idsToDelete,
						repository,
						e -> e.id,
						ENTITY_LABEL,
						BulkDeleteUtils.LONG_ID
				));
	}

	private Map<Long, List<Long>> getIdsJahrgaengeByIdFloskel() {
		return floskelJahrgangRepository.getAll().stream()
				.collect(Collectors.groupingBy(
						z -> z.idFloskel,
						Collectors.mapping(z -> z.idJahrgang, Collectors.toList())));
	}

	private List<Long> getIdsJahrgaenge(final long idFloskel) {
		return floskelJahrgangRepository.getListByIdFloskel(idFloskel).stream()
				.map(z -> z.idJahrgang)
				.toList();
	}

	private Floskel mapWithIdsJahrgaenge(final DTOFloskeln entity, final List<Long> idsJahrgaenge) {
		final var floskel = mapper.toApi(entity);
		floskel.idsJahrgaenge = idsJahrgaenge;
		return floskel;
	}

	private void validatePatch(final long id, final FloskelPatchRequest dto) {
		dto.kuerzel.ifPresent(kuerzel -> validateKuerzelUnusedByOthers(kuerzel, id));
		dto.idFloskelgruppe.ifPresent(this::validateFloskelgruppeExists);
		dto.idFach.ifPresent(this::validateFachExists);
		dto.idsJahrgaenge.ifPresent(FloskelService::validateNoDuplicates);
	}

	private void validateKuerzelUnused(final String kuerzel) {
		if (repository.kuerzelIsAlreadyUsedCreate(kuerzel)) {
			throw kuerzelExists(kuerzel);
		}
	}

	private void validateKuerzelUnusedByOthers(final String kuerzel, final long id) {
		if (repository.kuerzelIsAlreadyUsedPatch(kuerzel, id)) {
			throw kuerzelExists(kuerzel);
		}
	}

	private void validateFloskelgruppeExists(final Long idFloskelgruppe) {
		if ((idFloskelgruppe != null) && floskelgruppeRepository.findById(idFloskelgruppe).isEmpty()) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, FLOSKELGRUPPE_NOT_FOUND.formatted(idFloskelgruppe));
		}
	}

	private void validateFachExists(final Long idFach) {
		if ((idFach != null) && fachRepository.findById(idFach).isEmpty()) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, FACH_NOT_FOUND.formatted(idFach));
		}
	}

	private static void validateNoDuplicates(final List<Long> idsJahrgaenge) {
		if (new HashSet<>(idsJahrgaenge).size() != idsJahrgaenge.size()) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, DUPLICATE_JAHRGAENGE);
		}
	}

	private void updateZuordnungen(final long idFloskel, final List<Long> idsJahrgaenge) {
		final var existing = floskelJahrgangRepository.getListByIdFloskel(idFloskel);
		deleteObsoleteZuordnungen(existing, new HashSet<>(idsJahrgaenge));
		createZuordnungen(idFloskel, getNewIdsJahrgaenge(existing, idsJahrgaenge));
	}

	private void deleteObsoleteZuordnungen(final List<DTOFloskelnJahrgaenge> existing, final Set<Long> idsJahrgaenge) {
		final var obsoleteIds = existing.stream()
				.filter(z -> !idsJahrgaenge.contains(z.idJahrgang))
				.map(z -> z.id)
				.toList();
		if (!obsoleteIds.isEmpty()) {
			zuordnungService.delete(obsoleteIds);
		}
	}

	private static List<Long> getNewIdsJahrgaenge(final List<DTOFloskelnJahrgaenge> existing, final List<Long> idsJahrgaenge) {
		final var existingIds = existing.stream()
				.map(z -> z.idJahrgang)
				.collect(Collectors.toSet());
		return idsJahrgaenge.stream()
				.filter(id -> !existingIds.contains(id))
				.toList();
	}

	private void createZuordnungen(final long idFloskel, final List<Long> idsJahrgaenge) {
		idsJahrgaenge.stream()
				.map(idJahrgang -> createZuordnungRequest(idFloskel, idJahrgang))
				.forEach(zuordnungService::create);
	}

	private static FloskelJahrgangZuordnungCreateRequest createZuordnungRequest(final long idFloskel, final long idJahrgang) {
		final var request = new FloskelJahrgangZuordnungCreateRequest();
		request.idFloskel = idFloskel;
		request.idJahrgang = idJahrgang;
		return request;
	}

	private static ApiOperationException kuerzelExists(final String kuerzel) {
		return new ApiOperationException(Response.Status.BAD_REQUEST, KUERZEL_EXISTS.formatted(kuerzel));
	}

}
