package de.svws_nrw.service.schule.katalog.betriebsart;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Tests für das Einlesen des {@link BetriebsartCreateRequest} aus JSON.
 */
@DisplayName("Tests für den BetriebsartCreateRequest")
class BetriebsartCreateRequestTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	@DisplayName("Einlesen | Ohne Angabe von istSichtbar ist die Betriebsart sichtbar")
	void read_withoutIstSichtbar_istSichtbarTrue() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"Kammer\"}", BetriebsartCreateRequest.class);

		assertThat(request.istSichtbar).isTrue();
	}

	@Test
	@DisplayName("Einlesen | Ein angegebenes istSichtbar wird übernommen")
	void read_withIstSichtbarFalse_keepsFalse() throws JsonProcessingException {
		final var request = objectMapper.readValue("{\"bezeichnung\": \"Kammer\", \"istSichtbar\": false}",
				BetriebsartCreateRequest.class);

		assertThat(request.istSichtbar).isFalse();
	}

}
