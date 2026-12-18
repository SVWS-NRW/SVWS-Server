package de.svws_nrw.controller.kurse;

import java.util.List;

import de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest;
import jakarta.ws.rs.core.Response;

/**
 * Der Controller für die Schülerzuordnung eines Kurses.
 */
public interface KursSchuelerZuordnungController {

	/**
	 * Ermittelt die Schülerzuordnung des Kurses.
	 *
	 * @param idKurs   die ID des Kurses
	 *
	 * @return die Response mit der Schülerzuordnung
	 */
	Response get(long idKurs);

	/**
	 * Ordnet die Schüler dem Kurs zu.
	 *
	 * @param idKurs    die ID des Kurses
	 * @param request   die IDs der Schüler und die Einstellungen
	 *
	 * @return die Response mit der geänderten Schülerzuordnung
	 */
	Response assign(long idKurs, KursSchuelerZuordnungRequest request);

	/**
	 * Entfernt die Schüler aus dem Kurs.
	 *
	 * @param idKurs    die ID des Kurses
	 * @param request   die IDs der Schüler und die Einstellungen
	 *
	 * @return die Response mit der geänderten Schülerzuordnung
	 */
	Response remove(long idKurs, KursSchuelerZuordnungRequest request);

	/**
	 * Setzt die Kursart der Schüler im Kurs.
	 *
	 * @param idKurs    die ID des Kurses
	 * @param request   die IDs der Schüler und die Kursart
	 *
	 * @return die Response mit der geänderten Schülerzuordnung
	 */
	Response setKursart(long idKurs, KursSchuelerZuordnungRequest request);

	/**
	 * Ermittelt die Schülerzuordnungen mehrerer Kurse.
	 *
	 * @param idsKurse   die IDs der Kurse
	 *
	 * @return die Response mit den Schülerzuordnungen in der Reihenfolge der IDs
	 */
	Response getMultiple(List<Long> idsKurse);

	/**
	 * Ordnet die Schüler mehreren Kursen in einer Transaktion zu.
	 *
	 * @param requests   die Anfragen mit der ID des Kurses, den IDs der Schüler und den Einstellungen
	 *
	 * @return die Response mit den geänderten Schülerzuordnungen
	 */
	Response assignMultiple(List<KursSchuelerZuordnungRequest> requests);

	/**
	 * Entfernt die Schüler aus mehreren Kursen in einer Transaktion.
	 *
	 * @param requests   die Anfragen mit der ID des Kurses, den IDs der Schüler und den Einstellungen
	 *
	 * @return die Response mit den geänderten Schülerzuordnungen
	 */
	Response removeMultiple(List<KursSchuelerZuordnungRequest> requests);

	/**
	 * Setzt die Kursart der Schüler in mehreren Kursen in einer Transaktion.
	 *
	 * @param requests   die Anfragen mit der ID des Kurses, den IDs der Schüler und der Kursart
	 *
	 * @return die Response mit den geänderten Schülerzuordnungen
	 */
	Response setKursartMultiple(List<KursSchuelerZuordnungRequest> requests);

}
