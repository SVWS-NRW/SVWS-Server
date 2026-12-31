package de.svws_nrw.controller.abschluesse;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.benutzer.BenutzerRepositoryFactory;
import de.svws_nrw.repo.schueler.SchuelerRepositoryFactory;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.service.abschluesse.AbschlussService;
import de.svws_nrw.service.abschluesse.AbschlussServiceFactory;
import de.svws_nrw.service.abschluesse.GesamtschuleAbschlussberechnungService;
import de.svws_nrw.service.benutzer.BenutzerServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Die Default-Implementierung einer Controller-Factory für den Bereich der Abschlüsse
 */
public final class AbschlussControllerFactory {

	/** Die Service-Factory für die Abschlüsse */
	private final AbschlussServiceFactory abschlussServiceFactory;

	private AbschlussControllerFactory() {
		final var schuleRepositoryFactory = EigeneSchuleRepositoryFactory.getNewInstance();
		final var schuelerRepositoryFactory = SchuelerRepositoryFactory.getNewInstance();
		this.abschlussServiceFactory = AbschlussServiceFactory.getNewInstance(schuleRepositoryFactory, schuelerRepositoryFactory,
				KatalogRepositoryFactory.getNewInstance(), BenutzerServiceFactory.getNewInstance(BenutzerRepositoryFactory.getNewInstance()));
	}

	/**
	 * Diese statische Methode dient dem Zugriff auf die in der API-Schicht.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 *
	 * @throws ApiOperationException   falls die Berechtigung nicht gegeben ist
	 */
	public static AbschlussControllerFactory withReadAccess(final HttpServletRequest request) {
		return withReadAccess(request, ServerMode.STABLE);
	}

	/**
	 * Diese statische Methode dient dem Zugriff auf die in der API-Schicht, wenn der Zugriff einen bestimmten Servermode erfordert.
	 *
	 * @param request   der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 * @param mode      der Servermode, ab dem der Zugriff erlaubt ist
	 *
	 * @return der spezielle Servlet-Controller
	 *
	 * @throws ApiOperationException   falls die Berechtigung nicht gegeben ist
	 */
	public static AbschlussControllerFactory withReadAccess(final HttpServletRequest request, final ServerMode mode) {
		// Die Datenbank-Verbindung muss aufgebaut werden, bevor auf Respositories zugegriffen wird
		DBBenutzerUtils.getDBConnection(request, mode, BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN);
		return new AbschlussControllerFactory();
	}

	/**
	 * Diese statische Methode dient dem Zugriff auf die in der API-Schicht.
	 *
	 * @param request  der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 *
	 * @return der spezielle Servlet-Controller
	 *
	 * @throws ApiOperationException   falls die Berechtigung nicht gegeben ist
	 */
	public static AbschlussControllerFactory withWriteAccess(final HttpServletRequest request) {
		return withWriteAccess(request, ServerMode.STABLE);
	}

	/**
	 * Diese statische Methode dient dem Zugriff auf die in der API-Schicht, wenn der Zugriff einen bestimmten Servermode erfordert.
	 *
	 * @param request   der HTTP-Request mit welchem der spezielle Controller erzeugt wird
	 * @param mode      der Servermode, ab dem der Zugriff erlaubt ist
	 *
	 * @return der spezielle Servlet-Controller
	 *
	 * @throws ApiOperationException   falls die Berechtigung nicht gegeben ist
	 */
	public static AbschlussControllerFactory withWriteAccess(final HttpServletRequest request, final ServerMode mode) {
		// Die Datenbank-Verbindung muss aufgebaut werden, bevor auf Respositories zugegriffen wird
		DBBenutzerUtils.getDBConnection(request, mode, BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN,
				BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN);
		return new AbschlussControllerFactory();
	}

	/**
	 * Erstellt einen Controller für die Unterrichtsfächer von Lehrern
	 *
	 * @return der Controller
	 *
	 * @throws ApiOperationException wenn ein Fehler bei der Überprüfung der Berechtigung auftritt
	 */
	public AbschlussController getAbschlussController() {
		final AbschlussService service = abschlussServiceFactory.getAbschlussService();
		return new AbschlussControllerImpl(service);
	}

	/**
	 * Erstellt einen Controller für die Fächer der Abschlussberechnung an der Gesamtschule
	 *
	 * @return der Controller
	 */
	public GesamtschuleAbschlussFaecherController getGesamtschuleAbschlussFaecherController() {
		return new GesamtschuleAbschlussFaecherControllerImpl(abschlussServiceFactory.getGesamtschuleAbschlussFaecherService());
	}


	/**
	 * Erstellt einen Controller für die Abschlussberechnung an der Gesamtschule anhand übergebener Fächer. Da nicht auf die Datenbank
	 * zugegriffen wird, sind weder eine Datenbank-Verbindung noch eine Kompetenz erforderlich.
	 *
	 * @return der Controller
	 */
	public static GesamtschuleAbschlussberechnungController getGesamtschuleAbschlussberechnungController() {
		return new GesamtschuleAbschlussberechnungControllerImpl(new GesamtschuleAbschlussberechnungService());
	}

	/**
	 * Erstellt einen Controller für die Abschlussberechnung
	 *
	 * @return der Controller
	 */
	public AbschlussberechnungController getAbschlussberechnungController() {
		return new AbschlussberechnungControllerImpl(abschlussServiceFactory.getAbschlussberechnungService());
	}

}
