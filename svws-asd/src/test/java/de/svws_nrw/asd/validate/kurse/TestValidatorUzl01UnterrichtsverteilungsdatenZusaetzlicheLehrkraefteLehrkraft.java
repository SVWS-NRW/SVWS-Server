package de.svws_nrw.asd.validate.kurse;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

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
 *   <li> {@link ValidatorUzl01UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft}
 * </ul>
 * </p>

 *
 * Die Testdaten sind fehlerfrei und werden mit Jackson in die entsprechende statische Datenstruktur eingelesen.
 *
 * Für jeden Testfall ist eine Methode vorgesehen, in der mittels setzeTestdaten(...) die zugehörigen Testfälle erzeugt werden.
 *
 */
@DisplayName("Tests ValidatorUzl01UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft")
class TestValidatorUzl01UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft {

	private static final String TESTDATEN = """
			0,    0,    true
			null, 0,    true
			0,    null, true
			null, null, true
			1,    1,    true
			2,    2,    false
		""";

	/** Liste der Lehrer */
	List<Long> listLehrer = null;
	/** StamListe der weiteren Lehrer */
	List<Long> listWeitereLehrer = null;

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
	 * Test von ValidatorUzl01UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft
	 *
	 * CoreType: KursDaten
	 * @param anzahlLehrer          Steuerung
	 * @param anzahlWeitereLehrer   Steuerung
	 * @param result                gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorUzl01UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorUzl01UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft(final Integer anzahlLehrer, final Integer anzahlWeitereLehrer, final boolean result) {


		if (anzahlLehrer != null) {
			listWeitereLehrer = new ArrayList<Long>();
			if (anzahlLehrer > 0) {
				listWeitereLehrer.add(1L);
				listWeitereLehrer.add(2L);
				listWeitereLehrer.add(3L);
			    if (anzahlLehrer >= 2) {
					listWeitereLehrer.add(4L);
			    }
			}
		}


		if (anzahlWeitereLehrer != null) {
			if (anzahlWeitereLehrer > 0) {
				listLehrer = new ArrayList<Long>();
				listLehrer.add(1L);
				listLehrer.add(2L);
				listLehrer.add(3L);
			}
		}

		// Erzeuge den Kontext für die Validierung
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		final ValidatorUzl01UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft validator =
				new ValidatorUzl01UnterrichtsverteilungsdatenZusaetzlicheLehrkraefteLehrkraft(() -> listWeitereLehrer, () -> listLehrer, kontext);
		assertEquals(result, validator.pruefe());
	}

}
