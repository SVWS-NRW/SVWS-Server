package de.svws_nrw.controller.statistik;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.oauth.OAuthHttpClientFactory;
import de.svws_nrw.oauth.OAuthHttpClientImpl;
import de.svws_nrw.oauth.config.OAuthResourceServerConfig;
import de.svws_nrw.oauth.config.OAuthResourceType;
import de.svws_nrw.oauth.config.OAuthServerConfigResolver;
import de.svws_nrw.oauth.internal.OAuthDomain;
import de.svws_nrw.repo.DbConnectionProvider;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatistikabgabeControllerFactory")
class StatistikabgabeControllerFactoryTest {

	@Test
	@DisplayName("withWriteAccess | Controller wird erstellt und DBBenutzerUtils mit IT_NRW_STATISTIKABGABE aufgerufen")
	void withWriteAccess() {
		final var request = mock(HttpServletRequest.class);
		final var httpClientFactory = mock(OAuthHttpClientFactory.class);
		final var configResolver = mock(OAuthServerConfigResolver.class);
		final OAuthHttpClientImpl httpClient = mock(OAuthHttpClientImpl.class);

		when(httpClientFactory.getClient(OAuthDomain.IT_NRW)).thenReturn(httpClient);
		when(configResolver.getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_STATISTIKABGABE))
				.thenReturn(OAuthResourceServerConfig.IT_NRW_STATISTIKABGABE_TEST);
		try (MockedStatic<DBBenutzerUtils> dbUtilsMock = mockStatic(DBBenutzerUtils.class);
				MockedStatic<DbConnectionProvider> repoSupportMock = mockStatic(DbConnectionProvider.class);
				MockedStatic<OAuthHttpClientFactory> httpClientFactoryMock = mockStatic(OAuthHttpClientFactory.class);
				MockedStatic<OAuthServerConfigResolver> resolverMock = mockStatic(OAuthServerConfigResolver.class)) {
			final DBEntityManager conn = mock(DBEntityManager.class);
			repoSupportMock.when(DbConnectionProvider::getConnection).thenReturn(conn);
			httpClientFactoryMock.when(OAuthHttpClientFactory::getNewInstance).thenReturn(httpClientFactory);
			resolverMock.when(OAuthServerConfigResolver::getNewInstance).thenReturn(configResolver);

			final var factory = StatistikabgabeControllerFactory.withWriteAccess(request);

			dbUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.IT_NRW_STATISTIKABGABE)), times(1));
			assertThat(factory).isNotNull();
			assertThat(factory.getStatistikabgabeController()).isNotNull();
		}
	}

}
