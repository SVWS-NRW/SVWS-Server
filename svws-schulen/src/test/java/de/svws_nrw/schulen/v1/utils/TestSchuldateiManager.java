package de.svws_nrw.schulen.v1.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.schulen.v1.SchuldateiTestDaten;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiIssue;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitErreichbarkeit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitMerkmal;

/**
 * Tests für den {@link SchuldateiManager}.
 */
@DisplayName("Teste die Funktionen des Schuldatei-Managers.")
class TestSchuldateiManager {

	/** Der Manager für die Schuldatei */
	static final SchuldateiManager manager = SchuldateiTestManager.createLocal();


	@Test
	@DisplayName("Prüfe exemplarisch den Zugriff auf eine Organisationsheit")
	void testSchuleXY() {
		final SchuldateiOrganisationseinheitManager msb = manager.getOrganisationsheinheitManager("1016");
		assertEquals("NRW", msb.getBundeslandkennung());
		assertEquals("3", msb.getArt());
		assertEquals("Düsseldorf, MSB", msb.getGrunddaten().kurzbezeichnung);
		assertEquals("0A", msb.getSchulform(2024));
		assertEquals("0A", msb.getSchulformASD(2024));
		assertEquals("", msb.getSchulart(2024));
		final SchuldateiOrganisationseinheitManager schule100015 = manager.getOrganisationsheinheitManager("100015");
		final SchuldateiOrganisationseinheitAdressManager schule100015adr1 = schule100015.getHauptstandort(2019);
		final SchuldateiOrganisationseinheitAdressManager schule100015adr2 = schule100015.getHauptstandort(2020);
		final SchuldateiOrganisationseinheitAdressManager schule100015adr3 = schule100015.getHauptstandort(2022);
		final SchuldateiOrganisationseinheitAdressManager schule100015adr4 = schule100015.getHauptstandort(2023);
		// Hauptstandort-Adressen im Export: 1855 (01.08.2017-18.03.2021), 1857 (19.03.2021-31.07.2023), 1856 (ab 01.08.2023)
		assertEquals(1855, schule100015adr1.getID());
		assertEquals(1857, schule100015adr2.getID());
		assertEquals(1857, schule100015adr3.getID());
		assertEquals(1856, schule100015adr4.getID());
	}


	/**
	 * Erstellt einen Manager mit den vollständigen Katalogen, aber nur mit der Organisationseinheit
	 * mit der angegebenen Schulnummer (Ausschnitt der Schuldatei). Dabei wird nur diese Organisationseinheit
	 * gelesen und nicht die vollständige Schuldatei.
	 *
	 * @param schulnummer   die Schulnummer der Organisationseinheit
	 *
	 * @return der Manager
	 *
	 * @throws IOException   falls die Dateien nicht gelesen werden können
	 */
	private static SchuldateiManager managerNur(final String schulnummer) throws IOException {
		final Schuldatei ausschnitt = new Schuldatei();
		ausschnitt.organisationseinheit.add(SchuldateiTestDaten.readOrganisationseinheit(schulnummer));
		return new SchuldateiManager(ausschnitt, SchuldateiTestDaten.readKataloge());
	}


	@Test
	@DisplayName("Prüfe, dass Validierungsbefunde gesammelt werden, statt den Aufbau des Managers abzubrechen")
	void testIssuesInsteadOfAbort() throws IOException {
		final Schuldatei schuldatei = new Schuldatei();
		final SchuldateiOrganisationseinheit gueltig = new SchuldateiOrganisationseinheit();
		gueltig.schulnummer = "1";
		gueltig.oeart = "99999";  // nicht im Katalog
		final SchuldateiOrganisationseinheit zweite = new SchuldateiOrganisationseinheit();
		zweite.schulnummer = "2";
		zweite.oeart = "99999";
		schuldatei.organisationseinheit.add(gueltig);
		schuldatei.organisationseinheit.add(zweite);
		final SchuldateiKataloge kataloge = SchuldateiTestDaten.readKataloge();
		final SchuldateiManager m = new SchuldateiManager(schuldatei, kataloge);
		assertNotNull(m.getOrganisationsheinheitManager("1"), "Die Organisationseinheit muss trotz Befund verfügbar sein.");
		assertNotNull(m.getOrganisationsheinheitManager("2"));
		final List<SchuldateiIssue> issues = m.getValidationIssues();
		assertTrue(issues.stream().anyMatch(b -> "1".equals(b.schulnummer) && b.message.contains("99999")), "Befund zu Schulnummer 1 fehlt: " + issues);
		assertTrue(issues.stream().anyMatch(b -> "2".equals(b.schulnummer) && b.message.contains("99999")), "Befund zu Schulnummer 2 fehlt: " + issues);
	}


	@Test
	@DisplayName("Prüfe, dass doppelte Schulnummern als Befund gemeldet werden")
	void testDoppelteSchulnummer() throws IOException {
		final Schuldatei schuldatei = new Schuldatei();
		for (int i = 0; i < 2; i++) {
			final SchuldateiOrganisationseinheit oe = new SchuldateiOrganisationseinheit();
			oe.schulnummer = "4711";
			oe.oeart = "1";
			schuldatei.organisationseinheit.add(oe);
		}
		final SchuldateiKataloge kataloge = SchuldateiTestDaten.readKataloge();
		final SchuldateiManager m = new SchuldateiManager(schuldatei, kataloge);
		assertTrue(m.getValidationIssues().stream().anyMatch(b -> b.message.contains("doppelt") && b.message.contains("4711")));
	}


	@Test
	@DisplayName("Prüfe, dass ein Merkmal, das länger gilt als sein Katalogeintrag, nicht beanstandet wird (Teilgültigkeit)")
	void testMerkmalVorKatalogeintrag() throws IOException {
		// Merkmal 6 gilt bei der Schulnummer 100000 seit 1974, der Katalogeintrag erst seit 2019
		final List<SchuldateiIssue> issues = managerNur("100000").getValidationIssues();
		assertFalse(issues.stream().anyMatch(b -> b.message.contains("Das Merkmal")), "Unerwarteter Befund: " + issues);
	}


	@Test
	@DisplayName("Prüfe, dass ein leerer Internatsbetrieb wie 'kein Internatsbetrieb' behandelt wird")
	void testInternatsbetriebLeer() throws IOException {
		final List<SchuldateiIssue> issues = managerNur("100600").getValidationIssues();
		assertFalse(issues.stream().anyMatch(b -> b.message.contains("Internatsbetrieb")), "Unerwarteter Befund: " + issues);
	}


	@Test
	@DisplayName("Prüfe, dass eine Liegenschaft ohne Adresse als Befund gemeldet wird")
	void testLiegenschaftOhneAdresse() throws IOException {
		final Schuldatei schuldatei = new Schuldatei();
		final SchuldateiOrganisationseinheit oe = new SchuldateiOrganisationseinheit();
		oe.schulnummer = "4711";
		oe.oeart = "1";
		final SchuldateiOrganisationseinheitErreichbarkeit erreichbarkeit = new SchuldateiOrganisationseinheitErreichbarkeit();
		erreichbarkeit.schulnummer = "4711";
		erreichbarkeit.id = 1;
		erreichbarkeit.liegenschaft = 4;  // keine Adresse mit dieser Liegenschaft
		erreichbarkeit.codekey = "01";
		erreichbarkeit.codewert = "4711@schule.nrw.de";
		oe.erreichbarkeiten.add(erreichbarkeit);
		schuldatei.organisationseinheit.add(oe);
		final SchuldateiManager m = new SchuldateiManager(schuldatei, SchuldateiTestDaten.readKataloge());
		final List<SchuldateiIssue> issues = m.getOrganisationsheinheitManager("4711").getIssues();
		assertTrue(issues.stream().anyMatch(b -> b.message.contains("Liegenschaftsnummer 4") && "4711".equals(b.schulnummer)), "Befund fehlt: " + issues);
	}


	@Test
	@DisplayName("Prüfe, dass alle Befunde einer Organisationseinheit gesammelt werden und nicht nur der erste je Bereich")
	void testAllIssuesOfOrganisationseinheit() throws IOException {
		final Schuldatei schuldatei = new Schuldatei();
		final SchuldateiOrganisationseinheit oe = new SchuldateiOrganisationseinheit();
		oe.schulnummer = "4711";
		oe.oeart = "1";
		for (int i = 0; i < 2; i++) {
			final SchuldateiOrganisationseinheitMerkmal merkmal = new SchuldateiOrganisationseinheitMerkmal();
			merkmal.schulnummer = "4711";
			merkmal.id = i;
			merkmal.merkmal = 9000 + i;  // nicht im Katalog
			oe.merkmal.add(merkmal);
		}
		schuldatei.organisationseinheit.add(oe);
		final SchuldateiKataloge kataloge = SchuldateiTestDaten.readKataloge();
		final SchuldateiManager m = new SchuldateiManager(schuldatei, kataloge);
		final List<SchuldateiIssue> issues = m.getOrganisationsheinheitManager("4711").getIssues();
		assertTrue(issues.stream().anyMatch(b -> b.message.contains("9000")), "Befund zu Merkmal 9000 fehlt: " + issues.size());
		assertTrue(issues.stream().anyMatch(b -> b.message.contains("9001")), "Befund zu Merkmal 9001 fehlt: " + issues.size());
		assertTrue(issues.stream().allMatch(b -> "4711".equals(b.schulnummer)));
		assertEquals("Merkmale", issues.stream().filter(b -> b.message.contains("9000")).findFirst().get().bereich);
	}


	@Test
	@DisplayName("Prüfe den Zugriff auf die Grunddaten der Organisationseinheit ohne Schuljahr")
	void testGrunddatenOhneSchuljahr() {
		final SchuldateiOrganisationseinheitManager msb = manager.getOrganisationsheinheitManager("1016");
		assertEquals("Düsseldorf, MSB", msb.getGrunddaten().kurzbezeichnung);
		assertEquals("Ministerium", msb.getAmtlicheBezeichnung1());
		final SchuldateiOrganisationseinheitManager schule = manager.getOrganisationsheinheitManager("100015");
		assertEquals(schule.getGrunddaten().schultraegernummer, schule.getSchultraeger().getSchulnummer());
	}

}
