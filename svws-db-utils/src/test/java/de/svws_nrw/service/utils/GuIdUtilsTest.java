package de.svws_nrw.service.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testklasse für {@link GuIdUtils}.
 */
@DisplayName("GuIdUtils")
class GuIdUtilsTest {

	private static final String GU_ID_PATTERN = "^\\{[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}}$";

	@Test
	@DisplayName("generate | erzeugt eine GU_ID im Format {UUID}")
	void generate_called_returnsUuidInCurlyBraces() {
		final var guId = GuIdUtils.generate();

		assertThat(guId).matches(GU_ID_PATTERN);
	}

}
