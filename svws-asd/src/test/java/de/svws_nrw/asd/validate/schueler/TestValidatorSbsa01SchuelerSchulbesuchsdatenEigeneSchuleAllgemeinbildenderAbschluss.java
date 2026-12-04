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

/**
 * Testklasse für den Validator {@link ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss}.
 */
@DisplayName("Teste den Validator ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss")
class TestValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss {

	/** Stammdaten der Schule für den Kontext. */
	private static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	private static final String TESTDATEN = """
			schluessel , result
			'B'        , true
			'C'        , true
			'S'        , true
			'O'        , true
			'OA'       , false
			'ungueltig', false
			""";

	/**
	 * Initialisiert die Core-Types für die Tests.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	/**
	 * Test von {@link ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss}.
	 *
	 * @param schluessel   der Schlüssel des höchsten berufsbildenden Abschlusses
	 * @param result       das erwartete Ergebnis der Prüfung
	 */
	@DisplayName("Tests für ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorSbsb01(final String schluessel, final boolean result) {
		final ValidatorKontext kontext = new ValidatorKontext(
				testdaten_001.schule.schulNr,
				Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
				testdaten_001.schule.abschnitte,
				testdaten_001.schule.idSchuljahresabschnitt,
				true);

		final ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss validator =
				new ValidatorSbsa01SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(() -> null, () -> schluessel, kontext);

		assertEquals(result, validator.pruefe());
	}

}
