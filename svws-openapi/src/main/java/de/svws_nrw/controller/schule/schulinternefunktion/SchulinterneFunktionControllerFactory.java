package de.svws_nrw.controller.schule.schulinternefunktion;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Factory für den {@link SchulinterneFunktionController}.
 */
public final class SchulinterneFunktionControllerFactory {

	private final EigeneSchuleServiceFactory serviceFactory;

	private SchulinterneFunktionControllerFactory(final EigeneSchuleServiceFactory eigeneSchuleServiceFactory) {
		this.serviceFactory = eigeneSchuleServiceFactory;
	}

	private static SchulinterneFunktionControllerFactory getNewInstance(final HttpServletRequest request, final BenutzerKompetenz kompetenz) {
		DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, kompetenz);
		final var serviceFactory = EigeneSchuleServiceFactory.getNewInstance(EigeneSchuleRepositoryFactory.getNewInstance());
		return new SchulinterneFunktionControllerFactory(serviceFactory);
	}

	/**
	 * Lesezugriff im Stable-Modus. Keine besonderen Benutzerkompetenzen erforderlich.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine {@link SchulinterneFunktionControllerFactory}-Instanz
	 */
	public static SchulinterneFunktionControllerFactory withReadAccess(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.KEINE);
	}

	/**
	 * Schreibzugriff im Stable-Modus. Erfordert {@link BenutzerKompetenz#KATALOG_EINTRAEGE_AENDERN}.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine {@link SchulinterneFunktionControllerFactory}-Instanz
	 */
	public static SchulinterneFunktionControllerFactory withWriteAccess(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.KATALOG_EINTRAEGE_AENDERN);
	}

	/**
	 * Löschzugriff im Stable-Modus. Erfordert {@link BenutzerKompetenz#KATALOG_EINTRAEGE_LOESCHEN}.
	 *
	 * @param request die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine {@link SchulinterneFunktionControllerFactory}-Instanz
	 */
	public static SchulinterneFunktionControllerFactory withDeleteAccess(final HttpServletRequest request) {
		return getNewInstance(request, BenutzerKompetenz.KATALOG_EINTRAEGE_LOESCHEN);
	}

	/**
	 * Erstellt einen neuen {@link SchulinterneFunktionController}.
	 *
	 * @return ein neuer {@link SchulinterneFunktionControllerImpl} mit dem konfigurierten Service
	 */
	public SchulinterneFunktionController getController() {
		return new SchulinterneFunktionControllerImpl(serviceFactory.getSchulinterneFunktionService());
	}

}
