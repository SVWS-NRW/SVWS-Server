package de.svws_nrw.data.gost;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Prüft die Bestimmung der Kursnummer aus der Kurzbezeichnung eines Kurses bei der Restaurierung einer Blockung.
 */
@DisplayName("Kursplanung: Kursnummer beim Restaurieren einer Blockung")
class DataGostBlockungsdatenKursnummerTest {

	@ParameterizedTest(name = "{0} -> {1}")
	@CsvSource({
			"D-GK1, 1",
			"D-GK2, 2",
			"D-GK12, 12",
			"M-LK2-ABC, 2",
			"S0-GK1, 1",
			"S0-GK3, 3",
			"D-GK, 1",
			"'', 1"
	})
	@DisplayName("Die letzte Ziffernfolge ist die Kursnummer, ohne Ziffern ist es die 1")
	void letzteZiffernfolge(final String kurzBez, final int kursnummer) {
		assertThat(DataGostBlockungsdaten.getKursnummerFromKurzBez(kurzBez)).isEqualTo(kursnummer);
	}

	@ParameterizedTest(name = "{0}")
	@CsvSource({ "Q1_S0XX", "S0", "S0-GK", "D-GK0" })
	@DisplayName("Eine 0 ist keine gültige Kursnummer und wird durch die 1 ersetzt")
	void nullWirdErsetzt(final String kurzBez) {
		assertThat(DataGostBlockungsdaten.getKursnummerFromKurzBez(kurzBez)).isEqualTo(1);
	}

}
