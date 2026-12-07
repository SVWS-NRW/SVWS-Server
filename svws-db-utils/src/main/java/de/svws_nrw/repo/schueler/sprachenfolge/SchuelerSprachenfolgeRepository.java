package de.svws_nrw.repo.schueler.sprachenfolge;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachenfolge;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Tabelle der Sprachenfolge (Sprachbelegungen) der Schüler.
 */
public interface SchuelerSprachenfolgeRepository extends Repository<DTOSchuelerSprachenfolge> {

	/**
	 * Bestimmt die Schüler-Sprachenfolge-Datenbank-Objekte für die übergebenen Schüler-IDs
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Liste mit den DB-DTOs
	 */
	List<DTOSchuelerSprachenfolge> getListBySchuelerIds(Collection<Long> idsSchueler);

	/**
	 * Bestimmt die Schüler-Sprachenfolge-Datenbank-Objekte für die übergebenen Schüler-IDs und gibt diese als Map zurück,
	 * welche die Schüler-ID als Schlüssel verwendet.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Map mit den DB-DTOs
	 */
	Map<Long, List<DTOSchuelerSprachenfolge>> getMapBySchuelerIds(Collection<Long> idsSchueler);

	/**
	 * Bestimmt die Sprachbelegungen des Schülers mit der übergebenen ID.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return die Liste mit den DB-DTOs, leer wenn keine vorhanden sind
	 */
	List<DTOSchuelerSprachenfolge> getListBySchuelerId(long idSchueler);

	/**
	 * Bestimmt die Sprachbelegungen des Schülers mit der übergebenen ID zu dem übergebenen Sprachkürzel. Fachlich gibt es je Schüler
	 * und Sprachkürzel höchstens eine Belegung, die Liste erlaubt dem Aufrufer jedoch das Erkennen inkonsistenter Daten.
	 *
	 * @param idSchueler   die ID des Schülers
	 * @param sprache      das Sprachkürzel
	 *
	 * @return die Liste mit den DB-DTOs, leer wenn keine vorhanden sind
	 */
	List<DTOSchuelerSprachenfolge> getListBySchuelerIdAndSprache(long idSchueler, String sprache);

}
