package de.svws_nrw.db.utils.schema;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.config.SVWSKonfigurationException;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBDriver;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.schema.dto.DTOInformationSchema;
import de.svws_nrw.db.schema.dto.DTOInformationUser;

/**
 * Tests für das Anlegen von Datenbank-Benutzern mit dem {@link DBRootManager}.
 */
@DisplayName("DBRootManager: Datenbank-Benutzer anlegen")
class DBRootManagerUserTest {

	private static final String PASSWORD = "ge'he\\im`";

	private final DBEntityManager conn = mock(DBEntityManager.class);
	private MockedStatic<DTOInformationUser> userMock;

	@BeforeEach
	void setup() throws DBException {
		final Benutzer user = mock(Benutzer.class);
		when(conn.getDBDriver()).thenReturn(DBDriver.MARIA_DB);
		when(conn.getUser()).thenReturn(user);
		when(user.connectTo("schule")).thenReturn(user);
		when(user.getEntityManager()).thenReturn(conn);
		when(conn.transactionCommit()).thenReturn(true);
		userMock = mockStatic(DTOInformationUser.class);
		userMock.when(() -> DTOInformationUser.queryNames(any())).thenReturn(List.of("root"));
	}

	@AfterEach
	void tearDown() {
		userMock.close();
	}

	@Test
	@DisplayName("Das Kennwort ist nicht Teil des SQL-Befehls und der Benutzername wird maskiert")
	void createDBAdminUser_withSpecialCharacters_bindsPasswordAndQuotesName() throws DBException {
		assertThat(DBRootManager.createDBAdminUser(conn, "ad`min", PASSWORD, "schule")).isTrue();
		verify(conn).executeNativeUpdateWithSecret("CREATE USER IF NOT EXISTS `ad``min` IDENTIFIED BY ?", PASSWORD);
		verify(conn).transactionNativeUpdate("GRANT ALL PRIVILEGES ON `schule`.* TO `ad``min`");
		verify(conn, never()).executeNativeUpdate(contains("IDENTIFIED"));
	}

	@Test
	@DisplayName("Kann der Benutzer nicht angelegt werden, so werden keine Rechte vergeben")
	void createDBAdminUser_creationFails_returnsFalse() throws DBException {
		when(conn.executeNativeUpdateWithSecret(anyString(), anyString())).thenReturn(Integer.MIN_VALUE);
		assertThat(DBRootManager.createDBAdminUser(conn, "admin", PASSWORD, "schule")).isFalse();
		verify(conn, never()).transactionNativeUpdate(anyString());
	}

	@Test
	@DisplayName("Platzhalter im Namen des Schemas werden bei der Vergabe der Rechte maskiert")
	void grantAdminRights_withWildcardInName_escapesWildcard() {
		assertThat(DBRootManager.grantAdminRights(conn, "admin", "schule_1%")).isTrue();
		verify(conn).transactionNativeUpdate("GRANT ALL PRIVILEGES ON `schule\\_1\\%`.* TO `admin`");
		verify(conn).transactionNativeUpdate("GRANT GRANT OPTION ON `schule\\_1\\%`.* TO `admin`");
	}

	@Test
	@DisplayName("Beim Löschen eines Schemas werden auch früher ohne Maskierung vergebene Rechte entzogen")
	void dropDBSchemaIfExists_withWildcardInName_revokesBothSpellings() throws SVWSKonfigurationException {
		final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
		final DBConfig dbConfig = mock(DBConfig.class);
		when(dbConfig.getUsername()).thenReturn("admin");
		when(dbConfig.getDBSchema()).thenReturn("schule_1");
		when(config.getSchemanameCaseConfig("schule_1")).thenReturn("schule_1");
		when(config.getDBConfig("schule_1")).thenReturn(dbConfig);
		try (MockedStatic<SVWSKonfiguration> configMock = mockStatic(SVWSKonfiguration.class);
				MockedStatic<DTOInformationSchema> schemaMock = mockStatic(DTOInformationSchema.class)) {
			configMock.when(SVWSKonfiguration::get).thenReturn(config);
			schemaMock.when(() -> DTOInformationSchema.getSchemanameCaseDB(conn, "schule_1")).thenReturn("schule_1");
			assertThat(DBRootManager.create(conn).dropDBSchemaIfExists("schule_1")).isTrue();
		}
		verify(conn).transactionNativeUpdate("REVOKE ALL PRIVILEGES ON `schule\\_1`.* FROM `admin`");
		verify(conn).transactionNativeUpdate("REVOKE ALL PRIVILEGES ON `schule_1`.* FROM `admin`");
	}

}
