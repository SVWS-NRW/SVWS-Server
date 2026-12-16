package de.svws_nrw.controller.kurse;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.service.kurse.KursServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Factory für den {@link KursController}. Sie übernimmt die Prüfung der Berechtigung und den Aufbau der
 * Datenbank-Verbindung.
 */
public final class KursControllerFactory {

	private final KursServiceFactory kursServiceFactory;

	private KursControllerFactory(final KursServiceFactory kursServiceFactory) {
		this.kursServiceFactory = kursServiceFactory;
	}

	private static KursControllerFactory getNewInstance(final HttpServletRequest request, final ServerMode serverMode,
			final BenutzerKompetenz... kompetenzen) {
		DBBenutzerUtils.getDBConnection(request, serverMode, kompetenzen);
		return new KursControllerFactory(KursServiceFactory.getNewInstance());
	}

	/**
	 * Erstellt eine Factory-Instanz mit Leseberechtigung.
	 * <p>
	 * Erfordert die Kompetenz {@link BenutzerKompetenz#UNTERRICHTSVERTEILUNG_ANSEHEN}.
	 * </p>
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KursControllerFactory-Instanz mit Leseberechtigung
	 */
	public static KursControllerFactory withReadAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN);
	}

	/**
	 * Erstellt eine Factory-Instanz ohne erforderliche Benutzerkompetenz.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KursControllerFactory-Instanz ohne zusätzliche Berechtigungsanforderung
	 */
	public static KursControllerFactory withNoAccess(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	/**
	 * Erstellt eine Factory-Instanz mit Schreibberechtigung.
	 * <p>
	 * Erfordert die Kompetenz {@link BenutzerKompetenz#UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN}.
	 * </p>
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KursControllerFactory-Instanz mit Schreibberechtigung
	 */
	public static KursControllerFactory withWriteAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
	}

	/**
	 * Erstellt eine Factory-Instanz mit Löschberechtigung. Das Löschen ist nur im Server-Modus DEV erlaubt.
	 * <p>
	 * Erfordert die Kompetenz {@link BenutzerKompetenz#UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN}.
	 * </p>
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KursControllerFactory-Instanz mit Löschberechtigung
	 */
	public static KursControllerFactory withDeleteAccessDev(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.DEV, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
	}

	/**
	 * Erstellt eine Factory-Instanz mit Leseberechtigung für Funktionen, die nur im Server-Modus DEV verfügbar sind.
	 * <p>
	 * Erfordert die Kompetenz {@link BenutzerKompetenz#UNTERRICHTSVERTEILUNG_ANSEHEN}.
	 * </p>
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KursControllerFactory-Instanz mit Leseberechtigung
	 */
	public static KursControllerFactory withReadAccessDev(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.DEV, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN);
	}

	/**
	 * Erstellt eine Factory-Instanz für das Ändern der Schülerzuordnung eines Kurses, die nur im Server-Modus DEV verfügbar ist.
	 * Da dabei Leistungsdaten angelegt bzw. geändert werden, erfordert sie die Kompetenz
	 * {@link BenutzerKompetenz#UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN} und zusätzlich eine der Kompetenzen
	 * {@link BenutzerKompetenz#SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN} oder {@link BenutzerKompetenz#SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN}.
	 * Bei der funktionsbezogenen Kompetenz wird die Zuständigkeit für die Klassen im Service geprüft.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine KursControllerFactory-Instanz mit Schreibberechtigung für die Schülerzuordnung
	 */
	public static KursControllerFactory withSchuelerzuordnungWriteAccessDev(final HttpServletRequest request) {
		// Bei mehreren Kompetenzen reicht bei der Prüfung eine davon aus, daher wird die Kompetenz für die Unterrichtsverteilung einzeln geprüft
		DBBenutzerUtils.getSVWSUser(request, ServerMode.DEV, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN);
		return getNewInstance(request, ServerMode.DEV, BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN,
				BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN);
	}

	/**
	 * Erstellt eine neue KursController-Instanz.
	 *
	 * @return ein neuer KursController mit dem konfigurierten KursService
	 */
	public KursController getKursController() {
		return new KursControllerImpl(kursServiceFactory.getKursService());
	}

	/**
	 * Erstellt eine neue KursSchuelerZuordnungController-Instanz.
	 *
	 * @return ein neuer KursSchuelerZuordnungController
	 */
	public KursSchuelerZuordnungController getKursSchuelerZuordnungController() {
		return new KursSchuelerZuordnungControllerImpl(kursServiceFactory.getKursSchuelerZuordnungService());
	}

}
