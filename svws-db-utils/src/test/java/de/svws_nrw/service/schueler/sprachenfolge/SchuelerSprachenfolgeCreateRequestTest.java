package de.svws_nrw.service.schueler.sprachenfolge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidNullException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Validierung von {@link SchuelerSprachenfolgeCreateRequest}.
 */
@DisplayName("Die Klasse SchuelerSprachenfolgeCreateRequest")
class SchuelerSprachenfolgeCreateRequestTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private static SchuelerSprachenfolgeCreateRequest createRequest(final String sprache) {
		final var request = new SchuelerSprachenfolgeCreateRequest();
		request.sprache = sprache;
		return request;
	}

	@Test
	@DisplayName("akzeptiert einen Request, der nur die Sprache enthält")
	void nurSprache() {
		final var request = createRequest("E");

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { " ", "ABC" })
	@DisplayName("lehnt eine fehlende, leere oder zu lange Sprache mit 400 ab")
	void ungueltigeSprache(final String sprache) {
		final var request = createRequest(sprache);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("sprache");
	}

	@ParameterizedTest
	@ValueSource(ints = { -1, 9 })
	@DisplayName("lehnt eine Reihenfolge außerhalb von 0 bis 8 mit 400 ab")
	void ungueltigeReihenfolge(final int reihenfolge) {
		final var request = createRequest("E");
		request.reihenfolge = reihenfolge;

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("reihenfolge");
	}

	@Test
	@DisplayName("lässt nicht übergebene Wahrheitswerte bei der Deserialisierung leer")
	void deserialize_ohneWahrheitswerte() throws Exception {
		final var request = MAPPER.readValue("{\"sprache\":\"E\"}", SchuelerSprachenfolgeCreateRequest.class);

		assertThat(request)
				.returns("E", r -> r.sprache)
				.returns(null, r -> r.hatLatinum);
	}

	@ParameterizedTest
	@ValueSource(strings = { "istNachweis", "hatKleinesLatinum", "hatLatinum", "hatGraecum", "hatHebraicum" })
	@DisplayName("lehnt ein explizites null bei den Wahrheitswerten bei der Deserialisierung ab")
	void deserialize_nullBeiWahrheitswert(final String attribut) {
		final var json = "{\"sprache\":\"E\",\"%s\":null}".formatted(attribut);

		assertThatThrownBy(() -> MAPPER.readValue(json, SchuelerSprachenfolgeCreateRequest.class))
				.isInstanceOf(InvalidNullException.class)
				.hasMessageContaining(attribut);
	}

	@Test
	@DisplayName("lehnt ein unbekanntes Attribut bei der Deserialisierung ab")
	void deserialize_unbekanntesAttribut() {
		assertThatThrownBy(() -> MAPPER.readValue("{\"sprache\":\"E\",\"id\":1}", SchuelerSprachenfolgeCreateRequest.class))
				.isInstanceOf(UnrecognizedPropertyException.class)
				.hasMessageContaining("id");
	}

}
