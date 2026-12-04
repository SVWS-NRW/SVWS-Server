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
 * <p> Testklasse für den Validator
 * <ul>
 *   <li> {@link ValidatorAsg02SchuleStammdatenGebundenerGanztag},
 * </ul>
 * </p>
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 *
 * CoreType: SchuleStammdaten
 */
@DisplayName("Tests ValidatorAsg02SchuleStammdatenGebundenerGanztag")
class TestValidatorAsg02SchuleStammdatenGebundenerGanztag {

	private static final String TESTDATEN = """
		-1,   1960, false
		1231, 1950, false
		1,    1050, true
		2,    3333, true
		""";

	/** Stammdaten der Schule */
	static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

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
	 * Test von ValidatorAsg02SchuleStammdatenGebundenerGanztag
	 *
	 * @param idGebundenerGanztag    die idGebundenerGanztag
	 * @param schuljahr              das Schuljahr
	 * @param result                 gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorAsg02SchuleStammdatenGebundenerGanztag")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN)
	void testValidatorAsg02SchuleStammdatenGebundenerGanztag(final Long idGebundenerGanztag, final Integer schuljahr, final boolean result) {

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);

		// Setzen Schuljahr
		kontext.getSchuljahresabschnitt().schuljahr = schuljahr;

		final ValidatorAsg02SchuleStammdatenGebundenerGanztag validator =
				new ValidatorAsg02SchuleStammdatenGebundenerGanztag(() -> idGebundenerGanztag,	kontext);

		assertEquals(result, validator.pruefe());

	}

}
