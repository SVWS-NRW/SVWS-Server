package de.svws_nrw.repo.filter;

import de.svws_nrw.repo.RepositoryFactory;

/**
 * Factory für den Zugriff auf das {@link FilterQueryRepository}. Die Datenbankverbindung wird aus dem aktuellen Request ermittelt.
 */
public final class FilterQueryRepositoryFactory extends RepositoryFactory {

	private FilterQueryRepositoryFactory() {
		super();
	}

	/**
	 * Erzeugt eine neue Factory für den aktuellen Request.
	 *
	 * @return die Factory
	 */
	public static FilterQueryRepositoryFactory getNewInstance() {
		return new FilterQueryRepositoryFactory();
	}

	/**
	 * Liefert das {@link FilterQueryRepository}. Innerhalb einer Factory wird immer dieselbe Instanz geliefert.
	 *
	 * @return das Repository
	 */
	public FilterQueryRepository getFilterQueryRepository() {
		return getOrCreate(FilterQueryRepository.class, () -> new FilterQueryRepositoryImpl(conn));
	}
}
