package de.svws_nrw.asd.validate.schule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.schule.InternatArt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;

/**
 * <p> Testklasse für die Validatoren
 * <ul>
 *   <li> {@link ValidatorAzi12SchuleZusatzerhebungenInternate}
 * </ul>
 * </p>
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 *
 * CoreType: SchuleStammdaten
 */
@DisplayName("Tests ValidatorAzi12SchuleZusatzerhebungenInternate")
class TestValidatorAzi12SchuleZusatzerhebungenInternate {

	private static final String TESTDATEN = """
			1   , 0     , null    , 0    , -3   , false
			1   , null  , 3       , 1    , -3   , false
			1   , 0     , -3      , 0    , 8    , false
			1   , 0     , 0       , -2   , 8    , false
			1   , -5    , 3       ,null  , 3    , false
			1   , 0     , null    ,0     , null , true
			1   , 0     , 0       ,0     , 0    , true
			1   , null  , null    ,null  , null , true
			1   , -5    , 3       ,0     , -3   , false
			2   , 0     , null    ,0     , -3   , true
			2   , null  , 3       ,0     , -3   , true
			2   , 0     , -3      ,0     , -3   , true
			2   , -5    , 3       ,0     , -3   , true
			3   , 0     , null    ,0     , -3   , true
			3   , null  , 3       ,0     , -3   , true
			3   , 0     , -3      ,0     , -3   , true
			3   , -5    , 3       ,0     , -3   , true
			0   , 0     , null    ,0     , -3   , true
			0   , null  , 3       ,0     , -3   , true
			0   , 0     , -3      ,0     , -3   , true
			0   , -5    , 3       ,0     , -3   , true
			99  , -5    , -5      ,0     , -3   , true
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
	 * Test von ValidatorAzi12SchuleZusatzerhebungenInternate
	 *
	 * @param idInternatArt                            InternatArt ID
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param result                                   gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorAzi12SchuleZusatzerhebungenInternate")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorAzi12SchuleZusatzerhebungenInternate(final Long idInternatArt, final Integer anzahlInternatplaetzeMaedchenMoeglich, final Integer anzahlInternatplaetzeMaedchenBelegt, final Integer anzahlInternatplaetzeNeutralMoeglich, final Integer anzahlInternatplaetzeNeutralBelegt, final boolean result) {

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext = new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);

		InternatArt internatArt;
		if (idInternatArt.intValue() == 0) {
			internatArt = InternatArt.KEIN_INTERNAT;
		} else if (idInternatArt.intValue() == 1) {
			internatArt = InternatArt.INTERNAT_JUNGEN;
		} else if (idInternatArt.intValue() == 2) {
			internatArt = InternatArt.INTERNAT_MAEDCHEN;
		} else if (idInternatArt.intValue() == 3) {
			internatArt = InternatArt.INTERNAT_NEUTRAL;
		} else {
			internatArt = null;
		}

		final ValidatorAzi12SchuleZusatzerhebungenInternate validator =
				new ValidatorAzi12SchuleZusatzerhebungenInternate(() -> internatArt, () -> anzahlInternatplaetzeMaedchenMoeglich, () -> anzahlInternatplaetzeMaedchenBelegt, () -> anzahlInternatplaetzeNeutralMoeglich, () -> anzahlInternatplaetzeNeutralBelegt, kontext);
		assertEquals(result, validator.pruefe());
	}


}

