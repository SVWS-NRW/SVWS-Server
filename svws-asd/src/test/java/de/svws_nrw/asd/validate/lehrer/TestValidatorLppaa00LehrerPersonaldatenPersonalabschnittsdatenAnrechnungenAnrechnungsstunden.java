package de.svws_nrw.asd.validate.lehrer;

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
 * Testklasse für den Validator {@link ValidatorLppa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen}.
 */
@DisplayName("Test von ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden")
class TestValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden {

	/** Stammdaten der Schule für den Kontext. */
	private static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	/**
	 * Testdaten für die Pflichtfeldprüfung:
	 * Spalte 0: Anrechnungsstunden (Double-Wert oder null)
	 * Spalte 1: Erwartetes Ergebnis (boolean)
	 */
	private static final String TESTDATEN = """
			-1  , true
			47  , true
			4.3 , true
			null, false
			""";

	/**
	 * Initialisiert die Core-Types für die Tests.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	@DisplayName("LPPAA00: Test der Anrechnungsstunden")
	@ParameterizedTest(name = "Anrechnungsstunden={0} -> erwartet {1}")
	@CsvSource(textBlock = TESTDATEN, nullValues = { "null" })
	void testValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden(
			final Double anrechnungsstunden,
			final boolean result) {
		final ValidatorKontext kontext = new ValidatorKontext(
				testdaten_001.schule.schulNr,
				Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
				testdaten_001.schule.abschnitte,
				testdaten_001.schule.idSchuljahresabschnitt,
				true);

		final ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden validator =
				new ValidatorLppaa00LehrerPersonaldatenPersonalabschnittsdatenAnrechnungenAnrechnungsstunden(
						() -> anrechnungsstunden,
						kontext);

		assertEquals(result, validator.pruefe());
	}
}
