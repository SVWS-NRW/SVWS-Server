package de.svws_nrw.repo;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Das Interface für Repositories, deren Einträge gesammelt gelöscht werden und dabei auf
 * Referenzen in anderen Tabellen geprüft werden.
 *
 * @param <T>   der Typ der Datenbank-Entität
 * @param <P>   der Typ der ID
 */
public interface ReferencedBulkDeletionRepository<T, P> extends RepositoryBase<T, P> {

	/**
	 * Bestimmt die Einträge mit den übergebenen IDs in einer Datenbank-Abfrage. Nicht vorhandene IDs werden ignoriert.
	 *
	 * @param ids   die IDs der Einträge
	 *
	 * @return die gefundenen Einträge oder eine leere Liste, wenn keine gefunden wurden
	 */
	List<T> findListByIds(Collection<P> ids);

	/**
	 * Liefert die IDs, die in anderen Tabellen referenziert werden.
	 *
	 * @param idsToCheck   die zu prüfenden IDs
	 *
	 * @return die Menge der referenzierten IDs
	 */
	Set<P> getReferencedIds(List<P> idsToCheck);

}
