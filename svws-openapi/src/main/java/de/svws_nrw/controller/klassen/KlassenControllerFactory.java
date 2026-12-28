package de.svws_nrw.controller.klassen;

import de.svws_nrw.controller.klassen.unterrichtsdaten.KlassenUnterrichtsdatenController;
import de.svws_nrw.controller.klassen.unterrichtsdaten.KlassenUnterrichtsdatenControllerImpl;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.service.klassen.KlassenServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Eine Factory zum Erstellen der Klassen-Controller. Die Prüfung der Benutzerkompetenz und der Aufbau der
 * Datenbankverbindung erfolgen ausschließlich beim Erstellen der Factory.
 */
public final class KlassenControllerFactory {

	private final KlassenServiceFactory klassenServiceFactory;

	/**
	 * Erstellt eine neue Factory. Die Datenbankverbindung muss bereits aufgebaut sein, da die Services darauf zugreifen.
	 */
	private KlassenControllerFactory() {
		this.klassenServiceFactory = KlassenServiceFactory.getNewInstance();
	}

	/**
	 * Erstellt eine Factory-Instanz mit Leseberechtigung.
	 * <p>
	 * Erfordert die Kompetenz {@link BenutzerKompetenz#UNTERRICHTSVERTEILUNG_ANSEHEN}.
	 * </p>
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KlassenControllerFactory-Instanz mit Leseberechtigung
	 */
	public static KlassenControllerFactory withReadAccess(final HttpServletRequest request) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN);
		return new KlassenControllerFactory();
	}

	/**
	 * Erstellt eine Factory-Instanz mit Leseberechtigung für den Unterricht der Klassen, der sich noch in der Entwicklung befindet.
	 * <p>
	 * Erfordert die Kompetenz {@link BenutzerKompetenz#UNTERRICHTSVERTEILUNG_ANSEHEN}.
	 * </p>
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KlassenControllerFactory-Instanz mit Leseberechtigung
	 */
	public static KlassenControllerFactory withUnterrichtReadAccess(final HttpServletRequest request) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.DEV, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN);
		return new KlassenControllerFactory();
	}

	/**
	 * Erstellt eine Factory-Instanz mit Schreibberechtigung.
	 * <p>
	 * Erfordert die Kompetenz {@link BenutzerKompetenz#UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN}.
	 * </p>
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KlassenControllerFactory-Instanz mit Schreibberechtigung
	 */
	public static KlassenControllerFactory withWriteAccess(final HttpServletRequest request) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
		return new KlassenControllerFactory();
	}

	/**
	 * Erstellt eine Factory-Instanz ohne erforderliche Benutzerkompetenz.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KlassenControllerFactory-Instanz ohne zusätzliche Berechtigungsanforderung
	 */
	public static KlassenControllerFactory withNoAccess(final HttpServletRequest request) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
		return new KlassenControllerFactory();
	}

	/**
	 * Erstellt eine neue KlassenController-Instanz.
	 *
	 * @return ein neuer KlassenController mit dem konfigurierten KlassenService
	 */
	public KlassenController getKlassenController() {
		return new KlassenControllerImpl(klassenServiceFactory.getKlassenService());
	}

	/**
	 * Erstellt eine neue KlassenUnterrichtsdatenController-Instanz.
	 *
	 * @return ein neuer Controller für den Unterricht der Klassen
	 */
	public KlassenUnterrichtsdatenController getKlassenUnterrichtsdatenController() {
		return new KlassenUnterrichtsdatenControllerImpl(klassenServiceFactory.getKlassenUnterrichtsdatenService());
	}

}
