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
 * Dieser Service prüft den Ersten Schulabschluss (ESA) am Ende der Klasse 9 an der Realschule, falls keine Versetzung erfolgt.
 *
 * Dafür gelten die Versetzungsanforderungen der Hauptschule (§ 40 Abs. 4 i.V.m. §§ 22 Abs. 1, 25 Abs. 1 und 2 APO-S I) mit den
 * Regelungen der VV 40.4:
 * <ul>
 *   <li>Die Fächergruppe 1 besteht aus Deutsch und Mathematik, Englisch zählt als übriges Fach.</li>
 *   <li>Die Leistungen in Englisch und Mathematik werden um eine Notenstufe besser gewertet.</li>
 *   <li>Andere Fremdsprachen als Englisch bleiben unberücksichtigt.</li>
 * </ul>
 * Eine Nachprüfung ist möglich, wenn die Verbesserung von mangelhaft auf ausreichend in einem Fach zum ESA führt (§ 44 Abs. 2 Nr. 1).
 * Ausgenommen sind Fächer mit der Note ungenügend (VV 44.3).
 *
 * Der ESA ist im Katalog als {@link SchulabschlussAllgemeinbildend#HA9} enthalten.
 */
public class ServiceRSAbschlussESA extends Service {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceRSAbschlussESA() {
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
		logger.logLn(LogLevel.INFO, "Prüfe ESA (Erster Schulabschluss, Klasse 9, § 40 Abs. 4 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if (!RSAbschlussManager.pruefeFaecher(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (Sek1AbschlussRegeln.pruefeAnforderungenESA(input.faecher, logger)) {
			logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			logger.logLn(LogLevel.INFO, " => ESA: APO-S I § 40 (4)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9, true);
		}
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => kein ESA");
		final @NotNull List<String> npFaecher = Sek1AbschlussManager.getNachpruefungsfaecher(input.faecher, Sek1AbschlussManager.mangelhaft,
				(final @NotNull List<AbschlussFach> verbessert) -> Sek1AbschlussRegeln.pruefeAnforderungenESA(verbessert, new Logger()));
		return Sek1AbschlussManager.getErgebnisNichtErreicht(SchulabschlussAllgemeinbildend.HA9, input.faecher, npFaecher, logger);
	}

}
