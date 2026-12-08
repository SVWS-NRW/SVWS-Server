package de.svws_nrw.repo.schueler.telefon;

import java.util.Collection;
import java.util.List;

import de.svws_nrw.db.dto.current.schild.erzieher.DTOSchuelerTelefon;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Telefoneinträge der Schüler in der SVWS-Datenbank.
 */
public interface SchuelerTelefonRepository extends Repository<DTOSchuelerTelefon> {

	/**
	 * Bestimmt die Telefoneinträge des Schülers mit der übergebenen ID.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Telefoneinträge oder eine leere Liste, wenn keine vorhanden sind
	 */
	List<DTOSchuelerTelefon> getListBySchuelerId(long idSchueler);

	/**
	 * Bestimmt die Telefoneinträge der Schüler mit den übergebenen IDs, bei denen eine Telefonnummer eingetragen ist.
	 * Einträge ohne oder mit leerer Telefonnummer werden nicht geliefert.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Telefoneinträge oder eine leere Liste, wenn keine IDs übergeben wurden oder keine Einträge vorhanden sind
	 */
	List<DTOSchuelerTelefon> getListWithTelefonnummerBySchuelerIds(Collection<Long> idsSchueler);

}
