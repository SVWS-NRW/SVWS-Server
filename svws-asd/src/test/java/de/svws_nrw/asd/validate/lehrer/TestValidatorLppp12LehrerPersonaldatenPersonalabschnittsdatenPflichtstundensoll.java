package de.svws_nrw.asd.validate.lehrer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.lehrer.LehrerEinsatzstatus;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;

/**
 * Testklasse für den Validator LehrerStammdaten
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * CoreType: LehrerPersonalabschnittsdaten
 */

@DisplayName("Teste ValidatorLppp12LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll")
class TestValidatorLppp12LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll {

	/** Stammdaten der Schule */
	static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	private static final String TESTDATEN_LPP03 = """
		0,   'B', false
		0,   'A', true
		1.5, 'B', true
		2,   'A', true
		""";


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
	 * Test von ValidatorLppp12LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll
	 *
	 * CoreType: LehrerPersonalabschnittsdaten
	 *
	 * @param pflichtstundensoll der Doublewert für die Stunden (z. B. 27.5)
	 * @param einsatzstatus
	 * @param result     gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorLppp12LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN_LPP03)
	void testValidatorLppp12LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll(final double pflichtstundensoll, final String einsatzstatus,
			final boolean result) {

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorLppp12LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll validator =
				new ValidatorLppp12LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll(
						() -> pflichtstundensoll,
						() -> LehrerEinsatzstatus.data().getWertByBezeichnerOrNull(einsatzstatus),
						kontext);

		assertEquals(result, validator.pruefe());

	}

}
