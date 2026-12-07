package de.svws_nrw.service.schueler.sprachenfolge;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;
import org.openapitools.jackson.nullable.JsonNullableModule;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Validierung von {@link SchuelerSprachenfolgePatchRequest}.
 */
@DisplayName("Die Klasse SchuelerSprachenfolgePatchRequest")
class SchuelerSprachenfolgePatchRequestTest {

	private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JsonNullableModule());

	@Test
	@DisplayName("akzeptiert einen leeren Patch ohne gesetzte Felder")
	void leererPatch() {
		final var request = new SchuelerSprachenfolgePatchRequest();

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("akzeptiert null bei Reihenfolge, Jahrgängen, Abschnitten und Referenzniveau")
	void nullBeiOptionalenFeldern() {
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.reihenfolge = JsonNullable.of(null);
		request.belegungVonJahrgang = JsonNullable.of(null);
		request.belegungVonAbschnitt = JsonNullable.of(null);
		request.belegungBisJahrgang = JsonNullable.of(null);
		request.belegungBisAbschnitt = JsonNullable.of(null);
		request.referenzniveau = JsonNullable.of(null);

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("lehnt null bei den Wahrheitswerten mit 400 ab und nennt alle betroffenen Felder")
	void nullBeiWahrheitswerten() {
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.istNachweis = JsonNullable.of(null);
		request.hatKleinesLatinum = JsonNullable.of(null);
		request.hatLatinum = JsonNullable.of(null);
		request.hatGraecum = JsonNullable.of(null);
		request.hatHebraicum = JsonNullable.of(null);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("istNachweis")
				.hasMessageContaining("hatKleinesLatinum")
				.hasMessageContaining("hatLatinum")
				.hasMessageContaining("hatGraecum")
				.hasMessageContaining("hatHebraicum");
	}

	@Test
	@DisplayName("lehnt eine Reihenfolge außerhalb von 0 bis 8 mit 400 ab")
	void ungueltigeReihenfolge() {
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.reihenfolge = JsonNullable.of(9);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("reihenfolge");
	}

	@Test
	@DisplayName("lehnt ein unbekanntes Attribut bei der Deserialisierung ab, auch die nicht patchbare Sprache")
	void deserialize_unbekanntesAttribut() {
		assertThatThrownBy(() -> MAPPER.readValue("{\"hatLatinum\":true,\"sprache\":\"F\"}", SchuelerSprachenfolgePatchRequest.class))
				.isInstanceOf(UnrecognizedPropertyException.class)
				.hasMessageContaining("sprache");
	}

}
