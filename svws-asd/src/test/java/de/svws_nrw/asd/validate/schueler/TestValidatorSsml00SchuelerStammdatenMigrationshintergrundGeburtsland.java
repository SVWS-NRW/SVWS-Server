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
 *   <li> {@link ValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland}
 * </ul>
 * </p>
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 */
@DisplayName("Tests ValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland")
class TestValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland {

	private static final String TESTDATEN_GEBURTSLAND = """
			null        , false , true
			null        , true  , false
			-1          , true  , true
			500         , null  , true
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
	 * Test von ValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland
	 *
	 * @param idGeburtsland             die Beschaeftigungsart
	 * @param hatMigrationshintergrund  hat Migrationshintergrund
	 * @param result                    gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN_GEBURTSLAND, nullValues = { "null" })
	void testValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland(
			final Long idGeburtsland,
			final Boolean hatMigrationshintergrund,
			final boolean result) {
		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland validator =
				new ValidatorSsml00SchuelerStammdatenMigrationshintergrundGeburtsland(
						() -> idGeburtsland, () -> hatMigrationshintergrund, kontext);
		assertEquals(result, validator.pruefe());
	}


}
