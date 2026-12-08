package de.svws_nrw.repo.schueler.sprachpruefung;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachpruefungen;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Tabelle der Sprachprüfungen der Schüler.
 */
public interface SchuelerSprachpruefungRepository extends Repository<DTOSchuelerSprachpruefungen> {

	/**
	 * Bestimmt die Schüler-Sprachprüfungen-Datenbank-Objekte für die übergebenen Schüler-IDs
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Liste mit den DB-DTOs
	 */
	List<DTOSchuelerSprachpruefungen> getListBySchuelerIds(Collection<Long> idsSchueler);

	/**
	 * Bestimmt die Schüler-Sprachprüfungen-Datenbank-Objekte für die übergebenen Schüler-IDs und gibt diese als Map zurück,
	 * welche die Schüler-ID als Schlüssel verwendet.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Map mit den DB-DTOs
	 */
	Map<Long, List<DTOSchuelerSprachpruefungen>> getMapBySchuelerIds(Collection<Long> idsSchueler);

	/**
	 * Bestimmt die Sprachprüfungen des Schülers mit der übergebenen ID.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Liste mit den DB-DTOs, leer wenn keine vorhanden sind
	 */
	List<DTOSchuelerSprachpruefungen> getListBySchuelerId(long idSchueler);

}
