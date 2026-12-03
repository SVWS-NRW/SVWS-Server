package de.svws_nrw.oauth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;

import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.oauth.internal.OAuthDomain;
import de.svws_nrw.utils.DbConnectionProviderStaticMockTest;

/**
 * Unit-Tests fuer {@link OAuthHttpClientFactory}.
 */
class OAuthHttpClientImplFactoryTest extends DbConnectionProviderStaticMockTest {

	private MockedStatic<SVWSKonfiguration> konfigurationMock;

	@BeforeEach
	void setUpKonfiguration() {
		// Spy auf die echte Konfiguration: nur der Server-Modus wird fixiert, alle anderen Werte (z. B. Keystore-Pfad) bleiben echt.
		final SVWSKonfiguration konfiguration = spy(SVWSKonfiguration.get());
		lenient().doReturn(ServerMode.DEV).when(konfiguration).getServerMode();
		konfigurationMock = mockStatic(SVWSKonfiguration.class);
		konfigurationMock.when(SVWSKonfiguration::get).thenReturn(konfiguration);
	}

	@AfterEach
	void tearDownKonfiguration() {
		konfigurationMock.close();
	}

	@Test
	@DisplayName("getNewInstance | returns non-null factory")
	void getNewInstanceReturnsNonNullFactory() {
		assertNotNull(OAuthHttpClientFactory.getNewInstance());
	}

	@Test
	@DisplayName("getClient | returns non-null client")
	void getClientReturnsNonNullClient() {
		final OAuthHttpClientFactory factory = OAuthHttpClientFactory.getNewInstance();
		final OAuthHttpClient client = factory.getClient(OAuthDomain.IT_NRW);
		assertNotNull(client);
	}

	@Test
	@DisplayName("createHttpClient | sets default connect timeout")
	void createHttpClientSetsDefaultConnectTimeout() {
		assertEquals(Optional.of(Duration.ofSeconds(10)), OAuthHttpClientFactory.createHttpClient().connectTimeout());
	}
}
