package de.svws_nrw.core.abschluss.gy;

import java.util.List;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.Service;
import de.svws_nrw.core.abschluss.AbschlussManager;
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
 * Dieser Service prüft den Mittleren Schulabschluss (MSA) am Ende der Klasse 10 am Gymnasium mit neunjährigem Bildungsgang (§ 42 Abs. 1 APO-S I).
 *
 * Es gelten die Versetzungsanforderungen der Realschule (§ 26), siehe {@link Sek1AbschlussRegeln#pruefeAnforderungenRealschule}. Als Fach
 * des Wahlpflichtunterrichts gilt dabei die zweite Fremdsprache. Die Fächer des Wahlpflichtunterrichts, auch eine dritte Fremdsprache,
 * zählen zu den übrigen Fächern (VV 42.1). Die Fächergruppe 1 besteht daher aus Deutsch, Mathematik, Englisch und der zweiten Fremdsprache.
 * Ist Englisch die zweite Fremdsprache, so gehört die erste Fremdsprache dazu.
 *
 * Eine Nachprüfung ist möglich, wenn die Verbesserung von mangelhaft auf ausreichend in einem Fach zum MSA führt (§ 44 Abs. 2 Nr. 1).
 * Ausgenommen sind die Fächer der zentralen Prüfungen D, M und E (§ 44 Abs. 3 Nr. 1) und Fächer mit der Note ungenügend (VV 44.3).
 */
public class ServiceGYAbschlussMSA extends Service {

	/**
	 * Leerer Standardkonstruktor.
	 */
	public ServiceGYAbschlussMSA() {
		// leer
	}


	private static boolean istErreicht(final @NotNull List<AbschlussFach> faecher, final @NotNull Logger logger) {
		final @NotNull Sek1AbschlussFaecherGruppen gruppen = new Sek1AbschlussFaecherGruppen(faecher, GYAbschlussManager.getFaecherFG1MSA(faecher));
		gruppen.fg2.entferneFaecher(Sek1AbschlussManager.lernbereichsnote);
		return Sek1AbschlussRegeln.pruefeAnforderungenRealschule(gruppen, logger);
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
		logger.logLn(LogLevel.INFO, "Prüfe MSA (Mittlerer Schulabschluss, Klasse 10, § 42 Abs. 1 APO-S I):");
		logger.logLn(LogLevel.DEBUG, "==============================");

		if (!GYAbschlussManager.pruefeFaecher(input, logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (istErreicht(input.faecher, logger)) {
			logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			logger.logLn(LogLevel.INFO, " => MSA: APO-S I § 42 (1)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.MSA, true);
		}
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => kein MSA");
		final @NotNull List<String> npFaecher = Sek1AbschlussManager.getNachpruefungsfaecher10(input.faecher, Sek1AbschlussManager.mangelhaft,
				(final @NotNull List<AbschlussFach> verbessert) -> istErreicht(verbessert, new Logger()), logger);
		return Sek1AbschlussManager.getErgebnisNichtErreicht(SchulabschlussAllgemeinbildend.MSA, input.faecher, npFaecher, logger);
	}

}
