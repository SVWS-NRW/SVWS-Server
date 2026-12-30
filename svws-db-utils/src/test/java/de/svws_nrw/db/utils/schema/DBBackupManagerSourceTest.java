package de.svws_nrw.db.utils.schema;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.anyString;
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
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBDriver;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.PersistenceUnits;
import de.svws_nrw.db.dto.current.schema.DTOSchemaStatus;
import de.svws_nrw.db.schema.SchemaRevisionen;
import jakarta.persistence.PersistenceException;

/**
 * Tests, dass der {@link DBBackupManager} eine ungeeignete Quell-Datenbank ablehnt, bevor das Ziel-Schema gesperrt oder verändert wird.
 */
@DisplayName("DBBackupManager: Prüfung der Quell-Datenbank")
class DBBackupManagerSourceTest {

	private final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
	private final DBEntityManager conn = mock(DBEntityManager.class);
	private final DBConfig tgtConfig =
			new DBConfig(PersistenceUnits.SVWS_DB, DBDriver.MARIA_DB, "localhost", "schule", false, "svwsadmin", "geheim", false, false);
	private MockedStatic<SVWSKonfiguration> configMock;
	private MockedStatic<DBRootManager> rootManagerMock;
	private DBBackupManager backup;

	@BeforeEach
	void setup() {
		configMock = mockStatic(SVWSKonfiguration.class);
		configMock.when(SVWSKonfiguration::get).thenReturn(config);
		rootManagerMock = mockStatic(DBRootManager.class);
		final DBSchemaManager schemaManager = mock(DBSchemaManager.class);
		when(schemaManager.getConnection()).thenReturn(conn);
		backup = new DBBackupManager(schemaManager);
	}

	@AfterEach
	void tearDown() {
		rootManagerMock.close();
		configMock.close();
	}

	private void assertRejected() {
		assertThatExceptionOfType(DBSourceException.class).isThrownBy(() -> backup.importDB(tgtConfig, "root", "root", -1, false, new Logger()));
		assertThatExceptionOfType(DBSourceException.class).isThrownBy(() -> backup.importDBInto(tgtConfig, -1, false, new Logger()));
		verify(config, never()).lockSchema(anyString());
		rootManagerMock.verifyNoInteractions();
	}

	private void givenRevision(final long revision) {
		final DTOSchemaStatus status = mock(DTOSchemaStatus.class);
		status.Revision = revision;
		when(conn.querySingle(DTOSchemaStatus.class)).thenReturn(status);
	}

	@Test
	@DisplayName("Quelle ohne Eintrag zur Revision")
	void importDB_withoutRevision_rejectsSource() {
		assertRejected();
	}

	@Test
	@DisplayName("Quelle, bei der die Revision nicht gelesen werden kann")
	void importDB_whenRevisionNotReadable_rejectsSource() {
		when(conn.querySingle(DTOSchemaStatus.class)).thenThrow(new PersistenceException("no such table"));
		assertRejected();
	}

	@Test
	@DisplayName("Quelle mit einer ungültigen Revision")
	void importDB_withNegativeRevision_rejectsSource() {
		givenRevision(-1);
		assertRejected();
	}

	@Test
	@DisplayName("Quelle mit einer neueren Revision, als der Server unterstützt")
	void importDB_withNewerRevision_rejectsSource() {
		givenRevision(SchemaRevisionen.maxDeveloperRevision.revision + 1L);
		assertRejected();
	}

}
