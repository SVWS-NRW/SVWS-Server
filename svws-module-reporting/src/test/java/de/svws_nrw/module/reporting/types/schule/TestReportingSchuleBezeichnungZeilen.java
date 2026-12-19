package de.svws_nrw.module.reporting.types.schule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests der Schulbezeichnung als Zeilenliste in {@link ReportingSchuleBasisdatenNRW}.
 * <p>Die Kopfzeile der Listenreports gibt jede Zeile einzeln und maskiert aus. Leere Felder ergeben keine Leerzeile, und ohne erste Bezeichnung bleibt
 * der Bereich leer.</p>
 */
class TestReportingSchuleBezeichnungZeilen {

	/**
	 * Erzeugt eine Schule mit der übergebenen Bezeichnung.
	 *
	 * @param bezeichnung die Bezeichnungsfelder
	 *
	 * @return die Schule
	 */
	private static ReportingSchuleBasisdatenNRW schule(final List<String> bezeichnung) {
		return new ReportingSchulkatalogEintragNRW(bezeichnung, null, null, null, null, null, 123456, null, null, null, 1, true, null, null, null, null, 1);
	}


	@Test
	void testLeereFelderEntfallen() {
		final ReportingSchuleBasisdatenNRW schule = schule(Arrays.asList(" Gymnasium ", "  ", null, " am Park "));
		assertEquals(List.of("Gymnasium", "am Park"), schule.bezeichnungSchuleZeilen());
	}

	@Test
	void testOhneErsteBezeichnungGibtEsKeineZeilen() {
		assertEquals(List.of(), schule(List.of("", "am Park")).bezeichnungSchuleZeilen());
		assertEquals(List.of(), schule(null).bezeichnungSchuleZeilen());
	}

	@Test
	void testDieMehrzeiligeBezeichnungFolgtDenZeilen() {
		final ReportingSchuleBasisdatenNRW schule = schule(List.of("Gymnasium", "", "am Park"));
		assertEquals("Gymnasium%nam Park", schule.bezeichnungSchuleMehrzeilig());
	}

}
