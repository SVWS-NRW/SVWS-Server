package de.svws_nrw.schulen.v1.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.SchuldateiHash;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;
import de.svws_nrw.schulen.v1.data.SchuldateiState;
import de.svws_nrw.schulen.v1.generator.SchuldateiResourceUpdater.Result;
import de.svws_nrw.schulen.v1.webservice.SchuldateiConnectionException;
import de.svws_nrw.schulen.v1.webservice.SchuldateiFormatException;
import de.svws_nrw.schulen.v1.webservice.SchuldateiWebservice;

/**
 * Tests für das Aktualisieren der mitgelieferten Dateien der Schuldatei mit den Daten des Webservices. Der Webservice wird durch einen lokalen
 * HTTP-Server ersetzt.
 */
@DisplayName("Teste das Aktualisieren der mitgelieferten Dateien der Schuldatei.")
class TestSchuldateiResourceUpdater {

	/** Der Name des Verzeichnisses mit den Dateien der Organisationseinheiten */
	private static final String DIR_OE = "oe";

	/** Der Name der Datei mit dem Verweis-Index */
	private static final String FILE_VERWEISE = "verweise.csv";

	/** Der Name der Datei mit den Katalogen */
	private static final String FILE_KATALOGE = "SchuldateiKataloge.json";

	/** Der Name der Datei mit dem Datenstand */
	private static final String FILE_STATE = "SchuldateiState.json";

	/** Die Anzahl der Organisationseinheiten im verkleinerten Testdatensatz (knapp über der Mindestanzahl des Consistency-Checkers) */
	private static final int ANZAHL_OE_KLEIN = SchuldateiConsistencyChecker.MIN_ORGANISATIONSEINHEITEN + 50;

	/** Der verkleinerte Testdatensatz der Konten, einmal für alle Tests geladen */
	private static String konten;

	/** Die Kataloge, einmal für alle Tests geladen */
	private static String katalog;

	/** Das temporäre Verzeichnis mit den zu aktualisierenden Dateien */
	@TempDir
	Path dir;

	/** Das temporäre Arbeitsverzeichnis, in dem der Updater die neuen Dateien vorbereitet und die vorhandenen Dateien sichert */
	@TempDir
	Path work;

	/** Der lokale HTTP-Server als Ersatz für den Webservice */
	private HttpServer server;

	/** Die Ausgabe der Meldungen des Updaters */
	private final java.io.ByteArrayOutputStream log = new java.io.ByteArrayOutputStream();

	/**
	 * Lädt die Testdaten einmal: Die Konten werden auf die ersten Organisationseinheiten des Verweis-Index beschränkt, da die Tests das
	 * Ersetzen und die Fehlerbehandlung prüfen und nicht die Datenmenge.
	 *
	 * @throws IOException   falls die Ressourcen nicht gelesen werden können
	 */
	@BeforeAll
	static void loadTestData() throws IOException {
		final var kleinerAusschnitt = SchuldateiResources.readVerweise().stream()
				.limit(ANZAHL_OE_KLEIN)
				.map(v -> SchuldateiResources.readOrganisationseinheit(v.schulnummer()))
				.collect(Collectors.joining(","));
		konten = "{\"organisationseinheit\":[" + kleinerAusschnitt + "]}";
		katalog = ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge);
	}

	@AfterEach
	void stopServer() {
		if (server != null) {
			server.stop(0);
		}
	}

	private static HttpHandler serves(final String text) {
		return (final HttpExchange exchange) -> {
			final byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, bytes.length);
			try (OutputStream os = exchange.getResponseBody()) {
				os.write(bytes);
			}
		};
	}

	private SchuldateiWebservice startServer(final String kontenJson, final String katalogJson) throws IOException {
		server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		server.createContext("/konten", serves(kontenJson));
		server.createContext("/katalog", serves(katalogJson));
		server.start();
		final String basis = "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort();
		return new SchuldateiWebservice(URI.create(basis + "/konten"), URI.create(basis + "/katalog"), Duration.ofSeconds(5), Duration.ofSeconds(60));
	}

	private Result update(final SchuldateiWebservice webservice) throws IOException {
		return SchuldateiResourceUpdater.update(webservice, dir, work, new PrintStream(log, true, StandardCharsets.UTF_8));
	}

	private Result update(final SchuldateiWebservice webservice, final SchuldateiResourceUpdater.Mover mover) throws IOException {
		return SchuldateiResourceUpdater.update(webservice, dir, work, new PrintStream(log, true, StandardCharsets.UTF_8), mover);
	}

	/**
	 * Ersetzt die Dateien direkt durch die vorbereiteten Dateien, ohne die Schuldatei abzurufen, zu prüfen und zu generieren.
	 *
	 * @param dirNew   das Verzeichnis mit den vorbereiteten Dateien
	 * @param mover    das Verschieben von Dateien
	 *
	 * @throws IOException   falls die Dateien nicht ersetzt werden können
	 */
	private void replace(final Path dirNew, final SchuldateiResourceUpdater.Mover mover) throws IOException {
		SchuldateiResourceUpdater.replace(dir, dirNew, work.resolve(SchuldateiResourceUpdater.DIR_OLD), mover);
	}

	/**
	 * Legt neue Dateien in einem eigenen Verzeichnis im Arbeitsverzeichnis ab, als wären sie aus der abgerufenen Schuldatei vorbereitet.
	 *
	 * @param name   der Name des Verzeichnisses im Arbeitsverzeichnis
	 *
	 * @return das Verzeichnis mit den neuen Dateien
	 *
	 * @throws IOException   falls die Dateien nicht geschrieben werden können
	 */
	private Path writeNewFiles(final String name) throws IOException {
		final var dirNew = work.resolve(name);
		Files.createDirectories(dirNew.resolve(DIR_OE));
		Files.writeString(dirNew.resolve(DIR_OE).resolve("2.json"), "neu oe", StandardCharsets.UTF_8);
		Files.writeString(dirNew.resolve(FILE_VERWEISE), "neu verweise", StandardCharsets.UTF_8);
		Files.writeString(dirNew.resolve(FILE_KATALOGE), "neu kataloge", StandardCharsets.UTF_8);
		Files.writeString(dirNew.resolve(FILE_STATE), "{\"hashSchuldatei\":\"neu\"}", StandardCharsets.UTF_8);
		return dirNew;
	}

	/** Prüft, dass im Arbeitsverzeichnis keine Dateien zurückbleiben */
	private void assertWorkEmpty() throws IOException {
		try (var files = Files.walk(work)) {
			assertEquals(0, files.filter(Files::isRegularFile).count(), "Im Arbeitsverzeichnis dürfen keine Dateien zurückbleiben.");
		}
	}

	/** Legt veraltete Dateien im Verzeichnis ab */
	private void writeOldFiles() throws IOException {
		Files.createDirectories(dir.resolve(DIR_OE));
		Files.writeString(dir.resolve(DIR_OE).resolve("1.json"), "alt oe", StandardCharsets.UTF_8);
		Files.writeString(dir.resolve(FILE_VERWEISE), "alt verweise", StandardCharsets.UTF_8);
		Files.writeString(dir.resolve(FILE_KATALOGE), "alt kataloge", StandardCharsets.UTF_8);
		Files.writeString(dir.resolve(FILE_STATE), "{\"timestamp\":\"2020-01-01 00:00:00.000\",\"hashSchuldatei\":\"alt\",\"hashSchuldateiKataloge\":\"alt\"}", StandardCharsets.UTF_8);
	}

	private void assertOldFiles() throws IOException {
		assertOldFilesInDir();
		assertWorkEmpty();
	}

	/** Prüft, dass im Verzeichnis wieder genau die veralteten Dateien liegen. Das Arbeitsverzeichnis wird dabei nicht geprüft. */
	private void assertOldFilesInDir() throws IOException {
		assertEquals("alt oe", Files.readString(dir.resolve(DIR_OE).resolve("1.json"), StandardCharsets.UTF_8));
		assertEquals("alt verweise", Files.readString(dir.resolve(FILE_VERWEISE), StandardCharsets.UTF_8));
		assertEquals("alt kataloge", Files.readString(dir.resolve(FILE_KATALOGE), StandardCharsets.UTF_8));
		assertTrue(Files.readString(dir.resolve(FILE_STATE), StandardCharsets.UTF_8).contains("\"hashSchuldatei\":\"alt\""));
		assertEquals(Set.of(DIR_OE, FILE_VERWEISE, FILE_KATALOGE, FILE_STATE), fileNames(), "Es dürfen keine temporären Dateien zurückbleiben.");
		try (var files = Files.list(dir.resolve(DIR_OE))) {
			assertEquals(1, files.count());
		}
	}

	private Set<String> fileNames() throws IOException {
		try (var files = Files.list(dir)) {
			return files.map(f -> f.getFileName().toString()).collect(Collectors.toSet());
		}
	}

	@Test
	@DisplayName("Korrekte Daten ersetzen alle Dateien: Kataloge unverändert, je Organisationseinheit eine Datei mit Verweis-Index und der Datenstand mit Abrufzeitpunkt und Hashwerten")
	void testUpdate() throws IOException {
		final int anzahl = ANZAHL_OE_KLEIN;
		writeOldFiles();

		assertEquals(Result.UPDATED, update(startServer(konten, katalog)));

		assertEquals(katalog, Files.readString(dir.resolve(FILE_KATALOGE), StandardCharsets.UTF_8));
		final SchuldateiState state = SchuldateiReader.readState(Files.readString(dir.resolve(FILE_STATE), StandardCharsets.UTF_8));
		assertEquals(SchuldateiHash.sha256(konten), state.hashSchuldatei);
		assertEquals(SchuldateiHash.sha256(katalog), state.hashSchuldateiKataloge);
		assertTrue(state.timestamp.compareTo("2025") > 0);
		assertEquals(Set.of(DIR_OE, FILE_VERWEISE, FILE_KATALOGE, FILE_STATE), fileNames(), "Es dürfen keine temporären Dateien zurückbleiben.");
		assertWorkEmpty();
		try (var files = Files.list(dir.resolve(DIR_OE))) {
			assertEquals(anzahl, files.count());
		}
		assertFalse(Files.exists(dir.resolve(DIR_OE).resolve("1.json")) && "alt oe".equals(Files.readString(dir.resolve(DIR_OE).resolve("1.json"), StandardCharsets.UTF_8)));
		try (var lines = Files.lines(dir.resolve(FILE_VERWEISE))) {
			assertEquals(anzahl + 1, lines.count(), "Kopfzeile und je eine Zeile pro Organisationseinheit");
		}
	}

	@Test
	@DisplayName("Sind die abgerufenen Daten identisch zu den vorhandenen, bleiben die Dateien unverändert")
	void testUnchanged() throws IOException {
		writeOldFiles();
		final String state = "{\"timestamp\":\"2020-01-01 00:00:00.000\",\"hashSchuldatei\":\"" + SchuldateiHash.sha256(konten)
				+ "\",\"hashSchuldateiKataloge\":\"" + SchuldateiHash.sha256(katalog) + "\"}";
		Files.writeString(dir.resolve(FILE_STATE), state, StandardCharsets.UTF_8);
		final FileTime before = FileTime.fromMillis(1_000_000_000_000L);
		Files.setLastModifiedTime(dir.resolve(FILE_STATE), before);

		assertEquals(Result.UNCHANGED, update(startServer(konten, katalog)));

		assertEquals(before, Files.getLastModifiedTime(dir.resolve(FILE_STATE)));
		assertEquals(state, Files.readString(dir.resolve(FILE_STATE), StandardCharsets.UTF_8));
		assertEquals("alt oe", Files.readString(dir.resolve(DIR_OE).resolve("1.json"), StandardCharsets.UTF_8));
		assertEquals(Set.of(DIR_OE, FILE_VERWEISE, FILE_KATALOGE, FILE_STATE), fileNames());
	}

	@Test
	@DisplayName("Ist der Webservice nicht erreichbar, schlägt das Aktualisieren fehl und die Dateien bleiben unverändert")
	void testUnreachable() throws IOException {
		writeOldFiles();
		final SchuldateiWebservice webservice = startServer("{}", "{}");
		server.stop(0);
		server = null;

		assertThrows(SchuldateiConnectionException.class, () -> update(webservice));

		assertOldFiles();
	}

	@Test
	@DisplayName("Liefert der Webservice einen Fehlerstatus, schlägt das Aktualisieren fehl und die Dateien bleiben unverändert")
	void testErrorStatus() throws IOException {
		writeOldFiles();
		final SchuldateiWebservice webservice = startServer("{}", "{}");
		server.removeContext("/katalog");
		server.createContext("/katalog", exchange -> {
			exchange.sendResponseHeaders(503, -1);
			exchange.close();
		});

		assertThrows(SchuldateiConnectionException.class, () -> update(webservice));

		assertOldFiles();
	}

	@Test
	@DisplayName("Passen die Daten strukturell nicht zu den Datentypen, schlägt das Aktualisieren fehl und die Dateien bleiben unverändert")
	void testStructuralProblem() throws IOException {
		writeOldFiles();
		final SchuldateiWebservice webservice = startServer("{\"organisationseinheit\": 5}", katalog);

		assertThrows(SchuldateiFormatException.class, () -> update(webservice));

		assertOldFiles();
	}

	@Test
	@DisplayName("Liefert der Webservice statt der Liste der Organisationseinheiten null, schlägt das Aktualisieren fehl und die Dateien bleiben unverändert")
	void testNullInsteadOfList() throws IOException {
		writeOldFiles();
		final SchuldateiWebservice webservice = startServer("{\"organisationseinheit\":null}", katalog);

		assertThrows(SchuldateiFormatException.class, () -> update(webservice));

		assertOldFiles();
	}

	@Test
	@DisplayName("Enthalten die Daten eine ungültige Schulnummer, schlägt das Aktualisieren fehl und nennt sie, die Dateien bleiben unverändert")
	void testInvalidSchulnummer() throws IOException {
		writeOldFiles();
		final ObjectNode root = (ObjectNode) new ObjectMapper().readTree(konten);
		((ObjectNode) root.get("organisationseinheit").get(5)).put("schulnummer", "12345678");
		final SchuldateiWebservice webservice = startServer(root.toString(), katalog);

		final IOException e = assertThrows(IOException.class, () -> update(webservice));

		assertTrue(e.getMessage().contains("12345678") && e.getMessage().contains("Schulnummer"), e.getMessage());
		assertOldFiles();
	}

	@Test
	@DisplayName("Scheitert ein einzelner Schritt beim Ersetzen (Sichern oder Einsetzen einer der vier Ziele), werden alle vorhandenen Dateien wiederhergestellt")
	void testFailureWhileReplacingRestoresAllFiles() throws IOException {
		for (int fehlerBeiSchritt = 1; fehlerBeiSchritt <= 8; fehlerBeiSchritt++) {
			writeOldFiles();
			final int schritt = fehlerBeiSchritt;
			final AtomicInteger zaehler = new AtomicInteger();
			final SchuldateiResourceUpdater.Mover mover = (from, to) -> {
				if (zaehler.incrementAndGet() == schritt) {
					throw new IOException("simulierter Fehler");
				}
				Files.move(from, to);
			};
			final Path dirNew = writeNewFiles(SchuldateiResourceUpdater.DIR_NEW + schritt);

			final IOException e = assertThrows(IOException.class, () -> replace(dirNew, mover), "Fehler im Schritt " + schritt);

			assertTrue(e.getMessage().contains("simulierter Fehler"), "Die Ursache bleibt erhalten: " + e);
			assertOldFilesInDir();
			assertFalse(Files.exists(work.resolve(SchuldateiResourceUpdater.DIR_OLD)), "Nach dem Zurückrollen im Schritt " + schritt + " wird die Sicherung gelöscht");
		}
	}

	@Test
	@DisplayName("Scheitert auch das Zurückrollen, bleibt die ursprüngliche Ursache erhalten und die Sicherung im Arbeitsverzeichnis wird nicht gelöscht")
	void testFailureWhileRollingBackKeepsBackup() throws IOException {
		writeOldFiles();
		final AtomicInteger zaehler = new AtomicInteger();
		// Das Sichern gelingt, das erste Einsetzen (Schritt 5) und jedes weitere Verschieben danach, auch das Zurückrollen, scheitern
		final SchuldateiResourceUpdater.Mover mover = (from, to) -> {
			if (zaehler.incrementAndGet() >= 5) {
				throw new IOException("simulierter Fehler " + zaehler.get());
			}
			Files.move(from, to);
		};
		final SchuldateiWebservice webservice = startServer(konten, katalog);

		final IOException e = assertThrows(IOException.class, () -> update(webservice, mover));

		assertTrue(e.getMessage().contains("simulierter Fehler 5"), "Die ursprüngliche Ursache bleibt erhalten: " + e);
		assertTrue(e.getMessage().contains(work.toString()) && e.getMessage().contains("Sicherung"), "Der Hinweis auf die Sicherung fehlt: " + e);
		assertTrue(e.getMessage().contains("gradlew clean"), "Der Hinweis auf gradlew clean fehlt: " + e);
		final Path sicherung = work.resolve(SchuldateiResourceUpdater.DIR_OLD);
		assertEquals("alt oe", Files.readString(sicherung.resolve(DIR_OE).resolve("1.json"), StandardCharsets.UTF_8), "Die Sicherung der Einzeldateien bleibt erhalten");
		assertEquals("alt verweise", Files.readString(sicherung.resolve(FILE_VERWEISE), StandardCharsets.UTF_8));
		assertEquals("alt kataloge", Files.readString(sicherung.resolve(FILE_KATALOGE), StandardCharsets.UTF_8));
		assertTrue(Files.readString(sicherung.resolve(FILE_STATE), StandardCharsets.UTF_8).contains("\"hashSchuldatei\":\"alt\""));
	}

	@Test
	@DisplayName("Existiert beim Zurückrollen das Ziel einer gesicherten Datei schon, gilt das Zurückrollen als fehlgeschlagen und die Sicherung bleibt erhalten")
	void testRollbackWithExistingTargetKeepsBackup() throws IOException {
		writeOldFiles();
		final AtomicInteger zaehler = new AtomicInteger();
		// Das erste Einsetzen (Schritt 5) ist ausgeführt, wird aber als Fehler gemeldet. Das Ziel existiert dann, ohne als eingesetzt zu gelten.
		final SchuldateiResourceUpdater.Mover mover = (from, to) -> {
			Files.move(from, to);
			if (zaehler.incrementAndGet() == 5) {
				throw new IOException("simulierter Fehler");
			}
		};
		final Path dirNew = writeNewFiles(SchuldateiResourceUpdater.DIR_NEW);

		final IOException e = assertThrows(IOException.class, () -> replace(dirNew, mover));

		assertTrue(e.getMessage().contains("Zurückrollen"), e.getMessage());
		assertTrue(Files.exists(work.resolve(SchuldateiResourceUpdater.DIR_OLD).resolve(DIR_OE).resolve("1.json")), "Die Sicherung bleibt erhalten");
	}

	@Test
	@DisplayName("Auch bei einem Error beim Ersetzen werden die vorhandenen Dateien wiederhergestellt und danach die Sicherung gelöscht")
	void testErrorWhileReplacingRestoresFiles() throws IOException {
		writeOldFiles();
		final AtomicInteger zaehler = new AtomicInteger();
		final SchuldateiResourceUpdater.Mover mover = (from, to) -> {
			if (zaehler.incrementAndGet() == 6) {
				throw new StackOverflowError("simulierter Error");
			}
			Files.move(from, to);
		};
		final SchuldateiWebservice webservice = startServer(konten, katalog);

		assertThrows(StackOverflowError.class, () -> update(webservice, mover));

		assertOldFiles();
		assertFalse(Files.exists(work.resolve(SchuldateiResourceUpdater.DIR_OLD)), "Nach dem Zurückrollen wird die Sicherung gelöscht");
	}

	@Test
	@DisplayName("Liegt im Arbeitsverzeichnis noch die Sicherung eines fehlgeschlagenen Laufs, bricht das Aktualisieren ab, ohne sie zu löschen oder Dateien zu ändern")
	void testExistingBackupBlocksUpdate() throws IOException {
		writeOldFiles();
		final Path sicherung = work.resolve(SchuldateiResourceUpdater.DIR_OLD);
		Files.createDirectories(sicherung);
		Files.writeString(sicherung.resolve(FILE_KATALOGE), "Sicherung", StandardCharsets.UTF_8);
		final SchuldateiWebservice webservice = startServer(konten, katalog);

		final IOException e = assertThrows(IOException.class, () -> update(webservice));

		assertTrue(e.getMessage().contains("Sicherung") && e.getMessage().contains(sicherung.toString()), e.getMessage());
		assertEquals("Sicherung", Files.readString(sicherung.resolve(FILE_KATALOGE), StandardCharsets.UTF_8));
		assertEquals("alt kataloge", Files.readString(dir.resolve(FILE_KATALOGE), StandardCharsets.UTF_8));
	}

	@Test
	@DisplayName("Sind die Katalog-Daten kein gültiges JSON, schlägt das Aktualisieren fehl und die Dateien bleiben unverändert")
	void testInvalidKatalog() throws IOException {
		writeOldFiles();
		final SchuldateiWebservice webservice = startServer(konten, "{ kein json");

		assertThrows(SchuldateiFormatException.class, () -> update(webservice));

		assertOldFiles();
	}

	@Test
	@DisplayName("Enthalten die Daten Felder, die es in den Datentypen nicht gibt, schlägt das Aktualisieren fehl, da das Datenformat erweitert wurde")
	void testAdditionalFields() throws IOException {
		writeOldFiles();
		final String extended = katalog.replaceFirst("\"katalog\":\\s*\\[\\s*\\{", "\"katalog\":[{\"neuesFeld\":\"x\",");
		assertFalse(extended.equals(katalog), "Die Testdaten wurden nicht erweitert.");
		final SchuldateiWebservice webservice = startServer(konten, extended);

		final IOException e = assertThrows(IOException.class, () -> update(webservice));

		assertTrue(e.getMessage().contains("neuesFeld"), e.getMessage());
		assertOldFiles();
	}

	@Test
	@DisplayName("Liefert der Webservice offensichtlich zu wenige Daten, schlägt das Aktualisieren fehl und die Dateien bleiben unverändert")
	void testTooFewEntries() throws IOException {
		writeOldFiles();
		final String wenigeKonten = "{\"organisationseinheit\":[" + String.join(",", SchuldateiResources.readOrganisationseinheiten(1L).subList(0, 3)) + "]}";
		final SchuldateiWebservice webservice = startServer(wenigeKonten, katalog);

		final IOException e = assertThrows(IOException.class, () -> update(webservice));

		assertTrue(e.getMessage().contains("Organisationseinheiten"), e.getMessage());
		assertOldFiles();
	}

}
