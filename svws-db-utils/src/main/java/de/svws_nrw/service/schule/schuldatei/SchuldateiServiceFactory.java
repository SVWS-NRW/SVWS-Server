package de.svws_nrw.service.schule.schuldatei;

import java.time.Clock;

import de.svws_nrw.repo.DbConnectionProvider;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiStateRepositoryFactory;
import de.svws_nrw.schulen.v1.webservice.SchuldateiWebservice;

/**
 * Eine Factory zum Erstellen des {@link SchuldateiService}.
 */
public final class SchuldateiServiceFactory {

	private final SchuldateiStateRepositoryFactory repoFactory;

	private final EigeneSchuleRepositoryFactory eigeneSchuleRepoFactory;

	private SchuldateiServiceFactory(final SchuldateiStateRepositoryFactory repoFactory, final EigeneSchuleRepositoryFactory eigeneSchuleRepoFactory) {
		this.repoFactory = repoFactory;
		this.eigeneSchuleRepoFactory = eigeneSchuleRepoFactory;
	}

	/**
	 * Erstellt eine neue Factory-Instanz
	 *
	 * @param repoFactory              die Factory für das Repository des Standes der Schuldatei
	 * @param eigeneSchuleRepoFactory   die Factory für die Repositories der Schule (u.a. Schuljahresabschnitte)
	 *
	 * @return die neue Factory
	 */
	public static SchuldateiServiceFactory getNewInstance(final SchuldateiStateRepositoryFactory repoFactory, final EigeneSchuleRepositoryFactory eigeneSchuleRepoFactory) {
		return new SchuldateiServiceFactory(repoFactory, eigeneSchuleRepoFactory);
	}

	/**
	 * Erstellt einen neuen Service, welcher die Schuldatei vom Webservice des Landes NRW abruft. Der Webservice mit seinem HttpClient
	 * wird erst beim Abruf erzeugt: Der Service wird bei jeder Anfrage erstellt, ein Abruf ist aber selten (höchstens einmal am Tag).
	 *
	 * @return der Service
	 */
	public SchuldateiService getService() {
		return new SchuldateiService(repoFactory.getRepository(), repoFactory.getOrganisationseinheitRepository(), repoFactory.getOrganisationseinheitArtRepository(),
				eigeneSchuleRepoFactory.getSchuljahresabschnitteRepository(), () -> new SchuldateiWebservice().fetchSchuldatei(), Clock.systemUTC(),
				() -> DbConnectionProvider.getConnection().getDBSchema());
	}

}
