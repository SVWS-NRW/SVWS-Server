package de.svws_nrw.repo.schueler;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Schüler-Tabelle der SVWS-Datenbank
 */
public interface SchuelerRepository extends Repository<DTOSchueler> {

	/**
	 * Gibt die Liste aller aktiven, nicht gelöschten Schüler zurück, welche in dem übergebenen
	 * Schuljahresabschnitt sind.
	 *
	 * @param idSchuljahresabschnitt   die ID des aktuellen Lernabschnittes
	 *
	 * @return die Liste der Schüler
	 */
	List<DTOSchueler> getListAktiveBySchuljahresabschnitt(long idSchuljahresabschnitt);

	/**
	 * Gibt eine Map aller aktiven, nicht gelöschten Schüler zugeordnet zu ihrer ID zurück,
	 * welche in dem übergebenen Schuljahresabschnitt sind.
	 *
	 * @param idSchuljahresabschnitt   die ID des aktuellen Lernabschnittes
	 *
	 * @return die Map mit den Schülern zugeordnet zu ihrer ID
	 */
	Map<Long, DTOSchueler> getMapAktiveBySchuljahresabschnitt(long idSchuljahresabschnitt);

	/**
	 * Gibt die Liste aller nicht gelöschten Schüler mit einem angegebenen Status zurück,
	 * welche in dem übergebenen Schuljahresabschnitt sind.
	 *
	 * @param idSchuljahresabschnitt   die ID des aktuellen Lernabschnittes
	 * @param status                   eine Menge mit den erlaubten Status-Ids
	 *
	 * @return die Liste der Schüler
	 */
	List<DTOSchueler> getListByStatusAndSchuljahresabschnitt(long idSchuljahresabschnitt, Collection<Long> status);

	/**
	 * Gibt die Map aller nicht gelöschten Schüler mit einem angegebenen Status zugeordnet
	 * zu ihrer ID zurück, welche in dem übergebenen Schuljahresabschnitt sind.
	 *
	 * @param idSchuljahresabschnitt   die ID des aktuellen Lernabschnittes
	 * @param status                   eine Menge mit den erlaubten Status-Ids
	 *
	 * @return die Map mit den Schülern zugeordnet zu ihrer ID
	 */
	Map<Long, DTOSchueler> getMapByStatusAndSchuljahresabschnitt(long idSchuljahresabschnitt, Collection<Long> status);

	/**
	 * Gibt die Liste aller nicht gelöschten Schüler mit einem angegebenen Status zurück,
	 * welche in einem der übergebenen Schuljahresabschnitte sind.
	 *
	 * @param idsSchuljahresabschnitte   die IDs der Lernabschnitte
	 * @param status                     eine Menge mit den erlaubten Status-Ids
	 *
	 * @return die Liste der Schüler
	 */
	List<DTOSchueler> getListByStatusAndSchuljahresabschnitte(Collection<Long> idsSchuljahresabschnitte, Collection<Long> status);

	/**
	 * Gibt die Map aller nicht gelöschten Schüler mit einem angegebenen Status zugeordnet
	 * zu ihrer ID zurück, welche in einem der übergebenen Schuljahresabschnitte sind.
	 *
	 * @param idsSchuljahresabschnitte   die IDs der Lernabschnitte
	 * @param status                     eine Menge mit den erlaubten Status-Ids
	 *
	 * @return die Map mit den Schülern zugeordnet zu ihrer ID
	 */
	Map<Long, DTOSchueler> getMapByStatusAndSchuljahresabschnitte(Collection<Long> idsSchuljahresabschnitte, Collection<Long> status);

	/**
	 * Gibt die Liste aller Schüler ohne Löschvermerk zurück, unabhängig vom Schuljahresabschnitt.
	 * Ein nicht gesetzter Löschvermerk (NULL) wird dabei wie ein nicht vorhandener Löschvermerk behandelt.
	 *
	 * @param nurAktive   gibt an, ob nur Schüler mit dem Status {@code AKTIV} zurückgegeben werden sollen
	 *
	 * @return die Liste der Schüler
	 */
	List<DTOSchueler> getListNichtGeloescht(boolean nurAktive);

	/**
	 * Gibt die IDs aller Schüler zurück, unabhängig von Status und Löschvermerk.
	 *
	 * @return die aufsteigend sortierten IDs aller Schüler
	 */
	List<Long> getAllIds();

	/**
	 * Prüft, ob ein Schüler mit der übergebenen ID existiert.
	 *
	 * @param idSchueler   die ID des Schülers
	 *
	 * @return {@code true}, wenn ein Eintrag gefunden wurde, sonst {@code false}
	 */
	boolean existsById(Long idSchueler);

	/**
	 * Gibt die Menge der IDs zurück, für die ein Schüler ohne Löschvermerk in der Datenbank existiert. Es wird nur
	 * eine einzige Abfrage auf die IDs ausgeführt, die Schüler-Entitäten werden nicht geladen.
	 *
	 * @param ids   die zu prüfenden IDs
	 *
	 * @return die Menge der IDs, zu denen ein Schüler ohne Löschvermerk gefunden wurde
	 */
	Set<Long> existsByIdsWithoutLoeschvermerk(Collection<Long> ids);

	/**
	 * Gibt die Liste der Schüler zurück, deren Nachname, vollständiger Vorname und Geburtsdatum mit den
	 * übergebenen Werten übereinstimmen. Der vollständige Vorname eines Schülers ist das Feld mit allen
	 * Vornamen, sofern es gesetzt ist, andernfalls der Vorname. Der Vergleich der Namen erfolgt ohne
	 * Beachtung der Groß-/Kleinschreibung und ohne führende oder nachfolgende Leerzeichen.
	 *
	 * @param nachname      der Nachname des Schülers
	 * @param alleVornamen  alle Vornamen des Schülers, mit je einem Leerzeichen zwischen den Namensteilen
	 * @param geburtsdatum  das Geburtsdatum im ISO-Format (yyyy-MM-dd)
	 *
	 * @return die Liste der übereinstimmenden Schüler
	 */
	List<DTOSchueler> findByNachnameAndVornamenAndGeburtsdatum(String nachname, String alleVornamen, String geburtsdatum);

}
