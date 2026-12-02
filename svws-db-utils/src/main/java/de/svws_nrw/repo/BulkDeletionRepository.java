package de.svws_nrw.repo;

import java.util.Collection;
import java.util.List;

/**
 * Das Interface für Repositories, deren Einträge gesammelt gelöscht werden.
 *
 * @param <T>   der Typ der Datenbank-Entität
 * @param <P>   der Typ der ID
 */
public interface BulkDeletionRepository<T, P> extends RepositoryBase<T, P> {

	/**
	 * Bestimmt die Einträge mit den übergebenen IDs in einer Datenbank-Abfrage. Nicht vorhandene IDs werden ignoriert.
	 *
	 * @param ids   die IDs der Einträge
	 *
	 * @return die gefundenen Einträge oder eine leere Liste, wenn keine gefunden wurden
	 */
	List<T> findListByIds(Collection<P> ids);

}
