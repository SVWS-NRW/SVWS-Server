package de.svws_nrw.service.schueler.foerderempfehlung;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import de.svws_nrw.asd.data.schueler.SchuelerFoerderempfehlung;
import de.svws_nrw.core.data.StringIdOperationResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerFoerderempfehlung;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.foerderempfehlung.SchuelerFoerderempfehlungMapper;
import de.svws_nrw.repo.lehrer.LehrerRepository;
import de.svws_nrw.repo.schueler.foerderempfehlung.SchuelerFoerderempfehlungRepository;
import de.svws_nrw.repo.schueler.lernabschnitt.SchuelerLernabschnittRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service bündelt die Fachlogik für die Förderempfehlungen der Schüler. Jede Förderempfehlung gehört zu einem
 * Lernabschnitt und wird über ihre GUID identifiziert, die beim Anlegen erzeugt wird.
 */
public final class SchuelerFoerderempfehlungService {

	private static final String ENTITY_LABEL = "Förderempfehlung";
	private static final String LERNABSCHNITT_NICHT_GEFUNDEN = "Kein Schüler-Lernabschnitt mit der ID %d gefunden.";
	private static final String LEHRER_NICHT_GEFUNDEN = "Kein Lehrer mit der ID %d gefunden.";
	private static final String FOERDEREMPFEHLUNG_NICHT_GEFUNDEN = "Keine Förderempfehlung mit der GUID %s gefunden.";
	private static final String GUIDS_FEHLEN = "Für das Löschen müssen GUIDs angegeben werden. Null ist nicht zulässig.";

	private final SchuelerFoerderempfehlungRepository repository;
	private final SchuelerLernabschnittRepository lernabschnittRepository;
	private final LehrerRepository lehrerRepository;
	private final SchuelerFoerderempfehlungMapper mapper;

	/**
	 * Erstellt einen neuen {@link SchuelerFoerderempfehlungService}.
	 *
	 * @param repository                das Repository für die Förderempfehlungen
	 * @param lernabschnittRepository   das Repository für die Lernabschnitte der Schüler
	 * @param lehrerRepository          das Repository für die Lehrer
	 * @param mapper                    der Mapper zwischen Datenbank-DTO und Core-DTO
	 */
	public SchuelerFoerderempfehlungService(
			final SchuelerFoerderempfehlungRepository repository,
			final SchuelerLernabschnittRepository lernabschnittRepository,
			final LehrerRepository lehrerRepository,
			final SchuelerFoerderempfehlungMapper mapper) {
		this.repository = repository;
		this.lernabschnittRepository = lernabschnittRepository;
		this.lehrerRepository = lehrerRepository;
		this.mapper = mapper;
	}

	/**
	 * Bestimmt die Förderempfehlungen des Lernabschnitts mit der übergebenen ID. Existiert der Lernabschnitt nicht,
	 * wird mit {@code 404 NOT_FOUND} abgebrochen.
	 *
	 * @param idLernabschnitt   die ID des Lernabschnitts
	 *
	 * @return die Förderempfehlungen, leer wenn keine vorhanden sind
	 */
	public List<SchuelerFoerderempfehlung> getListByLernabschnitt(final long idLernabschnitt) {
		validateLernabschnittFound(idLernabschnitt);
		return repository.findListByLernabschnitt(idLernabschnitt).stream()
				.map(mapper::toApi)
				.toList();
	}

	/**
	 * Bestimmt die Förderempfehlung mit der übergebenen GUID. Existiert sie nicht, wird mit {@code 404 NOT_FOUND} abgebrochen.
	 *
	 * @param guid   die GUID der Förderempfehlung
	 *
	 * @return die Förderempfehlung
	 */
	public SchuelerFoerderempfehlung getByGuid(final String guid) {
		return mapper.toApi(loadEntity(guid));
	}

	/**
	 * Legt eine neue Förderempfehlung an. Die GUID wird dabei neu erzeugt. Existiert der Lernabschnitt oder der Lehrer nicht,
	 * wird mit {@code 400 BAD_REQUEST} abgebrochen. Die Operation läuft in einer Transaktion.
	 *
	 * @param request   die Daten der neuen Förderempfehlung
	 *
	 * @return die angelegte Förderempfehlung
	 */
	public SchuelerFoerderempfehlung create(final SchuelerFoerderempfehlungCreateRequest request) {
		return TransactionSupport.transactional(() -> {
			validateLernabschnittExists(request.idLernabschnitt);
			validateLehrerExists(request.idLehrer);
			final var entity = repository.create(mapper.toDomain(createGuid(), request));
			return mapper.toApi(entity);
		});
	}

	/**
	 * Ändert eine Förderempfehlung teilweise (PATCH). Nur die im Request gesetzten Felder werden übernommen. Existiert die
	 * Förderempfehlung nicht, wird mit {@code 404 NOT_FOUND} abgebrochen, existiert der Lehrer nicht, mit {@code 400 BAD_REQUEST}.
	 * Die Operation läuft in einer Transaktion.
	 *
	 * @param guid      die GUID der Förderempfehlung
	 * @param request   die zu ändernden Felder
	 *
	 * @return die geänderte Förderempfehlung
	 */
	public SchuelerFoerderempfehlung patch(final String guid, final SchuelerFoerderempfehlungPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			final var entity = loadEntity(guid);
			request.idLehrer.ifPresent(this::validateLehrerExists);
			mapper.patch(request, entity);
			return mapper.toApi(entity);
		});
	}

	/**
	 * Löscht die Förderempfehlungen mit den übergebenen GUIDs. Nicht gefundene GUIDs werden in der Antwort als Fehler markiert.
	 * Mehrfach übergebene GUIDs werden nur einmal verarbeitet. Jede Antwort trägt die GUID als ID, die Antworten sind aufsteigend
	 * nach GUID sortiert. Ist die Liste {@code null} oder enthält sie {@code null}-Werte, wird mit {@code 400 BAD_REQUEST}
	 * abgebrochen. Die Förderempfehlungen werden mit einer Datenbank-Abfrage geladen und gesammelt gelöscht. Die Operation läuft
	 * in einer Transaktion.
	 *
	 * @param guids   die GUIDs der zu löschenden Förderempfehlungen
	 *
	 * @return die Antworten, je eine pro eindeutiger GUID
	 */
	public List<StringIdOperationResponse> deleteMultiple(final List<String> guids) {
		validateGuidsPresent(guids);
		if (guids.isEmpty()) {
			return List.of();
		}
		final var uniqueGuids = guids.stream()
				.distinct()
				.toList();
		return TransactionSupport.transactional(
				() -> BulkDeleteUtils.delete(uniqueGuids, repository, e -> e.guid, ENTITY_LABEL, BulkDeleteUtils.STRING_ID));
	}

	private DTOSchuelerFoerderempfehlung loadEntity(final String guid) {
		return repository.findById(guid)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, FOERDEREMPFEHLUNG_NICHT_GEFUNDEN.formatted(guid)));
	}

	private void validateLernabschnittFound(final long idLernabschnitt) {
		if (!lernabschnittRepository.existsById(idLernabschnitt)) {
			throw new ApiOperationException(Status.NOT_FOUND, LERNABSCHNITT_NICHT_GEFUNDEN.formatted(idLernabschnitt));
		}
	}

	private void validateLernabschnittExists(final long idLernabschnitt) {
		if (!lernabschnittRepository.existsById(idLernabschnitt)) {
			throw new ApiOperationException(Status.BAD_REQUEST, LERNABSCHNITT_NICHT_GEFUNDEN.formatted(idLernabschnitt));
		}
	}

	private void validateLehrerExists(final Long idLehrer) {
		if ((idLehrer != null) && !lehrerRepository.existsById(idLehrer)) {
			throw new ApiOperationException(Status.BAD_REQUEST, LEHRER_NICHT_GEFUNDEN.formatted(idLehrer));
		}
	}

	private static void validateGuidsPresent(final List<String> guids) {
		if ((guids == null) || guids.stream().anyMatch(Objects::isNull)) {
			throw new ApiOperationException(Status.BAD_REQUEST, GUIDS_FEHLEN);
		}
	}

	private static String createGuid() {
		return UUID.randomUUID().toString();
	}

}
