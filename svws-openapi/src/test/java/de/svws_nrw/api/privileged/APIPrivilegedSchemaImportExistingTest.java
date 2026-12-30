package de.svws_nrw.api.privileged;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.config.SVWSKonfigurationException;
import de.svws_nrw.core.data.BenutzerKennwort;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBDriver;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.schema.dto.DTOInformationSchema;
import de.svws_nrw.db.utils.schema.DBRootManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für das Hinzufügen eines bestehenden Schemas zu der SVWS-Konfiguration.
 */
@DisplayName("APIPrivilegedSchema: bestehendes Schema in die Konfiguration eintragen")
class APIPrivilegedSchemaImportExistingTest {

	private final HttpServletRequest request = mock(HttpServletRequest.class);
	private final DBEntityManager conn = mock(DBEntityManager.class);
	private final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
	private final DBRootManager rootManager = mock(DBRootManager.class);
	private final BenutzerKennwort credentials = new BenutzerKennwort();
	private MockedStatic<DBBenutzerUtils> dbUtilsMock;
	private MockedStatic<SVWSKonfiguration> configMock;
	private MockedStatic<DTOInformationSchema> schemaMock;
	private MockedStatic<DBRootManager> rootManagerMock;
	private MockedStatic<Benutzer> userMock;

	@BeforeEach
	void setup() {
		credentials.user = "svwsadmin";
		credentials.password = "geheim";
		when(conn.getDBDriver()).thenReturn(DBDriver.MARIA_DB);
		when(conn.getDBLocation()).thenReturn("localhost");
		dbUtilsMock = mockStatic(DBBenutzerUtils.class, CALLS_REAL_METHODS);
		dbUtilsMock.when(() -> DBBenutzerUtils.getDBConnection(eq(request), any(), any())).thenReturn(conn);
		configMock = mockStatic(SVWSKonfiguration.class);
		configMock.when(SVWSKonfiguration::get).thenReturn(config);
		schemaMock = mockStatic(DTOInformationSchema.class);
		schemaMock.when(() -> DTOInformationSchema.getSchemanameCaseDB(conn, "Schule")).thenReturn("schule");
		rootManagerMock = mockStatic(DBRootManager.class);
		rootManagerMock.when(() -> DBRootManager.create(conn)).thenReturn(rootManager);
		when(rootManager.checkUserNotExistsOrCredentialsValid(any())).thenReturn(true);
		userMock = mockStatic(Benutzer.class);
		userMock.when(() -> Benutzer.create(any())).thenReturn(mock(Benutzer.class));
	}

	@AfterEach
	void tearDown() {
		userMock.close();
		rootManagerMock.close();
		schemaMock.close();
		configMock.close();
		dbUtilsMock.close();
	}

	private void assertRejected(final String schema, final BenutzerKennwort kennwort, final Status status) throws SVWSKonfigurationException {
		try (Response response = new APIPrivilegedSchema().importExistingSchema(schema, kennwort, request)) {
			assertThat(response.getStatus()).isEqualTo(status.getStatusCode());
		}
		rootManagerMock.verify(() -> DBRootManager.createDBAdminUser(any(), any(), any(), any()), never());
		verify(config, never()).createOrUpdateSchema(any(), any(), any(), anyBoolean());
	}

	@Test
	@DisplayName("Unbekanntes Schema: 404")
	void importExisting_unknownSchema_returnsNotFound() throws SVWSKonfigurationException {
		assertRejected("unbekannt", credentials, Status.NOT_FOUND);
	}

	@Test
	@DisplayName("Falsches Kennwort eines vorhandenen Benutzers: 400, ohne ihm Rechte zuzuweisen")
	void importExisting_wrongPassword_returnsBadRequest() throws SVWSKonfigurationException {
		when(rootManager.checkUserNotExistsOrCredentialsValid(any())).thenReturn(false);
		assertRejected("Schule", credentials, Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Fehlende Zugangsdaten: 400")
	void importExisting_missingCredentials_returnsBadRequest() throws SVWSKonfigurationException {
		assertRejected("Schule", null, Status.BAD_REQUEST);
		assertRejected("Schule", new BenutzerKennwort(), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Privilegierter Benutzer: 400, damit dessen Kennwort nicht in der Konfiguration gespeichert wird")
	void importExisting_privilegedUser_returnsBadRequest() throws SVWSKonfigurationException {
		rootManagerMock.when(() -> DBRootManager.isReservedUserName("svwsadmin")).thenReturn(true);
		assertRejected("Schule", credentials, Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Bereits eingetragenes Schema: 400")
	void importExisting_alreadyConfigured_returnsBadRequest() throws SVWSKonfigurationException {
		when(config.getSchemanameCaseConfig("schule")).thenReturn("schule");
		assertRejected("Schule", credentials, Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Das Schema wird mit der Schreibweise aus der Datenbank eingetragen")
	void importExisting_validData_addsSchemaWithNameFromDatabase() throws SVWSKonfigurationException {
		try (Response response = new APIPrivilegedSchema().importExistingSchema("Schule", credentials, request)) {
			assertThat(response.getStatus()).isEqualTo(Status.NO_CONTENT.getStatusCode());
		}
		rootManagerMock.verify(() -> DBRootManager.createDBAdminUser(conn, "svwsadmin", "geheim", "schule"));
		verify(config).createOrUpdateSchema("schule", "svwsadmin", "geheim", false);
	}

}
