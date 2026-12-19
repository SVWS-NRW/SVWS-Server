package de.svws_nrw.module.reporting.types.person;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests der Briefanschrift als Zeilenliste in {@link ReportingPerson}.
 * <p>Briefe geben jede Zeile einzeln und maskiert aus. Die Anrede steht vor der Adresse, ein Ortsteil vor der Straße.</p>
 */
class TestReportingPersonAnschriftZeilen {

	/**
	 * Erzeugt eine Person in der Hauptstraße 1 in 12345 Musterstadt. Der Konstruktor bleibt außen vor, weil er alle Personendaten verlangt.
	 *
	 * @param ortsteil der Name des Ortsteils, leer ohne Ortsteil
	 *
	 * @return die Person
	 */
	private static ReportingPerson person(final String ortsteil) {
		final ReportingPerson person = mock(ReportingPerson.class, CALLS_REAL_METHODS);
		doReturn(ortsteil).when(person).wohnortsteilname();
		doReturn("Hauptstraße 1").when(person).strassennameHausnummer();
		doReturn("12345 Musterstadt").when(person).plzOrt();
		doReturn("Frau Erika Maria Mustermann").when(person).anredeAnschriftVornamenNachname();
		return person;
	}


	@Test
	void testDieAnschriftBestehtAusAnredeUndAdresse() {
		assertEquals(List.of("Frau Erika Maria Mustermann", "Hauptstraße 1", "12345 Musterstadt"), person("").anschriftVornamenNachnameZeilen());
	}

	@Test
	void testEinOrtsteilStehtVorDerStrasse() {
		assertEquals(List.of("OT Nord", "Hauptstraße 1", "12345 Musterstadt"), person("Nord").adresseZeilen());
	}

}
