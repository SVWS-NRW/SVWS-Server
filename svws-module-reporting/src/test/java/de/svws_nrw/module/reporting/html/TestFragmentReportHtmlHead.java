package de.svws_nrw.module.reporting.html;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.thymeleaf.context.Context;

import de.svws_nrw.module.reporting.builders.ReportBuilderUtils;

/**
 * Rendertests des Fragments {@code fragments/reportHtmlHead}.
 * <p>Die Vorschau im Client zeigt das HTML über {@code srcdoc} an. Dort wirkt der CSP-Header der HTTP-Antwort nicht. Deshalb trägt der Kopf jeder Vorlage
 * die Richtlinie selbst, und zwar vor allen Inhalten, für die sie gelten soll.</p>
 */
class TestFragmentReportHtmlHead {

	/** Das Meta-Tag mit der Richtlinie, wie es im gerenderten HTML stehen muss. */
	private static final String CSP_META = "<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; style-src 'unsafe-inline'; "
			+ "img-src data:; base-uri 'none'; form-action 'none'\"/>";


	/**
	 * Rendert eine Seite, die das Fragment einbindet.
	 *
	 * @return das gerenderte HTML
	 */
	private static String rendere() {
		final String vorlage = "<!DOCTYPE html><html xmlns:th=\"http://www.thymeleaf.org\" lang=\"de\">"
				+ "<head th:replace=\"~{fragments/reportHtmlHead :: htmlHead('Test', "
				+ "'gost/klausurplanung/GostKlausurplanungKlausurtermineMitKursen.html', 'reporting-A4-hoch.css')}\"></head>"
				+ "<body><p>Inhalt</p></body></html>";
		return ReportBuilderUtils.getHtmlTemplateEngine().process(vorlage, new Context());
	}


	/**
	 * Der Kopf enthält die Richtlinie, die nur eingebettete Bilder und Inline-CSS zulässt.
	 */
	@Test
	void testDerKopfEnthaeltDieRichtlinie() {
		assertTrue(rendere().contains(CSP_META), "Der Kopf muss die Content Security Policy als Meta-Tag enthalten.");
	}

	/**
	 * Die Richtlinie steht vor Titel und Styles, weil ein Meta-Tag nur für die Inhalte gilt, die ihm folgen.
	 */
	@Test
	void testDieRichtlinieStehtVorDemUebrigenKopf() {
		final String html = rendere();
		final int posMeta = html.indexOf(CSP_META);
		assertTrue(posMeta >= 0, "Der Kopf muss die Content Security Policy als Meta-Tag enthalten.");
		assertTrue(posMeta < html.indexOf("<title"), "Die Richtlinie muss vor dem Titel stehen.");
		assertTrue(posMeta < html.indexOf("<style"), "Die Richtlinie muss vor dem ersten Style stehen.");
	}

}
