package de.svws_nrw.data.schema;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.db.utils.schema.DBSchemaManager;
import de.svws_nrw.db.utils.schema.DBSchemaStatus;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für das Verhalten von {@link DataSQLite} bei einem Export, der nicht möglich ist.
 */
@DisplayName("DataSQLite: Export")
class DataSQLiteExportTest {

	@TempDir
	private Path tempDir;

	@Test
	@DisplayName("Ein Schema ohne SVWS-Tabellen wird mit 400 abgelehnt, ohne eine temporäre Datei zurückzulassen")
	void export_ofSchemaWithoutSvwsTables_throwsBadRequest() {
		final DBEntityManager conn = mock(DBEntityManager.class);
		when(conn.getDBSchema()).thenReturn("fremd");
		final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
		when(config.getTempPath()).thenReturn(tempDir.toString());
		final DBSchemaManager manager = mock(DBSchemaManager.class);
		when(manager.getSchemaStatus()).thenReturn(mock(DBSchemaStatus.class));
		try (MockedStatic<SVWSKonfiguration> configMock = mockStatic(SVWSKonfiguration.class);
				MockedStatic<DBSchemaManager> managerMock = mockStatic(DBSchemaManager.class)) {
			configMock.when(SVWSKonfiguration::get).thenReturn(config);
			managerMock.when(() -> DBSchemaManager.create(eq(conn), anyBoolean(), any())).thenReturn(manager);
			assertThatThrownBy(() -> DataSQLite.exportSQLite(conn, "fremd"))
					.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST));
		}
		assertThat(tempDir).isEmptyDirectory();
	}

}
