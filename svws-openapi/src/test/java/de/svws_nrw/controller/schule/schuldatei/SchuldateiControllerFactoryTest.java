package de.svws_nrw.controller.schule.schuldatei;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.SchuljahresabschnitteRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiOrganisationseinheitArtRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiOrganisationseinheitRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiStateRepository;
import de.svws_nrw.repo.schule.schuldatei.SchuldateiStateRepositoryFactory;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Tests für die {@link SchuldateiControllerFactory}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SchuldateiControllerFactory")
class SchuldateiControllerFactoryTest {

	@Mock
	private HttpServletRequest request;

	private MockedStatic<DBBenutzerUtils> dbBenutzerUtilsMock;
	private MockedStatic<SchuldateiStateRepositoryFactory> repositoryFactoryMock;
	private MockedStatic<EigeneSchuleRepositoryFactory> schuleRepositoryFactoryMock;

	@BeforeEach
	void setUp() {
		dbBenutzerUtilsMock = mockStatic(DBBenutzerUtils.class);
		repositoryFactoryMock = mockStatic(SchuldateiStateRepositoryFactory.class);
		schuleRepositoryFactoryMock = mockStatic(EigeneSchuleRepositoryFactory.class);
	}

	@AfterEach
	void tearDown() {
		dbBenutzerUtilsMock.close();
		repositoryFactoryMock.close();
		schuleRepositoryFactoryMock.close();
	}

	private void stubRepositories() {
		final SchuldateiStateRepositoryFactory repositoryFactory = mock(SchuldateiStateRepositoryFactory.class);
		when(repositoryFactory.getRepository()).thenReturn(mock(SchuldateiStateRepository.class));
		when(repositoryFactory.getOrganisationseinheitRepository()).thenReturn(mock(SchuldateiOrganisationseinheitRepository.class));
		when(repositoryFactory.getOrganisationseinheitArtRepository()).thenReturn(mock(SchuldateiOrganisationseinheitArtRepository.class));
		repositoryFactoryMock.when(SchuldateiStateRepositoryFactory::getNewInstance).thenReturn(repositoryFactory);
		final EigeneSchuleRepositoryFactory schuleRepositoryFactory = mock(EigeneSchuleRepositoryFactory.class);
		when(schuleRepositoryFactory.getSchuljahresabschnitteRepository()).thenReturn(mock(SchuljahresabschnitteRepository.class));
		schuleRepositoryFactoryMock.when(EigeneSchuleRepositoryFactory::getNewInstance).thenReturn(schuleRepositoryFactory);
	}

	@Test
	@DisplayName("withAdminAccess | fordert im ServerMode STABLE die Kompetenz ADMIN an und liefert einen Controller")
	void withAdminAccess_requiresAdmin() {
		dbBenutzerUtilsMock.when(() -> DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, BenutzerKompetenz.ADMIN)).thenReturn(mock(DBEntityManager.class));
		stubRepositories();

		final SchuldateiControllerFactory factory = SchuldateiControllerFactory.withAdminAccess(request);

		assertThat(factory).isNotNull();
		assertThat(factory.getController()).isInstanceOf(SchuldateiControllerImpl.class);
		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, BenutzerKompetenz.ADMIN), times(1));
	}

	@Test
	@DisplayName("withReadAccess | fordert im ServerMode STABLE keine besondere Kompetenz an und liefert einen Controller, auch für den Schulen-Katalog")
	void withReadAccess_requiresNoCompetence() {
		dbBenutzerUtilsMock.when(() -> DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, BenutzerKompetenz.KEINE)).thenReturn(mock(DBEntityManager.class));
		stubRepositories();

		final SchuldateiControllerFactory factory = SchuldateiControllerFactory.withReadAccess(request);

		assertThat(factory.getController()).isInstanceOf(SchuldateiControllerImpl.class);
		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE, BenutzerKompetenz.KEINE), times(1));
	}

}
