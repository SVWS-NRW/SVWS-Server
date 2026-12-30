package de.svws_nrw.api.privileged;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.data.BenutzerKennwort;
import de.svws_nrw.core.data.db.MigrateBody;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.data.schema.DBUtilsSchema;
import de.svws_nrw.db.DBEntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft, dass die Import- und Migrations-Endpunkte den Namen des Ziel-Schemas prüfen, bevor sie etwas anlegen, ersetzen
 * oder löschen. Bei einem ungültigen Namen darf die Datenbank-Verbindung nicht genutzt werden.
 */
@DisplayName("APIPrivilegedSchema: Prüfung des Ziel-Schemas vor Import und Migration")
class APIPrivilegedSchemaZielSchemaTest {

	private final HttpServletRequest request = mock(HttpServletRequest.class);
	private final DBEntityManager conn = mock(DBEntityManager.class);

	private MockedStatic<DBBenutzerUtils> dbUtilsMock;
	private MockedStatic<SVWSKonfiguration> konfigurationMock;
	private MockedStatic<DBUtilsSchema> dbUtilsSchemaMock;

	@BeforeEach
	void setUp() {
		dbUtilsMock = mockStatic(DBBenutzerUtils.class, CALLS_REAL_METHODS);
		dbUtilsMock.when(() -> DBBenutzerUtils.getDBConnection(any(), eq(ServerMode.STABLE), eq(BenutzerKompetenz.KEINE))).thenReturn(conn);
		final SVWSKonfiguration konfiguration = mock(SVWSKonfiguration.class);
		when(konfiguration.isLoggingEnabled()).thenReturn(false);
		konfigurationMock = mockStatic(SVWSKonfiguration.class);
		konfigurationMock.when(SVWSKonfiguration::get).thenReturn(konfiguration);
		// Die Prüfung der Rechte auf dem Ziel-Schema wird in einem eigenen Test geprüft
		dbUtilsSchemaMock = mockStatic(DBUtilsSchema.class, CALLS_REAL_METHODS);
		dbUtilsSchemaMock.when(() -> DBUtilsSchema.checkReplaceAccess(any())).thenAnswer(invocation -> null);
	}

	@AfterEach
	void tearDown() {
		dbUtilsSchemaMock.close();
		konfigurationMock.close();
		dbUtilsMock.close();
	}

	private static Stream<Named<BiFunction<String, HttpServletRequest, Response>>> endpunkte() {
		final APIPrivilegedSchema api = new APIPrivilegedSchema();
		final BenutzerKennwort kennwort = new BenutzerKennwort();
		kennwort.user = "svwsadmin";
		kennwort.password = "svwsadmin";
		return Stream.of(
				Named.of("migrateMDB2Schema", (s, r) -> api.migrateMDB2Schema(s, new DBMultipartBody(), r)),
				Named.of("migrateMDB2SchemaFramedPayload", (s, r) -> api.migrateMDB2SchemaFramedPayload(s, new ByteArrayInputStream(new byte[0]), r)),
				Named.of("importSQLite2Schema", (s, r) -> api.importSQLite2Schema(s, new DBMultipartBody(), r)),
				Named.of("migrateMariaDB2Schema", (s, r) -> api.migrateMariaDB2Schema(s, new MigrateBody(), r)),
				Named.of("migrateMySQL2Schema", (s, r) -> api.migrateMySQL2Schema(s, new MigrateBody(), r)),
				Named.of("migrateMSSQL2Schema", (s, r) -> api.migrateMSSQL2Schema(s, new MigrateBody(), r)),
				Named.of("importExistingSchema", (s, r) -> api.importExistingSchema(s, kennwort, r)));
	}

	private static Stream<Arguments> endpunkteMitUngueltigemZiel() {
		return endpunkte().flatMap(e -> Stream.of("schule?param=1", "a/b", "a;b", "mysql", "information_schema", "")
				.map(name -> Arguments.of(e, name)));
	}

	@ParameterizedTest(name = "{0} mit Ziel \"{1}\"")
	@MethodSource("endpunkteMitUngueltigemZiel")
	@DisplayName("Ein ungültiges Ziel-Schema wird mit 400 abgelehnt, ohne die Datenbank zu verändern")
	void ungueltigesZielSchema(final BiFunction<String, HttpServletRequest, Response> endpunkt, final String schemaname) {
		try (Response response = endpunkt.apply(schemaname, request)) {
			assertThat(response.getStatus()).isEqualTo(Status.BAD_REQUEST.getStatusCode());
		}
		// Die Verbindung wird nur wieder geschlossen, aber für nichts anderes genutzt
		verify(conn).close();
		verifyNoMoreInteractions(conn);
	}

	private static DBMultipartBody multipart(final String username, final String password, final byte[] database) {
		final DBMultipartBody body = new DBMultipartBody();
		body.database = database;
		body.schemaUsername = username;
		body.schemaUserPassword = password;
		return body;
	}

	private static MigrateBody migrateBody(final String username, final String password) {
		final MigrateBody body = new MigrateBody();
		body.srcLocation = "localhost";
		body.srcSchema = "schild";
		body.schemaUsername = username;
		body.schemaUserPassword = password;
		return body;
	}

	private void assertRejectedWithoutChanges(final Response result) {
		try (Response response = result) {
			assertThat(response.getStatus()).isEqualTo(Status.BAD_REQUEST.getStatusCode());
		}
		// Die Verbindung wird nur wieder geschlossen, aber für nichts anderes genutzt
		verify(conn).close();
		verifyNoMoreInteractions(conn);
	}

	@ParameterizedTest(name = "Benutzer \"{0}\", Kennwort \"{1}\"")
	@CsvSource(value = { "null, geheim", "'', geheim", "' ', geheim", "root, geheim", "svwsadmin, null" }, nullValues = "null")
	@DisplayName("Fehlende oder reservierte Zugangsdaten für das Ziel-Schema werden mit 400 abgelehnt, ohne die Datenbank zu verändern")
	void missingTargetCredentials_returnsBadRequest(final String username, final String password) {
		final byte[] database = new byte[] { 1 };
		final APIPrivilegedSchema api = new APIPrivilegedSchema();
		assertRejectedWithoutChanges(api.importSQLite2Schema("schule", multipart(username, password, database), request));
		clearInvocations(conn);
		assertRejectedWithoutChanges(api.migrateMDB2Schema("schule", multipart(username, password, database), request));
		clearInvocations(conn);
		assertRejectedWithoutChanges(api.migrateMariaDB2Schema("schule", migrateBody(username, password), request));
	}

	@Test
	@DisplayName("Eine fehlende Quell-Datenbank wird mit 400 abgelehnt, ohne die Datenbank zu verändern")
	void missingDatabase_returnsBadRequest() {
		final APIPrivilegedSchema api = new APIPrivilegedSchema();
		assertRejectedWithoutChanges(api.importSQLite2Schema("schule", multipart("svwsadmin", "geheim", null), request));
		clearInvocations(conn);
		assertRejectedWithoutChanges(api.migrateMDB2Schema("schule", multipart("svwsadmin", "geheim", null), request));
		clearInvocations(conn);
		assertRejectedWithoutChanges(api.importSQLiteInto("schule", new DBMultipartBodyDataOnly(), request));
		clearInvocations(conn);
		assertRejectedWithoutChanges(api.migrateMDBInto("schule", new DBMultipartBodyDataOnly(), request));
	}

}
