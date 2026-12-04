package de.svws_nrw.service.schule.katalog.entlassgrund;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.kataloge.KatalogEntlassgrund;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOEntlassarten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.entlassgrund.EntlassgrundMapper;
import de.svws_nrw.repo.schule.kataloge.entlassgrund.EntlassgrundRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service für die Verwaltung von Entlassgründen
 * <p>
 * Stellt CRUD-Operationen für Entlassgründe bereit und führt Validierungen durch
 */
public final class EntlassgrundService {

	private static final String ENTITY_LABEL = "Entlassgrund";

	private static final String BEZEICHNUNG_EXISTS = "Die Bezeichnung %s ist bereits vorhanden.";

	private static final String BEZEICHNUNG_MISSING = "Keine Bezeichnung für den Entlassgrund übergeben.";

	private static final String BEZEICHNUNG_NOT_UNIQUE = "Die Bezeichnung %s kann nicht eindeutig einem Entlassgrund zugeordnet werden.";

	private static final String ID_MISSING = "Die ID für den Entlassgrund darf nicht null sein.";

	private static final String ID_NOT_FOUND = "Es wurde kein Entlassgrund mit der ID %d gefunden.";

	private final EntlassgrundRepository repository;
	private final EntlassgrundMapper mapper;

	/**
	 * Erstellt einen neuen EntlassgrundService
	 *
	 * @param repository das Repository für den Datenbankzugriff auf Entlassgründe
	 * @param mapper     der Mapper zur Konvertierung zwischen Domain- und API-Modellen
	 */
	public EntlassgrundService(final EntlassgrundRepository repository, final EntlassgrundMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Entlassgründe zurück, aufsteigend nach ID sortiert. Bei jedem Entlassgrund wird
	 * angegeben, ob er referenziert ist.
	 *
	 * @return eine Liste aller Entlassgründe
	 */
	public List<KatalogEntlassgrund> getAll() {
		final var entities = repository.getAll();
		final var ids = entities.stream()
				.map(e -> e.id)
				.toList();
		final var referencedIds = repository.getReferencedIds(ids);
		return entities.stream()
				.map(e -> mapWithReferenceFlag(e, referencedIds))
				.sorted(Comparator.comparingLong(e -> e.id))
				.toList();
	}

	/**
	 * Gibt die IDs aller Entlassgründe zu ihren Bezeichnungen zurück.
	 *
	 * @return eine Map von der Bezeichnung auf die ID
	 */
	public Map<String, Long> getIdsByBezeichnung() {
		return repository.getAll()
				.stream()
				.collect(Collectors.toMap(e -> e.bezeichnung, e -> e.id));
	}

	/**
	 * Gibt die ID des Entlassgrundes zur Bezeichnung zurück.
	 *
	 * @param bezeichnung die Bezeichnung des Entlassgrundes
	 *
	 * @return die ID des Entlassgrundes
	 */
	public Long getIdByBezeichnung(final String bezeichnung) {
		return getEntityByBezeichnung(bezeichnung).id;
	}

	/**
	 * Gibt die Bezeichnung des Entlassgrundes zur ID zurück.
	 *
	 * @param id die ID des Entlassgrundes
	 *
	 * @return die Bezeichnung des Entlassgrundes
	 */
	public String getBezeichnungById(final Long id) {
		return getEntityById(id).bezeichnung;
	}

	/**
	 * Erstellt einen neuen Entlassgrund. Die Bezeichnung muss (ohne Beachtung der Groß-/Kleinschreibung) eindeutig sein.
	 *
	 * @param dto die Daten des neuen Entlassgrundes
	 *
	 * @return der erstellte Entlassgrund
	 */
	public KatalogEntlassgrund create(final EntlassgrundCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateBezeichnungUnused(dto.bezeichnung);
			final var created = repository.create(mapper.toDomain(dto));
			return mapper.toApi(created);
		});
	}

	/**
	 * Aktualisiert einen bestehenden Entlassgrund teilweise (PATCH). Nur die im Request gesetzten Felder werden geändert.
	 *
	 * @param id  die ID des zu aktualisierenden Entlassgrundes
	 * @param dto die zu ändernden Felder
	 *
	 * @return der aktualisierte Entlassgrund
	 */
	public KatalogEntlassgrund patch(final long id, final EntlassgrundPatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var entity = getEntityById(id);
			mapper.patch(dto, entity);
			return mapper.toApi(entity);
		});
	}

	/**
	 * Löscht mehrere Entlassgründe anhand ihrer IDs. Nicht gefundene IDs werden als Fehler in der Antwort markiert.
	 * Referenzierte Entlassgründe werden nicht gelöscht, sondern mit einer Fehlermeldung markiert
	 *
	 * @param idsToDelete die IDs der zu löschenden Entlassgründe
	 *
	 * @return eine Liste mit dem Ergebnis je ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() ->
				BulkDeleteUtils.deleteWithReferenceCheck(idsToDelete, repository, e -> e.id, ENTITY_LABEL, BulkDeleteUtils.LONG_ID));
	}

	private DTOEntlassarten getEntityById(final Long id) {
		if (id == null) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, ID_MISSING);
		}
		return repository.findById(id)
				.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, ID_NOT_FOUND.formatted(id)));
	}

	private DTOEntlassarten getEntityByBezeichnung(final String bezeichnung) {
		if (bezeichnung == null) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, BEZEICHNUNG_MISSING);
		}
		final var result = repository.getListByBezeichnung(bezeichnung);
		if (result.size() != 1) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, BEZEICHNUNG_NOT_UNIQUE.formatted(bezeichnung));
		}
		return result.getFirst();
	}

	private void validateBezeichnungUnused(final String bezeichnung) {
		if (repository.bezeichnungIsAlreadyUsedCreate(bezeichnung)) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, BEZEICHNUNG_EXISTS.formatted(bezeichnung));
		}
	}

	private KatalogEntlassgrund mapWithReferenceFlag(final DTOEntlassarten entity, final Set<Long> referencedIds) {
		final var entlassgrund = mapper.toApi(entity);
		entlassgrund.referenziertInAnderenTabellen = referencedIds.contains(entity.id);
		return entlassgrund;
	}

}
