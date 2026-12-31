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
 * Dieser Service prüft die Berechtigung zum Besuch der gymnasialen Oberstufe (MSA-Q) am Ende der Klasse 10 an der Realschule
 * (§ 43 Abs. 1 APO-S I). Dass der Mittlere Schulabschluss erreicht ist, wird vorausgesetzt.
 *
 * Alle Leistungen müssen mindestens befriedigend sein. Die Fächergruppe 1 besteht aus Deutsch, Mathematik und Englisch, das Fach des
 * Wahlpflichtunterrichts (WP1) zählt hier als übriges Fach. Für schlechtere Leistungen gilt:
 * <ul>
 *   <li>Die Note ungenügend kann in keinem Fach ausgeglichen werden, die Note mangelhaft nicht in der Fächergruppe 1.</li>
 *   <li>Höchstens eine ausreichende Leistung in der Fächergruppe 1 kann durch eine mindestens gute Leistung in einem anderen Fach dieser
 *       Fächergruppe ausgeglichen werden.</li>
 *   <li>Höchstens drei nicht befriedigende Leistungen in den übrigen Fächern, darunter höchstens eine mangelhafte, können durch jeweils
 *       eine mindestens gute Leistung in einem anderen Fach ausgeglichen werden.</li>
 *   <li>Jedes Fach kann nur einmal zum Ausgleich herangezogen werden.</li>
 * </ul>
 * Eine Nachprüfung ist möglich, wenn die Verbesserung um eine Notenstufe (4 auf 3 oder 5 auf 4) in einem Fach zur Berechtigung führt
 * (§ 44 Abs. 2 Nr. 2). Ausgenommen sind die Fächer der zentralen Prüfungen D, M und E (§ 44 Abs. 3 Nr. 1) und Fächer mit der Note
 * ungenügend (VV 44.3).
 */
public class ServiceRSBerechtigungMSAQ extends Service {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceRSBerechtigungMSAQ() {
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
		logger.logLn(LogLevel.INFO, "Prüfe MSA-Q (Berechtigung zum Besuch der gymnasialen Oberstufe, Klasse 10, § 43 Abs. 1 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if (!RSAbschlussManager.pruefeFaecher(input, logger)) {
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
