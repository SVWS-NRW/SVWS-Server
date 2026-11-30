package de.svws_nrw.asd.validate.lehrer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.lehrer.LehrerBeschaeftigungsart;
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

@DisplayName("Teste ValidatorLppp11LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll")
class TestValidatorLppp11LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll {

	/** Stammdaten der Schule */
	static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	private static final String TESTDATEN = """
			0.0,   'X', 'wr'  , false
			0.0,   'X', 'XX'  , false
			0.0,   'A', 'WV'  , true
			0.0,   'X', 'WT'  , true
			0.0,   'A', 'WV'  , true
			0.0,   'A', 'WT'  , true
			1.5,   'A', 'WT'  , true
			0.0,   'A', 'XX'  , true
			0.0,  null, 'WT'  , true
			0.0,   'A', null  , true
			0.0,   'X', null  , false
			0.0,  null, 'XX'  , false
			0.0,  null, null  , false
			2.0,   'X', 'XX'  , true
			2.0,   'X', 'wr'  , true
			1,     'X', null  , true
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
	 * Test von ValidatorLppp11LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll
	 *
	 * CoreType: LehrerPersonalabschnittsdaten
	 *
	 * @param pflichtstundensoll der Doublewert für die Stunden (z. B. 27.5)
	 * @param einsatzstatus
	 * @param beschaeftigungsart
	 * @param result     gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorLppp11LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorLppp11LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll(final double pflichtstundensoll, final String einsatzstatus, final String beschaeftigungsart,
			final boolean result) {

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorLppp11LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll validator =
				new ValidatorLppp11LehrerPersonaldatenPersonalabschnittsdatenPflichtstundensoll(
						() -> pflichtstundensoll,
						() -> LehrerEinsatzstatus.data().getWertByBezeichnerOrNull(einsatzstatus),
						() -> LehrerBeschaeftigungsart.data().getWertByBezeichnerOrNull(beschaeftigungsart),
						kontext);

		assertEquals(result, validator.pruefe());

	}

}
