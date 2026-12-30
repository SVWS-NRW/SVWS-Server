package de.svws_nrw.api.privileged;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.core.data.BenutzerKennwort;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.data.schema.DBUtilsSchema;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBEntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests, wessen Zugangsdaten ein angemeldeter Datenbank-Benutzer prüfen lassen darf.
 */
@DisplayName("APIPrivilegedSchema: Prüfung von Zugangsdaten")
class APIPrivilegedSchemaCheckPasswordTest {

	private final HttpServletRequest request = mock(HttpServletRequest.class);
	private final DBEntityManager conn = mock(DBEntityManager.class);
	private final BenutzerKennwort credentials = new BenutzerKennwort();
	private MockedStatic<DBBenutzerUtils> dbUtilsMock;
	private MockedStatic<DBUtilsSchema> schemaMock;

	@BeforeEach
	void setup() {
		final Benutzer user = mock(Benutzer.class);
		when(user.getUsername()).thenReturn("svwsadmin");
		when(conn.getUser()).thenReturn(user);
		dbUtilsMock = mockStatic(DBBenutzerUtils.class, CALLS_REAL_METHODS);
		dbUtilsMock.when(() -> DBBenutzerUtils.getDBConnection(eq(request), any(), any())).thenReturn(conn);
		schemaMock = mockStatic(DBUtilsSchema.class);
		schemaMock.when(() -> DBUtilsSchema.checkDBPassword(credentials)).thenReturn(true);
		schemaMock.when(() -> DBUtilsSchema.checkDBRootUser(credentials)).thenReturn(true);
	}

	@AfterEach
	void tearDown() {
		schemaMock.close();
		dbUtilsMock.close();
	}

	private List<Response> check(final String username) {
		credentials.user = username;
		credentials.password = "geheim";
		final APIPrivilegedSchema api = new APIPrivilegedSchema();
		return List.of(api.checkDBPassword(credentials, request), api.checkDBPrivPassword(credentials, request));
	}

	@Test
	@DisplayName("Die eigenen Zugangsdaten dürfen geprüft werden")
	void check_ownCredentials_returnsResult() {
		assertThat(check("svwsadmin")).allSatisfy(response -> {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isEqualTo(true);
		});
	}

	@Test
	@DisplayName("Die Zugangsdaten anderer Benutzer werden nicht geprüft")
	void check_otherCredentials_returnsForbidden() {
		assertThat(check("root")).allSatisfy(response -> assertThat(response.getStatus()).isEqualTo(Status.FORBIDDEN.getStatusCode()));
		schemaMock.verifyNoInteractions();
	}

	@Test
	@DisplayName("Der privilegierte Datenbank-Benutzer darf die Zugangsdaten anderer Benutzer prüfen")
	void check_otherCredentialsAsPrivilegedUser_returnsResult() {
		when(conn.isPrivilegedDatabaseUser()).thenReturn(true);
		assertThat(check("anderer")).allSatisfy(response -> assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode()));
	}

}
