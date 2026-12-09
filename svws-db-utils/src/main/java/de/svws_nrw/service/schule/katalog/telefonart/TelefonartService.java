package de.svws_nrw.service.schule.katalog.telefonart;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Telefonart;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.telefonart.TelefonartMapper;
import de.svws_nrw.repo.schule.kataloge.telefonart.TelefonartRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service für den Katalog der Telefonarten.
 */
public final class TelefonartService {

	private static final String ENTITY_LABEL = "Telefonart";

	private static final String BEZEICHNUNG_EXISTS = "Die Bezeichnung %s ist bereits vorhanden.";

	private static final String ID_NOT_FOUND = "Die Telefonart mit der ID %d wurde nicht gefunden.";

	private final TelefonartRepository repository;
	private final TelefonartMapper mapper;

	/**
	 * Erstellt einen neuen TelefonartService.
	 *
	 * @param repository das Repository für den Datenbankzugriff auf Telefonarten
	 * @param mapper     der Mapper zur Konvertierung zwischen Domain- und API-Modellen
	 */
	public TelefonartService(final TelefonartRepository repository, final TelefonartMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Telefonarten zurück, aufsteigend nach ID sortiert. Bei jeder Telefonart wird angegeben, ob sie referenziert ist.
	 *
	 * @return die Liste aller Telefonarten
	 */
	public List<Telefonart> getAll() {
		final var entities = repository.getAll();
		final var ids = entities.stream()
				.map(e -> e.id)
				.toList();
		final var referencedIds = repository.getReferencedIds(ids);

		return entities.stream()
				.map(e -> mapWithReferenceFlag(e, referencedIds))
				.sorted(Comparator.comparingLong(t -> t.id))
				.toList();
	}

	/**
	 * Erstellt eine neue Telefonart. Die Bezeichnung muss (ohne Beachtung der Groß-/Kleinschreibung) eindeutig sein.
	 *
	 * @param dto die Daten der neuen Telefonart
	 *
	 * @return die erstellte Telefonart
	 */
	public Telefonart create(final TelefonartCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateBezeichnungUnused(dto.bezeichnung);
			return mapper.toApi(repository.create(mapper.toDomain(dto)));
		});
	}

	/**
	 * Aktualisiert eine Telefonart teilweise. Nur die im Request gesetzten Felder werden geändert.
	 *
	 * @param id  die ID der Telefonart
	 * @param dto die zu ändernden Felder
	 *
	 * @return die aktualisierte Telefonart
	 */
	public Telefonart patch(final long id, final TelefonartPatchRequest dto) {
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
	 * Löscht mehrere Telefonarten anhand ihrer IDs. Nicht gefundene IDs werden als Fehler in der Antwort markiert.
	 * Eine Referenzprüfung findet nicht statt.
	 *
	 * @param idsToDelete die IDs der zu löschenden Telefonarten
	 *
	 * @return eine Liste mit dem Ergebnis je ID, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() ->
				BulkDeleteUtils.delete(idsToDelete, repository, e -> e.id, ENTITY_LABEL, BulkDeleteUtils.LONG_ID));
	}

	private DTOTelefonArt getEntityById(final long id) {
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

	private Telefonart mapWithReferenceFlag(final DTOTelefonArt entity, final Set<Long> referencedIds) {
		final var telefonart = mapper.toApi(entity);
		telefonart.referenziertInAnderenTabellen = referencedIds.contains(entity.id);
		return telefonart;
	}

}
