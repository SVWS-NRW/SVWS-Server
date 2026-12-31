package de.svws_nrw.controller.abschluesse;

import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import jakarta.ws.rs.core.Response;

/**
 * Das Interface für den Controller mit den Methoden für die Abschlussberechnung an der Gesamtschule anhand übergebener Fächer
 */
public interface GesamtschuleAbschlussberechnungController {

	/**
	 * Führt die Prüfung auf den Hauptschulabschluss nach Klasse 9 durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return die Response mit dem Ergebnis
	 */
	Response berechneHA9(AbschlussFaecher faecher);

	/**
	 * Führt die Prüfung auf den Hauptschulabschluss nach Klasse 10 durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return die Response mit dem Ergebnis
	 */
	Response berechneHA10(AbschlussFaecher faecher);

	/**
	 * Führt die Prüfung auf den Mittleren Schulabschluss durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return die Response mit dem Ergebnis
	 */
	Response berechneMSA(AbschlussFaecher faecher);

	/**
	 * Führt die Prüfung auf die Berechtigung zum Besuch der gymnasialen Oberstufe durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return die Response mit dem Ergebnis
	 */
	Response berechneMSAQ(AbschlussFaecher faecher);

	/**
	 * Führt die Abschlussprognose durch.
	 *
	 * @param faecher   die Fächer für die Berechnung
	 *
	 * @return die Response mit dem Ergebnis
	 */
	Response berechnePrognose(AbschlussFaecher faecher);

}
