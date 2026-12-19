package de.svws_nrw.module.reporting.types.schueler.erzieher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests der Zeilenlisten in {@link ReportingErzieherArtGruppe}.
 * <p>Briefe und Kontaktlisten geben jede Zeile einzeln und maskiert aus. Jeder Erzieher erhält eine Anredezeile, die Adresse folgt einmal. Leere
 * E-Mail-Adressen ergeben keine Zeile.</p>
 */
class TestReportingErzieherArtGruppeZeilen {

	/**
	 * Erzeugt einen Erzieher, der in der Hauptstraße 1 in 12345 Musterstadt wohnt.
	 *
	 * @param anrede die Anrede mit allen Vornamen und dem Nachnamen
	 * @param email  die private E-Mail-Adresse
	 *
	 * @return der Erzieher
	 */
	private static ReportingErzieher erzieher(final String anrede, final String email) {
		final ReportingErzieher erzieher = mock(ReportingErzieher.class);
		when(erzieher.anredeAnschriftVornamenNachname()).thenReturn(anrede);
		when(erzieher.emailPrivat()).thenReturn(email);
		when(erzieher.adresseZeilen()).thenReturn(List.of("Hauptstraße 1", "12345 Musterstadt"));
		return erzieher;
	}

	/**
	 * Erzeugt eine Gruppe aus den übergebenen Erziehern.
	 *
	 * @param erzieher die Erzieher der Gruppe
	 *
	 * @return die Gruppe
	 */
	private static ReportingErzieherArtGruppe gruppe(final ReportingErzieher... erzieher) {
		return new ReportingErzieherArtGruppe("Eltern", List.of(erzieher), 1, null, 1);
	}


	@Test
	void testJederErzieherErhaeltEineAnredezeile() {
		assertEquals(List.of("Frau Erika Mustermann", "Herrn Max Mustermann", "Hauptstraße 1", "12345 Musterstadt"),
				gruppe(erzieher("Frau Erika Mustermann", ""), erzieher("Herrn Max Mustermann", "")).anschriftVornamenNachnameZeilen());
	}

	@Test
	void testLeereEmailAdressenEntfallen() {
		assertEquals(List.of("erika@example.de", "max@example.de"),
				gruppe(erzieher("Frau", "erika@example.de"), erzieher("Herrn", "max@example.de")).emailAdressenZeilen());
		assertEquals(List.of("erika@example.de"), gruppe(erzieher("Frau", "erika@example.de"), erzieher("Herrn", "")).emailAdressenZeilen());
		assertEquals(List.of("max@example.de"), gruppe(erzieher("Frau", ""), erzieher("Herrn", "max@example.de")).emailAdressenZeilen());
	}

	@Test
	void testOhneErzieherGibtEsKeineZeilen() {
		assertEquals(List.of(), gruppe().anschriftVornamenNachnameZeilen());
		assertEquals(List.of(), gruppe().emailAdressenZeilen());
	}

}
