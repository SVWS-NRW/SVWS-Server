package de.svws_nrw.service.signature;

import java.net.URI;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.svws_nrw.oauth.OAuthHttpClientFactory;
import de.svws_nrw.oauth.config.OAuthResourceType;
import de.svws_nrw.oauth.config.OAuthServerConfigResolver;
import de.svws_nrw.oauth.internal.OAuthDomain;
import de.svws_nrw.service.benutzer.BenutzerServiceFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;

/**
 * Factory zur Erzeugung von {@link SignatureService}-Instanzen.
 */
public final class SignatureServiceFactory {

	private final OAuthHttpClientFactory httpClientFactory;
	private final EigeneSchuleServiceFactory eigeneSchuleServiceFactory;
	private final BenutzerServiceFactory benutzerServiceFactory;
	private final OAuthServerConfigResolver configResolver;

	private SignatureServiceFactory(
			final OAuthHttpClientFactory httpClientFactory,
			final EigeneSchuleServiceFactory eigeneSchuleServiceFactory,
			final BenutzerServiceFactory benutzerServiceFactory,
			final OAuthServerConfigResolver configResolver) {
		this.httpClientFactory = httpClientFactory;
		this.eigeneSchuleServiceFactory = eigeneSchuleServiceFactory;
		this.benutzerServiceFactory = benutzerServiceFactory;
		this.configResolver = configResolver;
	}

	/**
	 * Erzeugt eine neue Instanz der Service-Factory
	 *
	 * @param httpClientFactory            die Factory für HTTP-Clients
	 * @param eigeneSchuleServiceFactory   die Factory für Schule-Services
	 * @param benutzerServiceFactory       die Factory für Benutzer-Services
	 * @param configResolver               löst die Konfiguration externer OAuth-Systeme auf
	 *
	 * @return die neue Factory-Instanz
	 */
	public static SignatureServiceFactory getNewInstance(final OAuthHttpClientFactory httpClientFactory, final EigeneSchuleServiceFactory eigeneSchuleServiceFactory,
			final BenutzerServiceFactory benutzerServiceFactory, final OAuthServerConfigResolver configResolver) {
		return new SignatureServiceFactory(httpClientFactory, eigeneSchuleServiceFactory, benutzerServiceFactory, configResolver);
	}

	/**
	 * Erzeugt einen {@link SignatureService} mit dem angegebenen HTTP-Client und einem konfigurierten {@link ObjectMapper}.
	 * Die URL des Signierdienstes stammt aus der Java-Konfiguration der Resource Server.
	 *
	 * @return eine neue {@link SignatureServiceImpl}-Instanz
	 */
	public SignatureService getSignatureService() {
		final URI signatureServiceUri = configResolver
				.getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_SIGNIERDIENST)
				.getUrl();
		return new SignatureServiceImpl(
				httpClientFactory.getClient(OAuthDomain.IT_NRW),
				eigeneSchuleServiceFactory.getSchuleService(),
				benutzerServiceFactory.getBenutzerKompetenzService(),
				new ObjectMapper(),
				signatureServiceUri
		);
	}
}
