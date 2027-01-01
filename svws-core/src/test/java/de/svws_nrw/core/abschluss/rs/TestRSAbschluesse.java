package de.svws_nrw.core.abschluss.rs;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.base.ResourceUtils;
import de.svws_nrw.core.Service;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;

/**
 * Diese Klasse testet die Abschlussberechnung an der Realschule. Die Testfälle mit Notenbildern liegen als JSON-Dateien in dem
 * Ressourcen-Ordner zu diesem Package.
 */
@DisplayName("Teste die Abschlussberechnung für die Realschule")
class TestRSAbschluesse {

	/** Alle Fächer befriedigend */
	private static final String BEFRIEDIGEND = "D:3 M:3 E:3 WP1:3 BI:3 GE:3 KU:3 SP:3 LBNW:3 LBAL:3";

	/** Die Lernbereichsnoten, ohne die der EESA nicht festgestellt werden kann */
	private static final String LERNBEREICHSNOTEN = " LBNW:4 LBAL:4";

	/** Die Testfälle mit Notenbildern, zugeordnet zu ihrer Bezeichnung */
	private static Map<String, RSAbschlussTestfall> testfaelle;

	/** Die einzelnen Prüfungen, zugeordnet zu ihrer Bezeichnung */
	private static final Map<String, BiFunction<AbschlussFaecher, Boolean, AbschlussErgebnis>> PRUEFUNGEN = Map.of(
			"Versetzung", (input, mahnungen) -> new ServiceRSVersetzung().berechne(input, mahnungen),
			"ESA", (input, mahnungen) -> new ServiceRSAbschlussESA().berechne(input),
			"EESA", (input, mahnungen) -> new ServiceRSAbschlussEESA().berechne(input),
			"MSA", (input, mahnungen) -> new ServiceRSAbschlussMSA().berechne(input),
			"MSA_Q", (input, mahnungen) -> new ServiceRSBerechtigungMSAQ().berechne(input));

	/**
	 * Initialisiert die Core-Types und lädt die Testfälle.
	 *
	 * @throws IOException   falls die Testfälle nicht geladen werden können
	 */
	@BeforeAll
	static void setup() throws IOException {
		ASDCoreTypeUtils.initAll();
		testfaelle = ResourceUtils.json2Classes("de.svws_nrw.core.abschluss.rs", "rsabschlusstest_", RSAbschlussTestfall.class);
	}

	/**
	 * Erstellt die Eingabedaten aus einer Kurzschreibweise, z.B. "D:3 M:4".
	 *
	 * @param jahrgang   der Jahrgang
	 * @param noten      die Fächer mit ihren Noten
	 *
	 * @return die Eingabedaten
	 */
	private static AbschlussFaecher input(final String jahrgang, final String noten) {
		final AbschlussFaecher input = new AbschlussFaecher();
		input.idSchueler = 4711L;
		input.schuljahr = 2026;
		input.abschnitt = 2;
		input.jahrgang = jahrgang;
		for (final String eintrag : noten.split(" ")) {
			final AbschlussFach fach = new AbschlussFach();
			fach.kuerzel = eintrag.split(":")[0];
			fach.note = Integer.parseInt(eintrag.split(":")[1]);
			input.faecher.add(fach);
		}
		return input;
	}

	private static String jahrgang(final String pruefung) {
		return ("Versetzung".equals(pruefung) || "ESA".equals(pruefung)) ? "09" : "10";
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
				testNotenbild(e, "MSA_Q", e.getValue().msaQ)).flatMap(s -> s));
	}

	private static Stream<DynamicTest> testNotenbild(final Map.Entry<String, RSAbschlussTestfall> testfall, final String pruefung,
			final AbschlussErgebnis erwartet) {
		if (erwartet == null) {
			return Stream.empty();
		}
		return Stream.of(DynamicTest.dynamicTest(testfall.getKey() + " | " + pruefung, () -> {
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
	@ValueSource(strings = { "Versetzung", "ESA", "EESA", "MSA", "MSA_Q" })
	@DisplayName("Eingabefehler | ungültige Note, doppeltes Fach, fehlendes Pflichtfach, fehlende Angaben")
	void testEingabefehler(final String pruefung) {
		final String jahrgang = jahrgang(pruefung);
		assertTrue(PRUEFUNGEN.get(pruefung).apply(input(jahrgang, BEFRIEDIGEND), true).abschluss != null);
		assertFehler(pruefung, input(jahrgang, BEFRIEDIGEND + " MU:-1"));
		assertFehler(pruefung, input(jahrgang, BEFRIEDIGEND + " MU:0"));
		assertFehler(pruefung, input(jahrgang, BEFRIEDIGEND + " MU:7"));
		assertFehler(pruefung, input(jahrgang, BEFRIEDIGEND + " KU:3"));
		for (final String fach : List.of("D", "M", "E", "WP1")) {
			assertFehler(pruefung, input(jahrgang, BEFRIEDIGEND.replace(fach + ":3 ", "")));
		}
		final AbschlussFaecher mitNull = input(jahrgang, BEFRIEDIGEND);
		mitNull.faecher.add(null);
		assertFehler(pruefung, mitNull);
		final AbschlussFaecher ohneListe = input(jahrgang, BEFRIEDIGEND);
		ohneListe.faecher = null;
		assertFehler(pruefung, ohneListe);
		final AbschlussFaecher ohneKuerzel = input(jahrgang, BEFRIEDIGEND);
		ohneKuerzel.faecher.getFirst().kuerzel = null;
		assertFehler(pruefung, ohneKuerzel);
	}

	/**
	 * Fehlt das Fach des Wahlpflichtunterrichts, so nennt das Log die Fächer des Bereichs Wirtschaft und Arbeitswelt mit ihrer Kursart. An der
	 * Realschule werden diese nur im Wahlpflichtunterricht angeboten (§ 15 Abs. 2 APO-S I), so dass vermutlich die Kursart nicht stimmt.
	 *
	 * @param faecher   die Fächer anstelle des Faches des Wahlpflichtunterrichts
	 * @param hinweis   der erwartete Hinweis, leer, falls kein Hinweis erwartet wird
	 */
	@ParameterizedTest
	@DisplayName("Log | Hinweis auf die Kursart bei fehlendem Fach des Wahlpflichtunterrichts")
	@CsvSource(delimiter = ';', value = {
			"WX:3; ' Das Fach WX hat die Kursart PUK, erwartet wird eine Kursart, die mit WP1 beginnt.'",
			"WY:3; ' Das Fach WY hat die Kursart PUK, erwartet wird eine Kursart, die mit WP1 beginnt.'",
			"WX:3 WZ:3; ' Das Fach WX hat die Kursart PUK, erwartet wird eine Kursart, die mit WP1 beginnt."
					+ " Das Fach WZ hat die Kursart PUK, erwartet wird eine Kursart, die mit WP1 beginnt.'",
			"HW:3; ''"
	})
	void testLogKursartWahlpflicht(final String faecher, final String hinweis) {
		final AbschlussFaecher input = input("07", BEFRIEDIGEND.replace("WP1:3", faecher));
		input.faecher.forEach(f -> f.kursart = "PUK");
		final ServiceRSVersetzung service = new ServiceRSVersetzung();
		assertFalse(service.berechne(input, false).erworben);
		final List<String> log = service.getLog().getStrings();
		assertTrue(log.contains(" => Fehler: Es wurde keine Note für das Fach des Wahlpflichtunterrichts (WP1) gefunden." + hinweis), String.join("\n", log));
	}

	/**
	 * Ohne Kursart enthält der Hinweis das Kürzel der Schule und die fehlende Angabe.
	 */
	@Test
	@DisplayName("Log | Hinweis auf eine fehlende Kursart mit dem Kürzel der Schule")
	void testLogKursartWahlpflichtOhneAngabe() {
		final AbschlussFaecher input = input("07", BEFRIEDIGEND.replace("WP1:3", "WX:3"));
		input.faecher.stream().filter(f -> "WX".equals(f.kuerzel)).forEach(f -> f.kuerzelSchule = "WAH");
		final ServiceRSVersetzung service = new ServiceRSVersetzung();
		assertFalse(service.berechne(input, false).erworben);
		final String log = String.join("\n", service.getLog().getStrings());
		assertTrue(log.contains(" Das Fach WAH (WX) hat keine Kursart, erwartet wird eine Kursart, die mit WP1 beginnt."), log);
	}

	/**
	 * Fehlt die Angabe zur Fremdsprache, so wird das Fach nicht als Fremdsprache gewertet.
	 *
	 * @param pruefung   die Prüfung
	 */
	@ParameterizedTest
	@ValueSource(strings = { "Versetzung", "ESA", "EESA", "MSA", "MSA_Q" })
	@DisplayName("istFremdsprache | null ist zulässig")
	void testFremdspracheNull(final String pruefung) {
		final AbschlussFaecher input = input(jahrgang(pruefung), BEFRIEDIGEND);
		input.faecher.forEach(f -> f.istFremdsprache = null);
		assertTrue(PRUEFUNGEN.get(pruefung).apply(input, true).erworben);
	}

	/**
	 * Am Ende der Klasse 5 und der Klasse 10 findet keine Versetzung statt.
	 *
	 * @param jahrgang   der Jahrgang
	 */
	@ParameterizedTest
	@ValueSource(strings = { "05", "10", "9", "" })
	@DisplayName("Versetzung | Jahrgänge ohne Versetzung")
	void testVersetzungJahrgang(final String jahrgang) {
		assertFehler("Versetzung", input(jahrgang, BEFRIEDIGEND));
	}

	/**
	 * Lernbereichsnoten zählen nur beim EESA.
	 */
	@Test
	@DisplayName("Lernbereichsnoten | werden nur beim EESA berücksichtigt")
	void testLernbereichsnoten() {
		final String noten = BEFRIEDIGEND.replace("LBNW:3 LBAL:3", "LBNW:6 LBAL:6");
		assertTrue(PRUEFUNGEN.get("Versetzung").apply(input("09", noten), true).erworben);
		assertTrue(PRUEFUNGEN.get("ESA").apply(input("09", noten), true).erworben);
		assertFalse(PRUEFUNGEN.get("EESA").apply(input("10", noten), true).erworben);
		assertTrue(PRUEFUNGEN.get("MSA").apply(input("10", noten), true).erworben);
		assertTrue(PRUEFUNGEN.get("MSA_Q").apply(input("10", noten), true).erworben);
	}


	/**
	 * Prüft das Gesamtergebnis.
	 *
	 * @param jahrgang       der Jahrgang
	 * @param noten          die Noten
	 * @param vermerk        der erwartete Versetzungsvermerk
	 * @param abschluss      der erwartete Abschluss
	 * @param abschlussart   die erwartete Abschlussart
	 * @param npFaecher      die erwarteten Nachprüfungsfächer
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | Vermerk, Abschluss, Abschlussart und Nachprüfungsfächer")
	@CsvSource(nullValues = "-", value = {
			"06, D:3 M:3 E:3 BI:3, V, -, 0, ''",
			"06, D:5 M:4 E:4 BI:4, N, -, 0, ''",
			"07, D:5 M:4 E:4 WP1:4, NP, -, 0, D",
			"08, D:6 M:4 E:4 WP1:4, N, -, 0, ''",
			"09, D:3 M:3 E:3 WP1:3, V, HA9, 1, ''",
			// nicht versetzt, aber die Anforderungen für den ESA sind erfüllt
			"09, D:5 M:4 E:4 WP1:4, NP, HA9, 1, D",
			"09, D:4 M:4 E:4 WP1:6, N, HA9, 1, ''",
			"09, D:6 M:4 E:4 WP1:4, N, -, 2, ''",
			// Eine Nachprüfung führt nur zum ESA
			"09, D:4 M:4 E:4 WP1:6 BI:5 KU:5, N, -, 3, 'BI,KU'",
			"10, D:2 M:3 E:3 WP1:3, A, MSA_Q, 1, ''",
			"10, D:3 M:3 E:3 WP1:3 BI:4, A, MSA, 1, BI",
			"10, D:4 M:4 E:4 WP1:5, A, HA10, 1, WP1",
			// Eine Nachprüfung führt nur zum EESA
			"10, D:4 M:4 E:4 WP1:4 MU:5 KU:5 SP:5, NP, -, 3, 'MU,KU,SP'",
			"10, D:3 M:4 E:4 WP1:4 MU:5 KU:5 SP:5, NP, -, 3, 'MU,KU,SP'",
			"10, D:6 M:4 E:4 WP1:4, N, -, 2, ''"
	})
	void testGesamtberechnung(final String jahrgang, final String noten, final String vermerk, final String abschluss, final long abschlussart,
			final String npFaecher) {
		final AbschlussFaecher input = input(jahrgang, "10".equals(jahrgang) ? (noten + LERNBEREICHSNOTEN) : noten);
		if ("10".equals(jahrgang)) {
			input.idAbschlussBisher = SchulabschlussAllgemeinbildend.HA9.daten(2025).id;
		}
		final Abschlussberechnung ergebnis = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		assertTrue(ergebnis.istBerechnet);
		assertEquals(4711L, ergebnis.daten.idSchueler);
		assertEquals("APO-SI05", ergebnis.daten.pruefungsordnung);
		assertEquals(vermerk, Versetzungsvermerk.data().getEintragByID(ergebnis.daten.idVersetzungsvermerk).kuerzel);
		assertEquals(abschluss, (ergebnis.daten.idAbschluss == null) ? null
				: SchulabschlussAllgemeinbildend.data().getWertByID(ergebnis.daten.idAbschluss).name());
		assertEquals(abschlussart, ergebnis.daten.idAbschlussart);
		assertEquals(npFaecher, String.join(",", ergebnis.daten.npFaecher));
		assertFalse(ergebnis.log.isEmpty());
	}

	/**
	 * Die Nachprüfungsfächer werden mit den Kürzeln der Schule angegeben. Im Log steht dabei auch, als welches Fach sie gewertet werden.
	 */
	@Test
	@DisplayName("Gesamtberechnung | Kürzel der Schule bei den Nachprüfungsfächern und im Log")
	void testGesamtberechnungKuerzelSchule() {
		final AbschlussFaecher input = input("10", "D:4 M:4 E:4 WP1:5 BI:4 KU:4 LBNW:4 LBAL:4");
		input.faecher.get(3).kuerzelSchule = "F";
		input.faecher.get(4).kuerzelSchule = "BI";
		input.faecher.get(5).kuerzelSchule = " ";
		final Abschlussberechnung ergebnis = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		assertEquals(List.of("F"), ergebnis.daten.npFaecher);
		final String log = String.join("\n", ergebnis.log);
		assertTrue(log.contains("FG1: Fächer D: 4, M: 4, E: 4, F (WP1): 5"), log);
		assertTrue(log.contains("FG2: Fächer BI: 4, KU: 4"), log);
		assertTrue(log.contains("Nachprüfungsmöglichkeit(en) in F (WP1)"), log);
	}

	/**
	 * Prüft, dass sich aus dem Log ergibt, warum welche Noten gewertet werden und woran die Prüfung scheitert.
	 *
	 * @param pruefung   die Prüfung
	 * @param noten      die Noten
	 * @param zeilen     die erwarteten Zeilen, getrennt durch einen senkrechten Strich
	 */
	@ParameterizedTest
	@DisplayName("Log | Begründungen")
	@CsvSource(delimiter = ';', value = {
			"Versetzung; D:5 M:3 E:4 WP1:4 BI:5 KU:5; neben dem Defizit in FG1 ist nur ein Defizit in FG2 zulässig, vorhanden sind 2 (§ 26 Nr. 2)",
			"Versetzung; D:5 M:5 E:4 WP1:4; FG1: höchstens ein Defizit ist zulässig, vorhanden sind 2 (§ 26 Nr. 1)",
			"Versetzung; D:4 M:4 E:4 WP1:4 BI:5 KU:5 SP:5; FG2: höchstens zwei Defizite sind zulässig, vorhanden sind 3 (§ 26 Nr. 4)",
			"ESA; D:5 M:4 E:5 WP1:5 F7:5 BI:5 KU:5; M: Note 4 wird als 3 gewertet (VV 40.4)|E: Note 5 wird als 4 gewertet (VV 40.4)"
					+ "|F7: weitere Fremdsprache, wird nicht gewertet (VV 40.4)"
					+ "|neben dem Defizit in FG1 ist nur ein Defizit in FG2 zulässig, vorhanden sind 3 (§ 25 Abs. 1 Nr. 2)",
			"EESA; D:3 M:3 E:3 WP1:3 F7:5 BI:4 PH:4 GE:5 LBNW:4 LBAL:4; F7: weitere Fremdsprache, wird nicht gewertet (VV 41.1.3)"
					+ "|LBNW: Note 4 ersetzt die Noten in BI, PH (VV 41.1.3)"
					+ "|LBAL: Note 4 ersetzt die Noten in GE (VV 41.1.3)",
			"MSA; D:5 M:4 E:4 WP1:4 BI:4; In D ist keine Nachprüfung möglich, da es ein Fach der zentralen Prüfungen ist (§ 44 Abs. 3 Nr. 1)",
			"MSA_Q; D:4 M:2 E:3 WP1:4 BI:2 KU:5 SP:1; Gleiche D mit M aus|Gleiche WP1 mit BI aus|Gleiche KU mit SP aus",
			"MSA_Q; D:4 M:2 E:2 WP1:4; Gleiche D mit M aus|Gleiche WP1 mit E aus",
			"MSA_Q; D:3 M:3 E:3 WP1:4 BI:2 KU:5; nicht genügend Ausgleiche vorhanden: 1 für 2 Defizite (§ 43 Abs. 1)"
	})
	void testLogBegruendungen(final String pruefung, final String noten, final String zeilen) {
		final AbschlussFaecher input = input(jahrgang(pruefung), noten);
		input.faecher.forEach(f -> f.istFremdsprache = "E".equals(f.kuerzel) || "F7".equals(f.kuerzel));
		final Service service = switch (pruefung) {
			case "Versetzung" -> {
				final ServiceRSVersetzung versetzung = new ServiceRSVersetzung();
				versetzung.berechne(input, false);
				yield versetzung;
			}
			case "ESA" -> {
				final ServiceRSAbschlussESA esa = new ServiceRSAbschlussESA();
				esa.berechne(input);
				yield esa;
			}
			case "EESA" -> {
				final ServiceRSAbschlussEESA eesa = new ServiceRSAbschlussEESA();
				eesa.berechne(input);
				yield eesa;
			}
			case "MSA" -> {
				final ServiceRSAbschlussMSA msa = new ServiceRSAbschlussMSA();
				msa.berechne(input);
				yield msa;
			}
			default -> {
				final ServiceRSBerechtigungMSAQ msaq = new ServiceRSBerechtigungMSAQ();
				msaq.berechne(input);
				yield msaq;
			}
		};
		final List<String> log = service.getLog().getStrings();
		for (final String zeile : zeilen.split("\\|")) {
			assertTrue(log.contains(" -> " + zeile), zeile + "\n" + String.join("\n", log));
		}
	}

	/**
	 * Bleibt eine nicht gemahnte Leistung unberücksichtigt, so werden die erteilte und die gewertete Note angegeben.
	 */
	@Test
	@DisplayName("Log | nicht gemahnte Leistung mit der erteilten und der gewerteten Note")
	void testLogMahnung() {
		final AbschlussFaecher input = input("08", BEFRIEDIGEND + " MU:5 EK:5");
		input.faecher.forEach(f -> f.istGemahnt = false);
		input.faecher.getLast().noteHalbjahr = 6;
		final ServiceRSVersetzung service = new ServiceRSVersetzung();
		service.berechne(input, true);
		final String log = String.join("\n", service.getLog().getStrings());
		assertTrue(log.startsWith("Prüfe Versetzung (Klasse 8, § 26 APO-S I):"), log);
		assertTrue(log.contains("MU: nicht gemahnt, die Note 5 bleibt unberücksichtigt und wird als 4 gewertet (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)"), log);
		assertTrue(log.contains("EK: nicht gemahnt, zählt aber, da die Leistung bereits im Halbjahreszeugnis nicht ausreichend war (Note 6, § 7 Abs. 3 APO-S I)"), log);
	}

	/**
	 * Prüft, welche Abschlüsse in den Jahrgängen erworben werden können.
	 */
	@Test
	@DisplayName("getAbschluesse | Klasse 9: ESA, Klasse 10: alle, sonst keine")
	void testAbschluesse() {
		assertEquals(List.of(SchulabschlussAllgemeinbildend.HA9), RSAbschlussManager.getAbschluesse("09", null));
		assertEquals(List.of(SchulabschlussAllgemeinbildend.HA9, SchulabschlussAllgemeinbildend.HA10, SchulabschlussAllgemeinbildend.MSA,
				SchulabschlussAllgemeinbildend.MSA_Q), RSAbschlussManager.getAbschluesse("10", "R"));
		assertTrue(RSAbschlussManager.getAbschluesse("08", null).isEmpty());
		assertTrue(RSAbschlussManager.getAbschluesse(null, null).isEmpty());
		assertEquals(List.of(SchulabschlussAllgemeinbildend.HA9), RSAbschlussManager.getAbschluesse("09", "H"));
		assertEquals(List.of(SchulabschlussAllgemeinbildend.HA9, SchulabschlussAllgemeinbildend.HA10), RSAbschlussManager.getAbschluesse("10", "H"));
	}

	/**
	 * Am Ende der Klasse 10 wird nur der dort erreichte Abschluss eingetragen. Auf einen höheren Abschluss, der bereits zuvor erworben
	 * wurde und erhalten bleibt, wird im Log hingewiesen.
	 *
	 * @param noten          die Noten
	 * @param bisher         der bisherige Abschluss
	 * @param abschluss      der erwartete Abschluss
	 * @param abschlussart   die erwartete Abschlussart
	 * @param vermerk        der erwartete Versetzungsvermerk
	 * @param hinweis        der erwartete Hinweis im Log zu dem bisherigen Abschluss oder null, wenn keiner erwartet wird
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | bisheriger Abschluss in Klasse 10")
	@CsvSource(nullValues = "-", value = {
			"D:6 M:4 E:4 WP1:4, HA9, -, 2, N, Der bereits erworbene ESA bleibt erhalten",
			"D:6 M:4 E:4 WP1:4, HA9A, -, 2, N, Der bereits erworbene ESA bleibt erhalten",
			"D:6 M:4 E:4 WP1:4, -, -, 2, N, ESA ist nicht bekannt",
			"D:6 M:4 E:4 WP1:4, OA, -, 2, N, ESA ist nicht bekannt",
			"D:6 M:4 E:4 WP1:4, FOEL, -, 2, N, ESA ist nicht bekannt",
			"D:4 M:4 E:4 WP1:4 MU:5 KU:5 SP:5, HA9, -, 3, NP, Der bereits erworbene ESA bleibt erhalten",
			"D:4 M:4 E:4 WP1:4 MU:5 KU:5 SP:5, -, -, 3, NP, ESA ist nicht bekannt",
			"D:4 M:4 E:4 WP1:5, -, HA10, 1, A, -",
			"D:4 M:4 E:4 WP1:5, HA9, HA10, 1, A, -",
			"D:3 M:3 E:3 WP1:3 BI:4, -, MSA, 1, A, -",
			// Wiederholung der Klasse 10
			"D:6 M:4 E:4 WP1:4, HA10, -, 2, N, Der bereits erworbene EESA bleibt erhalten",
			"D:6 M:4 E:4 WP1:4, MSA, -, 2, N, Der bereits erworbene MSA bleibt erhalten",
			"D:4 M:4 E:4 WP1:4 MU:5 KU:5 SP:5, HA10, -, 3, NP, Der bereits erworbene EESA bleibt erhalten",
			"D:4 M:4 E:4 WP1:5, HA10, HA10, 1, A, -",
			"D:4 M:4 E:4 WP1:5, MSA, HA10, 1, A, Der bereits erworbene MSA bleibt erhalten",
			"D:3 M:3 E:3 WP1:3 BI:4, HA10, MSA, 1, A, -",
			"D:3 M:3 E:3 WP1:3 BI:4, MSA_Q, MSA, 1, A, Der bereits erworbene MSA mit der Berechtigung zum Besuch der gymnasialen Oberstufe bleibt erhalten",
			"D:2 M:3 E:3 WP1:3, MSA, MSA_Q, 1, A, -",
			// Berechtigungen, die es an der Realschule nicht gibt, werden dem Abschluss selbst zugeordnet
			"D:6 M:4 E:4 WP1:4, HA9_Q, -, 2, N, Der bereits erworbene ESA bleibt erhalten",
			"D:4 M:4 E:4 WP1:5, HA10_Q, HA10, 1, A, -"
	})
	void testGesamtberechnungAbschlussBisher(final String noten, final SchulabschlussAllgemeinbildend bisher, final SchulabschlussAllgemeinbildend abschluss,
			final long abschlussart, final String vermerk, final String hinweis) {
		final AbschlussFaecher input = input("10", noten + LERNBEREICHSNOTEN);
		input.idAbschlussBisher = (bisher == null) ? null : bisher.daten(2025).id;
		final Abschlussberechnung ergebnis = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		assertTrue(ergebnis.istBerechnet);
		assertEquals((abschluss == null) ? null : abschluss.daten(2026).id, ergebnis.daten.idAbschluss);
		assertEquals(abschlussart, ergebnis.daten.idAbschlussart);
		assertEquals(vermerk, Versetzungsvermerk.data().getEintragByID(ergebnis.daten.idVersetzungsvermerk).kuerzel);
		final String log = String.join("\n", ergebnis.log);
		if (hinweis == null) {
			assertFalse(log.contains("bereits erworbene"), log);
		} else {
			assertTrue(log.contains(hinweis), log);
		}
	}

	/**
	 * Vor dem Ende des Schuljahres werden an der Realschule weder Versetzungsvermerke noch Abschlüsse vergeben. Nur wer die Klasse 10 ohne
	 * ESA besucht, erwirbt diesen bereits mit dem Halbjahreszeugnis, wenn er die Versetzungsanforderungen erfüllt (§ 40 Abs. 5 APO-S I).
	 *
	 * @param jahrgang    der Jahrgang
	 * @param abschnitt   der Abschnitt
	 * @param anzahl      die Anzahl der Abschnitte im Schuljahr
	 * @param noten       die Noten
	 * @param bisher      der bisherige Abschluss
	 * @param hatESA      gibt an, ob der ESA erworben wird
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | im ersten Halbjahr kein Ergebnis außer dem nachträglichen Erwerb des ESA in Klasse 10")
	@CsvSource(nullValues = "-", value = {
			// Anforderungen erfüllt, ESA noch nicht vorhanden
			"10, 1, 2, D:3 M:3 E:3 WP1:3 BI:4, -, true",
			"10, 1, 2, D:2 M:3 E:3 WP1:3, OA, true",
			"10, 1, 2, D:5 M:3 E:4 WP1:4, -, true",
			// ESA bereits vorhanden
			"10, 1, 2, D:3 M:3 E:3 WP1:3 BI:4, HA9, false",
			"10, 1, 2, D:3 M:3 E:3 WP1:3 BI:4, MSA, false",
			// Anforderungen nicht oder nur mit einer Nachprüfung erfüllt
			"10, 1, 2, D:4 M:4 E:4 WP1:5, -, false",
			"10, 1, 2, D:6 M:4 E:4 WP1:4, -, false",
			// Bei Quartalen als Abschnitten entscheidet das Halbjahreszeugnis
			"10, 1, 4, D:3 M:3 E:3 WP1:3 BI:4, -, false",
			"10, 2, 4, D:3 M:3 E:3 WP1:3 BI:4, -, true",
			"10, 3, 4, D:3 M:3 E:3 WP1:3 BI:4, -, false",
			"09, 1, 2, D:3 M:3 E:3 WP1:3, -, false",
			"09, 1, 2, D:5 M:4 E:4 WP1:4, -, false",
			"08, 1, 2, D:5 M:4 E:4 WP1:4, -, false"
	})
	void testGesamtberechnungHalbjahr(final String jahrgang, final int abschnitt, final int anzahl, final String noten,
			final SchulabschlussAllgemeinbildend bisher, final boolean hatESA) {
		final AbschlussFaecher input = input(jahrgang, noten);
		input.abschnitt = abschnitt;
		input.idAbschlussBisher = (bisher == null) ? null : bisher.daten(2025).id;
		final Abschlussberechnung ergebnis = new ServiceRSAbschlussberechnung().berechne(input, true, anzahl);
		assertTrue(ergebnis.istBerechnet);
		assertEquals(hatESA ? SchulabschlussAllgemeinbildend.HA9.daten(2026).id : null, ergebnis.daten.idAbschluss);
		assertEquals(hatESA ? 1L : null, ergebnis.daten.idAbschlussart);
		assertFalse(ergebnis.daten.istAbschlussPrognose);
		assertNull(ergebnis.daten.idVersetzungsvermerk);
		assertTrue(ergebnis.daten.npFaecher.isEmpty());
		assertTrue(String.join("\n", ergebnis.log).contains(hatESA ? "§ 40 Abs. 5" : "vor dem Ende des Schuljahres"));
	}

	/**
	 * Bei zieldifferentem Unterricht findet keine Berechnung nach den Regeln der Realschule statt.
	 *
	 * @param schulgliederung   die Schulgliederung
	 * @param zieldifferent     gibt an, ob der Schüler zieldifferent unterrichtet wird
	 * @param meldung           ein Teil der erwarteten Meldung oder null, wenn eine Berechnung stattfindet
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | andere Bildungsgänge")
	@CsvSource(nullValues = "-", value = {
			"R, true, zieldifferent",
			"-, true, zieldifferent",
			"R, false, -",
			"-, -, -"
	})
	void testGesamtberechnungBildungsgaenge(final String schulgliederung, final Boolean zieldifferent, final String meldung) {
		final AbschlussFaecher input = input("09", "D:3 M:3 E:3 WP1:3");
		input.schulgliederung = schulgliederung;
		input.istZieldifferent = zieldifferent;
		final Abschlussberechnung ergebnis = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		assertEquals(meldung == null, ergebnis.istBerechnet);
		if (meldung != null) {
			assertEquals(1, ergebnis.log.size());
			assertTrue(ergebnis.log.getFirst().contains(meldung));
			assertNull(ergebnis.daten.textErgebnisPruefungsalgorithmus);
		}
	}

	/**
	 * Im Hauptschulbildungsgang gelten für die Versetzung die Regeln der Hauptschule und in der Klasse 10 wird nur der EESA geprüft (§ 16 APO-S I).
	 *
	 * @param jahrgang    der Jahrgang
	 * @param noten       die Noten, E_H hinter der Note kennzeichnet einen Erweiterungskurs
	 * @param vermerk     das Kürzel des erwarteten Versetzungsvermerks
	 * @param abschluss   der erwartete Abschluss
	 * @param meldung     ein Teil des erwarteten Protokolls
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | Hauptschulbildungsgang")
	@CsvSource(nullValues = "-", value = {
			// In der Klasse 7 gehört E zur Fächergruppe 1, in der Klasse 8 zu den übrigen Fächern
			"07, D:4 M:4 E:4 BI:4 KU:5, V, -, § 25",
			"08, D:4 M:4 E:5 BI:4 KU:4, V, -, § 25",
			"09, D:4 M:4 E:4 BI:4 KU:4, V, HA9, im Hauptschulbildungsgang",
			"09, D:3 M:3 E:3:E_H BI:2 KU:2, V, HA9, im Bildungsgang der Realschule",
			"09, D:5 M:5 E:5 BI:5 KU:5, N, -, nicht",
			"10, D:4 M:4 E:4 BI:4 KU:4 LBNW:4 LBAL:4, A, HA10, § 41 (1)",
			"10, D:2 M:2 E:2 BI:2 KU:2 LBNW:2 LBAL:2, A, HA10, § 41 (1)"
	})
	void testGesamtberechnungHauptschulbildungsgang(final String jahrgang, final String noten, final String vermerk,
			final SchulabschlussAllgemeinbildend abschluss, final String meldung) {
		final AbschlussFaecher input = input(jahrgang, noten);
		input.schulgliederung = "H";
		for (final String eintrag : noten.split(" ")) {
			if (eintrag.endsWith("E_H")) {
				input.faecher.stream().filter(f -> eintrag.startsWith(f.kuerzel + ":")).forEach(f -> f.kursart = "E_H");
			}
		}
		final Abschlussberechnung ergebnis = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		assertTrue(ergebnis.istBerechnet);
		assertEquals(vermerk, Versetzungsvermerk.data().getEintragByID(ergebnis.daten.idVersetzungsvermerk).kuerzel);
		assertEquals(abschluss, SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(ergebnis.daten.idAbschluss));
		assertTrue(String.join("\n", ergebnis.log).contains(meldung));
		assertFalse(String.join("\n", ergebnis.log).contains("MSA"));
	}

	/**
	 * Der Hauptschulbildungsgang beginnt mit der Klasse 7 und benötigt für den EESA die Lernbereichsnoten.
	 */
	@Test
	@DisplayName("Gesamtberechnung | Hauptschulbildungsgang ohne Ergebnis")
	void testGesamtberechnungHauptschulbildungsgangOhneErgebnis() {
		final AbschlussFaecher klasse6 = input("06", "D:4 M:4 E:4");
		klasse6.schulgliederung = "H";
		final Abschlussberechnung ergebnis6 = new ServiceRSAbschlussberechnung().berechne(klasse6, true, 2);
		assertFalse(ergebnis6.istBerechnet);
		assertTrue(ergebnis6.log.getFirst().contains("§ 16"));

		final AbschlussFaecher klasse10 = input("10", "D:4 M:4 E:4 BI:4");
		klasse10.schulgliederung = "H";
		final Abschlussberechnung ergebnis10 = new ServiceRSAbschlussberechnung().berechne(klasse10, true, 2);
		assertNull(ergebnis10.daten.idAbschluss);
		assertTrue(String.join("\n", ergebnis10.log).contains("VV 41.1.3"));
	}

	/**
	 * Das Ergebnis enthält das Protokoll als Text und die Nachprüfungsfächer mit den Kürzeln der Schule, z.B. bei den Fächern des
	 * Wahlpflichtunterrichts.
	 */
	@Test
	@DisplayName("Gesamtberechnung | Protokoll und Kürzel der Nachprüfungsfächer")
	void testGesamtberechnungErgebnis() {
		final AbschlussFaecher input = input("10", "LBNW:4 LBAL:4 D:4 M:4 E:4 WP1:5");
		input.faecher.getLast().kuerzelSchule = "TC";
		final Abschlussberechnung ergebnis = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		assertEquals(List.of("TC"), ergebnis.daten.npFaecher);
		assertEquals(String.join("\n", ergebnis.log), ergebnis.daten.textErgebnisPruefungsalgorithmus);
	}

	/**
	 * Der EESA setzt eine Gesamtnote in beiden Lernbereichen voraus (VV 41.1.3 APO-S I). Fehlt eine davon, so steht am Ende des
	 * Schuljahres nur dann ein Ergebnis fest, wenn der MSA erreicht ist.
	 *
	 * @param abschnitt      der Abschnitt
	 * @param noten          die Noten
	 * @param istBerechnet   gibt an, ob ein Ergebnis erwartet wird
	 * @param fehlend        die Bezeichnung der fehlenden Lernbereiche im Log
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | fehlende Lernbereichsnoten in Klasse 10")
	@CsvSource(delimiter = ';', value = {
			"2; D:4 M:4 E:4 WP1:5; false; Naturwissenschaften und Gesellschaftslehre",
			"2; D:4 M:4 E:4 WP1:5 LBNW:4; false; Gesellschaftslehre",
			"2; D:4 M:4 E:4 WP1:5 LBAL:4; false; Naturwissenschaften",
			"2; D:3 M:3 E:3 WP1:3 BI:4; true; Naturwissenschaften und Gesellschaftslehre",
			// Vor dem Ende des Schuljahres wird ohnehin nur der Stand nach den aktuellen Noten angegeben
			"1; D:4 M:4 E:4 WP1:5; true; Naturwissenschaften und Gesellschaftslehre"
	})
	void testGesamtberechnungOhneLernbereichsnoten(final int abschnitt, final String noten, final boolean istBerechnet, final String fehlend) {
		final AbschlussFaecher input = input("10", noten);
		input.abschnitt = abschnitt;
		input.idAbschlussBisher = SchulabschlussAllgemeinbildend.HA9.daten(2025).id;
		final Abschlussberechnung ergebnis = new ServiceRSAbschlussberechnung().berechne(input, true, 2);
		assertEquals(istBerechnet, ergebnis.istBerechnet);
		final String log = String.join("\n", ergebnis.log);
		assertTrue(log.contains("Der EESA kann nicht festgestellt werden, es fehlt die Lernbereichsnote für " + fehlend + " (VV 41.1.3)."), log);
		if (!istBerechnet) {
			assertNull(ergebnis.daten.idAbschluss);
			assertNull(ergebnis.daten.idVersetzungsvermerk);
			assertTrue(ergebnis.daten.npFaecher.isEmpty());
		}
	}

	/**
	 * Ist eine Berechnung nicht möglich, so enthält das Ergebnis nur den Grund im Log.
	 *
	 * @param jahrgang   der Jahrgang
	 * @param noten      die Noten
	 * @param meldung    ein Teil der erwarteten Meldung
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | keine Berechnung möglich")
	@CsvSource(nullValues = "-", value = {
			"05, D:3 M:3 E:3, keine Versetzung",
			"-, D:3 M:3 E:3, keine Versetzung",
			"08, D:3 M:3 E:3, Wahlpflichtunterrichts",
			"10, D:3 M:3 WP1:3, Fach E"
	})
	void testGesamtberechnungFehler(final String jahrgang, final String noten, final String meldung) {
		final Abschlussberechnung ergebnis = new ServiceRSAbschlussberechnung().berechne(input(jahrgang, noten), true, 2);
		assertFalse(ergebnis.istBerechnet);
		assertNull(ergebnis.daten.idVersetzungsvermerk);
		assertNull(ergebnis.daten.idAbschluss);
		assertNull(ergebnis.daten.idAbschlussart);
		assertTrue(ergebnis.daten.npFaecher.isEmpty());
		assertTrue(String.join("\n", ergebnis.log).contains(meldung));
	}

}
