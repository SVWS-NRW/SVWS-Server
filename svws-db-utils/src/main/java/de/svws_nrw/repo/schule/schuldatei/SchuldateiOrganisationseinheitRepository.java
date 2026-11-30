package de.svws_nrw.repo.schule.schuldatei;

import java.util.Collection;
import java.util.List;

import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheit;
import de.svws_nrw.repo.RepositoryBase;
import de.svws_nrw.repo.RepositoryException;

/**
 * Das Interface für ein Repository der SVWS-Datenbank zum Zugriff auf die Organisationseinheiten des von der Schule abgerufenen
 * Standes der Schuldatei. Der Schlüssel ist die Schulnummer.
 */
public interface SchuldateiOrganisationseinheitRepository extends RepositoryBase<DTOSchuldateiOrganisationseinheit, String> {

	/**
	 * Liefert alle Organisationseinheiten einer Art.
	 *
	 * @param art   die Art (z.B. 1 für Schule)
	 *
	 * @return die Organisationseinheiten
	 */
	List<DTOSchuldateiOrganisationseinheit> findByArt(long art);

	/**
	 * Legt die Organisationseinheiten blockweise mit mehrzeiligen INSERT-Anweisungen an. Die Zeilen werden in Blöcken von höchstens
	 * {@value SchuldateiOrganisationseinheitRepositoryImpl#BLOCK_SIZE} Zeilen (und etwa einem Megabyte Text) geschrieben. Ein einzelnes
	 * INSERT je Zeile würde bei einer Datenbank mit Netzlatenz sehr lange dauern, da jede Zeile eine Antwort der Datenbank abwartet. Die Werte werden
	 * nur als Parameter übergeben.
	 *
	 * @param entities   die Organisationseinheiten
	 *
	 * @throws RepositoryException   falls die Zeilen nicht angelegt werden können
	 */
	void insertAll(Collection<DTOSchuldateiOrganisationseinheit> entities);

	/**
	 * Entfernt alle Organisationseinheiten mit einer einzigen Anfrage, ohne sie vorher zu laden.
	 */
	void deleteAll();

}
