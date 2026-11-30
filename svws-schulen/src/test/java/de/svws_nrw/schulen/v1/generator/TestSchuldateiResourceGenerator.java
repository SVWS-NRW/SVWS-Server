package de.svws_nrw.schulen.v1.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests für das Erzeugen der Ressourcen je Organisationseinheit und des Verweis-Index aus der JSON-Datei der Schuldatei.
 */
@DisplayName("Teste das Erzeugen der Ressourcen je Organisationseinheit der Schuldatei.")
class TestSchuldateiResourceGenerator {

	private static final String JSON = """
			{ "organisationseinheit": [
				{ "schulnummer": "100001", "oeart": "1", "amtsbez1": "Grundschule Müller",
					"grunddaten": { "schultraegernummer": "10100", "untereschulaufsicht": "3049", "obereschulaufsicht": "2501" } },
				{ "schulnummer": "2501", "oeart": "3", "amtsbez1": "Bezirksregierung" },
				{ "schulnummer": "100001", "oeart": "1", "amtsbez1": "Doppelter Eintrag" }
			] }""";

	/** Das temporäre Verzeichnis für die erzeugten Dateien */
	@TempDir
	Path dir;

	@Test
	@DisplayName("Je Organisationseinheit entsteht eine Datei mit dem kompakten JSON-Text, bei doppelten Schulnummern gilt der erste Eintrag")
	void testEntries() throws IOException {
		final int count = SchuldateiResourceGenerator.generate(JSON, dir);

		assertEquals(2, count);
		assertEquals("{\"schulnummer\":\"100001\",\"oeart\":\"1\",\"amtsbez1\":\"Grundschule Müller\","
				+ "\"grunddaten\":{\"schultraegernummer\":\"10100\",\"untereschulaufsicht\":\"3049\",\"obereschulaufsicht\":\"2501\"}}",
				Files.readString(dir.resolve("oe/100001.json"), StandardCharsets.UTF_8));
		assertEquals("{\"schulnummer\":\"2501\",\"oeart\":\"3\",\"amtsbez1\":\"Bezirksregierung\"}", Files.readString(dir.resolve("oe/2501.json"), StandardCharsets.UTF_8));
		try (var files = Files.list(dir.resolve("oe"))) {
			assertEquals(2, files.count());
		}
	}

	@Test
	@DisplayName("Der Verweis-Index enthält je Organisationseinheit Schulnummer, Art, untere und obere Schulaufsicht und Träger, fehlende Angaben sind leer")
	void testVerweise() throws IOException {
		SchuldateiResourceGenerator.generate(JSON, dir);

		final List<String> lines = Files.readAllLines(dir.resolve("verweise.csv"), StandardCharsets.UTF_8);
		assertEquals("schulnummer;art;untereschulaufsicht;obereschulaufsicht;schultraeger", lines.get(0));
		assertEquals("100001;1;3049;2501;10100", lines.get(1));
		assertEquals("2501;3;;;", lines.get(2));
		assertEquals(3, lines.size());
	}

	@Test
	@DisplayName("Eine nicht numerische Art wird als 0 abgelegt")
	void testInvalidArt() throws IOException {
		SchuldateiResourceGenerator.generate("{\"organisationseinheit\":[{\"schulnummer\":\"1\",\"oeart\":\"x\"}]}", dir);

		assertTrue(Files.readAllLines(dir.resolve("verweise.csv")).contains("1;0;;;"));
	}

	@Test
	@DisplayName("Eine Schulnummer, die kein Dateiname sein darf oder fehlt, führt zu einer IOException und es wird keine Datei außerhalb des Zielverzeichnisses geschrieben")
	void testInvalidSchulnummer() {
		assertThrows(IOException.class, () -> SchuldateiResourceGenerator.generate("{\"organisationseinheit\":[{\"schulnummer\":\"7\",\"oeart\":\"1\"},{\"schulnummer\":\"../x\",\"oeart\":\"1\"}]}", dir));
		assertThrows(IOException.class, () -> SchuldateiResourceGenerator.generate("{\"organisationseinheit\":[{\"schulnummer\":\"1234567\",\"oeart\":\"1\"}]}", dir));
		assertThrows(IOException.class, () -> SchuldateiResourceGenerator.generate("{\"organisationseinheit\":[{\"oeart\":\"1\"}]}", dir));
		assertFalse(Files.exists(dir.resolve("oe/../x.json")));
		assertFalse(Files.exists(dir.resolve("x.json")));
	}

	@Test
	@DisplayName("Ein ungültiger JSON-Text oder eine fehlende Liste führt zu einer IOException")
	void testInvalidJson() {
		assertThrows(IOException.class, () -> SchuldateiResourceGenerator.generate("{ kein json", dir));
		assertThrows(IOException.class, () -> SchuldateiResourceGenerator.generate("{\"andere\":[]}", dir));
	}

}
