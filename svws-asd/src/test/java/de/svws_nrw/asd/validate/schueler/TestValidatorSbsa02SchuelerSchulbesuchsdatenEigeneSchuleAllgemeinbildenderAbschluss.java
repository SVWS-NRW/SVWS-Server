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
 * Testklasse für den Obervalidator {@link ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss}.
 */
@DisplayName("Teste den Validator ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss")
class TestValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss {

	/** Stammdaten der Schule für den Kontext. */
	private static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	private static final String TESTDATEN = """
			schuljahr , schluessel , result
			2024      , 'S'        , true
			2009      , 'S'        , false
			""";

	/**
	 * Initialisiert die Core-Types für die Tests.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	/**
	 * Test der gesamten SBSB-Validatorkette über {@link ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss#run()}.
	 *
	 * @param schuljahr    das zu prüfende Schuljahr
	 * @param schluessel   der Schlüssel des höchsten berufsbildenden Abschlusses
	 * @param result       das erwartete Gesamtergebnis der Prüfung
	 */
	@DisplayName("Tests für ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(final int schuljahr, final String schluessel, final boolean result) {
		final ValidatorKontext kontext = new ValidatorKontext(
				testdaten_001.schule.schulNr,
				Schulform.GY,
				testdaten_001.schule.abschnitte,
				testdaten_001.schule.idSchuljahresabschnitt,
				true);
		kontext.getSchuljahresabschnitt().schuljahr = schuljahr;

		final ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss validator =
				new ValidatorSbsa02SchuelerSchulbesuchsdatenEigeneSchuleAllgemeinbildenderAbschluss(() -> schuljahr, () -> schluessel, kontext);

		assertEquals(result, validator.pruefe());
	}

}
