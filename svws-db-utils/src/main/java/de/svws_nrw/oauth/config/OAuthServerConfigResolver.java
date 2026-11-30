package de.svws_nrw.oauth.config;

import java.util.Objects;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.oauth.internal.OAuthDomain;
import jakarta.ws.rs.core.Response;

/**
 * Löst die Konfiguration externer OAuth-Systeme (Resource Server und Token Server) für eine feste
 * {@link OAuthEnvironment Umgebung} auf.
 *
 * <p>Die Umgebung ist pro Prozess konstant und wird deshalb im Konstruktor übergeben. Fehlt ein Eintrag in der
 * Java-Konfiguration ({@link OAuthResourceServerConfig}, {@link OAuthTokenServerConfig}), wird eine
 * {@link ApiOperationException} mit Status 500 geworfen.</p>
 */
public final class OAuthServerConfigResolver {

	private static final String RESOURCE_SERVER_NOT_FOUND =
			"Keine OAuth-Konfiguration für den Resource Server vorhanden (Domäne: %s, Umgebung: %s, Ressource: %s).";
	private static final String TOKEN_SERVER_NOT_FOUND =
			"Keine OAuth-Konfiguration für den Token Server vorhanden (Domäne: %s, Umgebung: %s).";

	private final OAuthEnvironment environment;

	/**
	 * Erstellt einen Resolver für die angegebene Umgebung.
	 *
	 * @param environment   die Umgebung der externen Systeme, für die die Konfiguration aufgelöst wird
	 */
	public OAuthServerConfigResolver(final OAuthEnvironment environment) {
		this.environment = Objects.requireNonNull(environment);
	}

	/**
	 * Erzeugt einen Resolver für die Umgebung, die sich aus dem Server-Modus der {@link SVWSKonfiguration} ergibt.
	 *
	 * @return der neue Resolver
	 */
	public static OAuthServerConfigResolver getNewInstance() {
		return new OAuthServerConfigResolver(OAuthEnvironment.of(SVWSKonfiguration.get().getServerMode()));
	}

	/**
	 * Liefert die Konfiguration des Resource Servers zur Domäne und zum Ressourcentyp in der Umgebung dieses Resolvers.
	 *
	 * @param domain         die OAuth-Domäne
	 * @param resourceType   die Art des Resource Servers
	 *
	 * @return die Konfiguration des Resource Servers
	 */
	public OAuthResourceServerConfig getResourceServer(final OAuthDomain domain, final OAuthResourceType resourceType) {
		return OAuthResourceServerConfig.find(domain, environment, resourceType)
				.orElseThrow(() -> new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR,
						RESOURCE_SERVER_NOT_FOUND.formatted(domain, environment, resourceType)));
	}

	/**
	 * Liefert die Konfiguration des Token Servers zur Domäne in der Umgebung dieses Resolvers.
	 *
	 * @param domain   die OAuth-Domäne
	 *
	 * @return die Konfiguration des Token Servers
	 */
	public OAuthTokenServerConfig getTokenServer(final OAuthDomain domain) {
		return OAuthTokenServerConfig.find(domain, environment)
				.orElseThrow(() -> new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR,
						TOKEN_SERVER_NOT_FOUND.formatted(domain, environment)));
	}

}
