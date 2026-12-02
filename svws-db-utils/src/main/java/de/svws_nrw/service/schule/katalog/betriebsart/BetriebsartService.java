package de.svws_nrw.service.schule.katalog.betriebsart;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Betriebsart;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.katalog.DTOBetriebsart;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.betriebsart.BetriebsartMapper;
import de.svws_nrw.repo.schule.kataloge.betriebsart.BetriebsartRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service für die Verwaltung von Betriebsarten
 * <p>
 * Stellt CRUD-Operationen für Betriebsarten bereit und führt Validierungen durch
 */
public final class BetriebsartService {

	private static final String BEZEICHNUNG_EXISTS = "Die Bezeichnung %s ist bereits vorhanden.";

	private static final String ID_NOT_FOUND = "Es wurde keine Betriebsart mit der ID %d gefunden.";

	private final BetriebsartRepository repository;
	private final BetriebsartMapper mapper;

	/**
	 * Erstellt einen neuen BetriebsartService
	 *
	 * @param repository das Repository für den Datenbankzugriff auf Betriebsarten
	 * @param mapper     der Mapper zur Konvertierung zwischen Domain- und API-Modellen
	 */
	public BetriebsartService(final BetriebsartRepository repository, final BetriebsartMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Betriebsarten zurück, aufsteigend nach ID sortiert. Bei jeder Betriebsart wird
	 * angegeben, ob sie von Betrieben referenziert ist.
	 *
	 * @return eine Liste aller Betriebsarten
	 */
	public List<Betriebsart> getAll() {
		final var entities = repository.getAll();
		final var ids = entities.stream()
				.map(e -> e.id)
				.toList();
		final var referencedIds = repository.getReferencedIds(ids);
		return entities.stream()
				.map(e -> mapWithReferenceFlag(e, referencedIds))
				.sorted(Comparator.comparingLong(b -> b.id))
				.toList();
	}

	/**
	 * Erstellt eine neue Betriebsart. Die Bezeichnung muss (ohne Beachtung der Groß-/Kleinschreibung) eindeutig sein.
	 *
	 * @param dto die Daten der neuen Betriebsart
	 *
	 * @return die erstellte Betriebsart
	 *
	 * @throws ApiOperationException mit {@code 400 BAD_REQUEST}, wenn die Bezeichnung bereits vergeben ist
	 */
	public Betriebsart create(final BetriebsartCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateBezeichnungUnused(dto.bezeichnung);
			final var created = repository.create(mapper.toDomain(dto));
			return mapper.toApi(created);
		});
	}

	/**
	 * Aktualisiert eine bestehende Betriebsart teilweise (PATCH). Nur die im Request gesetzten Felder werden geändert.
	 *
	 * @param id    die ID der zu aktualisierenden Betriebsart
	 * @param dto    die zu ändernden Felder
	 *
	 * @return die aktualisierte Betriebsart
	 *
	 * @throws ApiOperationException mit {@code 404 NOT_FOUND}, wenn keine Betriebsart zu der ID existiert, und mit
	 *                               {@code 400 BAD_REQUEST}, wenn die Bezeichnung bereits bei einer anderen Betriebsart vergeben ist
	 */
	public Betriebsart patch(final long id, final BetriebsartPatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var entity = repository.findById(id)
					.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, ID_NOT_FOUND.formatted(id)));
			dto.bezeichnung.ifPresent(bezeichnung -> validateBezeichnungUnusedByOthers(bezeichnung, id));
			mapper.patch(dto, entity);
			return mapper.toApi(entity);
		});
	}

	/**
	 * Löscht mehrere Betriebsarten anhand ihrer IDs. Nicht gefundene IDs werden als Fehler in der Antwort markiert.
	 * Referenzierte Betriebsarten werden nicht gelöscht, sondern mit einer Fehlermeldung markiert
	 *
	 * @param idsToDelete die IDs der zu löschenden Betriebsarten
	 *
	 * @return eine Liste mit dem Ergebnis je ID, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() ->
				BulkDeleteUtils.deleteWithReferenceCheck(
						idsToDelete,
						repository,
						e -> e.id,
						"Betriebsart",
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

	private Betriebsart mapWithReferenceFlag(final DTOBetriebsart entity, final Set<Long> referencedIds) {
		final var betriebsart = mapper.toApi(entity);
		betriebsart.referenziertInAnderenTabellen = referencedIds.contains(entity.id);
		return betriebsart;
	}

}
