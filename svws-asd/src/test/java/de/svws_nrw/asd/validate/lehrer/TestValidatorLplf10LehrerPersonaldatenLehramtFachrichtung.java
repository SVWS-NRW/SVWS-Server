package de.svws_nrw.asd.validate.lehrer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.lehrer.LehrerFachrichtungEintrag;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;

/**
 * Testklasse für den Validator {@link ValidatorLplf10LehrerPersonaldatenLehramtFachrichtung}.
 *
 * Die Testdaten werden aus einer statischen JSON-Ressource eingelesen.
 */
@DisplayName("Tests ValidatorLplf10LehrerPersonaldatenLehramtFachrichtung")
class TestValidatorLplf10LehrerPersonaldatenLehramtFachrichtung {

	private static final String TESTDATEN_FACHRICHTUNG = """
			91 , 25   , false
			86 , 25   , true
			91 , null , true
			86 , null , true
			null,null , true
			null, 25  , true
		""";

	/** Stammdaten der Schule */
	static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	/**
	 * Initialisiert die Core-Types, damit die Tests ausgeführt werden können.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	/**
	 * Test von ValidatorLplf10LehrerPersonaldatenLehramtFachrichtung.
	 *
	 * @param idFachrichtung   die Katalog-ID der Fachrichtung
	 * @param idLehramt        die Katalog-ID des Lehramtes
	 * @param result           gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorLplf10LehrerPersonaldatenLehramtFachrichtung")
	@ParameterizedTest
	@CsvSource(textBlock = TESTDATEN_FACHRICHTUNG, nullValues = { "null" })
	void testValidatorLplf10LehrerPersonaldatenLehramtFachrichtung(final Long idLehramt, final Long idFachrichtung, final boolean result) {
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);

		List<LehrerFachrichtungEintrag> idFachrichtungen = new ArrayList<>();
		if (idFachrichtung != null) {
			LehrerFachrichtungEintrag lehrerFachrichtungEintrag1 = new LehrerFachrichtungEintrag();
			lehrerFachrichtungEintrag1.idFachrichtung = idFachrichtung;
			List<LehrerFachrichtungEintrag> listLehrerFachrichtungEintrag = new ArrayList<>();
			listLehrerFachrichtungEintrag.add(lehrerFachrichtungEintrag1);
			idFachrichtungen.add(lehrerFachrichtungEintrag1);
		}
		final ValidatorLplf10LehrerPersonaldatenLehramtFachrichtung validator =
				new ValidatorLplf10LehrerPersonaldatenLehramtFachrichtung(() -> 0, () -> idLehramt, () -> idFachrichtungen, kontext);
		assertEquals(result, validator.pruefe());
	}

}
