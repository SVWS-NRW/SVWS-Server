package de.svws_nrw.server.jetty;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests für {@link SVWSLoginService#credentialBytes(String, String, String)}: Die Bytes des Basic-Headers werden
 * nur geliefert, wenn sie zu den tatsächlich geprüften Zugangsdaten gehören.
 */
@DisplayName("SVWSLoginService.credentialBytes")
class SVWSLoginServiceTest {

	private static final String USERNAME = "Müller";
	private static final String PASSWORD = "Kennwört";

	private static byte[] bytes(final String text, final Charset charset) {
		return text.getBytes(charset);
	}

	private static String basicHeader(final byte[] bytes) {
		return "Basic " + Base64.getEncoder().encodeToString(bytes);
	}

	@Test
	@DisplayName("UTF-8-kodierte Zugangsdaten werden geliefert")
	void credentialBytes_returnsBytes_whenUtf8EncodedCredentialsMatch() {
		final byte[] expected = bytes(USERNAME + ":" + PASSWORD, StandardCharsets.UTF_8);
		assertThat(SVWSLoginService.credentialBytes(basicHeader(expected), USERNAME, PASSWORD)).containsExactly(expected);
	}

	@Test
	@DisplayName("ISO-8859-1-kodierte Zugangsdaten (z. B. von Schild 3) werden geliefert")
	void credentialBytes_returnsBytes_whenIso88591EncodedCredentialsMatch() {
		final byte[] expected = bytes(USERNAME + ":" + PASSWORD, StandardCharsets.ISO_8859_1);
		assertThat(SVWSLoginService.credentialBytes(basicHeader(expected), USERNAME, PASSWORD)).containsExactly(expected);
	}

	@Test
	@DisplayName("Das Schema wird ohne Beachtung der Groß- und Kleinschreibung erkannt")
	void credentialBytes_returnsBytes_whenSchemeIsUpperCase() {
		final byte[] expected = bytes(USERNAME + ":" + PASSWORD, StandardCharsets.UTF_8);
		final String header = "BASIC " + Base64.getEncoder().encodeToString(expected);
		assertThat(SVWSLoginService.credentialBytes(header, USERNAME, PASSWORD)).containsExactly(expected);
	}

	@Test
	@DisplayName("Abweichende Zugangsdaten liefern ein leeres Array")
	void credentialBytes_returnsEmpty_whenCredentialsDiffer() {
		final String header = basicHeader(bytes(USERNAME + ":" + PASSWORD, StandardCharsets.UTF_8));
		assertThat(SVWSLoginService.credentialBytes(header, USERNAME, "anderes")).isEmpty();
		assertThat(SVWSLoginService.credentialBytes(header, "Anderer", PASSWORD)).isEmpty();
	}

	@Test
	@DisplayName("Ein fehlender Header oder Benutzername liefert ein leeres Array")
	void credentialBytes_returnsEmpty_whenHeaderOrUsernameMissing() {
		final String header = basicHeader(bytes(USERNAME + ":" + PASSWORD, StandardCharsets.UTF_8));
		assertThat(SVWSLoginService.credentialBytes(null, USERNAME, PASSWORD)).isEmpty();
		assertThat(SVWSLoginService.credentialBytes(header, null, PASSWORD)).isEmpty();
		assertThat(SVWSLoginService.credentialBytes(header, "", PASSWORD)).isEmpty();
	}

	@Test
	@DisplayName("Ein fehlerhafter Header liefert ein leeres Array")
	void credentialBytes_returnsEmpty_whenHeaderMalformed() {
		final String base64 = Base64.getEncoder().encodeToString(bytes(USERNAME + ":" + PASSWORD, StandardCharsets.UTF_8));
		assertThat(SVWSLoginService.credentialBytes("Bearer " + base64, USERNAME, PASSWORD)).isEmpty();
		assertThat(SVWSLoginService.credentialBytes("Basic", USERNAME, PASSWORD)).isEmpty();
		assertThat(SVWSLoginService.credentialBytes(" " + base64, USERNAME, PASSWORD)).isEmpty();
		assertThat(SVWSLoginService.credentialBytes("Basic kein-base64!", USERNAME, PASSWORD)).isEmpty();
	}

}
