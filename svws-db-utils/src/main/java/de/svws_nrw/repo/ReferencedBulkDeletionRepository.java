package de.svws_nrw.repo;

import java.util.List;
import java.util.Set;

/**
 * Das Interface für Repositories, deren Einträge gesammelt gelöscht werden und dabei auf
 * Referenzen in anderen Tabellen geprüft werden.
 *
 * @param <T>   der Typ der Datenbank-Entität
 * @param <P>   der Typ der ID
 */
public interface ReferencedBulkDeletionRepository<T, P> extends BulkDeletionRepository<T, P> {

	/**
	 * Liefert die IDs, die in anderen Tabellen referenziert werden.
	 *
	 * @param idsToCheck   die zu prüfenden IDs
	 *
	 * @return die Menge der referenzierten IDs
	 */
	Set<P> getReferencedIds(List<P> idsToCheck);

}
