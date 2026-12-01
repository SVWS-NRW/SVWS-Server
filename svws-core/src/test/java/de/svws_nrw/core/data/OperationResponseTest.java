package de.svws_nrw.core.data;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests für OperationResponse")
class OperationResponseTest {

	@Test
	@DisplayName("neue Instanz ist nicht erfolgreich und hat ein leeres, beschreibbares Log")
	void neueInstanzHatStandardwerte() {
		final var response = new OperationResponse();
		response.log.add("Eintrag");

		assertThat(response.success).isFalse();
		assertThat(response.log).containsExactly("Eintrag");
	}

}
