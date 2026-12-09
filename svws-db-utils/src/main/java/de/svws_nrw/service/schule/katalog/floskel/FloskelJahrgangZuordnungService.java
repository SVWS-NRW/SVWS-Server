package de.svws_nrw.service.schule.katalog.floskel;

import java.util.List;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.FloskelJahrgangZuordnung;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.floskel.FloskelJahrgangZuordnungMapper;
import de.svws_nrw.repo.schule.kataloge.floskel.FloskelJahrgangRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service für die Jahrgangszuordnungen von Floskeln.
 */
public final class FloskelJahrgangZuordnungService {

	private static final String ENTITY_LABEL = "Floskel-Jahrgangs-Zuordnung";

	private static final String COMBINATION_EXISTS = "Die Kombination aus idFloskel %d und idJahrgang %d ist bereits vorhanden.";

	private static final String JAHRGANG_NOT_FOUND = "Es wurde kein Jahrgang mit der id %d gefunden.";

	private final FloskelJahrgangRepository repository;
	private final JahrgangRepository jahrgangRepository;
	private final FloskelJahrgangZuordnungMapper mapper;

	/**
	 * Erstellt einen neuen FloskelJahrgangZuordnungService.
	 *
	 * @param repository         das Repository für die Jahrgangszuordnungen
	 * @param jahrgangRepository das Repository für die Jahrgänge
	 * @param mapper             der Mapper zur Konvertierung zwischen Domain- und API-Modellen
	 */
	public FloskelJahrgangZuordnungService(final FloskelJahrgangRepository repository, final JahrgangRepository jahrgangRepository,
			final FloskelJahrgangZuordnungMapper mapper) {
		this.repository = repository;
		this.jahrgangRepository = jahrgangRepository;
		this.mapper = mapper;
	}

	/**
	 * Gibt die Jahrgangszuordnungen der Floskel mit der angegebenen ID zurück.
	 *
	 * @param idFloskel die ID der Floskel
	 *
	 * @return die Jahrgangszuordnungen, leer wenn keine vorhanden sind
	 */
	public List<FloskelJahrgangZuordnung> getListByIdFloskel(final long idFloskel) {
		return repository.getListByIdFloskel(idFloskel).stream()
				.map(mapper::toApi)
				.toList();
	}

	/**
	 * Erstellt eine neue Jahrgangszuordnung. Die Kombination aus Floskel und Jahrgang muss eindeutig sein
	 * und der Jahrgang muss existieren.
	 *
	 * @param dto die Daten der neuen Zuordnung
	 *
	 * @return die erstellte Zuordnung
	 */
	public FloskelJahrgangZuordnung create(final FloskelJahrgangZuordnungCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateCombinationUnused(dto.idFloskel, dto.idJahrgang);
			validateJahrgangExists(dto.idJahrgang);
			final var created = repository.create(mapper.toDomain(dto));
			repository.flush();
			return mapper.toApi(created);
		});
	}

	/**
	 * Löscht mehrere Jahrgangszuordnungen anhand ihrer IDs. Nicht gefundene IDs werden als Fehler in der Antwort markiert.
	 *
	 * @param idsToDelete die IDs der zu löschenden Zuordnungen
	 *
	 * @return eine Liste mit dem Ergebnis je ID, sortiert nach ID
	 */
	public List<LongIdOperationResponse> delete(final List<Long> idsToDelete) {
		return TransactionSupport.transactional(() -> {
			final var responses = BulkDeleteUtils.delete(idsToDelete, repository, e -> e.id, ENTITY_LABEL, BulkDeleteUtils.LONG_ID);
			repository.flush();
			return responses;
		});
	}

	private void validateCombinationUnused(final long idFloskel, final long idJahrgang) {
		if (combinationExists(idFloskel, idJahrgang)) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, COMBINATION_EXISTS.formatted(idFloskel, idJahrgang));
		}
	}

	private boolean combinationExists(final long idFloskel, final long idJahrgang) {
		return repository.getListByIdFloskel(idFloskel).stream()
				.anyMatch(e -> e.idJahrgang == idJahrgang);
	}

	private void validateJahrgangExists(final long idJahrgang) {
		if (!jahrgangRepository.existsById(idJahrgang)) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, JAHRGANG_NOT_FOUND.formatted(idJahrgang));
		}
	}

}
