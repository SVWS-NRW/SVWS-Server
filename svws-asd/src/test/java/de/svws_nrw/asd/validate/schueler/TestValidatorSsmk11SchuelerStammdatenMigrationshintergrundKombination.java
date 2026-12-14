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
			Gebland , GeblandM	, GeblandV	, Spr 	, migrhintergr 	, result
			0		, 0			, 0			, 0		, true 			, true
			null	, null		, null		, null	, true 			, false
			0		, 0			, 0			, 0		, false			, true
			null	, null		, null		, null	, false			, true
			0		, 0			, 0			, 0		, null 			, true
			null	, null		, null		, null	, null 			, true
			1		, 2			, 3			, 4		, true 			, true
			1		, 2			, 3			, 4		, false			, true
			1		, 2			, 3			, 4		, null 			, true
			0		, null		, 0			, 4		, true 			, true
			0		, null		, 0			, 4		, false			, true
			0		, null		, 0			, 4		, null 			, true
			0		, 0			, null		, 4		, false			, true
			0		, 0			, 4			, null	, false			, true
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
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorSsmk11SchuelerStammdatenMigrationshintergrundKombination(
			final Long geburtsland,
			final Long geburtslandMutter,
			final Long geburtslandVater,
			final Long verkehrsspracheFamilie,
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
