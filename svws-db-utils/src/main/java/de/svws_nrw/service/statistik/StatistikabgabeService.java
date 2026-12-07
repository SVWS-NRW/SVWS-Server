package de.svws_nrw.service.statistik;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import de.svws_nrw.core.data.OperationResponse;
import de.svws_nrw.core.logger.LogConsumerList;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.EigeneSchuleService;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response.Status;

/**
 * Dieser Service übermittelt die Statistikdaten der Schule an IT.NRW.
 */
public final class StatistikabgabeService {

	private static final int STATUS_NEU = 1;

	private static final String LOG_ERFOLG = "Die Statistikabgabe an IT.NRW wurde erfolgreich abgeschlossen.";
	private static final String LOG_FEHLER = "Fehler bei der Statistikabgabe an IT.NRW: %s";
	private static final String FEHLER_UNBEKANNT = "Unbekannter Fehler";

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
	 * Übermittelt die Statistikdaten der Schule an IT.NRW und gibt das Log der Übermittlung zurück.
	 * Schlägt die Übermittlung fehl, wird eine ApiOperationException mit dem passenden Statuscode
	 * geworfen, deren Body eine OperationResponse mit dem Log der Übermittlung ist.
	 *
	 * @return die OperationResponse mit dem Log der erfolgreichen Übermittlung
	 */
	public OperationResponse sendStatistik() {
		final var log = new LogConsumerList();
		final var logger = createLogger(log);
		try {
			sendDokument(logger);
			return createResponse(true, log);
		} catch (final RuntimeException e) {
			logger.logLn(LOG_FEHLER.formatted(getFehlermeldung(e)));
			throw new ApiOperationException(getStatus(e), e, createResponse(false, log), MediaType.APPLICATION_JSON);
		}
	}

	private void sendDokument(final Logger logger) {
		final var schulnummer = String.valueOf(eigeneSchuleService.getSchulnummer());
		client.sendDokument(createDokument(schulnummer));
		logger.logLn(LOG_ERFOLG);
	}

	private StatistikabgabeDokument createDokument(final String schulnummer) {
		final var now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
		return new StatistikabgabeDokument(schulnummer, now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), STATUS_NEU, createPayload());
	}

	private static Map<String, Object> createPayload() {
		// Derzeit wird nur eine leere Payload übermittelt
		return Map.of();
	}

	private static Logger createLogger(final LogConsumerList log) {
		final var logger = new Logger();
		logger.addConsumer(log);
		return logger;
	}

	private static OperationResponse createResponse(final boolean success, final LogConsumerList log) {
		final var response = new OperationResponse();
		response.success = success;
		response.log = log.getStrings();
		return response;
	}

	private static Status getStatus(final RuntimeException e) {
		return (e instanceof final ApiOperationException aoe) ? aoe.getStatus() : Status.INTERNAL_SERVER_ERROR;
	}

	private static String getFehlermeldung(final RuntimeException e) {
		return (e.getMessage() != null) ? e.getMessage() : FEHLER_UNBEKANNT;
	}

}
