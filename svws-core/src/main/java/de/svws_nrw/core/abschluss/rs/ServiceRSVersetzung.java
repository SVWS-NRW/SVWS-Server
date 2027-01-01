package de.svws_nrw.core.abschluss.rs;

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
 * Dieser Service prüft die Versetzung an der Realschule am Ende der Klassen 6 bis 9 (§§ 22, 26 APO-S I).
 *
 * Die Fächergruppe 1 besteht aus Deutsch, Mathematik, Englisch und ab der Klasse 7 dem Fach des Wahlpflichtunterrichts (WP1). Die zweite
 * Fremdsprache gehört erst ab der Klasse 7 zum Wahlpflichtunterricht (§ 15 Abs. 2). Eine weitere Fremdsprache in der Klasse 6 zählt daher
 * als übriges Fach. Mit der Versetzung am Ende der Klasse 9 wird der Erste Schulabschluss erworben (§ 40 Abs. 4).
 *
 * Eine Nachprüfung ist erst ab der Klasse 7 möglich (§ 23), nicht aber in Fächern mit der Note ungenügend.
 *
 * Nicht gemahnte Leistungen (§ 7 Abs. 4, § 50 Abs. 4 SchulG): Am Ende der Klassen 6 bis 8 bleibt eine nicht gemahnte, nicht
 * ausreichende Leistung in einem Fach unberücksichtigt. Am Ende der Klasse 9 zählt sie, da mit der Versetzung ein Abschluss
 * verbunden ist (§ 7 Abs. 4 Satz 3).
 */
public class ServiceRSVersetzung extends Service {

	/** Die Jahrgänge, an deren Ende eine Versetzung stattfindet */
	private static final @NotNull List<String> JAHRGAENGE = Arrays.asList("06", "07", "08", "09");

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceRSVersetzung() {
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
		final @NotNull List<String> kuerzelFG1 = RSAbschlussManager.getFaecherFG1(jahrgang, null);
		final @NotNull List<AbschlussFach> gewertet = !mahnungen ? faecher
				: Sek1AbschlussRegeln.beruecksichtigeMahnungen(faecher, kuerzelFG1, "09".equals(jahrgang),
						(final @NotNull List<AbschlussFach> angepasst) -> Sek1AbschlussRegeln.pruefeAnforderungenRealschule(
								new Sek1AbschlussFaecherGruppen(angepasst, kuerzelFG1), new Logger()), logger);
		return Sek1AbschlussRegeln.pruefeAnforderungenRealschule(new Sek1AbschlussFaecherGruppen(gewertet, kuerzelFG1), logger);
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
			logger.logLn(LogLevel.INFO, " => Fehler: In dem Jahrgang " + input.jahrgang + " findet an der Realschule keine Versetzung statt.");
			return false;
		}
		return RSAbschlussManager.pruefeFaecher(input, logger);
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
		logger.logLn(LogLevel.INFO, "Prüfe Versetzung (Klasse " + (((jahrgang != null) && jahrgang.startsWith("0")) ? jahrgang.substring(1) : jahrgang)
				+ ", § 26 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if ((jahrgang == null) || !istBerechenbar(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}

		final @NotNull List<AbschlussFach> faecher = new Sek1AbschlussFaecherGruppe(input.faecher, null, null).getFaecher(
				(final @NotNull AbschlussFach f) -> !Sek1AbschlussManager.lernbereichsnote.test(f));
		if (istVersetzt(faecher, jahrgang, mahnungen, logger)) {
			logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			if ("09".equals(jahrgang)) {
				logger.logLn(LogLevel.INFO, " => versetzt: APO-S I § 26, damit ist auch der ESA erworben: APO-S I § 40 (4)");
				return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9, true);
			}
			logger.logLn(LogLevel.INFO, " => versetzt: APO-S I § 26");
			return AbschlussManager.getErgebnis(null, true);
		}

		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => nicht versetzt");
		final @NotNull List<String> npFaecher = "06".equals(jahrgang) ? new ArrayList<>()
				: Sek1AbschlussManager.getNachpruefungsfaecher(faecher, Sek1AbschlussManager.mangelhaft,
						(final @NotNull List<AbschlussFach> verbessert) -> istVersetzt(verbessert, jahrgang, mahnungen, new Logger()));
		return Sek1AbschlussManager.getErgebnisNichtErreicht(null, faecher, npFaecher, logger);
	}

}
