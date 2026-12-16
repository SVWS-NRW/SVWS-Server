package de.svws_nrw.asd.types.schule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;

/**
 * Diese Klasse stellt JUnit-Tests für den Core-Type {@link Schulgliederung}
 * zur Verfügung.
 */
@DisplayName("Teste den Core-Type Schulgliederung")
class TestSchulgliederung {

	/**
	 * Initialisiert die Core-Types, damit die Tests ausgeführt werden können.
	 * Beim Laden der Core-Type-Daten werden die JSON-Dateien auf Plausibilität
	 * geprüft.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}


	/**
	 * Test des CoreTypes Schulgliederung
	 *
	 * CoreType: Schulgliederung
	 * Testfall: Prüft die Anzahl der möglichen Werte
	 * Ergebnis: Erwartete Anzahl - 92, 63
	 */
	@Test
	@DisplayName("Teste CoreType Schulgliederung: Anzahl der vorhandenen Werte.")
    void testSchulgliederung_AnzahlEintraege() {
    	assertEquals(92, Schulgliederung.data().getWerte().size());
    	assertEquals(63, Schulgliederung.data().getWerteBySchuljahr(2023).size());
    }


	/**
	 * Prüft die Ermittlung der Schulgliederung anhand des Schlüssels mit Rückfall auf die Standard-Gliederung der Schulform.
	 *
	 * @param schuljahr            das Schuljahr
	 * @param schulform            das Kürzel der Schulform
	 * @param schluessel           der Schlüssel der Schulgliederung oder null
	 * @param erwarteterSchluessel der Schlüssel der erwarteten Schulgliederung oder null
	 */
	@ParameterizedTest(name = "{0} {1} \"{2}\" -> {3}")
	@DisplayName("getBySchuljahrAndSchulformAndSchluesselOrDefault: Schlüssel oder Standard-Gliederung der Schulform")
	@CsvSource(nullValues = "null", value = {
		"2025, GY, GY9, GY9",     // zulässiger Schlüssel
		"2025, GY, null, ***",    // kein Schlüssel -> Standard-Gliederung
		"2025, GY, XYZ, ***",     // unbekannter Schlüssel -> Standard-Gliederung
		"2025, GY, A01, ***",     // Schlüssel einer anderen Schulform -> Standard-Gliederung
		"2023, GE, GY8, GY8",     // bis 2023 bei der Gesamtschule zulässig
		"2025, GE, GY8, ***",     // ab 2024 bei der Gesamtschule nicht mehr zulässig -> Standard-Gliederung
		"2025, BK, A01, A01",     // zulässiger Schlüssel beim Berufskolleg
		"2025, BK, null, null",   // Schulform ohne Standard-Gliederung
		"2025, BK, GY9, null",    // unzulässiger Schlüssel bei Schulform ohne Standard-Gliederung
	})
	void testGetBySchuljahrAndSchulformAndSchluesselOrDefault(final int schuljahr, final String schulform, final String schluessel,
			final String erwarteterSchluessel) {
		final Schulgliederung gliederung = Schulgliederung.getBySchuljahrAndSchulformAndSchluesselOrDefault(schuljahr,
				Schulform.data().getWertByKuerzel(schulform), schluessel);
		assertEquals(erwarteterSchluessel, (gliederung == null) ? null : gliederung.daten(schuljahr).schluessel);
	}

}
