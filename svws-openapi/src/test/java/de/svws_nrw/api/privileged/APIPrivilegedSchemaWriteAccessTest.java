package de.svws_nrw.api.privileged;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;

import de.svws_nrw.core.data.schema.DatenbankVerbindungsdaten;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.data.schema.DBUtilsSchema;
import de.svws_nrw.data.schema.DataMigration;
import de.svws_nrw.data.schema.DataSQLite;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests, dass die Endpunkte, welche den Inhalt eines bestehenden Schemas ersetzen, zuvor die Rechte des angemeldeten Datenbank-Benutzers prüfen.
 */
@DisplayName("APIPrivilegedSchema: Rechte beim Ersetzen eines bestehenden Schemas")
class APIPrivilegedSchemaWriteAccessTest {

	private static final String SCHEMA = "schule";

	private final HttpServletRequest request = mock(HttpServletRequest.class);
	private final DBEntityManager conn = mock(DBEntityManager.class);
	private MockedStatic<DBBenutzerUtils> dbUtilsMock;
	private MockedStatic<DBUtilsSchema> schemaMock;
	private MockedStatic<DataSQLite> sqliteMock;
	private MockedStatic<DataMigration> migrationMock;

	@BeforeEach
	void setup() {
		dbUtilsMock = mockStatic(DBBenutzerUtils.class, CALLS_REAL_METHODS);
		dbUtilsMock.when(() -> DBBenutzerUtils.getDBConnection(eq(request), any(), any())).thenReturn(conn);
		schemaMock = mockStatic(DBUtilsSchema.class);
		schemaMock.when(() -> DBUtilsSchema.checkWriteAccess(conn)).thenThrow(new ApiOperationException(Status.FORBIDDEN));
		schemaMock.when(() -> DBUtilsSchema.checkReplaceAccess(conn)).thenThrow(new ApiOperationException(Status.FORBIDDEN));
		sqliteMock = mockStatic(DataSQLite.class);
		migrationMock = mockStatic(DataMigration.class);
	}

	@AfterEach
	void tearDown() {
		migrationMock.close();
		sqliteMock.close();
		schemaMock.close();
		dbUtilsMock.close();
	}

	private static Arguments endpoint(final String name, final BiFunction<APIPrivilegedSchema, HttpServletRequest, Response> call) {
		return Arguments.of(name, call);
	}

	static Stream<Arguments> endpoints() {
		final DBMultipartBodyDataOnly multipart = new DBMultipartBodyDataOnly();
		final DatenbankVerbindungsdaten source = new DatenbankVerbindungsdaten();
		return Stream.of(
				endpoint("import/sqlite", (api, r) -> api.importSQLiteInto(SCHEMA, multipart, r)),
				endpoint("migrate/mdb", (api, r) -> api.migrateMDBInto(SCHEMA, multipart, r)),
				endpoint("migrate/mdb/v2", (api, r) -> api.migrateMDBIntoPayload(SCHEMA, new byte[0], r)),
				endpoint("migrate/mariadb", (api, r) -> api.migrateMariaDBInto(SCHEMA, source, r)),
				endpoint("migrate/mariadb/{schulnummer}", (api, r) -> api.migrateMariaDBSchulnummerInto(SCHEMA, 123456, source, r)),
				endpoint("migrate/mysql", (api, r) -> api.migrateMySqlInto(SCHEMA, source, r)),
				endpoint("migrate/mysql/{schulnummer}", (api, r) -> api.migrateMySqlSchulnummerInto(SCHEMA, 123456, source, r)),
				endpoint("migrate/mssql", (api, r) -> api.migrateMsSqlServerInto(SCHEMA, source, r)),
				endpoint("migrate/mssql/{schulnummer}", (api, r) -> api.migrateMsSqlServerSchulnummerInto(SCHEMA, 123456, source, r)),
				endpoint("create", (api, r) -> api.createSchemaCurrentInto(SCHEMA, r)),
				endpoint("create/init/{schulnummer}", (api, r) -> api.initSchemaMitSchule(SCHEMA, 123456, r)));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("endpoints")
	@DisplayName("Ohne Schreibrechte wird mit 403 abgelehnt, ohne Daten zu verändern")
	void withoutWriteAccess_returnsForbidden(final String name, final BiFunction<APIPrivilegedSchema, HttpServletRequest, Response> call) {
		try (Response response = call.apply(new APIPrivilegedSchema(), request)) {
			assertThat(response.getStatus()).isEqualTo(Status.FORBIDDEN.getStatusCode());
		}
		sqliteMock.verifyNoInteractions();
		migrationMock.verifyNoInteractions();
	}

}
