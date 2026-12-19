package de.svws_nrw.module.reporting.html;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.thymeleaf.context.Context;

import de.svws_nrw.core.types.reporting.ReportingReportvorlage;
import de.svws_nrw.module.reporting.builders.ReportBuilderUtils;
import de.svws_nrw.module.reporting.builders.ReportRendererPdf;
import de.svws_nrw.module.reporting.types.schule.ProxyReportingBenutzer;
import de.svws_nrw.module.reporting.types.schule.ReportingSchule;

/**
 * Rendertests des Fragments {@code fragments/reportPageHeaderFooter}.
 * <p>Kopf- und Fußzeile geben Daten aus der Datenbank aus, etwa Kürzel, Bezeichnungen und die Schulbezeichnung. Das Fragment gibt sie maskiert aus.
 * HTML in den Daten erscheint deshalb als Text, und ein {@code &} bricht die PDF-Erzeugung nicht ab.</p>
 */
class TestFragmentReportPageHeaderFooter {

	/** Ein Wert, der als HTML ein Bild nachladen würde. */
	private static final String BILD = "<img src=\"http://127.0.0.1/x.png\"/>";

	/** Ein Wert mit einem Zeichen, das der XML-Parser des PDF-Renderers ohne Maskierung ablehnt. */
	private static final String UND = "Meyer & Co";

	/** Die Schule, deren Bezeichnung oben links steht. */
	private ReportingSchule schule;

	/** Der Context mit den Variablen, die das Fragment erwartet. */
	private Context context;


	@BeforeEach
	void setUp() {
		schule = mock(ReportingSchule.class);
		when(schule.bezeichnungSchuleZeilen()).thenReturn(List.of("Gymnasium " + BILD, UND));
		when(schule.schulnummer()).thenReturn(123456L);
		final ProxyReportingBenutzer benutzer = mock(ProxyReportingBenutzer.class);
		when(benutzer.benutzername()).thenReturn("Admin");
		context = new Context();
		context.setVariable("istDruckausgabe", true);
		context.setVariable("Schule", schule);
		context.setVariable("Benutzer", benutzer);
		context.setVariable("wert1", BILD);
		context.setVariable("wert2", UND);
	}


	/**
	 * Rendert eine Seite, die das Fragment mit den übergebenen Parametern einbindet.
	 *
	 * @param parameter die Parameter des Fragments, wie sie in einer Vorlage stehen
	 *
	 * @return das gerenderte HTML
	 */
	private String rendere(final String parameter) {
		final String vorlage = "<!DOCTYPE html><html xmlns:th=\"http://www.thymeleaf.org\" lang=\"de\"><head><title>Test</title></head><body>"
				+ "<th:block th:replace=\"~{fragments/reportPageHeaderFooter :: pageHeaderFooter(" + parameter + ")}\"></th:block>"
				+ "</body></html>";
		return ReportBuilderUtils.getHtmlTemplateEngine().process(vorlage, context);
	}

	/**
	 * Liefert den Inhalt des Bereichs mit der angegebenen CSS-Klasse.
	 *
	 * @param html   das gerenderte HTML
	 * @param klasse die CSS-Klasse des Bereichs
	 *
	 * @return der Inhalt zwischen öffnendem und schließendem div
	 */
	private static String bereich(final String html, final String klasse) {
		final Matcher matcher = Pattern.compile("<div class=\"" + klasse + "\">(.*?)</div>", Pattern.DOTALL).matcher(html);
		assertTrue(matcher.find(), "Der Bereich " + klasse + " fehlt: " + html);
		return matcher.group(1);
	}


	@Test
	void testDieZeilenObenRechtsWerdenMaskiertUndUmbrochen() {
		final String html = rendere("headerRight=${ {'Klasse: ' + wert1, 'Klassenleitung: ' + wert2} }");
		assertEquals("Klasse: &lt;img src=&quot;http://127.0.0.1/x.png&quot;/&gt;<br/>Klassenleitung: Meyer &amp; Co<br/>Abschnitt: <br/>Schulnummer: 123456",
				bereich(html, "pageTopRight"));
	}

	@Test
	void testEineEinzelneZeileObenRechts() {
		final String html = rendere("headerRight=${ {'Lehrerliste'} }");
		assertEquals("Lehrerliste<br/>Abschnitt: <br/>Schulnummer: 123456", bereich(html, "pageTopRight"));
	}

	@Test
	void testDieSchulbezeichnungWirdMaskiertUndUmbrochen() {
		final String html = rendere("headerRight=${ {'Lehrerliste'} }");
		assertEquals("Gymnasium &lt;img src=&quot;http://127.0.0.1/x.png&quot;/&gt;<br/>Meyer &amp; Co", bereich(html, "pageTopLeft"));
	}

	@Test
	void testOhneSchulbezeichnungBleibtDerBereichLeer() {
		when(schule.bezeichnungSchuleZeilen()).thenReturn(List.of());
		final String html = rendere("headerRight=${ {'Lehrerliste'} }");
		assertEquals("", bereich(html, "pageTopLeft"));
	}

	@Test
	void testDerTextUntenZentriertWirdMaskiert() {
		final String html = rendere("headerRight=${ {'Lehrerliste'} }, footerCenter=${wert1 + ' ' + wert2}");
		assertEquals("&lt;img src=&quot;http://127.0.0.1/x.png&quot;/&gt; Meyer &amp; Co", bereich(html, "pageBottomCenter"));
	}

	@Test
	void testDieLegendeExternZeigtDasSymbol() {
		final String html = rendere("headerRight=${ {'Lehrerliste'} }, mitLegendeExtern=true");
		final String unten = bereich(html, "pageBottomCenter");
		assertTrue(unten.startsWith("Legende: <"), "Das Symbol folgt als HTML auf die Legende: " + unten);
		assertTrue(unten.endsWith(" extern"), unten);
	}

	@Test
	void testOhneParameterBleibtUntenZentriertLeer() {
		final String html = rendere("headerRight=${ {'Lehrerliste'} }");
		assertEquals("", bereich(html, "pageBottomCenter"));
		assertFalse(html.contains("Legende"), html);
	}

	@Test
	void testSonderzeichenBrechenDiePdfErzeugungNichtAb() {
		final String html = rendere("headerRight=${ {'Klasse: ' + wert1, 'Klassenleitung: ' + wert2} }, footerCenter=${wert2}");
		final ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();
		assertDoesNotThrow(() -> new ReportRendererPdf().renderPdf(html, ReportingReportvorlage.getRootPfad(), ausgabe));
		assertTrue(ausgabe.size() > 0, "Es muss ein PDF entstehen.");
	}

}
