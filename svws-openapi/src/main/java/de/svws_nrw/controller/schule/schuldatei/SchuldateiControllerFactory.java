package de.svws_nrw.controller.schule.schuldatei;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiStateRepositoryFactory;
import de.svws_nrw.service.schule.schuldatei.SchuldateiServiceFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Factory für den {@link SchuldateiController}.
 */
public final class SchuldateiControllerFactory {

	private final SchuldateiServiceFactory serviceFactory;

	private SchuldateiControllerFactory(final SchuldateiServiceFactory serviceFactory) {
		this.serviceFactory = serviceFactory;
	}

	/**
	 * Erstellt eine Factory-Instanz für den Zugriff durch Administratoren der Schule.
	 * <p>
	 * Erfordert die Kompetenz {@link BenutzerKompetenz#ADMIN}.
	 * </p>
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine {@link SchuldateiControllerFactory}-Instanz
	 */
	public static SchuldateiControllerFactory withAdminAccess(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.ADMIN);
	}

	/**
	 * Erstellt eine Factory-Instanz für den lesenden Zugriff auf die Daten der Schuldatei, die auch außerhalb der
	 * Administration benötigt werden (z.B. die Teilstandorte, die Organisationseinheiten der Schulen und der Schulen-Katalog). Es werden keine
	 * besonderen Benutzerkompetenzen benötigt.
	 *
	 * @param request   die HTTP-Anfrage zur Initialisierung der Datenbankverbindung
	 *
	 * @return eine {@link SchuldateiControllerFactory}-Instanz
	 */
	public static SchuldateiControllerFactory withReadAccess(final HttpServletRequest request) {
		return getNewInstance(request, ServerMode.STABLE, BenutzerKompetenz.KEINE);
	}

	private static SchuldateiControllerFactory getNewInstance(final HttpServletRequest request, final ServerMode mode, final BenutzerKompetenz kompetenz) {
		DBBenutzerUtils.getDBConnection(request, mode, kompetenz);
		return new SchuldateiControllerFactory(SchuldateiServiceFactory.getNewInstance(SchuldateiStateRepositoryFactory.getNewInstance(),
				EigeneSchuleRepositoryFactory.getNewInstance()));
	}

	/**
	 * Erstellt einen neuen {@link SchuldateiController}.
	 *
	 * @return ein neuer {@link SchuldateiControllerImpl} mit dem konfigurierten Service
	 */
	public SchuldateiController getController() {
		return new SchuldateiControllerImpl(serviceFactory.getService());
	}

}
