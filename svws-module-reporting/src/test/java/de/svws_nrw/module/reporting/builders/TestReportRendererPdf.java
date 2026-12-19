package de.svws_nrw.module.reporting.builders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;

import javax.imageio.ImageIO;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.sun.net.httpserver.HttpServer;

import de.svws_nrw.core.types.reporting.ReportingReportvorlage;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests der Statusklassifikation und der Ressourcensperre des {@link ReportRendererPdf}.
 * <p>Der Ressourcen-Root-Pfad und die Schriftarten liegen im Ressourcenverzeichnis des Servers und werden nie vom Client benannt. Fehlt eine dieser
 * Ressourcen, ist das ein serverseitiges Problem und damit {@code INTERNAL_SERVER_ERROR}: Ein {@code NOT_FOUND} würde behaupten, eine angeforderte
 * fachliche Ressource existiere nicht.</p>
 * <p>Ein Abbruch wird über Status und Meldung der Exception geprüft: Er hat eine Meldungsquelle - die Meldung der Exception -, und protokolliert wird an
 * der Abschlussgrenze. Der Renderer selbst protokolliert nicht.</p>
 * <p>Der Renderer bettet nur {@code data:}-URLs ein. Adressen per {@code http:} oder {@code file:} ruft er nicht ab, auch nicht aus CSS oder SVG.</p>
 */
class TestReportRendererPdf {

	/** Der produktive Root-Pfad, unter dem die Schriftarten liegen. */
	private static final String ROOT_PFAD = ReportingReportvorlage.getRootPfad();

	/** Ein vorhandener Ressourcenpfad, der kein Unterverzeichnis mit den Schriftarten besitzt. */
	private static final String ROOT_PFAD_OHNE_SCHRIFTARTEN = ROOT_PFAD + "css/";

	/** Ein Ressourcenpfad, den es nicht gibt. */
	private static final String ROOT_PFAD_UNBEKANNT = ROOT_PFAD + "gibt-es-nicht/";

	/** Ein HTML-Inhalt, der sich fehlerfrei rendern lässt. */
	private static final String HTML = "<html><body><p>Testinhalt</p></body></html>";

	/** Der Renderer, dessen Fehlerverhalten geprüft wird. */
	private ReportRendererPdf renderer;

	/** Ein lokaler HTTP-Server, der jede Anfrage zählt und mit einem Bild beantwortet. */
	private HttpServer server;

	/** Die Zahl der Anfragen, die beim lokalen HTTP-Server angekommen sind. */
	private final AtomicInteger anfragen = new AtomicInteger();

	/** Ein Verzeichnis für die Bilddatei, die der Renderer nicht lesen darf. */
	@TempDir
	Path tempDir;


	/** Ein OutputStream, der jeden Schreibzugriff mit einer IOException beantwortet. */
	private static final class FehlerhafterOutputStream extends OutputStream {

		@Override
		public void write(final int b) throws IOException {
			throw new IOException("Das Ziel der PDF-Ausgabe ist nicht beschreibbar.");
		}
	}


	@BeforeEach
	void setUp() throws IOException {
		renderer = new ReportRendererPdf();
		final byte[] bild = pngBild();
		server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		server.createContext("/", exchange -> {
			anfragen.incrementAndGet();
			exchange.getResponseHeaders().add("Content-Type", "image/png");
			exchange.sendResponseHeaders(200, bild.length);
			try (OutputStream os = exchange.getResponseBody()) {
				os.write(bild);
			}
		});
		server.start();
	}

	@AfterEach
	void tearDown() {
		server.stop(0);
	}


	/**
	 * Erzeugt ein kleines PNG-Bild.
	 *
	 * @return die Bytes des Bildes
	 *
	 * @throws IOException wenn das Bild nicht geschrieben werden kann
	 */
	private static byte[] pngBild() throws IOException {
		final BufferedImage bild = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
		bild.setRGB(1, 1, 0xFF0000);
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(bild, "png", out);
		return out.toByteArray();
	}

	/**
	 * Gibt die Adresse des lokalen HTTP-Servers zurück.
	 *
	 * @return die Adresse mit Port und einem Pfad zum Bild
	 */
	private String serverUrl() {
		return "http://127.0.0.1:" + server.getAddress().getPort() + "/bild.png";
	}

	/**
	 * Erzeugt ein SVG, das ein Bild von der angegebenen Adresse einbindet.
	 *
	 * @param url die Adresse des Bildes
	 *
	 * @return das SVG als Text
	 */
	private static String svgMitBild(final String url) {
		return "<svg xmlns=\"http://www.w3.org/2000/svg\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" width=\"20\" height=\"20\">"
				+ "<image xlink:href=\"" + url + "\" width=\"20\" height=\"20\"/></svg>";
	}

	/**
	 * Rendert einen HTML-Körper und zählt die Bilder im erzeugten PDF.
	 *
	 * @param body der Inhalt des HTML-Körpers
	 *
	 * @return die Zahl der eingebetteten Bilder
	 *
	 * @throws IOException wenn das PDF nicht gelesen werden kann
	 */
	private int bilderImPdf(final String body) throws IOException {
		final ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();
		renderer.renderPdf("<html><body>" + body + "</body></html>", ROOT_PFAD, ausgabe);
		int anzahl = 0;
		try (PDDocument doc = Loader.loadPDF(ausgabe.toByteArray())) {
			for (final PDPage page : doc.getPages()) {
				anzahl += bilder(page.getResources());
			}
		}
		return anzahl;
	}

	/**
	 * Zählt die Bilder in den Ressourcen einer Seite, auch in eingebetteten Formularobjekten.
	 *
	 * @param resources die Ressourcen
	 *
	 * @return die Zahl der Bilder
	 *
	 * @throws IOException wenn eine Ressource nicht gelesen werden kann
	 */
	private static int bilder(final PDResources resources) throws IOException {
		if (resources == null) {
			return 0;
		}
		int anzahl = 0;
		for (final COSName name : resources.getXObjectNames()) {
			final PDXObject xobject = resources.getXObject(name);
			if (xobject instanceof PDImageXObject) {
				anzahl++;
			} else if (xobject instanceof final PDFormXObject form) {
				anzahl += bilder(form.getResources());
			}
		}
		return anzahl;
	}


	// ##### Fehlende interne Ressourcen #####

	@Test
	void testEinFehlenderRessourcenRootPfadIstEinServerfehler() {
		final ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();
		final ApiOperationException aoe = assertThrows(ApiOperationException.class, () -> renderer.renderPdf(HTML, ROOT_PFAD_UNBEKANNT, ausgabe));
		assertEquals(Status.INTERNAL_SERVER_ERROR, aoe.getStatus());
		assertEquals("### FEHLER: Das Ressourcenverzeichnis für die PDF-Erzeugung fehlt auf dem Server.", aoe.getBody(),
				"Die Exception trägt den Abbruchgrund als Meldung.");
		assertFalse(aoe.getMessage().contains(ROOT_PFAD_UNBEKANNT), "Der Pfad liegt auf dem Server und sagt dem Aufrufer nichts: " + aoe.getMessage());
	}

	@Test
	void testEineFehlendeSchriftartIstEinServerfehler() {
		// Der Pfad existiert, enthält aber kein Verzeichnis "fonts/liberation" - damit scheitert erst die Registrierung der Schriftarten.
		final ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();
		final ApiOperationException aoe = assertThrows(ApiOperationException.class, () -> renderer.renderPdf(HTML, ROOT_PFAD_OHNE_SCHRIFTARTEN, ausgabe));
		assertEquals(Status.INTERNAL_SERVER_ERROR, aoe.getStatus());
		assertEquals("### FEHLER: Eine Schriftart für die PDF-Erzeugung fehlt auf dem Server.", aoe.getBody(),
				"Die Exception trägt den Abbruchgrund als Meldung.");
	}


	// ##### Erhalt der Ursache bei einem unerwarteten Fehler #####

	@Test
	void testEinFehlerBeimSchreibenNenntSeineUrsache() {
		final OutputStream ausgabe = new FehlerhafterOutputStream();
		final ApiOperationException aoe = assertThrows(ApiOperationException.class, () -> renderer.renderPdf(HTML, ROOT_PFAD, ausgabe));
		assertEquals(Status.INTERNAL_SERVER_ERROR, aoe.getStatus());
		assertNotNull(aoe.getCause(), "Der unerwartete Fehler muss als Ursache erhalten bleiben.");
		assertNotNull(aoe.getMessage(), "Die Exception muss den Abbruchgrund als Meldung tragen.");
		assertFalse(aoe.getMessage().isBlank(), "Die Meldung darf nicht leer sein - sie wird zur Kopfzeile der Fehlerantwort.");
	}


	// ##### Nur eingebettete Ressourcen #####

	@Test
	void testEinBildPerHttpWirdNichtAbgerufen() throws IOException {
		assertEquals(0, bilderImPdf("<img src=\"" + serverUrl() + "\" alt=\"\"/>"));
		assertEquals(0, anfragen.get(), "Der Renderer darf keine fremde Adresse abrufen.");
	}

	@Test
	void testEinHintergrundbildPerHttpWirdNichtAbgerufen() throws IOException {
		assertEquals(0, bilderImPdf("<div style=\"width: 20px; height: 20px; background-image: url(" + serverUrl() + ")\">x</div>"));
		assertEquals(0, anfragen.get(), "Der Renderer darf keine fremde Adresse abrufen.");
	}

	@Test
	void testEinBildAusEinerLokalenDateiWirdNichtGelesen() throws IOException {
		final Path datei = tempDir.resolve("bild.png");
		Files.write(datei, pngBild());
		assertEquals(0, bilderImPdf("<img src=\"" + datei.toUri() + "\" alt=\"\"/>"), "Der Renderer darf keine Datei des Servers lesen.");
	}

	@Test
	void testEinBildAlsDataUrlWirdEingebettet() throws IOException {
		final String dataUrl = "data:image/png;base64," + Base64.getEncoder().encodeToString(pngBild());
		assertEquals(1, bilderImPdf("<img src=\"" + dataUrl + "\" alt=\"\"/>"));
	}

	@Test
	void testEinBildInEinemSvgWirdNichtAbgerufen() throws IOException {
		bilderImPdf(svgMitBild(serverUrl()));
		assertEquals(0, anfragen.get(), "Batik darf aus einem SVG keine fremde Adresse abrufen.");
	}

	@Test
	void testEinBildInEinemSvgAlsDataUrlWirdNichtAbgerufen() throws IOException {
		final String svg = Base64.getEncoder().encodeToString(svgMitBild(serverUrl()).getBytes(StandardCharsets.UTF_8));
		bilderImPdf("<img src=\"data:image/svg+xml;base64," + svg + "\" alt=\"\" style=\"width: 20px; height: 20px\"/>");
		assertEquals(0, anfragen.get(), "Batik darf aus einem eingebetteten SVG keine fremde Adresse abrufen.");
	}

	// ##### Gegenprobe: der reguläre Weg #####

	@Test
	void testAusDemHtmlWirdEinPdfErzeugt() {
		final ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();
		renderer.renderPdf(HTML, ROOT_PFAD, ausgabe);
		final byte[] pdf = ausgabe.toByteArray();
		assertTrue(new String(pdf, 0, Math.min(pdf.length, 5), StandardCharsets.ISO_8859_1).startsWith("%PDF"), "Die Ausgabe muss ein PDF-Dokument sein.");
	}

}
