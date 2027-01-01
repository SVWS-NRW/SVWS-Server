package de.svws_nrw.core.abschluss.hs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.Service;
import de.svws_nrw.core.abschluss.AbschlussManager;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppe;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppen;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussManager;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussRegeln;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Service prüft die Versetzung an der Hauptschule am Ende der Klassen 6 bis 9 (§§ 22, 25 Abs. 1 und 2 APO-S I). Am Ende der Klasse 9
 * ist dies die Versetzung in die Klasse 10 Typ A. Die Versetzung in die Klasse 10 Typ B prüft {@link ServiceHSVersetzung10B}.
 *
 * Die Fächergruppe 1 besteht am Ende der Klassen 6 und 7 aus Deutsch, Mathematik und Englisch, am Ende der Klassen 8 und 9 nur aus Deutsch
 * und Mathematik (§ 25 Abs. 2). Mit der Versetzung am Ende der Klasse 9 wird der Erste Schulabschluss erworben (§ 40 Abs. 2). Dabei gilt
 * nach der VV 40.2:
 * <ul>
 *   <li>Leistungen in Erweiterungskursen in Englisch und Mathematik werden um eine Notenstufe besser gewertet.</li>
 *   <li>Andere Fremdsprachen als Englisch bleiben unberücksichtigt.</li>
 * </ul>
 * Eine Nachprüfung ist erst ab der Klasse 7 möglich (§ 23), nicht aber in Fächern mit der Note ungenügend.
 *
 * Nicht gemahnte Leistungen (§ 7 Abs. 4, § 50 Abs. 4 SchulG): Am Ende der Klassen 6 bis 8 bleibt eine nicht gemahnte, nicht
 * ausreichende Leistung in einem Fach unberücksichtigt. Am Ende der Klasse 9 zählt sie, da mit der Versetzung ein Abschluss
 * verbunden ist (§ 7 Abs. 4 Satz 3).
 */
public class ServiceHSVersetzung extends Service {

	/** Die Jahrgänge, an deren Ende eine Versetzung stattfindet */
	private static final @NotNull List<String> JAHRGAENGE = Arrays.asList("06", "07", "08", "09");

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceHSVersetzung() {
		// leer
	}


	/**
	 * Wendet die Regelungen für den Ersten Schulabschluss an der Hauptschule an (VV 40.2). Die übergebenen Fächer werden nicht verändert.
	 *
	 * @param faecher   die Fächer
	 * @param logger    der Logger
	 *
	 * @return die Fächer mit den gewerteten Noten
	 */
	private static @NotNull List<AbschlussFach> getFaecherESA(final @NotNull List<AbschlussFach> faecher, final @NotNull Logger logger) {
		final @NotNull List<AbschlussFach> result = new ArrayList<>();
		for (final @NotNull AbschlussFach fach : faecher) {
			if (Sek1AbschlussManager.weitereFremdsprache.test(fach)) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": weitere Fremdsprache, wird nicht gewertet (VV 40.2)");
				continue;
			}
			final boolean istBesserGewertet = HSAbschlussManager.erweiterungskurs.test(fach) && (fach.note > 1);
			if (istBesserGewertet) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": Note " + fach.note + " im Erweiterungskurs wird als "
						+ (fach.note - 1) + " gewertet (VV 40.2)");
			}
			result.add(Sek1AbschlussManager.kopiere(fach, istBesserGewertet ? (fach.note - 1) : fach.note));
		}
		return result;
	}


	/**
	 * Prüft die Versetzung mit den angegebenen Fächern. Die Fächer werden nicht verändert.
	 *
	 * @param faecher     die Fächer
	 * @param jahrgang    der Jahrgang
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können
	 * @param logger      der Logger
	 *
	 * @return true, falls die Versetzungsanforderungen erfüllt sind, ansonsten false
	 */
	private static boolean istVersetzt(final @NotNull List<AbschlussFach> faecher, final @NotNull String jahrgang, final boolean mahnungen,
			final @NotNull Logger logger) {
		final boolean istKlasse9 = "09".equals(jahrgang);
		final @NotNull List<String> kuerzelFG1 = HSAbschlussManager.getFaecherFG1(jahrgang, null);
		final @NotNull List<AbschlussFach> gewertet = istKlasse9 ? getFaecherESA(faecher, logger) : faecher;
		final @NotNull List<AbschlussFach> gemahnt = !mahnungen ? gewertet
				: Sek1AbschlussRegeln.beruecksichtigeMahnungen(gewertet, kuerzelFG1, istKlasse9,
						(final @NotNull List<AbschlussFach> angepasst) -> Sek1AbschlussRegeln.pruefeAnforderungenHauptschule(
								new Sek1AbschlussFaecherGruppen(angepasst, kuerzelFG1), new Logger()), logger);
		return Sek1AbschlussRegeln.pruefeAnforderungenHauptschule(new Sek1AbschlussFaecherGruppen(gemahnt, kuerzelFG1), logger);
	}


	/**
	 * Prüft, ob in dem Jahrgang eine Versetzung stattfindet und die übergebenen Daten für die Berechnung geeignet sind.
	 *
	 * @param input    die Abschlussfächer
	 * @param logger   der Logger
	 *
	 * @return true, falls eine Berechnung möglich ist, ansonsten false
	 */
	public static boolean istBerechenbar(final @NotNull AbschlussFaecher input, final @NotNull Logger logger) {
		if (!JAHRGAENGE.contains(input.jahrgang)) {
			logger.logLn(LogLevel.INFO, " => Fehler: In dem Jahrgang " + input.jahrgang + " findet an der Hauptschule keine Versetzung statt.");
			return false;
		}
		return HSAbschlussManager.pruefeFaecher(input, logger);
	}


	/**
	 * Prüft, ob in der Klasse 10 nach den aktuellen Noten die Versetzungsanforderungen der Hauptschule erfüllt sind, mit denen ein fehlender
	 * Erster Schulabschluss nachträglich erworben wird (§ 40 Abs. 5 APO-S I). Es gelten dieselben Anforderungen wie am Ende der Klasse 9.
	 *
	 * @param faecher   die Fächer
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	public static boolean hatAnforderungenESA(final @NotNull List<AbschlussFach> faecher) {
		return istVersetzt(new Sek1AbschlussFaecherGruppe(faecher, null, null).getFaecher(
				(final @NotNull AbschlussFach f) -> !Sek1AbschlussManager.lernbereichsnote.test(f)), "09", false, new Logger());
	}


	/**
	 * Führt die Prüfung der Versetzung anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input       die Abschlussfächer
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)
	 *
	 * @return das Ergebnis, erworben gibt dabei an, ob eine Versetzung erfolgt. Am Ende der Klasse 9 wird mit der Versetzung auch
	 *         der dadurch erworbene Abschluss angegeben.
	 */
	public @NotNull AbschlussErgebnis berechne(final @NotNull AbschlussFaecher input, final boolean mahnungen) {
		final String jahrgang = input.jahrgang;
		final boolean istKlasse9 = "09".equals(jahrgang);
		logger.logLn(LogLevel.INFO, istKlasse9 ? "Prüfe Versetzung in die Klasse 10 Typ A (§ 25 Abs. 1 und 2, § 40 Abs. 2 APO-S I):"
				: ("Prüfe Versetzung (Klasse " + (((jahrgang != null) && jahrgang.startsWith("0")) ? jahrgang.substring(1) : jahrgang) + ", § 25 APO-S I):"));
		logger.logLn(LogLevel.DEBUG, "==============================");

		if ((jahrgang == null) || !istBerechenbar(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		final @NotNull List<AbschlussFach> faecher = new Sek1AbschlussFaecherGruppe(input.faecher, null, null).getFaecher(
				(final @NotNull AbschlussFach f) -> !Sek1AbschlussManager.lernbereichsnote.test(f));
		if (istVersetzt(faecher, jahrgang, mahnungen, logger)) {
			logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			if (istKlasse9) {
				logger.logLn(LogLevel.INFO, " => versetzt in die Klasse 10 Typ A: APO-S I § 25, damit ist auch der ESA erworben: APO-S I § 40 (2)");
				return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9A, true);
			}
			logger.logLn(LogLevel.INFO, " => versetzt: APO-S I § 25");
			return AbschlussManager.getErgebnis(null, true);
		}
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, istKlasse9 ? " => nicht in die Klasse 10 Typ A versetzt" : " => nicht versetzt");
		final @NotNull List<String> npFaecher = "06".equals(jahrgang) ? new ArrayList<>()
				: Sek1AbschlussManager.getNachpruefungsfaecher(faecher, Sek1AbschlussManager.mangelhaft,
						(final @NotNull List<AbschlussFach> verbessert) -> istVersetzt(verbessert, jahrgang, mahnungen, new Logger()));
		return Sek1AbschlussManager.getErgebnisNichtErreicht(null, faecher, npFaecher, logger);
	}

}
