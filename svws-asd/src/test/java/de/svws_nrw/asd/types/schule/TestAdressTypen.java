package de.svws_nrw.asd.types.schule;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Diese Klasse stellt JUnit-Tests für den Core-Type {@link AdressTypen}
 * zur Verfügung.
 */
@DisplayName("Teste den Core-Type AdressTypen")
class TestAdressTypen {

	/**
	 * Initialisiert die Core-Types, damit die Tests ausgeführt werden können.
	 * Beim Laden der Core-Type-Daten werden die JSON-Dateien auf Plausibilität
	 * geprüft.
	 */
	@BeforeAll
	static void setup() {
		ASDCoreTypeUtils.initAll();
	}


	/**
	 * Test des CoreTypes AdressTypen
	 *
	 * CoreType: AdressTypen
	 * Testfall: Prüft die Anzahl der möglichen Werte
	 * Ergebnis: Erwartete Anzahl - 4
	 */
	@Test
	@DisplayName("Teste CoreType AdressTypen: Anzahl der vorhandenen Werte.")
	void testAdressTypen_AnzahlEintraege() {
		assertEquals(4, AdressTypen.data().getWerte().size());
	}

	/**
	 * Test des CoreTypes AdressTypen
	 *
	 * CoreType: AdressTypen
	 * Testfall: Prüft, ob zu jedem Wert des Enums ein Eintrag mit Historie in den Daten vorhanden ist
	 * Ergebnis: Jeder Wert besitzt genau einen Historieneintrag
	 */
	@Test
	@DisplayName("Teste CoreType AdressTypen: Zu jedem Wert existiert ein Historieneintrag.")
	void testAdressTypen_HistorieZuJedemWert() {
		for (final AdressTypen wert : AdressTypen.values()) {
			assertEquals(1, AdressTypen.data().getHistorieByWert(wert).size());
		}
	}

	/**
	 * Test des CoreTypes AdressTypen
	 *
	 * CoreType: AdressTypen
	 * Testfall: Prüft den Text beim Wert SCHULBETRIEB
	 * Ergebnis: Erwarteter Wert - "Schulbetrieb"
	 */
	@Test
	@DisplayName("Teste CoreType AdressTypen: Korrekter Text beim Wert SCHULBETRIEB.")
	void testAdressTypen_TextBeiSCHULBETRIEB() {
		assertEquals("Schulbetrieb", AdressTypen.data().getHistorieByWert(AdressTypen.SCHULBETRIEB).getFirst().text);
	}

	/**
	 * Test des CoreTypes AdressTypen
	 *
	 * CoreType: AdressTypen
	 * Testfall: Prüft den Zugriff über die ID und den Text bei AUSSERSCHULISCHER_LERNORT
	 * Ergebnis: ID 4 liefert den Eintrag "außerschulischer Lernort"
	 */
	@Test
	@DisplayName("Teste CoreType AdressTypen: Zugriff über die ID beim Wert AUSSERSCHULISCHER_LERNORT.")
	void testAdressTypen_IDBeiAUSSERSCHULISCHER_LERNORT() {
		final var eintrag = AdressTypen.data().getEintragByID(4L);
		assertNotNull(eintrag);
		assertEquals("außerschulischer Lernort", eintrag.text);
	}

}
