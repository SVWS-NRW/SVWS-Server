package de.svws_nrw.schulen.v1.utils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiEintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiIssue;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import de.svws_nrw.schulen.v1.data.SchuldateiKatalogeintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;

/**
 * Tests für den Umgang mit leeren und fehlerhaften Datumswerten der Gültigkeit in der Schuldatei.
 */
@DisplayName("Teste den Umgang mit leeren und fehlerhaften Datumswerten der Schuldatei.")
class TestSchuldateiDatumswerte {

	private static SchuldateiEintrag eintrag(final String ab, final String bis) {
		final SchuldateiEintrag e = new SchuldateiEintrag();
		e.gueltigab = ab;
		e.gueltigbis = bis;
		return e;
	}

	@Test
	@DisplayName("Das Schuljahr eines Datums beginnt am 1. August")
	void testSchuljahrAusDatum() {
		assertEquals(2025, SchuldateiUtils.schuljahrAusDatum("01.08.2025"));
		assertEquals(2025, SchuldateiUtils.schuljahrAusDatum("31.12.2025"));
		assertEquals(2024, SchuldateiUtils.schuljahrAusDatum("31.07.2025"));
		assertEquals(2024, SchuldateiUtils.schuljahrAusDatum("01.01.2025"));
	}

	@Test
	@DisplayName("Fehlerhafte Datumswerte werden mit einer IllegalArgumentException abgelehnt")
	void testFehlerhafteDatumswerte() {
		for (final String datum : List.of("kaputt", "", "1.2", "01.08", "01.08.2025.1", "00.08.2025", "32.08.2025", "01.00.2025", "01.13.2025", "aa.bb.cccc", "01-08-2025", "01.08.2025x", "01.08.2025 00:00", " 01.08.2025", "01. 8.2025", "+1.08.2025", "01.08.-2025", "01.08.12345678901")) {
			assertThrows(IllegalArgumentException.class, () -> SchuldateiUtils.schuljahrAusDatum(datum), "Datum '" + datum + "'");
		}
	}

	@Test
	@DisplayName("Beim Beginn der Gültigkeit bedeuten null und ein leerer Text immer gültig, beim Ende noch nicht eingeschränkt")
	void testOffeneGrenzen() {
		assertEquals(SchuldateiUtils._immerGueltigAb, SchuldateiUtils.schuljahrAusGueltigAb(null));
		assertEquals(SchuldateiUtils._immerGueltigAb, SchuldateiUtils.schuljahrAusGueltigAb(""));
		assertEquals(SchuldateiUtils._immerGueltigAb, SchuldateiUtils.schuljahrAusGueltigAb("  "));
		assertEquals(2025, SchuldateiUtils.schuljahrAusGueltigAb("01.08.2025"));
		assertEquals(SchuldateiUtils._immerGueltigBis, SchuldateiUtils.schuljahrAusGueltigBis(null));
		assertEquals(SchuldateiUtils._immerGueltigBis, SchuldateiUtils.schuljahrAusGueltigBis(""));
		assertEquals(SchuldateiUtils._immerGueltigBis, SchuldateiUtils.schuljahrAusGueltigBis("  "));
		assertEquals(2024, SchuldateiUtils.schuljahrAusGueltigBis("31.07.2025"));
		assertThrows(IllegalArgumentException.class, () -> SchuldateiUtils.schuljahrAusGueltigAb("kaputt"));
		assertThrows(IllegalArgumentException.class, () -> SchuldateiUtils.schuljahrAusGueltigBis("kaputt"));
	}

	@Test
	@DisplayName("Auch bei den Schuljahren für den Zeitraum eines Katalogeintrags sind null und ein leerer Text offene Grenzen, ein Wechsel im Schuljahr gilt erst ab dem nächsten")
	void testOffeneGrenzenKatalogeintrag() {
		assertEquals(SchuldateiUtils._immerGueltigAb, SchuldateiUtils.schuljahrGueltigAb(null));
		assertEquals(SchuldateiUtils._immerGueltigAb, SchuldateiUtils.schuljahrGueltigAb(""));
		assertEquals(SchuldateiUtils._immerGueltigBis, SchuldateiUtils.schuljahrGueltigBis(null));
		assertEquals(SchuldateiUtils._immerGueltigBis, SchuldateiUtils.schuljahrGueltigBis(" "));
		assertEquals(2025, SchuldateiUtils.schuljahrGueltigAb("01.08.2025"));
		assertEquals(2026, SchuldateiUtils.schuljahrGueltigAb("02.08.2025"));
		assertEquals(2024, SchuldateiUtils.schuljahrGueltigBis("31.07.2025"));
		assertThrows(IllegalArgumentException.class, () -> SchuldateiUtils.schuljahrGueltigAb("kaputt"));
		assertThrows(IllegalArgumentException.class, () -> SchuldateiUtils.schuljahrGueltigBis("kaputt"));
	}

	@Test
	@DisplayName("Ein leerer Text als Beginn oder Ende der Gültigkeit wirkt im Katalog-Manager wie null und wirft keine Exception")
	void testKatalogManagerLeerWieNull() throws IOException {
		final SchuldateiKataloge kataloge = SchuldateiReader.readKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
		final SchuldateiManager manager = new SchuldateiManager(new Schuldatei(), kataloge);
		final SchuldateiKatalogManager katalog = manager.katalogSchulformen;
		final List<String> werte = kataloge.katalog.stream().filter(k -> "Schulform".equals(k.katalog)).map((final SchuldateiKatalogeintrag k) -> k.wert).distinct().toList();
		assertTrue(werte.size() > 10);

		for (final String wert : werte) {
			final boolean mitNull = katalog.hasEintragInZeitraum(eintrag(null, null), wert);
			assertEquals(mitNull, assertDoesNotThrow(() -> katalog.hasEintragInZeitraum(eintrag("", ""), wert)), "Wert " + wert);
			assertEquals(mitNull, assertDoesNotThrow(() -> katalog.hasEintragInZeitraum(eintrag(" ", " "), wert)), "Wert " + wert);
			if (wert.matches("\\d+")) {
				final int zahl = Integer.parseInt(wert);
				final boolean teilMitNull = katalog.hasEintragInTeilzeitraum(eintrag(null, null), zahl);
				assertEquals(teilMitNull, assertDoesNotThrow(() -> katalog.hasEintragInTeilzeitraum(eintrag("", ""), zahl)), "Wert " + wert);
			}
		}
	}

	@Test
	@DisplayName("Ein fehlerhaftes Datum in einer Organisationseinheit ist ein Befund dieser Organisationseinheit und verhindert weder den Aufbau noch die Validierung der übrigen")
	void testFehlerhaftesDatumIstBefund() throws IOException {
		final Schuldatei vollstaendig = SchuldateiReader.readSchuldatei(SchuldateiResources.readKonten());
		final SchuldateiKataloge kataloge = SchuldateiReader.readKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
		final List<SchuldateiOrganisationseinheit> auswahl = new ArrayList<>(vollstaendig.organisationseinheit.stream().filter(oe -> "1".equals(oe.oeart)).limit(3).toList());
		final SchuldateiOrganisationseinheit mitAdresse = auswahl.get(0);
		final SchuldateiOrganisationseinheit mitSchulform = auswahl.get(1);
		final SchuldateiOrganisationseinheit korrekt = auswahl.get(2);
		mitAdresse.adressen.getFirst().gueltigbis = "kaputt-adresse";
		mitSchulform.grunddaten.schulform.stream().filter(sf -> "SchulformASD".equals(sf.schulformcode)).findFirst().orElseThrow().gueltigbis = "kaputt-schulform";
		final Schuldatei schuldatei = new Schuldatei();
		schuldatei.organisationseinheit = auswahl;

		final SchuldateiManager manager = assertDoesNotThrow(() -> new SchuldateiManager(schuldatei, kataloge));
		final List<SchuldateiIssue> issues = assertDoesNotThrow(() -> manager.getValidationIssues());

		assertTrue(issues.stream().anyMatch(i -> mitAdresse.schulnummer.equals(i.schulnummer) && i.message.contains("kaputt-adresse")),
				"Das fehlerhafte Datum der Adresse muss ein Befund dieser Organisationseinheit sein: " + issues);
		assertTrue(issues.stream().anyMatch(i -> mitSchulform.schulnummer.equals(i.schulnummer) && i.message.contains("kaputt-schulform")),
				"Das fehlerhafte Datum der Schulform muss ein Befund dieser Organisationseinheit sein: " + issues);
		assertTrue(issues.stream().noneMatch(i -> korrekt.schulnummer.equals(i.schulnummer) && i.message.contains("kaputt")),
				"Die übrigen Organisationseinheiten sind nicht betroffen: " + issues);
		assertNotNull(manager.getOrganisationsheinheitManager(korrekt.schulnummer), "Die korrekte Organisationseinheit hat einen Manager");
	}

	@Test
	@DisplayName("Ein leerer Beginn der Gültigkeit gilt als frühestmögliches Datum, ein leeres Ende als nicht eingeschränkt")
	void testBeginnUndEnde() {
		assertEquals(0, SchuldateiUtils.compareBeginn(null, ""));
		assertEquals(0, SchuldateiUtils.compareBeginn(" ", null));
		assertTrue(SchuldateiUtils.compareBeginn("", "01.01.2000") < 0);
		assertTrue(SchuldateiUtils.compareBeginn("01.01.2000", null) > 0);
		assertTrue(SchuldateiUtils.compareBeginn("01.01.2000", "02.01.2000") < 0);
		assertThrows(IllegalArgumentException.class, () -> SchuldateiUtils.compareBeginn("kaputt", "01.01.2000"));

		assertFalse(SchuldateiUtils.istEndeVorBeginn(null, "01.01.2000"));
		assertFalse(SchuldateiUtils.istEndeVorBeginn("01.01.2000", ""));
		assertFalse(SchuldateiUtils.istEndeVorBeginn("", ""));
		assertTrue(SchuldateiUtils.istEndeVorBeginn("31.12.1999", "01.01.2000"));
		assertFalse(SchuldateiUtils.istEndeVorBeginn("01.01.2000", "01.01.2000"));
	}

	@Test
	@DisplayName("Zwei leere Werte sind beim Vergleich gleich, ein leeres Ende liegt hinter jedem Datum")
	void testVergleichMitLeerenWerten() {
		assertEquals(0, SchuldateiUtils.compare(null, null));
		assertEquals(0, SchuldateiUtils.compare("", " "));
		assertEquals(1, SchuldateiUtils.compare("", "01.01.2000"));
		assertEquals(-1, SchuldateiUtils.compare("01.01.2000", null));
		assertEquals(0, SchuldateiUtils._comparatorSchuldateieintragZeitraumDescending.compare(eintrag("01.01.2000", null), eintrag("01.01.2000", "")));
	}

	@Test
	@DisplayName("Zeiträume mit leerem oder fehlendem Beginn überlappen sich nach ihren Enden, die Sortierung wirft keine NullPointerException")
	void testUeberlappungMitOffenemBeginn() {
		assertTrue(SchuldateiUtils.pruefeUeberlappung(eintrag("01.01.2000", "31.12.9999"), eintrag("", "31.12.9999")));
		assertTrue(SchuldateiUtils.pruefeUeberlappung(eintrag(null, "31.12.2005"), eintrag("01.01.2000", "31.12.9999")));
		assertFalse(SchuldateiUtils.pruefeUeberlappung(eintrag(null, "31.12.1999"), eintrag("01.01.2000", "31.12.9999")));
		assertFalse(SchuldateiUtils.pruefeUeberlappung(eintrag("", "31.12.1999"), eintrag("01.01.2000", "")));

		final SchuldateiEintrag ohneAb = eintrag(null, "31.12.1999");
		final SchuldateiEintrag mitAb = eintrag("01.01.2000", null);
		assertTrue(SchuldateiUtils._comparatorSchuldateieintragZeitraumDescending.compare(ohneAb, mitAb) > 0);
		assertTrue(SchuldateiUtils._comparatorSchuldateieintragZeitraumDescending.compare(mitAb, ohneAb) < 0);
		assertEquals(0, SchuldateiUtils._comparatorSchuldateieintragZeitraumDescending.compare(eintrag(null, "31.12.1999"), eintrag("", "31.12.1999")));
	}

	@Test
	@DisplayName("Katalogeinträge mit leerem oder fehlendem Beginn sind gültig, auch wenn der Wert mehrfach vorkommt")
	void testKatalogeintraegeMitOffenemBeginn() throws IOException {
		final SchuldateiKataloge kataloge = SchuldateiReader.readKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
		kataloge.katalog.addAll(List.of(
				katalogeintrag("Schulform", "ZZA", null, "31.07.2000"),
				katalogeintrag("Schulform", "ZZA", "01.08.2000", "31.07.2010"),
				katalogeintrag("Schulform", "ZZA", "01.08.2010", ""),
				katalogeintrag("Schulform", "ZZB", "", ""),
				katalogeintrag("Schulform", "ZZC", null, null)));

		final SchuldateiManager manager = assertDoesNotThrow(() -> new SchuldateiManager(new Schuldatei(), kataloge));

		assertTrue(manager.getValidationIssues().stream().noneMatch(i -> i.message.contains("Wert='ZZ")),
				"Offene Beginn-Werte sind keine Befunde: " + manager.getValidationIssues());
	}

	@Test
	@DisplayName("Ein fehlerhaftes Datum in einem Katalogeintrag ist ein Befund und verhindert nicht den Aufbau der übrigen Kataloge")
	void testFehlerhaftesDatumImKatalog() throws IOException {
		final SchuldateiKataloge kataloge = SchuldateiReader.readKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
		final int anzahl = kataloge.katalog.size();
		kataloge.katalog.add(katalogeintrag("Schulform", "ZZA", "kaputt-katalog", null));

		final SchuldateiManager manager = assertDoesNotThrow(() -> new SchuldateiManager(new Schuldatei(), kataloge));

		assertTrue(anzahl > 100);
		assertTrue(manager.getValidationIssues().stream().anyMatch(i -> i.message.contains("kaputt-katalog") && i.schulnummer.isEmpty() && "Katalog Schulform".equals(i.bereich)), "Befunde: " + manager.getValidationIssues());
		assertTrue(manager.katalogSchulformen.getEintraege().size() > 10);
	}

	@Test
	@DisplayName("Ein fehlerhaftes Datum an einer Adresse erzeugt nur Befunde bei dieser Organisationseinheit, nicht bei den Organisationseinheiten, die auf sie verweisen")
	void testFehlerhaftesDatumAnAdresseHatKeineFolgebefunde() throws IOException {
		final Schuldatei schuldatei = SchuldateiReader.readSchuldatei(SchuldateiResources.readKonten());
		final SchuldateiKataloge kataloge = SchuldateiReader.readKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
		final int vorher = new SchuldateiManager(schuldatei, kataloge).getValidationIssues().size();
		final SchuldateiOrganisationseinheit bezirksregierung = schuldatei.organisationseinheit.stream().filter(oe -> "2100".equals(oe.schulnummer)).findFirst().orElseThrow();
		bezirksregierung.adressen.getFirst().gueltigab = "kaputt";

		final SchuldateiManager manager = new SchuldateiManager(schuldatei, kataloge);
		final List<SchuldateiIssue> issues = manager.getValidationIssues();

		assertNotNull(manager.getOrganisationsheinheitManager("2100"), "Die Organisationseinheit behält ihren Manager");
		assertTrue(issues.stream().anyMatch(i -> "2100".equals(i.schulnummer)), "Der Fehler wird bei der Organisationseinheit gemeldet");
		assertTrue(issues.size() - vorher < 10, "Es gibt keine Folgebefunde bei den verweisenden Organisationseinheiten: " + (issues.size() - vorher));
	}

	private static SchuldateiKatalogeintrag katalogeintrag(final String katalog, final String wert, final String ab, final String bis) {
		final SchuldateiKatalogeintrag e = new SchuldateiKatalogeintrag();
		e.katalog = katalog;
		e.wert = wert;
		e.schluessel = "";
		e.gueltigab = ab;
		e.gueltigbis = bis;
		return e;
	}

}
