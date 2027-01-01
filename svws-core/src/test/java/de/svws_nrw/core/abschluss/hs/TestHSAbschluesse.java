package de.svws_nrw.core.abschluss.hs;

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
 * Diese Klasse testet die Abschlussberechnung an der Hauptschule. Die Testfälle mit Notenbildern liegen als JSON-Dateien in dem
 * Ressourcen-Ordner zu diesem Package.
 */
@DisplayName("Teste die Abschlussberechnung für die Hauptschule")
class TestHSAbschluesse {

	/** Alle Fächer befriedigend */
	private static final String BEFRIEDIGEND = "D:3 M:3:E_H E:3 BI:2 GE:2 KU:3 SP:3 LBNW:3 LBAL:3";

	/** Die Testfälle mit Notenbildern, zugeordnet zu ihrer Bezeichnung */
	private static Map<String, HSAbschlussTestfall> testfaelle;

	/** Die einzelnen Prüfungen, zugeordnet zu ihrer Bezeichnung */
	private static final Map<String, BiFunction<AbschlussFaecher, Boolean, AbschlussErgebnis>> PRUEFUNGEN = Map.of(
			"Versetzung", (input, mahnungen) -> new ServiceHSVersetzung().berechne(input, mahnungen),
			"Versetzung10B", (input, mahnungen) -> new ServiceHSVersetzung10B().berechne(input),
			"EESA", (input, mahnungen) -> new ServiceHSAbschlussEESA().berechne(input),
			"MSA", (input, mahnungen) -> new ServiceHSAbschlussMSA().berechne(input),
			"MSA_Q", (input, mahnungen) -> new ServiceHSBerechtigungMSAQ().berechne(input));

	/**
	 * Initialisiert die Core-Types und lädt die Testfälle.
	 *
	 * @throws IOException   falls die Testfälle nicht geladen werden können
	 */
	@BeforeAll
	static void setup() throws IOException {
		ASDCoreTypeUtils.initAll();
		testfaelle = ResourceUtils.json2Classes("de.svws_nrw.core.abschluss.hs", "hsabschlusstest_", HSAbschlussTestfall.class);
	}

	/**
	 * Erstellt die Eingabedaten aus einer Kurzschreibweise, z.B. "D:3 M:4:E_H".
	 *
	 * @param jahrgang   der Jahrgang, in der Klasse 10 mit dem Typ (z.B. 10A)
	 * @param noten      die Fächer mit ihren Noten und ggf. der Kursart
	 *
	 * @return die Eingabedaten
	 */
	private static AbschlussFaecher input(final String jahrgang, final String noten) {
		final AbschlussFaecher input = new AbschlussFaecher();
		input.idSchueler = 4711L;
		input.schuljahr = 2026;
		input.abschnitt = 2;
		input.jahrgang = jahrgang.substring(0, 2);
		input.typKlasse10 = (jahrgang.length() > 2) ? jahrgang.substring(2) : null;
		for (final String eintrag : noten.split(" ")) {
			final String[] teile = eintrag.split(":");
			final AbschlussFach fach = new AbschlussFach();
			fach.kuerzel = teile[0];
			fach.note = Integer.parseInt(teile[1]);
			fach.kursart = (teile.length > 2) ? teile[2] : null;
			input.faecher.add(fach);
		}
		return input;
	}

	private static String jahrgang(final String pruefung) {
		return pruefung.startsWith("Versetzung") ? "09" : "10B";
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
				testNotenbild(e, "Versetzung10B", e.getValue().versetzung10B),
				testNotenbild(e, "EESA", e.getValue().eesa),
				testNotenbild(e, "MSA", e.getValue().msa),
				testNotenbild(e, "MSA_Q", e.getValue().msaQ)).flatMap(s -> s));
	}

	private static Stream<DynamicTest> testNotenbild(final Map.Entry<String, HSAbschlussTestfall> testfall, final String pruefung,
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
	@ValueSource(strings = { "Versetzung", "Versetzung10B", "EESA", "MSA", "MSA_Q" })
	@DisplayName("Eingabefehler | ungültige Note, doppeltes Fach, fehlendes Pflichtfach, fehlende Angaben")
	void testEingabefehler(final String pruefung) {
		final String jahrgang = jahrgang(pruefung);
		assertTrue(PRUEFUNGEN.get(pruefung).apply(input(jahrgang, BEFRIEDIGEND), true).erworben);
		assertFehler(pruefung, input(jahrgang, BEFRIEDIGEND + " MU:0"));
		assertFehler(pruefung, input(jahrgang, BEFRIEDIGEND + " MU:7"));
		assertFehler(pruefung, input(jahrgang, BEFRIEDIGEND + " KU:3"));
		for (final String fach : List.of("D:3 ", "M:3:E_H ", "E:3 ")) {
			assertFehler(pruefung, input(jahrgang, BEFRIEDIGEND.replaceFirst("(^| )" + fach, "$1")));
		}
		final AbschlussFaecher mitNull = input(jahrgang, BEFRIEDIGEND);
		mitNull.faecher.add(null);
		assertFehler(pruefung, mitNull);
		final AbschlussFaecher ohneListe = input(jahrgang, BEFRIEDIGEND);
		ohneListe.faecher = null;
		assertFehler(pruefung, ohneListe);
	}


	/**
	 * Prüft das Gesamtergebnis.
	 *
	 * @param jahrgang       der Jahrgang, in der Klasse 10 mit dem Typ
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
			"06, D:3 M:3 E:3 BI:3, -, V, -, 0, ''",
			"06, D:5 M:4 E:5 BI:4, -, N, -, 0, ''",
			"07, D:5 M:4 E:5 BI:4, -, NP, -, 0, 'D,E'",
			"08, D:5 M:4 E:5 BI:4, -, V, -, 0, ''",
			// Versetzung in die Klasse 10 Typ A
			"09, D:4 M:4 E:4 BI:4, -, V, HA9A, 1, ''",
			"09, D:5 M:5 E:4 BI:4, -, NP, -, 3, 'D,M'",
			"09, D:6 M:4 E:4 BI:4, -, N, -, 2, ''",
			// Versetzung in die Klasse 10 Typ B, ggf. erst nach einer Nachprüfung
			"09, D:3 M:3:E_H E:3 BI:2 GE:2, -, V, HA9, 1, ''",
			"09, D:3 M:3:E_H E:3 BI:2 GE:2 KU:5, -, V, HA9A, 1, KU",
			// Typ A
			"10A, D:4 M:4 E:4 LBNW:4 LBAL:4, HA9A, A, HA10, 1, ''",
			"10A, D:2 M:2 E:2 LBNW:2 LBAL:2, HA9, A, HA10, 1, ''",
			"10A, D:5 M:4 E:4 LBNW:5 LBAL:4, HA9A, NP, -, 3, LBNW",
			"10A, D:5 M:5 E:4 LBNW:4 LBAL:4, HA9, N, -, 2, ''",
			"10A, D:5 M:5 E:4 LBNW:4 LBAL:4, -, N, -, 2, ''",
			// Typ B
			"10B, D:2 M:3 E:3 BI:3, HA9, A, MSA_Q, 1, ''",
			"10B, D:3 M:3 E:3 BI:4, HA9, A, MSA, 1, BI",
			"10B, D:5 M:4 E:4 BI:4, HA9, A, HA10, 1, ''",
			"10B, D:4 M:4 E:4 BI:5 KU:5, HA9, A, HA10, 1, 'BI,KU'",
			"10B, D:4 M:4 E:4 BI:5 KU:5 SP:5, HA9A, NP, -, 3, 'BI,KU,SP'",
			"10B, D:6 M:4 E:4 BI:4, HA10, N, -, 2, ''"
	})
	void testGesamtberechnung(final String jahrgang, final String noten, final SchulabschlussAllgemeinbildend bisher, final String vermerk,
			final SchulabschlussAllgemeinbildend abschluss, final long abschlussart, final String npFaecher) {
		final AbschlussFaecher input = input(jahrgang, noten);
		input.idAbschlussBisher = (bisher == null) ? null : bisher.daten(2025).id;
		final Abschlussberechnung ergebnis = new ServiceHSAbschlussberechnung().berechne(input, true, 2);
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
	 * Ohne die Angabe eines Grund- oder Erweiterungskurses lässt sich die Berechtigung zum Besuch der Klasse 10 Typ B nicht feststellen. Der
	 * Hinweis darauf erfolgt nur, wenn die Noten in einem Erweiterungskurs ausreichen würden.
	 *
	 * @param noten        die Noten mit den Kursarten
	 * @param hatHinweis   gibt an, ob der Hinweis erwartet wird
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | Hinweis bei fehlender Angabe von Grund- und Erweiterungskursen in Englisch und Mathematik")
	@CsvSource(value = {
			"D:2 M:2 E:2 GE:3 BI:3, true",
			"D:2 M:2:PUK E:2:PUT GE:3 BI:3, true",
			"D:2 M:2:G_H E:2:G_H GE:3 BI:3, false",
			"D:2 M:2:G_H E:2 GE:3 BI:3, false",
			"D:4 M:4 E:4 GE:4 BI:4, false",
			"D:2 M:2 E:2 GE:3 BI:5, false"
	})
	void testHinweisFehlendeKursarten(final String noten, final boolean hatHinweis) {
		final Abschlussberechnung ergebnis = new ServiceHSAbschlussberechnung().berechne(input("09", noten), true, 2);
		final String log = String.join("\n", ergebnis.log);
		assertEquals(SchulabschlussAllgemeinbildend.HA9A.daten(2026).id, ergebnis.daten.idAbschluss, log);
		assertEquals(hatHinweis, log.contains("weder ein Grundkurs (G_H) noch ein Erweiterungskurs (E_H)"), log);
	}

	/**
	 * Vor dem Ende des Schuljahres wird nur ein fehlender ESA in der Klasse 10 mit dem Halbjahreszeugnis erworben (§ 40 Abs. 5 APO-S I). Dafür
	 * gelten die Versetzungsanforderungen der Hauptschule, die Lernbereichsnoten sind nicht erforderlich.
	 *
	 * @param jahrgang   der Jahrgang, in der Klasse 10 mit dem Typ
	 * @param noten      die Noten
	 * @param bisher     der bisherige Abschluss
	 * @param hatESA     gibt an, ob der ESA erworben wird
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | im ersten Halbjahr kein Ergebnis außer dem nachträglichen Erwerb des ESA in Klasse 10")
	@CsvSource(nullValues = "-", value = {
			"10A, D:4 M:4 E:4 BI:5, -, true",
			"10B, D:5 M:4 E:4 BI:5, -, true",
			"10A, D:4 M:4 E:4 BI:4, HA9A, false",
			"10A, D:5 M:5 E:4 BI:4, -, false",
			"09, D:3 M:3:E_H E:3 BI:2 GE:2, -, false"
	})
	void testGesamtberechnungHalbjahr(final String jahrgang, final String noten, final SchulabschlussAllgemeinbildend bisher, final boolean hatESA) {
		final AbschlussFaecher input = input(jahrgang, noten);
		input.abschnitt = 1;
		input.idAbschlussBisher = (bisher == null) ? null : bisher.daten(2025).id;
		final Abschlussberechnung ergebnis = new ServiceHSAbschlussberechnung().berechne(input, true, 2);
		assertTrue(ergebnis.istBerechnet);
		assertEquals(hatESA ? SchulabschlussAllgemeinbildend.HA9A.daten(2026).id : null, ergebnis.daten.idAbschluss);
		assertNull(ergebnis.daten.idVersetzungsvermerk);
		assertTrue(ergebnis.daten.npFaecher.isEmpty());
	}

	/**
	 * Ist eine Berechnung nicht möglich, so enthält das Ergebnis nur den Grund im Log.
	 *
	 * @param jahrgang        der Jahrgang, in der Klasse 10 mit dem Typ
	 * @param zieldifferent   gibt an, ob der Schüler zieldifferent unterrichtet wird
	 * @param noten           die Noten
	 * @param meldung         ein Teil der erwarteten Meldung
	 */
	@ParameterizedTest
	@DisplayName("Gesamtberechnung | keine Berechnung möglich")
	@CsvSource(value = {
			"05, false, D:3 M:3 E:3, findet an der Hauptschule keine Versetzung statt",
			"08, false, D:3 M:3, Fach E",
			"08, true, D:3 M:3 E:3, zieldifferent",
			"10, false, D:3 M:3 E:3, Typ A oder Typ B",
			"10C, false, D:3 M:3 E:3, Typ A oder Typ B",
			"10B, false, D:3 M:3, Fach E",
			"10A, false, D:3 M:3 E:3 LBNW:3, es fehlt die Lernbereichsnote für Wirtschaft und Arbeitswelt (VV 41.1.1)",
			"10A, false, D:3 M:3 E:3 LBAL:3, 'Es wird kein Ergebnis eingetragen, da der EESA nicht festgestellt werden kann.'"
	})
	void testGesamtberechnungFehler(final String jahrgang, final boolean zieldifferent, final String noten, final String meldung) {
		final AbschlussFaecher input = input(jahrgang, noten);
		input.istZieldifferent = zieldifferent;
		final Abschlussberechnung ergebnis = new ServiceHSAbschlussberechnung().berechne(input, true, 2);
		assertFalse(ergebnis.istBerechnet);
		assertNull(ergebnis.daten.idVersetzungsvermerk);
		assertNull(ergebnis.daten.idAbschluss);
		final String log = String.join("\n", ergebnis.log);
		assertTrue(log.contains(meldung), log);
	}

	/**
	 * Die Einzelfächer Technik, Wirtschaft und Hauswirtschaft sowie die Schwerpunkte der Arbeitslehre bzw. von Wirtschaft und Arbeitswelt
	 * werden in der Klasse 10 Typ A durch die Lernbereichsnote ersetzt, nicht aber Fächer des Wahlpflichtunterrichts.
	 *
	 * @param fach         das Fach
	 * @param kursart      die Kursart
	 * @param istErsetzt   gibt an, ob die Note durch die Lernbereichsnote ersetzt wird
	 */
	@ParameterizedTest
	@DisplayName("EESA | Fächer des Lernbereichs Wirtschaft und Arbeitswelt")
	@CsvSource(value = { "AH, PUK, true", "AT, PUK, true", "AW, PUK, true", "HW, PUK, true", "TC, PUK, true", "WW, PUK, true",
			"WX, PUK, true", "WY, PUK, true", "WZ, PUK, true", "TC, WPU, false", "WX, WPU, false", "WP, PUK, false", "IF, PUK, false" })
	void testLernbereichArbeitswelt(final String fach, final String kursart, final boolean istErsetzt) {
		final AbschlussFaecher input = input("10A", "D:4 M:4 E:4 KU:5 SP:5 LBNW:4 LBAL:4 " + fach + ":5:" + kursart);
		assertEquals(istErsetzt, PRUEFUNGEN.get("EESA").apply(input, true).erworben);
	}

	/**
	 * Prüft, welche Abschlüsse in den Jahrgängen erworben werden können.
	 *
	 * @param jahrgang     der Jahrgang
	 * @param typ          der Typ der Klasse 10
	 * @param abschluesse  die erwarteten Abschlüsse
	 */
	@ParameterizedTest
	@DisplayName("getAbschluesse")
	@CsvSource(nullValues = "-", value = { "-, -, ''", "08, -, ''", "09, -, 'HA9A,HA9'", "10, A, 'HA9A,HA9,HA10'", "10, B, 'HA9A,HA9,HA10,MSA,MSA_Q'",
			"10, -, 'HA9A,HA9,HA10,MSA,MSA_Q'" })
	void testAbschluesse(final String jahrgang, final String typ, final String abschluesse) {
		assertEquals(abschluesse, String.join(",", HSAbschlussManager.getAbschluesse(jahrgang, typ).stream().map(Enum::name).toList()));
	}

}
