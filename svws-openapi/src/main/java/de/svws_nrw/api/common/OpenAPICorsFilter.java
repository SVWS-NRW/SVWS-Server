package de.svws_nrw.api.common;

import java.io.IOException;

import de.svws_nrw.config.SVWSKonfiguration;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.MultivaluedMap;

/**
 * Implementiert einen Filter, um HTTP-Requests zu prüfen und HTTP-Responses zu erweitern.
 */
public final class OpenAPICorsFilter implements ContainerResponseFilter, ContainerRequestFilter {

	/**
	 * Die Header, die bei einer Anfrage von einem anderen Origin erlaubt sind. Content-Encoding wird für den Upload der Schuldatei benötigt, den der Client
	 * mit gzip komprimiert sendet, ohne diesen Eintrag blockiert der Browser die Anfrage bereits beim Preflight.
	 */
	public static final String ALLOWED_HEADERS = "origin, content-type, accept, authorization, content-encoding";


	/**
	 * Leerer Standardkonstruktor.
	 */
	public OpenAPICorsFilter() {
		// leer
	}

	@Override
	public void filter(final ContainerRequestContext requestContext) throws IOException {
//		MultivaluedMap<String, String> headers = requestContext.getHeaders();
//		System.out.println("INCOMING: " + requestContext.getUriInfo().getPath());
//		headers.add("Access-Control-Request-Method", null);
//		headers.add("Access-Control-Request-Headers", null);
//		System.out.println("...");
	}

	@Override
	public void filter(final ContainerRequestContext requestContext, final ContainerResponseContext responseContext)
			throws IOException {
		if (SVWSKonfiguration.get().useCORSHeader()) {
			final int _ACCESS_CONTROL_MAX_AGE_IN_SECONDS = 12 * 60 * 60;
			final MultivaluedMap<String, Object> headers = responseContext.getHeaders();
			headers.add("Access-Control-Allow-Origin", "*");
			headers.add("Access-Control-Allow-Headers", ALLOWED_HEADERS);
			headers.add("Access-Control-Allow-Credentials", "true");
			headers.add("Access-Control-Allow-Methods", "GET, POST, PATCH, PUT, DELETE, OPTIONS, HEAD");
			headers.add("Access-Control-Max-Age", _ACCESS_CONTROL_MAX_AGE_IN_SECONDS);
			headers.add("Access-Control-Expose-Headers", "Content-Disposition");
		}
	}

}
