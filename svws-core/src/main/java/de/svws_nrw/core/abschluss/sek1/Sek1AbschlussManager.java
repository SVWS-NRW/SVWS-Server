package de.svws_nrw.core.abschluss.sek1;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.abschluss.AbschlussManager;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse stellt gemeinsame Hilfsmethoden für die Abschlussberechnung in der Sekundarstufe I zur Verfügung, die nicht von der
 * Schulform abhängen.
 */
public final class Sek1AbschlussManager {

	/** Die Fächer der zentralen Prüfungen in Klasse 10. In diesen ist keine Nachprüfung möglich (§ 44 Abs. 3 Nr. 1 APO-S I). */
	public static final @NotNull List<String> FAECHER_ZP10 = Arrays.asList("D", "M", "E");

	/** Die Kürzel der Fächer, welche beim EESA durch die Lernbereichsnote Naturwissenschaften ersetzt werden */
	private static final @NotNull List<String> FAECHER_LBNW = Arrays.asList("BI", "CH", "PH");

	/** Die Kürzel der Fächer, welche beim EESA durch die Lernbereichsnote Gesellschaftslehre ersetzt werden */
	private static final @NotNull List<String> FAECHER_LBAL = Arrays.asList("GE", "EK", "PK", "PÖ", "WP", "WW");

	/** Die Kürzel der Fächer Wirtschaft und Arbeitswelt, welche an der Realschule nur im Wahlpflichtunterricht angeboten werden (§ 15 Abs. 2 APO-S I) */
	private static final @NotNull List<String> FAECHER_WIRTSCHAFT_ARBEITSWELT = Arrays.asList("WX", "WY", "WZ");

	/** Die Zeichenkette, welche zum Trennen von Teilen des Logs verwendet wird. */
	public static final @NotNull String LOG_SEPERATOR = "______________________________";

	/** Fächer mit einer nicht ausreichenden Note */
	public static final @NotNull Predicate<AbschlussFach> defizit = (final @NotNull AbschlussFach f) -> f.note > 4;

	/** Fächer mit der Note mangelhaft */
	public static final @NotNull Predicate<AbschlussFach> mangelhaft = (final @NotNull AbschlussFach f) -> f.note == 5;

	/** Fächer mit der Note ungenügend */
	public static final @NotNull Predicate<AbschlussFach> ungenuegend = (final @NotNull AbschlussFach f) -> f.note == 6;

	/** Fächer mit einer mindestens befriedigenden Note, welche ein Defizit ausgleichen können */
	public static final @NotNull Predicate<AbschlussFach> ausgleich = (final @NotNull AbschlussFach f) -> f.note < 4;

	/** Nicht ausreichende Leistungen, die weder gemahnt wurden noch bereits im Halbjahreszeugnis standen (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG) */
	public static final @NotNull Predicate<AbschlussFach> nichtGemahntesDefizit = (final @NotNull AbschlussFach f) -> (f.note > 4)
			&& (f.istGemahnt != null) && !f.istGemahnt && ((f.noteHalbjahr == null) || (f.noteHalbjahr < 5));

	/** Nicht gemahnte, aber bereits im Halbjahreszeugnis nicht ausreichende Leistungen (§ 7 Abs. 3 APO-S I) */
	public static final @NotNull Predicate<AbschlussFach> defizitSeitHalbjahr = (final @NotNull AbschlussFach f) -> (f.note > 4)
			&& (f.istGemahnt != null) && !f.istGemahnt && (f.noteHalbjahr != null) && (f.noteHalbjahr > 4);

	/** Fremdsprachen außer Englisch, sie bleiben bei ESA und EESA unberücksichtigt */
	public static final @NotNull Predicate<AbschlussFach> weitereFremdsprache = (final @NotNull AbschlussFach f) -> (f.istFremdsprache != null)
			&& f.istFremdsprache && !"E".equals(f.kuerzel);

	/** Fächer des Lernbereichs Naturwissenschaften */
	public static final @NotNull Predicate<AbschlussFach> lernbereichNW = (final @NotNull AbschlussFach f) -> FAECHER_LBNW.contains(f.kuerzel);

	/** Fächer des Lernbereichs Gesellschaftslehre. Fächer mit einer Kursart des Wahlpflichtunterrichts gehören nicht dazu. */
	public static final @NotNull Predicate<AbschlussFach> lernbereichAL = (final @NotNull AbschlussFach f) -> FAECHER_LBAL.contains(f.kuerzel)
			&& ((f.kursart == null) || !f.kursart.startsWith("WP"));

	/** Lernbereichsnoten, diese werden nur beim EESA berücksichtigt */
	public static final @NotNull Predicate<AbschlussFach> lernbereichsnote = (final @NotNull AbschlussFach f) -> "LBNW".equals(f.kuerzel)
			|| "LBAL".equals(f.kuerzel);

	private Sek1AbschlussManager() {
		throw new IllegalStateException("Instantiation not allowed");
	}


	/**
	 * Erstellt eine Kopie des Faches mit der angegebenen Note.
	 *
	 * @param fach   das Fach
	 * @param note   die Note der Kopie
	 *
	 * @return die Kopie
	 */
	public static @NotNull AbschlussFach kopiere(final @NotNull AbschlussFach fach, final int note) {
		final @NotNull AbschlussFach kopie = new AbschlussFach();
		kopie.kuerzel = fach.kuerzel;
		kopie.kuerzelSchule = fach.kuerzelSchule;
		kopie.kuerzelStatistik = fach.kuerzelStatistik;
		kopie.bezeichnung = fach.bezeichnung;
		kopie.note = note;
		kopie.istFremdsprache = fach.istFremdsprache;
		kopie.positionSprachenfolge = fach.positionSprachenfolge;
		kopie.kursart = fach.kursart;
		kopie.istGemahnt = fach.istGemahnt;
		kopie.noteHalbjahr = fach.noteHalbjahr;
		return kopie;
	}


	/**
	 * Gibt das Kürzel zurück, unter dem das Fach an der Schule geführt wird.
	 *
	 * @param fach   das Fach
	 *
	 * @return das Kürzel der Schule bzw. das in der Berechnung verwendete Kürzel, wenn keines angegeben ist
	 */
	public static @NotNull String getKuerzelSchule(final @NotNull AbschlussFach fach) {
		return ((fach.kuerzelSchule == null) || fach.kuerzelSchule.isBlank()) ? fach.kuerzel : fach.kuerzelSchule;
	}


	/**
	 * Gibt das Kürzel für die Ausgabe im Log zurück. Weicht das in der Berechnung verwendete Kürzel von dem Kürzel der Schule ab, so
	 * wird es in Klammern ergänzt, z.B. F (WP1).
	 *
	 * @param fach   das Fach
	 *
	 * @return der Text für das Log
	 */
	public static @NotNull String getKuerzelLog(final @NotNull AbschlussFach fach) {
		final @NotNull String kuerzelSchule = getKuerzelSchule(fach);
		return kuerzelSchule.equals(fach.kuerzel) ? fach.kuerzel : (kuerzelSchule + " (" + fach.kuerzel + ")");
	}


	/**
	 * Prüft, ob die übergebenen Daten für eine Berechnung geeignet sind: Jedes Fach muss ein eindeutiges Kürzel und eine
	 * Note von 1 bis 6 haben und die Pflichtfächer müssen vorhanden sein. Ein Fehler wird im Log ausgegeben.
	 *
	 * @param input            die Abschlussfächer
	 * @param pflichtfaecher   die Kürzel der Fächer, die vorhanden sein müssen
	 * @param logger           der Logger
	 *
	 * @return true, falls die Daten für eine Berechnung geeignet sind, ansonsten false
	 */
	public static boolean pruefeFaecher(final @NotNull AbschlussFaecher input, final @NotNull List<String> pflichtfaecher,
			final @NotNull Logger logger) {
		if (input.faecher == null) {
			return fehler(logger, "Es wurden keine Fächer zur Abschlussprüfung übergeben.");
		}
		final @NotNull HashSet<String> kuerzel = new HashSet<>();
		for (final AbschlussFach fach : input.faecher) {
			if ((fach == null) || (fach.kuerzel == null) || fach.kuerzel.isBlank()) {
				return fehler(logger, "Es wurde ein Fach ohne Kürzel zur Abschlussprüfung übergeben.");
			}
			if ((fach.note < 1) || (fach.note > 6)) {
				return fehler(logger, "Das Fach " + getKuerzelLog(fach) + " hat keine gültige Note.");
			}
			if (!kuerzel.add(fach.kuerzel)) {
				return fehler(logger, "Das Fach " + getKuerzelLog(fach) + " wurde mehrfach zur Abschlussprüfung übergeben. Dies ist nicht zulässig.");
			}
		}
		for (final @NotNull String pflichtfach : pflichtfaecher) {
			if (!kuerzel.contains(pflichtfach)) {
				return fehler(logger, "WP1".equals(pflichtfach)
						? ("Es wurde keine Note für das Fach des Wahlpflichtunterrichts (WP1) gefunden." + getHinweisKursartWahlpflicht(input.faecher))
						: ("Es wurde keine Note für das Fach " + pflichtfach + " gefunden."));
			}
		}
		return true;
	}


	/**
	 * Erstellt den Hinweis auf Fächer, die dem Wahlpflichtunterricht zuzuordnen sind, aber nicht die passende Kursart haben.
	 *
	 * @param faecher   die Fächer
	 *
	 * @return der Hinweis, leer, falls es keine solchen Fächer gibt
	 */
	private static @NotNull String getHinweisKursartWahlpflicht(final @NotNull List<AbschlussFach> faecher) {
		final @NotNull StringBuilder sb = new StringBuilder();
		for (final @NotNull AbschlussFach fach : faecher) {
			if (FAECHER_WIRTSCHAFT_ARBEITSWELT.contains(fach.kuerzel)) {
				sb.append(" Das Fach " + getKuerzelLog(fach) + " hat " + (((fach.kursart == null) || fach.kursart.isBlank()) ? "keine Kursart" : ("die Kursart " + fach.kursart))
						+ ", erwartet wird eine Kursart, die mit WP1 beginnt.");
			}
		}
		return sb.toString();
	}


	private static boolean fehler(final @NotNull Logger logger, final @NotNull String meldung) {
		logger.logLn(LogLevel.DEBUG, LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => Fehler: " + meldung);
		return false;
	}


	/**
	 * Bestimmt die Fächer, in welchen eine Verbesserung um eine Notenstufe durch eine Nachprüfung zum Erfolg führt. In einem mit
	 * ungenügend bewerteten Fach ist keine Nachprüfung möglich (VV 44.3), dies muss der Filter berücksichtigen.
	 *
	 * @param faecher       die Fächer
	 * @param kandidaten    der Filter für die Fächer, in denen eine Nachprüfung zulässig ist
	 * @param istErreicht   prüft, ob mit den Fächern das Ziel erreicht ist
	 *
	 * @return die Kürzel der möglichen Nachprüfungsfächer
	 */
	public static @NotNull List<String> getNachpruefungsfaecher(final @NotNull List<AbschlussFach> faecher,
			final @NotNull Predicate<AbschlussFach> kandidaten, final @NotNull Predicate<List<AbschlussFach>> istErreicht) {
		final @NotNull List<String> result = new ArrayList<>();
		for (final @NotNull AbschlussFach kandidat : faecher) {
			if (!kandidaten.test(kandidat)) {
				continue;
			}
			final @NotNull List<AbschlussFach> verbessert = new ArrayList<>();
			for (final @NotNull AbschlussFach fach : faecher) {
				verbessert.add(kopiere(fach, fach.kuerzel.equals(kandidat.kuerzel) ? (fach.note - 1) : fach.note));
			}
			if (istErreicht.test(verbessert)) {
				result.add(kandidat.kuerzel);
			}
		}
		return result;
	}


	/**
	 * Bestimmt die möglichen Nachprüfungsfächer in der Klasse 10. In den Fächern der zentralen Prüfungen ist keine Nachprüfung möglich
	 * (§ 44 Abs. 3 Nr. 1 APO-S I). Scheitert eine Nachprüfung nur daran, so wird dies im Log ausgegeben.
	 *
	 * @param faecher       die Fächer
	 * @param kandidaten    der Filter für die Fächer, deren Note durch eine Nachprüfung verbessert werden kann
	 * @param istErreicht   prüft, ob mit den Fächern das Ziel erreicht ist
	 * @param logger        der Logger
	 *
	 * @return die Kürzel der möglichen Nachprüfungsfächer
	 */
	public static @NotNull List<String> getNachpruefungsfaecher10(final @NotNull List<AbschlussFach> faecher, final @NotNull Predicate<AbschlussFach> kandidaten,
			final @NotNull Predicate<List<AbschlussFach>> istErreicht, final @NotNull Logger logger) {
		final @NotNull List<String> result = new ArrayList<>();
		for (final @NotNull String kuerzel : getNachpruefungsfaecher(faecher, kandidaten, istErreicht)) {
			if (FAECHER_ZP10.contains(kuerzel)) {
				logger.logLn(LogLevel.INFO, " -> In " + kuerzel + " ist keine Nachprüfung möglich, da es ein Fach der zentralen Prüfungen ist (§ 44 Abs. 3 Nr. 1)");
			} else {
				result.add(kuerzel);
			}
		}
		return result;
	}


	/**
	 * Erzeugt das Ergebnis für einen nicht erreichten Abschluss und gibt die Nachprüfungsmöglichkeiten im Log aus.
	 *
	 * @param abschluss    der Abschluss oder null bei einer Versetzung
	 * @param faecher      die Fächer
	 * @param npFaecher    die Kürzel der möglichen Nachprüfungsfächer
	 * @param logger       der Logger
	 *
	 * @return das Ergebnis
	 */
	public static @NotNull AbschlussErgebnis getErgebnisNichtErreicht(final SchulabschlussAllgemeinbildend abschluss, final @NotNull List<AbschlussFach> faecher,
			final @NotNull List<String> npFaecher, final @NotNull Logger logger) {
		final @NotNull AbschlussErgebnis ergebnis = AbschlussManager.getErgebnisNachpruefung(abschluss, npFaecher);
		if (AbschlussManager.hatNachpruefungsmoeglichkeit(ergebnis)) {
			logger.logLn(LogLevel.INFO, " -> Nachprüfungsmöglichkeit(en) in "
					+ new Sek1AbschlussFaecherGruppe(faecher, npFaecher, null).getKuerzelListe((final @NotNull AbschlussFach f) -> true));
		} else {
			logger.logLn(LogLevel.INFO, " -> KEINE Nachprüfungsmöglichkeiten!");
		}
		return ergebnis;
	}

}
