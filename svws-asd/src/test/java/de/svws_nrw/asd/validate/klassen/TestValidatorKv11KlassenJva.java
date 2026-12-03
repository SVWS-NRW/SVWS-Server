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
 *   <li> {@link ValidatorKv11KlassenJva},
 * </ul>
 * </p>
 */
@DisplayName("Tests für ValidatorKv11KlassenJva")
class TestValidatorKv11KlassenJva {
	private static final String TESTDATEN = """
			null   , null     , true
			null   , true     , true
			null   , false    , true
			true   , null     , true
			false  , null     , true
			true   , false    , true
			false  , false    , true
			false  , true     , false
			true   , true     , true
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
	 * Test von ValidatorKv11KlassenJva
	 *
	 * @param istJvaKlassenDaten        das Feld istJva in KlassenDaten
	 * @param istJvaSchuleStammdaten    das Feld istJva in SchuleStammdaten
	 * @param result                    gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorKv11KlassenJva")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorKv11KlassenJva(final Boolean istJvaKlassenDaten, final Boolean istJvaSchuleStammdaten, final boolean result) {
		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorKv11KlassenJva validator =
				new ValidatorKv11KlassenJva(
						() -> istJvaKlassenDaten, () -> istJvaSchuleStammdaten, kontext);
		assertEquals(result, validator.pruefe());
	}


}

