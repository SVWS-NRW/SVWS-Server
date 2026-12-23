package de.svws_nrw.core.utils.kataloge.jahrgaenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.jahrgang.JahrgangsDaten;

/**
 * Testet die Prüfungen der Statistik-Jahrgänge und den Comparator in {@link JahrgaengeUtils}.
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

	private static JahrgangsDaten createJahrgang(final long id, final int sortierung, final String kuerzel, final String bezeichnung) {
		final JahrgangsDaten jahrgang = new JahrgangsDaten();
		jahrgang.id = id;
		jahrgang.sortierung = sortierung;
		jahrgang.kuerzel = kuerzel;
		jahrgang.bezeichnung = bezeichnung;
		return jahrgang;
	}

	@Test
	@DisplayName("comparator | sortiert nach Sortierung, Kürzel, Bezeichnung und ID, fehlende Kürzel und Bezeichnungen werden übersprungen")
	void comparator() {
		final List<JahrgangsDaten> list = new ArrayList<>(List.of(
				createJahrgang(6, 2, "06", "Jahrgang 6"),
				createJahrgang(5, 1, "05", "Jahrgang 5b"),
				createJahrgang(4, 1, "05", "Jahrgang 5a"),
				createJahrgang(3, 1, "04", "Jahrgang 4"),
				createJahrgang(2, 0, null, null),
				createJahrgang(1, 0, null, null)));
		list.sort(JahrgaengeUtils.comparator);
		assertThat(list).extracting(j -> j.id).containsExactly(1L, 2L, 3L, 4L, 5L, 6L);
	}

}
