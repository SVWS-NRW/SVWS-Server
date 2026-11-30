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
 *   <li> {@link ValidatorSsmz00SchuelerStammdatenMigrationshintergrundZuzugsjahr}
 * </ul>
 * </p>
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 */
@DisplayName("Tests ValidatorSsmz00SchuelerStammdatenMigrationshintergrundZuzugsjahr")
class TestValidatorSsmz00SchuelerStammdatenMigrationshintergrundZuzugsjahr {

	private static final String TESTDATEN_ZUZUGSJAHR = """
			null        , false , true
			null        , null  , true
			null        , true  , false
			-1          , true  , true
			500         , true  , true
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
	 * Test von ValidatorSsmz00SchuelerStammdatenMigrationshintergrundZuzugsjahr
	 *
	 * @param zuzugsjahr                das Zuzugsjahr
	 * @param hatMigrationshintergrund  hat Migrationshintergrund
	 * @param result                    gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorSsmz00SchuelerStammdatenMigrationshintergrundZuzugsjahr")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN_ZUZUGSJAHR, nullValues = { "null" })
	void testValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland(final Integer zuzugsjahr, final Boolean hatMigrationshintergrund,
			final boolean result) {
		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorSsmz00SchuelerStammdatenMigrationshintergrundZuzugsjahr validator =
				new ValidatorSsmz00SchuelerStammdatenMigrationshintergrundZuzugsjahr(
						() -> null, () -> zuzugsjahr, () -> null, () -> hatMigrationshintergrund, kontext);
		assertEquals(result, validator.pruefe());
	}


}
