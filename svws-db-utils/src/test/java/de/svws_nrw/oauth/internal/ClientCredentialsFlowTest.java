package de.svws_nrw.oauth.internal;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit-Tests fuer {@link ClientCredentialsFlow}.
 */
@ExtendWith(MockitoExtension.class)
class ClientCredentialsFlowTest {

	private static final URI TOKEN_URL = URI.create("https://token.example/oauth2/token");
	private static final String SCOPE = "svwp:signierdienst";

	@Mock
	private HttpClient client;


	@InjectMocks
	private ClientCredentialsFlow cut;

	@BeforeEach
	void setup() {
		client = mock(HttpClient.class);
		final Clock clock = Clock.fixed(Instant.parse("2026-06-18T12:00:00Z"), ZoneOffset.UTC);
		cut = new ClientCredentialsFlow(client, clock);
	}


	@Test
	@DisplayName("acquire | sets basic authorization header")
	void acquireSetsBasicAuthorizationHeader() throws Exception {
		final Credentials creds = createCreds();

		final HttpResponse<String> response = mockResponse(200, "{\"access_token\":\"t\",\"token_type\":\"Bearer\",\"expires_in\":60}");
		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);

		cut.acquire(creds, TOKEN_URL, SCOPE);

		final ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
		verify(client, times(1)).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));
		final HttpRequest request = requestCaptor.getValue();

		final String expectedAuth = "Basic " + Base64.getEncoder().encodeToString("client-id:client-secret".getBytes(StandardCharsets.UTF_8));
		assertEquals(expectedAuth, request.headers().firstValue("Authorization").orElseThrow());
	}

	@Test
	@DisplayName("acquire | throws token request exception on non whitelisted status")
	void acquireThrowsTokenRequestExceptionOnNonWhitelistedStatus() throws Exception {
		final Credentials creds = createCreds();

		final HttpResponse<String> response = mockResponse(500, "oops");
		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);

		final OAuthFlow.TokenRequestException ex = assertThrows(OAuthFlow.TokenRequestException.class, () -> cut.acquire(creds, TOKEN_URL, SCOPE));
		assertTrue(ex.getMessage().contains("HTTP 500"));
		assertTrue(ex.getMessage().contains("oops"));
	}

	@Test
	@DisplayName("acquire | returns access token for valid json response")
	void acquireReturnsAccessTokenForValidJsonResponse() throws Exception {
		final Credentials creds = createCreds();

		final HttpResponse<String> response = mockResponse(200, "{\"access_token\":\"abc\",\"token_type\":\"Bearer\",\"expires_in\":90}");
		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);

		final AccessToken token = cut.acquire(creds, TOKEN_URL, SCOPE);

		assertEquals("abc", token.value());
		assertEquals("Bearer", token.tokenType());
		assertEquals(Instant.parse("2026-06-18T12:01:30Z"), token.expiresAt());
	}

	@Test
	@DisplayName("acquire | throws token request exception when access_token missing")
	void acquireThrowsTokenRequestExceptionWhenAccessTokenMissing() throws Exception {
		final Credentials creds = createCreds();

		final HttpResponse<String> response = mockResponse(200, "{\"token_type\":\"Bearer\",\"expires_in\":90}");
		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);

		final OAuthFlow.TokenRequestException ex = assertThrows(OAuthFlow.TokenRequestException.class, () -> cut.acquire(creds, TOKEN_URL, SCOPE));
		assertTrue(ex.getMessage().contains("no access_token"));
	}

	@Test
	@DisplayName("acquire | throws token request exception on json parse error")
	void acquireThrowsTokenRequestExceptionOnJsonExtractAccessTokenError() throws Exception {
		final Credentials creds = createCreds();

		final HttpResponse<String> response = mockResponse(200, "not-json");
		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);

		final OAuthFlow.TokenRequestException ex = assertThrows(OAuthFlow.TokenRequestException.class, () -> cut.acquire(creds, TOKEN_URL, SCOPE));
		assertTrue(ex.getMessage().contains("failed to parse"));
		assertNotNull(ex.getCause());
	}

	@Test
	@DisplayName("acquire | throws token request exception and preserves interrupt on interrupted exception")
	void acquireThrowsTokenRequestExceptionAndPreservesInterruptOnInterruptedException() throws Exception {
		final Credentials creds = createCreds();

		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(new InterruptedException("interrupt exc."));

		try {
			final OAuthFlow.TokenRequestException ex = assertThrows(OAuthFlow.TokenRequestException.class, () -> cut.acquire(creds, TOKEN_URL, SCOPE));
			assertTrue(ex.getMessage().contains("token request failed"));
			assertNotNull(ex.getCause());
			assertTrue(Thread.currentThread().isInterrupted());
		} finally {
			// cleanup interrupt for other tests
			Thread.interrupted();
		}
	}

	@Test
	@DisplayName("acquire | throws token request exception and does not set interrupt on io exception")
	void acquireThrowsTokenRequestExceptionAndDoesNotSetInterruptOnIoException() throws Exception {
		final Credentials creds = createCreds();

		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(new IOException("io exc."));

		try {
			final OAuthFlow.TokenRequestException ex = assertThrows(OAuthFlow.TokenRequestException.class, () -> cut.acquire(creds, TOKEN_URL, SCOPE));
			assertTrue(ex.getMessage().contains("token request failed"));
			assertNotNull(ex.getCause());
			assertFalse(Thread.currentThread().isInterrupted());
		} finally {
			// cleanup, falls der Test fehlschlaegt und das Flag gesetzt wurde
			Thread.interrupted();
		}
	}

	@Test
	@DisplayName("acquire | sendet den Request an die übergebene Token-URL")
	void acquireUsesTokenUrlFromParameter() throws Exception {
		final Credentials creds = createCreds();
		final HttpResponse<String> response = mockResponse(200, "{\"access_token\":\"t\",\"token_type\":\"Bearer\",\"expires_in\":60}");
		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);

		cut.acquire(creds, TOKEN_URL, SCOPE);

		final ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
		verify(client).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));
		assertEquals(TOKEN_URL, requestCaptor.getValue().uri());
	}

	@Test
	@DisplayName("acquire | sendet den übergebenen Scope immer im Request-Body")
	void acquireSendsScopeInBody() throws Exception {
		final Credentials creds = createCreds();
		final HttpResponse<String> response = mockResponse(200, "{\"access_token\":\"t\",\"token_type\":\"Bearer\",\"expires_in\":60}");
		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);

		cut.acquire(creds, TOKEN_URL, SCOPE);

		final ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
		verify(client).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));
		assertEquals("grant_type=client_credentials&scope=svwp%3Asignierdienst", readBody(requestCaptor.getValue()));
	}

	@Test
	@DisplayName("acquire | die Fehlermeldung bei IO-Fehlern nennt die Token-URL aus der Config")
	void acquireErrorMessageContainsTokenUrl() throws Exception {
		final Credentials creds = createCreds();
		when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(new IOException("connection refused"));

		final OAuthFlow.TokenRequestException thrown = assertThrows(OAuthFlow.TokenRequestException.class, () -> cut.acquire(creds, TOKEN_URL, SCOPE));

		assertTrue(thrown.getMessage().contains(TOKEN_URL.toString()));
	}

	private static String readBody(final HttpRequest request) {
		final StringBuilder sb = new StringBuilder();
		request.bodyPublisher().orElseThrow().subscribe(new java.util.concurrent.Flow.Subscriber<java.nio.ByteBuffer>() {
			@Override
			public void onSubscribe(final java.util.concurrent.Flow.Subscription subscription) {
				subscription.request(Long.MAX_VALUE);
			}

			@Override
			public void onNext(final java.nio.ByteBuffer item) {
				sb.append(StandardCharsets.UTF_8.decode(item));
			}

			@Override
			public void onError(final Throwable throwable) {
				throw new IllegalStateException(throwable);
			}

			@Override
			public void onComplete() {
				// nichts zu tun
			}
		});
		return sb.toString();
	}

	private static HttpResponse<String> mockResponse(final int statusCode, final String body) {
		@SuppressWarnings("unchecked") final HttpResponse<String> response = (HttpResponse<String>) mock(HttpResponse.class);
		when(response.statusCode()).thenReturn(statusCode);
		when(response.body()).thenReturn(body);
		return response;
	}

	private static @NotNull Credentials createCreds() {
		return new Credentials("client-id", "client-secret", OAuthDomain.IT_NRW);
	}
}
