package de.svws_nrw.schulen.v1.webservice;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;

/**
 * Tests für die Prüfung der Kompatibilität der JSON-Dateien des Webservices zu den Datentypen des Moduls.
 */
@DisplayName("Teste die Prüfung der Kompatibilität der JSON-Dateien der Schuldatei.")
class TestSchuldateiJsonChecker {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	/** Die Quelle, welche bei den Tests in den Meldungen angegeben wird */
	private static final String QUELLE = "test://schuldatei";


	/**
	 * Liest die Konten aus den Ressourcen und reduziert sie auf die ersten Organisationseinheiten.
	 *
	 * @param anzahl   die Anzahl der Organisationseinheiten
	 *
	 * @return der Wurzelknoten mit den reduzierten Konten
	 *
	 * @throws IOException   falls die Ressource nicht gelesen werden kann
	 */
	private static ObjectNode kontenExcerpt(final int anzahl) throws IOException {
		final ObjectNode root = (ObjectNode) MAPPER.readTree(SchuldateiResources.readKonten());
		final ArrayNode liste = (ArrayNode) root.get("organisationseinheit");
		while (liste.size() > anzahl) {
			liste.remove(liste.size() - 1);
		}
		return root;
	}


	/**
	 * Liest die Kataloge aus den Ressourcen.
	 *
	 * @return der Wurzelknoten der Kataloge
	 *
	 * @throws IOException   falls die Ressource nicht gelesen werden kann
	 */
	private static ObjectNode kataloge() throws IOException {
		return (ObjectNode) MAPPER.readTree(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
	}


	/**
	 * Prüft, dass die Kompatibilitätsprüfung für die Kataloge mit dem übergebenen Wurzelknoten fehlschlägt.
	 *
	 * @param root   der Wurzelknoten
	 *
	 * @return die Exception
	 */
	private static SchuldateiFormatException expectFormatExceptionKataloge(final JsonNode root) {
		return assertThrows(SchuldateiFormatException.class, () -> SchuldateiJsonChecker.checkAndReadKataloge(root.toString(), QUELLE));
	}


	/**
	 * Prüft, dass die Kompatibilitätsprüfung für die Konten mit dem übergebenen Wurzelknoten fehlschlägt.
	 *
	 * @param root   der Wurzelknoten
	 *
	 * @return die Exception
	 */
	private static SchuldateiFormatException expectFormatExceptionKonten(final JsonNode root) {
		return assertThrows(SchuldateiFormatException.class, () -> SchuldateiJsonChecker.checkAndReadSchuldatei(root.toString(), QUELLE));
	}


	@Test
	@DisplayName("Prüfe, dass die eingecheckten Dateien im Live-Format kompatibel sind")
	void testCommittedLiveFormatIsCompatible() throws Exception {
		final Schuldatei schuldatei = SchuldateiJsonChecker.checkAndReadSchuldatei(SchuldateiResources.readKonten(), QUELLE);
		final SchuldateiKataloge kataloge = SchuldateiJsonChecker.checkAndReadKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge), QUELLE);
		assertTrue(schuldatei.organisationseinheit.size() > 8000);
		assertTrue(kataloge.katalog.size() > 300);
	}


	@Test
	@DisplayName("Prüfe, dass ein Auszug der Konten kompatibel ist")
	void testKontenExcerptIsCompatible() throws Exception {
		final Schuldatei schuldatei = SchuldateiJsonChecker.checkAndReadSchuldatei(kontenExcerpt(300).toString(), QUELLE);
		assertEquals(300, schuldatei.organisationseinheit.size());
	}


	@Test
	@DisplayName("Prüfe, dass Text, der kein JSON ist, als inkompatibel gemeldet wird und die Ursache enthält")
	void testNoJson() {
		final SchuldateiFormatException e = assertThrows(SchuldateiFormatException.class,
				() -> SchuldateiJsonChecker.checkAndReadKataloge("<html><body>Wartungsarbeiten</body></html>", QUELLE));
		assertNotNull(e.getCause(), "Die zugrundeliegende Exception fehlt.");
		assertEquals(QUELLE, e.getUrl());
		assertFalse(e.getProblems().isEmpty());
	}


	@Test
	@DisplayName("Prüfe, dass ein Format mit version und organisationseinheiten als inkompatibel gemeldet wird")
	void testOldFormat() throws IOException {
		final ObjectNode root = MAPPER.createObjectNode();
		root.putObject("version").put("version", "2.0");
		root.set("organisationseinheiten", kontenExcerpt(5).get("organisationseinheit"));
		final SchuldateiFormatException e = expectFormatExceptionKonten(root);
		assertTrue(e.getProblems().stream().anyMatch(p -> p.contains("organisationseinheit") && p.contains("fehlt")), "Fehlendes Feld nicht gemeldet: " + e.getProblems());
		assertTrue(e.getProblems().stream().noneMatch(p -> p.contains("unbekannt")), "Zusätzliche Felder dürfen nicht gemeldet werden: " + e.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass ein umbenanntes Feld als fehlendes Feld gemeldet wird")
	void testRenamedField() throws IOException {
		final ObjectNode root = kontenExcerpt(300);
		for (final JsonNode oe : root.get("organisationseinheit")) {
			final ObjectNode objekt = (ObjectNode) oe;
			objekt.set("oe_eigenschaften", objekt.remove("oeEigenschaften"));
		}
		final SchuldateiFormatException e = expectFormatExceptionKonten(root);
		assertTrue(e.getProblems().stream().anyMatch(p -> p.contains("oeEigenschaften") && p.contains("fehlt")), "Fehlendes Feld nicht gemeldet: " + e.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass ein falscher Strukturtyp (Liste statt Objekt) gemeldet wird")
	void testWrongStructureType() throws IOException {
		final ObjectNode root = kontenExcerpt(10);
		final ObjectNode erste = (ObjectNode) root.get("organisationseinheit").get(0);
		erste.set("grunddaten", MAPPER.createArrayNode().add(erste.get("grunddaten")));
		final SchuldateiFormatException e = expectFormatExceptionKonten(root);
		assertTrue(e.getProblems().stream().anyMatch(p -> p.contains("grunddaten") && p.contains("Objekt")), "Strukturfehler nicht gemeldet: " + e.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass null in einem Pflichtfeld gemeldet wird, da es sonst den Vorgabewert überschreibt und später zu einer NullPointerException führt")
	void testNullInRequiredField() throws IOException {
		final ObjectNode root = kataloge();
		((ObjectNode) root.get("katalog").get(0)).putNull("wert");
		final SchuldateiFormatException e = expectFormatExceptionKataloge(root);
		assertTrue(e.getProblems().stream().anyMatch(p -> p.contains("wert") && p.contains("null")), "null in einem Pflichtfeld nicht gemeldet: " + e.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass eine Liste und ein Objekt mit dem Wert null sowie ein Listenelement null gemeldet werden")
	void testNullListAndObject() throws IOException {
		final ObjectNode keineListe = MAPPER.createObjectNode();
		keineListe.putNull("organisationseinheit");
		final SchuldateiFormatException eListe = expectFormatExceptionKonten(keineListe);
		assertTrue(eListe.getProblems().stream().anyMatch(p -> p.contains("organisationseinheit") && p.contains("null")), "null statt Liste nicht gemeldet: " + eListe.getProblems());

		final ObjectNode keinObjekt = kontenExcerpt(10);
		((ObjectNode) keinObjekt.get("organisationseinheit").get(0)).putNull("grunddaten");
		final SchuldateiFormatException eObjekt = expectFormatExceptionKonten(keinObjekt);
		assertTrue(eObjekt.getProblems().stream().anyMatch(p -> p.contains("grunddaten") && p.contains("null")), "null statt Objekt nicht gemeldet: " + eObjekt.getProblems());

		final ObjectNode keinElement = kontenExcerpt(10);
		((ArrayNode) keinElement.get("organisationseinheit")).addNull();
		final SchuldateiFormatException eElement = expectFormatExceptionKonten(keinElement);
		assertTrue(eElement.getProblems().stream().anyMatch(p -> p.contains("organisationseinheit[]") && p.contains("null")), "null als Listenelement nicht gemeldet: " + eElement.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass null in einem optionalen Feld (z.B. dem Ende der Gültigkeit) erlaubt ist")
	void testNullInOptionalField() throws Exception {
		final ObjectNode root = kontenExcerpt(10);
		final ObjectNode adresse = (ObjectNode) root.get("organisationseinheit").get(0).get("adressen").get(0);
		adresse.putNull("gueltigbis");
		assertDoesNotThrow(() -> SchuldateiJsonChecker.checkAndReadSchuldatei(root.toString(), QUELLE));
	}


	@Test
	@DisplayName("Prüfe, dass ein nicht numerischer Wert in einem Zahlenfeld gemeldet wird")
	void testNonNumericValue() throws IOException {
		final ObjectNode root = kontenExcerpt(10);
		final ObjectNode adresse = (ObjectNode) root.get("organisationseinheit").get(0).get("adressen").get(0);
		adresse.put("liegenschaft", "keine Zahl");
		final SchuldateiFormatException e = expectFormatExceptionKonten(root);
		assertTrue(e.getProblems().stream().anyMatch(p -> p.contains("liegenschaft") && p.contains("Zahl")), "Typfehler nicht gemeldet: " + e.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass Zahlen als Text und Text als Zahl toleriert werden, wie sie der Webservice liefert")
	void testMixedNumbersAndText() throws Exception {
		final ObjectNode root = kontenExcerpt(10);
		final ObjectNode adresse = (ObjectNode) root.get("organisationseinheit").get(0).get("adressen").get(0);
		adresse.put("liegenschaft", String.valueOf(adresse.get("liegenschaft").asInt()));
		adresse.put("id", adresse.get("id").asInt());
		assertEquals(10, SchuldateiJsonChecker.checkAndReadSchuldatei(root.toString(), QUELLE).organisationseinheit.size());
	}


	@Test
	@DisplayName("Prüfe, dass eine leere Liste der Organisationseinheiten als inkompatibel gemeldet wird")
	void testEmptyKonten() throws IOException {
		final SchuldateiFormatException e = expectFormatExceptionKonten(kontenExcerpt(0));
		assertTrue(e.getProblems().stream().anyMatch(p -> p.contains("keine Datensätze")), "Leere Liste nicht gemeldet: " + e.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass zusätzliche Felder bei den Katalogen nicht stören")
	void testKatalogeAdditionalField() throws Exception {
		final ObjectNode root = kataloge();
		for (final JsonNode eintrag : root.get("katalog")) {
			((ObjectNode) eintrag).put("datentypwert", "String");
		}
		assertTrue(SchuldateiJsonChecker.checkAndReadKataloge(root.toString(), QUELLE).katalog.size() > 300);
	}


	@Test
	@DisplayName("Prüfe, dass zusätzliche Felder in den Konten, auch in verschachtelten Objekten und auf der Wurzel, nicht stören")
	void testKontenAdditionalFields() throws Exception {
		final ObjectNode root = kontenExcerpt(300);
		root.put("version", "3.0");
		for (final JsonNode oe : root.get("organisationseinheit")) {
			final ObjectNode objekt = (ObjectNode) oe;
			objekt.put("neuesFeld", "x");
			((ObjectNode) objekt.get("grunddaten")).put("neuesGrunddatenFeld", 1);
			for (final JsonNode adresse : objekt.get("adressen")) {
				((ObjectNode) adresse).putObject("neuesObjekt").put("a", "b");
			}
		}
		assertEquals(300, SchuldateiJsonChecker.checkAndReadSchuldatei(root.toString(), QUELLE).organisationseinheit.size());
	}


	@Test
	@DisplayName("Prüfe, dass bei den Katalogen ein fehlendes Feld gemeldet wird")
	void testKatalogeMissingField() throws IOException {
		final ObjectNode root = kataloge();
		for (final JsonNode eintrag : root.get("katalog")) {
			((ObjectNode) eintrag).remove("bezeichnung");
		}
		final SchuldateiFormatException e = expectFormatExceptionKataloge(root);
		assertTrue(e.getProblems().stream().anyMatch(p -> p.contains("bezeichnung") && p.contains("fehlt")), "Fehlendes Feld nicht gemeldet: " + e.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass gleiche Probleme nur einmal mit Anzahl gemeldet werden")
	void testSameProblemsAreMerged() throws IOException {
		final ObjectNode root = kataloge();
		for (final JsonNode eintrag : root.get("katalog")) {
			((ObjectNode) eintrag).putObject("wert").put("a", "b");
		}
		final SchuldateiFormatException e = expectFormatExceptionKataloge(root);
		assertEquals(1, e.getProblems().stream().filter(p -> p.contains("wert")).count(), "Das Problem wird mehrfach gemeldet: " + e.getProblems());
		assertTrue(e.getProblems().stream().anyMatch(p -> p.contains("-mal")), "Die Anzahl fehlt: " + e.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass in den eingecheckten Dateien keine zusätzlichen Felder gefunden werden")
	void testNoAdditionalFieldsInCommittedState() throws Exception {
		assertTrue(SchuldateiJsonChecker.findAdditionalFieldsSchuldatei(SchuldateiResources.readKonten(), QUELLE).isEmpty());
		assertTrue(SchuldateiJsonChecker.findAdditionalFieldsKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge), QUELLE).isEmpty());
	}


	@Test
	@DisplayName("Prüfe, dass zusätzliche Felder in den Konten mit Pfad, Datentyp und Anzahl gefunden werden")
	void testFindAdditionalFieldsKonten() throws Exception {
		final ObjectNode root = kontenExcerpt(50);
		root.put("version", "3.0");
		for (final JsonNode oe : root.get("organisationseinheit")) {
			((ObjectNode) oe).put("neuesFeld", "x");
			((ObjectNode) ((ObjectNode) oe).get("grunddaten")).put("neuesGrunddatenFeld", 1);
		}
		final List<String> fields = SchuldateiJsonChecker.findAdditionalFieldsSchuldatei(root.toString(), QUELLE);
		assertEquals(3, fields.size(), "Gefunden: " + fields);
		assertTrue(fields.stream().anyMatch(p -> p.contains("'version'") && p.contains("Schuldatei")), "version fehlt: " + fields);
		assertTrue(fields.stream().anyMatch(p -> p.contains("'neuesFeld'") && p.contains("SchuldateiOrganisationseinheit") && p.contains("50-mal")), "neuesFeld fehlt: " + fields);
		assertTrue(fields.stream().anyMatch(p -> p.contains("'neuesGrunddatenFeld'") && p.contains("grunddaten")), "neuesGrunddatenFeld fehlt: " + fields);
	}


	@Test
	@DisplayName("Prüfe, dass zusätzliche Felder in den Katalogen gefunden werden")
	void testFindAdditionalFieldsKataloge() throws Exception {
		final ObjectNode root = kataloge();
		((ObjectNode) root.get("katalog").get(0)).put("datentypwert", "String");
		final List<String> fields = SchuldateiJsonChecker.findAdditionalFieldsKataloge(root.toString(), QUELLE);
		assertEquals(1, fields.size(), "Gefunden: " + fields);
		assertTrue(fields.get(0).contains("'datentypwert'"));
	}


	@Test
	@DisplayName("Prüfe, dass bei der Suche nach zusätzlichen Feldern Text, der kein JSON ist, als inkompatibel gemeldet wird")
	void testFindAdditionalFieldsNoJson() {
		assertThrows(SchuldateiFormatException.class, () -> SchuldateiJsonChecker.findAdditionalFieldsKataloge("<html></html>", QUELLE));
	}

}
