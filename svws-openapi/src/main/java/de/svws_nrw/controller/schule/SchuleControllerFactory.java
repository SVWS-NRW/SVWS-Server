package de.svws_nrw.controller.schule;

import de.svws_nrw.controller.schule.schulgliederung.SchuleSchulgliederungController;
import de.svws_nrw.controller.schule.schulgliederung.SchuleSchulgliederungControllerImpl;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Factory für die Controller im Bereich der Schule. Derzeit stellt sie den {@link SchuleSchulgliederungController} bereit.
 */
public final class SchuleControllerFactory {

	private final EigeneSchuleServiceFactory serviceFactory;

	private SchuleControllerFactory(final EigeneSchuleServiceFactory serviceFactory) {
		this.serviceFactory = serviceFactory;
	}

	private static SchuleControllerFactory getNewInstance(final HttpServletRequest request, final BenutzerKompetenz kompetenz) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, kompetenz);
		final var serviceFactory = EigeneSchuleServiceFactory.getNewInstance(EigeneSchuleRepositoryFactory.getNewInstance());
		return new SchuleControllerFactory(serviceFactory);
	}

	/**
	 * Schreib- und Löschzugriff im Modus STABLE. Erfordert {@link BenutzerKompetenz#SCHULBEZOGENE_DATEN_AENDERN}.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine {@link SchuleControllerFactory}-Instanz
	 */
	public static SchuleControllerFactory withWriteAccess(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.SCHULBEZOGENE_DATEN_AENDERN);
	}

	/**
	 * Erstellt einen neuen {@link SchuleSchulgliederungController}.
	 *
	 * @return ein neuer {@link SchuleSchulgliederungControllerImpl} mit dem konfigurierten Service
	 */
	public SchuleSchulgliederungController getSchulgliederungController() {
		return new SchuleSchulgliederungControllerImpl(serviceFactory.getSchuleSchulgliederungService());
	}

}
