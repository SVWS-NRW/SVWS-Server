package de.svws_nrw.service.schule.katalog.haltestelle;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Tests für das Einlesen des {@link HaltestelleCreateRequest} aus JSON.
 */
@DisplayName("Tests für den HaltestelleCreateRequest")
class HaltestelleCreateRequestTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	@DisplayName("Einlesen | Ohne Angabe ist die Haltestelle sichtbar und die Sortierung bleibt null")
	void read_withoutSortierungAndIstSichtbar_istSichtbarTrue() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"Troisdorf\"}", HaltestelleCreateRequest.class);

		assertThat(request)
				.extracting(r -> r.sortierung, r -> r.istSichtbar)
				.containsExactly(null, true);
	}

	@Test
	@DisplayName("Einlesen | Angegebene Werte werden übernommen")
	void read_withSortierungAndIstSichtbar_keepsValues() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"Troisdorf\", \"sortierung\": 5, \"istSichtbar\": false}",
				HaltestelleCreateRequest.class);

		assertThat(request)
				.extracting(r -> r.sortierung, r -> r.istSichtbar)
				.containsExactly(5, false);
	}

}
