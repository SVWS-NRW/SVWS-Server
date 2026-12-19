package de.svws_nrw.module.reporting.types.schueler.gost.laufbahnplanung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.svws_nrw.module.reporting.types.lehrer.ReportingLehrer;

/**
 * Tests des Unterschriftfelds der Beratungslehrkräfte in {@link ReportingSchuelerGostLaufbahnplanung}.
 * <p>Der Wahlbogen gibt jede Lehrkraft in einer eigenen Zeile und maskiert aus.</p>
 */
class TestReportingSchuelerGostLaufbahnplanungUnterschriftfeld {

	/**
	 * Erzeugt eine Lehrkraft mit der übergebenen Beschriftung für das Unterschriftfeld.
	 *
	 * @param unterschriftfeld die Beschriftung mit kurzem Vornamen und ohne Amtsbezeichnung
	 *
	 * @return die Lehrkraft
	 */
	private static ReportingLehrer lehrer(final String unterschriftfeld) {
		final ReportingLehrer lehrer = mock(ReportingLehrer.class);
		when(lehrer.unterschriftfeld(true, false)).thenReturn(unterschriftfeld);
		return lehrer;
	}

	/**
	 * Erzeugt eine Laufbahnplanung mit den übergebenen Beratungslehrkräften. Der Konstruktor bleibt außen vor, weil er alle Laufbahndaten verlangt.
	 *
	 * @param lehrkraefte die Beratungslehrkräfte
	 *
	 * @return die Laufbahnplanung
	 */
	private static ReportingSchuelerGostLaufbahnplanung laufbahnplanung(final ReportingLehrer... lehrkraefte) {
		final ReportingSchuelerGostLaufbahnplanung laufbahnplanung = mock(ReportingSchuelerGostLaufbahnplanung.class, CALLS_REAL_METHODS);
		laufbahnplanung.beratungslehrkraefte = new ArrayList<>(List.of(lehrkraefte));
		return laufbahnplanung;
	}


	@Test
	void testJedeLehrkraftStehtInEinerEigenenZeile() {
		assertEquals(List.of("A. Muster", "B. Beispiel"), laufbahnplanung(lehrer(" A. Muster "), lehrer("B. Beispiel")).unterschriftfeldBeratungslehrkraefteZeilen());
	}

	@Test
	void testOhneLehrkraefteGibtEsKeineZeilen() {
		assertEquals(List.of(), laufbahnplanung().unterschriftfeldBeratungslehrkraefteZeilen());
	}

}
