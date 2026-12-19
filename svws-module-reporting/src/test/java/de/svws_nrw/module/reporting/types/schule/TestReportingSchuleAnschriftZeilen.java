package de.svws_nrw.module.reporting.types.schule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests der Schulanschrift als Zeilenliste in {@link ReportingSchuleBasisdatenNRW}.
 * <p>Briefköpfe geben jede Zeile einzeln und maskiert aus. Ohne Straße entfällt deren Zeile, ohne erste Bezeichnung bleibt die Anschrift leer.</p>
 */
class TestReportingSchuleAnschriftZeilen {

	/**
	 * Erzeugt eine Schule in 12345 Musterstadt mit der übergebenen Bezeichnung und Straße.
	 *
	 * @param bezeichnung die Bezeichnungsfelder
	 * @param strasse     der Straßenname, die Hausnummer ist immer 1
	 *
	 * @return die Schule
	 */
	private static ReportingSchuleBasisdatenNRW schule(final List<String> bezeichnung, final String strasse) {
		return new ReportingSchulkatalogEintragNRW(bezeichnung, null, null, "1", "Musterstadt", "12345", 123456, strasse, null, null, 1, true, null, null,
				null, null, 1);
	}


	@Test
	void testDieAnschriftFolgtDerBezeichnung() {
		assertEquals(List.of("Gymnasium", "am Park", "Hauptstraße 1", "12345 Musterstadt"),
				schule(List.of("Gymnasium", "", "am Park"), "Hauptstraße").anschriftVollstaendigZeilen());
	}

	@Test
	void testOhneStrasseEntfaelltIhreZeile() {
		assertEquals(List.of("Gymnasium", "12345 Musterstadt"), schule(List.of("Gymnasium"), null).anschriftVollstaendigZeilen());
	}

	@Test
	void testOhneErsteBezeichnungBleibtDieAnschriftLeer() {
		assertEquals(List.of(), schule(List.of("", "am Park"), "Hauptstraße").anschriftVollstaendigZeilen());
	}

}
