package de.svws_nrw.server.jetty;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.server.jetty.SVWSAuthenticator.Credentials;

/**
 * Tests für die Prüfungen des {@link SVWSAuthenticator} vor der eigentlichen Anmeldung.
 */
@DisplayName("SVWSAuthenticator")
class SVWSAuthenticatorTest {

	private static final int PORT = 8443;
	private static final int PORT_PRIVILEGED = 8444;

	private static SVWSKonfiguration config(final boolean hasPrivilegedPort) {
		final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
		when(config.hatPortHTTPPrivilegedAccess()).thenReturn(hasPrivilegedPort);
		if (hasPrivilegedPort) {
			when(config.getPortHTTPPrivilegedAccess()).thenReturn(PORT_PRIVILEGED);
		}
		return config;
	}

	@ParameterizedTest(name = "{0}: normaler Port {1}, privilegierter Port {2}")
	@CsvSource({
			"/api/schema/root/exists/schule, false, true",
			"/api/privileged/config/default/schema/, false, true",
			"/admin/, false, true",
			"/db/schule/schueler/1, true, false",
			"/config/db/schemata, true, true",
			"/status/alive, true, true",
			"/debug/, true, true"
	})
	@DisplayName("Mit eigenem Port für den privilegierten Zugriff sind die Bereiche getrennt")
	void isPortAllowed_withPrivilegedPort_separatesPaths(final String path, final boolean allowed, final boolean allowedPrivileged) {
		final SVWSKonfiguration config = config(true);
		assertThat(SVWSAuthenticator.isPortAllowed(config, path, PORT)).isEqualTo(allowed);
		assertThat(SVWSAuthenticator.isPortAllowed(config, path, PORT_PRIVILEGED)).isEqualTo(allowedPrivileged);
	}

	@Test
	@DisplayName("Ohne eigenen Port sind alle Pfade erreichbar")
	void isPortAllowed_withoutPrivilegedPort_allowsAll() {
		final SVWSKonfiguration config = config(false);
		assertThat(SVWSAuthenticator.isPortAllowed(config, "/api/schema/root/exists/schule", PORT)).isTrue();
		assertThat(SVWSAuthenticator.isPortAllowed(config, "/db/schule/schueler/1", PORT)).isTrue();
	}

	@Test
	@DisplayName("Zugangsdaten werden in der angegebenen Zeichenkodierung gelesen, das Kennwort darf Doppelpunkte enthalten")
	void decodeCredentials_validHeader_returnsCredentials() {
		final String text = "Müller:a:b";
		for (final Charset charset : new Charset[] { StandardCharsets.UTF_8, StandardCharsets.ISO_8859_1 }) {
			final String header = "Basic " + Base64.getEncoder().encodeToString(text.getBytes(charset));
			assertThat(SVWSAuthenticator.decodeCredentials(header, charset)).isEqualTo(new Credentials("Müller", "a:b"));
		}
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", "Basic", "Basic ", "Basic %%%", "Basic !!!=", "Basic YQ==", "Basic OmE=", "Bearer YTpi" })
	@DisplayName("Fehlende oder ungültige Zugangsdaten führen nicht zu einer Exception")
	void decodeCredentials_invalidHeader_returnsNone(final String header) {
		assertThat(SVWSAuthenticator.decodeCredentials(header, StandardCharsets.UTF_8)).isEqualTo(Credentials.NONE);
	}

	@Test
	@DisplayName("Die Textdarstellung enthält das Kennwort nicht")
	void credentialsToString_doesNotContainPassword() {
		assertThat(new Credentials("Admin", "geheim").toString()).doesNotContain("geheim");
	}

}
