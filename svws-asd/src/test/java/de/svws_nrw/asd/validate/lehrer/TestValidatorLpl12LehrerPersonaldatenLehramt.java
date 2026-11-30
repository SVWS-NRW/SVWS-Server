package de.svws_nrw.asd.validate.lehrer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.lehrer.LehrerLehramtEintrag;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;

/**
 * <p> Testklasse für die Validatoren
 * <ul>
 *   <li> {@link ValidatorLpl12LehrerPersonaldatenLehramt},
 * </ul>
 * </p>
 */
@DisplayName("Tests für ValidatorLplLehrerPersonaldatenLehramt")
class TestValidatorLpl12LehrerPersonaldatenLehramt {

	private static final String TESTDATEN = """
			1,    false
			0,    true
			null, true
		""";

	/** Liste der Lehrämter */
	List<LehrerLehramtEintrag> listLehrerLehramtEintrag = new ArrayList<>();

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
	 * Test von ValidatorLpl12LehrerPersonaldatenLehramt
	 *
	 * @param anzahl  sind Einträge vorhanden
	 * @param result  gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorLpl12LehrerPersonaldatenLehramt")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorLpl12LehrerPersonaldatenLehramt(final Integer anzahl, final boolean result) {

		if (anzahl == null) {
			listLehrerLehramtEintrag = null;
		} else if (anzahl == 0) {
		} else {
			final LehrerLehramtEintrag lehrerLehramtEintrag1 = new LehrerLehramtEintrag();
			listLehrerLehramtEintrag.add(lehrerLehramtEintrag1);
		}

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorLpl12LehrerPersonaldatenLehramt validator =
				new ValidatorLpl12LehrerPersonaldatenLehramt(
						() -> listLehrerLehramtEintrag,
						() -> 1L,
						kontext
				);
		assertEquals(result, validator.pruefe());
	}

}
