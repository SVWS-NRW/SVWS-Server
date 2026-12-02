package de.svws_nrw.asd.validate.schueler;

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
 * <p> Testklasse für die Validatoren
 * <ul>
 *   <li> {@link ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination}
 * </ul>
 * </p>
 */
@DisplayName("Tests ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination")
class TestValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination {

	// Jahrgänge: 90000 = HAUSFRUEHERZIEHUNG, 1000000 = JAHRGANG_01
	// Förderschwerpunkte: 1000/1001 = BL, 4000/4001 = GH, 13000/13001 = SG, 14000/14001 = SH,
	//                     2001 = EZ, 3001 = GB, 7001 = LB
	private static final String TESTDATEN = """
			idFoerderschwerpunkt1 , idJahrgang , result
			null                  , null       , true
			3001                  , null       , true
			null                  , 1000000    , true
			3001                  , 1000000    , true
			3001                  , -1         , true
			1000                  , 90000      , true
			1001                  , 90000      , true
			4000                  , 90000      , true
			4001                  , 90000      , true
			13000                 , 90000      , true
			13001                 , 90000      , true
			14000                 , 90000      , true
			14001                 , 90000      , true
			null                  , 90000      , false
			-1                    , 90000      , false
			2001                  , 90000      , false
			3001                  , 90000      , false
			7001                  , 90000      , false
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
	 * Test von ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination
	 *
	 * @param idFoerderschwerpunkt1   die Katalog-ID des ersten Förderschwerpunkts
	 * @param idJahrgang              die Katalog-ID des Jahrgangs
	 * @param result                  gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination(
			final @AllowNull Long idFoerderschwerpunkt1,
			final @AllowNull Long idJahrgang,
			final boolean result) {
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination validator =
				new ValidatorSlfe12SchuelerLernabschnittsdatenFoerderschwerpunktEinsKombination(
						() -> idFoerderschwerpunkt1,
						() -> idJahrgang,
						kontext);
		assertEquals(result, validator.pruefe());
	}

}
