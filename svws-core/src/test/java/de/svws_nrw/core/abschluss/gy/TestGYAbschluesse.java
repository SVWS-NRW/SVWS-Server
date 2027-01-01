package de.svws_nrw.core.abschluss.gy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.base.ResourceUtils;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;

/**
 * Diese Klasse testet die Abschlussberechnung am Gymnasium. Die Testfälle mit Notenbildern liegen als JSON-Dateien in dem
 * Ressourcen-Ordner zu diesem Package.
 */
@DisplayName("Teste die Abschlussberechnung für das Gymnasium")
class TestGYAbschluesse {

	/** Alle Fächer gut */
	private static final String GUT = "D:2 M:2 E:2 F7:2 BI:2 GE:2 KU:2 SP:2 LBNW:2 LBAL:2";

	/** Die Testfälle mit Notenbildern, zugeordnet zu ihrer Bezeichnung */
	private static Map<String, GYAbschlussTestfall> testfaelle;

	/** Die einzelnen Prüfungen, zugeordnet zu ihrer Bezeichnung */
	private static final Map<String, BiFunction<AbschlussFaecher, Boolean, AbschlussErgebnis>> PRUEFUNGEN = Map.of(
			"Versetzung", (input, mahnungen) -> new ServiceGYVersetzung().berechne(input, mahnungen),
			"ESA", (input, mahnungen) -> new ServiceGYAbschlussESA().berechne(input),
			"EESA", (input, mahnungen) -> new ServiceGYAbschlussEESA().berechne(input),
			"MSA", (input, mahnungen) -> new ServiceGYAbschlussMSA().berechne(input),
			"Q1", (input, mahnungen) -> new ServiceGYZulassungQ1().berechne(input));

	/**
	 * Initialisiert die Core-Types und lädt die Testfälle.
	 *
	 * @throws IOException   falls die Testfälle nicht geladen werden können
	 */
	@BeforeAll
	static void setup() throws IOException {
		ASDCoreTypeUtils.initAll();
		testfaelle = ResourceUtils.json2Classes("de.svws_nrw.core.abschluss.gy", "gyabschlusstest_", GYAbschlussTestfall.class);
	}

	/**
	 * Erstellt die Eingabedaten aus einer Kurzschreibweise, z.B. "D:3 F7:4:2". Fehlende Positionen der Fremdsprachen werden ergänzt.
	 *
	 * @param jahrgang   der Jahrgang
	 * @param noten      die Fächer mit ihren Noten und ggf. der Position in der Sprachenfolge oder der Kursart
	 *
	 * @return die Eingabedaten
	 */
	private static AbschlussFaecher input(final String jahrgang, final String noten) {
		final AbschlussFaecher input = new AbschlussFaecher();
		input.idSchueler = 4711L;
		input.schuljahr = 2026;
		input.abschnitt = 2;
		input.jahrgang = jahrgang;
		input.schulgliederung = "GY9";
		for (final String eintrag : noten.split(" ")) {
			final String[] teile = eintrag.split(":");
			final String angabe = (teile.length > 2) ? teile[2] : null;
			final AbschlussFach fach = new AbschlussFach();
			fach.kuerzel = teile[0];
			fach.note = Integer.parseInt(teile[1]);
			fach.istFremdsprache = fach.kuerzel.matches("E|F|S|SR|[A-Z][5-9]");
			if ((angabe != null) && angabe.matches("\\d")) {
				fach.positionSprachenfolge = Integer.parseInt(angabe);
			} else {
				fach.kursart = angabe;
			}
			input.faecher.add(fach);
		}
		GYAbschlussManager.setPositionenFremdsprachen(input.faecher);
		return input;
	}

	private static String jahrgang(final String pruefung) {
		return "ESA".equals(pruefung) ? "09" : "10";
	}

	private static void assertFehler(final String pruefung, final AbschlussFaecher input) {
		final AbschlussErgebnis ergebnis = PRUEFUNGEN.get(pruefung).apply(input, true);
		assertFalse(ergebnis.erworben);
		assertNull(ergebnis.abschluss);
		assertNull(ergebnis.npFaecher);
	}


	/**
	 * Prüft alle Testfälle mit Notenbildern.
	 *
	 * @return die einzelnen Tests
	 */
	@TestFactory
	@DisplayName("Notenbilder")
	Stream<DynamicTest> testNotenbilder() {
		assertFalse(testfaelle.isEmpty());
		return testfaelle.entrySet().stream().flatMap(e -> Stream.of(
				testNotenbild(e, "Versetzung", e.getValue().versetzung),
				testNotenbild(e, "ESA", e.getValue().esa),
				testNotenbild(e, "EESA", e.getValue().eesa),
				testNotenbild(e, "MSA", e.getValue().msa),
				testNotenbild(e, "Q1", e.getValue().q1)).flatMap(s -> s));
	}

	private static Stream<DynamicTest> testNotenbild(final Map.Entry<String, GYAbschlussTestfall> testfall, final String pruefung,
			final AbschlussErgebnis erwartet) {
		if (erwartet == null) {
			return Stream.empty();
		}
		return Stream.of(DynamicTest.dynamicTest(testfall.getKey() + " | " + pruefung, () -> {
			GYAbschlussManager.setPositionenFremdsprachen(testfall.getValue().input.faecher);
			final AbschlussErgebnis ergebnis = PRUEFUNGEN.get(pruefung).apply(testfall.getValue().input, testfall.getValue().mahnungenBeruecksichtigen);
			assertEquals(erwartet.erworben, ergebnis.erworben, "erworben");
			assertEquals(erwartet.abschluss, ergebnis.abschluss, "Abschluss");
			assertEquals((erwartet.npFaecher == null) ? null : new HashSet<>(erwartet.npFaecher),
					(ergebnis.npFaecher == null) ? null : new HashSet<>(ergebnis.npFaecher), "Nachprüfungsfächer");
		}));
	}


	/**
	 * Fehlende und ungültige Noten dürfen nicht gewertet werden.
	 *
	 * @param pruefung   die Prüfung
	 */
	@ParameterizedTest
	@ValueSource(strings = { "Versetzung", "ESA", "EESA", "MSA", "Q1" })
	@DisplayName("Eingabefehler | ungültige Note, doppeltes Fach, fehlendes Pflichtfach, fehlende Angaben")
	void testEingabefehler(final String pruefung) {
		final String jahrgang = jahrgang(pruefung);
		assertTrue(PRUEFUNGEN.get(pruefung).apply(input(jahrgang, GUT), true).erworben);
		assertFehler(pruefung, input(jahrgang, GUT + " MU:0"));
		assertFehler(pruefung, input(jahrgang, GUT + " MU:7"));
		assertFehler(pruefung, input(jahrgang, GUT + " KU:2"));
		for (final String fach : List.of("D:2 ", "M:2 ")) {
			assertFehler(pruefung, input(jahrgang, GUT.replaceFirst("(^| )" + fach, "$1")));
		}
		assertFehler(pruefung, input(jahrgang, GUT.replace("E:2 F7:2 ", "")));
		final AbschlussFaecher mitNull = input(jahrgang, GUT);
		mitNull.faecher.add(null);
		assertFehler(pruefung, mitNull);
		final AbschlussFaecher ohneListe = input(jahrgang, GUT);
		ohneListe.faecher = null;
		assertFehler(pruefung, ohneListe);
	}


	/**
	 * Prüft das Gesamtergebnis.
	 *
	 * @param jahrgang       der Jahrgang
	 * @param noten          die Noten
	 * @param bisher         der bisherige Abschluss
	 * @param vermerk        der erwartete Versetzungsvermerk
	 * @param abschluss      der erwartete Abschluss
	 * @param abschlussart   die erwartete Abschlussart
	 * @param npFaecher      die erwarteten Nachprüfungsfächer
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | Vermerk, Abschluss, Abschlussart und Nachprüfungsfächer")
	@CsvSource(nullValues = "-", value = {
			"06, D:4 M:3 E:5 BI:4, -, V, -, 0, ''",
			"06, D:4 M:4 E:5 BI:4, -, N, -, 0, ''",
			"07, D:4 M:4 E:4 L7:5 BI:4, -, NP, -, 0, L7",
			"08, D:3 M:3 E:3 F7:5 BI:5, -, NP, -, 0, 'F7,BI'",
			// Eine dritte Fremdsprache gehört zu den übrigen Fächern
			"09, D:3 M:3 E:3 F7:3 S9:5 BI:5, -, V, HA9, 1, ''",
			// Ohne Versetzung ist der ESA gesondert zu prüfen
			"09, D:3 M:3 E:5 F7:5 BI:3, -, NP, HA9A, 1, 'E,F7'",
			"09, D:5 M:6 E:3 F7:3 BI:3, -, N, -, 3, D",
			"09, D:6 M:3 E:3 F7:3 BI:3, -, N, -, 2, ''",
			// Mit der Versetzung sind der MSA und die Berechtigung zum Besuch der Oberstufe verbunden
			"10, D:3 M:3 E:3 F7:3 BI:3, HA9, V, MSA_Q, 1, ''",
			"10, D:4 M:4 F5:5:1 E:3:2 BI:4, HA9, V, MSA_Q, 1, ''",
			// Die Zulassung zur Qualifikationsphase ergibt sich nur aus dem Protokoll
			"10, D:2 M:2 E:2 F7:2 BI:2 GE:2, HA9, V, MSA_Q, 1, ''",
			// Der MSA kann auch ohne die Versetzung erworben werden
			"10, D:3 M:2 E:3 F7:5 BI:5, HA9, NP, MSA, 1, 'F7,BI'",
			"10, D:5 M:2 E:3 F7:3 BI:6, HA9, N, MSA, 1, ''",
			"10, D:5 M:4 E:4 F7:4 BI:3 LBNW:3 LBAL:3, HA9, N, HA10, 1, ''",
			"10, D:4 M:4 E:4 F7:4 BI:5 PH:5 LBNW:4 LBAL:4, HA9, NP, HA10, 1, 'BI,PH'",
			"10, D:5 M:4 E:4 F7:4 BI:4 LBNW:5 LBAL:4, HA9, NP, -, 3, LBNW",
			"10, D:6 M:4 E:4 F7:4 BI:4 LBNW:4 LBAL:4, HA9, N, -, 2, ''",
			"10, D:6 M:4 E:4 F7:4 BI:4 LBNW:4 LBAL:4, -, N, -, 2, ''"
	})
	void testGesamtberechnung(final String jahrgang, final String noten, final SchulabschlussAllgemeinbildend bisher, final String vermerk,
			final SchulabschlussAllgemeinbildend abschluss, final long abschlussart, final String npFaecher) {
		final AbschlussFaecher input = input(jahrgang, noten);
		input.idAbschlussBisher = (bisher == null) ? null : bisher.daten(2025).id;
		final Abschlussberechnung ergebnis = new ServiceGYAbschlussberechnung().berechne(input, true, 2);
		final String log = String.join("\n", ergebnis.log);
		assertTrue(ergebnis.istBerechnet, log);
		assertEquals(4711L, ergebnis.daten.idSchueler);
		assertEquals("APO-SI05", ergebnis.daten.pruefungsordnung);
		assertEquals(vermerk, Versetzungsvermerk.data().getEintragByID(ergebnis.daten.idVersetzungsvermerk).kuerzel, log);
		assertEquals((abschluss == null) ? null : abschluss.daten(2026).id, ergebnis.daten.idAbschluss, log);
		assertEquals(abschlussart, ergebnis.daten.idAbschlussart, log);
		assertEquals(npFaecher, String.join(",", ergebnis.daten.npFaecher), log);
		assertEquals(log, ergebnis.daten.textErgebnisPruefungsalgorithmus);
	}

	/**
	 * Vor dem Ende des Schuljahres wird nur ein fehlender ESA in der Klasse 10 mit dem Halbjahreszeugnis erworben (§ 40 Abs. 5 APO-S I). Dafür
	 * gelten die Versetzungsanforderungen des Gymnasiums, die Lernbereichsnoten sind nicht erforderlich.
	 *
	 * @param jahrgang   der Jahrgang
	 * @param noten      die Noten
	 * @param bisher     der bisherige Abschluss
	 * @param hatESA     gibt an, ob der ESA erworben wird
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | im ersten Halbjahr kein Ergebnis außer dem nachträglichen Erwerb des ESA in Klasse 10")
	@CsvSource(nullValues = "-", value = {
			"10, D:4 M:3 E:5 F7:4 BI:4, -, true",
			"10, D:4 M:4 E:4 F7:4 BI:4, HA9, false",
			"10, D:4 M:4 E:5 F7:4 BI:4, -, false",
			"09, D:3 M:3 E:3 F7:3 BI:3, -, false"
	})
	void testGesamtberechnungHalbjahr(final String jahrgang, final String noten, final SchulabschlussAllgemeinbildend bisher, final boolean hatESA) {
		final AbschlussFaecher input = input(jahrgang, noten);
		input.abschnitt = 1;
		input.idAbschlussBisher = (bisher == null) ? null : bisher.daten(2025).id;
		final Abschlussberechnung ergebnis = new ServiceGYAbschlussberechnung().berechne(input, true, 2);
		assertTrue(ergebnis.istBerechnet);
		assertEquals(hatESA ? SchulabschlussAllgemeinbildend.HA9.daten(2026).id : null, ergebnis.daten.idAbschluss);
		assertNull(ergebnis.daten.idVersetzungsvermerk);
		assertTrue(ergebnis.daten.npFaecher.isEmpty());
	}

	/**
	 * Ist eine Berechnung nicht möglich, so enthält das Ergebnis nur den Grund im Log.
	 *
	 * @param jahrgang       der Jahrgang
	 * @param gliederung     die Schulgliederung
	 * @param zieldifferent  gibt an, ob der Schüler zieldifferent unterrichtet wird
	 * @param noten          die Noten
	 * @param meldung        ein Teil der erwarteten Meldung
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | keine Berechnung möglich")
	@CsvSource(value = {
			"05, GY9, false, D:3 M:3 E:3, findet am Gymnasium keine Versetzung nach der APO-S I statt",
			"EF, GY9, false, D:3 M:3 E:3 F7:3, findet am Gymnasium keine Versetzung nach der APO-S I statt",
			"08, GY9, true, D:3 M:3 E:3 F7:3, zieldifferent",
			"08, GY8, false, D:3 M:3 E:3 F7:3, achtjährigem Bildungsgang",
			"08, GY9, false, D:3 E:3 F7:3, Fach M",
			"08, GY9, false, D:3 M:3 BI:3, die erste Fremdsprache",
			"07, GY9, false, D:3 M:3 E:3, die zweite Fremdsprache",
			"10, GY9, false, D:3 M:3 E:3 L7:3:FS3, 'die zweite Fremdsprache gefunden. Das Fach L7 hat die Kursart FS3 des Wahlpflichtunterrichts der Klassen 9 und 10, beginnt nach dem Statistikkürzel aber bereits in der Klasse 7.'",
			"08, GY9, false, D:3 M:3 E:3 F7:3 L7:3, 'Sprachenfolge ist unklar: F7, L7'",
			"10, GY9, false, D:3 M:3 F7:3, Fach E",
			"10, GY9, false, D:3 M:3 E:3 S8:3, die zweite Fremdsprache",
			"10, GY9, false, D:5 M:4 E:4 F7:4 LBNW:3, es fehlt die Lernbereichsnote für Gesellschaftslehre (VV 41.1.3)",
			"10, GY9, false, D:5 M:4 E:4 F7:4 LBAL:3, 'Es wird kein Ergebnis eingetragen, da der MSA nicht erreicht ist und der EESA nicht festgestellt werden kann.'"
	})
	void testGesamtberechnungFehler(final String jahrgang, final String gliederung, final boolean zieldifferent, final String noten, final String meldung) {
		final AbschlussFaecher input = input(jahrgang, noten);
		input.schulgliederung = gliederung;
		input.istZieldifferent = zieldifferent;
		final Abschlussberechnung ergebnis = new ServiceGYAbschlussberechnung().berechne(input, true, 2);
		assertFalse(ergebnis.istBerechnet);
		assertNull(ergebnis.daten.idVersetzungsvermerk);
		assertNull(ergebnis.daten.idAbschluss);
		final String log = String.join("\n", ergebnis.log);
		assertTrue(log.contains(meldung), log);
	}

	/**
	 * Prüft die Zuordnung der Fremdsprachen, zu denen es keine Angabe in der Sprachenfolge gibt.
	 *
	 * @param faecher      die Fremdsprachen und ggf. die Position in der Sprachenfolge oder die Kursart
	 * @param positionen   die erwarteten Positionen, 0 bei einer unklaren Position
	 */
	@ParameterizedTest
	@DisplayName("Sprachenfolge | fehlende Positionen ergeben sich aus dem Beginn, nicht eindeutige bleiben leer")
	@CsvSource(value = {
			// Ohne Angaben: Klasse 5 erste, Klasse 6 oder 7 zweite, danach dritte Fremdsprache
			"E:3 F6:3 S8:3, 1 2 3",
			"E:3 F7:3 S9:3, 1 2 3",
			"E:3 S9:3, 1 3",
			"F7:3 L5:3, 2 1",
			"E:3 F5:3, 2 1",
			"E:3 F:3:WPIGY, 1 2",
			// Der Wahlpflichtunterricht der Klassen 9 und 10 umfasst nur die dritte Fremdsprache, unabhängig von dem Beginn
			"E:3 L7:3:FS3, 1 3",
			"E:3 L7:3:F3, 1 3",
			"E:3 F7:3 SR:3:FS3, 1 2 3",
			"E:3 F7:3 L7:3:WPII, 1 2 3",
			"E:3 F7:3 L7:3:SPA, 1 2 3",
			// Bereits vergebene Positionen werden nicht erneut vergeben
			"E:3:2 F5:3, 2 1",
			"E:3 L5:3:1, 2 1",
			"E:3:1 F7:3:2 L7:3, 1 2 3",
			"E:3:1 F7:3:2 S:3, 1 2 3",
			"E:3:2 L7:3 F7:3:1, 2 3 1",
			// Nicht eindeutig
			"E:3 F:3, 1 0",
			"E:3:1 F:3, 1 0",
			"E:3 F7:3 L7:3, 1 0 0",
			"E:3 F5:3 L7:3, 0 1 0",
			"E:3:1 F7:3:1 L7:3:2, 0 0 2"
	})
	void testPositionenFremdsprachen(final String faecher, final String positionen) {
		assertEquals(positionen, String.join(" ", input("10", "D:3 M:3 " + faecher).faecher.stream().skip(2)
				.map(f -> (f.positionSprachenfolge == null) ? "0" : f.positionSprachenfolge.toString()).toList()));
	}

	/**
	 * Prüft die Fächer der Fächergruppe 1. Die erste und zweite Fremdsprache ergeben sich aus der Sprachenfolge.
	 *
	 * @param noten           die Noten
	 * @param fg1Versetzung   die Fächer bei der Versetzung
	 * @param fg1MSA          die Fächer beim MSA
	 */
	@ParameterizedTest
	@DisplayName("Fächergruppe 1 | erste und zweite Fremdsprache")
	@CsvSource(value = {
			"D:3 M:3 E:3 BI:3, 'D,M,E', 'D,M,E'",
			"D:3 M:3 E:3:1 F7:3:2 S9:3:3, 'D,M,E,F7', 'D,M,E,F7'",
			"D:3 M:3 E:3:2 F5:3:1 L7:3:3, 'D,M,F5,E', 'D,M,E,F5'",
			"D:3 M:3 E:3:2 F5:3, 'D,M,F5,E', 'D,M,E,F5'",
			"D:3 M:3 S9:3 F7:3 E:3, 'D,M,E,F7', 'D,M,E,F7'",
			"D:3 M:3 E:3 S8:3, 'D,M,E', 'D,M,E'",
			"D:3 M:3 F7:3 L5:3, 'D,M,L5,F7', 'D,M,E,F7'"
	})
	void testFaechergruppe1(final String noten, final String fg1Versetzung, final String fg1MSA) {
		final AbschlussFaecher input = input("10", noten);
		assertEquals(fg1Versetzung, String.join(",", GYAbschlussManager.getFaecherFG1(input.faecher)));
		assertEquals(fg1MSA, String.join(",", GYAbschlussManager.getFaecherFG1MSA(input.faecher)));
	}

	/**
	 * Prüft, welche Abschlüsse in den Jahrgängen erworben werden können.
	 *
	 * @param jahrgang     der Jahrgang
	 * @param abschluesse  die erwarteten Abschlüsse
	 */
	@ParameterizedTest
	@DisplayName("getAbschluesse")
	@CsvSource(nullValues = "-", value = { "-, ''", "08, ''", "09, 'HA9A,HA9'", "10, 'HA9,HA10,MSA,MSA_Q,MSA_Q1'" })
	void testAbschluesse(final String jahrgang, final String abschluesse) {
		assertEquals(abschluesse, String.join(",", GYAbschlussManager.getAbschluesse(jahrgang).stream().map(Enum::name).toList()));
	}

}
