package de.svws_nrw.service.statistik;

import java.net.URI;
import java.time.Clock;
import java.time.ZoneId;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.svws_nrw.oauth.OAuthHttpClientFactory;
import de.svws_nrw.oauth.config.OAuthResourceType;
import de.svws_nrw.oauth.config.OAuthServerConfigResolver;
import de.svws_nrw.oauth.internal.OAuthDomain;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;

/**
 * Factory zur Erzeugung von {@link StatistikabgabeService}-Instanzen.
 */
public final class StatistikabgabeServiceFactory {

	private final OAuthHttpClientFactory httpClientFactory;
	private final EigeneSchuleServiceFactory eigeneSchuleServiceFactory;
	private final OAuthServerConfigResolver configResolver;

	private StatistikabgabeServiceFactory(
			final OAuthHttpClientFactory httpClientFactory,
			final EigeneSchuleServiceFactory eigeneSchuleServiceFactory,
			final OAuthServerConfigResolver configResolver) {
		this.httpClientFactory = httpClientFactory;
		this.eigeneSchuleServiceFactory = eigeneSchuleServiceFactory;
		this.configResolver = configResolver;
	}

	/**
	 * Erzeugt eine neue Instanz der Service-Factory.
	 *
	 * @param httpClientFactory            die Factory für OAuth-HTTP-Clients
	 * @param eigeneSchuleServiceFactory   die Factory für den Service der eigenen Schule
	 * @param configResolver               der Resolver für die OAuth-Konfiguration
	 *
	 * @return die neue Factory-Instanz
	 */
	public static StatistikabgabeServiceFactory getNewInstance(
			final OAuthHttpClientFactory httpClientFactory,
			final EigeneSchuleServiceFactory eigeneSchuleServiceFactory,
			final OAuthServerConfigResolver configResolver) {
		return new StatistikabgabeServiceFactory(httpClientFactory, eigeneSchuleServiceFactory, configResolver);
	}

	/**
	 * Erzeugt einen neuen {@link StatistikabgabeService}.
	 *
	 * @return der neue Service
	 */
	public StatistikabgabeService getStatistikabgabeService() {
		final var uri = getUriDokument();
		final var client = new StatistikabgabeClient(httpClientFactory.getClient(OAuthDomain.IT_NRW), uri, new ObjectMapper());
		final Clock clock = Clock.system(ZoneId.of("Europe/Berlin"));
		return new StatistikabgabeService(client, eigeneSchuleServiceFactory.getSchuleService(), clock);
	}

	private URI getUriDokument() {
		return configResolver
				.getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_STATISTIKABGABE)
				.getUrl();
	}

}
