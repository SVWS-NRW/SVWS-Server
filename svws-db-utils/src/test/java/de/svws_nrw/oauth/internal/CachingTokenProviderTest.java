package de.svws_nrw.oauth.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.oauth.Schema;
import de.svws_nrw.oauth.config.OAuthEnvironment;
import de.svws_nrw.oauth.config.OAuthResourceServerConfig;
import de.svws_nrw.oauth.config.OAuthResourceType;
import de.svws_nrw.oauth.config.OAuthServerConfigResolver;
import de.svws_nrw.oauth.config.OAuthTokenServerConfig;
import jakarta.ws.rs.core.Response;

/**
 * Unit-Tests fuer {@link CachingTokenProvider}.
 */
class CachingTokenProviderTest {

	private static final OAuthTokenServerConfig TOKEN_SERVER = OAuthTokenServerConfig.IT_NRW_TEST;
	private static final OAuthResourceServerConfig RESOURCE_SERVER = OAuthResourceServerConfig.IT_NRW_SIGNIERDIENST_TEST;
	private static final URI TOKEN_URL = TOKEN_SERVER.getUrl();
	private static final String SCOPE = RESOURCE_SERVER.getRequestScope();
	private static final OAuthResourceType TYPE = OAuthResourceType.IT_NRW_SIGNIERDIENST;

	private CredentialStore credentialStore;
	private OAuthFlow flow;
	private OAuthServerConfigResolver configResolver;
	private CachingTokenProvider cut;
	private Clock clock;

	@BeforeEach
	void setup() {
		clock = Clock.fixed(Instant.parse("2026-06-18T12:00:00Z"), ZoneOffset.UTC);
		credentialStore = mock(CredentialStore.class);
		flow = mock(OAuthFlow.class);
		configResolver = mock(OAuthServerConfigResolver.class);
		final ConcurrentMap<TokenCacheKey, CompletableFuture<AccessToken>> cache = new ConcurrentHashMap<>();
		cut = new CachingTokenProvider(credentialStore, flow, configResolver, cache, clock);
		stubConfig(OAuthDomain.IT_NRW);
	}

	private void stubConfig(final OAuthDomain domain) {
		when(configResolver.getTokenServer(domain)).thenReturn(TOKEN_SERVER);
		when(configResolver.getResourceServer(domain, TYPE)).thenReturn(RESOURCE_SERVER);
	}

	private static Credentials creds(final OAuthDomain domain) {
		return new Credentials("client-id", "client-secret", domain);
	}

	private static AccessToken token(final String value, final Instant expiresAt) {
		return new AccessToken(value, "Bearer", expiresAt);
	}

	@Test
	@DisplayName("getToken | liefert gecachtes Token und fragt Config und Flow nur beim ersten Aufruf")
	void getTokenReturnsCachedTokenWithoutAskingConfigAgain() {
		final Schema schema = new Schema("tenant_schema_a");
		final Credentials creds = creds(OAuthDomain.IT_NRW);
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(creds));
		final AccessToken token = token("v1", Instant.parse("2026-06-18T12:10:00Z"));
		when(flow.acquire(creds, TOKEN_URL, SCOPE)).thenReturn(token);

		final AccessToken first = cut.getToken(schema, OAuthDomain.IT_NRW, TYPE);
		final AccessToken second = cut.getToken(schema, OAuthDomain.IT_NRW, TYPE);

		assertSame(token, first);
		assertSame(token, second);
		verify(flow, times(1)).acquire(creds, TOKEN_URL, SCOPE);
		verify(configResolver, times(1)).getTokenServer(OAuthDomain.IT_NRW);
		verify(configResolver, times(1)).getResourceServer(OAuthDomain.IT_NRW, TYPE);
	}

	@Test
	@DisplayName("getToken | Cache-Treffer liefert das Token auch, wenn die Config inzwischen fehlt")
	void getTokenCacheHitDoesNotNeedConfig() {
		final Schema schema = new Schema("tenant_schema_a");
		final Credentials creds = creds(OAuthDomain.IT_NRW);
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(creds));
		final AccessToken token = token("v1", Instant.parse("2026-06-18T12:10:00Z"));
		when(flow.acquire(creds, TOKEN_URL, SCOPE)).thenReturn(token);
		cut.getToken(schema, OAuthDomain.IT_NRW, TYPE);
		when(configResolver.getTokenServer(OAuthDomain.IT_NRW))
				.thenThrow(new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR, "Config entfernt"));

		assertSame(token, cut.getToken(schema, OAuthDomain.IT_NRW, TYPE));
	}

	@Test
	@DisplayName("getToken | reicht Token-URL und Scope aus der Config an den Flow weiter")
	void getTokenPassesConfigToFlow() {
		final Schema schema = new Schema("tenant_schema_a");
		final Credentials creds = creds(OAuthDomain.IT_NRW);
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(creds));
		when(flow.acquire(any(), any(), any())).thenReturn(token("v1", Instant.parse("2026-06-18T12:10:00Z")));

		cut.getToken(schema, OAuthDomain.IT_NRW, TYPE);

		final org.mockito.ArgumentCaptor<URI> urlCaptor = org.mockito.ArgumentCaptor.forClass(URI.class);
		final org.mockito.ArgumentCaptor<String> scopeCaptor = org.mockito.ArgumentCaptor.forClass(String.class);
		verify(flow).acquire(eq(creds), urlCaptor.capture(), scopeCaptor.capture());
		assertEquals(TOKEN_URL, urlCaptor.getValue());
		assertEquals(SCOPE, scopeCaptor.getValue());
	}

	@Test
	@DisplayName("getToken | holt ein neues Token, wenn das gecachte abgelaufen ist")
	void getTokenFetchesNewTokenWhenCachedTokenIsExpired() {
		final Instant now = clock.instant();
		final Schema schema = new Schema("tenant_schema_a");
		final Credentials creds = creds(OAuthDomain.IT_NRW);
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(creds));
		final AccessToken expired = token("old", now.minusSeconds(60));
		final AccessToken fresh = token("new", now.plusSeconds(60));
		when(flow.acquire(creds, TOKEN_URL, SCOPE)).thenReturn(expired).thenReturn(fresh);

		final AccessToken first = cut.getToken(schema, OAuthDomain.IT_NRW, TYPE);
		final AccessToken second = cut.getToken(schema, OAuthDomain.IT_NRW, TYPE);

		assertSame(expired, first);
		assertSame(fresh, second);
		verify(flow, times(2)).acquire(creds, TOKEN_URL, SCOPE);
	}

	@Test
	@DisplayName("invalidate | entfernt den Cache-Eintrag und erzwingt einen neuen Abruf")
	void invalidateRemovesCachedEntryAndForcesRefetch() {
		final Schema schema = new Schema("tenant_schema_a");
		final Credentials creds = creds(OAuthDomain.IT_NRW);
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(creds));
		final AccessToken token1 = token("v1", Instant.parse("2026-06-18T12:10:00Z"));
		final AccessToken token2 = token("v2", Instant.parse("2026-06-18T12:10:00Z"));
		when(flow.acquire(creds, TOKEN_URL, SCOPE)).thenReturn(token1).thenReturn(token2);

		final AccessToken first = cut.getToken(schema, OAuthDomain.IT_NRW, TYPE);
		cut.invalidate(schema, OAuthDomain.IT_NRW, TYPE);
		final AccessToken second = cut.getToken(schema, OAuthDomain.IT_NRW, TYPE);

		assertSame(token1, first);
		assertSame(token2, second);
		verify(flow, times(2)).acquire(creds, TOKEN_URL, SCOPE);
	}

	@Test
	@DisplayName("getToken | verschiedene Domänen liefern getrennte Tokens")
	void getTokenDifferentDomainsYieldSeparateTokens() {
		final Schema schema = new Schema("tenant_schema_a");
		stubConfig(OAuthDomain.WENOM);
		final Credentials itNrw = creds(OAuthDomain.IT_NRW);
		final Credentials wenom = creds(OAuthDomain.WENOM);
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(itNrw));
		when(credentialStore.get(OAuthDomain.WENOM)).thenReturn(Optional.of(wenom));
		final AccessToken itNrwToken = token("it-nrw", Instant.parse("2026-06-18T12:10:00Z"));
		final AccessToken wenomToken = token("wenom", Instant.parse("2026-06-18T12:10:00Z"));
		when(flow.acquire(itNrw, TOKEN_URL, SCOPE)).thenReturn(itNrwToken);
		when(flow.acquire(wenom, TOKEN_URL, SCOPE)).thenReturn(wenomToken);

		assertSame(itNrwToken, cut.getToken(schema, OAuthDomain.IT_NRW, TYPE));
		assertSame(wenomToken, cut.getToken(schema, OAuthDomain.WENOM, TYPE));
	}

	@Test
	@DisplayName("getToken | wirft UnknownDomainException (in CompletionException), ohne Config oder Flow zu befragen")
	void getTokenThrowsWhenStoreHasNoCredentials() {
		final Schema schema = new Schema("tenant_schema_a");
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.empty());

		final CompletionException thrown = assertThrows(CompletionException.class, () -> cut.getToken(schema, OAuthDomain.IT_NRW, TYPE));

		assertInstanceOf(UnknownDomainException.class, thrown.getCause());
		verifyNoInteractions(flow);
		verifyNoInteractions(configResolver);
	}

	@Test
	@DisplayName("getToken | wirft UnknownDomainException bei null-Domäne, ohne Store, Config oder Flow zu befragen")
	void getTokenThrowsForNullDomain() {
		final Schema schema = new Schema("tenant_schema_a");

		final CompletionException thrown = assertThrows(CompletionException.class, () -> cut.getToken(schema, null, TYPE));

		assertInstanceOf(UnknownDomainException.class, thrown.getCause());
		verifyNoInteractions(credentialStore);
		verifyNoInteractions(flow);
		verifyNoInteractions(configResolver);
	}

	@Test
	@DisplayName("getToken | fehlende Resource-Server-Config: ApiOperationException (500) wird ausgepackt und nicht gecacht")
	void getTokenUnwrapsApiOperationExceptionFromResourceConfig() {
		final Schema schema = new Schema("tenant_schema_a");
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(creds(OAuthDomain.IT_NRW)));
		final ApiOperationException expected = new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR, "Keine Konfiguration (IT_NRW, PROD)");
		when(configResolver.getResourceServer(OAuthDomain.IT_NRW, TYPE)).thenThrow(expected);

		final ApiOperationException thrown = assertThrows(ApiOperationException.class, () -> cut.getToken(schema, OAuthDomain.IT_NRW, TYPE));

		assertSame(expected, thrown);
		verifyNoInteractions(flow);
	}

	@Test
	@DisplayName("getToken | fehlende Token-Server-Config: ApiOperationException (500) wird ausgepackt")
	void getTokenUnwrapsApiOperationExceptionFromTokenConfig() {
		final Schema schema = new Schema("tenant_schema_a");
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(creds(OAuthDomain.IT_NRW)));
		final ApiOperationException expected = new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR, "Keine Token-Konfiguration");
		when(configResolver.getTokenServer(OAuthDomain.IT_NRW)).thenThrow(expected);

		final ApiOperationException thrown = assertThrows(ApiOperationException.class, () -> cut.getToken(schema, OAuthDomain.IT_NRW, TYPE));

		assertSame(expected, thrown);
	}

	@Test
	@DisplayName("getToken | Credentials einer Domäne ohne Konfigurationseintrag: 500 aus der Java-Konfiguration, kein Token-Request")
	void getTokenDomaeneOhneKonfigurationseintrag() {
		final Schema schema = new Schema("tenant_schema_a");
		when(credentialStore.get(OAuthDomain.WENOM)).thenReturn(Optional.of(creds(OAuthDomain.WENOM)));
		final CachingTokenProvider provider = new CachingTokenProvider(credentialStore, flow, new OAuthServerConfigResolver(OAuthEnvironment.TEST),
				new ConcurrentHashMap<>(), clock);

		final ApiOperationException thrown = assertThrows(ApiOperationException.class, () -> provider.getToken(schema, OAuthDomain.WENOM, TYPE));

		assertEquals(Response.Status.INTERNAL_SERVER_ERROR, thrown.getStatus());
		verifyNoInteractions(flow);
	}

	@Test
	@DisplayName("getToken | fehlgeschlagener Abruf vergiftet den Cache nicht: der nächste Aufruf versucht es erneut")
	void getTokenRetriesAfterFailedFetch() {
		final Schema schema = new Schema("tenant_schema_a");
		final Credentials creds = creds(OAuthDomain.IT_NRW);
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(creds));
		when(configResolver.getResourceServer(OAuthDomain.IT_NRW, TYPE))
				.thenThrow(new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR, "noch keine Config"))
				.thenReturn(RESOURCE_SERVER);
		final AccessToken token = token("v1", Instant.parse("2026-06-18T12:10:00Z"));
		when(flow.acquire(creds, TOKEN_URL, SCOPE)).thenReturn(token);

		assertThrows(ApiOperationException.class, () -> cut.getToken(schema, OAuthDomain.IT_NRW, TYPE));
		final AccessToken second = cut.getToken(schema, OAuthDomain.IT_NRW, TYPE);

		assertSame(token, second);
	}

	@Test
	@DisplayName("getToken | TokenRequestException bleibt unverändert in der CompletionException")
	void getTokenKeepsTokenRequestExceptionWrapped() {
		final Schema schema = new Schema("tenant_schema_a");
		final Credentials creds = creds(OAuthDomain.IT_NRW);
		when(credentialStore.get(OAuthDomain.IT_NRW)).thenReturn(Optional.of(creds));
		when(flow.acquire(creds, TOKEN_URL, SCOPE)).thenThrow(new OAuthFlow.TokenRequestException("token request failed: " + TOKEN_URL));

		final CompletionException thrown = assertThrows(CompletionException.class, () -> cut.getToken(schema, OAuthDomain.IT_NRW, TYPE));

		assertInstanceOf(OAuthFlow.TokenRequestException.class, thrown.getCause());
	}
}
