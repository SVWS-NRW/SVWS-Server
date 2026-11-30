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
 *   <li> {@link ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination}
 * </ul>
 * </p>
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 */
@DisplayName("Tests ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination")
class TestValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination {

	private static final String TESTDATEN = """
			'', '', '', '',              true , false
			'', '', '', '',              false , true
			'', '', '', '',              null , true
			'', '', '', 'de',            true  , true
			'', '', '', 'de',            false  , true
			'', '', '', 'de',            null  , true
			'FFFFF', '', '', '',         true  , true
			'', 'FFFFFF', '', 'de',      true  , true
			'', '', 'FFFFF', '',         true  , true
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
	 * Test von ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination
	 *
	 * @param geburtsland                das Geburtsland
	 * @param geburtslandMutter          das Geburtsland der Mutter
	 * @param geburtslandVater           das Geburtsland des Vaters
	 * @param verkehrsspracheFamilie     die Verkehrssprache der Familie
	 * @param hatMigrationshintergrund   die Migrationshintergrund vorhanden
	 * @param result                     gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination(
			final String geburtsland,
			final String geburtslandMutter,
			final String geburtslandVater,
			final String verkehrsspracheFamilie,
			final Boolean hatMigrationshintergrund,
			final boolean result) {
		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination validator =
				new ValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination(
						() -> geburtsland, () -> geburtslandMutter, () -> geburtslandVater, () -> verkehrsspracheFamilie, () -> hatMigrationshintergrund, kontext);
		assertEquals(result, validator.pruefe());
	}
}
