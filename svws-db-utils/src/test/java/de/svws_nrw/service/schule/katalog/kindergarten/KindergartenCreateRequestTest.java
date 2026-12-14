package de.svws_nrw.service.schule.katalog.kindergarten;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Tests für das Einlesen des {@link KindergartenCreateRequest} aus JSON.
 */
@DisplayName("Tests für den KindergartenCreateRequest")
class KindergartenCreateRequestTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	@DisplayName("read_withoutIstSichtbar_istSichtbarTrue")
	void read_withoutIstSichtbar_istSichtbarTrue() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"Kita Sonnenschein\", \"sortierung\": 1}", KindergartenCreateRequest.class);

		assertThat(request.istSichtbar).isTrue();
	}

	@Test
	@DisplayName("read_withIstSichtbarFalse_keepsFalse")
	void read_withIstSichtbarFalse_keepsFalse() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"Kita Sonnenschein\", \"sortierung\": 1, \"istSichtbar\": false}",
				KindergartenCreateRequest.class);

		assertThat(request.istSichtbar).isFalse();
	}

}
