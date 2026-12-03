package de.svws_nrw.service.statistik;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import de.svws_nrw.service.schule.EigeneSchuleService;

/**
 * Dieser Service übermittelt die Statistikdaten der Schule an IT.NRW.
 */
public final class StatistikabgabeService {

	private static final int STATUS_NEU = 1;

	private final StatistikabgabeClient client;
	private final EigeneSchuleService eigeneSchuleService;
	private final Clock clock;

	/**
	 * Konstruktor.
	 *
	 * @param client                der Client zur Übermittlung an IT.NRW
	 * @param eigeneSchuleService   der Service für die Daten der eigenen Schule
	 * @param clock                 die Clock
	 */
	public StatistikabgabeService(final StatistikabgabeClient client, final EigeneSchuleService eigeneSchuleService, final Clock clock) {
		this.client = client;
		this.eigeneSchuleService = eigeneSchuleService;
		this.clock = clock;
	}

	/**
	 * Übermittelt die Statistikdaten der Schule an IT.NRW. Fehler bei der Übermittlung
	 * werden als ApiOperationException mit passendem Statuscode weitergegeben.
	 */
	public void sendStatistik() {
		final var schulnummer = String.valueOf(eigeneSchuleService.getSchulnummer());
		final var dokument = createDokument(schulnummer);
		client.sendDokument(dokument);
	}

	private StatistikabgabeDokument createDokument(final String schulnummer) {
		final var now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
		return new StatistikabgabeDokument(schulnummer, now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), STATUS_NEU, createPayload());
	}

	private static Map<String, Object> createPayload() {
		// Derzeit wird nur eine leere Payload übermittelt
		return Map.of();
	}

}
