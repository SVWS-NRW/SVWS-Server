package de.svws_nrw.service.statistik;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.oauth.OAuthHttpClient;
import de.svws_nrw.oauth.config.OAuthResourceType;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Client für die Übermittlung von Statistikdokumenten an den ASD-Transfer-Dienst von IT.NRW.
 */
public final class StatistikabgabeClient {

	private static final int STATUS_CREATED = 201;

	private static final String ERROR_MESSAGE = "Fehler bei der Statistikabgabe an IT.NRW (Status-Code: %d): %s";
	private static final String ERROR_MESSAGE_BAD_REQUEST = "Ungültige Anfrage";
	private static final String ERROR_MESSAGE_UNAUTHORIZED = "Nicht authentifiziert";
	private static final String ERROR_MESSAGE_FORBIDDEN = "Fehlende Berechtigung";
	private static final String ERROR_MESSAGE_UNPROCESSABLE = "Dokument kann nicht verarbeitet werden";
	private static final String ERROR_MESSAGE_UNDEFINED = "Unerwarteter Fehler";
	private static final String ERROR_MESSAGE_SERIALIZATION = "Das Statistikdokument konnte nicht in JSON umgewandelt werden.";

	private final OAuthHttpClient httpClient;
	private final URI uriDokument;
	private final ObjectMapper objectMapper;

	/**
	 * Konstruktor.
	 *
	 * @param httpClient     der OAuth-gesicherte HTTP-Client
	 * @param uriDokument    die URI des Endpunkts zum Übertragen von Dokumenten
	 * @param objectMapper   der ObjectMapper zur Serialisierung des Dokuments
	 */
	public StatistikabgabeClient(final OAuthHttpClient httpClient, final URI uriDokument, final ObjectMapper objectMapper) {
		this.httpClient = httpClient;
		this.uriDokument = uriDokument;
		this.objectMapper = objectMapper;
	}

	/**
	 * Übermittelt das Statistikdokument an IT.NRW.
	 *
	 * @param dokument   das zu übermittelnde Dokument
	 */
	public void sendDokument(final StatistikabgabeDokument dokument) {
		final var request = createRequest(dokument);
		final var response = httpClient.send(request, OAuthResourceType.IT_NRW_STATISTIKABGABE, HttpResponse.BodyHandlers.ofString());
		validateResponse(response);
	}

	private HttpRequest createRequest(final StatistikabgabeDokument dokument) {
		return HttpRequest.newBuilder()
				.uri(uriDokument)
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON)
				.POST(HttpRequest.BodyPublishers.ofString(toJson(dokument)))
				.build();
	}

	private String toJson(final StatistikabgabeDokument dokument) {
		try {
			return objectMapper.writeValueAsString(dokument);
		} catch (final JsonProcessingException e) {
			throw new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR, e, ERROR_MESSAGE_SERIALIZATION);
		}
	}

	private static void validateResponse(final HttpResponse<String> response) {
		final int statusCode = response.statusCode();
		if (statusCode != STATUS_CREATED) {
			throw createApiOperationException(statusCode);
		}
	}

	private static ApiOperationException createApiOperationException(final int statusCode) {
		return switch (statusCode) {
			case 400 -> new ApiOperationException(Response.Status.BAD_REQUEST, ERROR_MESSAGE.formatted(statusCode, ERROR_MESSAGE_BAD_REQUEST));
			case 401 -> new ApiOperationException(Response.Status.BAD_GATEWAY, ERROR_MESSAGE.formatted(statusCode, ERROR_MESSAGE_UNAUTHORIZED));
			case 403 -> new ApiOperationException(Response.Status.BAD_GATEWAY, ERROR_MESSAGE.formatted(statusCode, ERROR_MESSAGE_FORBIDDEN));
			case 422 -> new ApiOperationException(Response.Status.BAD_REQUEST, ERROR_MESSAGE.formatted(statusCode, ERROR_MESSAGE_UNPROCESSABLE));
			default -> new ApiOperationException(Response.Status.BAD_GATEWAY, ERROR_MESSAGE.formatted(statusCode, ERROR_MESSAGE_UNDEFINED));
		};
	}

}
