package de.svws_nrw.service.schueler.sprachpruefung;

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
 * Tests für die Validierung von {@link SchuelerSprachpruefungCreateRequest}.
 */
@DisplayName("Die Klasse SchuelerSprachpruefungCreateRequest")
class SchuelerSprachpruefungCreateRequestTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private static SchuelerSprachpruefungCreateRequest createRequest(final String sprache) {
		final var request = new SchuelerSprachpruefungCreateRequest();
		request.sprache = sprache;
		return request;
	}

	@Test
	@DisplayName("akzeptiert einen Request, der nur die Sprache enthält")
	void nurSprache() {
		final var request = createRequest("IM");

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
	@ValueSource(ints = { 0, 7 })
	@DisplayName("lehnt eine Note außerhalb von 1 bis 6 mit 400 ab")
	void ungueltigeNote(final int note) {
		final var request = createRequest("IM");
		request.note = note;

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("note");
	}

	@ParameterizedTest
	@ValueSource(strings = { "15.06.2025", "", "  " })
	@DisplayName("lehnt ein ungültiges oder leeres Prüfungsdatum mit 400 ab")
	void ungueltigesPruefungsdatum(final String pruefungsdatum) {
		final var request = createRequest("IM");
		request.pruefungsdatum = pruefungsdatum;

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("pruefungsdatum");
	}

	@Test
	@DisplayName("lehnt eine zu lange Zeugnisbezeichnung mit 400 ab")
	void zuLangeZeugnisbezeichnung() {
		final var request = createRequest("IM");
		request.zeugnisbezeichnung = "x".repeat(SchuelerSprachpruefungValidator.MAX_LAENGE_ZEUGNISBEZEICHNUNG + 1);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("zeugnisbezeichnung");
	}

	@Test
	@DisplayName("lässt nicht übergebene Wahrheitswerte bei der Deserialisierung leer")
	void deserialize_ohneWahrheitswerte() throws Exception {
		final var request = MAPPER.readValue("{\"sprache\":\"IM\"}", SchuelerSprachpruefungCreateRequest.class);

		assertThat(request)
				.returns("IM", r -> r.sprache)
				.returns(null, r -> r.istHSUPruefung);
	}

	@ParameterizedTest
	@ValueSource(strings = { "istHSUPruefung", "istFeststellungspruefung", "kannErstePflichtfremdspracheErsetzen",
			"kannZweitePflichtfremdspracheErsetzen", "kannWahlpflichtfremdspracheErsetzen", "kannBelegungAlsFortgefuehrteSpracheErlauben" })
	@DisplayName("lehnt ein explizites null bei den Wahrheitswerten bei der Deserialisierung ab")
	void deserialize_nullBeiWahrheitswert(final String attribut) {
		final var json = "{\"sprache\":\"IM\",\"%s\":null}".formatted(attribut);

		assertThatThrownBy(() -> MAPPER.readValue(json, SchuelerSprachpruefungCreateRequest.class))
				.isInstanceOf(InvalidNullException.class)
				.hasMessageContaining(attribut);
	}

	@Test
	@DisplayName("lehnt ein unbekanntes Attribut bei der Deserialisierung ab")
	void deserialize_unbekanntesAttribut() {
		assertThatThrownBy(() -> MAPPER.readValue("{\"sprache\":\"IM\",\"id\":1}", SchuelerSprachpruefungCreateRequest.class))
				.isInstanceOf(UnrecognizedPropertyException.class)
				.hasMessageContaining("id");
	}

}
