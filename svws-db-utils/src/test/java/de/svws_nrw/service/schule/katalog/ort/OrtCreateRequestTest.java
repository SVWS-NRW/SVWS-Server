package de.svws_nrw.service.schule.katalog.ort;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Tests für das Einlesen des {@link OrtCreateRequest} aus JSON.
 */
@DisplayName("Tests für den OrtCreateRequest")
class OrtCreateRequestTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	@DisplayName("Einlesen | Ohne Angabe von istSichtbar ist der Ort sichtbar")
	void read_withoutIstSichtbar_istSichtbarTrue() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"plz\": \"53840\", \"ortsname\": \"Troisdorf\"}", OrtCreateRequest.class);

		assertThat(request.istSichtbar).isTrue();
	}

	@Test
	@DisplayName("Einlesen | Ein angegebenes istSichtbar wird übernommen")
	void read_withIstSichtbarFalse_keepsFalse() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"plz\": \"53840\", \"ortsname\": \"Troisdorf\", \"istSichtbar\": false}",
				OrtCreateRequest.class);

		assertThat(request.istSichtbar).isFalse();
	}

}
