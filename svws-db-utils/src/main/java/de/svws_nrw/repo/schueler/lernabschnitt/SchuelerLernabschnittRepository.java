package de.svws_nrw.repo.schueler.lernabschnitt;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.repo.Repository;

/**
 * Das Interface für ein Repository zum Zugriff auf die Schüler-Lernabschnittsdaten-Tabelle der SVWS-Datenbank
 */
public interface SchuelerLernabschnittRepository extends Repository<DTOSchuelerLernabschnittsdaten> {

	/**
	 * Prüft, ob Lernabschnittsdaten mit der übergebenen ID in der Datenbank existieren.
	 *
	 * @param idLernabschnitt   die ID der Lernabschnittsdaten
	 *
	 * @return {@code true}, wenn ein Eintrag gefunden wurde, sonst {@code false}
	 */
	boolean existsById(long idLernabschnitt);

	/**
	 * Ermittelt die Lernabschnittsdaten einer Klasse in einem Schuljahresabschnitt.
	 *
	 * @param idKlasse die Schild-Klasse
	 * @param idSchuljahresabschnitt der Schuljahresabschnitt
	 * @return die zugehörigen Lernabschnittsdaten
	 */
	List<DTOSchuelerLernabschnittsdaten> findListByKlasseAndSchuljahresabschnitt(long idKlasse, long idSchuljahresabschnitt);

	/**
	 * Ermittelt alle Lernabschnittsdaten eines Schülers in einem Schuljahresabschnitt. Dabei werden
	 * auch die Lernabschnitte vor einem Wechsel (WechselNr ungleich 0) berücksichtigt.
	 *
	 * @param idSchueler die ID des Schülers
	 * @param idSchuljahresabschnitt die ID des Schuljahresabschnitts
	 * @return die zugehörigen Lernabschnittsdaten sortiert nach ihrer ID oder eine leere Liste, wenn keine gefunden wurden
	 */
	List<DTOSchuelerLernabschnittsdaten> findListBySchuelerAndSchuljahresabschnitt(long idSchueler, long idSchuljahresabschnitt);

	/**
	 * Ermittelt alle Lernabschnittsdaten eines Schuljahresabschnitts einschließlich früherer Wechselstände.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Lernabschnittsdaten des Schuljahresabschnitts
	 */
	List<DTOSchuelerLernabschnittsdaten> findListBySchuljahresabschnitt(long idSchuljahresabschnitt);

	/**
	 * Ermittelt alle Lernabschnittsdaten der Schüler mit den übergebenen IDs über alle Schuljahresabschnitte. Dabei werden
	 * auch die Lernabschnitte vor einem Wechsel (WechselNr ungleich 0) berücksichtigt.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Lernabschnittsdaten sortiert nach Schüler-ID, Schuljahresabschnitt und Wechsel-Nr. oder eine leere Liste,
	 *         wenn keine IDs übergeben oder keine Lernabschnitte gefunden wurden
	 */
	List<DTOSchuelerLernabschnittsdaten> findListBySchuelerIDs(Collection<Long> idsSchueler);

	/**
	 * Bestimmt die Zuordnung der Schüler-IDs zu den Klassen mit den übergebenen IDs.
	 *
	 * @param idsKlassen   die IDs der Klassen
	 *
	 * @return die Zuordnung
	 */
	Map<Long, List<Long>> getMapKlassenSchueler(Collection<Long> idsKlassen);

	/**
	 * Bestimmt die Zuordnung der Schüler-IDs zu den Klassen mit den übergebenen IDs. Berücksichtigt werden nur die
	 * aktuellen Lernabschnitte der Schüler (WechselNr = 0), nicht die Lernabschnitte vor einem Klassenwechsel innerhalb
	 * des Schuljahresabschnitts.
	 *
	 * @param idsKlassen   die IDs der Klassen
	 *
	 * @return die Zuordnung, bzw. eine leere Map, wenn keine IDs übergeben wurden
	 */
	Map<Long, List<Long>> getMapKlassenSchuelerAktuell(Collection<Long> idsKlassen);

	/**
	 * Gibt die aktuellen Lernabschnitte (WechselNr = 0) der Schüler der übergebenen Klassen zurück.
	 *
	 * @param idsKlassen   die IDs der Klassen
	 *
	 * @return die Lernabschnitte, eine leere Liste bei leerer Eingabe
	 */
	List<DTOSchuelerLernabschnittsdaten> findListAktuellByKlassen(Collection<Long> idsKlassen);

	/**
	 * Gibt die aktuellen Lernabschnitte (WechselNr = 0) der Schüler der übergebenen Klassen im Schuljahresabschnitt zurück,
	 * wobei Schüler mit Löschvermerk nicht berücksichtigt werden.
	 *
	 * @param idsKlassen               die IDs der Klassen
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Lernabschnitte, eine leere Liste bei leerer Eingabe
	 */
	List<DTOSchuelerLernabschnittsdaten> findListAktuellNichtGeloeschtByKlassen(Collection<Long> idsKlassen, long idSchuljahresabschnitt);

	/**
	 * Gibt die aktuellen Lernabschnitte (WechselNr = 0) aller Schüler in dem Schuljahresabschnitt zurück.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 *
	 * @return die Lernabschnitte
	 */
	List<DTOSchuelerLernabschnittsdaten> findListCurrentBySchuljahresabschnitt(long idSchuljahresabschnitt);

	/**
	 * Gibt die aktuellen Lernabschnitte (WechselNr = 0) in dem Schuljahresabschnitt zurück, die zu einem der Jahrgänge gehören oder
	 * Leistungsdaten mit einem der Kurse haben. Dies sind die Schüler, die Kursen mit Jahrgängen zugeordnet werden können oder bereits
	 * zugeordnet sind.
	 *
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts
	 * @param idsJahrgaenge            die IDs der Jahrgänge
	 * @param idsKurse                 die IDs der Kurse
	 *
	 * @return die Lernabschnitte, eine leere Liste ohne Jahrgänge oder ohne Kurse
	 */
	List<DTOSchuelerLernabschnittsdaten> findListCurrentByJahrgaengeOrKurse(long idSchuljahresabschnitt, Collection<Long> idsJahrgaenge,
			Collection<Long> idsKurse);

	/**
	 * Bestimmt die Anzahl der nicht gelöschten Schüler je Klasse für die Klassen mit den übergebenen IDs. Berücksichtigt werden nur die
	 * aktuellen Lernabschnitte der Schüler (WechselNr = 0). Ein Schüler zählt je Klasse nur einmal. Als gelöscht gilt ein Schüler mit
	 * Löschvermerk.
	 *
	 * @param idsKlassen   die IDs der Klassen
	 *
	 * @return die Anzahl der Schüler je Klassen-ID, Klassen ohne Schüler sind nicht enthalten, bzw. eine leere Map, wenn keine IDs übergeben wurden
	 */
	Map<Long, Long> getMapAnzahlSchuelerAktuell(Collection<Long> idsKlassen);


	/**
	 * Gibt eine Map der Lernabschnittsdaten für den Lernabschnitt mit der Wechsel-Nummer 0 aus dem Schuljahresabschnitt zugeordnet
	 * zu der der angegebenen ID für die Menge der angegebenen Schüler-IDs zurück. Sollte eine Schüler-ID nicht gefunden werden,
	 * so ist diese auch nicht in der Map enthalten.
	 *
	 * @param idsSchueler              die IDs der Schüler
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @return die Map mit den Lernabschnitten der Schüler
	 */
	Map<Long, DTOSchuelerLernabschnittsdaten> getMapBySchuelerIDsAndSchuljahreabschnitt(Collection<Long> idsSchueler, long idSchuljahresabschnitt);

	/**
	 * Gibt eine Map der Lernabschnittsdaten für den Lernabschnitt mit der Wechsel-Nummer 0 aus dem Schuljahresabschnitt zugeordnet
	 * zu der der ID der Lernabschnittsdaten für die Menge der angegebenen Schüler-IDs zurück. Sollte eine Schüler-ID nicht gefunden werden,
	 * so ist für diese auch kein Lernabschnitt in der Map enthalten.
	 *
	 * @param idsSchueler              die IDs der Schüler
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnittes
	 *
	 * @return die Map mit den Lernabschnitten der Schüler
	 */
	Map<Long, DTOSchuelerLernabschnittsdaten> getMapByLernabschnittIDAndSchuljahreabschnitt(Collection<Long> idsSchueler, long idSchuljahresabschnitt);

	/**
	 * Gibt für die übergebene Menge an Schüler-IDs eine Map der Lernabschnittsdaten für die Lernabschnitte mit der Wechsel-Nummer 0 aus allen
	 * Schuljahresabschnitten zugeordnet zu der der ID der Lernabschnittsdaten für die Menge der angegebenen Schüler-IDs zurück.
	 * Sollte eine Schüler-ID nicht gefunden werden, so ist für diese auch kein Lernabschnitt in der Map enthalten.
	 *
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @return die Map mit den Lernabschnitten der Schüler
	 */
	Map<Long, DTOSchuelerLernabschnittsdaten> getMapByLernabschnittID(Collection<Long> idsSchueler);

	/**
	 * Gibt für die übergebene Menge an Schüler-IDs eine Map zurück, die jeder Schüler-ID die Liste aller IDs der zugehörigen
	 * Lernabschnittsdaten zuordnet. Sollte eine Schüler-ID nicht gefunden werden, so ist diese auch nicht in der Map enthalten.
	 *
	 * @param   idsSchueler die IDs der Schüler
	 *
	 * @return die Map mit den Lernabschnitts-IDs pro Schüler
	 */
	Map<Long, List<Long>> getMapAllLernabschnittIDsBySchuelerIDs(Collection<Long> idsSchueler);

	/**
	 * Gibt für die Schüler-ID die Lernabschnittsdaten zurück, welche die Wechsel-Nummer 0 haben und deren Schuljahresabschnitt-IDs
	 * dem Schüler aktuell zugeordnet ist.
	 *
	 * @param idSchueler   die IDs der Schüler
	 *
	 * @return die Lernabschnittsdaten
	 */
	Optional<DTOSchuelerLernabschnittsdaten> findAktuellBySchuelerID(Long idSchueler);

	/**
	 * Gibt für die übergebene Menge an Schüler-IDs eine Map zurück, die jeder Schüler-ID die Lernabschnittsdaten
	 * zuordnet, welche die Wechsel-Nummer 0 haben und deren Schuljahresabschnitt-IDs dem Schüler zugeordnet ist.
	 * Sollte eine Schüler-ID nicht gefunden werden oder kein aktueller Lernabschnitt dazu, so ist die Schüler-ID
	 * auch nicht in der zurückgegebenen Map vertreten.
	 *
	 * @param idsSchueler                die IDs der Schüler
	 *
	 * @return die Map mit der Zuordnung
	 */
	Map<Long, DTOSchuelerLernabschnittsdaten> getMapAktuelleBySchuelerIDs(Collection<Long> idsSchueler);

	/**
	 * Gibt für die übergebene Menge an Schüler-IDs eine Map zurück, die jeder Schüler-ID die Liste aller
	 * gewerteten Lernabschnittsdaten der Gymnasialen Oberstufe zuordnet.
	 * Sollte eine Schüler-ID nicht gefunden werden, so wird für diesen eine leere Liste in der Map zurückgegeben.
	 *
	 * @param   idsSchueler die IDs der Schüler
	 *
	 * @return die Map mit den Lernabschnitts-IDs pro Schüler
	 */
	Map<Long, List<DTOSchuelerLernabschnittsdaten>> getMapGostLernabschnitteBySchuelerIDs(Collection<Long> idsSchueler);

	/**
	 * Gibt die gewerteten Lernabschnitte des Schülers in dem angegeben Jahrgang zurück.
	 *
	 * @param idSchueler    die ID des Schülers
	 * @param asdJahrgang   der Statistik-Jahrgang
	 *
	 * @return die Liste der Lernabschnitte
	 */
	List<DTOSchuelerLernabschnittsdaten> getGewerteteAbschnittInASDJahrgang(long idSchueler, String asdJahrgang);

	/**
	 * Setzt den Jahrgang samt Statistik-Jahrgang in allen aktuellen Lernabschnitten (Wechsel-Nr. 0) der Klassen.
	 *
	 * @param idsKlassen    die IDs der Klassen
	 * @param idJahrgang    die ID des Jahrgangs
	 * @param asdJahrgang   der Statistik-Jahrgang des Jahrgangs
	 */
	void updateJahrgangByKlassen(Collection<Long> idsKlassen, long idJahrgang, String asdJahrgang);

	/**
	 * Setzt die Schulgliederung in allen aktuellen Lernabschnitten (Wechsel-Nr. 0) der Klassen.
	 *
	 * @param idsKlassen        die IDs der Klassen
	 * @param schulgliederung   das Kürzel der Schulgliederung oder null
	 */
	void updateSchulgliederungByKlassen(Collection<Long> idsKlassen, String schulgliederung);

	/**
	 * Setzt die Fachklasse in allen aktuellen Lernabschnitten (Wechsel-Nr. 0) der Klassen.
	 *
	 * @param idsKlassen     die IDs der Klassen
	 * @param idFachklasse   die ID der Fachklasse oder null
	 */
	void updateFachklasseByKlassen(Collection<Long> idsKlassen, Long idFachklasse);

	/**
	 * Setzt die Klassenart in allen aktuellen Lernabschnitten (Wechsel-Nr. 0) der Klassen.
	 *
	 * @param idsKlassen   die IDs der Klassen
	 * @param klassenart   das Kürzel der Klassenart oder null
	 */
	void updateKlassenartByKlassen(Collection<Long> idsKlassen, String klassenart);

	/**
	 * Setzt die Organisationsform in allen aktuellen Lernabschnitten (Wechsel-Nr. 0) der Klassen.
	 *
	 * @param idsKlassen          die IDs der Klassen
	 * @param organisationsform   das Kürzel der Organisationsform oder null
	 */
	void updateOrganisationsformByKlassen(Collection<Long> idsKlassen, String organisationsform);

	/**
	 * Setzt die Angabe zum reformpädagogischen Unterricht in allen aktuellen Lernabschnitten (Wechsel-Nr. 0) der Klassen.
	 *
	 * @param idsKlassen            die IDs der Klassen
	 * @param istReformpaedagogik   gibt an, ob reformpädagogisch unterrichtet wird
	 */
	void updateReformpaedagogikByKlassen(Collection<Long> idsKlassen, Boolean istReformpaedagogik);

	/**
	 * Setzt die Prüfungsordnung in allen aktuellen Lernabschnitten (Wechsel-Nr. 0) der Klassen.
	 *
	 * @param idsKlassen         die IDs der Klassen
	 * @param pruefungsordnung   das Kürzel der Prüfungsordnung oder null
	 */
	void updatePruefungsordnungByKlassen(Collection<Long> idsKlassen, String pruefungsordnung);

}
