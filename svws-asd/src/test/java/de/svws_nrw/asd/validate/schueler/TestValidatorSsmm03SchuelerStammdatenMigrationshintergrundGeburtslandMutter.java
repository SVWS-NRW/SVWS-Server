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
 * Testklasse für den Validator
 * {@link ValidatorSsmm03SchuelerStammdatenMigrationshintergrundGeburtslandMutter}.
 */
@DisplayName("Tests ValidatorSsmm03SchuelerStammdatenMigrationshintergrundGeburtslandMutter")
class TestValidatorSsmm03SchuelerStammdatenMigrationshintergrundGeburtslandMutter {

	// Testdaten: ID, hatMH (hat Migrationshintergrund), RESULT
	// 66080985 ist eine valide Länder-ID.
	// ID = 999 steht für null-Wert
	private static final String TESTDATEN = """
			ID          , hatMH , RESULT
			999,      false, true
			999,      true,  true
			-1,       false, true
			-1,       true,  true
			68069085, false, true
			70082065, false, false
			123,      true,  true
			123,      null,  true
			-5,       false, true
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
	 * Test von ValidatorSsmm03SchuelerStammdatenMigrationshintergrundGeburtslandMutter
	 *
	 * @param idGeburtslandMutter        die ID des Geburtslandes der Mutter
	 * @param hatMigrationshintergrund   Migrationshintergrund vorhanden
	 * @param result                     gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorSsmm03SchuelerStammdatenMigrationshintergrundGeburtslandMutter")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorSsmm03(
			final Long idGeburtslandMutter,
			final Boolean hatMigrationshintergrund,
			final boolean result) {
		final ValidatorKontext kontext = new ValidatorKontext(
				testdaten_001.schule.schulNr,
				Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
				testdaten_001.schule.abschnitte,
				testdaten_001.schule.idSchuljahresabschnitt,
				true);

		final ValidatorSsmm03SchuelerStammdatenMigrationshintergrundGeburtslandMutter validator =
				new ValidatorSsmm03SchuelerStammdatenMigrationshintergrundGeburtslandMutter(
						() -> idGeburtslandMutter == 999 ? null : idGeburtslandMutter,
						() -> hatMigrationshintergrund,
						kontext);

		assertEquals(result, validator.pruefe());
	}
}
