package de.svws_nrw.api.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.data.schule.SchuldateiUploadMetadata;
import de.svws_nrw.core.logger.LogConsumerList;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für das Parsen von Framed Octet-Streams, vor allem für das Aufräumen der temporären Datei im Fehlerfall.
 */
@DisplayName("FramedStreamParser")
class FramedStreamParserTest {

	/** Das temporäre Verzeichnis, das der Parser für seine temporären Dateien verwendet */
	@TempDir
	Path tempDir;

	/**
	 * Erstellt einen Framed Octet-Stream mit Längenpräfix, Metadaten und Binärdaten.
	 *
	 * @param binary   die Binärdaten
	 *
	 * @return die Bytes des Streams
	 *
	 * @throws IOException   falls der Stream nicht erstellt werden kann
	 */
	private static byte[] frame(final byte[] binary) throws IOException {
		final byte[] meta = "{\"timestamp\":\"2026-01-01 00:00:00.000\",\"lengthKonten\":1}".getBytes(StandardCharsets.UTF_8);
		final ByteArrayOutputStream bos = new ByteArrayOutputStream();
		try (DataOutputStream dos = new DataOutputStream(bos)) {
			dos.writeInt(meta.length);
			dos.write(meta);
			dos.write(binary);
		}
		return bos.toByteArray();
	}

	private long countTempFiles() throws IOException {
		try (Stream<Path> files = Files.list(tempDir)) {
			return files.count();
		}
	}

	private FramedPayload<SchuldateiUploadMetadata> parse(final InputStream is, final long maxBinarySize) {
		final Logger logger = new Logger();
		final LogConsumerList log = new LogConsumerList();
		logger.addConsumer(log);
		try (MockedStatic<SVWSKonfiguration> konfiguration = mockStatic(SVWSKonfiguration.class)) {
			final SVWSKonfiguration config = mock(SVWSKonfiguration.class);
			when(config.getTempPath()).thenReturn(tempDir.toString());
			konfiguration.when(SVWSKonfiguration::get).thenReturn(config);
			return FramedStreamParser.parse(logger, log, is, SchuldateiUploadMetadata.class, maxBinarySize, "test", "json");
		}
	}

	@Test
	@DisplayName("parse | schreibt die Binärdaten in eine temporäre Datei, die der Aufrufer entfernt")
	void parse_writesTempFile() throws IOException {
		final byte[] binary = "Binärdaten".getBytes(StandardCharsets.UTF_8);

		try (FramedPayload<SchuldateiUploadMetadata> payload = parse(new ByteArrayInputStream(frame(binary)), 1000)) {
			assertThat(payload.metadata().lengthKonten).isEqualTo(1);
			assertThat(Files.readAllBytes(payload.path())).isEqualTo(binary);
			assertThat(countTempFiles()).isEqualTo(1);
		}
		assertThat(countTempFiles()).isZero();
	}

	@Test
	@DisplayName("parse | entfernt die temporäre Datei, wenn die Daten das Limit überschreiten (413)")
	void parse_removesTempFileWhenTooLarge() throws IOException {
		final byte[] frame = frame(new byte[5000]);

		assertThatThrownBy(() -> parse(new ByteArrayInputStream(frame), 1000))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.REQUEST_ENTITY_TOO_LARGE);
		assertThat(countTempFiles()).as("Die temporäre Datei bleibt nicht im Temp-Verzeichnis liegen").isZero();
	}

	@Test
	@DisplayName("parse | entfernt die temporäre Datei auch bei einer RuntimeException beim Lesen, z.B. der Begrenzung des entpackten Requests durch RESTEasy")
	void parse_removesTempFileOnRuntimeException() throws IOException {
		final byte[] frame = frame(new byte[100]);
		final InputStream failing = new InputStream() {

			private final InputStream delegate = new ByteArrayInputStream(frame);

			@Override
			public int read() throws IOException {
				return delegate.read();
			}

			@Override
			public int read(final byte[] b, final int off, final int len) throws IOException {
				// Die Metadaten (4 + 55 Bytes) werden gelesen, danach bricht das Lesen der Binärdaten mit einer RuntimeException ab
				if (delegate.available() <= 100) {
					throw new WebApplicationException("Der entpackte Request ist zu groß", Status.REQUEST_ENTITY_TOO_LARGE);
				}
				return delegate.read(b, off, Math.min(len, delegate.available() - 100));
			}

		};

		assertThatThrownBy(() -> parse(failing, 1000)).isInstanceOf(WebApplicationException.class);
		assertThat(countTempFiles()).as("Die temporäre Datei bleibt nicht im Temp-Verzeichnis liegen").isZero();
	}

	@Test
	@DisplayName("Metadaten mit dem Wert null werden mit 400 abgelehnt, ohne eine temporäre Datei anzulegen")
	void parse_nullMetadata_throwsBadRequest() throws IOException {
		final ByteArrayInputStream is = new ByteArrayInputStream(new byte[] { 0, 0, 0, 4, 'n', 'u', 'l', 'l', 1, 2, 3 });
		assertThatThrownBy(() -> parse(is, 100))
				.isInstanceOfSatisfying(ApiOperationException.class, e -> assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST));
		assertThat(countTempFiles()).isZero();
	}

}
