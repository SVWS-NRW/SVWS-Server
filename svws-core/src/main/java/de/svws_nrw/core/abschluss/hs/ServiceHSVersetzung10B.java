package de.svws_nrw.core.abschluss.hs;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.Service;
import de.svws_nrw.core.abschluss.AbschlussManager;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppen;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussManager;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Service prüft an der Hauptschule am Ende der Klasse 9 die Berechtigung zum Besuch der Klasse 10 Typ B und damit die Versetzung in
 * diese Klasse (§ 25 Abs. 3 APO-S I). Die Leistungen müssen in allen Fächern mindestens ausreichend sein und eine der folgenden Bedingungen
 * erfüllen:
 * <ul>
 *   <li>Deutsch, Mathematik und Englisch mindestens gut und zwei weitere Fächer mindestens befriedigend (Nr. 1),</li>
 *   <li>Deutsch, Mathematik und Englisch mindestens befriedigend und zwei weitere Fächer mindestens gut (Nr. 2) oder</li>
 *   <li>zwei der Fächer Deutsch, Mathematik und Englisch mindestens befriedigend und vier weitere Fächer mindestens gut (Nr. 3).</li>
 * </ul>
 * In Englisch oder Mathematik muss die dabei erforderliche Note in einem Erweiterungskurs erbracht worden sein (§ 25 Abs. 3 Satz 2).
 *
 * Der damit erworbene Erste Schulabschluss ist im Katalog als {@link SchulabschlussAllgemeinbildend#HA9} enthalten.
 *
 * Eine Nachprüfung ist möglich, wenn die Verbesserung von mangelhaft auf ausreichend in einem Fach zur Versetzung führt (§ 23 Abs. 1).
 */
public class ServiceHSVersetzung10B extends Service {

	/** Fächer mit einer mindestens guten Note */
	private static final @NotNull Predicate<AbschlussFach> gut = (final @NotNull AbschlussFach f) -> f.note < 3;

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceHSVersetzung10B() {
		// leer
	}


	/**
	 * Prüft die Anforderungen mit den angegebenen Fächern. Die Fächer werden nicht verändert.
	 *
	 * @param faecher   die Fächer
	 * @param logger    der Logger
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	private static boolean istErreicht(final @NotNull List<AbschlussFach> faecher, final @NotNull Logger logger) {
		final @NotNull Sek1AbschlussFaecherGruppen gruppen = new Sek1AbschlussFaecherGruppen(faecher, HSAbschlussManager.FAECHER_DME);
		gruppen.fg2.entferneFaecher(Sek1AbschlussManager.lernbereichsnote);
		logger.logLn(LogLevel.DEBUG, " -> FG1: Fächer " + gruppen.fg1.toString());
		logger.logLn(LogLevel.DEBUG, " -> FG2: Fächer " + gruppen.fg2.toString());

		final int defizite = gruppen.fg1.getFaecherAnzahl(Sek1AbschlussManager.defizit) + gruppen.fg2.getFaecherAnzahl(Sek1AbschlussManager.defizit);
		if (defizite > 0) {
			logger.logLn(LogLevel.INFO, " -> nicht alle Leistungen sind mindestens ausreichend (§ 25 Abs. 3 Satz 1)");
			return false;
		}
		final AbschlussFach erweiterungskursBefriedigend = gruppen.fg1.getFach(
				(final @NotNull AbschlussFach f) -> HSAbschlussManager.erweiterungskurs.test(f) && Sek1AbschlussManager.ausgleich.test(f));
		if (erweiterungskursBefriedigend == null) {
			logger.logLn(LogLevel.INFO, " -> weder in Englisch noch in Mathematik eine mindestens befriedigende Leistung im Erweiterungskurs (§ 25 Abs. 3 Satz 2)");
			return false;
		}
		final AbschlussFach erweiterungskursGut = gruppen.fg1.getFach(
				(final @NotNull AbschlussFach f) -> HSAbschlussManager.erweiterungskurs.test(f) && gut.test(f));

		final int gutFG1 = gruppen.fg1.getFaecherAnzahl(gut);
		final int befriedigendFG1 = gruppen.fg1.getFaecherAnzahl(Sek1AbschlussManager.ausgleich);
		final int gutFG2 = gruppen.fg2.getFaecherAnzahl(gut);
		final int befriedigendFG2 = gruppen.fg2.getFaecherAnzahl(Sek1AbschlussManager.ausgleich);
		if ((gutFG1 == 3) && (befriedigendFG2 >= 2) && (erweiterungskursGut != null)) {
			logger.logLn(LogLevel.INFO, " -> D, M, E mindestens gut und zwei weitere Fächer mindestens befriedigend (§ 25 Abs. 3 Nr. 1)");
			return true;
		}
		if ((befriedigendFG1 == 3) && (gutFG2 >= 2)) {
			logger.logLn(LogLevel.INFO, " -> D, M, E mindestens befriedigend und zwei weitere Fächer mindestens gut (§ 25 Abs. 3 Nr. 2)");
			return true;
		}
		if ((befriedigendFG1 >= 2) && (gutFG2 >= 4)) {
			logger.logLn(LogLevel.INFO, " -> zwei der Fächer D, M, E mindestens befriedigend und vier weitere Fächer mindestens gut (§ 25 Abs. 3 Nr. 3)");
			return true;
		}
		logger.logLn(LogLevel.INFO, " -> keine der Bedingungen nach § 25 Abs. 3 Nr. 1 bis 3 erfüllt: D, M, E mindestens gut " + gutFG1
				+ ", mindestens befriedigend " + befriedigendFG1 + "; weitere Fächer mindestens gut " + gutFG2 + ", mindestens befriedigend " + befriedigendFG2);
		return false;
	}


	/**
	 * Prüft, ob die Berechtigung nur deshalb nicht festgestellt werden kann, weil in Englisch und Mathematik weder ein Grund- noch ein
	 * Erweiterungskurs angegeben ist. Dies betrifft Schulen mit einer anderen Unterrichtsorganisation (§ 14 Abs. 2 Satz 2 APO-S I). Dafür
	 * werden die Anforderungen so geprüft, als wären die Noten in beiden Fächern in einem Erweiterungskurs erbracht worden.
	 *
	 * @param faecher   die Fächer
	 *
	 * @return true, falls die Angabe der Kursart fehlt und die Noten in einem Erweiterungskurs ausreichen würden
	 */
	private static boolean fehltKursart(final @NotNull List<AbschlussFach> faecher) {
		final @NotNull List<AbschlussFach> angenommen = new ArrayList<>();
		for (final @NotNull AbschlussFach fach : faecher) {
			if (HSAbschlussManager.grundkurs.test(fach) || HSAbschlussManager.erweiterungskurs.test(fach)) {
				return false;
			}
			final @NotNull AbschlussFach kopie = Sek1AbschlussManager.kopiere(fach, fach.note);
			if ("E".equals(fach.kuerzel) || "M".equals(fach.kuerzel)) {
				kopie.kursart = HSAbschlussManager.KURSART_ERWEITERUNGSKURS;
			}
			angenommen.add(kopie);
		}
		return istErreicht(angenommen, new Logger());
	}


	/**
	 * Führt die Prüfung anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input    die Abschlussfächer
	 *
	 * @return das Ergebnis, erworben gibt dabei an, ob die Berechtigung zum Besuch der Klasse 10 Typ B vorliegt
	 */
	public @NotNull AbschlussErgebnis berechne(final @NotNull AbschlussFaecher input) {
		logger.logLn(LogLevel.INFO, "Prüfe Berechtigung zum Besuch der Klasse 10 Typ B (§ 25 Abs. 3 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if (!HSAbschlussManager.pruefeFaecher(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (istErreicht(input.faecher, logger)) {
			logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			logger.logLn(LogLevel.INFO, " => versetzt in die Klasse 10 Typ B: APO-S I § 25 (3), damit ist auch der ESA erworben: APO-S I § 40 (2)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9, true);
		}
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => keine Berechtigung zum Besuch der Klasse 10 Typ B");
		if (fehltKursart(input.faecher)) {
			logger.logLn(LogLevel.INFO, " -> Hinweis: In Englisch und Mathematik ist weder ein Grundkurs (G_H) noch ein Erweiterungskurs (E_H) angegeben. "
					+ "Die Berechtigung lässt sich daher nicht feststellen, mit den Noten in einem Erweiterungskurs wäre sie erreicht (§ 25 Abs. 3).");
		}
		final @NotNull List<String> npFaecher = Sek1AbschlussManager.getNachpruefungsfaecher(input.faecher,
				(final @NotNull AbschlussFach f) -> Sek1AbschlussManager.mangelhaft.test(f) && !Sek1AbschlussManager.lernbereichsnote.test(f),
				(final @NotNull List<AbschlussFach> verbessert) -> istErreicht(verbessert, new Logger()));
		return Sek1AbschlussManager.getErgebnisNichtErreicht(null, input.faecher, npFaecher, logger);
	}

}
