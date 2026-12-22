package de.svws_nrw.controller.kurse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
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
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.DbConnectionProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response.Status;

/**
 * Testklasse für die {@link KursControllerFactory}
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für die KursControllerFactory")
class KursControllerFactoryTest {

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
	@DisplayName("withReadAccessStable | Die DB-Verbindung wird mit UNTERRICHTSVERTEILUNG_ANSEHEN aufgebaut")
	void withReadAccessStable() {
		final var factory = KursControllerFactory.withReadAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ANSEHEN)), times(1));
		assertThat(factory).isNotNull();
	}

	@Test
	@DisplayName("withWriteAccessStable | Die DB-Verbindung wird im Modus STABLE mit UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN aufgebaut")
	void withWriteAccessStable() {
		final var factory = KursControllerFactory.withWriteAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)), times(1));
		assertThat(factory).isNotNull();
	}

	@Test
	@DisplayName("withDeleteAccessStable | Die DB-Verbindung wird im Modus STABLE mit UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN aufgebaut")
	void withDeleteAccessStable() {
		final var factory = KursControllerFactory.withDeleteAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)), times(1));
		assertThat(factory).isNotNull();
	}

	@Test
	@DisplayName("withSchuelerzuordnungWriteAccessStable | Im Modus STABLE wird UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN einzeln und für die Verbindung "
			+ "eine der Kompetenzen zum Ändern von Leistungsdaten geprüft")
	void withSchuelerzuordnungWriteAccessStable() {
		final var factory = KursControllerFactory.withSchuelerzuordnungWriteAccessStable(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getSVWSUser(
				eq(request), eq(ServerMode.STABLE), eq(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN)), times(1));
		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(eq(request), eq(ServerMode.STABLE),
				eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_ALLE_AENDERN), eq(BenutzerKompetenz.SCHUELER_LEISTUNGSDATEN_FUNKTIONSBEZOGEN_AENDERN)),
				times(1));
		assertThat(factory).isNotNull();
	}

	@Test
	@DisplayName("withSchuelerzuordnungWriteAccessStable | Fehlt UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN, wird keine DB-Verbindung aufgebaut")
	void withSchuelerzuordnungWriteAccessStableWithoutUnterrichtsverteilung() {
		final var error = new ApiOperationException(Status.FORBIDDEN);
		dbBenutzerUtilsMock.when(() -> DBBenutzerUtils.getSVWSUser(request, ServerMode.STABLE, BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN))
				.thenThrow(error);

		assertThatThrownBy(() -> KursControllerFactory.withSchuelerzuordnungWriteAccessStable(request)).isSameAs(error);
		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(any(), any(), any(BenutzerKompetenz[].class)), never());
	}

	@Test
	@DisplayName("withNoAccess | Die DB-Verbindung wird mit KEINE aufgebaut")
	void withNoAccess() {
		final var factory = KursControllerFactory.withNoAccess(request);

		dbBenutzerUtilsMock.verify(() -> DBBenutzerUtils.getDBConnection(
				eq(request), any(ServerMode.class), eq(BenutzerKompetenz.KEINE)), times(1));
		assertThat(factory).isNotNull();
	}

	@Test
	@DisplayName("getKursController | Es wird ein KursControllerImpl erstellt")
	void getKursController() {
		assertThat(KursControllerFactory.withReadAccessStable(request).getKursController()).isInstanceOf(KursControllerImpl.class);
	}

}
