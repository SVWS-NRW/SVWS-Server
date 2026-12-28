package de.svws_nrw.service.lehrer;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.asd.utils.CoreTypeDataManager;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.repo.DbConnectionProvider;
import de.svws_nrw.repo.lehrer.LehrerRepositoryFactory;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


/**
 * Testklasse für die Factory von Lehrer-Services.
 */
@ExtendWith(MockitoExtension.class)
class LehrerServiceFactoryTest {

	@Mock
	private LehrerRepositoryFactory repoLehrerFactory;

	@Mock
	private EigeneSchuleRepositoryFactory repoSchuleFactory;

	@Mock
	private KatalogRepositoryFactory katalogRepositoryFactory;

	@InjectMocks
	private LehrerServiceFactory serviceFactory;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getNewInstance die Factory korrekt initialisiert")
	void testGetNewInstance() {
	    // Da der Konstruktor private ist, testen wir über die statische Methode
	    final var factory = LehrerServiceFactory.getNewInstance(repoLehrerFactory, repoSchuleFactory, katalogRepositoryFactory);

	    assertNotNull(factory);

	    // Um zu prüfen, ob die Repositories intern korrekt gesetzt wurden,
	    // rufen wir eine Methode auf, die diese nutzt.
	    factory.getLehrerLehrbefaehigungService();

	    verify(repoLehrerFactory).getLehrerPersonaldatenLehramtLehrbefaehigungenRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, on getLehrerLehramtService den Service korrekt erstellt")
	void testGetLehrerLehramtService() {
		final var service = serviceFactory.getLehrerLehramtService();
		assertNotNull(service);

		// Prüfe, ob die das Repository für die Lehramtsdaten genau einmal genutzt wird...
		verify(repoLehrerFactory, times(3)).getLehrerPersonaldatenLehramtRepository();

		// ... und auch (indirekt) die beiden Repositories für die Fachrichtungen und die Lehrbefähigungen
		verify(repoLehrerFactory).getLehrerPersonaldatenLehramtFachrichtungRepository();
		verify(repoLehrerFactory).getLehrerPersonaldatenLehramtLehrbefaehigungenRepository();
	}


	@Test
	@DisplayName("Test: Prüfe, on getLehrerPersonalabschnittsdatenAnrechnungsstundenService den Service korrekt erstellt")
	void testGetLehrerPersonalabschnittsdatenAnrechnungsstundenService() {
		final var service = serviceFactory.getLehrerPersonalabschnittsdatenAnrechnungsstundenService();
		assertNotNull(service);

		// Prüfe, ob auf das Schul-Repository ...
		verify(repoSchuleFactory).getSchuljahresabschnitteRepository();

		// ... und auf die drei Repositories zu Anrechnungs-, Mehr- und Minderleistungsstunden zurückgegriffen wird
		verify(repoLehrerFactory).getLehrerMehrleistungRepository();
		verify(repoLehrerFactory).getLehrerMinderleistungRepository();
		verify(repoLehrerFactory).getLehrerAnrechnungRepository();
	}


	@Test
	@DisplayName("Test: Prüfe, ob getLehrerAnrechnungsstundenService den Service mit dem Kontext korrekt erstellt")
	void testGetLehrerAnrechnungsstundenService() {
	    final var service = serviceFactory.getLehrerAnrechnungsstundenService();
	    assertNotNull(service);

	    verify(repoSchuleFactory).getSchuljahresabschnitteRepository();
	    verify(repoLehrerFactory).getLehrerPersonalabschnittsdatenRepository();
	    verify(repoLehrerFactory).getLehrerAnrechnungRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerMinderleistungService den Service mit dem Kontext korrekt erstellt")
	void testGetLehrerMinderleistungService() {
		try (MockedStatic<CoreTypeDataManager> ignored = Mockito.mockStatic(CoreTypeDataManager.class)) {
			final var service = serviceFactory.getLehrerMinderleistungService();
			assertNotNull(service);

			verify(repoSchuleFactory).getSchuljahresabschnitteRepository();
			verify(repoLehrerFactory).getLehrerPersonalabschnittsdatenRepository();
			verify(repoLehrerFactory).getLehrerMinderleistungRepository();
		}
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerFachrichtungService den Service mit dem Kontext korrekt erstellt")
	void getLehrerFachrichtungService() {
		final var service = serviceFactory.getLehrerFachrichtungService();
		assertNotNull(service);

		verify(repoLehrerFactory).getLehrerPersonaldatenLehramtFachrichtungRepository();
		verify(repoLehrerFactory).getLehrerPersonaldatenLehramtRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerLehrbefaehigungService den Service mit dem Kontext korrekt erstellt")
	void getLehrerLehrbefaehigungService() {
		final var service = serviceFactory.getLehrerLehrbefaehigungService();
		assertNotNull(service);

		verify(repoLehrerFactory).getLehrerPersonaldatenLehramtLehrbefaehigungenRepository();
		verify(repoLehrerFactory).getLehrerPersonaldatenLehramtRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerFotoService den Service mit dem Kontext korrekt erstellt")
	void getLehrerFotoService() {
		final var service = serviceFactory.getLehrerFotoService();
		assertNotNull(service);

		verify(repoLehrerFactory).getLehrerFotoRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerPersonaldatenService den Service mit dem Kontext korrekt erstellt")
	void getLehrerPersonaldatenService() {
		final var service = serviceFactory.getLehrerPersonaldatenService();
		assertNotNull(service);
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerLernplattformService den Service korrekt erstellt")
	void getLehrerLernplattformService() {
		final var service = serviceFactory.getLehrerLernplattformService();
		assertNotNull(service);

		verify(repoLehrerFactory).getLehrerLernplattformRepository();
		verify(repoLehrerFactory).getLehrerRepository();
		verify(katalogRepositoryFactory).getLernplattformRepository();
		verify(katalogRepositoryFactory).getLernplattformCredentialRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerEinwilligungService den Service korrekt erstellt")
	void getLehrerEinwilligungService() {
		final var service = serviceFactory.getLehrerEinwilligungService();
		assertNotNull(service);

		verify(repoLehrerFactory).getLehrerEinwilligungRepository();
		verify(repoLehrerFactory).getLehrerRepository();
		verify(katalogRepositoryFactory).getEinwilligungsartRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerStammdatenService den Service korrekt erstellt")
	void getLehrerStammdatenService() {
		final var service = serviceFactory.getLehrerStammdatenService();
		assertNotNull(service);

		// Das Lehrer-Repository nutzen der Stammdaten-, der Lernplattform-, der Einwilligungs- und der Personalabschnittsdaten-Service
		verify(repoLehrerFactory, times(4)).getLehrerRepository();
		verify(repoLehrerFactory).getLehrerLernplattformRepository();
		verify(repoLehrerFactory).getLehrerEinwilligungRepository();
		verify(repoLehrerFactory).getLehrerFotoRepository();
		verify(katalogRepositoryFactory).getLernplattformRepository();
		verify(katalogRepositoryFactory).getLernplattformCredentialRepository();
		verify(katalogRepositoryFactory).getEinwilligungsartRepository();
		verify(katalogRepositoryFactory).getOrtRepository();
		verify(katalogRepositoryFactory).getOrtsteilRepository();
		verify(repoSchuleFactory).getSchulleitungRepository();
		verify(repoSchuleFactory).getSchuleRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerListeService den Service korrekt erstellt")
	void getLehrerListeService() {
		final var service = serviceFactory.getLehrerListeService();
		assertNotNull(service);

		verify(repoLehrerFactory).getLehrerRepository();
		verify(repoSchuleFactory).getSchuljahresabschnitteRepository();
		verify(repoSchuleFactory).getSchuleRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerUnterrichtsdatenService den Service korrekt erstellt")
	void getLehrerUnterrichtsdatenService() {
		try (MockedStatic<DbConnectionProvider> provider = Mockito.mockStatic(DbConnectionProvider.class)) {
			provider.when(DbConnectionProvider::getConnection).thenReturn(Mockito.mock(DBEntityManager.class));
			final var service = serviceFactory.getLehrerUnterrichtsdatenService();
			assertNotNull(service);
		}

		verify(repoLehrerFactory, Mockito.atLeastOnce()).getLehrerRepository();
		verify(repoSchuleFactory, Mockito.atLeastOnce()).getSchuljahresabschnitteRepository();
		verify(repoSchuleFactory).getAbteilungenRepository();
		verify(repoSchuleFactory, Mockito.atLeastOnce()).getSchulleitungRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerUnterrichtCreateService den Service korrekt erstellt")
	void getLehrerUnterrichtCreateService() {
		try (MockedStatic<DbConnectionProvider> provider = Mockito.mockStatic(DbConnectionProvider.class)) {
			provider.when(DbConnectionProvider::getConnection).thenReturn(Mockito.mock(DBEntityManager.class));
			final var service = serviceFactory.getLehrerUnterrichtCreateService();
			assertNotNull(service);
		}

		verify(repoLehrerFactory).getLehrerRepository();
		verify(repoSchuleFactory).getSchuljahresabschnitteRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerUnterrichtDeleteService den Service korrekt erstellt")
	void getLehrerUnterrichtDeleteService() {
		try (MockedStatic<DbConnectionProvider> provider = Mockito.mockStatic(DbConnectionProvider.class)) {
			provider.when(DbConnectionProvider::getConnection).thenReturn(Mockito.mock(DBEntityManager.class));
			final var service = serviceFactory.getLehrerUnterrichtDeleteService();
			assertNotNull(service);
		}

		verify(repoLehrerFactory).getLehrerRepository();
		verify(repoSchuleFactory).getSchuljahresabschnitteRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerUnterrichtKursartService den Service korrekt erstellt")
	void getLehrerUnterrichtKursartService() {
		try (MockedStatic<DbConnectionProvider> provider = Mockito.mockStatic(DbConnectionProvider.class)) {
			provider.when(DbConnectionProvider::getConnection).thenReturn(Mockito.mock(DBEntityManager.class));
			final var service = serviceFactory.getLehrerUnterrichtKursartService();
			assertNotNull(service);
		}

		verify(repoSchuleFactory).getSchuljahresabschnitteRepository();
		verify(repoSchuleFactory).getSchuleRepository();
	}

	@Test
	@DisplayName("Test: Prüfe, ob getLehrerUnterrichtLehrerService den Service korrekt erstellt")
	void getLehrerUnterrichtLehrerService() {
		try (MockedStatic<DbConnectionProvider> provider = Mockito.mockStatic(DbConnectionProvider.class)) {
			provider.when(DbConnectionProvider::getConnection).thenReturn(Mockito.mock(DBEntityManager.class));
			final var service = serviceFactory.getLehrerUnterrichtLehrerService();
			assertNotNull(service);
		}

		verify(repoLehrerFactory).getLehrerRepository();
		verify(repoSchuleFactory).getSchuljahresabschnitteRepository();
	}
}
