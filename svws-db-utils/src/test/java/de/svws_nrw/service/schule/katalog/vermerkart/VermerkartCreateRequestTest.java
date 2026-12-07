package de.svws_nrw.service.schule.katalog.vermerkart;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Tests für das Einlesen des {@link VermerkartCreateRequest} aus JSON.
 */
@DisplayName("Tests für den VermerkartCreateRequest")
class VermerkartCreateRequestTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	@DisplayName("Einlesen | Ohne Angabe ist die Vermerkart sichtbar und hat die Sortierung 32000")
	void read_withoutSortierungAndIstSichtbar_usesDefaults() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"Ganztagsbetreuung\"}", VermerkartCreateRequest.class);

		assertThat(request)
				.extracting(r -> r.sortierung, r -> r.istSichtbar)
				.containsExactly(32000, true);
	}

	@Test
	@DisplayName("Einlesen | Angegebene Werte werden übernommen")
	void read_withSortierungAndIstSichtbar_keepsValues() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"Ganztagsbetreuung\", \"sortierung\": 5, \"istSichtbar\": false}",
				VermerkartCreateRequest.class);

		assertThat(request)
				.extracting(r -> r.sortierung, r -> r.istSichtbar)
				.containsExactly(5, false);
	}

}
