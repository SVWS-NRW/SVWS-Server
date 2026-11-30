package de.svws_nrw.asd.validate.lehrer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.lehrer.LehrerLehramtEintrag;
import de.svws_nrw.asd.data.lehrer.LehrerPersonalabschnittsdatenAnrechnungsstunden;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.lehrer.LehrerAnrechnungsgrund;
import de.svws_nrw.asd.types.lehrer.LehrerLehramt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;

/**
 * Testklasse für den Validator {@link ValidatorLppa10LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen}.
 */
@DisplayName("Teste den Validator LPPA10: Spezialprüfung für Schulverwaltungsassistenten")
class TestValidatorLppa10LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen {

	/** Stammdaten der Schule für den Kontext. */
	private static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	/** Liste der Anrechnungsstunden. */
	List<LehrerPersonalabschnittsdatenAnrechnungsstunden> anrechnungen = new ArrayList<>();

	/** Liste der Lehrämter. */
	List<LehrerLehramtEintrag> lehraemter = new ArrayList<>();

	/**
	 * Testdaten für die Exklusivitätsprüfung:
	 * Spalte 1: Bezeichner für das Lehramt (aus LehrerLehramt Enum)
	 * Spalte 2: Bezeichner für den Anrechnungsgrund (aus LehrerAnrechnungsgrund)
	 * Spalte 3: Liste Anrechnungsstunden vorhanden?
	 * Spalte 4: Liste Lehrämter vorhanden?
	 * Spalte 5: Erwartetes Ergebnis (true = OK, false = unzulässige Kombination)
	 */
	private static final String LPPA10_TESTDATEN = """
			ID_70, ID_935, ja   , ja   , true
			ID_70, ID_935, null , ja   , true
			ID_70, ID_935, ja   , null , true
			ID_70, ID_310, ja   , ja   , false
			ID_10, ID_310, ja   , ja   , true
			null,  ID_935, ja   , ja   , true
			ID_70, null  , ja   , ja   , true
			""";

	/**
	 * Initialisiert die Core-Types für die Tests.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	@DisplayName("LPPA10: Prüfung der Anrechnungsgründe bei Lehramt ID_70")
	@ParameterizedTest(name = "Lehramt {0} mit Grund {1} ListeAnrechstd {2} ListeLehrÄmter {3} -> erwartet {4}")
	@CsvSource(textBlock = LPPA10_TESTDATEN, nullValues = { "null" })
	void testValidatorLppa10Schulverwaltungsassistenz(
			final String lehramtKey,
			final String grundKey,
			final String listeAnrVorh,
			final String listeLehraVorh,
			final boolean expectedResult) {

		final ValidatorKontext kontext = new ValidatorKontext(
				testdaten_001.schule.schulNr,
				Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
				testdaten_001.schule.abschnitte,
				testdaten_001.schule.idSchuljahresabschnitt,
				true);

		// Lehrämter vorbereiten: Auflösung über Enum-Key und Schuljahr
		if (listeLehraVorh != null) {
			if (lehramtKey == null) {
				lehraemter.add(null);
			} else {
				final LehrerLehramt lehramt = LehrerLehramt.valueOf(lehramtKey);
				final LehrerLehramtEintrag le = new LehrerLehramtEintrag();
				le.idKatalogLehramt = lehramt.daten(kontext.getSchuljahr()).id;
				lehraemter.add(le);
			}
		} else {
			lehraemter = null;
		}

		// Anrechnungen vorbereiten: Auflösung über Katalog-Bezeichner
		if (listeAnrVorh != null) {
			if (grundKey == null) {
				anrechnungen.add(null);
			} else {
				final LehrerAnrechnungsgrund grund = LehrerAnrechnungsgrund.data().getWertByBezeichnerOrNull(grundKey);
				final LehrerPersonalabschnittsdatenAnrechnungsstunden an = new LehrerPersonalabschnittsdatenAnrechnungsstunden();
				an.idGrund = (grund != null) ? grund.daten(kontext.getSchuljahr()).id : null;
				an.anzahl = 1.0;
				anrechnungen.add(an);
			}
		} else {
			anrechnungen = null;
		}

		final ValidatorLppa10LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen validator =
				new ValidatorLppa10LehrerPersonaldatenPersonalabschnittsdatenAnrechnungen(
						() -> anrechnungen,
						() -> lehraemter,
						kontext);

		assertEquals(expectedResult, validator.pruefe(),
				String.format("Fehlgeschlagen für Lehramt %s und Grund %s", lehramtKey, grundKey));
	}
}
