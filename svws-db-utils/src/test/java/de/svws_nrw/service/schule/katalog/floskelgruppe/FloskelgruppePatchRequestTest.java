package de.svws_nrw.service.schule.katalog.floskelgruppe;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;
import org.openapitools.jackson.nullable.JsonNullableModule;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Tests für die Deserialisierung von {@link FloskelgruppePatchRequest}.
 */
@DisplayName("Die Klasse FloskelgruppePatchRequest")
class FloskelgruppePatchRequestTest {

	private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JsonNullableModule());

	@Test
	@DisplayName("ignoriert die Attribute id und referenziertInAnderenTabellen des Core-DTOs")
	void deserialize_unknownProperties_ignoresThem() throws JsonProcessingException {
		final var json = """
				{"id": 1, "kuerzel": "ALLG", "referenziertInAnderenTabellen": true}
				""";

		final var request = MAPPER.readValue(json, FloskelgruppePatchRequest.class);

		assertThat(request.kuerzel).isEqualTo(JsonNullable.of("ALLG"));
	}

	@Test
	@DisplayName("lässt nicht gesendete Attribute undefiniert")
	void deserialize_missingProperties_staysUndefined() throws JsonProcessingException {
		final var json = """
				{"kuerzel": "ALLG"}
				""";

		final var request = MAPPER.readValue(json, FloskelgruppePatchRequest.class);

		assertThat(request.bezeichnung).isEqualTo(JsonNullable.undefined());
	}

}
