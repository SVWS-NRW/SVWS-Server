package de.svws_nrw.asd.validate.lehrer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.lehrer.LehrerPersonalabschnittsdatenAnrechnungsstunden;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;

/**
 * <p> Testklasse für die Validatoren
 * <ul>
 *   <li> {@link ValidatorLppa16LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen}
 * </ul>
 * </p>
 */
@DisplayName("Tests ValidatorLppa16LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen")
class TestValidatorLppa16LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen {

	/** Liste der Minderleistungen */
	List<LehrerPersonalabschnittsdatenAnrechnungsstunden> minderleistung = new ArrayList<>();

	// Katalog-IDs (historie.id):
	// LehrerMinderleistungsarten: 37 = 'ID_200', 38 = 'ID_210'
	private static final String TESTDATEN = """
			idGrund1 , idGrund2 , liste, result
			null     , null     , ja   , true
			37       , null     , ja   , true
			37       , 38       , null , true
			37       , 38       , ja   , true
			37       , 37       , ja   , false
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
	 * Test von ValidatorLppa16LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen
	 *
	 * @param idGrund1   die erste Minderleistungs-ID
	 * @param idGrund2   die zweite Minderleistungs-ID
	 * @param liste      ist eine Liste vorhanden?
	 * @param result     gibt an, welches Ergebnis bei den Testdaten erwartet wird
	 */
	@DisplayName("Tests für ValidatorLppa16LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorLppa16LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen(
			final Long idGrund1,
			final Long idGrund2,
			final String liste,
			final boolean result) {
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);

		if (liste != null) {
			final LehrerPersonalabschnittsdatenAnrechnungsstunden eintrag1 = new LehrerPersonalabschnittsdatenAnrechnungsstunden();
			eintrag1.idGrund = idGrund1;
			minderleistung.add(eintrag1);
			final LehrerPersonalabschnittsdatenAnrechnungsstunden eintrag2 = new LehrerPersonalabschnittsdatenAnrechnungsstunden();
			eintrag2.idGrund = idGrund2;
			minderleistung.add(eintrag2);
		} else {
			minderleistung = null;
		}

		final ValidatorLppa16LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen validator =
				new ValidatorLppa16LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen(() -> minderleistung, kontext);
		assertEquals(result, validator.pruefe());
	}

}
