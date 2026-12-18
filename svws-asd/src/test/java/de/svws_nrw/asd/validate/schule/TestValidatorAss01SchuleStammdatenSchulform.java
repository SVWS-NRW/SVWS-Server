package de.svws_nrw.asd.validate.schule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.CoreTypeException;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;

/**
 * Testklasse für ValidatorAss01SchuleStammdatenSchulform
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 *
 * CoreType: SchuleStammdaten
 */
@DisplayName("Teste ValidatorAss01SchuleStammdatenSchulform")
class TestValidatorAss01SchuleStammdatenSchulform {

	/** Statistikdaten der Schule*/
	static final StatistikGesamt testdaten =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	private static final String TESTDATEN = """
				SF, EXPECTED
			    ??, false
				G , true
				H , true
				V , true
				S , true
				R , true
				PS, true
				SK, true
				GE, true
				FW, true
				GY, true
				WB, true
				BK, true
				SG, true
				SB, true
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
	 * Diese Methode erlaubt das Setzen der gewünschten Werte für den Test im CoreType LehrerPersonalabschnittsdaten
	 *
	 * @param schulform - die Schulform
	 */
	void setzeTestdaten(final String schulform) {
		testdaten.schule.schulform = schulform;
	}

	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN)
	@DisplayName("TestValidatorAss01SchuleStammdatenSchulform: Test mit gültigen Schulformen auf TRUE")

	void testValidatorSchuleStammdatenSchulform_returns_TRUE_if_gueltige_Schulform(final String schulform,
			final boolean result) {

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten.schule.schulform),
						testdaten.schule.abschnitte, testdaten.schule.idSchuljahresabschnitt, true);

		final ValidatorAss01SchuleStammdatenSchulform validator = new ValidatorAss01SchuleStammdatenSchulform(() -> schulform, kontext);

		assertEquals(result, validator.pruefe());
	}


	/**
	 * Test von ValidatorAss01SchuleStammdatenSchulform mit validen Daten
	 *
	 * CoreType: SchuleStammdaten
	 * Testfall: Daten zulässig
	 * Ergebnis: Validator soll TRUE liefern
	 */
	@Test
	@DisplayName("TestValidatorAss01SchuleStammdatenSchulform: Test mit gültigen Daten auf TRUE")
	void testValidatorAss01SchuleStammdatenSchulform() {
		// Testdaten setzen gültig
		setzeTestdaten("GY");

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten.schule.schulform),
						testdaten.schule.abschnitte, testdaten.schule.idSchuljahresabschnitt, true);
		final ValidatorAss01SchuleStammdatenSchulform validator = new ValidatorAss01SchuleStammdatenSchulform(() -> "GY", kontext);
		assertEquals(true, validator.pruefe());
	}

	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = """
				SF
				??
				XY
			""")
	@DisplayName("TestValidatorAss01SchuleStammdatenSchulform: Test mit nichtexistenten Schulformen auf Werfen der CoreTypeException")
	void testValidatorAss01SchuleStammdatenSchulform_returns_false_and_Exception_if_Schulform_NOT_existent(
			final String schulform) {
		// Testdaten setzen ...
		setzeTestdaten(schulform);

		// Erzeuge den Kontext für die Validierung ...
		// Wir erwarten eine CoreTypeException bei der Initialisierung des Kontextes.
		try {
			final ValidatorKontext kontext =
					new ValidatorKontext(testdaten.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten.schule.schulform),
							testdaten.schule.abschnitte, testdaten.schule.idSchuljahresabschnitt, true);
		} catch (final Exception e) {
			assertEquals(CoreTypeException.class, e.getClass());
		}
	}

	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = """
				SF  , COMMENT
				null, 'null'
				''  , 'empty'
				' ' , 'blank'
			""")
	@DisplayName("TestValidatorAss01SchuleStammdatenSchulform: Test mit NULL, EMPTY und BLANK auf Werfen der CoreTypeException")
	void testValidatorAss01SchuleStammdatenSchulform_returns_FALSE_if_Schulform_NULL_Empty_OR_Blank(final String schulform,
			final String comment) {
		// Testdaten setzen ...
		setzeTestdaten(schulform);

		// Erzeuge den Kontext für die Validierung ...
		// Wir erwarten eine CoreTypeException bei der Initialisierung des Kontextes.
		try {
			final ValidatorKontext kontext =
					new ValidatorKontext(testdaten.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten.schule.schulform),
							testdaten.schule.abschnitte, testdaten.schule.idSchuljahresabschnitt, true);
		} catch (final Exception e) {
			assertEquals(CoreTypeException.class, e.getClass());
		}
	}

}
