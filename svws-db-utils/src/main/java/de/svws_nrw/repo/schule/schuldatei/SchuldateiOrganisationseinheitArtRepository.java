package de.svws_nrw.repo.schule.schuldatei;

import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheitArt;
import de.svws_nrw.repo.RepositoryBase;

/**
 * Das Interface für ein Repository der SVWS-Datenbank zum Zugriff auf die Arten der Organisationseinheiten des von der Schule
 * abgerufenen Standes der Schuldatei. Der Schlüssel ist der Code der Art. Die Organisationseinheiten verweisen auf die Arten,
 * diese müssen daher vor ihnen angelegt und nach ihnen entfernt werden.
 */
public interface SchuldateiOrganisationseinheitArtRepository extends RepositoryBase<DTOSchuldateiOrganisationseinheitArt, Long> {

	/**
	 * Entfernt alle Arten mit einer einzigen Anfrage, ohne sie vorher zu laden.
	 */
	void deleteAll();

}
