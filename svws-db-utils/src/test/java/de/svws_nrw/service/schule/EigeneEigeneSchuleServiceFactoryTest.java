package de.svws_nrw.service.schule;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.schulinternefunktion.SchulinterneFunktionRepository;
import de.svws_nrw.repo.schule.teilstandort.TeilstandortRepository;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionService;
import de.svws_nrw.service.schule.teilstandort.TeilstandortService;

/**
 * Tests für die Factory von Schul-Services
 */
@ExtendWith(MockitoExtension.class)
class EigeneEigeneSchuleServiceFactoryTest {

	@Mock
	private EigeneSchuleRepositoryFactory repoFactoryMock;

	@Mock
	private SchuljahresabschnitteRepository abschnitteRepoMock;

	@Mock
	private TeilstandortRepository teilstandortRepoMock;

	@Mock
	private SchulinterneFunktionRepository schulinterneFunktionRepoMock;

	@InjectMocks
	private EigeneSchuleServiceFactory serviceFactory;

	@Test
	@DisplayName("Test: getSchuljahresabschnittService liefert eine Instanz des Services")
	void testGetSchuljahresabschnittService() {
		when(repoFactoryMock.getSchuljahresabschnitteRepository()).thenReturn(abschnitteRepoMock);
		final SchuljahresabschnittService service = serviceFactory.getSchuljahresabschnittService();
		assertNotNull(service, "Der Service sollte nicht null sein.");
		verify(repoFactoryMock, times(1)).getSchuljahresabschnitteRepository();
	}

	@Test
	@DisplayName("Test: getTeilstandortService liefert eine Instanz des Services")
	void testGetTeilstandortService() {
		when(repoFactoryMock.getTeilstandortRepository()).thenReturn(teilstandortRepoMock);
		final TeilstandortService service = serviceFactory.getTeilstandortService();
		assertNotNull(service, "Der Service sollte nicht null sein.");
		verify(repoFactoryMock, times(1)).getTeilstandortRepository();
	}

	@Test
	@DisplayName("Test: getSchulinterneFunktionService liefert eine Instanz des Services")
	void testGetSchulinterneFunktionService() {
		when(repoFactoryMock.getSchulinterneFunktionRepository()).thenReturn(schulinterneFunktionRepoMock);
		final SchulinterneFunktionService service = serviceFactory.getSchulinterneFunktionService();
		assertNotNull(service, "Der Service sollte nicht null sein.");
		verify(repoFactoryMock, times(1)).getSchulinterneFunktionRepository();
	}

}
