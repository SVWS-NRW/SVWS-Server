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
import de.svws_nrw.transpiler.annotations.AllowNull;

/**
 * Testklasse für den Validator {@link ValidatorAsr00SchuleStammdatenReformpaedagogik}.
 */
@DisplayName("Tests ValidatorAsr00SchuleStammdatenReformpaedagogik")
class TestValidatorAsr00SchuleStammdatenReformpaedagogik {

	private static final String TESTDATEN = """
			idReformpaedagogik , result
			null               , false
			-1                 , false
			0                  , true
			1000               , true
			999999             , true
			""";

	/** Stammdaten der Schule */
	static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	/**
	 * Initialisiert die Core-Types, damit die Tests ausgeführt werden können.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	/**
	 * Test von {@link ValidatorAsr00SchuleStammdatenReformpaedagogik}.
	 *
	 * @param idReformpaedagogik   die ID der Reformpädagogik der Schule
	 * @param result               gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorAsr00SchuleStammdatenReformpaedagogik")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorAsr00SchuleStammdatenReformpaedagogik(final @AllowNull Long idReformpaedagogik, final boolean result) {
		final ValidatorKontext kontext = new ValidatorKontext(
				testdaten_001.schule.schulNr,
				Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
				testdaten_001.schule.abschnitte,
				testdaten_001.schule.idSchuljahresabschnitt,
				true);

		final ValidatorAsr00SchuleStammdatenReformpaedagogik validator =
				new ValidatorAsr00SchuleStammdatenReformpaedagogik(() -> 0, () -> idReformpaedagogik, kontext);

		assertEquals(result, validator.pruefe());
	}

}
