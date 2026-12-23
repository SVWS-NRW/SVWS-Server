package de.svws_nrw.controller.schule.katalog.stundentafel;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import de.svws_nrw.service.schule.katalog.KatalogServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Factory für den Controller der Stundentafeln der Jahrgänge.
 */
public final class StundentafelControllerFactory {

	private final KatalogServiceFactory serviceFactory;

	private StundentafelControllerFactory(final KatalogServiceFactory serviceFactory) {
		this.serviceFactory = serviceFactory;
	}

	private static StundentafelControllerFactory getNewInstance(final HttpServletRequest request, final BenutzerKompetenz... kompetenzen) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, kompetenzen);
		return new StundentafelControllerFactory(KatalogServiceFactory.getNewInstance(
				KatalogRepositoryFactory.getNewInstance(),
				EigeneSchuleServiceFactory.getNewInstance(EigeneSchuleRepositoryFactory.getNewInstance())));
	}

	/**
	 * Lesezugriff. Keine besonderen Benutzerkompetenzen erforderlich.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return die Factory
	 */
	public static StundentafelControllerFactory withReadAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.KEINE);
	}

	/**
	 * Schreibzugriff. Erfordert {@link BenutzerKompetenz#KATALOG_EINTRAEGE_AENDERN}.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return die Factory
	 */
	public static StundentafelControllerFactory withWriteAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Löschzugriff. Erfordert {@link BenutzerKompetenz#KATALOG_EINTRAEGE_LOESCHEN}.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return die Factory
	 */
	public static StundentafelControllerFactory withDeleteAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Zugriff für die Übernahme in die Leistungsdaten. Erfordert eine der Kompetenzen zum Ändern von
	 * Leistungsdaten. Bei funktionsbezogener Kompetenz wird beim Anlegen zusätzlich die Zuständigkeit für die Klassen geprüft.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return die Factory
	 */
	public static StundentafelControllerFactory withTransferAccessStable(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN,
				BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN);
	}

	/**
	 * Erstellt einen neuen Controller für die Stundentafeln.
	 *
	 * @return der Controller
	 */
	public StundentafelController getStundentafelController() {
		return new StundentafelControllerImpl(serviceFactory.getStundentafelService(), serviceFactory.getStundentafelTransferService());
	}

}
