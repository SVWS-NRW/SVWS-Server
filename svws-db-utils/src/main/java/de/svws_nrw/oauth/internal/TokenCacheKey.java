package de.svws_nrw.oauth.internal;

import de.svws_nrw.oauth.Schema;
import de.svws_nrw.oauth.config.OAuthResourceType;

/**
 * Schluessel fuer den Token-Cache in {@link CachingTokenProvider}, bestehend aus
 * {@code (schema, domain, resourceType)}. Die Umgebung der externen Systeme gehoert nicht in den
 * Schluessel, sie ist pro Prozess konstant.
 *
 * @param schema       DB-Schema / Mandant
 * @param domain       die OAuth-Domaene
 * @param resourceType die Art des Resource Servers
 */
public record TokenCacheKey(Schema schema, OAuthDomain domain, OAuthResourceType resourceType) {
}
