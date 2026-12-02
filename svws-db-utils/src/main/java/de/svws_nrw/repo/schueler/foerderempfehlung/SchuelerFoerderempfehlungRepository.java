package de.svws_nrw.repo.schueler.foerderempfehlung;

import java.util.List;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerFoerderempfehlung;
import de.svws_nrw.repo.BulkDeletionRepository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Förderempfehlungen der Schüler in der SVWS-Datenbank.
 * Die Förderempfehlungen werden über ihre GUID identifiziert.
 */
public interface SchuelerFoerderempfehlungRepository extends BulkDeletionRepository<DTOSchuelerFoerderempfehlung, String> {

	/**
	 * Bestimmt die Förderempfehlungen, die zu dem Lernabschnitt mit der übergebenen ID gehören.
	 *
	 * @param idLernabschnitt   die ID des Lernabschnitts
	 *
	 * @return die Förderempfehlungen oder eine leere Liste, wenn keine gefunden wurden
	 */
	List<DTOSchuelerFoerderempfehlung> findListByLernabschnitt(long idLernabschnitt);

}
