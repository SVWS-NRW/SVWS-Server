package de.svws_nrw.service.schueler.sprachpruefung;

import static de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeValidator.validateJahrgang;
import static de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeValidator.validateReferenzniveau;
import static de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungValidator.validateAnspruchsniveau;
import static de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungValidator.validateNote;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import de.svws_nrw.asd.data.schueler.Sprachpruefung;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachpruefungen;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.sprachpruefung.SchuelerSprachpruefungMapper;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.sprachpruefung.SchuelerSprachpruefungRepository;
import de.svws_nrw.service.schueler.SchuelerKlassenKompetenzService;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ein Service für die Sprachprüfungen der Schüler. Eine Sprachprüfung wird über ihre ID adressiert und muss beim Lesen und
 * Ändern zu dem angegebenen Schüler gehören. Beim Anlegen und Ändern werden Jahrgang, Anspruchsniveau, Referenzniveau und Note
 * gegen die Kataloge des Schuljahres aus dem aktuellen Schuljahresabschnitt des Schülers geprüft, die Sprache nicht.
 * Beim Lesen werden die Werte unverändert durchgereicht.
 */
public final class SchuelerSprachpruefungService {

	private static final String SCHUELER_NOT_FOUND = "Es wurde kein Schüler mit der ID %d gefunden.";

	private static final String PRUEFUNG_NOT_FOUND = "Keine Sprachprüfung mit der ID %d für den Schüler mit der ID %d gefunden.";

	private static final String ENTITY_LABEL = "Sprachprüfung";

	private final SchuelerSprachpruefungRepository repository;
	private final SchuelerRepository schuelerRepository;
	private final SchuljahresabschnittService schuljahresabschnittService;
	private final SchuelerKlassenKompetenzService klassenKompetenzService;
	private final SchuelerSprachpruefungMapper mapper;

	/**
	 * Erstellt einen neuen Service für die Sprachprüfungen der Schüler.
	 *
	 * @param repository                    das Repository für die Sprachprüfungen der Schüler
	 * @param schuelerRepository            das Repository für die Schüler
	 * @param schuljahresabschnittService   der Service für die Schuljahresabschnitte
	 * @param klassenKompetenzService       der Service für die Prüfung der Kompetenz über die Klasse des Schülers
	 * @param mapper                        der Mapper zwischen Datenbank-DTO und Core-DTO
	 */
	public SchuelerSprachpruefungService(
			final SchuelerSprachpruefungRepository repository,
			final SchuelerRepository schuelerRepository,
			final SchuljahresabschnittService schuljahresabschnittService,
			final SchuelerKlassenKompetenzService klassenKompetenzService,
			final SchuelerSprachpruefungMapper mapper) {
		this.repository = repository;
		this.schuelerRepository = schuelerRepository;
		this.schuljahresabschnittService = schuljahresabschnittService;
		this.klassenKompetenzService = klassenKompetenzService;
		this.mapper = mapper;
	}

	/**
	 * Bestimmt die Sprachprüfungen mehrerer Schüler. Schüler ohne Sprachprüfungen sind in der Map nicht enthalten.
	 *
	 * @param idsSchueler   die IDs der Schüler, für welche die Sprachprüfungen bestimmt werden sollen
	 *
	 * @return eine Map mit den Sprachprüfungen der Schüler zugeordnet zu deren IDs
	 */
	public Map<Long, List<Sprachpruefung>> getMapSprachpruefungen(final Collection<Long> idsSchueler) {
		return repository.getMapBySchuelerIds(idsSchueler).entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, e -> toApi(e.getValue())));
	}

	/**
	 * Bestimmt die Sprachprüfungen des Schülers mit der übergebenen ID.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Sprachprüfungen des Schülers, leer wenn keine vorhanden sind
	 */
	public List<Sprachpruefung> getListByIdSchueler(final long idSchueler) {
		loadSchueler(idSchueler);
		return toApi(repository.getListBySchuelerId(idSchueler));
	}

	/**
	 * Bestimmt die Sprachprüfung mit der übergebenen ID, die zu dem Schüler gehören muss.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param id           die ID der Sprachprüfung
	 *
	 * @return die Sprachprüfung
	 */
	public Sprachpruefung getById(final long idSchueler, final long id) {
		loadSchueler(idSchueler);
		return mapper.toApi(loadEntity(idSchueler, id));
	}

	/**
	 * Legt eine Sprachprüfung für einen Schüler an. Die Werte werden gegen die Kataloge des Schuljahres geprüft.
	 * Die Operation läuft in einer Transaktion.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die Daten der neuen Sprachprüfung
	 *
	 * @return die angelegte Sprachprüfung
	 */
	public Sprachpruefung create(final long idSchueler, final SchuelerSprachpruefungCreateRequest request) {
		return TransactionSupport.transactional(() -> {
			final var schueler = loadSchueler(idSchueler);
			validateKompetenzAendern(idSchueler);
			validateCreate(request, loadSchuljahr(schueler));
			return mapper.toApi(repository.create(createEntity(idSchueler, request)));
		});
	}

	/**
	 * Ändert die Sprachprüfung eines Schülers teilweise (PATCH). Nur die im Request gesetzten Felder werden gegen die Kataloge
	 * des Schuljahres geprüft und übernommen. Die Operation läuft in einer Transaktion.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param id           die ID der Sprachprüfung
	 * @param request      die zu ändernden Felder
	 *
	 * @return die aktualisierte Sprachprüfung
	 */
	public Sprachpruefung patch(final long idSchueler, final long id, final SchuelerSprachpruefungPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			final var schueler = loadSchueler(idSchueler);
			final var entity = loadEntity(idSchueler, id);
			validateKompetenzAendern(idSchueler);
			validatePatch(request, loadSchuljahr(schueler));
			mapper.patch(request, entity);
			return mapper.toApi(entity);
		});
	}

	/**
	 * Löscht mehrere Sprachprüfungen anhand ihrer IDs. Die Kompetenz wird für die Klassen der aktuellen Lernabschnitte aller
	 * betroffenen Schüler geprüft. Nicht gefundene Sprachprüfungen werden nicht gelöscht, sondern mit einer Fehlermeldung markiert.
	 * Die Operation läuft in einer Transaktion.
	 *
	 * @param idsToDelete   die IDs der zu löschenden Sprachprüfungen
	 *
	 * @return die Antworten mit dem Status jeder Löschoperation, aufsteigend nach ID sortiert
	 */
	public List<LongIdOperationResponse> deleteMultiple(final List<Long> idsToDelete) {
		BulkDeleteUtils.validateIds(idsToDelete);
		return TransactionSupport.transactional(() -> {
			validateKompetenzLoeschen(idsToDelete);
			return BulkDeleteUtils.delete(idsToDelete, repository, e -> e.ID, ENTITY_LABEL, BulkDeleteUtils.LONG_ID);
		});
	}

	private List<Sprachpruefung> toApi(final List<DTOSchuelerSprachpruefungen> entities) {
		return entities.stream()
				.map(mapper::toApi)
				.toList();
	}

	private DTOSchueler loadSchueler(final long idSchueler) {
		return schuelerRepository.findById(idSchueler)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, SCHUELER_NOT_FOUND.formatted(idSchueler)));
	}

	private DTOSchuelerSprachpruefungen loadEntity(final long idSchueler, final long id) {
		return repository.findById(id)
				.filter(pruefung -> pruefung.Schueler_ID == idSchueler)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, PRUEFUNG_NOT_FOUND.formatted(id, idSchueler)));
	}

	private int loadSchuljahr(final DTOSchueler schueler) {
		return schuljahresabschnittService.getById(schueler.Schuljahresabschnitts_ID).schuljahr;
	}

	private void validateKompetenzAendern(final long idSchueler) {
		klassenKompetenzService.validateKompetenzLeistungsdatenAendern(idSchueler);
	}

	private void validateKompetenzLoeschen(final List<Long> idsToDelete) {
		final var idsSchueler = repository.findListByIds(idsToDelete).stream()
				.map(pruefung -> pruefung.Schueler_ID)
				.toList();
		klassenKompetenzService.validateKompetenzLeistungsdatenAendern(idsSchueler);
	}

	private DTOSchuelerSprachpruefungen createEntity(final long idSchueler, final SchuelerSprachpruefungCreateRequest request) {
		final var entity = new DTOSchuelerSprachpruefungen(0L, idSchueler, request.sprache);
		mapper.applyCreateRequest(request, entity);
		return entity;
	}

	private static void validateCreate(final SchuelerSprachpruefungCreateRequest request, final int schuljahr) {
		validateJahrgang(request.jahrgang, schuljahr);
		validateAnspruchsniveau(request.anspruchsniveauId);
		validateReferenzniveau(request.referenzniveau, schuljahr);
		validateNote(request.note, schuljahr);
	}

	private static void validatePatch(final SchuelerSprachpruefungPatchRequest request, final int schuljahr) {
		if (request.jahrgang.isPresent()) {
			validateJahrgang(request.jahrgang.get(), schuljahr);
		}
		if (request.anspruchsniveauId.isPresent()) {
			validateAnspruchsniveau(request.anspruchsniveauId.get());
		}
		if (request.referenzniveau.isPresent()) {
			validateReferenzniveau(request.referenzniveau.get(), schuljahr);
		}
		if (request.note.isPresent()) {
			validateNote(request.note.get(), schuljahr);
		}
	}

}
