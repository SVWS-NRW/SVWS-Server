package de.svws_nrw.asd.validate.klassen;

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
 * <p> Testklasse für die Validatoren
 * <ul>
 *   <li> {@link ValidatorKr10KlassenReformpaedagogik},
 * </ul>
 * </p>
 */
@DisplayName("Tests für ValidatorKr10KlassenReformpaedagogik")
class TestValidatorKr10KlassenReformpaedagogik {
	private static final String TESTDATEN = """
			0      , true,  2024   , false
			0      , false, 2024   , true
			null   , true,  2024   , true
			9999   , true,  2024   , true
			3000   , true,  2024   , true
			3000   , false, 2024   , true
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
	 * Test von ValidatorKr10KlassenReformpaedagogik
	 *
	 * @param idReformpaedagogik     das Feld Reformpädagogik
	 * @param istReformpaedagogik    istReformpädagogik
	 * @param schuljahr              das Schuljahr
	 * @param result        gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorKr10KlassenReformpaedagogik")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorKr10KlassenReformpaedagogik(final Long idReformpaedagogik, final Boolean istReformpaedagogik, final Integer schuljahr, final boolean result) {



		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorKr10KlassenReformpaedagogik validator =
				new ValidatorKr10KlassenReformpaedagogik(
						() -> idReformpaedagogik, () -> istReformpaedagogik, () -> schuljahr, kontext);
		assertEquals(result, validator.pruefe());
	}


}

