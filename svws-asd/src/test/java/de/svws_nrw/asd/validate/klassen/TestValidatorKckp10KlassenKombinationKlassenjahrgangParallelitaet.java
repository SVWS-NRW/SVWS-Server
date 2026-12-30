package de.svws_nrw.asd.validate.klassen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.statistik.KlassenStatistikGesamt;
import de.svws_nrw.asd.data.statistik.StatistikGesamt;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.json.JsonReader;
import de.svws_nrw.asd.validate.ValidatorKontext;

@DisplayName("Tests ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet")
class TestValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet {

	/** Stammdaten der Schule */
	static final StatistikGesamt testdaten_001 =
			JsonReader.fromResource("de/svws_nrw/asd/validate/Testdaten_001_StatistikGesamt.json", StatistikGesamt.class);

	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	@DisplayName("Tests ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, nullValues = "null", textBlock = """
			JG_TEXT,  PARALL,  PARALL2,  EXPECTED
			05     ,  a,       b,        true
			05     ,  a,       a,        false
			null   ,  a,       a,        true
			null   ,  a,       null,     true
		""")
	void testValidatorKckp10KlassenKlassenart(final Long jg, final String parallelitaet, final String parallelitaet2, final boolean expected) {
		final List<KlassenStatistikGesamt> listKlassenStatistikGesamt = new ArrayList<>();

		if (jg != null) {
			final KlassenStatistikGesamt klasse1 = new KlassenStatistikGesamt();
			klasse1.idJahrgang = jg;
			klasse1.parallelitaet = parallelitaet;
			listKlassenStatistikGesamt.add(klasse1);
			final KlassenStatistikGesamt klasse2 = new KlassenStatistikGesamt();
			klasse2.idJahrgang = jg;
			klasse2.parallelitaet = parallelitaet2;
			listKlassenStatistikGesamt.add(klasse2);
		}
		if (jg == null & parallelitaet2 == null) {
			final KlassenStatistikGesamt klasse1 = new KlassenStatistikGesamt();
			klasse1.idJahrgang = jg;
			klasse1.parallelitaet = parallelitaet;
			listKlassenStatistikGesamt.add(klasse1);
		}
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);

		final ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet validator =
				new ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet(
						() -> listKlassenStatistikGesamt,
						() -> null,
						kontext);

		assertEquals(expected, validator.pruefe());
	}

	@DisplayName("pruefe: mit angegebener Klasse wird nur eine Dopplung der Kombination dieser Klasse gemeldet")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = """
			ID_KLASSE,  EXPECTED
			1        ,  true
			2        ,  false
			3        ,  false
			4        ,  true
			5        ,  false
			6        ,  false
			99       ,  true
		""")
	void pruefe_withIdKlasse_reportsOnlyDuplicateOfKlasse(final long idKlasse, final boolean expected) {
		final List<KlassenStatistikGesamt> listKlassenStatistikGesamt = List.of(
				createKlasse(1, 5L, "a"),
				createKlasse(2, 5L, "b"),
				createKlasse(3, 5L, "b"),
				createKlasse(4, null, "b"),
				createKlasse(5, 6L, null),
				createKlasse(6, 6L, ""));

		final var validator = createValidator(listKlassenStatistikGesamt, idKlasse);

		assertEquals(expected, validator.pruefe());
	}

	@DisplayName("pruefe: alle Klassen werden gegeneinander geprüft, Klassen ohne Jahrgang werden ausgelassen")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, nullValues = "null", textBlock = """
			PARALL1,  PARALL2,  EXPECTED
			a      ,  b      ,  true
			a      ,  a      ,  false
			null   ,  null   ,  false
			null   ,  ''     ,  false
			null   ,  a      ,  true
		""")
	void pruefe_withoutIdKlasse_skipsKlassenWithoutJahrgang(final String parallelitaet1, final String parallelitaet2, final boolean expected) {
		final List<KlassenStatistikGesamt> listKlassenStatistikGesamt = List.of(
				createKlasse(1, null, "a"),
				createKlasse(2, 5L, parallelitaet1),
				createKlasse(3, 5L, parallelitaet2));

		final var validator = createValidator(listKlassenStatistikGesamt, null);

		assertEquals(expected, validator.pruefe());
	}

	@DisplayName("pruefe: die Fehlermeldung unterscheidet die Prüfung aller Klassen von der Prüfung einer Klasse")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, nullValues = "null", delimiter = ';', textBlock = """
			ID_KLASSE;  FEHLERMELDUNG
			null     ;  Es existieren mehrere Klassen mit derselben Kombination von Klassenjahrgang und Parallelitaet.
			2        ;  Die Kombination von Klassenjahrgang und Parallelitaet existiert bereits.
		""")
	void pruefe_duplicate_reportsFehlermeldungDependingOnIdKlasse(final Long idKlasse, final String fehlermeldung) {
		final List<KlassenStatistikGesamt> listKlassenStatistikGesamt = List.of(
				createKlasse(1, 5L, "a"),
				createKlasse(2, 5L, "a"));
		final var validator = createValidator(listKlassenStatistikGesamt, idKlasse);

		validator.pruefe();

		assertEquals(fehlermeldung, validator.getFehler().get(0).getFehlermeldung());
	}

	@DisplayName("run: an BK und SB wird die Kombination nicht geprüft, da dort keine Parallelität angegeben wird")
	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = """
			SCHULFORM,  EXPECTED
			BK       ,  true
			SB       ,  true
			GY       ,  false
			WB       ,  false
		""")
	void run_withoutParallelitaet_dependsOnSchulform(final Schulform schulform, final boolean expected) {
		final List<KlassenStatistikGesamt> klassen = List.of(
				createKlasse(1, 5L, null),
				createKlasse(2, 5L, null));
		final ValidatorKontext kontext = new ValidatorKontext(testdaten_001.schule.schulNr, schulform, testdaten_001.schule.abschnitte,
				testdaten_001.schule.idSchuljahresabschnitt, true);

		assertEquals(expected, new ValidatorKckpKlassenKombinationKlassenjahrgangParallelitaet(() -> klassen, () -> null, kontext).run());
		assertEquals(expected, new ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet(() -> klassen, () -> null, kontext).run());
	}

	private static ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet createValidator(final List<KlassenStatistikGesamt> klassen,
			final Long idKlasse) {
		final ValidatorKontext kontext =
				new ValidatorKontext(testdaten_001.schule.schulNr, Schulform.data().getWertByKuerzelOrException(testdaten_001.schule.schulform),
						testdaten_001.schule.abschnitte, testdaten_001.schule.idSchuljahresabschnitt, true);
		return new ValidatorKckp10KlassenKombinationKlassenjahrgangParallelitaet(() -> klassen, () -> idKlasse, kontext);
	}

	private static KlassenStatistikGesamt createKlasse(final long id, final Long idJahrgang, final String parallelitaet) {
		final KlassenStatistikGesamt klasse = new KlassenStatistikGesamt();
		klasse.id = id;
		klasse.idJahrgang = idJahrgang;
		klasse.parallelitaet = parallelitaet;
		return klasse;
	}
}
