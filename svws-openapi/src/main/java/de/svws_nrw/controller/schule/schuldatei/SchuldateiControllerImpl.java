package de.svws_nrw.controller.schule.schuldatei;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import de.svws_nrw.api.utils.FramedPayload;
import de.svws_nrw.api.utils.FramedStreamParser;
import de.svws_nrw.core.data.schule.SchuldateiUploadMetadata;
import de.svws_nrw.core.logger.LogConsumerList;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.data.Responses;
import de.svws_nrw.data.schule.DataKatalogSchulen;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.schuldatei.SchuldateiService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Die Implementierung des {@link SchuldateiController}.
 */
public final class SchuldateiControllerImpl implements SchuldateiController {

	/** Die maximale Größe der hochgeladenen Binärdaten (100 MB, entpackt). Die Schuldatei hat ca. 30 MB. */
	private static final long MAX_UPLOAD_SIZE = 100L * 1024 * 1024;

	private final SchuldateiService service;

	/**
	 * Erstellt den Controller.
	 *
	 * @param service   der {@link SchuldateiService}
	 */
	public SchuldateiControllerImpl(final SchuldateiService service) {
		this.service = service;
	}

	@Override
	public Response getInfo() {
		return Responses.ok(service.getInfo());
	}

	@Override
	public Response getOrganisationseinheit(final String schulnummer) {
		return Responses.ok(service.getJsonOrganisationseinheit(schulnummer));
	}

	@Override
	public Response getSchule(final String schulnummer) {
		return Responses.ok(service.getJsonSchule(schulnummer));
	}

	@Override
	public Response getSchultraeger(final String schulnummer) {
		return Responses.ok(service.getJsonSchultraeger(schulnummer));
	}

	@Override
	public Response getSchulaufsicht(final String schulnummer) {
		return Responses.ok(service.getJsonSchulaufsicht(schulnummer));
	}

	@Override
	public Response getBezirksregierung(final String schulnummer) {
		return Responses.ok(service.getJsonBezirksregierung(schulnummer));
	}

	@Override
	public Response getMinisterium() {
		return Responses.ok(service.getJsonMinisterium());
	}

	@Override
	public Response getKonten() {
		return Responses.ok(service.getJsonKonten());
	}

	@Override
	public Response getKatalog() {
		return Responses.ok(service.getJsonKatalog());
	}

	@Override
	public Response getTeilstandorte(final String schulnummer, final long idSchuljahresabschnitt) {
		return Responses.ok(service.getTeilstandorte(schulnummer, idSchuljahresabschnitt));
	}

	@Override
	public Response getSchulenKatalog() {
		try {
			return Responses.ok(service.getSchulenKatalog());
		} catch (final ApiOperationException e) {
			// Rückfall auf den Katalog aus der CSV-Datei (Schulverzeichnis), wenn die Schuldatei nicht gelesen werden kann
			if (e.getStatus() != Status.INTERNAL_SERVER_ERROR) {
				throw e;
			}
			return getSchulenKatalogFromCsv(e);
		} catch (final RuntimeException e) {
			// Auch unerwartete Fehler, z.B. durch fehlerhafte Daten einer Schule, dürfen den Katalog nicht unbrauchbar machen
			return getSchulenKatalogFromCsv(e);
		}
	}


	/**
	 * Liefert den Katalog der Schulen aus der CSV-Datei (Schulverzeichnis) und schreibt den Grund in das Log.
	 *
	 * @param grund   der Fehler, aufgrund dessen die Schuldatei nicht verwendet werden kann
	 *
	 * @return Response mit dem Katalog der Schulen aus der CSV-Datei
	 */
	private static Response getSchulenKatalogFromCsv(final RuntimeException grund) {
		Logger.global().logLn(LogLevel.WARNING, "Der Katalog der Schulen kann nicht aus der Schuldatei erstellt werden, es wird der Katalog aus der CSV-Datei verwendet: "
				+ grund);
		return Responses.ok(DataKatalogSchulen.getKatalog());
	}

	@Override
	public Response fetch(final boolean force) {
		return Responses.ok(service.fetch(force));
	}

	@Override
	public Response upload(final InputStream is) {
		final Logger logger = new Logger();
		final LogConsumerList log = new LogConsumerList();
		logger.addConsumer(log);
		try (FramedPayload<SchuldateiUploadMetadata> payload =
				FramedStreamParser.parse(logger, log, is, SchuldateiUploadMetadata.class, MAX_UPLOAD_SIZE, "schuldatei", "json")) {
			final byte[] bytes = Files.readAllBytes(payload.path());
			final long lengthKonten = payload.metadata().lengthKonten;
			if ((lengthKonten <= 0) || (lengthKonten >= bytes.length)) {
				throw new ApiOperationException(Status.BAD_REQUEST,
						"Die Länge der Konten in den Metadaten passt nicht zu den übertragenen Daten. Es müssen beide Dateien der Schuldatei übertragen werden.");
			}
			final int length = (int) lengthKonten;
			final String jsonKonten = new String(bytes, 0, length, StandardCharsets.UTF_8);
			final String jsonKatalog = new String(bytes, length, bytes.length - length, StandardCharsets.UTF_8);
			return Responses.ok(service.upload(jsonKonten, jsonKatalog, payload.metadata().timestamp));
		} catch (final IOException e) {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Die hochgeladenen Daten konnten nicht verarbeitet werden.");
		}
	}

	@Override
	public Response reset() {
		return Responses.ok(service.reset());
	}

}
