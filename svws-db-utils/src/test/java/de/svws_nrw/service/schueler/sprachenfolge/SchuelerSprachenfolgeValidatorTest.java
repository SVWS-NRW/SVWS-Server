package de.svws_nrw.service.schueler.sprachenfolge;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.asd.data.schueler.Sprachbelegung;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuelerSprachenfolgeValidator}.
 */
@DisplayName("Der SchuelerSprachenfolgeValidator")
class SchuelerSprachenfolgeValidatorTest {

	private static final int SCHULJAHR = 2024;
	private static final int ANZAHL_ABSCHNITTE = 2;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	private static Sprachbelegung createBelegung(final String vonJahrgang, final Integer vonAbschnitt, final String bisJahrgang, final Integer bisAbschnitt) {
		final var daten = new Sprachbelegung();
		daten.belegungVonJahrgang = vonJahrgang;
		daten.belegungVonAbschnitt = vonAbschnitt;
		daten.belegungBisJahrgang = bisJahrgang;
		daten.belegungBisAbschnitt = bisAbschnitt;
		return daten;
	}

	@ParameterizedTest
	@ValueSource(strings = { "E", "e", "F", "L" })
	@DisplayName("validateSprache | akzeptiert zulässige Fremdsprachen ohne Beachtung der Groß- und Kleinschreibung")
	void validateSprache_zulaessig(final String sprache) {
		assertThatCode(() -> SchuelerSprachenfolgeValidator.validateSprache(sprache, SCHULJAHR)).doesNotThrowAnyException();
	}

	@ParameterizedTest
	@ValueSource(strings = { "D", "XY" })
	@DisplayName("validateSprache | lehnt Kürzel ab, die keine zulässige Fremdsprache bezeichnen")
	void validateSprache_unzulaessig(final String sprache) {
		assertThatThrownBy(() -> SchuelerSprachenfolgeValidator.validateSprache(sprache, SCHULJAHR))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining(sprache);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "05", "85", "86" })
	@DisplayName("validateJahrgang | akzeptiert null und den ASD-Schlüssel eines Jahrgangs des Schuljahres, auch bei der Berufspraxisstufe")
	void validateJahrgang_gueltig(final String schluessel) {
		assertThatCode(() -> SchuelerSprachenfolgeValidator.validateJahrgang(schluessel, SCHULJAHR)).doesNotThrowAnyException();
	}

	@ParameterizedTest
	@ValueSource(strings = { "XX", "BV", "BT" })
	@DisplayName("validateJahrgang | lehnt einen unbekannten ASD-Schlüssel mit 400 ab, auch das Kürzel statt des Schlüssels")
	void validateJahrgang_ungueltig(final String schluessel) {
		assertThatThrownBy(() -> SchuelerSprachenfolgeValidator.validateJahrgang(schluessel, SCHULJAHR))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining(schluessel);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = "B1")
	@DisplayName("validateReferenzniveau | akzeptiert null und ein Referenzniveau des Schuljahres")
	void validateReferenzniveau_gueltig(final String schluessel) {
		assertThatCode(() -> SchuelerSprachenfolgeValidator.validateReferenzniveau(schluessel, SCHULJAHR)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("validateReferenzniveau | lehnt einen unbekannten Schlüssel mit 400 ab")
	void validateReferenzniveau_ungueltig() {
		assertThatThrownBy(() -> SchuelerSprachenfolgeValidator.validateReferenzniveau("Z9", SCHULJAHR))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("Z9");
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(ints = { 1, 2 })
	@DisplayName("validateAbschnitt | akzeptiert null und die Abschnitte von 1 bis zur Anzahl der Abschnitte")
	void validateAbschnitt_gueltig(final Integer abschnitt) {
		assertThatCode(() -> SchuelerSprachenfolgeValidator.validateAbschnitt(abschnitt, ANZAHL_ABSCHNITTE, "belegungVonAbschnitt"))
				.doesNotThrowAnyException();
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, 3 })
	@DisplayName("validateAbschnitt | lehnt Abschnitte außerhalb des Bereichs mit 400 ab")
	void validateAbschnitt_ungueltig(final int abschnitt) {
		assertThatThrownBy(() -> SchuelerSprachenfolgeValidator.validateAbschnitt(abschnitt, ANZAHL_ABSCHNITTE, "belegungBisAbschnitt"))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("belegungBisAbschnitt");
	}

	@Test
	@DisplayName("validateBelegungszeitraum | lehnt Beginn im zweiten und Ende im ersten Abschnitt desselben Jahrgangs ab")
	void validateBelegungszeitraum_ungueltig() {
		final var daten = createBelegung("07", 2, "07", 1);

		assertThatThrownBy(() -> SchuelerSprachenfolgeValidator.validateBelegungszeitraum(daten))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

	@ParameterizedTest
	@CsvSource({ "07, 1, 07, 2", "07, 2, 08, 1", "07, 2, 07, ", ", 2, 07, 1" })
	@DisplayName("validateBelegungszeitraum | akzeptiert gültige und unvollständige Zeiträume")
	void validateBelegungszeitraum_gueltig(final String vonJahrgang, final Integer vonAbschnitt, final String bisJahrgang, final Integer bisAbschnitt) {
		final var daten = createBelegung(vonJahrgang, vonAbschnitt, bisJahrgang, bisAbschnitt);

		assertThatCode(() -> SchuelerSprachenfolgeValidator.validateBelegungszeitraum(daten)).doesNotThrowAnyException();
	}

}
