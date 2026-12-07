package de.svws_nrw.service.utils;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.OperationResponse;
import de.svws_nrw.core.data.StringIdOperationResponse;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.BulkDeletionRepository;
import de.svws_nrw.repo.ReferencedBulkDeletionRepository;
import jakarta.ws.rs.core.Response.Status;

/**
 * Utility-Klasse für transaktionale Bulk-Löschvorgänge.
 * Nicht gefundene oder referenzierte Einträge werden nicht gelöscht,
 * sondern mit einer Fehlermeldung in der Rückgabe markiert.
 */
public final class BulkDeleteUtils {

	private static final String NICHT_GEFUNDEN = "%s mit ID %s wurde nicht gefunden.";
	private static final String REFERENZIERT = "%s mit ID %s ist referenziert und kann nicht gelöscht werden.";
	private static final String NICHT_GELOESCHT = "%s mit ID %s konnte nicht gelöscht werden.";
	private static final String IDS_UNGUELTIG = "Die Liste der zu löschenden IDs darf nicht null sein und keine null-Werte enthalten.";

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
	 * Prüft die Liste der zu löschenden IDs, bevor auf die Datenbank zugegriffen wird. Ist die Liste null oder enthält sie
	 * null-Werte, wird eine ApiOperationException mit dem Status BAD_REQUEST erzeugt.
	 * <p>
	 * {@link #delete} und {@link #deleteWithReferenceCheck} rufen die Prüfung selbst auf. Ein eigener Aufruf ist nur nötig,
	 * wenn ein Service die IDs schon vorher verwendet, z. B. für eine Kompetenzprüfung.
	 *
	 * @param <K>           der Typ der ID
	 * @param idsToDelete   die zu löschenden IDs
	 */
	public static <K> void validateIds(final List<K> idsToDelete) {
		if ((idsToDelete == null) || containsNull(idsToDelete)) {
			throw new ApiOperationException(Status.BAD_REQUEST, IDS_UNGUELTIG);
		}
	}

	private static boolean containsNull(final List<?> ids) {
		return ids.stream()
				.anyMatch(Objects::isNull);
	}

	private static <K> List<K> removeDuplicates(final List<K> ids) {
		return ids.stream()
				.distinct()
				.toList();
	}

	/**
	 * Führt einen transaktionalen Löschvorgang für eine Liste von IDs beliebigen Typs durch.
	 * Ist die Liste null oder enthält sie null-Werte, wird der Löschvorgang mit BAD_REQUEST abgelehnt.
	 * Mehrfach übergebene IDs werden nur einmal verarbeitet und beantwortet.
	 *
	 * @param <T>         der Typ der Datenbank-Entität
	 * @param <K>         der Typ der ID
	 * @param <R>         der Typ der Antwort
	 * @param idsToDelete die zu löschenden IDs
	 * @param repository  Repository
	 * @param getId       extrahiert die ID aus einer Entität
	 * @param entityLabel fachlicher Name der Entität für Fehlermeldungen (z. B. "Förderempfehlung")
	 * @param responses   erzeugt die Antworten passend zum Typ der ID, z. B. {@link #LONG_ID} oder {@link #STRING_ID}
	 * @return Liste von Antworten, je eine pro ID und aufsteigend nach ID sortiert
	 */
	public static <T, K extends Comparable<? super K>, R extends OperationResponse> List<R> delete(
			final List<K> idsToDelete,
			final BulkDeletionRepository<T, K> repository,
			final Function<T, K> getId,
			final String entityLabel,
			final ResponseFactory<K, R> responses) {

		validateIds(idsToDelete);
		final var uniqueIds = removeDuplicates(idsToDelete);
		return deleteUnreferenced(uniqueIds, repository, getId, entityLabel, responses, Set.of());
	}

	/**
	 * Führt einen transaktionalen Löschvorgang für eine Liste von IDs beliebigen Typs durch.
	 * Referenzierte Einträge werden nicht gelöscht, sondern mit einer Fehlermeldung markiert.
	 * Ist die Liste null oder enthält sie null-Werte, wird der Löschvorgang mit BAD_REQUEST abgelehnt.
	 * Mehrfach übergebene IDs werden nur einmal verarbeitet und beantwortet.
	 *
	 * @param <T>         der Typ der Datenbank-Entität
	 * @param <K>         der Typ der ID
	 * @param <R>         der Typ der Antwort
	 * @param idsToDelete die zu löschenden IDs
	 * @param repository  Repository mit Referenzprüfung
	 * @param getId       extrahiert die ID aus einer Entität
	 * @param entityLabel fachlicher Name der Entität für Fehlermeldungen (z. B. "Teilstandort")
	 * @param responses   erzeugt die Antworten passend zum Typ der ID, z. B. {@link #LONG_ID} oder {@link #STRING_ID}
	 * @return Liste von Antworten, je eine pro ID und aufsteigend nach ID sortiert
	 */
	public static <T, K extends Comparable<? super K>, R extends OperationResponse> List<R> deleteWithReferenceCheck(
			final List<K> idsToDelete,
			final ReferencedBulkDeletionRepository<T, K> repository,
			final Function<T, K> getId,
			final String entityLabel,
			final ResponseFactory<K, R> responses) {

		validateIds(idsToDelete);
		final var uniqueIds = removeDuplicates(idsToDelete);
		final var referencedIds = repository.getReferencedIds(uniqueIds);
		return deleteUnreferenced(uniqueIds, repository, getId, entityLabel, responses, referencedIds);
	}

	private static <T, K extends Comparable<? super K>, R extends OperationResponse> List<R> deleteUnreferenced(
			final List<K> idsToDelete,
			final BulkDeletionRepository<T, K> repository,
			final Function<T, K> getId,
			final String entityLabel,
			final ResponseFactory<K, R> responses,
			final Set<K> referencedIds) {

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
