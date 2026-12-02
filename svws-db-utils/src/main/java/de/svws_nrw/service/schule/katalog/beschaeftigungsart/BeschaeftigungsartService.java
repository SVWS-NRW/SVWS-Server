package de.svws_nrw.service.schule.katalog.beschaeftigungsart;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Beschaeftigungsart;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOBeschaeftigungsart;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.beschaeftigungsart.BeschaeftigungsartMapper;
import de.svws_nrw.repo.schule.kataloge.beschaeftigungsart.BeschaeftigungsartRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service-Klasse für die Verwaltung von Beschäftigungsarten.
 * <p>
 * Stellt CRUD-Operationen für Beschäftigungsarten bereit und führt Validierungen durch.
 */
public class BeschaeftigungsartService {

	private static final String BEZEICHNUNG_EXISTS = "Die Bezeichnung %s ist bereits vorhanden.";

	private static final String ID_NOT_FOUND = "Es wurde keine Beschäftigungsart mit der ID %d gefunden.";

	private final BeschaeftigungsartRepository repository;
	private final BeschaeftigungsartMapper mapper;

	/**
	 * Erstellt einen neuen BeschäftigungsartService
	 *
	 * @param repository    das Repository für den Datenbankzugriff auf Beschäftigungsarten
	 * @param mapper        der Mapper zu Konvertierung zwischen Domain- und API-Modellen
	 */
	public BeschaeftigungsartService(final BeschaeftigungsartRepository repository, final BeschaeftigungsartMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Beschäftigungsarten zurück, aufsteigend nach ID sortiert. Bei jeder Beschäftigungsart wird
	 * angegeben, ob sie von Schülerbetrieben referenziert wird.
	 *
	 * @return eine Liste aller Beschäftigungsarten
	 */
	public List<Beschaeftigungsart> getAll() {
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
	 * Erstellt eine neue Beschaeftigungsart. Die Bezeichnung muss (ohne Beachtung der Groß-/Kleinschreibung) eindeutig sein.
	 *
	 * @param dto die Daten der neuen Beschäftigungsart
	 *
	 * @return die erstellte Beschäftigungsart
	 *
	 * @throws ApiOperationException mit {@code 400 BAD_REQUEST}, wenn die Bezeichnung bereits vergeben ist
	 */
	public Beschaeftigungsart create(final BeschaeftigungsartCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateUniqueBezeichnung(dto.bezeichnung, null);
			final var created = repository.create(mapper.toDomain(dto));
			return mapper.toApi(created);
		});
	}

	/**
	 * Aktualisiert eine bestehende Beschäftigungsart teilweise (PATCH). Nur die im Request gesetzten Felder werden geändert.
	 *
	 * @param id  die ID der zu aktualisierenden Beschäftigungsart
	 * @param dto die zu ändernden Felder
	 *
	 * @return die aktualisierte Beschäftigungsart
	 *
	 * @throws ApiOperationException mit {@code 404 NOT_FOUND}, wenn keine Beschäftigungsart zu der ID existiert, und mit
	 *                                  {@code 400 BAD_REQUEST}, wenn die Bezeichnung bereits bei einer anderen Beschäftigungsart vergeben ist.
	 */
	public Beschaeftigungsart patch(final long id, final BeschaeftigungsartPatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var entity = repository.findById(id)
					.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, ID_NOT_FOUND.formatted(id)));
			dto.bezeichnung.ifPresent(bezeichnung -> validateUniqueBezeichnung(bezeichnung, id));
			mapper.patch(dto, entity);
			return mapper.toApi(entity);
		});
	}

	/**
	 * Löscht mehrere Beschäftigungsarten anhand ihrer IDs. Nicht gefundene IDs werden als Fehler in der Antwort markiert.
	 * Referenzierte Beschäftigungsarten werden nicht gelöscht, sondern mit einer Fehlermeldung markiert.
	 *
	 * @param idsToDelete die IDs der zu löschenden Beschäftigungsarten
	 *
	 * @return eine Liste mit dem Ergebnis je ID, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() ->
				BulkDeleteUtils.deleteWithReferenceCheck(
						idsToDelete,
						repository,
						e -> e.id,
						"Beschäftigungsart",
						BulkDeleteUtils.LONG_ID
				)
		);
	}

	private void validateUniqueBezeichnung(final String bezeichnung, final Long idToExclude) {
		final boolean bereitsVergeben = (idToExclude == null)
				? repository.bezeichnungIsAlreadyUsedCreate(bezeichnung)
				: repository.bezeichnungIsAlreadyUsedPatch(bezeichnung, idToExclude);
		if (bereitsVergeben) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, BEZEICHNUNG_EXISTS.formatted(bezeichnung));
		}
	}

	private Beschaeftigungsart mapWithReferenceFlag(final DTOBeschaeftigungsart entity, final Set<Long> referencedIds) {
		final var beschaeftigungsart = mapper.toApi(entity);
		beschaeftigungsart.referenziertInAnderenTabellen = referencedIds.contains(entity.id);
		return beschaeftigungsart;
	}

}
