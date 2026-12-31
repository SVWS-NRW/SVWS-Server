package de.svws_nrw.controller.abschluesse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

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
import de.svws_nrw.repo.DbConnectionProvider;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Testklasse für die {@link AbschlussControllerFactory}
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für die AbschlussControllerFactory")
class AbschlussControllerFactoryTest {

	@Mock
	private HttpServletRequest request;

	private MockedStatic<DBBenutzerUtils> dbBenutzerUtilsMock;

	private MockedStatic<DbConnectionProvider> dbConnectionProviderMock;

	@BeforeEach
	void setUp() {
		dbBenutzerUtilsMock = mockStatic(DBBenutzerUtils.class);
		dbConnectionProviderMock = mockStatic(DbConnectionProvider.class);
		final var conn = mock(DBEntityManager.class);
		dbConnectionProviderMock.when(DbConnectionProvider::getConnection).thenReturn(conn);
	}

	@AfterEach
	void tearDown() {
		dbConnectionProviderMock.close();
		dbBenutzerUtilsMock.close();
	}

	@Test
	@DisplayName("withReadAccess | ohne Angabe des Modus wird STABLE verwendet")
	void withReadAccess() {
		final var factory = AbschlussControllerFactory.withReadAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN)), times(1));
		assertThat(factory.getAbschlussController()).isNotNull();
		assertThat(factory.getAbschlussberechnungController()).isNotNull();
	}

	@Test
	@DisplayName("withReadAccessMode | der angegebene Modus wird geprüft")
	void withReadAccessMode() {
		final var factory = AbschlussControllerFactory.withReadAccess(request, ServerMode.DEV);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.DEV), eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ANSEHEN)), times(1));
		assertThat(factory.getAbschlussController()).isNotNull();
		assertThat(factory.getAbschlussberechnungController()).isNotNull();
	}

	@Test
	@DisplayName("withWriteAccess | ohne Angabe des Modus wird STABLE verwendet")
	void withWriteAccess() {
		final var factory = AbschlussControllerFactory.withWriteAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN),
				eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN)), times(1));
		assertThat(factory.getAbschlussController()).isNotNull();
		assertThat(factory.getAbschlussberechnungController()).isNotNull();
	}

	@Test
	@DisplayName("withWriteAccessMode | der angegebene Modus wird geprüft")
	void withWriteAccessMode() {
		final var factory = AbschlussControllerFactory.withWriteAccess(request, ServerMode.DEV);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.DEV), eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN),
				eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN)), times(1));
		assertThat(factory.getAbschlussController()).isNotNull();
		assertThat(factory.getAbschlussberechnungController()).isNotNull();
	}

}
