package de.svws_nrw.db.utils.schema;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.PersistenceUnits;

/**
 * Tests für die Sperre des Ziel-Schemas beim {@link DBMigrationManager}.
 */
@DisplayName("DBMigrationManager: Sperre des Ziel-Schemas")
class DBMigrationManagerLockTest {

	private static final String SCHEMA = "schule";

	private final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
	private final DBConfig tgtConfig =
			new DBConfig(PersistenceUnits.SVWS_DB, DBDriver.MARIA_DB, "localhost", SCHEMA, false, "svwsadmin", "geheim", false, false);
	private MockedStatic<SVWSKonfiguration> configMock;
	private MockedStatic<DBRootManager> rootManagerMock;

	@BeforeEach
	void setup() {
		configMock = mockStatic(SVWSKonfiguration.class);
		configMock.when(SVWSKonfiguration::get).thenReturn(config);
		rootManagerMock = mockStatic(DBRootManager.class);
	}

	@AfterEach
	void tearDown() {
		rootManagerMock.close();
		configMock.close();
	}

	private boolean createNewTargetSchema() {
		return DBMigrationManager.createNewTargetSchema(tgtConfig, "root", "root", new Logger());
	}

	@Test
	@DisplayName("Ist das Schema durch eine andere Operation gesperrt, so bleibt deren Sperre bestehen")
	void createNewTargetSchema_whenLocked_keepsForeignLock() {
		when(config.lockSchema(SCHEMA)).thenReturn(false);
		assertThat(createNewTargetSchema()).isFalse();
		verify(config, never()).unlockSchema(anyString());
		rootManagerMock.verifyNoInteractions();
	}

	@Test
	@DisplayName("Die eigene Sperre wird auch nach einem Fehler wieder freigegeben")
	void createNewTargetSchema_whenFailing_releasesOwnLock() {
		when(config.lockSchema(SCHEMA)).thenReturn(true);
		rootManagerMock.when(() -> DBRootManager.recreateDB(any(), any(), any(), any())).thenThrow(new DBException("Fehler"));
		assertThat(createNewTargetSchema()).isFalse();
		verify(config).unlockSchema(SCHEMA);
	}

	@Test
	@DisplayName("Im Erfolgsfall wird die eigene Sperre freigegeben")
	void createNewTargetSchema_onSuccess_releasesOwnLock() {
		when(config.lockSchema(SCHEMA)).thenReturn(true);
		rootManagerMock.when(() -> DBRootManager.recreateDB(any(), any(), any(), any())).thenReturn(true);
		assertThat(createNewTargetSchema()).isTrue();
		verify(config).unlockSchema(SCHEMA);
	}

}
