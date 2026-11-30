package de.svws_nrw.oauth.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.oauth.internal.OAuthDomain;
import jakarta.ws.rs.core.Response;

/**
 * Tests für {@link OAuthServerConfigResolver}.
 */
@DisplayName("Tests für OAuthServerConfigResolver")
class OAuthServerConfigResolverTest {

	private final OAuthServerConfigResolver cutTest = new OAuthServerConfigResolver(OAuthEnvironment.TEST);
	private final OAuthServerConfigResolver cutProd = new OAuthServerConfigResolver(OAuthEnvironment.PROD);

	@Test
	@DisplayName("Konstruktor | null als Umgebung wird abgelehnt")
	void konstruktorNull() {
		assertThatThrownBy(() -> new OAuthServerConfigResolver(null)).isInstanceOf(NullPointerException.class);
	}

	@Test
	@DisplayName("getNewInstance | STABLE nutzt die Umgebung PROD, für die es noch keinen Eintrag gibt: 500")
	void getNewInstanceStableNutztProd() {
		try (MockedStatic<SVWSKonfiguration> konfigurationMock = mockServerMode(ServerMode.STABLE)) {
			final var cut = OAuthServerConfigResolver.getNewInstance();

			assertThatThrownBy(() -> cut.getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_SIGNIERDIENST))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.INTERNAL_SERVER_ERROR)
					.hasMessageContaining("PROD");
		}
	}

	@ParameterizedTest
	@EnumSource(value = ServerMode.class, names = { "BETA", "ALPHA", "DEV" })
	@DisplayName("getNewInstance | BETA, ALPHA und DEV nutzen die Umgebung TEST")
	void getNewInstanceNichtStableNutztTest(final ServerMode serverMode) {
		try (MockedStatic<SVWSKonfiguration> konfigurationMock = mockServerMode(serverMode)) {
			assertThat(OAuthServerConfigResolver.getNewInstance().getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_SIGNIERDIENST))
					.isEqualTo(OAuthResourceServerConfig.IT_NRW_SIGNIERDIENST_TEST);
		}
	}

	private static MockedStatic<SVWSKonfiguration> mockServerMode(final ServerMode serverMode) {
		final SVWSKonfiguration konfiguration = mock(SVWSKonfiguration.class);
		when(konfiguration.getServerMode()).thenReturn(serverMode);
		final MockedStatic<SVWSKonfiguration> konfigurationMock = mockStatic(SVWSKonfiguration.class);
		konfigurationMock.when(SVWSKonfiguration::get).thenReturn(konfiguration);
		return konfigurationMock;
	}

	@Test
	@DisplayName("getResourceServer | liefert den Eintrag zu Domäne, Umgebung und Ressourcentyp")
	void getResourceServerTreffer() {
		assertThat(cutTest.getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_SIGNIERDIENST))
				.isEqualTo(OAuthResourceServerConfig.IT_NRW_SIGNIERDIENST_TEST);
	}

	@Test
	@DisplayName("getResourceServer | fehlender Eintrag: 500 mit Domäne, Umgebung und Ressource in der Meldung")
	void getResourceServerFehlt() {
		assertThatThrownBy(() -> cutProd.getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_SIGNIERDIENST))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.INTERNAL_SERVER_ERROR)
				.hasMessageContaining("IT_NRW")
				.hasMessageContaining("PROD")
				.hasMessageContaining("IT_NRW_SIGNIERDIENST");
	}

	@Test
	@DisplayName("getResourceServer | Domäne ohne Eintrag: 500")
	void getResourceServerDomaeneOhneEintrag() {
		assertThatThrownBy(() -> cutTest.getResourceServer(OAuthDomain.WENOM, OAuthResourceType.IT_NRW_SIGNIERDIENST))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.INTERNAL_SERVER_ERROR)
				.hasMessageContaining("WENOM")
				.hasMessageContaining("TEST");
	}

	@Test
	@DisplayName("getTokenServer | liefert den Eintrag zu Domäne und Umgebung")
	void getTokenServerTreffer() {
		assertThat(cutTest.getTokenServer(OAuthDomain.SCHULBEWERBUNG)).isEqualTo(OAuthTokenServerConfig.SCHULBEWERBUNG_TEST);
	}

	@Test
	@DisplayName("getTokenServer | fehlender Eintrag: 500 mit Domäne und Umgebung in der Meldung")
	void getTokenServerFehlt() {
		assertThatThrownBy(() -> cutProd.getTokenServer(OAuthDomain.IT_NRW))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.INTERNAL_SERVER_ERROR)
				.hasMessageContaining("IT_NRW")
				.hasMessageContaining("PROD");
	}

}
