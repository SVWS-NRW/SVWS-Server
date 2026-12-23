package de.svws_nrw.service.schule.katalog.stundentafel;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openapitools.jackson.nullable.JsonNullable;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prüft die Wertebereiche der Requests für die Fächer einer Stundentafel. Sie entsprechen denen der Leistungsdaten, damit
 * die Fächer ohne Verletzung der Grenzen in die Leistungsdaten übernommen werden können.
 */
@DisplayName("StundentafelFach-Requests: Wertebereiche")
class StundentafelFachRequestValidationTest {

	private static ValidatorFactory factory;

	private static Validator validator;

	@BeforeAll
	static void initValidator() {
		factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
	}

	@AfterAll
	static void closeValidator() {
		factory.close();
	}

	@ParameterizedTest(name = "Wochenstunden {0}, Gewichtung {1} gültig: {2}")
	@CsvSource({ "0, 0, true", "999, 9, true", "1000, 1, false", "4, 10, false", "-1, 1, false" })
	@DisplayName("CreateRequest: Wochenstunden 0 bis 999, Gewichtung 0 bis 9")
	void createRequest(final int wochenstunden, final int gewichtung, final boolean gueltig) {
		final var request = new StundentafelFachCreateRequest();
		request.idStundentafel = 1L;
		request.idFach = 2L;
		request.wochenstunden = wochenstunden;
		request.gewichtungAllgemeinbildend = gewichtung;

		assertThat(validator.validate(request).isEmpty()).isEqualTo(gueltig);
	}

	@ParameterizedTest(name = "Wochenstunden {0}, Gewichtung {1} gültig: {2}")
	@CsvSource({ "0, 0, true", "999, 9, true", "1000, 1, false", "4, 10, false", "-1, 1, false" })
	@DisplayName("PatchRequest: Wochenstunden 0 bis 999, Gewichtung 0 bis 9")
	void patchRequest(final int wochenstunden, final int gewichtung, final boolean gueltig) {
		final var request = new StundentafelFachPatchRequest();
		request.wochenstunden = JsonNullable.of(wochenstunden);
		request.gewichtungAllgemeinbildend = JsonNullable.of(gewichtung);

		assertThat(validator.validate(request).isEmpty()).isEqualTo(gueltig);
	}

}
