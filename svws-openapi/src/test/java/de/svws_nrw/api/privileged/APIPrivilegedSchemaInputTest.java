package de.svws_nrw.api.privileged;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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
import de.svws_nrw.core.data.BenutzerKennwort;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.utils.schema.DBRootManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Behandlung fehlender und ungültiger Angaben.
 */
@DisplayName("APIPrivilegedSchema: fehlende und ungültige Angaben")
class APIPrivilegedSchemaInputTest {

	private final HttpServletRequest request = mock(HttpServletRequest.class);
	private final DBEntityManager conn = mock(DBEntityManager.class);
	private final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
	private final APIPrivilegedSchema api = new APIPrivilegedSchema();
	private MockedStatic<DBBenutzerUtils> dbUtilsMock;
	private MockedStatic<SVWSKonfiguration> configMock;
	private MockedStatic<DBRootManager> rootManagerMock;

	@BeforeEach
	void setup() {
		when(conn.isPrivilegedDatabaseUser()).thenReturn(true);
		dbUtilsMock = mockStatic(DBBenutzerUtils.class, CALLS_REAL_METHODS);
		dbUtilsMock.when(() -> DBBenutzerUtils.getDBConnection(eq(request), any(), any())).thenReturn(conn);
		configMock = mockStatic(SVWSKonfiguration.class);
		configMock.when(SVWSKonfiguration::get).thenReturn(config);
		rootManagerMock = mockStatic(DBRootManager.class, CALLS_REAL_METHODS);
		rootManagerMock.when(() -> DBRootManager.create(conn)).thenReturn(mock(DBRootManager.class));
	}

	@AfterEach
	void tearDown() {
		rootManagerMock.close();
		configMock.close();
		dbUtilsMock.close();
	}

	private static void assertStatus(final Response response, final Status status) {
		try (response) {
			assertThat(response.getStatus()).isEqualTo(status.getStatusCode());
		}
	}

	@Test
	@DisplayName("Ein Schema wird ohne vollständige Zugangsdaten nicht angelegt")
	void createSchema_missingCredentials_returnsBadRequest() {
		final BenutzerKennwort credentials = new BenutzerKennwort();
		credentials.user = "admin";
		credentials.password = null;
		assertStatus(api.createSchemaCurrent("schule", null, request), Status.BAD_REQUEST);
		assertStatus(api.createSchemaCurrent("schule", credentials, request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Eine Migration ohne Verbindungsdaten wird abgelehnt")
	void migrate_missingBody_returnsBadRequest() {
		assertStatus(api.migrateMariaDB2Schema("schule", null, request), Status.BAD_REQUEST);
		assertStatus(api.migrateMySQL2Schema("schule", null, request), Status.BAD_REQUEST);
		assertStatus(api.migrateMSSQL2Schema("schule", null, request), Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Ein unbekanntes Schema kann nicht deaktiviert werden")
	void deactivateSchema_unknownSchema_returnsNotFound() {
		assertStatus(api.deactivateSchema("unbekannt", 1, request), Status.NOT_FOUND);
		verify(config, never()).deactivateSchema(any());
	}

	@Test
	@DisplayName("Beim Deaktivieren wird die Schreibweise der Konfiguration verwendet")
	void deactivateSchema_differentCase_usesNameFromConfig() {
		when(config.getSchemanameCaseConfig("schule")).thenReturn("Schule");
		when(config.deactivateSchema("Schule")).thenReturn(true);
		assertStatus(api.deactivateSchema("schule", 1, request), Status.NO_CONTENT);
	}

}
