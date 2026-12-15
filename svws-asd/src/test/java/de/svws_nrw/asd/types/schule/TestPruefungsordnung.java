package de.svws_nrw.asd.types.schule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.asd.data.schule.PruefungsordnungKatalogEintrag;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;

/**
 * Diese Klasse stellt JUnit-Tests für den Core-Type {@link Pruefungsordnung}
 * zur Verfügung.
 */
@DisplayName("Teste den Core-Type Pruefungsordnung")
class TestPruefungsordnung {

	/**
	 * Initialisiert die Core-Types, damit die Tests ausgeführt werden können.
	 * Beim Laden der Core-Type-Daten werden die JSON-Dateien auf Plausibilität
	 * geprüft, u.a. die Historie der einzelnen Werte.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}


	/**
	 * Prüft, ob die zulässigen Einträge im Schuljahr für die Schulform die Historien-ID enthalten.
	 *
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 * @param id          die ID des Historien-Eintrags
	 *
	 * @return true, wenn der Eintrag zulässig ist
	 */
	private static boolean isAllowed(final int schuljahr, final Schulform schulform, final long id) {
		return Pruefungsordnung.getEintraegeWithAuslaufdauer(schuljahr, schulform).stream().anyMatch(e -> e.id == id);
	}


	/**
	 * Testfall: Die Daten werden geladen, alle Werte haben eine Historie und alle IDs sind eindeutig.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: Anzahl der Werte und eindeutige IDs.")
	void testDatenGeladen() {
		assertEquals(12, Pruefungsordnung.data().getWerte().size());
		final List<Long> ids = Pruefungsordnung.data().getWerte().stream()
				.flatMap(w -> Pruefungsordnung.data().getHistorieByWert(w).stream()).map(e -> e.id).toList();
		assertEquals(24, ids.size());
		assertEquals(ids.size(), Set.copyOf(ids).size());
	}

	/**
	 * Testfall: Alle bei den Historien-Einträgen angegebenen Schulformen existieren.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: Alle Schulformen existieren.")
	void testSchulformenExistieren() {
		for (final Pruefungsordnung po : Pruefungsordnung.values()) {
			for (final PruefungsordnungKatalogEintrag eintrag : po.historie()) {
				assertFalse(eintrag.schulformen.isEmpty(), "Keine Schulformen bei ID " + eintrag.id);
				for (final String sf : eintrag.schulformen) {
					assertNotNull(Schulform.data().getWertByBezeichnerOrNull(sf), "Unbekannte Schulform " + sf + " bei ID " + eintrag.id);
				}
			}
		}
	}

	/**
	 * Testfall: Übergang der APO-GOSt am Gymnasium von (B)10 zu APO-GOSt(2027) mit Auslaufdauer.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: APO-GOSt (B)10 und 2027 am Gymnasium.")
	void testApoGostUebergang2027() {
		assertEquals(2004L, Pruefungsordnung.data().getEintragBySchuljahrUndWert(2026, Pruefungsordnung.APO_GOST).id);
		assertEquals(2005L, Pruefungsordnung.data().getEintragBySchuljahrUndWert(2027, Pruefungsordnung.APO_GOST).id);
		assertTrue(isAllowed(2031, Schulform.GY, 2004));
		assertFalse(isAllowed(2032, Schulform.GY, 2004));
		assertFalse(isAllowed(2026, Schulform.GY, 2005));
		assertTrue(isAllowed(2027, Schulform.GY, 2005));
	}

	/**
	 * Testfall: Die APO-GOSt(C)10 gilt nur für den Eintritt 2010, mit Auslaufdauer bis 2015.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: APO-GOSt(C)10 nur 2010.")
	void testApoGostC10() {
		assertFalse(isAllowed(2009, Schulform.GE, 2003));
		assertTrue(isAllowed(2010, Schulform.GE, 2003));
		assertTrue(isAllowed(2015, Schulform.GY, 2003));
		assertFalse(isAllowed(2016, Schulform.GY, 2003));
	}

	/**
	 * Testfall: Die APO-GOSt ist für das Berufskolleg nie zulässig.
	 *
	 * @param schuljahr   das Schuljahr
	 */
	@ParameterizedTest
	@CsvSource({ "1985", "2000", "2005", "2010", "2026", "2030" })
	@DisplayName("Teste CoreType Pruefungsordnung: APO-GOSt nicht am Berufskolleg.")
	void testApoGostNichtAmBerufskolleg(final int schuljahr) {
		for (final Schulform sf : List.of(Schulform.BK, Schulform.SB)) {
			assertTrue(Pruefungsordnung.getEintraegeWithAuslaufdauer(schuljahr, sf).stream()
					.noneMatch(e -> (Pruefungsordnung.data().getWertByID(e.id) == Pruefungsordnung.APO_GOST)
							|| (Pruefungsordnung.data().getWertByID(e.id) == Pruefungsordnung.APO_GOST_C10)));
		}
	}

	/**
	 * Testfall: Übergang von der APO-SI05 zur APO-SI20 an Gesamtschule, Hauptschule und Realschule.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: APO-SI05 und APO-SI20 ab 2019.")
	void testApoSI05UndApoSI20() {
		assertTrue(isAllowed(2018, Schulform.GE, 6001));
		assertFalse(isAllowed(2018, Schulform.GE, 6002));
		assertTrue(isAllowed(2019, Schulform.GE, 6002));
		assertFalse(isAllowed(2019, Schulform.GE, 6003));
		assertTrue(isAllowed(2026, Schulform.GE, 6001));
		assertFalse(isAllowed(2027, Schulform.GE, 6001));
		assertTrue(isAllowed(2019, Schulform.H, 6003));
		assertTrue(isAllowed(2019, Schulform.R, 6003));
		assertFalse(isAllowed(2019, Schulform.R, 6002));
	}

	/**
	 * Testfall: Die AO-GS von 1979 hat keine Auslaufdauer.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: AO-GS00 ohne Auslaufdauer.")
	void testAoGS00() {
		assertTrue(isAllowed(2004, Schulform.G, 4000));
		assertFalse(isAllowed(2005, Schulform.G, 4000));
		assertTrue(isAllowed(2005, Schulform.G, 4001));
	}

	/**
	 * Testfall: Die AO-LB86 läuft mit dem Eintritt 2006 und der Auslaufdauer bis 2011 aus.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: AO-LB86 mit Auslaufdauer.")
	void testAoLB86() {
		assertTrue(isAllowed(2006, Schulform.S, 7000));
		assertTrue(isAllowed(2011, Schulform.S, 7000));
		assertFalse(isAllowed(2012, Schulform.S, 7000));
		assertFalse(isAllowed(2006, Schulform.H, 7000));
	}

	/**
	 * Testfall: Die APO-BK gilt am Berufskolleg und an der Hiberniaschule, die Hiberniaschule aber erst ab 2003.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: APO-BK an BK, SB und HI.")
	void testApoBK() {
		assertTrue(isAllowed(2026, Schulform.BK, 1004));
		assertTrue(isAllowed(2026, Schulform.SB, 1004));
		assertTrue(isAllowed(2026, Schulform.HI, 1004));
		assertFalse(isAllowed(2026, Schulform.GY, 1004));
		assertTrue(isAllowed(2000, Schulform.BK, 1000));
		assertFalse(isAllowed(2000, Schulform.HI, 1000));
	}

	/**
	 * Testfall: An Waldorfschulen gelten beide Waldorf-Verordnungen, an Waldorf-Förderschulen nur die PO-Waldorf-S I.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: Waldorfschulen.")
	void testWaldorf() {
		final Set<Pruefungsordnung> fw = Pruefungsordnung.getEintraegeWithAuslaufdauer(2026, Schulform.FW).stream()
				.map(e -> Pruefungsordnung.data().getWertByID(e.id)).collect(Collectors.toSet());
		assertEquals(Set.of(Pruefungsordnung.PO_WALDORF_SI, Pruefungsordnung.PO_WALDORF), fw);
		final Set<Pruefungsordnung> wf = Pruefungsordnung.getEintraegeWithAuslaufdauer(2026, Schulform.WF).stream()
				.map(e -> Pruefungsordnung.data().getWertByID(e.id)).collect(Collectors.toSet());
		assertEquals(Set.of(Pruefungsordnung.PO_WALDORF_SI), wf);
	}

	/**
	 * Testfall: Jede im Schuljahr 2026 bestehende Schulform hat mindestens eine zulässige Prüfungsordnung.
	 */
	@Test
	@DisplayName("Teste CoreType Pruefungsordnung: Jede Schulform hat 2026 eine Prüfungsordnung.")
	void testAbdeckungAllerSchulformen() {
		for (final Schulform sf : Schulform.data().getWerteBySchuljahr(2026)) {
			assertFalse(Pruefungsordnung.getEintraegeWithAuslaufdauer(2026, sf).isEmpty(), "Keine Prüfungsordnung für " + sf.name());
		}
	}

	/**
	 * Testfall: Das Kürzel einer Schild-Prüfungsordnung wird dem Core-Type-Wert zugeordnet.
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild
	 * @param erwartet        der Bezeichner des erwarteten Core-Type-Wertes oder leer
	 */
	@ParameterizedTest
	@CsvSource({
		"GE/APO-SI20/5-10, APO_SI20",
		"GE/APO-SI05/5-10, APO_SI",
		"H/APO-SI05/5-10, APO_SI",
		"APO-GOSt(B)10/G8, APO_GOST",
		"APO-GOSt(C)10/G9, APO_GOST_C10",
		"APO-GOSt(C)10, APO_GOST_C10",
		"APO-GOSt01/11-13, APO_GOST",
		"APO-BK-13/C-BFS-BK, APO_BK",
		"APO-WBK10-AG, APO_WBK",
		"APO-WbK-00/KL, APO_WBK",
		"S/AOSF-SI05/5-10, AOSF",
		"S/AO-LB86/10, AO_LB",
		"G/AO-GS05/1-4, AO_GS",
		"GE/AO-SI99/5-10, AO_SI",
		"XYZ/5-10, ",
		"'', "
	})
	@DisplayName("Teste CoreType Pruefungsordnung: Zuordnung über das Schild-Kürzel.")
	void testGetByKuerzelSchild(final String kuerzelSchild, final String erwartet) {
		final Pruefungsordnung po = Pruefungsordnung.getByKuerzelSchild((kuerzelSchild == null) ? "" : kuerzelSchild);
		if (erwartet == null) {
			assertNull(po);
		} else {
			assertEquals(Pruefungsordnung.valueOf(erwartet), po);
		}
	}

	/**
	 * Testfall: Das Kürzel einer Schild-Prüfungsordnung wird dem Historien-Eintrag der zugehörigen Fassung zugeordnet,
	 * unabhängig davon, welche Fassung in einem Schuljahr gültig ist. Bei mehreren Einträgen mit demselben Schlüssel
	 * wird der letzte Eintrag geliefert.
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild
	 * @param erwartet        die ID des erwarteten Historien-Eintrags oder leer
	 */
	@ParameterizedTest
	@CsvSource({
		"APO-GOSt(B)10/G8, 2004",
		"APO-GOSt(2027), 2005",
		"APO-GOSt01/11-13, 2001",
		"APO-GOSt(C)10/G9, 2003",
		"H/APO-SI05/5-9, 6003",
		"GE/APO-SI20/5-10, 6002",
		"APO-BK-13/C-BFS-BK, 1003",
		"APO-WBK10-AG, 3001",
		"APO-WbK-00/KL, 3000",
		"XYZ/5-10, ",
		"'', "
	})
	@DisplayName("Teste CoreType Pruefungsordnung: Historien-Eintrag über das Schild-Kürzel.")
	void testGetEintragByKuerzelSchild(final String kuerzelSchild, final Long erwartet) {
		final PruefungsordnungKatalogEintrag eintrag = Pruefungsordnung.getEintragByKuerzelSchild((kuerzelSchild == null) ? "" : kuerzelSchild);
		if (erwartet == null) {
			assertNull(eintrag);
		} else {
			assertNotNull(eintrag);
			assertEquals(erwartet, eintrag.id);
		}
	}

}
