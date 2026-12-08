package de.svws_nrw.service.schueler.telefon;

import java.util.List;
import java.util.Objects;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schueler.SchuelerTelefon;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOSchuelerTelefon;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.telefon.SchuelerTelefonMapper;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.telefon.SchuelerTelefonRepository;
import de.svws_nrw.repo.schule.kataloge.telefonart.TelefonartRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service bündelt die Fachlogik für die Telefoneinträge der Schüler.
 */
public final class SchuelerTelefonService {

	private static final String ENTITY_LABEL = "Telefoneintrag";
	private static final String TELEFONEINTRAG_NICHT_GEFUNDEN = "Ein Telefoneintrag mit der ID %d wurde nicht gefunden.";
	private static final String SCHUELER_NICHT_GEFUNDEN = "Ein Schüler mit der ID %d wurde nicht gefunden.";
	private static final String TELEFONART_UNGUELTIG = "Die ID %d ist keine gültige ID für eine Telefonart.";
	private static final String TELEFONART_NICHT_GEFUNDEN = "Eine Telefonart mit der ID %d wurde nicht gefunden.";

	private final SchuelerTelefonRepository repository;
	private final SchuelerRepository schuelerRepository;
	private final TelefonartRepository telefonartRepository;
	private final SchuelerTelefonMapper mapper;

	/**
	 * Erstellt einen neuen {@link SchuelerTelefonService}.
	 *
	 * @param repository             das Repository für die Telefoneinträge der Schüler
	 * @param schuelerRepository     das Repository für die Schüler
	 * @param telefonartRepository   das Repository für den Katalog der Telefonarten
	 * @param mapper                 der Mapper zwischen Datenbank-DTO und Core-DTO
	 */
	public SchuelerTelefonService(
			final SchuelerTelefonRepository repository,
			final SchuelerRepository schuelerRepository,
			final TelefonartRepository telefonartRepository,
			final SchuelerTelefonMapper mapper) {
		this.repository = repository;
		this.schuelerRepository = schuelerRepository;
		this.telefonartRepository = telefonartRepository;
		this.mapper = mapper;
	}

	/**
	 * Bestimmt die Telefoneinträge des Schülers mit der übergebenen ID.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Telefoneinträge, leer wenn keine vorhanden sind
	 */
	public List<SchuelerTelefon> getListBySchuelerId(final long idSchueler) {
		return toApi(repository.getListBySchuelerId(idSchueler));
	}

	/**
	 * Bestimmt die Telefoneinträge der Schüler mit den übergebenen IDs, bei denen eine Telefonnummer eingetragen ist.
	 * {@code null}-Werte in der Liste werden ignoriert.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Telefoneinträge, leer wenn keine IDs übergeben wurden oder keine Einträge vorhanden sind
	 */
	public List<SchuelerTelefon> getListWithTelefonnummerBySchuelerIds(final List<Long> idsSchueler) {
		if (idsSchueler == null) {
			return List.of();
		}
		final var idsOhneNull = idsSchueler.stream()
				.filter(Objects::nonNull)
				.toList();
		return toApi(repository.getListWithTelefonnummerBySchuelerIds(idsOhneNull));
	}

	/**
	 * Bestimmt den Telefoneintrag mit der übergebenen ID. Existiert er nicht, wird mit {@code 404 NOT_FOUND} abgebrochen.
	 *
	 * @param id   die ID des Telefoneintrags
	 *
	 * @return der Telefoneintrag
	 */
	public SchuelerTelefon getById(final long id) {
		return mapper.toApi(loadEntity(id));
	}

	/**
	 * Legt einen neuen Telefoneintrag für den Schüler an. Existiert der Schüler oder die angegebene Telefonart nicht, wird mit
	 * {@code 404 NOT_FOUND} abgebrochen, bei einer ungültigen ID der Telefonart mit {@code 400 BAD_REQUEST}. Die Operation läuft
	 * in einer Transaktion.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param request      die Daten des neuen Telefoneintrags
	 *
	 * @return der angelegte Telefoneintrag
	 */
	public SchuelerTelefon create(final long idSchueler, final SchuelerTelefonCreateRequest request) {
		return TransactionSupport.transactional(() -> {
			validateSchuelerExists(idSchueler);
			validateTelefonart(request.idTelefonArt);
			final var entity = repository.create(mapper.toDomain(idSchueler, request));
			return mapper.toApi(entity);
		});
	}

	/**
	 * Ändert einen Telefoneintrag teilweise (PATCH). Nur die im Request gesetzten Felder werden übernommen. Existiert der
	 * Telefoneintrag oder die angegebene Telefonart nicht, wird mit {@code 404 NOT_FOUND} abgebrochen, bei einer ungültigen ID der
	 * Telefonart mit {@code 400 BAD_REQUEST}. Die Operation läuft in einer Transaktion.
	 *
	 * @param id        die ID des Telefoneintrags
	 * @param request   die zu ändernden Felder
	 *
	 * @return der geänderte Telefoneintrag
	 */
	public SchuelerTelefon patch(final long id, final SchuelerTelefonPatchRequest request) {
		return TransactionSupport.transactional(() -> {
			final var entity = loadEntity(id);
			request.idTelefonArt.ifPresent(this::validateTelefonart);
			mapper.patch(request, entity);
			return mapper.toApi(entity);
		});
	}

	/**
	 * Löscht die Telefoneinträge mit den übergebenen IDs über {@link BulkDeleteUtils}. Nicht gefundene IDs werden in der Antwort
	 * als Fehler markiert, mehrfach übergebene IDs nur einmal verarbeitet. Ist die Liste {@code null} oder enthält sie
	 * {@code null}-Werte, wird mit {@code 400 BAD_REQUEST} abgebrochen. Die Telefoneinträge werden mit einer Datenbank-Abfrage
	 * geladen und gesammelt gelöscht. Die Operation läuft in einer Transaktion.
	 *
	 * @param ids   die IDs der zu löschenden Telefoneinträge
	 *
	 * @return die Antworten, je eine pro ID und aufsteigend nach ID sortiert
	 */
	public List<LongIdOperationResponse> deleteMultiple(final List<Long> ids) {
		return TransactionSupport.transactional(
				() -> BulkDeleteUtils.delete(ids, repository, e -> e.id, ENTITY_LABEL, BulkDeleteUtils.LONG_ID));
	}

	private List<SchuelerTelefon> toApi(final List<DTOSchuelerTelefon> entities) {
		return entities.stream()
				.map(mapper::toApi)
				.toList();
	}

	private DTOSchuelerTelefon loadEntity(final long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ApiOperationException(Status.NOT_FOUND, TELEFONEINTRAG_NICHT_GEFUNDEN.formatted(id)));
	}

	private void validateSchuelerExists(final long idSchueler) {
		if (!schuelerRepository.existsById(idSchueler)) {
			throw new ApiOperationException(Status.NOT_FOUND, SCHUELER_NICHT_GEFUNDEN.formatted(idSchueler));
		}
	}

	private void validateTelefonart(final Long idTelefonart) {
		if (idTelefonart == null) {
			return;
		}
		if (idTelefonart < 0) {
			throw new ApiOperationException(Status.BAD_REQUEST, TELEFONART_UNGUELTIG.formatted(idTelefonart));
		}
		if (!telefonartRepository.existsById(idTelefonart)) {
			throw new ApiOperationException(Status.NOT_FOUND, TELEFONART_NICHT_GEFUNDEN.formatted(idTelefonart));
		}
	}

}
