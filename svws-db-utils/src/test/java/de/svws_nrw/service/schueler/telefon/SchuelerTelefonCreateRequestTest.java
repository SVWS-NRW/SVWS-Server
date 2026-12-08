package de.svws_nrw.service.schueler.telefon;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Validierung von {@link SchuelerTelefonCreateRequest}.
 */
@DisplayName("Die Klasse SchuelerTelefonCreateRequest")
class SchuelerTelefonCreateRequestTest {

	private static SchuelerTelefonCreateRequest createRequest(final String telefonnummer) {
		final var request = new SchuelerTelefonCreateRequest();
		request.telefonnummer = telefonnummer;
		request.sortierung = 1;
		request.istGesperrt = false;
		return request;
	}

	@Test
	@DisplayName("akzeptiert einen Request ohne Telefonart und Bemerkung")
	void ohneOptionaleFelder() {
		final var request = createRequest("0211-12345");

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("akzeptiert einen vollständigen Request mit maximalen Längen")
	void vollstaendig() {
		final var request = createRequest("1".repeat(20));
		request.idTelefonArt = 3L;
		request.bemerkung = "B".repeat(50);
		request.istGesperrt = true;

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "  " })
	@DisplayName("lehnt eine fehlende oder leere Telefonnummer mit 400 ab")
	void telefonnummerFehlt(final String telefonnummer) {
		final var request = createRequest(telefonnummer);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("telefonnummer");
	}

	@Test
	@DisplayName("lehnt fehlende Sortierung und fehlenden Sperrvermerk mit 400 ab")
	void sortierungUndSperrvermerkFehlen() {
		final var request = createRequest("0211-12345");
		request.sortierung = null;
		request.istGesperrt = null;

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("sortierung")
				.hasMessageContaining("istGesperrt");
	}

	@Test
	@DisplayName("lehnt eine zu lange Telefonnummer mit 400 ab")
	void telefonnummerZuLang() {
		final var request = createRequest("1".repeat(21));

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("telefonnummer");
	}

	@Test
	@DisplayName("lehnt eine zu lange Bemerkung mit 400 ab")
	void bemerkungZuLang() {
		final var request = createRequest("0211-12345");
		request.bemerkung = "B".repeat(51);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("bemerkung");
	}

}
