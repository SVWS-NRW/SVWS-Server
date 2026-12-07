package de.svws_nrw.service.bk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.repo.DbConnectionProvider;
import de.svws_nrw.repo.schueler.SchuelerRepositoryFactory;
import de.svws_nrw.repo.schule.EigeneSchuleRepositoryFactory;
import de.svws_nrw.repo.schule.kataloge.KatalogRepositoryFactory;

/**
 * Tests für die {@link BKGymServiceFactory}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Die Klasse BKGymServiceFactory")
class BKGymServiceFactoryTest {

	@Mock
	private SchuelerRepositoryFactory schuelerRepositoryFactory;

	@Mock
	private EigeneSchuleRepositoryFactory eigeneSchuleRepositoryFactory;

	@Mock
	private KatalogRepositoryFactory katalogRepositoryFactory;

	private BKGymServiceFactory factory;

	@BeforeEach
	void setUp() {
		factory = BKGymServiceFactory.getNewInstance(schuelerRepositoryFactory, eigeneSchuleRepositoryFactory, katalogRepositoryFactory);
	}

	@Test
	@DisplayName("getAbiturdatenService | Erstellt den Service und ruft alle benötigten Repositories ab")
	void getAbiturdatenService_success() {
		final var service = factory.getAbiturdatenService();

		assertThat(service).isInstanceOf(BKGymAbiturdatenService.class);
		verify(eigeneSchuleRepositoryFactory).getSchuljahresabschnitteRepository();
		verify(schuelerRepositoryFactory).getSchuelerRepository();
	}

	@Test
	@DisplayName("getLeistungsdatenService | Erstellt den Service samt Sprachenfolge-Service und ruft alle benötigten Repositories ab")
	void getLeistungsdatenService_success() {
		final var conn = mock(DBEntityManager.class);
		try (var dbConnectionProvider = mockStatic(DbConnectionProvider.class)) {
			dbConnectionProvider.when(DbConnectionProvider::getConnection).thenReturn(conn);

			final var service = factory.getLeistungsdatenService();

			assertThat(service).isInstanceOf(BKGymLeistungsdatenService.class);
		}
		verify(eigeneSchuleRepositoryFactory).getSchuleRepository();
		verify(eigeneSchuleRepositoryFactory).getSchuljahresabschnitteRepository();
		verify(katalogRepositoryFactory).getFachRepository();
		verify(schuelerRepositoryFactory).getSchuelerLernabschnittRepository();
		verify(schuelerRepositoryFactory).getSchuelerLeistungsdatenRepository();
		verify(schuelerRepositoryFactory).getSchuelerSprachpruefungenRepository();
		verify(katalogRepositoryFactory).getJahrgangRepository();
	}

}
