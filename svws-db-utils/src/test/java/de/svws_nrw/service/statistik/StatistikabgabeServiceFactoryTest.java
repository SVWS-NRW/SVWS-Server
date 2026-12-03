package de.svws_nrw.service.statistik;

import de.svws_nrw.oauth.OAuthHttpClientFactory;
import de.svws_nrw.oauth.OAuthHttpClientImpl;
import de.svws_nrw.oauth.config.OAuthResourceServerConfig;
import de.svws_nrw.oauth.config.OAuthResourceType;
import de.svws_nrw.oauth.config.OAuthServerConfigResolver;
import de.svws_nrw.oauth.internal.OAuthDomain;
import de.svws_nrw.service.schule.EigeneSchuleService;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatistikabgabeServiceFactory")
class StatistikabgabeServiceFactoryTest {

	@Mock
	private OAuthHttpClientFactory httpClientFactory;

	@Mock
	private EigeneSchuleServiceFactory eigeneSchuleServiceFactory;

	@Mock
	private OAuthServerConfigResolver configResolver;

	private StatistikabgabeServiceFactory cut;

	@BeforeEach
	void setUp() {
		cut = StatistikabgabeServiceFactory.getNewInstance(httpClientFactory, eigeneSchuleServiceFactory, configResolver);
	}

	@Test
	@DisplayName("getStatistikabgabeService erzeugt einen Service mit der konfigurierten IT.NRW-URL")
	void getStatistikabgabeService_erzeugtService() {
		final OAuthHttpClientImpl httpClient = mock(OAuthHttpClientImpl.class);
		final EigeneSchuleService eigeneSchuleService = mock(EigeneSchuleService.class);

		when(configResolver.getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_STATISTIKABGABE))
				.thenReturn(OAuthResourceServerConfig.IT_NRW_STATISTIKABGABE_TEST);
		when(httpClientFactory.getClient(OAuthDomain.IT_NRW)).thenReturn(httpClient);
		when(eigeneSchuleServiceFactory.getSchuleService()).thenReturn(eigeneSchuleService);

		final var service = cut.getStatistikabgabeService();

		assertThat(service).isNotNull();
		verify(httpClientFactory).getClient(OAuthDomain.IT_NRW);
	}

}
