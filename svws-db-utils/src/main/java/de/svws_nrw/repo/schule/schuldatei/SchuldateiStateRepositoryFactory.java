package de.svws_nrw.repo.schule.schuldatei;

import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheit;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheitArt;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiState;
import de.svws_nrw.repo.RepositoryFactory;

/**
 * Eine Factory zum Erstellen der Repositories für den Stand der Schuldatei.
 */
public final class SchuldateiStateRepositoryFactory extends RepositoryFactory {

	private SchuldateiStateRepositoryFactory() {
		// nur über getNewInstance
	}

	/**
	 * Erstellt eine neue Factory-Instanz
	 *
	 * @return die neue Factory
	 */
	public static SchuldateiStateRepositoryFactory getNewInstance() {
		return new SchuldateiStateRepositoryFactory();
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOSchuldateiState}.
	 *
	 * @return das Repository-Objekt
	 */
	public SchuldateiStateRepository getRepository() {
		return getOrCreate(SchuldateiStateRepository.class, () -> new SchuldateiStateRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOSchuldateiOrganisationseinheit}.
	 *
	 * @return das Repository-Objekt
	 */
	public SchuldateiOrganisationseinheitRepository getOrganisationseinheitRepository() {
		return getOrCreate(SchuldateiOrganisationseinheitRepository.class, () -> new SchuldateiOrganisationseinheitRepositoryImpl(conn));
	}

	/**
	 * Erstellt ein neues Repository für {@link DTOSchuldateiOrganisationseinheitArt}.
	 *
	 * @return das Repository-Objekt
	 */
	public SchuldateiOrganisationseinheitArtRepository getOrganisationseinheitArtRepository() {
		return getOrCreate(SchuldateiOrganisationseinheitArtRepository.class, () -> new SchuldateiOrganisationseinheitArtRepositoryImpl(conn));
	}

}
