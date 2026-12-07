package de.svws_nrw.controller.statistik;

import de.svws_nrw.data.Responses;
import de.svws_nrw.service.statistik.StatistikabgabeService;
import jakarta.ws.rs.core.Response;

/**
 * Der Controller für die Statistikabgabe an IT.NRW.
 */
public final class StatistikabgabeController {

	private final StatistikabgabeService statistikabgabeService;

	/**
	 * Konstruktor.
	 *
	 * @param statistikabgabeService   der Service für die Statistikabgabe
	 */
	public StatistikabgabeController(final StatistikabgabeService statistikabgabeService) {
		this.statistikabgabeService = statistikabgabeService;
	}

	/**
	 * Übermittelt die Statistikdaten der Schule an IT.NRW.
	 *
	 * @return die Response mit dem Status 200 und der OperationResponse mit dem Log der Übermittlung
	 */
	public Response sendStatistik() {
		return Responses.ok(statistikabgabeService.sendStatistik());
	}

}
