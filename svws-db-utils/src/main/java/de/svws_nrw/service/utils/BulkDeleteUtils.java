package de.svws_nrw.service.utils;

import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.OperationResponse;
import de.svws_nrw.core.data.StringIdOperationResponse;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import de.svws_nrw.repo.Repository;

/**
 * Utility-Klasse für transaktionale Bulk-Löschvorgänge.
 * Nicht gefundene oder referenzierte Einträge werden nicht gelöscht,
 * sondern mit einer Fehlermeldung in der Rückgabe markiert.
 */
public final class BulkDeleteUtils {

	private static final String NICHT_GEFUNDEN = "%s mit ID %s wurde nicht gefunden.";
	private static final String REFERENZIERT = "%s mit ID %s ist referenziert und kann nicht gelöscht werden.";
	private static final String NICHT_GELOESCHT = "%s mit ID %s konnte nicht gelöscht werden.";

	/** Erzeugt {@link LongIdOperationResponse}-Einträge für Löschvorgänge mit numerischen IDs. */
	public static final ResponseFactory<Long, LongIdOperationResponse> LONG_ID =
			new ResponseFactory<>(LongIdOperationResponse::ofSuccess, LongIdOperationResponse::ofError);

	/** Erzeugt {@link StringIdOperationResponse}-Einträge für Löschvorgänge mit einer Zeichenkette als ID. */
	public static final ResponseFactory<String, StringIdOperationResponse> STRING_ID =
			new ResponseFactory<>(StringIdOperationResponse::ofSuccess, StringIdOperationResponse::ofError);

	/**
	 * Erzeugt die Antworten für eine ID abhängig vom Ergebnis des Löschvorgangs.
	 *
	 * @param <K>         der Typ der ID
	 * @param <R>         der Typ der Antwort
	 * @param ofSuccess   erzeugt die Antwort für einen erfolgreich gelöschten Eintrag
	 * @param ofError     erzeugt die Antwort mit einer Fehlermeldung für einen nicht gelöschten Eintrag
	 */
	public record ResponseFactory<K, R extends OperationResponse>(Function<K, R> ofSuccess, BiFunction<K, String, R> ofError) {
	}

	private BulkDeleteUtils() {
	}

	/**
	 * Führt einen transaktionalen Löschvorgang für eine Liste von IDs durch.
	 *
	 * @param <T>         der Typ der Datenbank-Entität
	 * @param idsToDelete die zu löschenden IDs
	 * @param repository  Repository
	 * @param getId       extrahiert die ID aus einer Entität
	 * @param entityLabel fachlicher Name der Entität für Fehlermeldungen (z. B. "Ort")
	 * @return Liste von {@link LongIdOperationResponse}-Einträgen, aufsteigend nach ID sortiert
	 */
	public static <T> List<LongIdOperationResponse> delete(
			final List<Long> idsToDelete,
			final Repository<T> repository,
			final Function<T, Long> getId,
			final String entityLabel) {

		final var entitiesToDelete = repository.findListByIds(idsToDelete);
		final var foundIds = entitiesToDelete.stream().map(getId).toList();
		final var deletedIds = repository.delete(entitiesToDelete).stream().map(getId).toList();
		return buildResponseLog(idsToDelete, foundIds, Set.of(), deletedIds, entityLabel, LONG_ID);
	}

	/**
	 * Führt einen transaktionalen Löschvorgang für eine Liste von numerischen IDs durch.
	 * Referenzierte Einträge werden nicht gelöscht, sondern mit einer Fehlermeldung markiert.
	 *
	 * @param <T>         der Typ der Datenbank-Entität
	 * @param idsToDelete die zu löschenden IDs
	 * @param repository  Repository mit Referenzprüfung
	 * @param getId       extrahiert die ID aus einer Entität
	 * @param entityLabel fachlicher Name der Entität für Fehlermeldungen (z. B. "Ort")
	 * @return Liste von {@link LongIdOperationResponse}-Einträgen, aufsteigend nach ID sortiert
	 */
	public static <T> List<LongIdOperationResponse> deleteWithReferenceCheck(
			final List<Long> idsToDelete,
			final ReferencedBulkDeletionRepository<T, Long> repository,
			final Function<T, Long> getId,
			final String entityLabel) {

		return deleteWithReferenceCheck(idsToDelete, repository, getId, entityLabel, LONG_ID);
	}

	/**
	 * Führt einen transaktionalen Löschvorgang für eine Liste von IDs beliebigen Typs durch.
	 * Referenzierte Einträge werden nicht gelöscht, sondern mit einer Fehlermeldung markiert.
	 *
	 * @param <T>         der Typ der Datenbank-Entität
	 * @param <K>         der Typ der ID
	 * @param <R>         der Typ der Antwort
	 * @param idsToDelete die zu löschenden IDs
	 * @param repository  Repository mit Referenzprüfung
	 * @param getId       extrahiert die ID aus einer Entität
	 * @param entityLabel fachlicher Name der Entität für Fehlermeldungen (z. B. "Teilstandort")
	 * @param responses   erzeugt die Antworten passend zum Typ der ID, z. B. {@link #LONG_ID} oder {@link #STRING_ID}
	 * @return Liste von Antworten, aufsteigend nach ID sortiert
	 */
	public static <T, K extends Comparable<? super K>, R extends OperationResponse> List<R> deleteWithReferenceCheck(
			final List<K> idsToDelete,
			final ReferencedBulkDeletionRepository<T, K> repository,
			final Function<T, K> getId,
			final String entityLabel,
			final ResponseFactory<K, R> responses) {

		final var referencedIds = repository.getReferencedIds(idsToDelete);
		final var entitiesToDelete = repository.findListByIds(idsToDelete);
		final var foundIds = entitiesToDelete.stream()
				.map(getId)
				.toList();

		final var unreferenced = entitiesToDelete.stream()
				.filter(e -> !referencedIds.contains(getId.apply(e)))
				.toList();

		final var deletedIds = repository.delete(unreferenced).stream()
				.map(getId)
				.toList();

		return buildResponseLog(idsToDelete, foundIds, referencedIds, deletedIds, entityLabel, responses);
	}

	private static <K extends Comparable<? super K>, R extends OperationResponse> List<R> buildResponseLog(
			final List<K> idsToDelete,
			final List<K> foundIds,
			final Set<K> referencedIds,
			final List<K> deletedIds,
			final String entityLabel,
			final ResponseFactory<K, R> responses) {

		return idsToDelete.stream()
				.sorted()
				.map(id -> {
					if (!foundIds.contains(id)) {
						return responses.ofError().apply(id, NICHT_GEFUNDEN.formatted(entityLabel, id));
					}
					if (referencedIds.contains(id)) {
						return responses.ofError().apply(id, REFERENZIERT.formatted(entityLabel, id));
					}
					if (!deletedIds.contains(id)) {
						return responses.ofError().apply(id, NICHT_GELOESCHT.formatted(entityLabel, id));
					}
					return responses.ofSuccess().apply(id);
				})
				.toList();
	}

}
