package de.svws_nrw.service.signature;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.oauth.OAuthHttpClientFactory;
import de.svws_nrw.oauth.OAuthHttpClientImpl;
import de.svws_nrw.oauth.config.OAuthEnvironment;
import de.svws_nrw.oauth.config.OAuthResourceServerConfig;
import de.svws_nrw.oauth.config.OAuthResourceType;
import de.svws_nrw.oauth.config.OAuthServerConfigResolver;
import de.svws_nrw.oauth.internal.OAuthDomain;
import de.svws_nrw.service.benutzer.BenutzerServiceFactory;
import de.svws_nrw.service.schule.EigeneSchuleServiceFactory;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SignatureServiceFactoryTest {

	@Mock
	private OAuthHttpClientFactory authHttpClientFactory;

	@Mock
	private EigeneSchuleServiceFactory eigeneSchuleServiceFactory;

	@Mock
	private BenutzerServiceFactory benutzerServiceFactory;

	@Mock
	private OAuthServerConfigResolver configResolver;

	@BeforeEach
	void setUp() {
		lenient().when(authHttpClientFactory.getClient(any(OAuthDomain.class))).thenReturn(mock(OAuthHttpClientImpl.class));
		lenient().when(configResolver.getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_SIGNIERDIENST))
				.thenReturn(OAuthResourceServerConfig.IT_NRW_SIGNIERDIENST_TEST);
	}

	// -------------------------------------------------------------------------
	// Factory-Erzeugung
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getNewInstance()")
	class GetNewInstance {

		@Test
		@DisplayName("gibt eine nicht-null Instanz zurück")
		void getNewInstance_shouldReturnNonNullInstance() {
			final SignatureServiceFactory factory = SignatureServiceFactory.getNewInstance(authHttpClientFactory, eigeneSchuleServiceFactory, benutzerServiceFactory,
					configResolver);

			assertThat(factory).isNotNull();
		}

		@Test
		@DisplayName("gibt bei jedem Aufruf eine neue Instanz zurück")
		void getNewInstance_shouldReturnNewInstanceOnEachCall() {
			final SignatureServiceFactory factory1 = SignatureServiceFactory.getNewInstance(authHttpClientFactory, eigeneSchuleServiceFactory, benutzerServiceFactory,
					configResolver);
			final SignatureServiceFactory factory2 = SignatureServiceFactory.getNewInstance(authHttpClientFactory, eigeneSchuleServiceFactory, benutzerServiceFactory,
					configResolver);

			assertThat(factory1).isNotSameAs(factory2);
		}

		@Test
		@DisplayName("wirft NullPointerException wenn httpClientFactory null ist")
		void getNewInstance_shouldThrow_whenHttpClientFactoryIsNull() {
			final SignatureServiceFactory factoryInstance = SignatureServiceFactory.getNewInstance(null, eigeneSchuleServiceFactory, benutzerServiceFactory,
					configResolver);
			assertThatThrownBy(factoryInstance::getSignatureService)
					.isInstanceOf(NullPointerException.class);
		}

		@Test
		@DisplayName("wirft NullPointerException wenn schuleFactory null ist")
		void getNewInstance_shouldThrow_whenSchuleFactoryIsNull() {
			final SignatureServiceFactory factoryInstance = SignatureServiceFactory.getNewInstance(authHttpClientFactory, null, benutzerServiceFactory,
					configResolver);
			assertThatThrownBy(factoryInstance::getSignatureService)
					.isInstanceOf(NullPointerException.class);
		}

		@Test
		@DisplayName("wirft NullPointerException wenn benutzerServiceFactory null ist")
		void getNewInstance_shouldThrow_whenBenutzerServiceFactoryIsNull() {
			final SignatureServiceFactory factoryInstance = SignatureServiceFactory.getNewInstance(authHttpClientFactory, eigeneSchuleServiceFactory, null,
					configResolver);
			assertThatThrownBy(factoryInstance::getSignatureService)
					.isInstanceOf(NullPointerException.class);
		}

		@Test
		@DisplayName("wirft NullPointerException wenn configResolver null ist")
		void getNewInstance_shouldThrow_whenConfigResolverIsNull() {
			final SignatureServiceFactory factoryInstance = SignatureServiceFactory.getNewInstance(authHttpClientFactory, eigeneSchuleServiceFactory,
					benutzerServiceFactory, null);
			assertThatThrownBy(factoryInstance::getSignatureService)
					.isInstanceOf(NullPointerException.class);
		}
	}

	// -------------------------------------------------------------------------
	// Service-Erzeugung
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getSignatureService()")
	class GetSignatureService {

		private SignatureServiceFactory cut;

		@BeforeEach
		void setUp() {
			cut = SignatureServiceFactory.getNewInstance(
					SignatureServiceFactoryTest.this.authHttpClientFactory,
					SignatureServiceFactoryTest.this.eigeneSchuleServiceFactory,
					SignatureServiceFactoryTest.this.benutzerServiceFactory,
					SignatureServiceFactoryTest.this.configResolver
			);
		}

		@Test
		@DisplayName("gibt eine nicht-null Instanz zurück")
		void getSignatureService_shouldReturnNonNullInstance() {
			final SignatureService service = cut.getSignatureService();

			assertThat(service).isNotNull();
		}

		@Test
		@DisplayName("gibt eine SignatureServiceImpl-Instanz zurück")
		void getSignatureService_shouldReturnSignatureServiceImplInstance() {
			final SignatureService service = cut.getSignatureService();

			assertThat(service).isInstanceOf(SignatureServiceImpl.class);
		}

		@Test
		@DisplayName("gibt bei jedem Aufruf eine neue Instanz zurück")
		void getSignatureService_shouldReturnNewInstanceOnEachCall() {
			final SignatureService service1 = cut.getSignatureService();
			final SignatureService service2 = cut.getSignatureService();

			assertThat(service1).isNotSameAs(service2);
		}

		@Test
		@DisplayName("ruft getClient() auf der httpClientFactory auf")
		void getSignatureService_shouldCallGetClientOnFactory() {
			cut.getSignatureService();

			verify(SignatureServiceFactoryTest.this.authHttpClientFactory, times(1)).getClient(OAuthDomain.IT_NRW);
		}

		@Test
		@DisplayName("ruft bei mehrfachem Aufruf jedes Mal getClient() auf")
		void getSignatureService_shouldCallGetClientOnEachCall() {
			cut.getSignatureService();
			cut.getSignatureService();
			cut.getSignatureService();

			verify(SignatureServiceFactoryTest.this.authHttpClientFactory, times(3)).getClient(OAuthDomain.IT_NRW);
		}

		@Test
		@DisplayName("liest die Signierdienst-URL aus der Config zu IT_NRW und IT_NRW_SIGNIERDIENST")
		void getSignatureService_shouldReadUrlFromConfig() {
			cut.getSignatureService();

			verify(configResolver, times(1)).getResourceServer(OAuthDomain.IT_NRW, OAuthResourceType.IT_NRW_SIGNIERDIENST);
		}

		@Test
		@DisplayName("wirft 500, wenn kein Eintrag in der Java-Konfiguration existiert (z. B. STABLE ohne PROD-Eintrag)")
		void getSignatureService_shouldPropagateMissingConfig() {
			final SignatureServiceFactory prodFactory = SignatureServiceFactory.getNewInstance(authHttpClientFactory, eigeneSchuleServiceFactory,
					benutzerServiceFactory, new OAuthServerConfigResolver(OAuthEnvironment.PROD));

			assertThatThrownBy(prodFactory::getSignatureService)
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Response.Status.INTERNAL_SERVER_ERROR)
					.hasMessageContaining("PROD");
		}
	}
}
