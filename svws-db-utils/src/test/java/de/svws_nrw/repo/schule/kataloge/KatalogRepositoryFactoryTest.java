package de.svws_nrw.repo.schule.kataloge;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import org.jboss.resteasy.core.ResteasyContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
class KatalogRepositoryFactoryTest {

	@Mock
	private DBEntityManager mockedConn;

	@Mock
	private HttpServletRequest mockedRequest;

	@BeforeEach
	void setup() {
		// RestEasy-Kontext vorbereiten, da RepositorySupport genutzt wird und dieser dafür benötigt wird
		ResteasyContext.pushContext(HttpServletRequest.class, mockedRequest);
		when(mockedRequest.getAttribute("connection")).thenReturn(mockedConn);
	}

	@AfterEach
	void tearDown() {
		ResteasyContext.clearContextData();
	}

	@Test
	@DisplayName("Test: Erstelle eine Factory und erstelle alle Repository-Instanzen einmalig.")
	void testAllRepositoryGetters() {
		// Prüfe, ob eine Factory erfolgreich erstellt werden kann
		final KatalogRepositoryFactory factory = KatalogRepositoryFactory.getNewInstance();
		assertNotNull(factory);

		assertNotNull(factory.getFachRepository());
		assertNotNull(factory.getJahrgangRepository());
		assertNotNull(factory.getFoerderschwerpunktRepository());
		assertNotNull(factory.getSchuelerschwerpunktRepository());
		assertNotNull(factory.getOrtRepository());
		assertNotNull(factory.getOrtsteilRepository());
		assertNotNull(factory.getReligionRepository());
		assertNotNull(factory.getAnkreuzkompetenzKonfigurationRepository());
		assertNotNull(factory.getAnkreuzkompetenzRepository());
		assertNotNull(factory.getAnkreuzkompetenzJahrgangRepository());
		assertNotNull(factory.getFloskelRepository());
		assertNotNull(factory.getFloskelgruppeRepository());
		assertNotNull(factory.getFloskelJahrgangRepository());
		assertNotNull(factory.getTeilleistungsartRepository());
		assertNotNull(factory.getFachklasseRepository());
		assertNotNull(factory.getMerkmalRepository());
		assertNotNull(factory.getEinwilligungsartRepository());
		assertNotNull(factory.getLernplattformRepository());
		assertNotNull(factory.getLernplattformCredentialRepository());
		assertNotNull(factory.getEinwilligungsartRepository());
		assertNotNull(factory.getSchuleRepository());
		assertNotNull(factory.getFahrschuelerartRepository());
		assertNotNull(factory.getHaltestelleRepository());
		assertNotNull(factory.getEntlassgrundRepository());
		assertNotNull(factory.getBeschaeftigungsartRepository());
		assertNotNull(factory.getBetriebsartRepository());
		assertNotNull(factory.getVermerkartRepository());
		assertNotNull(factory.getTelefonartRepository());
		assertNotNull(factory.getKindergartenRepository());
	}

}
