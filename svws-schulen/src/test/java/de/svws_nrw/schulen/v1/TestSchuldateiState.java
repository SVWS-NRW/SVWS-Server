package de.svws_nrw.schulen.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.data.SchuldateiState;

/**
 * Tests für die Beschreibung des Datenstands der mitgelieferten Schuldatei (Abrufzeitpunkt und Hashwerte).
 * Der Datenstand wird später verwendet, um zu entscheiden, ob ein in der Datenbank gespeicherter
 * Abruf aktueller ist als die mit dem Release ausgelieferten Dateien.
 */
@DisplayName("Teste den Datenstand der mitgelieferten Schuldatei.")
class TestSchuldateiState {

	@Test
	@DisplayName("Der Datenstand in den Ressourcen ist lesbar und enthält einen gültigen Abrufzeitpunkt")
	void testStateReadable() throws IOException {
		final SchuldateiState state = SchuldateiReader.getLocalState();
		assertNotNull(state);
		final Instant timestamp = SchuldateiTimestamp.parse(state.timestamp);
		assertTrue(timestamp.isBefore(Instant.now()), "Der Abrufzeitpunkt liegt in der Zukunft: " + state.timestamp);
		assertFalse(state.hashSchuldatei.isBlank());
		assertFalse(state.hashSchuldateiKataloge.isBlank());
	}


	@Test
	@DisplayName("Der Hashwert der Kataloge im Datenstand passt zur mitgelieferten JSON-Datei")
	void testHashesMatchResources() throws IOException {
		// Die Schuldatei wird nur in einzelnen Dateien je Organisationseinheit ausgeliefert, daher gibt es für ihren Hashwert (er gilt für den
		// Originaltext des Webservices) keine Datei zum Vergleich.
		final SchuldateiState state = SchuldateiReader.getLocalState();
		assertNotNull(state);
		assertEquals(SchuldateiHash.sha256(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge)), state.hashSchuldateiKataloge,
				"Die SchuldateiKataloge.json wurde geändert, ohne SchuldateiState.json (Abrufzeitpunkt und Hash) anzupassen.");
	}


	@Test
	@DisplayName("Der Hash ist ein SHA-256 in Hex-Schreibweise und berücksichtigt den gesamten Text")
	void testHash() {
		assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", SchuldateiHash.sha256(""));
		assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", SchuldateiHash.sha256("abc"));
		assertEquals("ca978112ca1bbdcafac231b39a23dc4da786eff8147c4e72b9807785afee48bb", SchuldateiHash.sha256("a"));
	}


	@Test
	@DisplayName("Ein Datenstand wird aus JSON gelesen, unbekannte Felder stören nicht")
	void testReadState() throws IOException {
		final SchuldateiState state = SchuldateiReader.readState(
				"{\"timestamp\":\"2026-11-26 19:36:29.000\",\"hashSchuldatei\":\"a\",\"hashSchuldateiKataloge\":\"b\",\"zusatz\":1}");
		assertEquals("2026-11-26 19:36:29.000", state.timestamp);
		assertEquals("a", state.hashSchuldatei);
		assertEquals("b", state.hashSchuldateiKataloge);
	}


	@Test
	@DisplayName("Ohne JSON-Text wird eine IOException geworfen")
	void testReadStateNull() {
		assertThrows(IOException.class, () -> SchuldateiReader.readState(null));
	}

	@Test
	@DisplayName("Der Zeitstempel hat das Format der Zeitstempel des SVWS-Servers (UTC, yyyy-MM-dd HH:mm:ss.SSS)")
	void testTimestampFormat() {
		final Instant instant = Instant.parse("2026-11-26T19:36:29.123Z");
		assertEquals("2026-11-26 19:36:29.123", SchuldateiTimestamp.format(instant));
		assertEquals("2026-11-26 19:36:29.000", SchuldateiTimestamp.format(Instant.parse("2026-11-26T19:36:29Z")));
		assertEquals(instant, SchuldateiTimestamp.parse("2026-11-26 19:36:29.123"));
	}


	@Test
	@DisplayName("Beim Einlesen werden wie bei den Zeitstempeln des Notenmoduls auch der Trenner T und beliebige Nachkommastellen akzeptiert")
	void testTimestampParseTolerant() {
		assertEquals(Instant.parse("2026-11-26T19:36:29Z"), SchuldateiTimestamp.parse("2026-11-26T19:36:29"));
		assertEquals(Instant.parse("2026-11-26T19:36:29.5Z"), SchuldateiTimestamp.parse("2026-11-26 19:36:29.5"));
		assertThrows(IllegalArgumentException.class, () -> SchuldateiTimestamp.parse("gestern"));
	}


	@Test
	@DisplayName("Die formatierten Zeitstempel lassen sich als Text in zeitlicher Reihenfolge vergleichen")
	void testTimestampOrder() {
		final String earlier = SchuldateiTimestamp.format(Instant.parse("2026-11-26T19:36:29Z"));
		final String later = SchuldateiTimestamp.format(Instant.parse("2026-11-26T19:36:29.001Z"));
		assertTrue(earlier.compareTo(later) < 0);
	}

}
