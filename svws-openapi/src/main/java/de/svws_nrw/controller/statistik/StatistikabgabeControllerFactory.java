package de.svws_nrw.controller.statistik;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.oauth.OAuthHttpClientFactory;
import de.svws_nrw.oauth.config.OAuthServerConfigResolver;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import de.svws_nrw.service.statistik.StatistikabgabeServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Factory zur Erzeugung des {@link StatistikabgabeController}. Hier erfolgen die Authentifizierung und der Aufbau der DB-Verbindung.
 */
public final class StatistikabgabeControllerFactory {

	private final StatistikabgabeServiceFactory statistikabgabeServiceFactory;

	private StatistikabgabeControllerFactory(final StatistikabgabeServiceFactory statistikabgabeServiceFactory) {
		this.statistikabgabeServiceFactory = statistikabgabeServiceFactory;
	}

	private static StatistikabgabeControllerFactory getNewInstance(final HttpServletRequest request, final BenutzerKompetenz benutzerKompetenz) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, benutzerKompetenz);
		final var eigeneSchuleServiceFactory = EigeneSchuleServiceFactory.getNewInstance(EigeneSchuleRepositoryFactory.getNewInstance());
		final var serviceFactory = StatistikabgabeServiceFactory.getNewInstance(
				OAuthHttpClientFactory.getNewInstance(),
				eigeneSchuleServiceFactory,
				OAuthServerConfigResolver.getNewInstance());
		return new StatistikabgabeControllerFactory(serviceFactory);
	}

	/**
	 * Erzeugt eine Factory für Schreibzugriffe. Die Statistikabgabe erfordert die Kompetenz IT_NRW_STATISTIKABGABE.
	 *
	 * @param request   die HTTP-Anfrage
	 *
	 * @return die neue Factory
	 */
	public static StatistikabgabeControllerFactory withWriteAccess(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.IT_NRW_STATISTIKABGABE);
	}

	/**
	 * Erzeugt einen neuen {@link StatistikabgabeController}.
	 *
	 * @return der neue Controller
	 */
	public StatistikabgabeController getStatistikabgabeController() {
		return new StatistikabgabeController(statistikabgabeServiceFactory.getStatistikabgabeService());
	}

}
