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
 *   <li> {@link ValidatorAzi16SchuleZusatzerhebungenInternate}
 * </ul>
 * </p>
 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 *
 * CoreType: SchuleStammdaten
 */
@DisplayName("Tests ValidatorAzi16SchuleZusatzerhebungenInternate")
class TestValidatorAzi16SchuleZusatzerhebungenInternate {

	private static final String TESTDATEN = """
			3   , 0     , 0       , 0      , -2      , null    , -3   , false
			3   , 0     , 0       , 0      , 0       , null    , -3   , false
			3   , 4     , null    , 0      , null    , 0       , -3   , false
			3   , 0     , null    , 0      , null    , 0       , -3   , false
			3   , null  , 3       , 1      , 7       , 0       , -3   , true
			3   , 0     , -3      , 0      , null    , -5      , 8    , false
			3   , -5    , 3       ,null    , 6       , 0       , 3    , true
			3   , 0     , null    ,0       , null    , 2       , null , true
			3   , 0     , -3      ,0       , null    , 0       , 0    , false
			3   , 0     , 5       ,0       , 6       , 0       , -7   , false
			3   , null  , null    ,null    , 4       , 0       , null , true
			3   , -5    , 3       ,0       , null    , 0       , -3   , false
			1   , 0     , null    ,0       , null    , 0       , -3   , true
			1   , null  , 3       ,0       , null    , 0       , -3   , true
			1   , 0     , -3      ,0       , null    , 0       , -3   , true
			1   , -5    , 3       ,0       , null    , 0       , -3   , true
			2   , 0     , null    ,0       , null    , 0       , -3   , true
			2   , null  , 3       ,0       , null    , 0       , -3   , true
			2   , 0     , -3      ,0       , null    , 0       , -3   , true
			2   , -5    , 3       ,0       , null    , 0       , -3   , true
			0   , 0     , null    ,0       , null    , 0       , -3   , true
			0   , null  , 3       ,0       , null    , 0       , -3   , true
			0   , 0     , -3      ,0       , null    , 0       , -3   , true
			0   , -5    , 3       ,0       , null    , 0       , -3   , true
			99  , -5    , -5      ,0       , null    , 0       , -3   , true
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
	 * Test von ValidatorAzi16SchuleZusatzerhebungenInternate
	 *
	 * @param idInternatArt                            InternatArt ID
	 * @param anzahlInternatplaetzeJungenMoeglich      die Anzahl der Internatplätze der Jungen möglich
	 * @param anzahlInternatplaetzeJungenBelegt        die Anzahl der Internatplätze der Jungen belegt
	 * @param anzahlInternatplaetzeMaedchenMoeglich    die Anzahl der Internatplätze der Mädchen möglich
	 * @param anzahlInternatplaetzeMaedchenBelegt      die Anzahl der Internatplätze der Mädchen belegt
	 * @param anzahlInternatplaetzeNeutralMoeglich     die Anzahl der Internatplätze Neutral möglich
	 * @param anzahlInternatplaetzeNeutralBelegt       die Anzahl der Internatplätze Neutral belegt
	 * @param result                                   gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorAzi16SchuleZusatzerhebungenInternate")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorAzi16SchuleZusatzerhebungenInternate(final Long idInternatArt, final Integer anzahlInternatplaetzeJungenMoeglich, final Integer anzahlInternatplaetzeJungenBelegt, final Integer anzahlInternatplaetzeMaedchenMoeglich, final Integer anzahlInternatplaetzeMaedchenBelegt, final Integer anzahlInternatplaetzeNeutralMoeglich, final Integer anzahlInternatplaetzeNeutralBelegt, final boolean result) {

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

		final ValidatorAzi16SchuleZusatzerhebungenInternate validator =
				new ValidatorAzi16SchuleZusatzerhebungenInternate(() -> internatArt, () -> anzahlInternatplaetzeJungenMoeglich, () -> anzahlInternatplaetzeJungenBelegt, () -> anzahlInternatplaetzeMaedchenMoeglich, () -> anzahlInternatplaetzeMaedchenBelegt, () -> anzahlInternatplaetzeNeutralMoeglich, () -> anzahlInternatplaetzeNeutralBelegt, kontext);
		assertEquals(result, validator.pruefe());
	}


}

