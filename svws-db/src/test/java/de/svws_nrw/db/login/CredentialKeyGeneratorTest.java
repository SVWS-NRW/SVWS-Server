package de.svws_nrw.db.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests für {@link CredentialKeyGenerator}.
 */
@DisplayName("CredentialKeyGenerator")
class CredentialKeyGeneratorTest {

	private static final byte[] CREDENTIALS = "Lehrer:geheim".getBytes(StandardCharsets.UTF_8);

	@Test
	@DisplayName("Gleiche Bytes ergeben innerhalb einer Instanz denselben Schlüssel")
	void compute_returnsSameKey_whenBytesEqual() {
		final CredentialKeyGenerator generator = new CredentialKeyGenerator();
		assertEquals(generator.compute(CREDENTIALS), generator.compute(CREDENTIALS.clone()));
	}

	@Test
	@DisplayName("Andere Bytes ergeben einen anderen Schlüssel, auch bei gleichem Text in anderer Kodierung")
	void compute_returnsDifferentKey_whenBytesDiffer() {
		final CredentialKeyGenerator generator = new CredentialKeyGenerator();
		assertNotEquals(generator.compute(CREDENTIALS), generator.compute("Lehrer:geheim2".getBytes(StandardCharsets.UTF_8)));
		final String text = "Lehrer:gehäim";
		assertNotEquals(generator.compute(text.getBytes(StandardCharsets.UTF_8)), generator.compute(text.getBytes(StandardCharsets.ISO_8859_1)));
	}

	@Test
	@DisplayName("Eine neue Instanz (z.B. nach einem Neustart) ergibt einen anderen Schlüssel")
	void compute_returnsDifferentKey_whenNewInstance() {
		assertNotEquals(new CredentialKeyGenerator().compute(CREDENTIALS), new CredentialKeyGenerator().compute(CREDENTIALS));
	}

	@Test
	@DisplayName("Der Schlüssel enthält die Zugangsdaten nicht im Klartext oder als Base64")
	void compute_returnsKeyWithoutPlainCredentials() {
		final String key = new CredentialKeyGenerator().compute(CREDENTIALS);
		assertFalse(key.contains("geheim"));
		assertFalse(key.contains(Base64.getEncoder().encodeToString(CREDENTIALS)));
		assertFalse(key.contains(Base64.getUrlEncoder().withoutPadding().encodeToString(CREDENTIALS)));
		assertEquals(43, key.length()); // 256 Bit als Base64url ohne Padding
	}

	@Test
	@DisplayName("Leere oder fehlende Zugangsdaten ergeben keinen Schlüssel")
	void compute_returnsNull_whenCredentialsEmptyOrMissing() {
		final CredentialKeyGenerator generator = new CredentialKeyGenerator();
		assertNull(generator.compute(null));
		assertNull(generator.compute(new byte[0]));
	}

}
