package de.svws_nrw.service.statistik;

import java.util.Map;

/**
 * Das Dokument, das bei der Statistikabgabe an den ASD-Transfer-Dienst von IT.NRW übermittelt wird.
 *
 * @param producer          die Kennung des Produzenten (die Schulnummer)
 * @param producerCreated   der Zeitpunkt der Erstellung beim Produzenten im ISO-Format ohne Zeitzone
 * @param status            der Status des Dokuments
 * @param payload           der fachliche Inhalt des Dokuments als freies JSON-Objekt
 */
public record StatistikabgabeDokument(String producer, String producerCreated, int status, Map<String, Object> payload) {
}
