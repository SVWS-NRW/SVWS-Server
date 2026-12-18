package de.svws_nrw.asd.validate.schule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;

/**
 * Testklasse für ValidatorAss00SchuleStammdatenSchulform
 *
 * Testdaten 1: de/svws_nrw/asd/validate/schule/Testdaten_001_SchuleStammdaten.json
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 *
 * CoreType: SchuleStammdaten
 */
@DisplayName("Teste ValidatorAss00SchuleStammdatenSchulform")
class TestValidatorAss00SchuleStammdatenSchulform {

	/** Statistikdaten der Schule*/
	static final StatistikGesamt testdaten =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	private static final String TESTDATEN = """
			'GY'  , true
			null  , false
			'  '  , false
			''    , false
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
	 * Test von ValidatorAss00SchuleStammdatenSchulform mit validen Daten
	 *
	 * @param schulform 	die Schulform
	 * @param result     	gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("TestValidatorAss00SchuleStammdatenSchulform: Test mit gültigen Daten auf TRUE")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })

	void testValidatorAss00SchuleStammdatenSchulform(final String schulform, final boolean result) {

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten.schule.schulform),
						testdaten.schule.abschnitte, testdaten.schule.idSchuljahresabschnitt, true);
		final ValidatorAss00SchuleStammdatenSchulform validator = new ValidatorAss00SchuleStammdatenSchulform(() -> schulform, kontext);

		assertEquals(result, validator.pruefe());
	}



}
