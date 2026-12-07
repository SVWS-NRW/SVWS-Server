package de.svws_nrw.service.schule.katalog.vermerkart;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.VermerkartEintrag;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.katalog.DTOVermerkArt;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.vermerkart.VermerkartMapper;
import de.svws_nrw.repo.schule.kataloge.vermerkart.VermerkartRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service für die Verwaltung des Katalogs der Vermerkarten.
 * <p>
 * Stellt das Lesen, Anlegen, Ändern und Löschen von Vermerkarten bereit und führt die Validierungen durch.
 */
public final class VermerkartService {

	private static final String ENTITY_LABEL = "Vermerkart";

	private static final String BEZEICHNUNG_EXISTS = "Die Bezeichnung %s ist bereits vorhanden.";

	private static final String ID_NOT_FOUND = "Die Vermerkart mit der ID %d wurde nicht gefunden.";

	private final VermerkartRepository repository;
	private final VermerkartMapper mapper;

	/**
	 * Erstellt einen neuen VermerkartService.
	 *
	 * @param repository das Repository für den Datenbankzugriff auf Vermerkarten
	 * @param mapper     der Mapper zur Konvertierung zwischen Domain- und API-Modellen
	 */
	public VermerkartService(final VermerkartRepository repository, final VermerkartMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Vermerkarten zurück, aufsteigend nach ID sortiert. Bei jeder Vermerkart wird
	 * angegeben, ob sie von Schülervermerken referenziert ist.
	 *
	 * @return eine Liste aller Vermerkarten
	 */
	public List<VermerkartEintrag> getAll() {
		final var entities = repository.getAll();
		final var ids = entities.stream()
				.map(e -> e.id)
				.toList();
		final var referencedIds = repository.getReferencedIds(ids);
		return entities.stream()
				.map(e -> mapWithReferenceFlag(e, referencedIds))
				.sorted(Comparator.comparingLong(v -> v.id))
				.toList();
	}

	/**
	 * Erstellt eine neue Vermerkart. Die Bezeichnung muss (ohne Beachtung der Groß-/Kleinschreibung) eindeutig sein.
	 *
	 * @param dto die Daten der neuen Vermerkart
	 *
	 * @return die erstellte Vermerkart
	 */
	public VermerkartEintrag create(final VermerkartCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateBezeichnungUnused(dto.bezeichnung);
			final var created = repository.create(mapper.toDomain(dto));
			return mapper.toApi(created);
		});
	}

	/**
	 * Aktualisiert eine bestehende Vermerkart teilweise (PATCH). Nur die im Request gesetzten Felder werden geändert.
	 *
	 * @param id  die ID der zu aktualisierenden Vermerkart
	 * @param dto die zu ändernden Felder
	 *
	 * @return die aktualisierte Vermerkart
	 */
	public VermerkartEintrag patch(final long id, final VermerkartPatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var entity = repository.findById(id)
					.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, ID_NOT_FOUND.formatted(id)));
			dto.bezeichnung.ifPresent(bezeichnung -> validateBezeichnungUnusedByOthers(bezeichnung, id));
			mapper.patch(dto, entity);
			return mapper.toApi(entity);
		});
	}

	/**
	 * Löscht mehrere Vermerkarten anhand ihrer IDs. Nicht gefundene IDs werden als Fehler in der Antwort markiert.
	 * Von Schülervermerken referenzierte Vermerkarten werden nicht gelöscht, sondern mit einer Fehlermeldung markiert.
	 *
	 * @param idsToDelete die IDs der zu löschenden Vermerkarten
	 *
	 * @return eine Liste mit dem Ergebnis je ID, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() ->
				BulkDeleteUtils.deleteWithReferenceCheck(
						idsToDelete,
						repository,
						e -> e.id,
						ENTITY_LABEL,
						BulkDeleteUtils.LONG_ID
				));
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

	private VermerkartEintrag mapWithReferenceFlag(final DTOVermerkArt entity, final Set<Long> referencedIds) {
		final var vermerkart = mapper.toApi(entity);
		vermerkart.referenziertInAnderenTabellen = referencedIds.contains(entity.id);
		return vermerkart;
	}

}
