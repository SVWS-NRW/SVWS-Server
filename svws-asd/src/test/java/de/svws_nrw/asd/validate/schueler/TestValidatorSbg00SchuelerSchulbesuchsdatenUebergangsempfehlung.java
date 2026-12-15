package de.svws_nrw.asd.validate.schueler;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;
import de.svws_nrw.transpiler.annotations.AllowNull;

/**
 * <p> Testklasse für die Validatoren
 * <ul>
 *   <li> {@link ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung}
 * </ul>
 * </p>
 */
@DisplayName("Tests ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung")
class TestValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung {

	private static final String TESTDATEN = """
			idUebergangsempfehlungGrundschule , jahrgang    , result
			null                              , JAHRGANG_05 , false
			null                              , JAHRGANG_06 , false
			null                              , JAHRGANG_07 , true
			null                              , null        , true
			null                              , UNBEKANNT   , true
			5                                 , JAHRGANG_05 , true
			-1                                , JAHRGANG_06 , true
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
	 * Test von ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung
	 *
	 * @param idUebergangsempfehlungGrundschule   die ID der Übergangsempfehlung Grundschule des Schülers
	 * @param jahrgangBezeichner                  der Bezeichner des Jahrgangs (oder null / UNBEKANNT)
	 * @param result                              gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung(
			final @AllowNull Long idUebergangsempfehlungGrundschule,
			final @AllowNull String jahrgangBezeichner,
			final boolean result) {

		final @AllowNull Long idJahrgang;
		if (jahrgangBezeichner == null) {
			idJahrgang = null;
		} else if ("UNBEKANNT".equals(jahrgangBezeichner)) {
			idJahrgang = -1L;
		} else {
			idJahrgang = Jahrgaenge.data().getHistorieByWert(Jahrgaenge.valueOf(jahrgangBezeichner)).get(0).id;
		}

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung validator =
				new ValidatorSbg00SchuelerSchulbesuchsdatenUebergangsempfehlung(() -> idUebergangsempfehlungGrundschule, () -> idJahrgang, kontext);
		assertEquals(result, validator.pruefe());
	}

}
