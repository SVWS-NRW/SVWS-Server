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
 * <p> Testklasse für die Validatoren
 * <ul>
 *   <li> {@link ValidatorSsmm00SchuelerStammdatenMigrationshintergrundGeburtslandMutter}
 * </ul>
 * </p>
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 */
@DisplayName("Tests ValidatorSsmm00SchuelerStammdatenMigrationshintergrundGeburtslandMutter")
class TestValidatorSsmm00SchuelerStammdatenMigrationshintergrundGeburtslandMutter {

	private static final String TESTDATEN_GEBURTSLAND = """
			ID   , hatMH , RESULT
			null , false , true
			null , true  , false
			-1   , true  , true
			500  , null  , true
			500  , true  , true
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
	 * Test von ValidatorSsmm00SchuelerStammdatenMigrationshintergrundGeburtslandMutter
	 *
	 * @param idGeburtslandMutter        die ID des Geburtslandes der Mutter
	 * @param hatMigrationshintergrund   hat Migrationshintergrund
	 * @param result                     gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorSsmm00SchuelerStammdatenMigrationshintergrundGeburtslandMutter")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN_GEBURTSLAND, nullValues = { "null" })
	void testValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland(
			final Long idGeburtslandMutter,
			final Boolean hatMigrationshintergrund,
			final boolean result) {
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorSsmm00SchuelerStammdatenMigrationshintergrundGeburtslandMutter validator =
				new ValidatorSsmm00SchuelerStammdatenMigrationshintergrundGeburtslandMutter(
						() -> idGeburtslandMutter, () -> hatMigrationshintergrund, kontext);
		assertEquals(result, validator.pruefe());
	}


}
