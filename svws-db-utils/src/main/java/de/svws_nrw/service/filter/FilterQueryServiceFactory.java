package de.svws_nrw.service.filter;

import java.util.Objects;

import de.svws_nrw.repo.filter.FilterQueryRepositoryFactory;

/**
 * Factory für den {@link FilterQueryService}. Sie verdrahtet den Service mit der Registry und dem Repository.
 */
public final class FilterQueryServiceFactory {

	private final FilterQueryRepositoryFactory repositoryFactory;

	private FilterQueryServiceFactory(final FilterQueryRepositoryFactory repositoryFactory) {
		this.repositoryFactory = repositoryFactory;
	}

	/**
	 * Erzeugt eine neue Factory.
	 *
	 * @param repositoryFactory die Factory für das Repository der Filterabfragen
	 *
	 * @return die Factory
	 *
	 * @throws NullPointerException wenn die RepositoryFactory {@code null} ist
	 */
	public static FilterQueryServiceFactory getNewInstance(final FilterQueryRepositoryFactory repositoryFactory) {
		return new FilterQueryServiceFactory(Objects.requireNonNull(repositoryFactory, "Die FilterQueryRepositoryFactory darf nicht null sein."));
	}

	/**
	 * Liefert einen neuen {@link FilterQueryService}.
	 *
	 * @return der Service
	 */
	public FilterQueryService getService() {
		return new FilterQueryService(FilterRegistry.defaults(), repositoryFactory.getFilterQueryRepository());
	}
}
