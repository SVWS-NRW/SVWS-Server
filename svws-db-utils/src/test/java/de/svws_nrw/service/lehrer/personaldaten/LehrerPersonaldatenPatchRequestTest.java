package de.svws_nrw.service.lehrer.personaldaten;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.openapitools.jackson.nullable.JsonNullableModule;

import com.fasterxml.jackson.databind.ObjectMapper;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.validation.BeanValidator;

/**
 * Diese Klasse testet die Validierung von Zugang und Abgang in der Klasse {@link LehrerPersonaldatenPatchRequest}.
 */
@DisplayName("Tests für LehrerPersonaldatenPatchRequest")
class LehrerPersonaldatenPatchRequestTest {

	private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JsonNullableModule());

	private static LehrerPersonaldatenPatchRequest request(final String attribut, final String wert) throws Exception {
		final var json = MAPPER.createObjectNode().put(attribut, wert).toString();
		return MAPPER.readValue(json, LehrerPersonaldatenPatchRequest.class);
	}

	@ParameterizedTest
	@ValueSource(strings = { "zugangsdatum", "zugangsgrund", "abgangsdatum", "abgangsgrund" })
	@DisplayName("Zugang und Abgang können mit null geleert werden")
	void nullIstErlaubt(final String attribut) throws Exception {
		final var request = request(attribut, null);

		assertThatNoException().isThrownBy(() -> BeanValidator.validate(request));
	}

	@ParameterizedTest
	@ValueSource(strings = { "zugangsdatum", "zugangsgrund", "abgangsdatum", "abgangsgrund" })
	@DisplayName("Ein leerer Text oder Leerraum wird weiterhin abgelehnt")
	void leererTextWirdAbgelehnt(final String attribut) throws Exception {
		for (final var wert : new String[] { "", " " }) {
			final var request = request(attribut, wert);

			assertThatThrownBy(() -> BeanValidator.validate(request)).isInstanceOf(ApiOperationException.class).hasMessageContaining(attribut);
		}
	}

	@ParameterizedTest
	@CsvSource({ "zugangsdatum, 01.08.2020", "abgangsdatum, 2020-02-30" })
	@DisplayName("Ein ungültiges Datum wird abgelehnt")
	void ungueltigesDatumWirdAbgelehnt(final String attribut, final String wert) throws Exception {
		final var request = request(attribut, wert);

		assertThatThrownBy(() -> BeanValidator.validate(request)).isInstanceOf(ApiOperationException.class).hasMessageContaining(attribut);
	}

}
