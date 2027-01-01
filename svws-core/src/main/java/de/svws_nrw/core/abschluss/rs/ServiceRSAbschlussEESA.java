package de.svws_nrw.core.abschluss.rs;

import java.util.List;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.Service;
import de.svws_nrw.core.abschluss.AbschlussManager;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussManager;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussRegeln;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Dieser Service prüft den Erweiterten Ersten Schulabschluss (EESA) am Ende der Klasse 10 an der Realschule (§ 41 Abs. 1 APO-S I).
 *
 * Es gelten die Versetzungsanforderungen der Hauptschule mit den Regelungen der VV 41.1.3 für die Realschule:
 * <ul>
 *   <li>Die Fächergruppe 1 besteht aus Deutsch, Mathematik und den Lernbereichen Naturwissenschaften und Gesellschaftslehre.</li>
 *   <li>Die Lernbereichsnote Naturwissenschaften (LBNW) ersetzt die Noten in BI, CH und PH, die Lernbereichsnote Gesellschaftslehre
 *       (LBAL) die Noten in GE, EK, PK, PÖ, WP (Wirtschaft-Politik) und WW (Wirtschaft). Fehlt eine Lernbereichsnote, so kann der EESA
 *       nicht festgestellt werden, da die Einzelfächer diese nicht ersetzen.</li>
 *   <li>Englisch und das Fach des Wahlpflichtunterrichts (WP1) zählen als übrige Fächer.</li>
 *   <li>Andere Fremdsprachen als Englisch bleiben unberücksichtigt.</li>
 * </ul>
 * Der EESA wird erworben, wenn die Anforderungen aus {@link Sek1AbschlussRegeln#pruefeAnforderungenHauptschule} erfüllt sind.
 *
 * Eine Nachprüfung ist möglich, wenn die Verbesserung von mangelhaft auf ausreichend in einem Fach zum EESA führt (§ 44 Abs. 2 Nr. 1).
 * Dies gilt auch für die Lernbereichsnoten. Ausgenommen sind die Fächer der zentralen Prüfungen D, M und E (§ 44 Abs. 3 Nr. 1) und
 * Fächer mit der Note ungenügend (VV 44.3).
 *
 * Der EESA ist im Katalog als {@link SchulabschlussAllgemeinbildend#HA10} enthalten.
 */
public class ServiceRSAbschlussEESA extends Service {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceRSAbschlussEESA() {
		// leer
	}


	/**
	 * Führt die Abschlussberechnung anhand der übergebenen Abschlussfächer durch
	 * und gibt das Berechnungsergebnis zurück.
	 *
	 * @param input    die Abschlussfächer
	 *
	 * @return das Ergebnis der Abschlussberechnung
	 */
	public @NotNull AbschlussErgebnis berechne(final @NotNull AbschlussFaecher input) {
		logger.logLn(LogLevel.INFO, "Prüfe EESA (Erweiterter Erster Schulabschluss, Klasse 10, § 41 Abs. 1 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if (!RSAbschlussManager.pruefeFaecher(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		// Die Gesamtnoten der Lernbereiche sind nach der VV 41.1.3 erforderlich, die Noten der Einzelfächer genügen nicht
		if (!Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, "Gesellschaftslehre", "VV 41.1.3", logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (Sek1AbschlussRegeln.pruefeAnforderungenEESA(input.faecher, logger)) {
			logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			logger.logLn(LogLevel.INFO, " => EESA: APO-S I § 41 (1)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA10, true);
		}
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => kein EESA");
		final @NotNull List<String> npFaecher = Sek1AbschlussManager.getNachpruefungsfaecher10(input.faecher, Sek1AbschlussManager.mangelhaft,
				(final @NotNull List<AbschlussFach> verbessert) -> Sek1AbschlussRegeln.pruefeAnforderungenEESA(verbessert, new Logger()), logger);
		return Sek1AbschlussManager.getErgebnisNichtErreicht(SchulabschlussAllgemeinbildend.HA10, input.faecher, npFaecher, logger);
	}

}
