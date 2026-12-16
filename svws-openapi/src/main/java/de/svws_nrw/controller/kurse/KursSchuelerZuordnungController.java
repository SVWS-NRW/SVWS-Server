package de.svws_nrw.controller.kurse;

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
	 * Setzt bei einem Differenzierungskurs die Kursart der Schüler.
	 *
	 * @param idKurs    die ID des Kurses
	 * @param request   die IDs der Schüler und die Kursart
	 *
	 * @return die Response mit der geänderten Schülerzuordnung
	 */
	Response setKursart(long idKurs, KursSchuelerZuordnungRequest request);

}
