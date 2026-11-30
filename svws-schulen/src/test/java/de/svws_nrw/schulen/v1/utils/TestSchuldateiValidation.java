package de.svws_nrw.schulen.v1.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiIssue;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;

/**
 * Fehlertolerante Tests für die Validierung der Schuldatei. Jede Organisationseinheit wird
 * einzeln validiert, ohne beim ersten Fehler abzubrechen. Die Befunde werden nach Art
 * gruppiert ausgegeben, damit sich erkennen lässt, welche Prüfungen zu streng sind und
 * welche Befunde echte Datenfehler sind.
 */
@DisplayName("Teste die Validierung der Schuldatei fehlertolerant.")
class TestSchuldateiValidation {

	/**
	 * Normalisiert eine Fehlermeldung, indem Zahlen und Werte in Anführungszeichen durch Platzhalter ersetzt werden,
	 * damit gleichartige Befunde gruppiert werden können.
	 *
	 * @param message   die Fehlermeldung
	 *
	 * @return die normalisierte Meldung
	 */
	private static String normalize(final String message) {
		return message.replaceAll("'[^']*'", "'…'").replaceAll("\\d+", "#");
	}


	@Test
	@DisplayName("Sammle alle Validierungsbefunde der vollständigen Schuldatei und gib sie gruppiert aus")
	void testIssuesOfCompleteSchuldatei() throws IOException {
		final Schuldatei schuldatei = SchuldateiReader.readSchuldatei(SchuldateiResources.readKonten());
		final SchuldateiKataloge kataloge = SchuldateiReader.readKataloge(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
		final SchuldateiManager manager = new SchuldateiManager(schuldatei, kataloge);
		assertEquals(schuldatei.organisationseinheit.size(), manager.getList().size());

		final List<SchuldateiIssue> alleBefunde = manager.getValidationIssues();
		final Map<String, List<String>> issues = new TreeMap<>();
		for (final SchuldateiIssue issue : alleBefunde) {
			issues.computeIfAbsent(issue.bereich + ": " + normalize(issue.message), k -> new ArrayList<>()).add("[" + issue.schulnummer + "] " + issue.message);
		}
		System.out.println("Organisationseinheiten: " + schuldatei.organisationseinheit.size() + ", Befunde: " + alleBefunde.size());

		// Jeder Befund ist vollständig beschrieben
		assertTrue(alleBefunde.stream().allMatch(i -> (i.bereich != null) && !i.bereich.isBlank() && (i.message != null) && !i.message.isBlank()),
				"Es gibt Befunde ohne Bereich oder Meldung.");
		// Die mitgelieferten Kataloge sind in sich schlüssig, Befunde der Kataloge würden die Prüfung der Schuldatei im Client unbrauchbar machen
		assertTrue(alleBefunde.stream().noneMatch(i -> i.bereich.startsWith("Katalog")), "Befunde bei den Katalogen: "
				+ alleBefunde.stream().filter(i -> i.bereich.startsWith("Katalog")).map(i -> i.bereich + ": " + i.message).toList());
		// Es gibt keine doppelten Schulnummern, und die Daten sind nicht flächendeckend auffällig (aktuell nur wenige Befunde, die Grenze von 2 % lässt Raum für ein Update der Daten)
		assertTrue(alleBefunde.stream().noneMatch(i -> i.message.contains("doppelten Eintrag")), "Es gibt doppelte Schulnummern.");
		assertTrue(alleBefunde.size() < schuldatei.organisationseinheit.size() / 50,
				"Es gibt auffällig viele Befunde (" + alleBefunde.size() + " bei " + schuldatei.organisationseinheit.size() + " Organisationseinheiten), die Prüfung ist vermutlich fehlerhaft.");
		issues.entrySet().stream()
				.sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
				.forEach(e -> System.out.println(String.format("%5d x %s%n          Beispiel: %s", e.getValue().size(), e.getKey(), e.getValue().get(0))));
	}

}
