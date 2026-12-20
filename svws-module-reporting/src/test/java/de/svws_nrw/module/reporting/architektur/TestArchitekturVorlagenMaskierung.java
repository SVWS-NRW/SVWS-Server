package de.svws_nrw.module.reporting.architektur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Prüft, dass die Reportvorlagen Daten nur maskiert ausgeben.
 * <p>{@code th:utext} gibt einen Wert ungeprüft als HTML aus. Erlaubt ist es nur für die Helfer {@code #icon} und {@code #inline.css}, die feste oder selbst
 * maskierte Inhalte liefern. Geprüft wird der ganze Ausdruck, damit ein erlaubter Helfer keine angehängten Daten mitnimmt. {@code [(…)]} gibt ebenfalls
 * unmaskiert aus, und {@code th:href} setzt einen anklickbaren Link ins PDF; beides ist verboten.</p>
 * <p>Ereignis-Attribute wie {@code th:onclick} und die Vorverarbeitung {@code __…__} sind verboten, weil sie Daten als Code ausführen. {@code th:attr}
 * kann jedes Attribut setzen und ist deshalb nur für {@code rowspan} erlaubt.</p>
 */
class TestArchitekturVorlagenMaskierung {

	/** Das Verzeichnis der Vorlagen, ausgehend vom Arbeitsverzeichnis der Tests. */
	private static final Path VORLAGENVERZEICHNIS = Path.of("src", "main", "resources", "de", "svws_nrw", "module", "reporting");

	/** Der Wert eines Attributs in doppelten Anführungszeichen, einfachen Anführungszeichen oder ohne Anführungszeichen bis zum nächsten Leerraum. */
	private static final String WERT = "(?:\"([^\"]*)\"|'([^']*)'|([^\\s\"'>][^\\s>]*))";

	/**
	 * Ein Attribut {@code th:utext} oder {@code data-th-utext} mit seinem Wert in doppelten, einfachen oder ohne Anführungszeichen. Groß- und
	 * Kleinschreibung zählen nicht, weil Thymeleaf im HTML-Modus auch {@code TH:UTEXT} und Werte ohne Anführungszeichen ausführt.
	 */
	private static final Pattern UTEXT = Pattern.compile("(?:th:|data-th-)utext\\s*=\\s*" + WERT, Pattern.CASE_INSENSITIVE);

	/**
	 * Der Aufruf eines erlaubten Helfers. Die Icon-Methoden sind einzeln genannt, damit eine neue Methode erst nach Prüfung ihrer Ausgabe freigegeben wird.
	 * Die Argumente dürfen zwei Klammerebenen enthalten, etwa {@code VorlageParameter.get('…')}.
	 */
	private static final String HELFER = "#(?:icon\\.(?:get|getExtern|getGeschlecht)|inline\\.css)\\((?:[^()]|\\((?:[^()]|\\([^()]*\\))*\\))*\\)";

	/** Ein erlaubter Ausdruck: nur der Helfer, oder der Helfer hinter einer Bedingung mit leerem Ersatz. */
	private static final Pattern ERLAUBT = Pattern.compile("\\$\\{(?:" + HELFER + "|[^?{}'#]+\\?\\s*" + HELFER + "\\s*:\\s*'')\\}");

	/** Unmaskierte Ausgabe im Text, {@code [(…)]}. */
	private static final Pattern INLINE_UNMASKIERT = Pattern.compile("\\[\\(");

	/** Ein Link über {@code th:href} oder {@code data-th-href}, in beliebiger Schreibweise. */
	private static final Pattern HREF = Pattern.compile("(?:th:|data-th-)href\\s*=", Pattern.CASE_INSENSITIVE);

	/** Ein Ereignis-Attribut wie {@code th:onclick} oder {@code data-th-onload}, in beliebiger Schreibweise. */
	private static final Pattern EREIGNIS = Pattern.compile("(?:th:|data-th-)on[a-z]*\\s*=", Pattern.CASE_INSENSITIVE);

	/**
	 * Ein doppelter Unterstrich, der Beginn einer Vorverarbeitung {@code __…__}. Thymeleaf wertet jeden Ausdruck darin vor, auch Rechenausdrücke und
	 * Ausdrücke mit Leerzeichen, deshalb ist der doppelte Unterstrich selbst verboten.
	 */
	private static final Pattern VORVERARBEITUNG = Pattern.compile("__");

	/** Ein Attribut {@code th:attr}, {@code th:attrappend} oder {@code th:attrprepend} mit seinem Wert, in beliebiger Schreibweise. */
	private static final Pattern ATTR = Pattern.compile("(?:th:|data-th-)attr(?:append|prepend)?\\s*=\\s*" + WERT, Pattern.CASE_INSENSITIVE);

	/** Ein erlaubter Wert für {@code th:attr}: genau ein {@code rowspan} mit einem Ausdruck. */
	private static final Pattern ATTR_ERLAUBT = Pattern.compile("rowspan\\s*=\\s*\\$\\{[^{}]*\\}");


	/**
	 * Eine Vorlage mit ihrem Inhalt.
	 *
	 * @param pfad   Der Pfad der Datei, für Fundstellen in den Fehlermeldungen.
	 * @param inhalt Der Inhalt der Datei.
	 */
	private record Vorlage(Path pfad, String inhalt) {

		/**
		 * Gibt die Fundstelle in der Form "Pfad:Zeile" zurück.
		 *
		 * @param position Die Position im Inhalt.
		 *
		 * @return Die Fundstelle für eine Fehlermeldung.
		 */
		String fundstelle(final int position) {
			final long zeile = inhalt.substring(0, position).chars().filter(zeichen -> zeichen == '\n').count() + 1;
			return "%s:%d".formatted(VORLAGENVERZEICHNIS.relativize(pfad).toString().replace('\\', '/'), zeile);
		}
	}


	/**
	 * Liest alle HTML-Vorlagen des Moduls ein, Fragmente eingeschlossen.
	 *
	 * @return Die Vorlagen.
	 */
	private static List<Vorlage> vorlagen() {
		try (Stream<Path> pfade = Files.walk(VORLAGENVERZEICHNIS)) {
			return pfade.filter(pfad -> pfad.toString().endsWith(".html")).map(TestArchitekturVorlagenMaskierung::lies).toList();
		} catch (final IOException e) {
			throw new UncheckedIOException("Die Vorlagen des Moduls konnten nicht gelesen werden.", e);
		}
	}

	/**
	 * Liest eine Vorlage ein.
	 *
	 * @param pfad Der Pfad der Datei.
	 *
	 * @return Die Vorlage.
	 */
	private static Vorlage lies(final Path pfad) {
		try {
			return new Vorlage(pfad, Files.readString(pfad, StandardCharsets.UTF_8));
		} catch (final IOException e) {
			throw new UncheckedIOException("Die Vorlage %s konnte nicht gelesen werden.".formatted(pfad), e);
		}
	}

	/**
	 * Gibt an, ob ein Ausdruck in {@code th:utext} stehen darf.
	 *
	 * @param ausdruck Der Wert des Attributs.
	 *
	 * @return true, wenn der Ausdruck nur einen erlaubten Helfer aufruft, sonst false.
	 */
	private static boolean istErlaubt(final String ausdruck) {
		return ERLAUBT.matcher(ausdruck.strip()).matches();
	}

	/**
	 * Gibt an, ob ein Wert in {@code th:attr} stehen darf.
	 *
	 * @param wert Der Wert des Attributs.
	 *
	 * @return true, wenn der Wert nur {@code rowspan} setzt, sonst false.
	 */
	private static boolean istErlaubtesAttr(final String wert) {
		return ATTR_ERLAUBT.matcher(wert.strip()).matches();
	}

	/**
	 * Gibt den Wert eines gefundenen Attributs zurück, gleich in welcher Schreibweise er steht.
	 *
	 * @param matcher Der Matcher nach einem Treffer von {@link #UTEXT} oder {@link #ATTR}.
	 *
	 * @return Der Wert ohne Anführungszeichen.
	 */
	private static String wert(final Matcher matcher) {
		for (int gruppe = 1; gruppe <= 3; gruppe++) {
			if (matcher.group(gruppe) != null) {
				return matcher.group(gruppe);
			}
		}
		return "";
	}

	/**
	 * Sammelt alle Fundstellen eines Musters in den Vorlagen.
	 *
	 * @param muster Das gesuchte Muster.
	 *
	 * @return Die Fundstellen in der Form "Pfad:Zeile".
	 */
	private static List<String> fundstellen(final Pattern muster) {
		final List<String> funde = new ArrayList<>();
		for (final Vorlage vorlage : vorlagen()) {
			final Matcher matcher = muster.matcher(vorlage.inhalt());
			while (matcher.find()) {
				funde.add(vorlage.fundstelle(matcher.start()));
			}
		}
		return funde;
	}


	@Test
	void testDiePruefungFindetVorlagenUndAusdruecke() {
		// Ohne Treffer wäre jede folgende Prüfung grün, auch wenn der Pfad oder das Muster nicht mehr passt.
		assertTrue(Files.isRegularFile(VORLAGENVERZEICHNIS.resolve(Path.of("fragments", "reportPageHeaderFooter.html"))));
		assertFalse(fundstellen(UTEXT).isEmpty());
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"${#icon.get('external', 10)}",
		"${#icon.getExtern(10, schueler, VorlageParameter.get('mitExternerSchuleKuerzel'), ' ', '')}",
		"${#icon.getExtern(9, klasse.schueler()[i], false, ' ', '')}",
		"${mitSchuelerGeschlecht ? #icon.getGeschlecht(10, schueler) : ''}",
		"${#inline.css('css/' + namePageCSS)}"
	})
	void testHelferSindErlaubt(final String ausdruck) {
		assertTrue(istErlaubt(ausdruck), ausdruck);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"${schueler.nachname()}",
		"${schueler.nachname() + #icon.getExtern(9, schueler, false, ' ', '')}",
		"${#icon.get('external', 10) + schueler.nachname()}",
		"${#icon.get('external', 10)} + ${schueler.nachname()}",
		"${istExtern ? schueler.nachname() : ''}",
		"${istExtern ? #icon.get('external', 8) : schueler.nachname()}",
		"${#convert.toDateDE(schueler.geburtsdatum())}",
		"${#icon.getSrc('external', 'black')}",
		"${#icon.neu(schueler.nachname())}",
		"'<b>' + ${schueler.nachname()}"
	})
	void testDatenNebenOderStattEinesHelfersSindVerboten(final String ausdruck) {
		assertFalse(istErlaubt(ausdruck), ausdruck);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"<p th:utext=\"${x}\">", "<p TH:UTEXT=\"${x}\">", "<p Data-Th-Utext='${x}'>", "<p th:utext=${x}>", "<p th:utext = ${x} >"
	})
	void testUtextWirdInJederSchreibweiseErkannt(final String html) {
		assertTrue(UTEXT.matcher(html).find(), html);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"<a th:href=\"@{x}\">", "<a TH:HREF=\"@{x}\">", "<a Data-Th-Href=\"@{x}\">"
	})
	void testHrefWirdInJederSchreibweiseErkannt(final String html) {
		assertTrue(HREF.matcher(html).find(), html);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"<td th:onclick=\"${x}\">", "<td TH:ONLOAD=\"${x}\">", "<td Data-Th-Onerror='${x}'>"
	})
	void testEreignisWirdInJederSchreibweiseErkannt(final String html) {
		assertTrue(EREIGNIS.matcher(html).find(), html);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"<p th:text=\"__${x}__\">", "<p th:text=\"__*{x}__\">", "<p th:text=\"__#{x}__\">", "<p th:text=\"__1 + 2__\">",
		"<p th:text=\"__ ${x} __\">"
	})
	void testVorverarbeitungWirdErkannt(final String html) {
		assertTrue(VORVERARBEITUNG.matcher(html).find(), html);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"<td th:attr=\"rowspan=${x}\">", "<td TH:ATTRAPPEND=\"title=${x}\">", "<td data-th-attrprepend='title=${x}'>", "<td th:attr=onclick=${x}>"
	})
	void testAttrWirdInJederSchreibweiseErkannt(final String html) {
		assertTrue(ATTR.matcher(html).find(), html);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"<p th:utext=\"${x.y()}\">", "<p th:utext='${x.y()}'>", "<p th:utext=${x.y()}>", "<p th:utext=${x.y()}/>", "<p th:utext=${x.y()} class=\"a\">"
	})
	void testWertWirdInJederSchreibweiseGelesen(final String html) {
		final Matcher matcher = UTEXT.matcher(html);
		assertTrue(matcher.find(), html);
		assertTrue(wert(matcher).startsWith("${x.y()}"), html);
	}

	@Test
	void testAttrMitRowspanIstErlaubt() {
		assertTrue(istErlaubtesAttr("rowspan=${istAbi2030 ? 1 : 2}"));
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"onclick=${x}", "src=${x}", "style=${x}", "rowspan=${x},onclick=${y}", "rowspan=${x}, src=${y}"
	})
	void testAttrMitAnderenAttributenIstVerboten(final String wert) {
		assertFalse(istErlaubtesAttr(wert), wert);
	}

	@Test
	void testThUtextNurMitErlaubtenAusdruecken() {
		final List<String> verstoesse = new ArrayList<>();
		for (final Vorlage vorlage : vorlagen()) {
			final Matcher matcher = UTEXT.matcher(vorlage.inhalt());
			while (matcher.find()) {
				final String ausdruck = wert(matcher);
				if (!istErlaubt(ausdruck)) {
					verstoesse.add("%s: %s".formatted(vorlage.fundstelle(matcher.start()), ausdruck));
				}
			}
		}
		assertEquals(List.of(), verstoesse, "th:utext ist nur für #icon und #inline.css erlaubt. Daten gehören in th:text.");
	}

	@Test
	void testKeineUnmaskierteAusgabeImText() {
		assertEquals(List.of(), fundstellen(INLINE_UNMASKIERT), "[(…)] gibt unmaskiert aus. Daten gehören in th:text oder [[…]].");
	}

	@Test
	void testKeineLinksMitThHref() {
		assertEquals(List.of(), fundstellen(HREF), "th:href setzt einen anklickbaren Link ins PDF.");
	}

	@Test
	void testKeineEreignisAttribute() {
		assertEquals(List.of(), fundstellen(EREIGNIS), "Ereignis-Attribute wie th:onclick führen Daten als Code aus.");
	}

	@Test
	void testKeineVorverarbeitung() {
		assertEquals(List.of(), fundstellen(VORVERARBEITUNG), "__…__ wertet Daten erneut als Ausdruck aus.");
	}

	@Test
	void testThAttrNurFuerRowspan() {
		final List<String> verstoesse = new ArrayList<>();
		for (final Vorlage vorlage : vorlagen()) {
			final Matcher matcher = ATTR.matcher(vorlage.inhalt());
			while (matcher.find()) {
				final String wert = wert(matcher);
				if (!istErlaubtesAttr(wert)) {
					verstoesse.add("%s: %s".formatted(vorlage.fundstelle(matcher.start()), wert));
				}
			}
		}
		assertEquals(List.of(), verstoesse, "th:attr ist nur für rowspan erlaubt. Andere Attribute direkt mit th:… setzen.");
	}

}
