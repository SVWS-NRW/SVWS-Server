package de.svws_nrw.core.abschluss.gy;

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
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Service prüft die Voraussetzungen, unter denen ein Schüler am Ende der Klasse 10 am Gymnasium zum Besuch der Qualifikationsphase
 * zugelassen werden kann (§ 43 Abs. 3 Satz 3 APO-S I):
 * <ul>
 *   <li>Deutsch, Mathematik sowie die erste und zweite Fremdsprache sind mindestens gut,</li>
 *   <li>je ein Fach der Lernbereiche Gesellschaftslehre und Naturwissenschaften ist mindestens gut und</li>
 *   <li>die übrigen Fächer sind überwiegend, d.h. zu mehr als der Hälfte, mindestens gut. Dazu gehören auch die anderen Fächer der
 *       beiden Lernbereiche.</li>
 * </ul>
 * Die Zulassung erfolgt durch Beschluss der Versetzungskonferenz. Das Ergebnis ist daher nur ein Hinweis für diese.
 */
public class ServiceGYZulassungQ1 extends Service {

	/** Fächer mit einer mindestens guten Note */
	private static final @NotNull Predicate<AbschlussFach> gut = (final @NotNull AbschlussFach f) -> f.note < 3;

	/** Fächer, deren Note schlechter als gut ist */
	private static final @NotNull Predicate<AbschlussFach> nichtGut = (final @NotNull AbschlussFach f) -> f.note > 2;

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceGYZulassungQ1() {
		// leer
	}


	private @NotNull AbschlussErgebnis getErgebnis(final boolean istErfuellt) {
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, istErfuellt
				? " => Die Voraussetzungen sind erfüllt. Über die Zulassung beschließt die Versetzungskonferenz: APO-S I § 43 (3)"
				: " => Die Voraussetzungen sind nicht erfüllt.");
		return AbschlussManager.getErgebnis(istErfuellt ? SchulabschlussAllgemeinbildend.MSA_Q1 : null, istErfuellt);
	}


	/**
	 * Führt die Prüfung der Voraussetzungen anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input   die Abschlussfächer
	 *
	 * @return das Ergebnis, erworben gibt dabei an, ob die Voraussetzungen erfüllt sind
	 */
	public @NotNull AbschlussErgebnis berechne(final @NotNull AbschlussFaecher input) {
		logger.logLn(LogLevel.INFO, "Prüfe Voraussetzungen für die Zulassung zur Qualifikationsphase (Klasse 10, § 43 Abs. 3 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if (!GYAbschlussManager.pruefeFaecher(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		final @NotNull Sek1AbschlussFaecherGruppen gruppen = new Sek1AbschlussFaecherGruppen(input.faecher, GYAbschlussManager.getFaecherFG1(input.faecher));
		if (gruppen.fg1.getFaecherAnzahl(nichtGut) > 0) {
			logger.logLn(LogLevel.INFO, " -> D, M und die erste und zweite Fremdsprache müssen mindestens gut sein, dies fehlt in "
					+ gruppen.fg1.getKuerzelListe(nichtGut));
			return getErgebnis(false);
		}
		final AbschlussFach fachGL = gruppen.fg2.getFach((final @NotNull AbschlussFach f) -> Sek1AbschlussManager.lernbereichAL.test(f) && gut.test(f));
		final AbschlussFach fachNW = gruppen.fg2.getFach((final @NotNull AbschlussFach f) -> Sek1AbschlussManager.lernbereichNW.test(f) && gut.test(f));
		if ((fachGL == null) || (fachNW == null)) {
			logger.logLn(LogLevel.INFO, " -> kein mindestens gutes Fach im Lernbereich "
					+ ((fachGL == null) ? "Gesellschaftslehre" : "Naturwissenschaften"));
			return getErgebnis(false);
		}
		final @NotNull List<AbschlussFach> uebrige = new ArrayList<>();
		int anzahlGut = 0;
		for (final @NotNull AbschlussFach fach : gruppen.fg2.getFaecher((final @NotNull AbschlussFach f) -> !Sek1AbschlussManager.lernbereichsnote.test(f)
				&& !f.kuerzel.equals(fachGL.kuerzel) && !f.kuerzel.equals(fachNW.kuerzel))) {
			uebrige.add(fach);
			if (gut.test(fach)) {
				anzahlGut++;
			}
		}
		logger.logLn(LogLevel.INFO, " -> " + anzahlGut + " von " + uebrige.size() + " übrigen Fächern sind mindestens gut");
		return getErgebnis(uebrige.isEmpty() || ((2 * anzahlGut) > uebrige.size()));
	}

}
