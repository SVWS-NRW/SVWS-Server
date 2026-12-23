package de.svws_nrw.service.statistik;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.svws_nrw.base.compression.CompressionException;
import de.svws_nrw.base.compression.GZip;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("StatistikabgabePayload")
class StatistikabgabePayloadTest {

	@Nested
	@DisplayName("compress")
	class Compress {

		@Test
		@DisplayName("liefert nach dem Dekodieren und Entpacken exakt das ursprüngliche JSON in UTF-8")
		void compress_validData_isReversible() throws CompressionException {
			final var result = StatistikabgabePayload.compress(Map.of("name", "Schüler Größe"));

			final var json = new String(GZip.decodeBase64(result.base64GzipInhalt()), StandardCharsets.UTF_8);
			assertThat(json).isEqualTo("{\"name\":\"Schüler Größe\"}");
		}

		@Test
		@DisplayName("erzeugt auch bei großen Daten Base64 ohne Zeilenumbrüche")
		void compress_largeData_containsNoLineBreaks() {
			final var daten = IntStream.range(0, 1000)
					.boxed()
					.collect(Collectors.toMap(String::valueOf, i -> i * i));

			final var result = StatistikabgabePayload.compress(daten);

			assertThat(result.base64GzipInhalt())
					.hasSizeGreaterThan(76)
					.matches("[A-Za-z0-9+/]+={0,2}");
		}

		@Test
		@DisplayName("wirft Status 500, wenn die Daten nicht in JSON umgewandelt werden können")
		void compress_notSerializable_throwsInternalServerError() {
			final var nichtSerialisierbar = new Object();

			assertThatThrownBy(() -> StatistikabgabePayload.compress(nichtSerialisierbar))
					.isInstanceOfSatisfying(ApiOperationException.class,
							e -> assertThat(e.getStatus()).isEqualTo(Response.Status.INTERNAL_SERVER_ERROR))
					.hasCauseInstanceOf(CompressionException.class);
		}

	}

	@Test
	@DisplayName("wird mit dem Feldnamen base64_gzip_inhalt serialisiert")
	void serialize_validData_usesAgreedFieldName() throws JsonProcessingException {
		final var daten = new StatistikabgabePayload("H4sI");

		final var json = new ObjectMapper().writeValueAsString(daten);

		assertThat(json).isEqualTo("{\"base64_gzip_inhalt\":\"H4sI\"}");
	}

}
