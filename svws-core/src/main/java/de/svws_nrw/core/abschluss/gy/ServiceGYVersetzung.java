package de.svws_nrw.core.abschluss.gy;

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
 * Dieser Service prüft die Versetzung am Ende der Klassen 6 bis 10 am Gymnasium mit neunjährigem Bildungsgang (§ 27 APO-S I), siehe
 * {@link Sek1AbschlussRegeln#pruefeAnforderungenGymnasium}. Die Fächergruppe 1 besteht aus Deutsch, Mathematik sowie der ersten und
 * zweiten Fremdsprache. Weitere Fremdsprachen gehören zu den übrigen Fächern.
 *
 * Mit der Versetzung am Ende der Klasse 9 ist der Erste Schulabschluss verbunden (§ 40 Abs. 4), mit der Versetzung am Ende der Klasse 10 die
 * Berechtigung zum Besuch der gymnasialen Oberstufe (§ 43 Abs. 3).
 *
 * Ab der Klasse 7 ist eine Nachprüfung möglich, wenn die Verbesserung von mangelhaft auf ausreichend in einem Fach zur Versetzung führt
 * (§ 23 Abs. 1). In der Klasse 10 sind die Fächer der zentralen Prüfungen D, M und E davon ausgenommen (§ 23 Abs. 2, § 44 Abs. 3 Nr. 1).
 */
public class ServiceGYVersetzung extends Service {

	/** Die Jahrgänge, an deren Ende eine Versetzung stattfindet */
	private static final @NotNull List<String> JAHRGAENGE = Arrays.asList("06", "07", "08", "09", "10");

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceGYVersetzung() {
		// leer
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
		final @NotNull List<String> kuerzelFG1 = GYAbschlussManager.getFaecherFG1(faecher);
		final @NotNull List<AbschlussFach> gewertet = !mahnungen ? faecher
				: Sek1AbschlussRegeln.beruecksichtigeMahnungen(faecher, kuerzelFG1, "09".equals(jahrgang) || "10".equals(jahrgang),
						(final @NotNull List<AbschlussFach> angepasst) -> Sek1AbschlussRegeln.pruefeAnforderungenGymnasium(
								new Sek1AbschlussFaecherGruppen(angepasst, kuerzelFG1), new Logger()), logger);
		return Sek1AbschlussRegeln.pruefeAnforderungenGymnasium(new Sek1AbschlussFaecherGruppen(gewertet, kuerzelFG1), logger);
	}


	/**
	 * Prüft, ob in dem Jahrgang eine Versetzung stattfindet und die übergebenen Daten für die Berechnung geeignet sind.
	 *
	 * @param input    die Abschlussfächer
	 * @param logger   der Logger
	 *
	 * @return true, falls eine Berechnung möglich ist, ansonsten false
	 */
	static boolean istBerechenbar(final @NotNull AbschlussFaecher input, final @NotNull Logger logger) {
		if (!JAHRGAENGE.contains(input.jahrgang)) {
			logger.logLn(LogLevel.INFO, " => Fehler: In dem Jahrgang " + input.jahrgang
					+ " findet am Gymnasium keine Versetzung nach der APO-S I statt.");
			return false;
		}
		return GYAbschlussManager.pruefeFaecher(input, logger);
	}


	private static @NotNull List<AbschlussFach> getFaecher(final @NotNull AbschlussFaecher input) {
		return new Sek1AbschlussFaecherGruppe(input.faecher, null, null).getFaecher(
				(final @NotNull AbschlussFach f) -> !Sek1AbschlussManager.lernbereichsnote.test(f));
	}


	/**
	 * Prüft, ob in der Klasse 10 nach den aktuellen Noten die Versetzungsanforderungen erfüllt sind. Damit wird ein fehlender Erster
	 * Schulabschluss nachträglich erworben (§ 40 Abs. 5 APO-S I).
	 *
	 * @param input   die Abschlussfächer
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	static boolean hatAnforderungen10(final @NotNull AbschlussFaecher input) {
		return istVersetzt(getFaecher(input), "10", false, new Logger());
	}


	private static @NotNull String getMeldungVersetzt(final @NotNull String jahrgang) {
		if ("09".equals(jahrgang)) {
			return " => versetzt: APO-S I § 27, damit ist auch der ESA erworben: APO-S I § 40 (4)";
		}
		return "10".equals(jahrgang) ? " => versetzt: APO-S I § 27, damit ist auch die Berechtigung zum Besuch der gymnasialen Oberstufe erworben: APO-S I § 43 (3)"
				: " => versetzt: APO-S I § 27";
	}


	/**
	 * Führt die Prüfung der Versetzung anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input       die Abschlussfächer
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)
	 *
	 * @return das Ergebnis, erworben gibt dabei an, ob eine Versetzung erfolgt. Am Ende der Klassen 9 und 10 wird mit der Versetzung auch
	 *         der dadurch erworbene Abschluss bzw. die Berechtigung angegeben.
	 */
	public @NotNull AbschlussErgebnis berechne(final @NotNull AbschlussFaecher input, final boolean mahnungen) {
		final String jahrgang = input.jahrgang;
		logger.logLn(LogLevel.INFO, "Prüfe Versetzung (Klasse " + (((jahrgang != null) && jahrgang.startsWith("0")) ? jahrgang.substring(1) : jahrgang)
				+ ", § 27 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if ((jahrgang == null) || !istBerechenbar(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}

		final @NotNull List<AbschlussFach> faecher = getFaecher(input);
		if (istVersetzt(faecher, jahrgang, mahnungen, logger)) {
			logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			logger.logLn(LogLevel.INFO, getMeldungVersetzt(jahrgang));
			if ("09".equals(jahrgang)) {
				return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9, true);
			}
			return AbschlussManager.getErgebnis("10".equals(jahrgang) ? SchulabschlussAllgemeinbildend.MSA_Q : null, true);
		}

		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => nicht versetzt");
		return Sek1AbschlussManager.getErgebnisNichtErreicht(null, faecher, getNachpruefungsfaecher(faecher, jahrgang, mahnungen), logger);
	}


	private @NotNull List<String> getNachpruefungsfaecher(final @NotNull List<AbschlussFach> faecher, final @NotNull String jahrgang, final boolean mahnungen) {
		if ("06".equals(jahrgang)) {
			return new ArrayList<>();
		}
		if ("10".equals(jahrgang)) {
			return Sek1AbschlussManager.getNachpruefungsfaecher10(faecher, Sek1AbschlussManager.mangelhaft,
					(final @NotNull List<AbschlussFach> verbessert) -> istVersetzt(verbessert, jahrgang, mahnungen, new Logger()), logger);
		}
		return Sek1AbschlussManager.getNachpruefungsfaecher(faecher, Sek1AbschlussManager.mangelhaft,
				(final @NotNull List<AbschlussFach> verbessert) -> istVersetzt(verbessert, jahrgang, mahnungen, new Logger()));
	}

}
