package de.svws_nrw.service.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;

/**
 * Testet die Umrechnung zwischen dem Schlüssel und der Katalog-ID einer bilingualen Sachfachsprache.
 */
class BilingualeSpracheUtilsTest {

	private static final int SCHULJAHR = 2025;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@ParameterizedTest
	@CsvSource({ "2018, E, 1000", "2022, E, 1000", "2023, E, 1001", "2025, F, 2001" })
	@DisplayName("mapSchluesselToId: Der Schlüssel wird abhängig vom Schuljahr in die ID des Katalogeintrags umgerechnet")
	void mapSchluesselToIdAbhaengigVomSchuljahr(final int schuljahr, final String schluessel, final long expectedId) {
		final var result = BilingualeSpracheUtils.mapSchluesselToId(schluessel, schuljahr);

		assertThat(result).isEqualTo(expectedId);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", " ", "D", "X" })
	@DisplayName("mapSchluesselToId: Ohne passenden Katalogeintrag wird null geliefert")
	void mapSchluesselToIdOhneKatalogeintrag(final String schluessel) {
		final var result = BilingualeSpracheUtils.mapSchluesselToId(schluessel, SCHULJAHR);

		assertThat(result).isNull();
	}

}
