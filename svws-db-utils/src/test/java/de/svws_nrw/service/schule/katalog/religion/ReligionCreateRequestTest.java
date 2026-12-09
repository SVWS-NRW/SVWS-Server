package de.svws_nrw.service.schule.katalog.religion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Tests für das Einlesen des {@link ReligionCreateRequest} aus JSON.
 */
@DisplayName("Tests für den ReligionCreateRequest")
class ReligionCreateRequestTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	@DisplayName("Einlesen | Ohne Angabe von istSichtbar ist die Religion sichtbar")
	void read_withoutIstSichtbar_istSichtbarTrue() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"röm.-kath.\", \"idReligion\": 1000, \"sortierung\": 1}",
				ReligionCreateRequest.class);

		assertThat(request.istSichtbar).isTrue();
	}

	@Test
	@DisplayName("Einlesen | Ein angegebenes istSichtbar wird übernommen")
	void read_withIstSichtbarFalse_keepsFalse() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"röm.-kath.\", \"idReligion\": 1000, \"sortierung\": 1, \"istSichtbar\": false}",
				ReligionCreateRequest.class);

		assertThat(request.istSichtbar).isFalse();
	}

}
