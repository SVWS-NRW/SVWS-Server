package de.svws_nrw.service.schule.katalog.floskelgruppe;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import de.svws_nrw.asd.types.schule.Floskelgruppenart;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Floskelgruppe;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.floskelgruppe.FloskelgruppeMapper;
import de.svws_nrw.repo.schule.kataloge.floskelgruppe.FloskelgruppeRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service für die Verwaltung des Katalogs der Floskelgruppen.
 * <p>
 * Stellt das Lesen, Anlegen, Ändern und Löschen von Floskelgruppen bereit und führt die Validierungen durch.
 */
public final class FloskelgruppeService {

	private static final String ENTITY_LABEL = "Floskelgruppe";

	private static final String KUERZEL_EXISTS = "Das Kürzel %s ist bereits vorhanden.";

	private static final String BEZEICHNUNG_EXISTS = "Die Bezeichnung %s ist bereits vorhanden.";

	private static final String ID_NOT_FOUND = "Die Floskelgruppe mit der ID %d wurde nicht gefunden.";

	private static final String FLOSKELGRUPPENART_NOT_FOUND = "Es wurde keine Floskelgruppenart zur ID %d gefunden.";

	private final FloskelgruppeRepository repository;
	private final FloskelgruppeMapper mapper;

	/**
	 * Erstellt einen neuen FloskelgruppeService.
	 *
	 * @param repository das Repository für den Datenbankzugriff auf Floskelgruppen
	 * @param mapper     der Mapper zur Konvertierung zwischen Domain- und API-Modellen
	 */
	public FloskelgruppeService(final FloskelgruppeRepository repository, final FloskelgruppeMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	/**
	 * Gibt alle Floskelgruppen zurück, aufsteigend nach ID sortiert. Bei jeder Floskelgruppe wird
	 * angegeben, ob sie von Floskeln referenziert ist.
	 *
	 * @return eine Liste aller Floskelgruppen
	 */
	public List<Floskelgruppe> getAll() {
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
	 * Erstellt eine neue Floskelgruppe. Kürzel und Bezeichnung müssen (ohne Beachtung der Groß-/Kleinschreibung) eindeutig sein.
	 * Eine angegebene Floskelgruppenart muss existieren.
	 *
	 * @param dto die Daten der neuen Floskelgruppe
	 *
	 * @return die erstellte Floskelgruppe
	 */
	public Floskelgruppe create(final FloskelgruppeCreateRequest dto) {
		return TransactionSupport.transactional(() -> {
			validateKuerzelUnused(dto.kuerzel);
			validateBezeichnungUnused(dto.bezeichnung);
			validateFloskelgruppenartExists(dto.idFloskelgruppenart);
			final var created = repository.create(mapper.toDomain(dto));
			return mapper.toApi(created);
		});
	}

	/**
	 * Aktualisiert eine bestehende Floskelgruppe teilweise (PATCH). Nur die im Request gesetzten Felder werden geändert.
	 *
	 * @param id  die ID der zu aktualisierenden Floskelgruppe
	 * @param dto die zu ändernden Felder
	 *
	 * @return die aktualisierte Floskelgruppe
	 */
	public Floskelgruppe patch(final long id, final FloskelgruppePatchRequest dto) {
		return TransactionSupport.transactional(() -> {
			final var entity = repository.findById(id)
					.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND, ID_NOT_FOUND.formatted(id)));
			dto.kuerzel.ifPresent(kuerzel -> validateKuerzelUnusedByOthers(kuerzel, id));
			dto.bezeichnung.ifPresent(bezeichnung -> validateBezeichnungUnusedByOthers(bezeichnung, id));
			dto.idFloskelgruppenart.ifPresent(FloskelgruppeService::validateFloskelgruppenartExists);

			mapper.patch(dto, entity);

			final var referencedIds = repository.getReferencedIds(List.of(entity.id));
			return mapWithReferenceFlag(entity, referencedIds);
		});
	}

	/**
	 * Löscht mehrere Floskelgruppen anhand ihrer IDs. Nicht gefundene IDs werden als Fehler in der Antwort markiert.
	 * Es erfolgt keine Prüfung auf Referenzen durch Floskeln.
	 *
	 * @param idsToDelete die IDs der zu löschenden Floskelgruppen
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

	private static void validateFloskelgruppenartExists(final Long idFloskelgruppenart) {
		if ((idFloskelgruppenart != null) && (Floskelgruppenart.data().getEintragByID(idFloskelgruppenart) == null)) {
			throw new ApiOperationException(Response.Status.NOT_FOUND, FLOSKELGRUPPENART_NOT_FOUND.formatted(idFloskelgruppenart));
		}
	}

	private static ApiOperationException kuerzelExists(final String kuerzel) {
		return new ApiOperationException(Response.Status.BAD_REQUEST, KUERZEL_EXISTS.formatted(kuerzel));
	}

	private static ApiOperationException bezeichnungExists(final String bezeichnung) {
		return new ApiOperationException(Response.Status.BAD_REQUEST, BEZEICHNUNG_EXISTS.formatted(bezeichnung));
	}

	private Floskelgruppe mapWithReferenceFlag(final DTOFloskelgruppen entity, final Set<Long> referencedIds) {
		final var floskelgruppe = mapper.toApi(entity);
		floskelgruppe.referenziertInAnderenTabellen = referencedIds.contains(entity.id);
		return floskelgruppe;
	}

}
