package de.svws_nrw.repo.schulwechsel.erfolgreiche_bewerbung;

import java.util.Set;

import de.svws_nrw.db.dto.current.schild.schule.DTOSchulwechselErfolgreicheBewerbung;
import de.svws_nrw.repo.Repository;
import de.svws_nrw.repo.RepositoryException;

/**
 * Repository-Interface für {@link DTOSchulwechselErfolgreicheBewerbung}-Einträge.
 */
public interface SchulwechselErfolgreicheBewerbungRepository extends Repository<DTOSchulwechselErfolgreicheBewerbung> {

	/**
	 * Prüft ob eine ErfolgreicheBewerbungResponse mit der angegebenen schulkindId bereits existiert.
	 *
	 * @param idSchulkindSchulbewerbung die UUID des Schulkinds bei schulbewerbung.de
	 * @return true wenn ein Eintrag existiert, sonst false
	 */
	boolean existsByIdSchulkindSchulbewerbung(String idSchulkindSchulbewerbung);

	/**
	 * Gibt alle bekannten schulkindIds aus der Datenbank zurück.
	 *
	 * @return Set aller bekannten schulkindIds
	 */
	Set<String> findAllIdSchulkindSchulbewerbung();

	/**
	 * Verknüpft die Bewerbung mit dem Schüler, setzt ihren Status auf AUFGENOMMEN und ihren Zeitstempel, sofern sie noch mit
	 * keinem Schüler verknüpft ist und den Status NEU hat. Prüfung und Änderung erfolgen in einem einzelnen bedingten Update
	 * und sind damit atomar: Bei gleichzeitigen Aufrufen für dieselbe Bewerbung gelingt höchstens einer. Die Methode muss
	 * innerhalb einer offenen Transaktion aufgerufen werden. Bereits geladene Entitäten werden durch das Update nicht
	 * aktualisiert und dürfen danach nicht mehr geändert werden, sonst schreibt die Persistenzschicht sie ein zweites Mal.
	 * <p>
	 * Ist das Update in der Datenbank fehlgeschlagen, wird eine {@link RepositoryException} geworfen.
	 *
	 * @param idBewerbung  die ID der Bewerbung
	 * @param idSchueler   die ID des Schülers, mit dem die Bewerbung verknüpft wird
	 * @param lastModified der neue Zeitstempel der letzten Statusänderung
	 *
	 * @return {@code true}, wenn die Bewerbung aktualisiert wurde, {@code false}, wenn sie bereits mit einem Schüler verknüpft
	 *         war, nicht den Status NEU hat oder nicht existiert
	 */
	boolean markAufgenommenIfNeu(long idBewerbung, long idSchueler, String lastModified);

}
