package de.svws_nrw.core.abschluss.hs;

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
 * Dieser Service prüft die Berechtigung zum Besuch der gymnasialen Oberstufe (MSA-Q) am Ende der Klasse 10 Typ B an der Hauptschule
 * (§ 43 Abs. 1 APO-S I), siehe {@link Sek1AbschlussRegeln#pruefeAnforderungenOberstufe}. Dass der Mittlere Schulabschluss erreicht ist,
 * wird vorausgesetzt. Anders als beim MSA zählt hier auch das Fach des Wahlpflichtunterrichts, da die Leistungen in allen Fächern
 * berücksichtigt werden.
 *
 * Eine Nachprüfung ist möglich, wenn die Verbesserung um eine Notenstufe (4 auf 3 oder 5 auf 4) in einem Fach zur Berechtigung führt
 * (§ 44 Abs. 2 Nr. 2). Ausgenommen sind die Fächer der zentralen Prüfungen D, M und E (§ 44 Abs. 3 Nr. 1) und Fächer mit der Note
 * ungenügend (VV 44.3).
 */
public class ServiceHSBerechtigungMSAQ extends Service {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceHSBerechtigungMSAQ() {
		// leer
	}


	/**
	 * Führt die Prüfung der Berechtigung anhand der übergebenen Abschlussfächer durch
	 * und gibt das Berechnungsergebnis zurück.
	 *
	 * @param input    die Abschlussfächer
	 *
	 * @return das Ergebnis der Abschlussberechnung
	 */
	public @NotNull AbschlussErgebnis berechne(final @NotNull AbschlussFaecher input) {
		logger.logLn(LogLevel.INFO, "Prüfe MSA-Q (Berechtigung zum Besuch der gymnasialen Oberstufe, Klasse 10 Typ B, § 43 Abs. 1 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if (!HSAbschlussManager.pruefeFaecher(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (Sek1AbschlussRegeln.pruefeAnforderungenOberstufe(input.faecher, logger)) {
			logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			logger.logLn(LogLevel.INFO, " => MSA-Q: APO-S I § 43 (1)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.MSA_Q, true);
		}
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => kein MSA-Q");
		final @NotNull List<String> npFaecher = Sek1AbschlussManager.getNachpruefungsfaecher10(input.faecher,
				(final @NotNull AbschlussFach f) -> (f.note == 4) || (f.note == 5),
				(final @NotNull List<AbschlussFach> verbessert) -> Sek1AbschlussRegeln.pruefeAnforderungenOberstufe(verbessert, new Logger()), logger);
		return Sek1AbschlussManager.getErgebnisNichtErreicht(SchulabschlussAllgemeinbildend.MSA_Q, input.faecher, npFaecher, logger);
	}

}
