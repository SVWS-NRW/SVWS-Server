package de.svws_nrw.repo.schule.schuldatei;

import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiState;
import de.svws_nrw.repo.RepositoryBase;

/**
 * Das Interface für ein Repository der SVWS-Datenbank zum Zugriff auf den von der Schule abgerufenen Stand der
 * Schuldatei. Es gibt höchstens einen Datensatz mit der ID 1.
 */
public interface SchuldateiStateRepository extends RepositoryBase<DTOSchuldateiState, Long> {

	// Hier sollten ggf. weitere spezifische Funktionen ergänzt werden

}
