package de.svws_nrw.service.abschluesse;

import de.svws_nrw.core.Service;
import de.svws_nrw.core.abschluss.ge.ServiceGEAbschlussHA10;
import de.svws_nrw.core.abschluss.ge.ServiceGEAbschlussHA9;
import de.svws_nrw.core.abschluss.ge.ServiceGEAbschlussMSA;
import de.svws_nrw.core.abschluss.ge.ServiceGEBerechtigungMSAQ;
import de.svws_nrw.core.abschluss.ge.ServiceGEPrognose;
import de.svws_nrw.core.data.abschluss.AbschlussErgebnis;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;

/**
 * Ein Service für die Abschlussberechnung an der Gesamtschule anhand übergebener Fächer. Es wird nicht auf die Datenbank zugegriffen.
 */
public final class GesamtschuleAbschlussberechnungService {

	/**
	 * Führt die Prüfung auf den Hauptschulabschluss nach Klasse 9 durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return das Ergebnis mit dem Log der Berechnung
	 */
	public AbschlussErgebnis berechneHA9(final AbschlussFaecher faecher) {
		final var service = new ServiceGEAbschlussHA9();
		return addLog(service.berechne(faecher), service);
	}

	/**
	 * Führt die Prüfung auf den Hauptschulabschluss nach Klasse 10 durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return das Ergebnis mit dem Log der Berechnung
	 */
	public AbschlussErgebnis berechneHA10(final AbschlussFaecher faecher) {
		final var service = new ServiceGEAbschlussHA10();
		return addLog(service.berechne(faecher), service);
	}

	/**
	 * Führt die Prüfung auf den Mittleren Schulabschluss durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return das Ergebnis mit dem Log der Berechnung
	 */
	public AbschlussErgebnis berechneMSA(final AbschlussFaecher faecher) {
		final var service = new ServiceGEAbschlussMSA();
		return addLog(service.berechne(faecher), service);
	}

	/**
	 * Führt die Prüfung auf die Berechtigung zum Besuch der gymnasialen Oberstufe durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return das Ergebnis mit dem Log der Berechnung
	 */
	public AbschlussErgebnis berechneMSAQ(final AbschlussFaecher faecher) {
		final var service = new ServiceGEBerechtigungMSAQ();
		return addLog(service.berechne(faecher), service);
	}

	/**
	 * Führt die Abschlussprognose durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return das Ergebnis mit dem Log der Berechnung
	 */
	public AbschlussErgebnis berechnePrognose(final AbschlussFaecher faecher) {
		final var service = new ServiceGEPrognose();
		return addLog(service.berechne(faecher), service);
	}

	private static AbschlussErgebnis addLog(final AbschlussErgebnis ergebnis, final Service service) {
		ergebnis.log = service.getLog().getStrings();
		return ergebnis;
	}

}
