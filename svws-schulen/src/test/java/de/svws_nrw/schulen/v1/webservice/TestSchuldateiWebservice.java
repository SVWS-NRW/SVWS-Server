package de.svws_nrw.schulen.v1.webservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import de.svws_nrw.schulen.ResourceUtils;
import de.svws_nrw.schulen.v1.SchuldateiHash;
import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;
import de.svws_nrw.schulen.v1.SchuldateiTimestamp;
import de.svws_nrw.schulen.v1.generator.SchuldateiConsistencyChecker;

/**
 * Tests für den Abruf der JSON-Dateien der Schuldatei vom Webservice. Als Webservice dient ein lokaler HTTP-Server.
 */
@DisplayName("Teste den Abruf der JSON-Dateien der Schuldatei vom Webservice.")
class TestSchuldateiWebservice {

	/** Der lokale HTTP-Server, der den Webservice simuliert */
	private HttpServer server;


	/**
	 * Beendet den lokalen HTTP-Server, falls er gestartet wurde.
	 */
	@AfterEach
	void beendeServer() {
		if (server != null) {
			server.stop(0);
		}
	}


	/**
	 * Startet den lokalen HTTP-Server mit den beiden Pfaden /konten und /katalog.
	 *
	 * @param konten    der Handler für /konten
	 * @param katalog   der Handler für /katalog
	 *
	 * @throws IOException   falls der Server nicht gestartet werden kann
	 */
	private void startServer(final HttpHandler konten, final HttpHandler katalog) throws IOException {
		server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		server.createContext("/konten", konten);
		server.createContext("/katalog", katalog);
		server.start();
	}


	/**
	 * Erstellt einen Handler, der den übergebenen Text mit dem Status 200 liefert.
	 *
	 * @param text   der Text
	 *
	 * @return der Handler
	 */
	private static HttpHandler serves(final String text) {
		return response(200, text);
	}


	/**
	 * Erstellt einen Handler, der den übergebenen Text mit dem übergebenen Status liefert.
	 *
	 * @param status   der HTTP-Status
	 * @param text     der Text
	 *
	 * @return der Handler
	 */
	private static HttpHandler response(final int status, final String text) {
		return (final HttpExchange exchange) -> {
			final byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
			exchange.sendResponseHeaders(status, bytes.length);
			try (OutputStream os = exchange.getResponseBody()) {
				os.write(bytes);
			}
		};
	}


	/**
	 * Erstellt den Client für den lokalen HTTP-Server.
	 *
	 * @param timeout   der Timeout für die Anfragen
	 *
	 * @return der Client
	 */
	private SchuldateiWebservice createWebservice(final Duration timeout) {
		final String basis = "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort();
		return new SchuldateiWebservice(URI.create(basis + "/konten"), URI.create(basis + "/katalog"), Duration.ofSeconds(5), timeout);
	}


	@Test
	@DisplayName("Prüfe, dass die Standard-URLs die vorgegebenen URLs des Webservices sind")
	void testDefaultUrls() {
		assertEquals("https://www.schulministerium.nrw.de/BiPo/Schuldatei/SchuldateiDatenService/export/json/konten", SchuldateiWebservice.URL_KONTEN);
		assertEquals("https://www.schulministerium.nrw.de/BiPo/Schuldatei/SchuldateiDatenService/export/json/katalog", SchuldateiWebservice.URL_KATALOG);
	}


	@Test
	@DisplayName("Prüfe den erfolgreichen Abruf kompatibler Daten")
	void testSuccessfulFetch() throws Exception {
		final String konten = SchuldateiResources.readKonten();
		final String katalog = ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge);
		startServer(serves(konten), serves(katalog));
		final Instant before = Instant.now().truncatedTo(ChronoUnit.MILLIS);
		final SchuldateiFetchResult fetchResult = createWebservice(Duration.ofSeconds(60)).fetchSchuldatei();
		final Instant after = Instant.now();
		assertEquals(konten, fetchResult.jsonKonten());
		assertEquals(katalog, fetchResult.jsonKatalog());
		assertTrue(fetchResult.schuldatei().organisationseinheit.size() > 8000);
		assertTrue(fetchResult.kataloge().katalog.size() > 300);
		// der Datenstand beschreibt den Abruf: Zeitpunkt zu Beginn des Abrufs, Hashwerte der gelieferten Texte
		final Instant timestamp = SchuldateiTimestamp.parse(fetchResult.state().timestamp);
		assertFalse(timestamp.isBefore(before), "Der Abrufzeitpunkt liegt vor dem Beginn des Abrufs: " + timestamp);
		assertFalse(timestamp.isAfter(after), "Der Abrufzeitpunkt liegt nach dem Ende des Abrufs: " + timestamp);
		assertEquals(SchuldateiHash.sha256(konten), fetchResult.state().hashSchuldatei);
		assertEquals(SchuldateiHash.sha256(katalog), fetchResult.state().hashSchuldateiKataloge);
	}


	@Test
	@DisplayName("Prüfe, dass ein HTTP-Fehlerstatus als Verbindungsfehler mit der URL gemeldet wird")
	void testHttpErrorStatus() throws IOException {
		startServer(response(503, "Wartung"), serves("{}"));
		final SchuldateiWebservice webservice = createWebservice(Duration.ofSeconds(5));
		final SchuldateiConnectionException e = assertThrows(SchuldateiConnectionException.class, webservice::fetchSchuldatei);
		assertTrue(e.getUrl().endsWith("/konten"));
		assertEquals(503, e.getStatusCode());
		assertTrue(e.getMessage().contains("503"));
	}


	@Test
	@DisplayName("Prüfe, dass ein nicht erreichbarer Server als Verbindungsfehler mit der zugrundeliegenden Exception gemeldet wird")
	void testServerUnreachable() throws IOException {
		startServer(serves("{}"), serves("{}"));
		final SchuldateiWebservice webservice = createWebservice(Duration.ofSeconds(5));
		server.stop(0);
		final SchuldateiConnectionException e = assertThrows(SchuldateiConnectionException.class, webservice::fetchSchuldatei);
		assertNotNull(e.getCause(), "Die zugrundeliegende Exception fehlt.");
		assertInstanceOf(IOException.class, e.getCause());
		assertEquals(-1, e.getStatusCode());
	}


	@Test
	@DisplayName("Prüfe, dass ein Timeout als Verbindungsfehler mit der zugrundeliegenden Exception gemeldet wird")
	void testTimeout() throws IOException {
		startServer((final HttpExchange exchange) -> {
			try {
				Thread.sleep(1500);
			} catch (@SuppressWarnings("unused") final InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			exchange.sendResponseHeaders(200, -1);
			exchange.close();
		}, serves("{}"));
		final SchuldateiWebservice webservice = createWebservice(Duration.ofMillis(300));
		final SchuldateiConnectionException e = assertThrows(SchuldateiConnectionException.class, webservice::fetchSchuldatei);
		assertInstanceOf(HttpTimeoutException.class, e.getCause());
	}


	@Test
	@DisplayName("Prüfe, dass nicht kompatible Daten als eigene Exception und nicht als Verbindungsfehler gemeldet werden")
	void testIncompatibleData() throws IOException {
		startServer(serves(SchuldateiResources.readKonten()), serves("{\"kataloge\": []}"));
		final SchuldateiWebservice webservice = createWebservice(Duration.ofSeconds(60));
		final SchuldateiFormatException e = assertThrows(SchuldateiFormatException.class, webservice::fetchSchuldatei);
		assertTrue(e.getUrl().endsWith("/katalog"));
		assertTrue(e.getProblems().stream().anyMatch(p -> p.contains("katalog") && p.contains("fehlt")), "Fehlendes Feld nicht gemeldet: " + e.getProblems());
	}


	@Test
	@DisplayName("Prüfe, dass beide Exceptions von der gemeinsamen Basis-Exception abgeleitet sind")
	void testCommonBase() throws IOException {
		startServer(response(500, "Fehler"), serves("{}"));
		final SchuldateiWebservice webservice = createWebservice(Duration.ofSeconds(5));
		assertThrows(SchuldateiWebserviceException.class, webservice::fetchSchuldatei);
		assertTrue(SchuldateiWebserviceException.class.isAssignableFrom(SchuldateiFormatException.class));
		assertTrue(SchuldateiWebserviceException.class.isAssignableFrom(SchuldateiConnectionException.class));
	}


	@Test
	@DisplayName("Prüfe, dass die Exceptions den Konventionen von Java-Exceptions folgen (IOException, Ursache, Konstruktoren)")
	void testExceptionsFollowJavaConventions() {
		assertTrue(IOException.class.isAssignableFrom(SchuldateiWebserviceException.class));
		final IOException cause = new IOException("Ursache");
		// Format-Exception: Konstruktor ohne und mit Ursache
		final SchuldateiFormatException withoutCause = new SchuldateiFormatException("http://test", List.of("Problem A", "Problem B"));
		assertEquals(null, withoutCause.getCause());
		assertEquals("http://test", withoutCause.getUrl());
		assertEquals(List.of("Problem A", "Problem B"), withoutCause.getProblems());
		assertTrue(withoutCause.getMessage().contains("http://test"));
		assertThrows(UnsupportedOperationException.class, () -> withoutCause.getProblems().add("weiteres"));
		final SchuldateiFormatException withCause = new SchuldateiFormatException("http://test", List.of("Problem A"), cause);
		assertEquals(cause, withCause.getCause());
		// Connection-Exception: Ursache bzw. HTTP-Status
		final SchuldateiConnectionException connection = new SchuldateiConnectionException("http://test", cause);
		assertEquals(cause, connection.getCause());
		assertEquals("http://test", connection.getUrl());
		assertEquals(SchuldateiConnectionException.NO_STATUS_CODE, connection.getStatusCode());
		final SchuldateiConnectionException status = new SchuldateiConnectionException("http://test", 503);
		assertEquals(null, status.getCause());
		assertEquals(503, status.getStatusCode());
	}


	@Test
	@DisplayName("Prüfe, dass die strenge Prüfung des Live-Tests für unveränderte Daten keine Abweichung findet")
	void testStrictCheckWithoutDeviation() throws Exception {
		startServer(serves(SchuldateiResources.readKonten()), serves(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge)));
		final SchuldateiFetchResult fetchResult = createWebservice(Duration.ofSeconds(60)).fetchSchuldatei();
		assertEquals(List.of(), SchuldateiConsistencyChecker.check(fetchResult, System.out));
	}


	@Test
	@DisplayName("Prüfe, dass die strenge Prüfung des Live-Tests ein erweitertes Datenformat meldet")
	void testStrictCheckReportsExtendedFormat() throws Exception {
		final ObjectMapper mapper = new ObjectMapper();
		final ObjectNode konten = (ObjectNode) mapper.readTree(SchuldateiResources.readKonten());
		((ObjectNode) konten.get("organisationseinheit").get(0)).put("neuesFeldKonten", "x");
		final ObjectNode katalog = (ObjectNode) mapper.readTree(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge));
		((ObjectNode) katalog.get("katalog").get(0)).put("neuesFeldKatalog", "y");
		startServer(serves(konten.toString()), serves(katalog.toString()));
		final SchuldateiFetchResult fetchResult = createWebservice(Duration.ofSeconds(60)).fetchSchuldatei();
		final List<String> deviations = SchuldateiConsistencyChecker.check(fetchResult, System.out);
		assertEquals(1, deviations.size(), "Abweichungen: " + deviations);
		assertTrue(deviations.get(0).contains("erweitert") && deviations.get(0).contains("neuesFeldKonten") && deviations.get(0).contains("neuesFeldKatalog"),
				"Meldung unvollständig: " + deviations);
	}


	@Test
	@DisplayName("Prüfe, dass die strenge Prüfung des Live-Tests zu wenige Datensätze meldet")
	void testStrictCheckReportsTooFewRecords() throws Exception {
		final ObjectMapper mapper = new ObjectMapper();
		final ObjectNode konten = (ObjectNode) mapper.readTree(SchuldateiResources.readKonten());
		final ArrayNode liste = (ArrayNode) konten.get("organisationseinheit");
		while (liste.size() > 50) {
			liste.remove(liste.size() - 1);
		}
		startServer(serves(konten.toString()), serves(ResourceUtils.text(SchuldateiReader.filenameSchuldateiKataloge)));
		final SchuldateiFetchResult fetchResult = createWebservice(Duration.ofSeconds(60)).fetchSchuldatei();
		final List<String> deviations = SchuldateiConsistencyChecker.check(fetchResult, System.out);
		assertTrue(deviations.stream().anyMatch(a -> a.contains("nur 50 Organisationseinheiten")), "Abweichungen: " + deviations);
	}

}
