package de.svws_nrw.controller.filter;

import java.util.Map;
import java.util.Set;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.repo.filter.FilterQueryRepositoryFactory;
import de.svws_nrw.service.filter.FilterAttributeServiceFactory;
import de.svws_nrw.service.filter.FilterCatalogServiceFactory;
import de.svws_nrw.service.filter.FilterCategoryServiceFactory;
import de.svws_nrw.service.filter.FilterQueryServiceFactory;
import de.svws_nrw.core.types.filter.FilterDomain;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Factory für die Filter-Controller. Sie prüft die Berechtigungen des Benutzers für die jeweilige {@link FilterDomain}
 * und baut dabei die Datenbankverbindung auf.
 */
public final class FilterControllerFactory {

	/** Die Kompetenzen, die zum Lesen der Filter-Metadaten einer Domain und zum Ausführen von Filterabfragen auf ihr benötigt werden. */
	private static final Map<FilterDomain, Set<BenutzerKompetenz>> READ_KOMPETENZEN_BY_DOMAIN = Map.of(
			FilterDomain.SCHUELER, Set.of(BenutzerKompetenz.SCHUELER_INDIVIDUALDATEN_ANSEHEN)
	);

	private final FilterCategoryServiceFactory filterCategoryServiceFactory;

	private final FilterAttributeServiceFactory filterAttributeServiceFactory;

	private final FilterCatalogServiceFactory filterCatalogServiceFactory;

	private FilterControllerFactory(final FilterCategoryServiceFactory filterCategoryServiceFactory,
			final FilterAttributeServiceFactory filterAttributeServiceFactory,
			final FilterCatalogServiceFactory filterCatalogServiceFactory) {
		this.filterCategoryServiceFactory = filterCategoryServiceFactory;
		this.filterAttributeServiceFactory = filterAttributeServiceFactory;
		this.filterCatalogServiceFactory = filterCatalogServiceFactory;
	}

	private static FilterControllerFactory getNewInstance(final HttpServletRequest request, final Set<BenutzerKompetenz> requiredKompetenzen) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.DEV, requiredKompetenzen.toArray(new BenutzerKompetenz[0]));
		return new FilterControllerFactory(
				FilterCategoryServiceFactory.getNewInstance(),
				FilterAttributeServiceFactory.getNewInstance(),
				FilterCatalogServiceFactory.getNewInstance(KatalogRepositoryFactory.getNewInstance()));
	}

	/**
	 * Erstellt eine Factory-Instanz mit Leseberechtigung.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 * @param domain die Domain, für die Filter-Metadaten gelesen oder Filterabfragen ausgeführt werden sollen
	 *
	 * @return eine {@link FilterControllerFactory}-Instanz mit Leseberechtigung
	 */
	public static FilterControllerFactory withReadAccessByDomain(final HttpServletRequest request, final FilterDomain domain) {
		return getNewInstance(request, READ_KOMPETENZEN_BY_DOMAIN.get(domain));
	}

	/**
	 * Erstellt eine Factory-Instanz mit Leseberechtigung ohne Bezug zu einer Domain. Es ist keine besondere Benutzerkompetenz erforderlich.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine {@link FilterControllerFactory}-Instanz mit Leseberechtigung
	 */
	public static FilterControllerFactory withReadAccess(final HttpServletRequest request) {
		return getNewInstance(request, Set.of(BenutzerKompetenz.KEINE));
	}

	/**
	 * Erzeugt einen neuen {@link FilterCategoryController}.
	 *
	 * @return ein neuer {@link FilterCategoryControllerImpl}
	 */
	public FilterCategoryController getFilterCategoryController() {
		return new FilterCategoryControllerImpl(filterCategoryServiceFactory.getService());
	}

	/**
	 * Erzeugt einen neuen {@link FilterAttributeController}.
	 *
	 * @return ein neuer {@link FilterAttributeControllerImpl}
	 */
	public FilterAttributeController getFilterAttributeController() {
		return new FilterAttributeControllerImpl(filterAttributeServiceFactory.getService());
	}

	/**
	 * Erzeugt einen neuen {@link FilterCatalogController}.
	 *
	 * @return ein neuer {@link FilterCatalogControllerImpl}
	 */
	public FilterCatalogController getFilterCatalogController() {
		return new FilterCatalogControllerImpl(filterCatalogServiceFactory.getService());
	}

	/**
	 * Erzeugt einen neuen {@link FilterQueryController}. Die Repository-Factory wird erst hier angelegt, weil sie die Datenbankverbindung
	 * des aktuellen Requests benötigt, die beim Anlegen dieser Factory aufgebaut wurde.
	 *
	 * @return ein neuer {@link FilterQueryControllerImpl}
	 */
	public FilterQueryController getFilterQueryController() {
		final var serviceFactory = FilterQueryServiceFactory.getNewInstance(FilterQueryRepositoryFactory.getNewInstance());

		return new FilterQueryControllerImpl(serviceFactory.getService());
	}

}
