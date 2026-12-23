package de.svws_nrw.api.privileged;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.DBBenutzerUtils;
import de.svws_nrw.db.DBEntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft, dass der Import in ein neues Schema auch ZIP-Dateien erkennt und eine ungültige ZIP-Datei ablehnt,
 * bevor das Schema angelegt wird.
 */
@DisplayName("APIPrivilegedSchema: ZIP-Datei beim Import in ein neues Schema")
class APIPrivilegedSchemaImportZipTest {

	private final HttpServletRequest request = mock(HttpServletRequest.class);
	private final DBEntityManager conn = mock(DBEntityManager.class);

	private MockedStatic<DBBenutzerUtils> dbUtilsMock;
	private MockedStatic<SVWSKonfiguration> konfigurationMock;

	@BeforeEach
	void setUp() {
		dbUtilsMock = mockStatic(DBBenutzerUtils.class, CALLS_REAL_METHODS);
		dbUtilsMock.when(() -> DBBenutzerUtils.getDBConnection(any(), eq(ServerMode.STABLE), eq(BenutzerKompetenz.KEINE))).thenReturn(conn);
		final SVWSKonfiguration konfiguration = mock(SVWSKonfiguration.class);
		when(konfiguration.isLoggingEnabled()).thenReturn(false);
		konfigurationMock = mockStatic(SVWSKonfiguration.class);
		konfigurationMock.when(SVWSKonfiguration::get).thenReturn(konfiguration);
	}

	@AfterEach
	void tearDown() {
		konfigurationMock.close();
		dbUtilsMock.close();
	}

	private static byte[] zip(final String... names) throws IOException {
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (ZipOutputStream zipOut = new ZipOutputStream(out)) {
			for (final String name : names) {
				zipOut.putNextEntry(new ZipEntry(name));
				zipOut.write("SQLite format 3\0".getBytes(StandardCharsets.UTF_8));
				zipOut.closeEntry();
			}
		}
		return out.toByteArray();
	}

	@Test
	@DisplayName("Eine ZIP-Datei mit mehreren Dateien wird mit 400 abgelehnt, ohne die Datenbank zu verändern")
	void zipWithMultipleFiles() throws IOException {
		final DBMultipartBody body = new DBMultipartBody();
		body.database = zip("a.sqlite", "b.sqlite");
		body.schemaUsername = "svwsadmin";
		body.schemaUserPassword = "svwsadmin";
		try (Response response = new APIPrivilegedSchema().importSQLite2Schema("schule", body, request)) {
			assertThat(response.getStatus()).isEqualTo(Status.BAD_REQUEST.getStatusCode());
			assertThat(response.getEntity()).asString().contains("mehr als eine Datei");
		}
		// Die Verbindung wird nur wieder geschlossen, aber für nichts anderes genutzt
		verify(conn).close();
		verifyNoMoreInteractions(conn);
	}

}
