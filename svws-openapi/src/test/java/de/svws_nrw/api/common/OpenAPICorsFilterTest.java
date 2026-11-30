package de.svws_nrw.api.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

/**
 * Tests für die CORS-Header der Antworten.
 */
@DisplayName("OpenAPICorsFilter")
class OpenAPICorsFilterTest {

	/**
	 * Führt den Filter mit der angegebenen Konfiguration aus.
	 *
	 * @param useCORS   gibt an, ob die CORS-Header verwendet werden
	 *
	 * @return die Header der Antwort
	 *
	 * @throws IOException   falls der Filter einen Fehler meldet
	 */
	private static MultivaluedMap<String, Object> filter(final boolean useCORS) throws IOException {
		final MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
		final ContainerResponseContext response = mock(ContainerResponseContext.class);
		when(response.getHeaders()).thenReturn(headers);
		try (MockedStatic<SVWSKonfiguration> konfiguration = mockStatic(SVWSKonfiguration.class)) {
			final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
			when(config.useCORSHeader()).thenReturn(useCORS);
			konfiguration.when(SVWSKonfiguration::get).thenReturn(config);
			new OpenAPICorsFilter().filter(mock(ContainerRequestContext.class), response);
		}
		return headers;
	}

	@Test
	@DisplayName("filter | erlaubt den Header Content-Encoding, den der Upload der Schuldatei mit gzip sendet, sonst blockiert der Browser den Preflight")
	void filter_allowsContentEncoding() throws IOException {
		final MultivaluedMap<String, Object> headers = filter(true);

		assertThat(headers.getFirst("Access-Control-Allow-Headers").toString().split(",\\s*"))
				.contains("origin", "content-type", "accept", "authorization", "content-encoding");
	}

	@Test
	@DisplayName("ALLOWED_HEADERS | enthält content-encoding, die Konstante nutzt auch SVWSAuthenticator für die Antworten bei fehlgeschlagener Anmeldung")
	void allowedHeaders_containContentEncoding() {
		assertThat(OpenAPICorsFilter.ALLOWED_HEADERS).contains("content-encoding");
	}

	@Test
	@DisplayName("filter | setzt ohne die Konfiguration keine CORS-Header")
	void filter_withoutCors() throws IOException {
		assertThat(filter(false)).isEmpty();
	}

}
