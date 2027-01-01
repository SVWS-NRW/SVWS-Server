package de.svws_nrw.core.abschluss.sek1;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.asd.data.schueler.VersetzungsvermerkKatalogEintrag;
import de.svws_nrw.asd.data.schule.SchulabschlussAllgemeinbildendKatalogEintrag;
import de.svws_nrw.asd.types.schueler.Versetzungsvermerk;
import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.Service;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.LogLevel;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Service enthält den gemeinsamen Ablauf der Versetzungs- und Abschlussberechnung eines Jahrgangs an den Schulformen, an denen
 * eine Versetzung erfolgt. Die Ergebnisse der einzelnen Prüfungen werden zu einem Gesamtergebnis zusammengefasst:
 *
 * In den Klassen 6 bis 8 wird die Versetzung geprüft, in der Klasse 9 zusätzlich der Erste Schulabschluss. Welche Prüfungen in der
 * Klasse 10 erfolgen, legt die jeweilige Schulform fest.
 */
public abstract class ServiceSek1Abschlussberechnung extends Service {

	/** Die Prüfungsordnung, welche der Berechnung zugrunde liegt */
	private static final @NotNull String PRUEFUNGSORDNUNG = "APO-SI05";

	/** Abschlussart: In dem Jahrgang wird kein Abschluss vergeben */
	private static final long ABSCHLUSSART_JAHRGANG_OHNE = 0;

	/** Abschlussart: Es wurde ein Abschluss erreicht */
	private static final long ABSCHLUSSART_ERREICHT = 1;

	/** Abschlussart: Es wurde kein Abschluss erreicht */
	private static final long ABSCHLUSSART_OHNE = 2;

	/** Abschlussart: Es wurde kein Abschluss erreicht, eine Nachprüfung ist aber möglich */
	private static final long ABSCHLUSSART_NACHPRUEFUNG = 3;

	/** Der ESA, wie er an der Schulform erworben wird, wenn nicht gesondert die Berechtigung zum Besuch der Klasse 10 Typ B festgestellt wird */
	private final @NotNull SchulabschlussAllgemeinbildend esaOhneBerechtigung;

	/**
	 * Erstellt einen neuen Service.
	 *
	 * @param esaOhneBerechtigung   der ESA, wie er an der Schulform erworben wird, wenn nicht gesondert die Berechtigung zum Besuch der
	 *                              Klasse 10 Typ B der Hauptschule festgestellt wird
	 */
	protected ServiceSek1Abschlussberechnung(final @NotNull SchulabschlussAllgemeinbildend esaOhneBerechtigung) {
		super();
		this.esaOhneBerechtigung = esaOhneBerechtigung;
	}


	/**
	 * Prüft, ob die Regeln der Schulform für den Bildungsgang des Schülers gelten.
	 *
	 * @param input   die Abschlussinformationen
	 *
	 * @return der Hinweis, warum die Regeln nicht anzuwenden sind, oder null, wenn diese gelten
	 */
	protected abstract String getHinweisBildungsgang(@NotNull AbschlussFaecher input);


	/**
	 * Prüft, ob in dem Jahrgang eine Versetzung stattfindet und die übergebenen Daten für die Berechnung geeignet sind. Ist dies nicht der
	 * Fall, so wird der Grund im Log angegeben.
	 *
	 * @param input   die Abschlussinformationen
	 *
	 * @return true, falls eine Berechnung möglich ist, ansonsten false
	 */
	protected abstract boolean istVersetzungBerechenbar(@NotNull AbschlussFaecher input);


	/**
	 * Führt die Prüfung der Versetzung am Ende der Klassen 6 bis 9 durch.
	 *
	 * @param input       die Abschlussinformationen
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)
	 *
	 * @return das Ergebnis
	 */
	protected abstract @NotNull AbschlussErgebnis berechneVersetzung(@NotNull AbschlussFaecher input, boolean mahnungen);


	/**
	 * Führt die Prüfung des Ersten Schulabschlusses am Ende der Klasse 9 durch, wenn keine Versetzung erfolgt.
	 *
	 * @param input   die Abschlussinformationen
	 *
	 * @return das Ergebnis
	 */
	protected abstract @NotNull AbschlussErgebnis berechneESA(@NotNull AbschlussFaecher input);


	/**
	 * Führt die Prüfungen in der Klasse 10 durch und trägt den Versetzungsvermerk, den Abschluss und die Nachprüfungsfächer in das
	 * Gesamtergebnis ein.
	 *
	 * @param input           die Abschlussinformationen
	 * @param istJahresende   gibt an, ob die Berechnung am Ende des Schuljahres erfolgt und somit Abschlüsse vergeben werden
	 * @param result          das Gesamtergebnis
	 */
	protected abstract void berechneAbschluesse10(@NotNull AbschlussFaecher input, boolean istJahresende, @NotNull Abschlussberechnung result);


	/**
	 * Gibt an, ob in der Klasse 10 nach den aktuellen Noten die Versetzungsanforderungen der Schulform erfüllt sind (§ 40 Abs. 5 APO-S I).
	 *
	 * @param input    die Abschlussinformationen
	 * @param result   das Gesamtergebnis nach der Berechnung in der Klasse 10
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	protected abstract boolean hatVersetzungsanforderungen10(@NotNull AbschlussFaecher input, @NotNull Abschlussberechnung result);


	/**
	 * Führt die Berechnung anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input              die Abschlussfächer
	 * @param mahnungen          gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)
	 * @param anzahlAbschnitte   die Anzahl der Abschnitte im Schuljahr
	 *
	 * @return das Gesamtergebnis der Berechnung
	 */
	public @NotNull Abschlussberechnung berechne(final @NotNull AbschlussFaecher input, final boolean mahnungen, final int anzahlAbschnitte) {
		final @NotNull Abschlussberechnung result = new Abschlussberechnung();
		result.daten.idSchueler = input.idSchueler;
		result.daten.pruefungsordnung = PRUEFUNGSORDNUNG;
		final String hinweis = getHinweisBildungsgang(input);
		final boolean istZieldifferent = (input.istZieldifferent != null) && input.istZieldifferent;
		if ((hinweis != null) || istZieldifferent) {
			logger.logLn(LogLevel.INFO, (hinweis != null) ? hinweis
					: "Bei zieldifferentem Unterricht findet keine Abschlussberechnung nach der APO-S I statt.");
			result.log.addAll(log.getStrings());
			return result;
		}
		if ("10".equals(input.jahrgang)) {
			berechneAbschluesse10(input, input.abschnitt >= anzahlAbschnitte, result);
		} else {
			berechneVersetzungUndESA(input, mahnungen, result);
		}
		if (result.istBerechnet && (input.abschnitt < anzahlAbschnitte)) {
			setErgebnisVorJahresende(input, anzahlAbschnitte, result);
		}
		result.log.addAll(log.getStrings());
		if (result.istBerechnet) {
			result.daten.npFaecher = getKuerzelSchule(input, result.daten.npFaecher);
			result.daten.textErgebnisPruefungsalgorithmus = getText(result.log);
		}
		return result;
	}


	/**
	 * Bestimmt zu den Fächern der Berechnung die Kürzel, unter denen sie an der Schule geführt werden.
	 *
	 * @param input     die Abschlussinformationen
	 * @param kuerzel   die in der Berechnung verwendeten Kürzel
	 *
	 * @return die Kürzel der Schule
	 */
	private static @NotNull List<String> getKuerzelSchule(final @NotNull AbschlussFaecher input, final @NotNull List<String> kuerzel) {
		final @NotNull List<String> result = new ArrayList<>();
		for (final @NotNull AbschlussFach fach : input.faecher) {
			if (kuerzel.contains(fach.kuerzel)) {
				result.add(Sek1AbschlussManager.getKuerzelSchule(fach));
			}
		}
		return result;
	}


	private static @NotNull String getText(final @NotNull List<String> zeilen) {
		final @NotNull StringBuilder sb = new StringBuilder();
		for (final String zeile : zeilen) {
			if (!sb.isEmpty()) {
				sb.append("\n");
			}
			sb.append(zeile);
		}
		return sb.toString();
	}


	private void berechneVersetzungUndESA(final @NotNull AbschlussFaecher input, final boolean mahnungen, final @NotNull Abschlussberechnung result) {
		if (!istVersetzungBerechenbar(input)) {
			return;
		}
		final @NotNull AbschlussErgebnis versetzung = berechneVersetzung(input, mahnungen);
		result.istBerechnet = true;
		setNachpruefungsfaecher(result, versetzung);
		result.daten.idVersetzungsvermerk = getIdVermerk(versetzung.erworben ? Versetzungsvermerk.VERSETZT : getVermerkNichtErreicht(versetzung), input.schuljahr);
		if (!"09".equals(input.jahrgang)) {
			result.daten.idAbschlussart = ABSCHLUSSART_JAHRGANG_OHNE;
			return;
		}

		// Klasse 9: Mit der Versetzung ist der ESA erworben, ansonsten ist dieser gesondert zu prüfen
		String abschluss = versetzung.erworben ? versetzung.abschluss : null;
		if (!versetzung.erworben) {
			final @NotNull AbschlussErgebnis esa = berechneESA(input);
			abschluss = esa.erworben ? esa.abschluss : null;
			if (result.daten.npFaecher.isEmpty()) {
				setNachpruefungsfaecher(result, esa);
			}
		}
		if (abschluss != null) {
			result.daten.idAbschluss = getIdAbschluss(SchulabschlussAllgemeinbildend.data().getWertByBezeichner(abschluss), input.schuljahr);
			result.daten.idAbschlussart = ABSCHLUSSART_ERREICHT;
		} else {
			result.daten.idAbschlussart = result.daten.npFaecher.isEmpty() ? ABSCHLUSSART_OHNE : ABSCHLUSSART_NACHPRUEFUNG;
		}
	}


	/**
	 * Vor dem Ende des Schuljahres werden weder Versetzungsvermerke noch Abschlüsse vergeben und auch keine Prognosen erstellt. Davon
	 * ausgenommen ist nur der ESA, wenn dieser zu Beginn der Klasse 10 noch nicht vorhanden ist: Er wird mit dem Halbjahreszeugnis
	 * erworben, wenn die Versetzungsanforderungen der Schulform erfüllt sind (§ 40 Abs. 5 APO-S I).
	 *
	 * @param input              die Abschlussinformationen
	 * @param anzahlAbschnitte   die Anzahl der Abschnitte im Schuljahr
	 * @param result             das Ergebnis der Berechnung nach den aktuellen Noten, welches angepasst wird
	 */
	private void setErgebnisVorJahresende(final @NotNull AbschlussFaecher input, final int anzahlAbschnitte, final @NotNull Abschlussberechnung result) {
		final boolean istErfuellt = "10".equals(input.jahrgang) && hatVersetzungsanforderungen10(input, result);
		final boolean istHalbjahreszeugnis = (2 * input.abschnitt == anzahlAbschnitte);
		result.daten.idVersetzungsvermerk = null;
		result.daten.npFaecher = new ArrayList<>();
		if (istHalbjahreszeugnis && istErfuellt && (getAbschlussBisher(input) == null)) {
			logger.logLn(LogLevel.INFO, "Ein bereits erworbener ESA ist nicht bekannt. Dieser wird mit dem Halbjahreszeugnis der Klasse 10 erworben, "
					+ "da die Versetzungsanforderungen erfüllt sind (§ 40 Abs. 5 APO-S I).");
			result.daten.idAbschluss = getIdAbschluss(esaOhneBerechtigung, input.schuljahr);
			result.daten.idAbschlussart = ABSCHLUSSART_ERREICHT;
			return;
		}
		logger.logLn(LogLevel.INFO, "Die Berechnung zeigt nur den Stand nach den aktuellen Noten, da vor dem Ende des Schuljahres keine Versetzung erfolgt "
				+ "und kein Abschluss vergeben wird.");
		result.daten.idAbschluss = null;
		result.daten.idAbschlussart = null;
	}


	/**
	 * Fasst die Ergebnisse der einzelnen Prüfungen in der Klasse 10 zusammen, wenn dort keine Versetzung erfolgt.
	 *
	 * @param input                 die Abschlussinformationen
	 * @param istJahresende         gibt an, ob die Berechnung am Ende des Schuljahres erfolgt und somit Abschlüsse vergeben werden
	 * @param istEESAFeststellbar   gibt an, ob die für den EESA erforderlichen Noten vorhanden sind
	 * @param eesa                  das Ergebnis für den EESA
	 * @param msa                   das Ergebnis für den MSA oder null, wenn dieser in dem Bildungsgang nicht erworben werden kann
	 * @param msaq                  das Ergebnis für die Berechtigung zum Besuch der gymnasialen Oberstufe oder null, wenn der MSA nicht erreicht ist
	 * @param result                das Gesamtergebnis
	 */
	protected void setErgebnis10(final @NotNull AbschlussFaecher input, final boolean istJahresende, final boolean istEESAFeststellbar,
			final @NotNull AbschlussErgebnis eesa, final AbschlussErgebnis msa, final AbschlussErgebnis msaq, final @NotNull Abschlussberechnung result) {
		if (msaq != null) {
			setAbschluss10(input, result, msaq.erworben ? SchulabschlussAllgemeinbildend.MSA_Q : SchulabschlussAllgemeinbildend.MSA);
			result.daten.idVersetzungsvermerk = getIdVermerk(Versetzungsvermerk.ABSCHLUSS, input.schuljahr);
			setNachpruefungsfaecher(result, msaq);
			return;
		}

		// Ohne MSA hängt das Ergebnis vom EESA ab
		if (istJahresende && !istEESAFeststellbar) {
			logger.logLn(LogLevel.INFO, "Es wird kein Ergebnis eingetragen, da " + ((msa == null) ? "" : "der MSA nicht erreicht ist und ")
					+ "der EESA nicht festgestellt werden kann.");
			result.istBerechnet = false;
			return;
		}

		if (msa != null) {
			setNachpruefungsfaecher(result, msa);
		}
		if (eesa.erworben) {
			setAbschluss10(input, result, SchulabschlussAllgemeinbildend.HA10);
			result.daten.idVersetzungsvermerk = getIdVermerk(Versetzungsvermerk.ABSCHLUSS, input.schuljahr);
			return;
		}
		if (result.daten.npFaecher.isEmpty()) {
			setNachpruefungsfaecher(result, eesa);
		}
		result.daten.idVersetzungsvermerk = getIdVermerk(
				result.daten.npFaecher.isEmpty() ? Versetzungsvermerk.NICHT_VERSETZT : Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG, input.schuljahr);
		setAbschluss10(input, result, null);
	}


	/**
	 * Setzt den in der Klasse 10 erreichten Abschluss. Ein höherer Abschluss, der bereits zuvor erworben wurde, bleibt zwar erhalten
	 * (§ 21 Abs. 4 APO-S I), wird aber nicht erneut eingetragen, sondern nur im Log angegeben. Dies betrifft auch den ESA, der in der Regel
	 * am Ende der Klasse 9 erworben wird.
	 *
	 * @param input       die Abschlussinformationen
	 * @param result      das Ergebnis, in welchem der Abschluss gesetzt wird
	 * @param abschluss   der aktuell erreichte Abschluss oder null, wenn weder der EESA noch der MSA erreicht wurde
	 */
	protected void setAbschluss10(final @NotNull AbschlussFaecher input, final @NotNull Abschlussberechnung result,
			final SchulabschlussAllgemeinbildend abschluss) {
		final SchulabschlussAllgemeinbildend bisher = getAbschlussBisher(input);
		if ((bisher != null) && ((abschluss == null) || (bisher.ordinal() > abschluss.ordinal()))) {
			logger.logLn(LogLevel.INFO, "Der bereits erworbene " + getBezeichnung(bisher)
					+ " bleibt erhalten (§ 21 Abs. 4 APO-S I) und wird nicht erneut eingetragen.");
		} else if (abschluss == null) {
			logger.logLn(LogLevel.INFO, "Ein bereits erworbener ESA ist nicht bekannt (§ 40 Abs. 5 APO-S I).");
		}
		if (abschluss != null) {
			result.daten.idAbschluss = getIdAbschluss(abschluss, input.schuljahr);
			result.daten.idAbschlussart = ABSCHLUSSART_ERREICHT;
			return;
		}
		result.daten.idAbschlussart = result.daten.npFaecher.isEmpty() ? ABSCHLUSSART_OHNE : ABSCHLUSSART_NACHPRUEFUNG;
	}


	private static @NotNull String getBezeichnung(final @NotNull SchulabschlussAllgemeinbildend abschluss) {
		if (abschluss.ordinal() < SchulabschlussAllgemeinbildend.HA10.ordinal()) {
			return "ESA";
		}
		if (abschluss.ordinal() < SchulabschlussAllgemeinbildend.MSA.ordinal()) {
			return "EESA";
		}
		return (abschluss == SchulabschlussAllgemeinbildend.MSA) ? "MSA" : "MSA mit der Berechtigung zum Besuch der gymnasialen Oberstufe";
	}


	/**
	 * Bestimmt den Abschluss der Sekundarstufe I, der bereits vor dem Lernabschnitt erworben wurde. Berechtigungen, die es an der
	 * Schulform nicht gibt, bleiben dabei unberücksichtigt.
	 *
	 * @param input   die Abschlussinformationen
	 *
	 * @return der Abschluss (ESA, EESA oder MSA mit seinen Berechtigungen) oder null, wenn keiner bekannt ist
	 */
	private SchulabschlussAllgemeinbildend getAbschlussBisher(final @NotNull AbschlussFaecher input) {
		final SchulabschlussAllgemeinbildend bisher = SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(input.idAbschlussBisher);
		if ((bisher == null) || (bisher.ordinal() < SchulabschlussAllgemeinbildend.HA9A.ordinal())
				|| (bisher.ordinal() > SchulabschlussAllgemeinbildend.MSA_Q1.ordinal())) {
			return null;
		}
		if (bisher.ordinal() < SchulabschlussAllgemeinbildend.HA10.ordinal()) {
			return (bisher == SchulabschlussAllgemeinbildend.HA9A) ? esaOhneBerechtigung : SchulabschlussAllgemeinbildend.HA9;
		}
		return (bisher == SchulabschlussAllgemeinbildend.HA10_Q) ? SchulabschlussAllgemeinbildend.HA10 : bisher;
	}


	/**
	 * Übernimmt die möglichen Nachprüfungsfächer in das Gesamtergebnis, sofern es welche gibt.
	 *
	 * @param result     das Gesamtergebnis
	 * @param ergebnis   das Ergebnis der einzelnen Prüfung
	 */
	protected static void setNachpruefungsfaecher(final @NotNull Abschlussberechnung result, final @NotNull AbschlussErgebnis ergebnis) {
		final List<String> npFaecher = ergebnis.npFaecher;
		if (npFaecher != null) {
			result.daten.npFaecher = npFaecher;
		}
	}


	private static @NotNull Versetzungsvermerk getVermerkNichtErreicht(final @NotNull AbschlussErgebnis versetzung) {
		return (versetzung.npFaecher == null) ? Versetzungsvermerk.NICHT_VERSETZT : Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG;
	}


	/**
	 * Bestimmt die ID des Versetzungsvermerks.
	 *
	 * @param vermerk     der Versetzungsvermerk
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die ID oder null, wenn der Vermerk in dem Schuljahr nicht gültig ist
	 */
	protected static Long getIdVermerk(final @NotNull Versetzungsvermerk vermerk, final int schuljahr) {
		final VersetzungsvermerkKatalogEintrag eintrag = vermerk.daten(schuljahr);
		return (eintrag == null) ? null : eintrag.id;
	}


	private static Long getIdAbschluss(final @NotNull SchulabschlussAllgemeinbildend abschluss, final int schuljahr) {
		final SchulabschlussAllgemeinbildendKatalogEintrag eintrag = abschluss.daten(schuljahr);
		return (eintrag == null) ? null : eintrag.id;
	}

}
