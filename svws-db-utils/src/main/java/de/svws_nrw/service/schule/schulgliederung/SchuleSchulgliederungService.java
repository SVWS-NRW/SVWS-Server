package de.svws_nrw.service.schule.schulgliederung;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import de.svws_nrw.asd.data.schule.SchuleSchulgliederung;
import de.svws_nrw.asd.data.schule.SchulgliederungKatalogEintrag;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchulformen;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schule.schulgliederung.SchuleSchulgliederungRepository;
import de.svws_nrw.service.schule.EigeneSchuleService;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;

/**
 * Service-Klasse für die an der Schule vorhandenen Schulgliederungen (Tabelle EigeneSchule_Schulformen).
 * Die Schulgliederung wird in der Datenbank über ihr Kürzel gespeichert und über die API mit der ID des
 * Historieneintrags im Core-Type Schulgliederung übertragen, der für das Schuljahr der Schule gilt.
 */
public final class SchuleSchulgliederungService {

	private final SchuleSchulgliederungRepository repository;
	private final EigeneSchuleService eigeneSchuleService;

	/**
	 * Erstellt einen neuen Service für die Schulgliederungen der Schule.
	 *
	 * @param repository            das Repository für die Schulgliederungen der Schule
	 * @param eigeneSchuleService   der Service für den Zugriff auf Schulform und Schuljahr der Schule
	 */
	public SchuleSchulgliederungService(final SchuleSchulgliederungRepository repository, final EigeneSchuleService eigeneSchuleService) {
		this.repository = repository;
		this.eigeneSchuleService = eigeneSchuleService;
	}

	/**
	 * Gibt den Historieneintrag der Schulgliederung für das angegebene Schuljahr zurück. Ist die Schulgliederung
	 * in dem Schuljahr nicht mehr gültig, so wird der letzte gültige Historieneintrag zurückgegeben, ist sie noch
	 * nicht gültig, der früheste.
	 *
	 * @param schulgliederung   die Schulgliederung
	 * @param schuljahr         das Schuljahr
	 *
	 * @return der Historieneintrag
	 */
	public static SchulgliederungKatalogEintrag getKatalogEintrag(final Schulgliederung schulgliederung, final int schuljahr) {
		final SchulgliederungKatalogEintrag eintrag = schulgliederung.daten(schuljahr);
		if (eintrag != null) {
			return eintrag;
		}
		final List<SchulgliederungKatalogEintrag> historie = schulgliederung.historie();
		SchulgliederungKatalogEintrag letzter = null;
		for (final SchulgliederungKatalogEintrag e : historie) {
			if ((e.gueltigBis != null) && (e.gueltigBis < schuljahr)) {
				letzter = e;
			}
		}
		return (letzter == null) ? historie.getFirst() : letzter;
	}

	/**
	 * Überträgt die Daten aus dem Historieneintrag der Schulgliederung auf den Datenbank-Eintrag, d.h. das Kürzel,
	 * das Statistikkürzel aus Schulform und Schulgliederung, die Bezeichnung und den BK-Index.
	 *
	 * @param dto                der Datenbank-Eintrag
	 * @param kuerzelSchulform   das Kürzel der Schulform der Schule
	 * @param eintrag            der Historieneintrag der Schulgliederung
	 */
	public static void setDatenAusKatalogEintrag(final DTOSchulformen dto, final String kuerzelSchulform, final SchulgliederungKatalogEintrag eintrag) {
		dto.SGL = eintrag.kuerzel;
		dto.SF_SGL = kuerzelSchulform + eintrag.kuerzel;
		dto.Schulform = eintrag.text;
		dto.BKIndex = eintrag.bkIndex;
		final String schulform2 = eintrag.kuerzel + ": " + eintrag.text;
		dto.Schulform2 = (schulform2.length() > 100) ? schulform2.substring(0, 100) : schulform2;
	}

	/**
	 * Gibt alle Schulgliederungen der Schule zurück, wobei die Historieneinträge für das angegebene Schuljahr bestimmt werden.
	 * Die Schulgliederungen werden mit den Stammdaten der Schule übertragen.
	 *
	 * @param repository   das Repository für die Schulgliederungen der Schule
	 * @param schuljahr    das Schuljahr der Schule
	 *
	 * @return die Liste der Schulgliederungen
	 */
	public static List<SchuleSchulgliederung> getAll(final SchuleSchulgliederungRepository repository, final int schuljahr) {
		final List<DTOSchulformen> entities = repository.getAll();
		final Set<Long> referencedIds = repository.getReferencedIds(entities.stream().map(e -> e.ID).toList());
		return entities.stream()
				.map(e -> toApi(e, schuljahr, referencedIds))
				.toList();
	}

	/**
	 * Fügt der Schule eine Schulgliederung hinzu. Die Schulgliederung muss im Schuljahr der Schule für deren Schulform
	 * gültig und an der Schule noch nicht vorhanden sein.
	 *
	 * @param request   der Request mit den Daten der Schulgliederung
	 *
	 * @return die neu angelegte Schulgliederung
	 *
	 * @throws ApiOperationException mit {@code 400 BAD_REQUEST}, wenn die Schulgliederung nicht zulässig oder bereits vorhanden ist
	 */
	public SchuleSchulgliederung create(final SchuleSchulgliederungCreateRequest request) {
		return TransactionSupport.transactional(() -> {
			final Schulform schulform = eigeneSchuleService.getSchulform();
			final int schuljahr = eigeneSchuleService.getSchuljahr();
			final SchulgliederungKatalogEintrag eintrag = getGueltigenKatalogEintrag(request.idSchulgliederung, schulform, schuljahr);
			if (repository.existsByKuerzel(eintrag.kuerzel)) {
				throw new ApiOperationException(Response.Status.BAD_REQUEST,
						"Die Schulgliederung %s ist an der Schule bereits vorhanden.".formatted(eintrag.kuerzel));
			}
			validateDoppelqualifikation(request.istDoppelqualifikation, schulform);
			final DTOSchulformen dto = new DTOSchulformen(repository.getNextID());
			setDatenAusKatalogEintrag(dto, schulform.daten(schuljahr).kuerzel, eintrag);
			dto.DoppelQualifikation = request.istDoppelqualifikation;
			dto.Sortierung = request.sortierung;
			dto.Sichtbar = request.istSichtbar;
			final DTOSchulformen created = repository.create(dto);
			return toApi(created, schuljahr, repository.getReferencedIds(List.of(created.ID)));
		});
	}

	/**
	 * Ändert die Doppelqualifikation, die Sortierung und die Sichtbarkeit einer Schulgliederung der Schule.
	 * Nicht gesetzte Felder bleiben unverändert.
	 *
	 * @param id        die ID der Schulgliederung
	 * @param request   der Request mit den zu ändernden Feldern
	 *
	 * @return die geänderte Schulgliederung
	 *
	 * @throws ApiOperationException mit {@code 404 NOT_FOUND}, wenn die Schulgliederung nicht existiert, und mit
	 *     {@code 400 BAD_REQUEST}, wenn die Doppelqualifikation bei der Schulform nicht zulässig ist
	 */
	public SchuleSchulgliederung patch(final long id, final SchuleSchulgliederungPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			final DTOSchulformen entity = repository.findById(id)
					.orElseThrow(() -> new ApiOperationException(Response.Status.NOT_FOUND,
							"Eine Schulgliederung mit der ID %d existiert nicht.".formatted(id)));
			final Schulform schulform = eigeneSchuleService.getSchulform();
			request.istDoppelqualifikation.ifPresent(wert -> {
				validateDoppelqualifikation(wert, schulform);
				entity.DoppelQualifikation = wert;
			});
			request.sortierung.ifPresent(wert -> entity.Sortierung = wert);
			request.istSichtbar.ifPresent(wert -> entity.Sichtbar = wert);
			return toApi(entity, eigeneSchuleService.getSchuljahr(), repository.getReferencedIds(List.of(entity.ID)));
		});
	}

	/**
	 * Löscht die Schulgliederungen mit den angegebenen IDs. Schulgliederungen, die in anderen Tabellen verwendet werden,
	 * und nicht gefundene werden nicht gelöscht, sondern mit einer Meldung in der Antwort markiert. Würde dabei die letzte
	 * Schulgliederung der Schule gelöscht, so wird das Löschen insgesamt mit {@code 400 BAD_REQUEST} abgelehnt.
	 *
	 * @param idsToDelete   die IDs der zu löschenden Schulgliederungen
	 *
	 * @return die Liste der Antworten, je eine pro eindeutiger ID, aufsteigend nach ID sortiert
	 */
	public List<LongIdOperationResponse> deleteMultiple(final List<Long> idsToDelete) {
		if (idsToDelete == null) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, "Für das Löschen müssen IDs angegeben werden. Null ist nicht zulässig.");
		}
		if (idsToDelete.isEmpty()) {
			return Collections.emptyList();
		}
		final List<Long> uniqueIds = idsToDelete.stream().distinct().toList();
		return TransactionSupport.transactional(() -> {
			final Set<Long> verbleibend = new HashSet<>(repository.getAll().stream().map(e -> e.ID).toList());
			final Set<Long> referencedIds = repository.getReferencedIds(uniqueIds);
			uniqueIds.stream()
					.filter(id -> !referencedIds.contains(id))
					.forEach(verbleibend::remove);
			if (verbleibend.isEmpty()) {
				throw new ApiOperationException(Response.Status.BAD_REQUEST, "Die letzte Schulgliederung der Schule kann nicht gelöscht werden.");
			}
			return BulkDeleteUtils.deleteWithReferenceCheck(uniqueIds, repository, e -> e.ID, "Schulgliederung", BulkDeleteUtils.LONG_ID);
		});
	}

	private static SchulgliederungKatalogEintrag getGueltigenKatalogEintrag(final Long id, final Schulform schulform, final int schuljahr) {
		final Schulgliederung schulgliederung = Schulgliederung.data().getWertByIDOrNull(id);
		if ((schulgliederung == null) || !Schulgliederung.data().isGueltig(id, schuljahr)
				|| !Schulgliederung.getBySchuljahrAndSchulform(schuljahr, schulform).contains(schulgliederung)) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST,
					"Die ID %d ist für eine Schulgliederung der Schulform %s im Schuljahr %d nicht zulässig.".formatted(id, schulform.name(), schuljahr));
		}
		return schulgliederung.daten(schuljahr);
	}

	private static void validateDoppelqualifikation(final boolean istDoppelqualifikation, final Schulform schulform) {
		if (istDoppelqualifikation && (schulform != Schulform.BK) && (schulform != Schulform.SB)) {
			throw new ApiOperationException(Response.Status.BAD_REQUEST, "Eine Doppelqualifikation ist nur bei den Schulformen BK und SB zulässig.");
		}
	}

	private static SchuleSchulgliederung toApi(final DTOSchulformen entity, final int schuljahr, final Set<Long> referencedIds) {
		final var result = new SchuleSchulgliederung();
		result.id = entity.ID;
		final Schulgliederung schulgliederung = (entity.SGL == null) ? null : Schulgliederung.data().getWertByKuerzel(entity.SGL);
		result.idSchulgliederung = (schulgliederung == null) ? -1 : getKatalogEintrag(schulgliederung, schuljahr).id;
		result.istDoppelqualifikation = Boolean.TRUE.equals(entity.DoppelQualifikation);
		result.sortierung = Objects.requireNonNullElse(entity.Sortierung, 32000);
		result.istSichtbar = !Boolean.FALSE.equals(entity.Sichtbar);
		result.referenziertInAnderenTabellen = referencedIds.contains(entity.ID);
		return result;
	}

}
