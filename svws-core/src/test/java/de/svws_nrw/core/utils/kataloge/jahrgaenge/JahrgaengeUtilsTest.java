package de.svws_nrw.core.utils.kataloge.jahrgaenge;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;

/**
 * Testet die Prüfungen der Statistik-Jahrgänge in {@link JahrgaengeUtils}.
 */
@DisplayName("JahrgaengeUtils")
class JahrgaengeUtilsTest {

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@ParameterizedTest(name = "{0} -> {1}")
	@CsvSource({ "05, true", "10, true", "04, false", "EF, false", "85, false", "86, false" })
	@DisplayName("istSekI | prüft den ASD-Schlüssel des Jahrgangs, auch bei der Berufspraxisstufe")
	void istSekI(final String schluessel, final boolean expected) {
		assertThat(JahrgaengeUtils.istSekI(schluessel)).isEqualTo(expected);
	}

	@ParameterizedTest(name = "{0} -> {1}")
	@CsvSource({ "EF, true", "Q1, true", "Q2, true", "10, false", "85, false", "86, false" })
	@DisplayName("istGymOb | prüft den ASD-Schlüssel des Jahrgangs, auch bei der Berufspraxisstufe")
	void istGymOb(final String schluessel, final boolean expected) {
		assertThat(JahrgaengeUtils.istGymOb(schluessel)).isEqualTo(expected);
	}

}
