package de.svws_nrw.core.abschluss.hs;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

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
 * Dieser Service prüft den Erweiterten Ersten Schulabschluss (EESA) am Ende der Klasse 10 an der Hauptschule (§ 41 Abs. 1 APO-S I).
 *
 * Es gelten die Versetzungsanforderungen der Hauptschule (§ 25 Abs. 1 und 2), siehe {@link Sek1AbschlussRegeln#pruefeAnforderungenHauptschule}:
 * <ul>
 *   <li>In der Klasse 10 Typ A besteht die Fächergruppe 1 aus Deutsch, Mathematik und den Lernbereichen Naturwissenschaften sowie Wirtschaft
 *       und Arbeitswelt. Die Lernbereichsnote Naturwissenschaften (LBNW) ersetzt die Noten in BI, CH und PH, die Lernbereichsnote Wirtschaft
 *       und Arbeitswelt (LBAL) die Noten in Technik, Wirtschaft und Hauswirtschaft. Fehlt eine Lernbereichsnote, so kann der EESA nicht
 *       festgestellt werden, da die Einzelfächer diese nicht ersetzen (VV 41.1.1).</li>
 *   <li>In der Klasse 10 Typ B besteht die Fächergruppe 1 aus Deutsch und Mathematik. Lernbereichsnoten werden dort nicht gebildet.</li>
 *   <li>Englisch zählt als übriges Fach (§ 25 Abs. 2), andere Fremdsprachen bleiben unberücksichtigt.</li>
 * </ul>
 * Eine Nachprüfung ist möglich, wenn die Verbesserung von mangelhaft auf ausreichend in einem Fach zum EESA führt (§ 44 Abs. 2 Nr. 1).
 * Dies gilt auch für die Lernbereichsnoten. Ausgenommen sind die Fächer der zentralen Prüfungen D, M und E (§ 44 Abs. 3 Nr. 1) und
 * Fächer mit der Note ungenügend (VV 44.3).
 *
 * Der EESA ist im Katalog als {@link SchulabschlussAllgemeinbildend#HA10} enthalten.
 */
public class ServiceHSAbschlussEESA extends Service {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceHSAbschlussEESA() {
		// leer
	}


	/**
	 * Prüft, ob der EESA mit den vorhandenen Noten festgestellt werden kann. In der Klasse 10 Typ A sind dafür nach der VV 41.1.1 die
	 * Gesamtnoten der Lernbereiche erforderlich, die Noten der Einzelfächer genügen nicht.
	 *
	 * @param input    die Abschlussfächer
	 * @param logger   der Logger
	 *
	 * @return true, falls der EESA festgestellt werden kann, ansonsten false
	 */
	static boolean istFeststellbar(final @NotNull AbschlussFaecher input, final @NotNull Logger logger) {
		return !HSAbschlussManager.TYP_A.equals(input.typKlasse10)
				|| Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, HSAbschlussManager.LERNBEREICH_LBAL, "VV 41.1.1", logger);
	}


	/**
	 * Bestimmt die Fächer, die für den EESA gewertet werden.
	 *
	 * @param faecher   die Fächer
	 * @param istTypA   gibt an, ob es sich um eine Klasse 10 Typ A handelt
	 * @param logger    der Logger
	 *
	 * @return die gewerteten Fächer
	 */
	private static @NotNull List<AbschlussFach> getGewerteteFaecher(final @NotNull List<AbschlussFach> faecher, final boolean istTypA,
			final @NotNull Logger logger) {
		final @NotNull List<AbschlussFach> result = new ArrayList<>();
		for (final @NotNull AbschlussFach fach : faecher) {
			if (Sek1AbschlussManager.weitereFremdsprache.test(fach)) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": weitere Fremdsprache, wird nicht gewertet");
				continue;
			}
			final boolean istErsetzt = istTypA ? (Sek1AbschlussManager.lernbereichNW.test(fach) || HSAbschlussManager.lernbereichAL.test(fach))
					: Sek1AbschlussManager.lernbereichsnote.test(fach);
			if (!istErsetzt) {
				result.add(fach);
			}
		}
		return result;
	}


	private static void logErsetzteFaecher(final @NotNull List<AbschlussFach> faecher, final @NotNull String lernbereichsnote,
			final @NotNull Predicate<AbschlussFach> lernbereich, final @NotNull Logger logger) {
		final @NotNull Sek1AbschlussFaecherGruppe gruppe = new Sek1AbschlussFaecherGruppe(faecher, null, null);
		if (gruppe.getFaecherAnzahl(lernbereich) > 0) {
			logger.logLn(LogLevel.INFO, " -> " + lernbereichsnote + " ersetzt die Noten in " + gruppe.getKuerzelListe(lernbereich) + " (VV 41.1.1)");
		}
	}


	private static boolean istErreicht(final @NotNull List<AbschlussFach> faecher, final boolean istTypA, final @NotNull Logger logger) {
		final @NotNull List<AbschlussFach> gewertet = getGewerteteFaecher(faecher, istTypA, logger);
		if (istTypA) {
			logErsetzteFaecher(faecher, "LBNW", Sek1AbschlussManager.lernbereichNW, logger);
			logErsetzteFaecher(faecher, "LBAL", HSAbschlussManager.lernbereichAL, logger);
		}
		return Sek1AbschlussRegeln.pruefeAnforderungenHauptschule(
				new Sek1AbschlussFaecherGruppen(gewertet, istTypA ? HSAbschlussManager.FAECHER_FG1_TYP_A : HSAbschlussManager.FAECHER_DM), logger);
	}


	/**
	 * Führt die Abschlussberechnung anhand der übergebenen Abschlussfächer durch
	 * und gibt das Berechnungsergebnis zurück.
	 *
	 * @param input    die Abschlussfächer mit dem Typ der Klasse 10
	 *
	 * @return das Ergebnis der Abschlussberechnung
	 */
	public @NotNull AbschlussErgebnis berechne(final @NotNull AbschlussFaecher input) {
		logger.logLn(LogLevel.INFO, "Prüfe EESA (Erweiterter Erster Schulabschluss, Klasse 10 Typ " + input.typKlasse10 + ", § 41 Abs. 1 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if (!HSAbschlussManager.pruefeFaecher(input, logger) || !istFeststellbar(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		final boolean istTypA = HSAbschlussManager.TYP_A.equals(input.typKlasse10);
		if (istErreicht(input.faecher, istTypA, logger)) {
			logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			logger.logLn(LogLevel.INFO, " => EESA: APO-S I § 41 (1)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA10, true);
		}
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => kein EESA");
		final @NotNull List<String> npFaecher = Sek1AbschlussManager.getNachpruefungsfaecher10(input.faecher, Sek1AbschlussManager.mangelhaft,
				(final @NotNull List<AbschlussFach> verbessert) -> istErreicht(verbessert, istTypA, new Logger()), logger);
		return Sek1AbschlussManager.getErgebnisNichtErreicht(SchulabschlussAllgemeinbildend.HA10, input.faecher, npFaecher, logger);
	}

}
