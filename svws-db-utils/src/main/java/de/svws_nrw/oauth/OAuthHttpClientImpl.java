package de.svws_nrw.oauth;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.oauth.config.OAuthResourceType;
import de.svws_nrw.oauth.internal.AccessToken;
import de.svws_nrw.oauth.internal.OAuthDomain;
import jakarta.ws.rs.core.Response;
import org.eclipse.jetty.http.HttpHeader;

/**
 * HTTP-Client fuer OAuth-gesicherte Endpunkte.
 *
 * @see TokenProvider
 * @see SchemaService
 */
public final class OAuthHttpClientImpl implements OAuthHttpClient {

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();
	private static final Duration DEFAULT_REQUEST_TIMEOUT = Duration.ofSeconds(30);
	private static final String ERROR_MESSAGE_TIMEOUT = "Der externe Dienst hat nicht rechtzeitig geantwortet.";

	private final HttpClient delegate;
	private final TokenProvider tokenProvider;
	private final SchemaService schemaService;
	private final OAuthDomain domain;

	/**
	 * Konstruktor.
	 *
	 * @param delegate      der zugrundeliegende {@link HttpClient} fuer die eigentliche HTTP-Kommunikation
	 * @param tokenProvider liefert gueltige Bearer-Tokens pro Schema, Domaene und Ressourcentyp
	 * @param schemaService liefert das aktive DB-Schema des aktuellen Requests
	 * @param domain        die OAuth-Domaene, an die diese Instanz gebunden ist
	 */
	public OAuthHttpClientImpl(final HttpClient delegate, final TokenProvider tokenProvider, final SchemaService schemaService, final OAuthDomain domain) {
		this.delegate = Objects.requireNonNull(delegate);
		this.tokenProvider = Objects.requireNonNull(tokenProvider);
		this.schemaService = Objects.requireNonNull(schemaService);
		this.domain = Objects.requireNonNull(domain);
	}

	@Override
	public <T> HttpResponse<T> send(final HttpRequest baseRequest, final OAuthResourceType resourceType, final HttpResponse.BodyHandler<T> bodyHandler) {
		return sendInternal(baseRequest, resourceType, bodyHandler);
	}

	@Override
	public <T> HttpResponse<T> send(final HttpRequest baseRequest, final OAuthResourceType resourceType, final Class<T> type) {
		return sendInternal(baseRequest, resourceType, jsonBodyHandler(type));
	}

	private <T> HttpResponse<T> sendInternal(final HttpRequest baseRequest, final OAuthResourceType resourceType, final HttpResponse.BodyHandler<T> bodyHandler) {
		final var schema = new Schema(schemaService.getActiveSchema());
		HttpResponse<T> response = sendWithToken(baseRequest, schema, resourceType, bodyHandler);

		if (response.statusCode() == 401) {
			tokenProvider.invalidate(schema, domain, resourceType);
			response = sendWithToken(baseRequest, schema, resourceType, bodyHandler);
		}
		return response;
	}

	private <T> HttpResponse.BodyHandler<T> jsonBodyHandler(final Class<T> type) {
		return responseInfo -> HttpResponse.BodySubscribers.mapping(
				HttpResponse.BodySubscribers.ofString(StandardCharsets.UTF_8),
				body -> {
					if (body.isBlank()) {
						return null;
					}
					try {
						return OBJECT_MAPPER.readValue(body, type);
					} catch (final JsonProcessingException e) {
						throw new ApiOperationException(
								Response.Status.INTERNAL_SERVER_ERROR,
								String.format("Failed to deserialize response body: %s", e.getMessage())
						);
					}
				});
	}

	private <T> HttpResponse<T> sendWithToken(final HttpRequest baseRequest, final Schema schema, final OAuthResourceType resourceType,
			final HttpResponse.BodyHandler<T> bodyHandler) {
		final AccessToken token = tokenProvider.getToken(schema, domain, resourceType);
		final HttpRequest authedRequest = createAuthorizedRequest(baseRequest, token);
		try {
			return delegate.send(authedRequest, bodyHandler);
		} catch (final InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR, e.getMessage());
		} catch (final HttpTimeoutException e) {
			throw new ApiOperationException(Response.Status.GATEWAY_TIMEOUT, e, ERROR_MESSAGE_TIMEOUT);
		} catch (final IOException e) {
			throw new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	private static HttpRequest createAuthorizedRequest(final HttpRequest baseRequest, final AccessToken token) {
		final var builder = HttpRequest.newBuilder(baseRequest, (k, v) -> true)
				.setHeader(HttpHeader.AUTHORIZATION.name(), token.asAuthorizationHeader());
		if (baseRequest.timeout().isEmpty()) {
			builder.timeout(DEFAULT_REQUEST_TIMEOUT);
		}
		return builder.build();
	}
}
