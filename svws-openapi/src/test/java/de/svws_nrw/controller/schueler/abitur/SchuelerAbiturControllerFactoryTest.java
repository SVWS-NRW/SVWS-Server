package de.svws_nrw.controller.schueler.abitur;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.repo.DbConnectionProvider;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Tests für die {@link SchuelerAbiturControllerFactory}.
 */
@DisplayName("SchuelerAbiturControllerFactory")
class SchuelerAbiturControllerFactoryTest {

	private final HttpServletRequest request = mock(HttpServletRequest.class);

	private MockedStatic<DBBenutzerUtils> dbBenutzerUtilsMock;
	private MockedStatic<DbConnectionProvider> dbConnectionProviderMock;

	@BeforeEach
	void setUp() {
		dbBenutzerUtilsMock = mockStatic(DBBenutzerUtils.class);
		dbConnectionProviderMock = mockStatic(DbConnectionProvider.class);
		dbConnectionProviderMock.when(DbConnectionProvider::getConnection).thenReturn(mock(DBEntityManager.class));
	}

	@AfterEach
	void tearDown() {
		dbBenutzerUtilsMock.close();
		dbConnectionProviderMock.close();
	}

	@Test
	@DisplayName("withReadAccess | Verlangt im Modus STABLE eine Kompetenz zum Ansehen der Abiturdaten")
	void withReadAccess() {
		final var controller = SchuelerAbiturControllerFactory.withReadAccess(request).getSchuelerAbiturController();

		assertThat(controller).isNotNull();
		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE,
				BenutzerKompetenz.ABITUR_ANSEHEN_ALLGEMEIN, BenutzerKompetenz.ABITUR_ANSEHEN_FUNKTIONSBEZOGEN));
	}

	@Test
	@DisplayName("withWriteAccess | Verlangt im Modus STABLE eine Kompetenz zum Ändern der Abiturdaten")
	void withWriteAccess() {
		final var controller = SchuelerAbiturControllerFactory.withWriteAccess(request).getSchuelerAbiturController();

		assertThat(controller).isNotNull();
		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(request, ServerMode.STABLE,
				BenutzerKompetenz.ABITUR_AENDERN_ALLGEMEIN, BenutzerKompetenz.ABITUR_AENDERN_FUNKTIONSBEZOGEN));
	}

}
