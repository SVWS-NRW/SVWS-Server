package de.svws_nrw.oauth;

import de.svws_nrw.oauth.config.OAuthResourceType;
import de.svws_nrw.oauth.internal.AccessToken;
import de.svws_nrw.oauth.internal.OAuthDomain;

/**
 * Die einzige Abstraktion, die Services sehen.
 * Services kennen weder Credentials noch Flow noch Cache.
 */
public interface TokenProvider {

	/**
	 * Liefert ein gueltiges Token fuer (schema, domain, resourceType).
	 *
	 * @param schema       Schema
	 * @param domain       die OAuth-Domaene
	 * @param resourceType die Art des Resource Servers; bestimmt ueber die Konfiguration den Scope
	 *
	 * @return aufgelöstes {@link AccessToken}
	 */
	AccessToken getToken(Schema schema, OAuthDomain domain, OAuthResourceType resourceType);

	/** Invalidiert das gecachte Token (z.B. nach einem 401).
	 *
	 * @param schema       Schema
	 * @param domain       die OAuth-Domaene
	 * @param resourceType die Art des Resource Servers
	 */
	void invalidate(Schema schema, OAuthDomain domain, OAuthResourceType resourceType);
}
