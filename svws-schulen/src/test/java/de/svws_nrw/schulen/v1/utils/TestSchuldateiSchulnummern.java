package de.svws_nrw.schulen.v1.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.schulen.v1.SchuldateiTestDaten;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitEigenschaft;

/**
 * Testet die Hilfsmethoden zur Einordnung von Schulnummern und Testschulen der Schuldatei.
 */
@DisplayName("Teste die Einordnung von Schulnummern und SVWS-Testschulen der Schuldatei")
class TestSchuldateiSchulnummern {

	/** Die Art der Organisationseinheit für Testschulen */
	private static final long ART_TESTSCHULE = 15;



	@ParameterizedTest
	@ValueSource(strings = { "100000", "152523", "199999", "593001", "593010", "593018" })
	@DisplayName("Schulnummern öffentlicher Schulen und Ersatzschulen in NRW sowie der SVWS-Testschulen gelten als Schulen in NRW")
	void testIstSchulnummerSchuleNRW(final String schulnummer) {
		assertTrue(SchuldateiUtils.istSchulnummerSchuleNRW(schulnummer));
	}


	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "593000", "593019", "590200", "666666", "999999", "200001", "099999", "10000", "1000000", "1a0000", " 10000", "+10000" })
	@DisplayName("Andere Schulnummern gelten nicht als Schulen in NRW")
	void testIstKeineSchulnummerSchuleNRW(final String schulnummer) {
		assertFalse(SchuldateiUtils.istSchulnummerSchuleNRW(schulnummer));
	}


	@ParameterizedTest
	@ValueSource(strings = { "900000", "987654", "999999" })
	@DisplayName("Sechsstellige Schulnummern mit 9 am Anfang gehören zu sonstigen Schulen")
	void testIstSchulnummerSonstigeSchule(final String schulnummer) {
		assertTrue(SchuldateiUtils.istSchulnummerSonstigeSchule(schulnummer));
	}


	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "90000", "9000000", "9a0000", " 90000", "100000", "593001", "200001" })
	@DisplayName("Andere Schulnummern gehören nicht zu sonstigen Schulen")
	void testIstKeineSchulnummerSonstigeSchule(final String schulnummer) {
		assertFalse(SchuldateiUtils.istSchulnummerSonstigeSchule(schulnummer));
	}


	private static SchuldateiOrganisationseinheit createOrganisationseinheit(final String oeart, final String eigenschaft, final String gueltigbis) {
		final SchuldateiOrganisationseinheit oe = new SchuldateiOrganisationseinheit();
		oe.schulnummer = "593001";
		oe.oeart = oeart;
		if (eigenschaft != null) {
			final SchuldateiOrganisationseinheitEigenschaft e = new SchuldateiOrganisationseinheitEigenschaft();
			e.schulnummer = "593001";
			e.id = 1;
			e.eigenschaft = eigenschaft;
			e.gueltigab = "01.08.1973";
			e.gueltigbis = gueltigbis;
			oe.oeEigenschaften.add(e);
		}
		return oe;
	}


	@Test
	@DisplayName("Eine Testschule mit der im Schuljahr gültigen Eigenschaft 'Testschule SVWS' ist eine SVWS-Testschule")
	void testIstTestschuleSVWS() {
		assertTrue(SchuldateiUtils.istTestschuleSVWS(createOrganisationseinheit("15", "14", "31.12.9999"), 2025));
	}


	@Test
	@DisplayName("Ohne gültige Eigenschaft 'Testschule SVWS' oder bei einer anderen Art ist eine Organisationseinheit keine SVWS-Testschule")
	void testIstKeineTestschuleSVWS() {
		assertFalse(SchuldateiUtils.istTestschuleSVWS(createOrganisationseinheit("15", null, null), 2025), "ohne Eigenschaft");
		assertFalse(SchuldateiUtils.istTestschuleSVWS(createOrganisationseinheit("15", "11", "31.12.9999"), 2025), "Testschule ASD");
		assertFalse(SchuldateiUtils.istTestschuleSVWS(createOrganisationseinheit("15", "14", "31.07.2024"), 2025), "Eigenschaft ausgelaufen");
		assertFalse(SchuldateiUtils.istTestschuleSVWS(createOrganisationseinheit("1", "14", "31.12.9999"), 2025), "Art Schule");
	}


	@Test
	@DisplayName("Die freigegebenen Schulnummern entsprechen genau den SVWS-Testschulen der mitgelieferten Schuldatei")
	void testKonsistenzMitSchuldatei() throws IOException {
		final LocalDate heute = LocalDate.now();
		final int schuljahr = (heute.getMonthValue() < 8) ? (heute.getYear() - 1) : heute.getYear();
		final Set<String> testschulenSVWS = new TreeSet<>();
		for (final SchuldateiOrganisationseinheit oe : SchuldateiTestDaten.readOrganisationseinheiten(ART_TESTSCHULE, Integer.MAX_VALUE)) {
			if (SchuldateiUtils.istTestschuleSVWS(oe, schuljahr)) {
				testschulenSVWS.add(oe.schulnummer);
			}
		}
		assertFalse(testschulenSVWS.isEmpty(), "Die Schuldatei enthält keine SVWS-Testschulen.");
		// Alle Schulnummern außerhalb des Bereichs 100000 bis 199999, die als Schulen in NRW freigegeben sind
		final Set<String> freigegeben = IntStream.range(200000, 1000000).mapToObj(String::valueOf)
				.filter(SchuldateiUtils::istSchulnummerSchuleNRW).collect(Collectors.toCollection(TreeSet::new));
		assertEquals(testschulenSVWS, freigegeben,
				"Die SVWS-Testschulen der Schuldatei passen nicht zu dem in SchuldateiUtils freigegebenen Bereich. Ist der Bereich nach einer Aktualisierung anzupassen?");
	}

}
