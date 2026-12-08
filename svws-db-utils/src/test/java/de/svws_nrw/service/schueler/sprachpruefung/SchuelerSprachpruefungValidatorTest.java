package de.svws_nrw.service.schueler.sprachpruefung;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.types.fach.Sprachpruefungniveau;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuelerSprachpruefungValidator}.
 */
@DisplayName("Der SchuelerSprachpruefungValidator")
class SchuelerSprachpruefungValidatorTest {

	private static final int SCHULJAHR = 2024;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	private static void assertBadRequest(final Runnable aufruf, final String meldung) {
		assertThatThrownBy(aufruf::run)
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining(meldung);
	}

	@Test
	@DisplayName("validateAnspruchsniveau | akzeptiert null und eine bekannte ID")
	void validateAnspruchsniveau_gueltig() {
		final int idMsa = Sprachpruefungniveau.MSA.daten.id;

		assertThatCode(() -> SchuelerSprachpruefungValidator.validateAnspruchsniveau(null)).doesNotThrowAnyException();
		assertThatCode(() -> SchuelerSprachpruefungValidator.validateAnspruchsniveau(idMsa)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("validateAnspruchsniveau | lehnt eine unbekannte ID mit 400 ab")
	void validateAnspruchsniveau_unbekannt() {
		assertBadRequest(() -> SchuelerSprachpruefungValidator.validateAnspruchsniveau(99), "99");
	}

	@ParameterizedTest
	@ValueSource(ints = { 1, 6 })
	@DisplayName("validateNote | akzeptiert die Noten 1 bis 6")
	void validateNote_gueltig(final int note) {
		assertThatCode(() -> SchuelerSprachpruefungValidator.validateNote(note, SCHULJAHR)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("validateNote | akzeptiert null")
	void validateNote_null() {
		assertThatCode(() -> SchuelerSprachpruefungValidator.validateNote(null, SCHULJAHR)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("validateNote | lehnt eine Note ohne Entsprechung in der Sekundarstufe I mit 400 ab")
	void validateNote_ungueltig() {
		assertBadRequest(() -> SchuelerSprachpruefungValidator.validateNote(7, SCHULJAHR), "7");
	}

}
