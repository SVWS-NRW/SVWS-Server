package de.svws_nrw.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.svws_nrw.db.DBDriver;

/**
 * Tests für die Verwaltung der Schemata in der {@link SVWSKonfiguration}.
 */
@DisplayName("SVWSKonfiguration: Schemata")
class SVWSKonfigurationSchemaTest {

	@TempDir
	private Path tempDir;

	private SVWSKonfiguration config;

	private static SVWSKonfiguration createConfig() {
		return SVWSKonfiguration.getDefault(null, null, null, null, null, null, DBDriver.MARIA_DB, "localhost", 3306, true, null, null, null);
	}

	@BeforeEach
	void setup() throws SVWSKonfigurationException {
		config = createConfig();
		config.setFilename(tempDir.resolve("svwsconfig.json").toString());
		config.createOrUpdateSchema("Schule", "user", "alt", false);
	}

	@AfterEach
	void tearDown() {
		// Der Pfad der Konfiguration verweist sonst auf ein gelöschtes Verzeichnis
		createConfig();
	}

	@Test
	@DisplayName("Nach dem Aktualisieren werden die neuen Zugangsdaten verwendet")
	void createOrUpdateSchema_existingSchema_updatesDBConfig() throws SVWSKonfigurationException {
		config.createOrUpdateSchema("Schule", "user", "neu", false);
		assertThat(config.getDBConfig("Schule").getPassword()).isEqualTo("neu");
		assertThat(config.getDBAnzahl()).isEqualTo(1);
	}

	@Test
	@DisplayName("Bei abweichender Schreibweise wird der vorhandene Eintrag ersetzt")
	void createOrUpdateSchema_differentCase_replacesEntry() throws SVWSKonfigurationException {
		config.createOrUpdateSchema("schule", "user", "neu", false);
		assertThat(config.getSchemaList()).extracting(s -> s.name).containsExactly("schule");
		assertThat(config.getDBConfig("schule").getPassword()).isEqualTo("neu");
		assertThat(config.getDBAnzahl()).isEqualTo(1);
		assertThat(config.getDefaultSchema()).isEqualTo("schule");
	}

	@Test
	@DisplayName("Ein Schema wird unabhängig von der Schreibweise entfernt")
	void removeSchema_differentCase_removesEntry() throws SVWSKonfigurationException {
		config.removeSchema("SCHULE");
		assertThat(config.hasSchema("Schule")).isFalse();
		assertThat(config.getDBAnzahl()).isZero();
	}

	@Test
	@DisplayName("Sperren und Deaktivieren sind unabhängig von der Schreibweise")
	void lockAndDeactivate_differentCase_affectSameSchema() {
		assertThat(config.lockSchema("schule")).isTrue();
		assertThat(config.lockSchema("SCHULE")).isFalse();
		assertThat(config.isLockedSchema("Schule")).isTrue();
		assertThat(config.unlockSchema("Schule")).isTrue();
		assertThat(config.deactivateSchema("schule")).isTrue();
		assertThat(config.isDeactivatedSchema("Schule")).isTrue();
		assertThat(config.activateSchema("SCHULE")).isTrue();
	}

	@Test
	@DisplayName("Parallele Änderungen und Zugriffe sind möglich")
	void createAndRemove_parallel_keepsConsistentState() {
		final List<String> names = IntStream.range(0, 40).mapToObj(i -> "Schule" + i).toList();
		assertThatCode(() -> names.parallelStream().forEach(name -> {
			try {
				config.createOrUpdateSchema(name, "user", "pw", false);
				assertThat(config.getSchemaList()).isNotEmpty();
				assertThat(config.getSchemanameCaseConfig(name.toLowerCase())).isEqualTo(name);
				config.removeSchema(name);
			} catch (final SVWSKonfigurationException e) {
				throw new IllegalStateException(e);
			}
		})).doesNotThrowAnyException();
		assertThat(config.getDBAnzahl()).isEqualTo(1);
	}

}
