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
 *   <li> {@link ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination}
 * </ul>
 * </p>
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 */
@DisplayName("Tests ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination")
class TestValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination {

// Geburtsland: 	68069085 - Deutschland
//	             	77065082 - Marokko
//	Sprache:		1000     - Deutsch
//	    			7000     - Arabisch
	private static final String TESTDATEN = """
			Gebland , GeblandM, GeblandV, Spr , migrhintergr , result
			68069085, 68069085, 68069085, 1000, false        , true
			68069085, 68069085, 68069085, 1000, null         , true
			null    , 68069085, 68069085, 1000, null         , true
			68069085, null    , 68069085, 1000, null         , true
			68069085, 68069085, null    , 1000, null         , true
			68069085, 68069085, 68069085, null, null         , true
			68069085, 68069085, 68069085, 1000, true         , false
			77065082, 68069085, 68069085, 1000, false        , true
			68069085, 77065082, 68069085, 1000, false        , true
			68069085, 77065082, 68069085, 1000, true         , true
			68069085, 68069085, 77065082, 1000, true         , true
			68069085, 68069085, 68069085, 7000, true         , true
			77065082, 77065082, 77065082, 7000, true         , true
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
	 * Test von ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination
	 *
	 * @param idGeburtsland             die ID des Geburtslandes
	 * @param idGeburtslandMutter       die ID des Geburtslandes der Mutter
	 * @param idGeburtslandVater        die ID des Geburtslandes des Vaters
	 * @param idVerkehrsspracheFamilie  die Verkehrssprache der Familie
	 * @param hatMigrationshintergrund  Gibt an, ob ein Migrationshintergrund vorhanden ist
	 * @param result                     gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination(
			final Long idGeburtsland,
			final Long idGeburtslandMutter,
			final Long idGeburtslandVater,
			final Long idVerkehrsspracheFamilie,
			final Boolean hatMigrationshintergrund,
			final boolean result) {
		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination validator =
				new ValidatorSsmk10SchuelerStammdatenMigrationshintergrundKombination(
						() -> idGeburtsland, () -> idGeburtslandMutter, () -> idGeburtslandVater, () -> idVerkehrsspracheFamilie, () -> hatMigrationshintergrund, kontext);
		assertEquals(result, validator.pruefe());
	}


}
