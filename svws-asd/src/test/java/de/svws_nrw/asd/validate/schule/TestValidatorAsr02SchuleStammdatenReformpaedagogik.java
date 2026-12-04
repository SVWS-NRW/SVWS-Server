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
 * Testklasse für den Validator {@link ValidatorAsr02SchuleStammdatenReformpaedagogik}.
 */
@DisplayName("Tests ValidatorAsr02SchuleStammdatenReformpaedagogik")
class TestValidatorAsr02SchuleStammdatenReformpaedagogik {

	// 0 = OE (ohne Eintrag), 1000 = C, 3000 = M, 5000 = S (alle unbefristet gültig)
	private static final String TESTDATEN = """
			schuljahr , idReformpaedagogik , result
			2024      , -1                 , false
			2024      , 0                  , true
			2024      , 1000               , true
			2018      , 3000               , true
			2024      , 5000               , true
			2024      , 999999             , false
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
	 * Test von {@link ValidatorAsr02SchuleStammdatenReformpaedagogik}.
	 *
	 * @param schuljahr            das zu prüfende Schuljahr
	 * @param idReformpaedagogik   die ID der Reformpädagogik der Schule
	 * @param result               gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorAsr02SchuleStammdatenReformpaedagogik")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN)
	void testValidatorAsr02SchuleStammdatenReformpaedagogik(final int schuljahr, final long idReformpaedagogik, final boolean result) {
		final ValidatorKontext kontext = new ValidatorKontext(
				testdaten_001.schule.schulNr,
				Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
				testdaten_001.schule.abschnitte,
				testdaten_001.schule.idSchuljahresabschnitt,
				true);

		final ValidatorAsr02SchuleStammdatenReformpaedagogik validator =
				new ValidatorAsr02SchuleStammdatenReformpaedagogik(() -> schuljahr, () -> idReformpaedagogik, kontext);

		assertEquals(result, validator.pruefe());
	}

}
