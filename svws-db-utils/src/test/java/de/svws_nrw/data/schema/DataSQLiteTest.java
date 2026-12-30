package de.svws_nrw.data.schema;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für das Auslesen einer SQLite-Datenbank aus einer hochgeladenen SQLite- oder ZIP-Datei.
 */
@DisplayName("DataSQLite: SQLite-Daten aus SQLite- oder ZIP-Datei")
class DataSQLiteTest {

	private static final byte[] SQLITE = "SQLite format 3\0Testinhalt".getBytes(StandardCharsets.UTF_8);

	private static byte[] zip(final String... names) throws IOException {
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (ZipOutputStream zipOut = new ZipOutputStream(out)) {
			for (final String name : names) {
				zipOut.putNextEntry(new ZipEntry(name));
				zipOut.write(SQLITE);
				zipOut.closeEntry();
			}
		}
		return out.toByteArray();
	}

	@Test
	@DisplayName("Eine SQLite-Datei wird unverändert übernommen")
	void sqliteUnchanged() throws ApiOperationException {
		assertThat(DataSQLite.getSQLiteData(SQLITE)).isSameAs(SQLITE);
	}

	@Test
	@DisplayName("Aus einer ZIP-Datei wird die enthaltene SQLite-Datei entpackt")
	void zipExtracted() throws Exception {
		assertThat(DataSQLite.getSQLiteData(zip("Schule.SQLITE"))).isEqualTo(SQLITE);
	}

	@Test
	@DisplayName("Eine ZIP-Datei ohne SQLite-Datei wird mit 400 abgelehnt")
	void zipWithoutSQLite() {
		assertThatThrownBy(() -> DataSQLite.getSQLiteData(zip("Schule.mdb")))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Eine ZIP-Datei mit mehreren Dateien wird mit 400 abgelehnt")
	void zipWithMultipleFiles() {
		assertThatThrownBy(() -> DataSQLite.getSQLiteData(zip("a.sqlite", "b.sqlite")))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("Eine Datei, die keine SQLite-Datenbank enthält, wird mit 400 abgelehnt")
	void noSQLiteFile() {
		for (final byte[] data : new byte[][] { {}, "SQLite".getBytes(StandardCharsets.UTF_8), "Dies ist eine Textdatei".getBytes(StandardCharsets.UTF_8) }) {
			assertThatThrownBy(() -> DataSQLite.getSQLiteData(data))
					.isInstanceOf(ApiOperationException.class)
					.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
		}
	}

	@Test
	@DisplayName("Eine SQLite-Datei in einer ZIP-Datei wird nur bis zur maximalen Größe entpackt")
	void zipExceedsMaxSize() throws Exception {
		final byte[] zip = zip("Schule.sqlite");
		assertThat(DataSQLite.extractSQLiteFromZip(zip, SQLITE.length)).isEqualTo(SQLITE);
		assertThatThrownBy(() -> DataSQLite.extractSQLiteFromZip(zip, SQLITE.length - 1))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.REQUEST_ENTITY_TOO_LARGE);
	}

	@Test
	@DisplayName("Eine beschädigte ZIP-Datei wird mit 400 abgelehnt")
	void zipDamaged() throws Exception {
		final byte[] zip = zip("Schule.sqlite");
		assertThatThrownBy(() -> DataSQLite.getSQLiteData(Arrays.copyOf(zip, 50)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

}
