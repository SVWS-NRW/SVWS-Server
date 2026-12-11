package de.svws_nrw.asd.validate.lehrer;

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
import jakarta.validation.constraints.NotNull;

/**
 * <p> Testklasse für den Validator Kürzel Statistik
 * <ul>
 *   <li> {@link ValidatorLsk10LehrerStammdatenKuerzel}
 * </ul>
 * </p>
 *
 * <p> Testdaten:
 *   <ul>
 *     <li> de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json
 *   </ul>
 * </p>
 *
 * CoreType: LehrerStammdaten
 */
@DisplayName("Tests zur Validierung von ValidatorLsk10LehrerStammdatenKuerzel")
class TestValidatorLsk10LehrerStammdatenKuerzel {

	private static final String TESTDATEN_KUERZEL = """
			'A100'   , true
			'FRED'   , true
			'X56Ö'   , true
			'Ä   '   , true
			'KRZ'    , true
			'K-B'    , true
			'K B1'   , true
			'F5g5'   , false
			'ABCDEF' , false
			'9898'   , false
			'hgft'   , false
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
	 * Test von ValidatorLsk10LehrerStammdatenKuerzel
	 *
	 * CoreType: LehrerStammdaten
	 *
	 * @param kuerzelStatistik   das Kürzel Statistik der Lehrkraft (früher LEHK)
	 * @param result             gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorLsk10LehrerStammdatenKuerzel")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN_KUERZEL)
	void testValidatorLsk10LehrerStammdatenKuerzel(final @NotNull String kuerzelStatistik, final boolean result) {
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorLsk10LehrerStammdatenKuerzel validator =
				new ValidatorLsk10LehrerStammdatenKuerzel(() -> kuerzelStatistik, kontext);

		assertEquals(result, validator.pruefe());
	}

}
