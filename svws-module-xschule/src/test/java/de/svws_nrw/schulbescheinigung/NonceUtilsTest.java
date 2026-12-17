package de.svws_nrw.schulbescheinigung;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Diese Klasse testet die Klasse NonceUtils")
class NonceUtilsTest {

	@Test
	@DisplayName("generateNonce | Liefert 32 Hex-Zeichen in Kleinschreibung")
	void generateNonce_called_returns32LowercaseHexChars() {
		assertThat(NonceUtils.generateNonce()).matches("[0-9a-f]{32}");
	}

	@Test
	@DisplayName("generateNonce | Zwei Aufrufe liefern unterschiedliche Nonces")
	void generateNonce_calledTwice_returnsDifferentNonces() {
		final var ersterNonce = NonceUtils.generateNonce();
		final var zweiterNonce = NonceUtils.generateNonce();

		assertThat(ersterNonce).isNotEqualTo(zweiterNonce);
	}

}
