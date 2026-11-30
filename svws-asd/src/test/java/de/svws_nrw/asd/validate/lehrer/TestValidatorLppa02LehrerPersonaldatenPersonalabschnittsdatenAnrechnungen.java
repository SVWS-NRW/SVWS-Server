package de.svws_nrw.asd.validate.lehrer;

import static org.assertj.core.api.Assertions.assertThat;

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
 * Testklasse für den Validator {@link ValidatorLppa02LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen}.
 */
@DisplayName("Teste den Validator für die zeitliche Gültigkeit von Anrechnungsgründen (LPPA02)")
class TestValidatorLppa02LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen {

	/** Stammdaten der Schule für den Kontext. */
	private static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	/** Liste der Anrechnungen. */
	List<LehrerPersonalabschnittsdatenAnrechnungsstunden> anrechnungenListe = new ArrayList<>();

	/**
	 * Testdaten basierend auf LehrerAnrechnungsgrund.json:
	 * Spalte 0: idGrund (Die numerische ID aus der Katalog-Historie)
	 * Spalte 1: Schuljahr
	 * Spalte 2: Liste vorhanden
	 * Spalte 3: Erwartetes Ergebnis (true = gültig im Schuljahr, false = ungültig/Fehler)
	 */
	private static final String LPPA02_TESTDATEN = """
			310000, 2010, ja   , true
			310000, 2009, null , true
			310000, 2009, ja   , false
			""";

	/**
	 * Initialisiert die Core-Types für die Tests.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	@DisplayName("LPPA02: Prüfung der zeitlichen Gültigkeit")
	@ParameterizedTest(name = "ID {0} und Jahr {1} mit Liste {2} ergibt {3}")
	@CsvSource(textBlock = LPPA02_TESTDATEN, nullValues = { "null" })
	void testValidatorLppa02AnrechnungsstundenZeitlicheGueltigkeit(
			final Long idGrund,
			final int schuljahr,
			final String listeVorh,
			final boolean expectedResult) {
		final ValidatorKontext kontext = new ValidatorKontext(
				testdaten_001.schule.schulNr,
				Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
				testdaten_001.schule.abschnitte,
				testdaten_001.schule.idSchuljahresabschnitt,
				true);

		if (listeVorh != null) {
			final LehrerPersonalabschnittsdatenAnrechnungsstunden eintrag = new LehrerPersonalabschnittsdatenAnrechnungsstunden();
			eintrag.idGrund = idGrund;
			anrechnungenListe.add(eintrag);
		} else {
			anrechnungenListe = null;
		}

		final ValidatorLppa02LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen validator =
				new ValidatorLppa02LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen(
						() -> schuljahr,
						() -> anrechnungenListe,
						() -> null,
						() -> null,
						() -> null,
						() -> null,
						() -> null,
						() -> null,
						() -> null,
						kontext);

		assertThat(validator.pruefe())
				.isEqualTo(expectedResult);
	}
}
