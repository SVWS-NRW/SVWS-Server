package de.svws_nrw.service.schueler.telefon;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Validierung von {@link SchuelerTelefonPatchRequest}.
 */
@DisplayName("Die Klasse SchuelerTelefonPatchRequest")
class SchuelerTelefonPatchRequestTest {

	@Test
	@DisplayName("akzeptiert einen leeren Patch ohne gesetzte Felder")
	void leererPatch() {
		final var request = new SchuelerTelefonPatchRequest();

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("akzeptiert null bei der Bemerkung")
	void nullBeiBemerkung() {
		final var request = new SchuelerTelefonPatchRequest();
		request.bemerkung = JsonNullable.of(null);

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("lehnt null bei Telefonart, Sortierung und Sperrvermerk mit 400 ab")
	void nullBeiPflichtfeldern() {
		final var request = new SchuelerTelefonPatchRequest();
		request.idTelefonArt = JsonNullable.of(null);
		request.sortierung = JsonNullable.of(null);
		request.istGesperrt = JsonNullable.of(null);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("idTelefonArt")
				.hasMessageContaining("sortierung")
				.hasMessageContaining("istGesperrt");
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "  " })
	@DisplayName("lehnt eine fehlende oder leere Telefonnummer mit 400 ab")
	void telefonnummerLeer(final String telefonnummer) {
		final var request = new SchuelerTelefonPatchRequest();
		request.telefonnummer = JsonNullable.of(telefonnummer);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("telefonnummer");
	}

	@Test
	@DisplayName("lehnt zu lange Telefonnummer und Bemerkung mit 400 ab")
	void zuLang() {
		final var request = new SchuelerTelefonPatchRequest();
		request.telefonnummer = JsonNullable.of("1".repeat(21));
		request.bemerkung = JsonNullable.of("B".repeat(51));

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("telefonnummer")
				.hasMessageContaining("bemerkung");
	}

}
