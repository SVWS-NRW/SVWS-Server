package de.svws_nrw.service.schule.katalog.kindergarten;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Kindergarten;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.grundschule.DTOKindergarten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.kindergarten.KindergartenMapper;
import de.svws_nrw.repo.schule.kataloge.kindergarten.KindergartenRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service für den Katalog der Kindergärten.
 */
public final class KindergartenService {

	private static final String ENTITY_LABEL = "Kindergarten";

	private static final String BEZEICHNUNG_EXISTS = "Die Bezeichnung %s ist bereits vorhanden.";

	private static final String ID_NOT_FOUND = "Es wurde kein Kindergarten mit der ID %d gefunden.";

	private final KindergartenRepository repository;
	private final KindergartenMapper mapper;

	/**
	 * Erstellt einen neuen KindergartenService.
	 *
	 * @param repository das Repository für den Datenbankzugriff auf Kindergärten
	 * @param mapper     der Mapper zur Konvertierung zwischen Domain- und API-Modellen
	 */
	public KindergartenService(final KindergartenRepository repository, final KindergartenMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Kindergärten zurück, aufsteigend nach ID sortiert. Bei jedem Kindergarten wird angegeben, ob er von Schülern referenziert wird.
	 *
	 * @return die Liste aller Kindergärten
	 */
	public List<Kindergarten> getAll() {
		final var entities = repository.getAll();
		final var ids = entities.stream()
				.map(e -> e.id)
				.toList();
		final var referencedIds = repository.getReferencedIds(ids);

		return entities.stream()
				.map(e -> mapWithReferenceFlag(e, referencedIds))
				.sorted(Comparator.comparingLong(k -> k.id))
				.toList();
	}

	/**
	 * Erstellt einen neuen Kindergarten. Die Bezeichnung muss (ohne Beachtung der Groß-/Kleinschreibung) eindeutig sein.
	 *
	 * @param dto die Daten des neuen Kindergartens
	 *
	 * @return der erstellte Kindergarten
	 */
	public Kindergarten create(final KindergartenCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateBezeichnungUnused(dto.bezeichnung);
			return mapper.toApi(repository.create(mapper.toDomain(dto)));
		});
	}

	/**
	 * Aktualisiert einen Kindergarten teilweise. Nur die im Request gesetzten Felder werden geändert.
	 *
	 * @param id  die ID des Kindergartens
	 * @param dto die zu ändernden Felder
	 *
	 * @return der aktualisierte Kindergarten
	 */
	public Kindergarten patch(final long id, final KindergartenPatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var entity = getEntityById(id);
			if (dto.bezeichnung.isPresent()) {
				validateBezeichnungUnusedByOthers(dto.bezeichnung.get(), id);
			}
			mapper.patch(dto, entity);
			return mapWithReferenceFlag(entity, repository.getReferencedIds(List.of(id)));
		});
	}

	/**
	 * Löscht mehrere Kindergärten anhand ihrer IDs. Nicht gefundene IDs werden als Fehler in der Antwort markiert.
	 * Eine Referenzprüfung findet nicht statt, bei referenzierenden Schülern wird der Kindergarten durch die Datenbank entfernt.
	 *
	 * @param idsToDelete die IDs der zu löschenden Kindergärten
	 *
	 * @return eine Liste mit dem Ergebnis je ID, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() ->
				BulkDeleteUtils.delete(idsToDelete, repository, e -> e.id, ENTITY_LABEL, BulkDeleteUtils.LONG_ID));
	}

	private DTOKindergarten getEntityById(final long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, ID_NOT_FOUND.formatted(id)));
	}

	private void validateBezeichnungUnused(final String bezeichnung) {
		if (repository.bezeichnungIsAlreadyUsedCreate(bezeichnung)) {
			throw bezeichnungExists(bezeichnung);
		}
	}

	private void validateBezeichnungUnusedByOthers(final String bezeichnung, final long id) {
		if (repository.bezeichnungIsAlreadyUsedPatch(bezeichnung, id)) {
			throw bezeichnungExists(bezeichnung);
		}
	}

	private static ApiOperationException bezeichnungExists(final String bezeichnung) {
		return new ApiOperationException(Response.Status.BAD_REQUEST, BEZEICHNUNG_EXISTS.formatted(bezeichnung));
	}

	private Kindergarten mapWithReferenceFlag(final DTOKindergarten entity, final Set<Long> referencedIds) {
		final var kindergarten = mapper.toApi(entity);
		kindergarten.referenziertInAnderenTabellen = referencedIds.contains(entity.id);
		return kindergarten;
	}

}
