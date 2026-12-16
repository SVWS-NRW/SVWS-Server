package de.svws_nrw.repo.schueler.leistungsdaten;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository der SVWS-Datenbank zum Zugriff auf die Schüler-Leistungsdaten
 */
public interface SchuelerLeistungsdatenRepository extends Repository<DTOSchuelerLeistungsdaten> {

	/**
	 * Ermittelt eine Liste aller Leistungsdaten, welche den Lernabschnitten mit den übergebenen IDs
	 * zugeordnet sind.
	 *
	 * @param idsLernabschnitte   die IDs der Lernabschnitte
	 *
	 * @return die Liste mit den Leistungsdaten
	 */
	List<DTOSchuelerLeistungsdaten> findListByLernabschnitt(Collection<Long> idsLernabschnitte);

	/**
	 * Ermittelt eine Liste aller Leistungsdaten, welche dem übergebenen Kurs zugeordnet sind.
	 *
	 * @param idKurs die ID des Kurses
	 *
	 * @return die Liste mit den Leistungsdaten
	 */
	List<DTOSchuelerLeistungsdaten> findListByKurs(long idKurs);

	/**
	 * Setzt den Fachlehrer in allen Leistungsdaten der Kurse mit einer einzigen Anfrage.
	 *
	 * @param idsKurse   die IDs der Kurse
	 * @param idLehrer   die ID des Fachlehrers oder null
	 */
	void updateFachlehrerByKurse(Collection<Long> idsKurse, Long idLehrer);

	/**
	 * Setzt das Fach in allen Leistungsdaten der Kurse, die ein anderes Fach haben, mit einer einzigen Anfrage.
	 *
	 * @param idsKurse     die IDs der Kurse
	 * @param idFach       die ID des Faches
	 * @param sortierung   die Sortierung des Faches, sie wird in die Leistungsdaten übernommen
	 */
	void updateFachByKurse(Collection<Long> idsKurse, long idFach, Integer sortierung);

	/**
	 * Setzt die Schulnummer bei externem Unterricht in allen Leistungsdaten der Kurse mit einer einzigen Anfrage.
	 *
	 * @param idsKurse      die IDs der Kurse
	 * @param schulnummer   die Schulnummer oder null
	 */
	void updateSchulnummerByKurse(Collection<Long> idsKurse, Integer schulnummer);

	/**
	 * Ermittelt, welche Abiturfächer in den Leistungsdaten der Kurse vorkommen, deren allgemeine Kursart von der
	 * übergebenen abweicht.
	 *
	 * @param idsKurse      die IDs der Kurse
	 * @param kursartAllg   die allgemeine Kursart
	 *
	 * @return die verschiedenen Abiturfächer, null steht für Leistungsdaten ohne Abiturfach
	 */
	List<String> findAbifaecherByKurseAndAbweichenderKursart(Collection<Long> idsKurse, String kursartAllg);

	/**
	 * Setzt die Kursart und das Abiturfach in allen Leistungsdaten der Kurse, die das angegebene Abiturfach und eine
	 * abweichende allgemeine Kursart haben, mit einer einzigen Anfrage.
	 *
	 * @param idsKurse      die IDs der Kurse
	 * @param abifach       das bisherige Abiturfach der zu ändernden Leistungsdaten oder null
	 * @param kursartAllg   die neue allgemeine Kursart
	 * @param kursart       die neue Kursart
	 * @param abifachNeu    das neue Abiturfach oder null
	 */
	void updateKursartByKurseAndAbifach(Collection<Long> idsKurse, String abifach, String kursartAllg, String kursart, String abifachNeu);

	/**
	 * Ermittelt die Schüler, die ein Fach in einem Lernabschnitt mehrfach hätten, wenn alle übergebenen Kurse dieses Fach
	 * bekommen.
	 *
	 * @param idsKurse   die IDs der Kurse
	 * @param idFach     die ID des Faches
	 *
	 * @return die IDs der Schüler
	 */
	List<Long> findIdsSchuelerMitDoppeltemFach(Collection<Long> idsKurse, long idFach);

	/**
	 * Ermittelt die Leistungsdaten, zu denen Teilleistungen mit einer Note eingetragen sind. Teilleistungen ohne Note werden
	 * zu Beginn des Halbjahres automatisch angelegt und zählen daher nicht.
	 *
	 * @param idsLeistungsdaten   die IDs der Leistungsdaten
	 *
	 * @return die IDs der Leistungsdaten mit benoteten Teilleistungen
	 */
	List<Long> findIdsWithTeilleistungsnoten(Collection<Long> idsLeistungsdaten);


	/**
	 * Ermittelt eine Liste aller Leistungsdaten, welche den Lernabschnitten mit den übergebenen IDs
	 * zugeordnet sind und wo einer der übergeben Lehrer der Fachlehrer ist.
	 *
	 * @param idsLernabschnitte   die IDs der Lernabschnitte
	 * @param idsFachlehrer       die IDs der Fachlehrer
	 *
	 * @return die Liste mit den Leistungsdaten
	 */
	List<DTOSchuelerLeistungsdaten> findListByLernabschnittAndFachlehrer(Collection<Long> idsLernabschnitte, Collection<Long> idsFachlehrer);

	/**
	 * Ermittelt eine Liste aller Leistungsdaten, welche den Lernabschnitten mit den übergebenen IDs
	 * aus der ersten Collection zugeordnet sind und wo einer der übergeben Lehrer der Fachlehrer oder
	 * welche den Lernabschnitten mit den übergebenen IDs aus der zweiten Collection zugeordnet sind.
	 *
	 * @param idsLernabschnitte    die IDs der Lernabschnitte, wo Leistungsdaten nur übernommen werden, wenn auch ein Fachlehrer zugeordnet ist
	 * @param idsFachlehrer        die IDs der Fachlehrer
	 * @param idsLernabschnitte2   die IDs der Lernabschnitte, wo alle Leistungsdaten übernommen werden
	 *
	 * @return die Liste mit den Leistungsdaten
	 */
	List<DTOSchuelerLeistungsdaten> findListByLernabschnittAndFachlehrerOrLernabschnitt(Collection<Long> idsLernabschnitte, Collection<Long> idsFachlehrer,
			Collection<Long> idsLernabschnitte2);


	/**
	 * Ermittelt eine Liste aller Leistungsdaten, welche den Lernabschnitten mit den übergebenen IDs
	 * zugeordnet sind und welche einem der übergeben Faecher zugeordnet ist.
	 *
	 * @param idsLernabschnitte   die IDs der Lernabschnitte
	 * @param idsFaecher          die IDs der Faecher
	 *
	 * @return die Liste mit den Leistungsdaten
	 */
	List<DTOSchuelerLeistungsdaten> findListByLernabschnittAndFach(Collection<Long> idsLernabschnitte, Collection<Long> idsFaecher);

	/**
	 * Ermittelt eine Liste aller Leistungsdaten der Lernabschnitte mit der Wechselnummer 0 im angegebenen Schuljahresabschnitt,
	 * bei denen einer der übergebenen Lehrer der Fachlehrer oder die Zusatzkraft ist.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param idsLehrer                die IDs der Lehrer
	 *
	 * @return die Liste mit den Leistungsdaten, ggf. leer
	 */
	List<DTOSchuelerLeistungsdaten> findListBySchuljahresabschnittAndLehrer(long idSchuljahresabschnitt, Collection<Long> idsLehrer);

	/**
	 * Gibt die Leistungsdaten in den Fächern zurück, die zu den aktuellen Lernabschnitten (Wechselnummer 0) des Schuljahresabschnitts
	 * gehören. Die Lernabschnitte werden dabei nicht geladen.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param idsFaecher               die IDs der Fächer
	 *
	 * @return die Leistungsdaten, eine leere Liste ohne Fächer
	 */
	List<DTOSchuelerLeistungsdaten> findListBySchuljahresabschnittAndFaecher(long idSchuljahresabschnitt, Collection<Long> idsFaecher);

	/**
	 * Bestimmt mit einer Abfrage die Kursarten der Schüler in den Fächern im letzten Abschnitt des Schuljahres, ohne die Lernabschnitte
	 * und Leistungsdaten zu laden. Berücksichtigt werden nur die aktuellen Lernabschnitte (Wechselnummer 0) und nur die übergebenen
	 * Kursarten. Hat ein Schüler mehrere Leistungsdaten im Fach, so zählt der erste Treffer.
	 *
	 * @param schuljahr     das Schuljahr
	 * @param idsSchueler   die IDs der Schüler
	 * @param idsFaecher    die IDs der Fächer
	 * @param kursarten     die zu berücksichtigenden Kursarten
	 *
	 * @return die Kursart je ID des Schülers und ID des Fachs
	 */
	HashMap2D<Long, Long, String> getMap2DKursartOfLastAbschnitt(int schuljahr, Collection<Long> idsSchueler, Collection<Long> idsFaecher,
			Collection<String> kursarten);

	/**
	 * Zu der übergebenen Menge von SchuelerLernabschnittsdaten-IDs werden alle Schülerleistungsdaten dieser Abschnitte als Liste
	 * zugeordnet zu der ID des Lernabschnittes zurückgegeben.
	 *
	 * @param idsAbschnitte   die IDs der Schueler-Lernabschnittsdaten, für welche die Schülerleistungsdaten zurückgegeben werden sollen
	 *
	 * @return die Map mit der Zuordnung der Liste der Leistungsdaten zu den Lernabschnitts-IDs
	 */
	Map<Long, List<DTOSchuelerLeistungsdaten>> getMapListByLernabschnittsIds(Collection<Long> idsAbschnitte);

	/**
	 * Zu der übergebenen Menge von SchuelerLernabschnittsdaten-IDs werden alle Schülerleistungsdaten dieser Abschnitte in einer HashMap2D zurückgegeben,
	 * wobei die erste Schlüssel-Ebene die SchuljahresabschnittID und die zweite Schlüssel-Ebene die Fach-IDs enthält. Die Werte der Map sind die entsprechenden
	 * Schülerleistungsdaten-Objekte. Es werden nur die Schülerleistungsdaten zurückgegeben, welche den übergebenen Lernabschnitts-IDs zugeordnet sind.
	 *
	 * @param idsAbschnitte   die IDs der SchuelerLernabschnittsdaten-Objekte, für welche die Schülerleistungsdaten zurückgegeben werden sollen
	 *
	 * @return die Map mit den Lernabschnitts-IDs pro Schüler nach Abschnitts-IDs und Fach-IDs
	 */
	HashMap2D<Long, Long, DTOSchuelerLeistungsdaten> getMapByLernabschnittsIds(Collection<Long> idsAbschnitte);

}
