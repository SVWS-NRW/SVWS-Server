package de.svws_nrw.service.schueler.sprachpruefung;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openapitools.jackson.nullable.JsonNullable;
import org.openapitools.jackson.nullable.JsonNullableModule;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Validierung von {@link SchuelerSprachpruefungPatchRequest}.
 */
@DisplayName("Die Klasse SchuelerSprachpruefungPatchRequest")
class SchuelerSprachpruefungPatchRequestTest {

	private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JsonNullableModule());

	@Test
	@DisplayName("akzeptiert einen leeren Patch ohne gesetzte Felder")
	void leererPatch() {
		final var request = new SchuelerSprachpruefungPatchRequest();

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("akzeptiert null bei Jahrgang, Anspruchsniveau, Datum, Referenzniveau, Note und Zeugnisbezeichnung")
	void nullBeiOptionalenFeldern() {
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.jahrgang = JsonNullable.of(null);
		request.anspruchsniveauId = JsonNullable.of(null);
		request.pruefungsdatum = JsonNullable.of(null);
		request.referenzniveau = JsonNullable.of(null);
		request.note = JsonNullable.of(null);
		request.zeugnisbezeichnung = JsonNullable.of(null);

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("lehnt null bei den Wahrheitswerten mit 400 ab und nennt alle betroffenen Felder")
	void nullBeiWahrheitswerten() {
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.istHSUPruefung = JsonNullable.of(null);
		request.istFeststellungspruefung = JsonNullable.of(null);
		request.kannErstePflichtfremdspracheErsetzen = JsonNullable.of(null);
		request.kannZweitePflichtfremdspracheErsetzen = JsonNullable.of(null);
		request.kannWahlpflichtfremdspracheErsetzen = JsonNullable.of(null);
		request.kannBelegungAlsFortgefuehrteSpracheErlauben = JsonNullable.of(null);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("istHSUPruefung")
				.hasMessageContaining("istFeststellungspruefung")
				.hasMessageContaining("kannErstePflichtfremdspracheErsetzen")
				.hasMessageContaining("kannZweitePflichtfremdspracheErsetzen")
				.hasMessageContaining("kannWahlpflichtfremdspracheErsetzen")
				.hasMessageContaining("kannBelegungAlsFortgefuehrteSpracheErlauben");
	}

	@Test
	@DisplayName("lehnt eine Note außerhalb von 1 bis 6 mit 400 ab")
	void ungueltigeNote() {
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.note = JsonNullable.of(7);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("note");
	}

	@ParameterizedTest
	@ValueSource(strings = { "2025-13-45", "", "  " })
	@DisplayName("lehnt ein ungültiges oder leeres Prüfungsdatum mit 400 ab")
	void ungueltigesPruefungsdatum(final String pruefungsdatum) {
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.pruefungsdatum = JsonNullable.of(pruefungsdatum);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("pruefungsdatum");
	}

	@Test
	@DisplayName("lehnt ein unbekanntes Attribut bei der Deserialisierung ab, auch die nicht patchbare Sprache")
	void deserialize_unbekanntesAttribut() {
		assertThatThrownBy(() -> MAPPER.readValue("{\"note\":2,\"sprache\":\"F\"}", SchuelerSprachpruefungPatchRequest.class))
				.isInstanceOf(UnrecognizedPropertyException.class)
				.hasMessageContaining("sprache");
	}

}
