package de.svws_nrw.schulen.v1.webservice;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import de.svws_nrw.schulen.v1.SchuldateiHash;
import de.svws_nrw.schulen.v1.SchuldateiTimestamp;
import de.svws_nrw.schulen.v1.data.Schuldatei;
import de.svws_nrw.schulen.v1.data.SchuldateiKataloge;
import de.svws_nrw.schulen.v1.data.SchuldateiState;

/**
 * Diese Klasse ruft die beiden JSON-Dateien der Schuldatei (Konten und Kataloge) vom Webservice des
 * Landes NRW ab und prüft sie auf Kompatibilität zu den Datentypen dieses Moduls.
 *
 * <p>Fehler werden über zwei definierte Exceptions gemeldet:</p>
 * <ul>
 *   <li>{@link SchuldateiConnectionException}: der Webservice ist nicht erreichbar oder liefert keine Daten
 *       (die zugrundeliegende Exception ist als Ursache enthalten, sofern vorhanden),</li>
 *   <li>{@link SchuldateiFormatException}: die Daten passen nicht zu den Datentypen des Moduls.</li>
 * </ul>
 *
 * <p>Diese Klasse ist nur auf dem Server vorhanden und wird nicht nach TypeScript transpiliert.</p>
 */
public final class SchuldateiWebservice {

	/** Die URL, unter der die Konten (Organisationseinheiten) der Schuldatei als JSON bereitgestellt werden */
	public static final String URL_KONTEN = "https://www.schulministerium.nrw.de/BiPo/Schuldatei/SchuldateiDatenService/export/json/konten";

	/** Die URL, unter der die Kataloge der Schuldatei als JSON bereitgestellt werden */
	public static final String URL_KATALOG = "https://www.schulministerium.nrw.de/BiPo/Schuldatei/SchuldateiDatenService/export/json/katalog";

	/** Der Standard-Timeout für den Verbindungsaufbau */
	private static final Duration TIMEOUT_VERBINDUNG = Duration.ofSeconds(30);

	/** Der Standard-Timeout für eine Anfrage. Die Konten sind rund 30 MB groß, daher ist dieser Wert großzügig gewählt. */
	private static final Duration TIMEOUT_ANFRAGE = Duration.ofMinutes(5);

	/** Die URL der Konten */
	private final URI urlKonten;

	/** Die URL der Kataloge */
	private final URI urlKatalog;

	/** Der Timeout für eine Anfrage */
	private final Duration timeoutAnfrage;

	/** Der HTTP-Client */
	private final HttpClient client;


	/**
	 * Erstellt einen Webservice-Client für die vorgegebenen URLs des Landes NRW.
	 */
	public SchuldateiWebservice() {
		this(URI.create(URL_KONTEN), URI.create(URL_KATALOG), TIMEOUT_VERBINDUNG, TIMEOUT_ANFRAGE);
	}


	/**
	 * Erstellt einen Webservice-Client für die übergebenen URLs.
	 *
	 * @param urlKonten         die URL der Konten
	 * @param urlKatalog        die URL der Kataloge
	 * @param timeoutVerbindung der Timeout für den Verbindungsaufbau
	 * @param timeoutAnfrage    der Timeout für eine Anfrage
	 */
	public SchuldateiWebservice(final URI urlKonten, final URI urlKatalog, final Duration timeoutVerbindung, final Duration timeoutAnfrage) {
		this.urlKonten = Objects.requireNonNull(urlKonten);
		this.urlKatalog = Objects.requireNonNull(urlKatalog);
		this.timeoutAnfrage = Objects.requireNonNull(timeoutAnfrage);
		this.client = HttpClient.newBuilder()
				.connectTimeout(Objects.requireNonNull(timeoutVerbindung))
				.followRedirects(HttpClient.Redirect.NORMAL)
				.build();
	}


	/**
	 * Ruft die beiden JSON-Dateien vom Webservice ab, prüft sie auf Kompatibilität zu den Datentypen
	 * des Moduls und liest sie ein. Zuerst werden beide Dateien abgerufen und danach geprüft.
	 *
	 * @return das Ergebnis des Abrufs
	 *
	 * @throws SchuldateiConnectionException          falls der Webservice nicht erreichbar ist oder keine Daten liefert
	 * @throws SchuldateiFormatException   falls die gelieferten Daten nicht zu den Datentypen des Moduls passen
	 */
	public SchuldateiFetchResult fetchSchuldatei() throws SchuldateiConnectionException, SchuldateiFormatException {
		final Instant timestamp = Instant.now().truncatedTo(ChronoUnit.MILLIS);
		final String jsonKonten = fetchText(urlKonten);
		final String jsonKatalog = fetchText(urlKatalog);
		final Schuldatei schuldatei = SchuldateiJsonChecker.checkAndReadSchuldatei(jsonKonten, urlKonten.toString());
		final SchuldateiKataloge kataloge = SchuldateiJsonChecker.checkAndReadKataloge(jsonKatalog, urlKatalog.toString());
		final SchuldateiState state = new SchuldateiState(SchuldateiTimestamp.format(timestamp), SchuldateiHash.sha256(jsonKonten), SchuldateiHash.sha256(jsonKatalog));
		return new SchuldateiFetchResult(jsonKonten, jsonKatalog, schuldatei, kataloge, state);
	}


	/**
	 * Ruft den Text unter der URL ab.
	 *
	 * @param url   die URL
	 *
	 * @return der Text der Antwort
	 *
	 * @throws SchuldateiConnectionException   falls der Abruf fehlschlägt oder der HTTP-Status nicht 200 ist
	 */
	private String fetchText(final URI url) throws SchuldateiConnectionException {
		final HttpRequest request = HttpRequest.newBuilder(url)
				.timeout(timeoutAnfrage)
				.header("Accept", "application/json")
				.header("User-Agent", "SVWS-Server")
				.GET()
				.build();
		final HttpResponse<String> response;
		try {
			response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
		} catch (final IOException e) {
			throw new SchuldateiConnectionException(url.toString(), e);
		} catch (final InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new SchuldateiConnectionException(url.toString(), e);
		}
		if (response.statusCode() != 200) {
			throw new SchuldateiConnectionException(url.toString(), response.statusCode());
		}
		return response.body();
	}

}
