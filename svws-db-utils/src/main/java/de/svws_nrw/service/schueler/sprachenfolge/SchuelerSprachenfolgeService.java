package de.svws_nrw.service.schueler.sprachenfolge;

import static de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeValidator.validateAbschnitt;
import static de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeValidator.validateBelegungszeitraum;
import static de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeValidator.validateJahrgang;
import static de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeValidator.validateReferenzniveau;
import static de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeValidator.validateSprache;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import de.svws_nrw.asd.data.schueler.Sprachbelegung;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachenfolge;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.sprachenfolge.SchuelerSprachenfolgeMapper;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.sprachenfolge.SchuelerSprachenfolgeRepository;
import de.svws_nrw.repo.schule.EigeneSchuleRepository;
import de.svws_nrw.service.schueler.SchuelerKlassenKompetenzService;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Ein Service für die Sprachenfolge der Schüler. Beim Lesen und Ändern wird eine Sprachbelegung über ihr Sprachkürzel adressiert,
 * je Schüler und Sprachkürzel gibt es höchstens eine Belegung. Gelöscht wird über die IDs der Sprachbelegungen. Beim Anlegen
 * und Ändern werden die Werte gegen die Kataloge des Schuljahres aus dem aktuellen Schuljahresabschnitt des Schülers geprüft.
 * Beim Lesen werden die Werte unverändert durchgereicht.
 */
public final class SchuelerSprachenfolgeService {

	private static final String SCHUELER_NOT_FOUND = "Es wurde kein Schüler mit der ID %d gefunden.";

	private static final String BELEGUNG_NOT_FOUND = "Keine Sprachbelegung mit dem Kürzel %s für den Schüler mit der ID %d gefunden.";

	private static final String BELEGUNG_NICHT_EINDEUTIG = "Es wurden mehrere Einträge zu dem Schüler mit der ID %d und der Sprache %s gefunden.";

	private static final String BELEGUNG_EXISTS = "Es existiert bereits eine Sprachbelegung mit dem Kürzel %s für den Schüler mit der ID %d.";

	private static final String SCHULE_NOT_FOUND = "Die Daten der Schule konnten nicht bestimmt werden.";

	private static final String ENTITY_LABEL = "Sprachbelegung";

	private static final String ATTRIBUT_BELEGUNG_VON_ABSCHNITT = "belegungVonAbschnitt";

	private static final String ATTRIBUT_BELEGUNG_BIS_ABSCHNITT = "belegungBisAbschnitt";

	private final SchuelerSprachenfolgeRepository repository;
	private final SchuelerRepository schuelerRepository;
	private final EigeneSchuleRepository schuleRepository;
	private final SchuljahresabschnittService schuljahresabschnittService;
	private final SchuelerKlassenKompetenzService klassenKompetenzService;
	private final SchuelerSprachenfolgeMapper mapper;

	/**
	 * Erstellt einen neuen Service für die Sprachenfolge der Schüler.
	 *
	 * @param repository                    das Repository für die Sprachenfolge der Schüler
	 * @param schuelerRepository            das Repository für die Schüler
	 * @param schuleRepository              das Repository für die Daten der eigenen Schule
	 * @param schuljahresabschnittService   der Service für die Schuljahresabschnitte
	 * @param klassenKompetenzService       der Service für die Prüfung der Kompetenz über die Klasse des Schülers
	 * @param mapper                        der Mapper zwischen Datenbank-DTO und Core-DTO
	 */
	public SchuelerSprachenfolgeService(
			final SchuelerSprachenfolgeRepository repository,
			final SchuelerRepository schuelerRepository,
			final EigeneSchuleRepository schuleRepository,
			final SchuljahresabschnittService schuljahresabschnittService,
			final SchuelerKlassenKompetenzService klassenKompetenzService,
			final SchuelerSprachenfolgeMapper mapper) {
		this.repository = repository;
		this.schuelerRepository = schuelerRepository;
		this.schuleRepository = schuleRepository;
		this.schuljahresabschnittService = schuljahresabschnittService;
		this.klassenKompetenzService = klassenKompetenzService;
		this.mapper = mapper;
	}

	/**
	 * Bestimmt die Sprachbelegungen mehrerer Schüler. Schüler ohne Sprachbelegungen sind in der Map nicht enthalten.
	 *
	 * @param idsSchueler   die IDs der Schüler, für welche die Sprachbelegungen bestimmt werden sollen
	 *
	 * @return eine Map mit den Sprachbelegungen der Schüler zugeordnet zu deren IDs
	 */
	public Map<Long, List<Sprachbelegung>> getMapSprachenfolgen(final Collection<Long> idsSchueler) {
		return repository.getMapBySchuelerIds(idsSchueler).entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, e -> toApi(e.getValue())));
	}

	/**
	 * Bestimmt die Sprachbelegungen des Schülers mit der übergebenen ID.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Sprachbelegungen des Schülers, leer wenn keine vorhanden sind
	 */
	public List<Sprachbelegung> getListByIdSchueler(final long idSchueler) {
		loadSchueler(idSchueler);
		return toApi(repository.getListBySchuelerId(idSchueler));
	}

	/**
	 * Bestimmt die Sprachbelegung des Schülers zu dem übergebenen Sprachkürzel.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param sprache      das Sprachkürzel
	 *
	 * @return die Sprachbelegung
	 */
	public Sprachbelegung getBySprache(final long idSchueler, final String sprache) {
		loadSchueler(idSchueler);
		return mapper.toApi(loadEntity(idSchueler, sprache));
	}

	/**
	 * Legt eine Sprachbelegung für einen Schüler an. Die Werte werden gegen die Kataloge des Schuljahres geprüft.
	 * Die Operation läuft in einer Transaktion.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die Daten der neuen Sprachbelegung
	 *
	 * @return die angelegte Sprachbelegung
	 */
	public Sprachbelegung create(final long idSchueler, final SchuelerSprachenfolgeCreateRequest request) {
		return TransactionSupport.transactional(() -> {
			final var schueler = loadSchueler(idSchueler);
			validateKompetenz(idSchueler);
			validateBelegungNotExists(idSchueler, request.sprache);
			final var daten = mapper.toApi(request);
			validateCreate(daten, loadKontext(schueler));
			return mapper.toApi(repository.create(createEntity(idSchueler, daten)));
		});
	}

	/**
	 * Ändert die Sprachbelegung eines Schülers teilweise (PATCH). Nur die im Request gesetzten Felder werden übernommen und gegen
	 * die Kataloge des Schuljahres geprüft. Die Operation läuft in einer Transaktion.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param sprache      das Sprachkürzel der Sprachbelegung
	 * @param request      die zu ändernden Felder
	 *
	 * @return die aktualisierte Sprachbelegung
	 */
	public Sprachbelegung patch(final long idSchueler, final String sprache, final SchuelerSprachenfolgePatchRequest request) {
		return TransactionSupport.transactional(() -> {
			final var schueler = loadSchueler(idSchueler);
			final var entity = loadEntity(idSchueler, sprache);
			validateKompetenz(idSchueler);
			final var daten = mapper.toApi(entity);
			mapper.patchDaten(request, daten);
			validatePatch(request, daten, loadKontext(schueler));
			mapper.update(daten, entity);
			return mapper.toApi(entity);
		});
	}

	/**
	 * Löscht mehrere Sprachbelegungen anhand ihrer IDs. Die Kompetenz wird für die Klassen der aktuellen Lernabschnitte aller
	 * betroffenen Schüler geprüft. Nicht gefundene Sprachbelegungen werden nicht gelöscht, sondern mit einer Fehlermeldung markiert.
	 * Die Operation läuft in einer Transaktion.
	 *
	 * @param idsToDelete   die IDs der zu löschenden Sprachbelegungen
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

	private List<Sprachbelegung> toApi(final List<DTOSchuelerSprachenfolge> entities) {
		return entities.stream()
				.map(mapper::toApi)
				.toList();
	}

	private DTOSchueler loadSchueler(final long idSchueler) {
		return schuelerRepository.findById(idSchueler)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, SCHUELER_NOT_FOUND.formatted(idSchueler)));
	}

	private DTOSchuelerSprachenfolge loadEntity(final long idSchueler, final String sprache) {
		final var belegungen = repository.getListBySchuelerIdAndSprache(idSchueler, sprache);
		if (belegungen.isEmpty()) {
			throw new ApiOperationException(Status.NOT_FOUND, BELEGUNG_NOT_FOUND.formatted(sprache, idSchueler));
		}
		if (belegungen.size() > 1) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, BELEGUNG_NICHT_EINDEUTIG.formatted(idSchueler, sprache));
		}
		return belegungen.getFirst();
	}

	private void validateKompetenz(final long idSchueler) {
		klassenKompetenzService.validateKompetenzLeistungsdatenAendern(idSchueler);
	}

	private void validateKompetenzLoeschen(final List<Long> idsToDelete) {
		final var idsSchueler = repository.findListByIds(idsToDelete).stream()
				.map(belegung -> belegung.Schueler_ID)
				.toList();
		klassenKompetenzService.validateKompetenzLeistungsdatenAendern(idsSchueler);
	}

	private void validateBelegungNotExists(final long idSchueler, final String sprache) {
		if (!repository.getListBySchuelerIdAndSprache(idSchueler, sprache).isEmpty()) {
			throw new ApiOperationException(Status.BAD_REQUEST, BELEGUNG_EXISTS.formatted(sprache, idSchueler));
		}
	}

	private Kontext loadKontext(final DTOSchueler schueler) {
		final var abschnitt = schuljahresabschnittService.getById(schueler.Schuljahresabschnitts_ID);
		return new Kontext(abschnitt.schuljahr, loadAnzahlAbschnitte());
	}

	private int loadAnzahlAbschnitte() {
		final var schule = schuleRepository.findFirst()
				.orElseThrow(() -> new ApiOperationException(Status.INTERNAL_SERVER_ERROR, SCHULE_NOT_FOUND));
		return (schule.AnzahlAbschnitte == null) ? SchuelerSprachenfolgeValidator.STANDARD_ANZAHL_ABSCHNITTE : schule.AnzahlAbschnitte;
	}

	private DTOSchuelerSprachenfolge createEntity(final long idSchueler, final Sprachbelegung daten) {
		final var entity = new DTOSchuelerSprachenfolge(0L, idSchueler, daten.sprache);
		mapper.update(daten, entity);
		return entity;
	}

	private static void validateCreate(final Sprachbelegung daten, final Kontext kontext) {
		validateSprache(daten.sprache, kontext.schuljahr());
		validateJahrgang(daten.belegungVonJahrgang, kontext.schuljahr());
		validateJahrgang(daten.belegungBisJahrgang, kontext.schuljahr());
		validateReferenzniveau(daten.referenzniveau, kontext.schuljahr());
		validateAbschnitt(daten.belegungVonAbschnitt, kontext.anzahlAbschnitte(), ATTRIBUT_BELEGUNG_VON_ABSCHNITT);
		validateAbschnitt(daten.belegungBisAbschnitt, kontext.anzahlAbschnitte(), ATTRIBUT_BELEGUNG_BIS_ABSCHNITT);
		validateBelegungszeitraum(daten);
	}

	private static void validatePatch(final SchuelerSprachenfolgePatchRequest request, final Sprachbelegung daten, final Kontext kontext) {
		validateSprache(daten.sprache, kontext.schuljahr());
		validatePatchKataloge(request, daten, kontext.schuljahr());
		validatePatchAbschnitte(request, daten, kontext.anzahlAbschnitte());
		if (isBelegungszeitraumChanged(request)) {
			validateBelegungszeitraum(daten);
		}
	}

	private static void validatePatchKataloge(final SchuelerSprachenfolgePatchRequest request, final Sprachbelegung daten, final int schuljahr) {
		if (request.belegungVonJahrgang.isPresent()) {
			validateJahrgang(daten.belegungVonJahrgang, schuljahr);
		}
		if (request.belegungBisJahrgang.isPresent()) {
			validateJahrgang(daten.belegungBisJahrgang, schuljahr);
		}
		if (request.referenzniveau.isPresent()) {
			validateReferenzniveau(daten.referenzniveau, schuljahr);
		}
	}

	private static void validatePatchAbschnitte(final SchuelerSprachenfolgePatchRequest request, final Sprachbelegung daten, final int anzahlAbschnitte) {
		if (request.belegungVonAbschnitt.isPresent()) {
			validateAbschnitt(daten.belegungVonAbschnitt, anzahlAbschnitte, ATTRIBUT_BELEGUNG_VON_ABSCHNITT);
		}
		if (request.belegungBisAbschnitt.isPresent()) {
			validateAbschnitt(daten.belegungBisAbschnitt, anzahlAbschnitte, ATTRIBUT_BELEGUNG_BIS_ABSCHNITT);
		}
	}

	private static boolean isBelegungszeitraumChanged(final SchuelerSprachenfolgePatchRequest request) {
		return request.belegungVonJahrgang.isPresent() || request.belegungVonAbschnitt.isPresent()
				|| request.belegungBisJahrgang.isPresent() || request.belegungBisAbschnitt.isPresent();
	}

	/**
	 * Die Werte für die Prüfung einer Sprachbelegung.
	 *
	 * @param schuljahr          das Schuljahr aus dem aktuellen Schuljahresabschnitt des Schülers
	 * @param anzahlAbschnitte   die Anzahl der Abschnitte je Schuljahr an der Schule
	 */
	private record Kontext(int schuljahr, int anzahlAbschnitte) {
	}

}
