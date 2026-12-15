package de.svws_nrw.core.utils.schule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.asd.data.schule.FachklasseKatalogEintrag;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.klassen.Klassenart;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;

/**
 * Diese Klasse stellt JUnit-Tests für die Klasse {@link PruefungsordnungUtils} zur Verfügung.
 */
@DisplayName("Teste die Ermittlung der zulässigen Prüfungsordnungen")
class TestPruefungsordnungUtils {

	/**
	 * Initialisiert die Core-Types.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}

	private static Set<String> zulaessig(final int schuljahr, final Schulform schulform, final Schulgliederung gliederung,
			final Jahrgaenge jahrgang) {
		return new HashSet<>(PruefungsordnungUtils.getZulaessigeKuerzel(schuljahr, schulform, gliederung, jahrgang));
	}

	private static Set<String> auswahl(final int schuljahr, final Schulform schulform, final Schulgliederung gliederung,
			final Jahrgaenge jahrgang, final Klassenart klassenart, final FachklasseKatalogEintrag fachklasse) {
		return new HashSet<>(PruefungsordnungUtils.getAuswahl(schuljahr, schulform, gliederung, jahrgang, klassenart, fachklasse));
	}

	private static FachklasseKatalogEintrag fachklasse(final String fachbereich, final String fachrichtung) {
		final FachklasseKatalogEintrag fk = new FachklasseKatalogEintrag();
		fk.ebene1 = fachbereich;
		fk.ebene2 = fachrichtung;
		return fk;
	}


	/**
	 * Testfall 1: In der Sekundarstufe I der Gesamtschule läuft die APO-SI05 bis 2026 aus, danach gilt nur noch die APO-SI20.
	 */
	@Test
	@DisplayName("Gesamtschule Sek I: APO-SI05 läuft aus, APO-SI20 und AO-SF")
	void testGesamtschuleSekI() {
		assertEquals(Set.of("GE/APO-SI05/5-10", "GE/APO-SI20/5-10", "S/AOSF-SI05/5-10"),
				zulaessig(2026, Schulform.GE, Schulgliederung.DEFAULT, Jahrgaenge.JAHRGANG_07));
		assertEquals(Set.of("GE/APO-SI20/5-10", "S/AOSF-SI05/5-10"),
				zulaessig(2032, Schulform.GE, Schulgliederung.DEFAULT, Jahrgaenge.JAHRGANG_07));
	}

	/**
	 * Testfall 2: In der gymnasialen Oberstufe der Gesamtschule gilt die APO-GOSt(B)10, ab 2027 zusätzlich die APO-GOSt(2027)
	 * mit dem Kürzel des Core-Types. Die AO-SF wird in der gymnasialen Oberstufe nicht angeboten.
	 */
	@Test
	@DisplayName("Gesamtschule GOSt: (B)10 und ab 2027 APO-GOSt(2027)")
	void testGesamtschuleGOSt() {
		assertEquals(Set.of("APO-GOSt(B)10/G8"), zulaessig(2026, Schulform.GE, null, Jahrgaenge.EF));
		assertEquals(Set.of("APO-GOSt(B)10/G8", "APO-GOSt(2027)"), zulaessig(2027, Schulform.GE, null, Jahrgaenge.EF));
	}

	/**
	 * Testfall 3: Am Gymnasium gelten 2010 im Jahrgang 11 die APO-GOSt(C)10 und die auslaufende APO-GOSt02, die APO-GOSt(B)10
	 * gilt am Gymnasium nur für die Jahrgänge EF, Q1 und Q2.
	 */
	@Test
	@DisplayName("Gymnasium 2010, Jahrgang 11: (C)10/G9 und APO-GOSt02")
	void testGymnasium2010() {
		assertEquals(Set.of("APO-GOSt(C)10/G9", "APO-GOSt02/11-13"), zulaessig(2010, Schulform.GY, null, Jahrgaenge.JAHRGANG_11));
	}

	/**
	 * Testfall 4: An der Hauptschule gelten in Jahrgang 8 nur die APO-SI05 für die Klassen 5 bis 9 und die AO-SF.
	 */
	@Test
	@DisplayName("Hauptschule, Jahrgang 8")
	void testHauptschuleJahrgang8() {
		assertEquals(Set.of("H/APO-SI05/5-9", "S/AOSF-SI05/5-10"), zulaessig(2026, Schulform.H, null, Jahrgaenge.JAHRGANG_08));
	}

	/**
	 * Testfall 5: An der Hauptschule wird in Jahrgang 10 über die Klassenart 1A bzw. 1B eingeschränkt, ob Typ A oder Typ B
	 * angeboten wird. Ohne diese Klassenarten werden beide angeboten. Die Prüfung berücksichtigt die Klassenart nicht.
	 */
	@Test
	@DisplayName("Hauptschule, Jahrgang 10: Typ A und B über die Klassenart")
	void testHauptschuleJahrgang10() {
		final Set<String> beide = Set.of("H/APO-SI05/10A", "H/APO-SI05/10B", "S/AOSF-SI05/5-10");
		assertEquals(beide, auswahl(2026, Schulform.H, null, Jahrgaenge.JAHRGANG_10, null, null));
		assertEquals(beide, auswahl(2026, Schulform.H, null, Jahrgaenge.JAHRGANG_10, Klassenart.RK, null));
		assertEquals(beide, auswahl(2023, Schulform.H, null, Jahrgaenge.JAHRGANG_10, Klassenart.HA_AB, null));
		assertEquals(Set.of("H/APO-SI05/10A", "S/AOSF-SI05/5-10"), auswahl(2023, Schulform.H, null, Jahrgaenge.JAHRGANG_10, Klassenart.HA_1A, null));
		assertEquals(Set.of("H/APO-SI05/10B", "S/AOSF-SI05/5-10"), auswahl(2023, Schulform.H, null, Jahrgaenge.JAHRGANG_10, Klassenart.HA_1B, null));
		assertEquals(beide, zulaessig(2023, Schulform.H, null, Jahrgaenge.JAHRGANG_10));
		assertTrue(PruefungsordnungUtils.istZulaessig("H/APO-SI05/10B", 2023, Schulform.H, null, Jahrgaenge.JAHRGANG_10));
	}

	/**
	 * Testfall 6: An der Grundschule gelten die AO-GS05 und die AO-SF mit dem Schild-Kürzel für die Sekundarstufe I.
	 */
	@Test
	@DisplayName("Grundschule, Jahrgang 2")
	void testGrundschule() {
		assertEquals(Set.of("G/AO-GS05/1-4", "S/AOSF-SI05/5-10"), zulaessig(2026, Schulform.G, Schulgliederung.DEFAULT, Jahrgaenge.JAHRGANG_02));
	}

	/**
	 * Testfall 7: An den Förderschulen und der Klinikschule gilt für die AO-SF dasselbe Kürzel wie bei den übrigen Schulformen.
	 */
	@Test
	@DisplayName("Förderschulen und Klinikschule: AO-SF")
	void testFoerderschulen() {
		assertTrue(zulaessig(2026, Schulform.S, null, null).contains("S/AOSF-SI05/5-10"));
		assertTrue(zulaessig(2026, Schulform.SR, null, null).contains("S/AOSF-SI05/5-10"));
		assertTrue(zulaessig(2026, Schulform.SG, null, null).contains("S/AOSF-SI05/5-10"));
		assertEquals(Set.of("S/AOSF-SI05/5-10"), zulaessig(2026, Schulform.KS, null, null));
	}

	/**
	 * Testfall 8: Die AO-LB86 ist an der Förderschule im Jahrgang 10 nur bis zum Ende ihrer Auslaufdauer zulässig.
	 */
	@Test
	@DisplayName("Förderschule: AO-LB86 läuft aus")
	void testAOLB86() {
		assertTrue(zulaessig(2005, Schulform.S, null, Jahrgaenge.JAHRGANG_10).contains("S/AO-LB86/10"));
		assertFalse(zulaessig(2026, Schulform.S, null, Jahrgaenge.JAHRGANG_10).contains("S/AO-LB86/10"));
	}

	/**
	 * Testfall 9: Am Weiterbildungskolleg und an der Hibernia hängt das Kürzel von der Gliederung ab. Für die Abendrealschule
	 * gilt unabhängig von der Fassung immer das Kürzel der APO-WbK von 2000.
	 */
	@Test
	@DisplayName("Weiterbildungskolleg: Kürzel nach Gliederung, Abendrealschule immer APO-WbK-00/AR")
	void testWeiterbildungskolleg() {
		assertEquals(Set.of("APO-WBK10-AG"), zulaessig(2026, Schulform.WB, Schulgliederung.G02, null));
		assertEquals(Set.of("APO-WbK-00/AG"), zulaessig(2005, Schulform.WB, Schulgliederung.G02, null));
		assertEquals(Set.of("APO-WbK-00/AR"), zulaessig(2026, Schulform.WB, Schulgliederung.R02, null));
		assertEquals(Set.of("APO-WBK10-KL"), zulaessig(2026, Schulform.HI, Schulgliederung.K02, null));
	}

	/**
	 * Testfall 10: An der Hibernia wird für die Berufsgrundbildung und die Berufsausbildung das Kürzel des Core-Types verwendet.
	 */
	@Test
	@DisplayName("Hibernia: APO-BK-15 für H01")
	void testHibernia() {
		assertEquals(Set.of("APO-BK-15"), zulaessig(2026, Schulform.HI, Schulgliederung.H01, null));
	}

	/**
	 * Testfall 11: Am Berufskolleg ergibt sich das Kürzel aus der Gliederung, bei C13 zusätzlich aus dem Jahrgang.
	 */
	@Test
	@DisplayName("Berufskolleg: Kürzel nach Gliederung und Jahrgang")
	void testBerufskolleg() {
		assertEquals(Set.of("APO-BK-15/A-FK"), zulaessig(2026, Schulform.BK, Schulgliederung.A01, Jahrgaenge.JAHRGANG_01));
		assertEquals(Set.of("APO-BK-15/A-AV"), zulaessig(2026, Schulform.BK, Schulgliederung.A12, Jahrgaenge.JAHRGANG_01));
		assertEquals(Set.of("APO-BK-15/C-BFS-BK"), zulaessig(2026, Schulform.BK, Schulgliederung.C13, Jahrgaenge.JAHRGANG_01));
		assertEquals(Set.of("APO-BK-15/C-BFS-BAB"), zulaessig(2026, Schulform.BK, Schulgliederung.C13, Jahrgaenge.JAHRGANG_03));
		assertEquals(Set.of("APO-BK-15/D-FOS13"), zulaessig(2026, Schulform.BK, Schulgliederung.D05, Jahrgaenge.JAHRGANG_01));
	}

	/**
	 * Testfall 12: Bei den Fachschulen wird zur Auswahl nur die zur Fachklasse passende Variante angeboten, ansonsten das allgemeine
	 * Kürzel. Die Prüfung lässt alle Varianten der Gliederung zu.
	 */
	@Test
	@DisplayName("Berufskolleg, Fachschule E03: Varianten nach Fachklasse")
	void testFachschule() {
		assertEquals(Set.of("APO-BK-15/E-Agrar-1"),
				auswahl(2026, Schulform.BK, Schulgliederung.E03, Jahrgaenge.JAHRGANG_01, null, fachklasse("Agrarwirtschaft", "Landwirtschaft")));
		assertEquals(Set.of("APO-BK-15/E"), auswahl(2026, Schulform.BK, Schulgliederung.E03, Jahrgaenge.JAHRGANG_01, null,
				fachklasse("Sozialwesen", "Aufbaubildungsgang Praxisanleitung")));
		assertEquals(Set.of("APO-BK-15/E"), auswahl(2026, Schulform.BK, Schulgliederung.E03, Jahrgaenge.JAHRGANG_01, null, null));
		assertEquals(Set.of("APO-BK-15/E-Motopäd"),
				auswahl(2026, Schulform.BK, Schulgliederung.E03, Jahrgaenge.JAHRGANG_01, null, fachklasse("Sozialwesen", "Motopädie")));
		assertEquals(Set.of("APO-BK-15/E", "APO-BK-15/E-Agrar-1", "APO-BK-15/E-Ernäh-1", "APO-BK-15/E-Wirt-1", "APO-BK-15/E-Heilpäd",
				"APO-BK-15/E-Motopäd"), zulaessig(2026, Schulform.BK, Schulgliederung.E03, Jahrgaenge.JAHRGANG_01));
		assertFalse(PruefungsordnungUtils.istZulaessig("APO-BK-15/E-Technik", 2026, Schulform.BK, Schulgliederung.E03, Jahrgaenge.JAHRGANG_01));
	}

	/**
	 * Testfall 13: Den Bildungsgang A-VBG gibt es nur an Berufskollegs mit sonderpädagogischer Förderung.
	 */
	@Test
	@DisplayName("Berufskolleg mit sonderpädagogischer Förderung: A-VBG")
	void testSB() {
		assertTrue(PruefungsordnungUtils.istZulaessig("APO-BK-15/A-VBG", 2026, Schulform.SB, Schulgliederung.A13, Jahrgaenge.JAHRGANG_01));
		assertFalse(PruefungsordnungUtils.istZulaessig("APO-BK-15/A-VBG", 2026, Schulform.BK, Schulgliederung.A13, Jahrgaenge.JAHRGANG_01));
	}

	/**
	 * Testfall 14: Für die Waldorf-Prüfungsordnungen existieren keine Schild-Kürzel, daher wird das Kürzel des Core-Types verwendet.
	 */
	@Test
	@DisplayName("Waldorfschulen: Kürzel des Core-Types")
	void testWaldorf() {
		assertEquals(Set.of("PO-Waldorf-SI", "PO-Waldorf"), zulaessig(2026, Schulform.FW, null, null));
		assertEquals(Set.of("PO-Waldorf-SI"), zulaessig(2026, Schulform.WF, null, null));
	}

	/**
	 * Testfall 15: Für ältere Fassungen der APO-BK wird kein Kürzel angeboten, ein vorhandenes Kürzel wird aber über den Teil
	 * mit der Verordnung als zulässig erkannt.
	 */
	@Test
	@DisplayName("Berufskolleg 2012: ältere Fassung nur über den Verordnungsteil")
	void testAeltereFassungBK() {
		assertTrue(PruefungsordnungUtils.istZulaessig("APO-BK-13/A-FK", 2012, Schulform.BK, Schulgliederung.A01, Jahrgaenge.JAHRGANG_01));
		assertFalse(auswahl(2012, Schulform.BK, Schulgliederung.A01, Jahrgaenge.JAHRGANG_01, null, null).contains("APO-BK-13/A-FK"));
		assertFalse(PruefungsordnungUtils.istZulaessig("APO-BK-13/A-FK", 2026, Schulform.BK, Schulgliederung.A01, Jahrgaenge.JAHRGANG_01));
	}

	/**
	 * Testfall 16: Kürzel anderer Schulformen und unbekannte Kürzel sind unzulässig.
	 */
	@Test
	@DisplayName("Unzulässige Kürzel")
	void testUnzulaessig() {
		assertFalse(PruefungsordnungUtils.istZulaessig("GE/APO-SI20/5-10", 2026, Schulform.R, null, Jahrgaenge.JAHRGANG_07));
		assertFalse(PruefungsordnungUtils.istZulaessig("XYZ", 2026, Schulform.GE, null, Jahrgaenge.JAHRGANG_07));
		assertTrue(PruefungsordnungUtils.istZulaessig("R/APO-SI05/5-10", 2026, Schulform.R, null, Jahrgaenge.JAHRGANG_07));
	}

}
