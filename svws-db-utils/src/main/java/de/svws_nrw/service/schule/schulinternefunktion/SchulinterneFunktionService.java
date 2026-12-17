package de.svws_nrw.service.schule.schulinternefunktion;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.SchulinterneFunktion;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchulinterneFunktion;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.schulinternefunktion.SchulinterneFunktionMapper;
import de.svws_nrw.repo.schule.schulinternefunktion.SchulinterneFunktionRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service für den Katalog der schulinternen Funktionen.
 */
public final class SchulinterneFunktionService {

	private static final String ENTITY_LABEL = "Schulinterne Funktion";

	private static final String BEZEICHNUNG_EXISTS = "Die Bezeichnung %s ist bereits vorhanden.";

	private static final String ID_NOT_FOUND = "Die schulinterne Funktion mit der ID %d wurde nicht gefunden.";

	private final SchulinterneFunktionRepository repository;
	private final SchulinterneFunktionMapper mapper;

	/**
	 * Erstellt einen neuen SchulinterneFunktionService.
	 *
	 * @param repository das Repository für den Datenbankzugriff auf schulinterne Funktionen
	 * @param mapper     der Mapper zur Konvertierung zwischen Domain- und API-Modellen
	 */
	public SchulinterneFunktionService(final SchulinterneFunktionRepository repository, final SchulinterneFunktionMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Funktionen zurück, aufsteigend nach ID sortiert. Bei jeder Funktion wird angegeben, ob sie
	 * referenziert ist.
	 *
	 * @return die Liste aller schulinternen Funktionen
	 */
	public List<SchulinterneFunktion> getAll() {
		final var entities = repository.getAll();
		final var ids = entities.stream()
				.map(e -> e.id)
				.toList();
		final var referencedIds = repository.getReferencedIds(ids);

		return entities.stream()
				.map(e -> mapWithReferenceFlag(e, referencedIds))
				.sorted(Comparator.comparingLong(f -> f.id))
				.toList();
	}

	/**
	 * Erstellt eine neue schulinterne Funktion. Die Bezeichnung muss (ohne Beachtung der Groß- oder Kleinschreibung) eindeutig sein.
	 *
	 * @param dto die Daten der neuen schulinternen Funktion
	 *
	 * @return die erstellte schulinterne Funktion
	 */
	public SchulinterneFunktion create(final SchulinterneFunktionCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateBezeichnungUnused(dto.bezeichnung);
			return mapper.toApi(repository.create(mapper.toDomain(dto)));
		});
	}

	/**
	 * Aktualisiert eine schulinterne Funktion teilweise. Nur die im Request gesetzten Felder werden geändert.
	 *
	 * @param id  die ID der schulinternen Funktion
	 * @param dto die zu ändernden Felder
	 *
	 * @return die aktualisierte schulinterne Funktion
	 */
	public SchulinterneFunktion patch(final long id, final SchulinterneFunktionPatchRequest dto) {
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
	 * Löscht mehrere schulinterne Funktionen anhand ihrer IDs. Nicht gefundene und bei Lehrkräften verwendete
	 * Funktionen werden nicht gelöscht, sondern als Fehler in der Antwort markiert.
	 *
	 * @param idsToDelete die IDs der zu löschenden schulinternen Funktionen
	 *
	 * @return eine Liste mit dem Ergebnis je ID, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() ->
				BulkDeleteUtils.deleteWithReferenceCheck(idsToDelete, repository, e -> e.id, ENTITY_LABEL, BulkDeleteUtils.LONG_ID));
	}

	private DTOSchulinterneFunktion getEntityById(final long id) {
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

	private SchulinterneFunktion mapWithReferenceFlag(final DTOSchulinterneFunktion entity, final Set<Long> referencedIds) {
		final var funktion = mapper.toApi(entity);
		funktion.referenziertInAnderenTabellen = referencedIds.contains(entity.id);
		return funktion;
	}

}
