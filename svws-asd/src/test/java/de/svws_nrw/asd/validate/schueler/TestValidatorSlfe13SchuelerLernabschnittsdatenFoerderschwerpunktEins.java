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
 *   <li> {@link ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins}
 * </ul>
 * </p>
 */
@DisplayName("Tests ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins")
class TestValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins {

	// Unzulässig: 1001 = BL, 2001 = EZ, 3001 = GB, 4001 = GH, 5001 = KB, 6000 = KR
	// Zulässig:   1 = KEINER, 7001 = LB, 12001 = SB, 13001 = SG, 14001 = SH, 15000 = XX
	private static final String TESTDATEN = """
			idFoerderschwerpunkt1 , idFoerderschwerpunkt2 , result
			null                  , null                  , true
			-1                    , -1                    , true
			1                     , 15000                 , true
			7001                  , null                  , true
			null                  , 12001                 , true
			7001                  , 12001                 , true
			13001                 , 14001                 , true
			1001                  , null                  , false
			2001                  , null                  , false
			3001                  , null                  , false
			4001                  , null                  , false
			5001                  , null                  , false
			6000                  , null                  , false
			null                  , 1001                  , false
			null                  , 2001                  , false
			null                  , 3001                  , false
			null                  , 4001                  , false
			null                  , 5001                  , false
			null                  , 6000                  , false
			7001                  , 3001                  , false
			1001                  , 12001                 , false
			1001                  , 6000                  , false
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
	 * Test von ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins
	 *
	 * @param idFoerderschwerpunkt1   die Katalog-ID des ersten Förderschwerpunkts
	 * @param idFoerderschwerpunkt2   die Katalog-ID des zweiten Förderschwerpunkts
	 * @param result                  gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins(
			final @AllowNull Long idFoerderschwerpunkt1,
			final @AllowNull Long idFoerderschwerpunkt2,
			final boolean result) {
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins validator =
				new ValidatorSlfe13SchuelerLernabschnittsdatenFoerderschwerpunktEins(
						() -> idFoerderschwerpunkt1,
						() -> idFoerderschwerpunkt2,
						kontext);
		assertEquals(result, validator.pruefe());
	}

}
