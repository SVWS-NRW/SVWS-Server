package de.svws_nrw.data.schema;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Prüfung der Rechte eines Datenbank-Benutzers über {@link DBUtilsSchema#checkWriteAccess(DBEntityManager)}.
 */
@DisplayName("DBUtilsSchema.checkWriteAccess")
class DBUtilsSchemaWriteAccessTest {

	private final DBEntityManager conn = mock(DBEntityManager.class);
	private final Benutzer user = mock(Benutzer.class);
	private final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
	private MockedStatic<SVWSKonfiguration> configMock;

	@BeforeEach
	void setup() {
		when(conn.getDBSchema()).thenReturn("schule");
		when(conn.getUser()).thenReturn(user);
		when(user.getUsername()).thenReturn("svwsadmin");
		when(config.getPrivilegedDatabaseUser()).thenReturn("dbadmin");
		configMock = mockStatic(SVWSKonfiguration.class);
		configMock.when(SVWSKonfiguration::get).thenReturn(config);
	}

	@AfterEach
	void tearDown() {
		configMock.close();
	}

	private void assertRejected(final Status status) {
		assertThatThrownBy(() -> DBUtilsSchema.checkWriteAccess(conn))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(status));
	}

	@Test
	@DisplayName("Mit allen Rechten ist die Prüfung erfolgreich und die Tabelle wird wieder entfernt")
	void checkWriteAccess_withAllRights_succeedsAndDropsTable() {
		assertThatCode(() -> DBUtilsSchema.checkWriteAccess(conn)).doesNotThrowAnyException();
		verify(conn).executeNativeUpdate(startsWith("CREATE TABLE"));
		verify(conn, times(2)).executeNativeUpdate(startsWith("DROP TABLE"));
	}

	@Test
	@DisplayName("Ohne das Recht zum Löschen wird die Tabelle erst gar nicht angelegt")
	void checkWriteAccess_withoutDropRight_throwsForbiddenWithoutCreatingTable() {
		when(conn.executeNativeUpdate(startsWith("DROP TABLE"))).thenThrow(new PersistenceException("DROP command denied"));
		assertRejected(Status.FORBIDDEN);
		verify(conn, never()).executeNativeUpdate(startsWith("CREATE TABLE"));
	}

	@Test
	@DisplayName("Ohne das Recht zum Schreiben wird abgelehnt, aber die Tabelle entfernt")
	void checkWriteAccess_withoutInsertRight_throwsForbiddenAndDropsTable() {
		when(conn.executeNativeUpdate(startsWith("INSERT INTO"))).thenThrow(new PersistenceException("INSERT command denied"));
		assertRejected(Status.FORBIDDEN);
		verify(conn, times(2)).executeNativeUpdate(startsWith("DROP TABLE"));
	}

	@Test
	@DisplayName("Eine nicht abgeschlossene Transaktion wird als fehlendes Recht gewertet")
	void checkWriteAccess_whenUpdateFails_throwsForbidden() {
		when(conn.executeNativeUpdate(anyString())).thenReturn(Integer.MIN_VALUE);
		assertRejected(Status.FORBIDDEN);
	}

	@ParameterizedTest
	@ValueSource(strings = { "information_schema", "mysql", "MySQL" })
	@DisplayName("Ein Schema des Datenbanksystems wird unabhängig von den Rechten abgelehnt")
	void checkWriteAccess_onReservedSchema_throwsBadRequest(final String schema) {
		when(conn.getDBSchema()).thenReturn(schema);
		assertRejected(Status.BAD_REQUEST);
		verify(conn, never()).executeNativeUpdate(anyString());
	}

	@ParameterizedTest
	@ValueSource(strings = { "root", "dbadmin" })
	@DisplayName("Ein Schema ohne Eintrag in der Konfiguration darf nicht mit einem privilegierten Benutzer ersetzt werden")
	void checkReplaceAccess_asPrivilegedUserWithoutConfig_throwsBadRequest(final String username) {
		when(user.getUsername()).thenReturn(username);
		assertThatThrownBy(() -> DBUtilsSchema.checkReplaceAccess(conn))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST));
		verify(conn, never()).executeNativeUpdate(anyString());
	}

	@Test
	@DisplayName("Ein Schema mit Eintrag in der Konfiguration darf mit einem privilegierten Benutzer ersetzt werden")
	void checkReplaceAccess_asPrivilegedUserWithConfig_succeeds() {
		when(user.getUsername()).thenReturn("root");
		when(config.getDBConfig("schule")).thenReturn(mock(DBConfig.class));
		assertThatCode(() -> DBUtilsSchema.checkReplaceAccess(conn)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("Ein Schema ohne Eintrag in der Konfiguration darf mit einem eigenen Benutzer ersetzt werden, wenn dieser die Rechte besitzt")
	void checkReplaceAccess_asSchemaUser_checksWriteAccess() {
		assertThatCode(() -> DBUtilsSchema.checkReplaceAccess(conn)).doesNotThrowAnyException();
		when(conn.executeNativeUpdate(anyString())).thenReturn(Integer.MIN_VALUE);
		assertThatThrownBy(() -> DBUtilsSchema.checkReplaceAccess(conn))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.FORBIDDEN));
	}

}
