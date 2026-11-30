package de.svws_nrw.schulen.v1.webservice;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.generator.SchuldateiConsistencyChecker;

/**
 * Prüft gegen den echten Webservice des Landes NRW, ob dessen aktuelles Datenformat zu den Datentypen des Moduls passt.
 * Der Test benötigt eine Internetverbindung und gehört nicht zu den normalen Unit-Tests: Er ist mit dem Tag
 * "live" markiert, wird vom Gradle-Task test ausgeschlossen und läuft nur mit dem Gradle-Task testLive
 * (./gradlew :svws-schulen:testLive).
 *
 * <p>Die abgerufenen Dateien werden streng geprüft. Der Test schlägt fehl, wenn</p>
 * <ul>
 *   <li>der Webservice nicht erreichbar ist oder die Daten nicht zu den Datentypen passen (z.B. fehlende oder umbenannte Felder),</li>
 *   <li>die Daten zusätzliche Felder enthalten. Dann wurde das Datenformat erweitert und die neuen Felder sollten in die
 *       Datentypen des Moduls aufgenommen werden,</li>
 *   <li>sich aus den Daten kein Manager der Schuldatei aufbauen lässt, z.B. weil ein benötigter Katalog fehlt,</li>
 *   <li>die Daten offensichtlich unplausibel sind (zu wenige Datensätze, doppelte Schulnummern).</li>
 * </ul>
 * <p>Inhaltliche Befunde bei der Validierung (z.B. eine Liegenschaft ohne Adresse) sind Datenfehler des Webservices und
 * führen nur zu einer Warnung in der Ausgabe.</p>
 */
@Tag("live")
@DisplayName("Teste den Abruf der Schuldatei vom echten Webservice (nur mit dem Gradle-Task testLive).")
class TestSchuldateiWebserviceLive {

	@Test
	@DisplayName("Prüfe, dass der Webservice erreichbar ist und seine Daten streng zu den Datentypen des Moduls passen")
	void testLiveFetch() throws SchuldateiWebserviceException {
		// Der Abruf wirft eine Exception bei Verbindungsfehlern und bei nicht kompatiblen Daten (fehlende Felder, falsche Struktur, ...)
		final SchuldateiFetchResult fetchResult = new SchuldateiWebservice().fetchSchuldatei();
		final List<String> deviations = SchuldateiConsistencyChecker.check(fetchResult, System.out);
		// Hinweis auf den Datenstand: Bei neuen Daten kann der Inhalt als Ressourcen übernommen werden (zusammen mit SchuldateiState.json)
		try {
			final boolean upToDate = SchuldateiReader.getLocalState().hashSchuldatei.equals(fetchResult.state().hashSchuldatei)
					&& SchuldateiReader.getLocalState().hashSchuldateiKataloge.equals(fetchResult.state().hashSchuldateiKataloge);
			System.out.println(upToDate ? "Die mitgelieferten Ressourcen entsprechen dem abgerufenen Stand."
					: "HINWEIS: Der abgerufene Stand weicht von den mitgelieferten Ressourcen ab. Datenstand für SchuldateiState.json: "
							+ SchuldateiReader.createObjectMapper().writeValueAsString(fetchResult.state()));
		} catch (final IOException e) {
			deviations.add("Der Datenstand der mitgelieferten Ressourcen kann nicht gelesen werden: " + e);
		}
		if (!deviations.isEmpty()) {
			fail("Die Daten des Webservices weichen von den Erwartungen ab:\n- " + String.join("\n- ", deviations));
		}
	}

}
