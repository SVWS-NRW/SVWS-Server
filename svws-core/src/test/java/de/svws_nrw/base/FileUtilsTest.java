package de.svws_nrw.base;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests für das Schreiben von Dateien mit eingeschränkten Zugriffsrechten.
 */
@DisplayName("FileUtils: Dateien mit eingeschränkten Zugriffsrechten")
class FileUtilsTest {

	@TempDir
	private Path tempDir;

	private static String getPermissions(final Path path) throws IOException {
		return PosixFilePermissions.toString(Files.getPosixFilePermissions(path));
	}

	@Test
	@DisabledOnOs(OS.WINDOWS)
	@DisplayName("Auf eine neue Datei hat nur der Besitzer Zugriff")
	void writePrivateFile_newFile_isOnlyAccessibleByOwner() throws IOException {
		final Path path = tempDir.resolve("config.json");
		FileUtils.writePrivateFile(path, "neu");
		assertThat(path).hasContent("neu");
		assertThat(getPermissions(path)).isEqualTo("rw-------");
	}

	@Test
	@DisabledOnOs(OS.WINDOWS)
	@DisplayName("Eine vorhandene Datei behält ihre Rechte, auch über einen symbolischen Link")
	void writePrivateFile_existingFileAndLink_keepsPermissionsAndLink() throws IOException {
		final Path path = Files.writeString(Files.createDirectory(tempDir.resolve("conf")).resolve("config.json"), "alt und länger");
		Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("rw-r-----"));
		final Path link = Files.createSymbolicLink(tempDir.resolve("link.json"), path);
		FileUtils.writePrivateFile(link, "neu");
		assertThat(link).isSymbolicLink();
		assertThat(path).hasContent("neu");
		assertThat(getPermissions(path)).isEqualTo("rw-r-----");
		assertThat(path.getParent()).isDirectoryNotContaining("glob:**.tmp");
	}

	@Test
	@DisabledOnOs(OS.WINDOWS)
	@DisplayName("In einem schreibgeschützten Verzeichnis wird die vorhandene Datei direkt überschrieben")
	void writePrivateFile_directoryNotWritable_overwritesFile() throws IOException {
		final Path dir = Files.createDirectory(tempDir.resolve("conf"));
		final Path path = Files.writeString(dir.resolve("config.json"), "alt und länger");
		Files.setPosixFilePermissions(dir, PosixFilePermissions.fromString("r-xr-xr-x"));
		try {
			FileUtils.writePrivateFile(path, "neu");
			assertThat(path).hasContent("neu");
		} finally {
			Files.setPosixFilePermissions(dir, PosixFilePermissions.fromString("rwxr-xr-x"));
		}
	}

}
