package de.svws_nrw.schulen.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import de.svws_nrw.schulen.v1.data.SchuldateiKatalogeintrag;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheitSchulform;

/**
 * Fehlertolerante Tests für das Einlesen der JSON-Dateien der Schuldatei (Live-Format des
 * Webservices). Es wird nicht beim ersten Fehler abgebrochen, sondern jeder Datensatz
 * einzeln gelesen. Gefundene Probleme werden gesammelt und ausgegeben.
 */
@DisplayName("Teste das fehlertolerante Einlesen der JSON-Dateien der Schuldatei.")
class TestSchuldateiReading {

	/** Die Wurzelelement-Namen im Live-Format */
	private static final String ROOT_KONTEN = "organisationseinheit";

	/** Die Namen der Felder einer Organisationseinheit, die im Live-Format erwartet werden */
	private static final Set<String> FELDER_OE = Set.of("schulnummer", "bundeslandkennung", "xscid", "oeart", "amtsbez1", "amtsbez2", "amtsbez3",
			"errichtung", "aufloesung", "grunddaten", "adressen", "merkmal", "erreichbarkeiten", "gliederung", "oeEigenschaften");


	private static JsonNode readTree(final String filename) throws Exception {
		final String json = ResourceUtils.text(filename);
		assertNotNull(json, "Die Ressource " + filename + " konnte nicht gelesen werden.");
		return new ObjectMapper().readTree(json);
	}


	@Test
	@DisplayName("Prüfe, dass die Kataloge im Live-Format eingelesen werden können")
	void testReadKataloge() throws Exception {
		final SchuldateiKataloge kataloge = SchuldateiReader.readKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
		assertFalse(kataloge.katalog.isEmpty(), "Es wurden keine Katalogeinträge eingelesen.");
		final List<String> problems = new ArrayList<>();
		final Set<String> namen = new HashSet<>();
		for (final SchuldateiKatalogeintrag e : kataloge.katalog) {
			if (e.katalog.isBlank()) {
				problems.add("Katalogeintrag ohne Katalogname: " + e.wert + " / " + e.bezeichnung);
			}
			namen.add(e.katalog);
		}
		System.out.println("Kataloge: " + namen.size() + " Kataloge mit " + kataloge.katalog.size() + " Einträgen, Probleme: " + problems.size());
		problems.forEach(System.out::println);
		assertTrue(problems.isEmpty(), "Probleme beim Einlesen der Kataloge: " + problems);
		assertTrue(namen.contains("Schulform"), "Der Katalog 'Schulform' fehlt.");
	}


	@Test
	@DisplayName("Prüfe, dass die Schuldatei im Live-Format eingelesen werden kann")
	void testReadSchuldatei() throws Exception {
		final Schuldatei schuldatei = SchuldateiReader.readSchuldatei(SchuldateiResources.readKonten());
		assertTrue(schuldatei.organisationseinheit.size() > 8000, "Zu wenige Organisationseinheiten: " + schuldatei.organisationseinheit.size());
		final SchuldateiOrganisationseinheit msb = schuldatei.organisationseinheit.stream().filter(o -> "1016".equals(o.schulnummer)).findFirst().orElse(null);
		assertNotNull(msb, "Die Organisationseinheit 1016 fehlt.");
		assertEquals("NRW", msb.bundeslandkennung);
		assertEquals("Ministerium", msb.amtsbez1);
		assertNotNull(msb.grunddaten, "Die Grunddaten fehlen.");
		assertEquals("1016", msb.grunddaten.schulnummer);
		final List<SchuldateiOrganisationseinheitSchulform> schulformen = msb.grunddaten.schulform;
		assertFalse(schulformen.isEmpty(), "Die Schulformen müssen in den Grunddaten stehen.");
	}


	@Test
	@DisplayName("Prüfe Datensatz für Datensatz, dass jede Organisationseinheit einzeln lesbar ist (fehlertolerant)")
	void testReadOrganisationseinheitenIndividually() throws Exception {
		final JsonNode root = new ObjectMapper().readTree(SchuldateiResources.readKonten());
		final JsonNode liste = root.get(ROOT_KONTEN);
		assertNotNull(liste, "Das Wurzelelement '" + ROOT_KONTEN + "' fehlt.");
		assertTrue(liste.isArray());
		final ObjectMapper mapper = SchuldateiReader.createObjectMapper();
		final List<String> fehler = new ArrayList<>();
		final TreeMap<String, Integer> unbekannteFelder = new TreeMap<>();
		final Set<String> schulnummern = new HashSet<>();
		final List<String> doppelte = new ArrayList<>();
		for (final JsonNode node : liste) {
			final String schulnummer = node.path("schulnummer").asText("?");
			if (!schulnummern.add(schulnummer)) {
				doppelte.add(schulnummer);
			}
			node.fieldNames().forEachRemaining(name -> {
				if (!FELDER_OE.contains(name)) {
					unbekannteFelder.merge(name, 1, Integer::sum);
				}
			});
			try {
				mapper.treeToValue(node, SchuldateiOrganisationseinheit.class);
			} catch (final Exception e) {
				fehler.add(schulnummer + ": " + e.getMessage());
			}
		}
		System.out.println("Organisationseinheiten: " + liste.size() + ", Lesefehler: " + fehler.size() + ", doppelte Schulnummern: " + doppelte.size()
				+ ", unbekannte Felder: " + unbekannteFelder);
		fehler.stream().limit(20).forEach(System.out::println);
		assertTrue(fehler.isEmpty(), fehler.size() + " Organisationseinheiten konnten nicht gelesen werden, z. B.: " + fehler.stream().limit(5).toList());
		assertTrue(doppelte.isEmpty(), "Doppelte Schulnummern: " + doppelte);
	}

}
