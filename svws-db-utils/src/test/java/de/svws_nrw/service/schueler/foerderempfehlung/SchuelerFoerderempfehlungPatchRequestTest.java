package de.svws_nrw.service.schueler.foerderempfehlung;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Validierung von {@link SchuelerFoerderempfehlungPatchRequest}.
 */
@DisplayName("Die Klasse SchuelerFoerderempfehlungPatchRequest")
class SchuelerFoerderempfehlungPatchRequestTest {

	@Test
	@DisplayName("akzeptiert einen leeren Patch ohne gesetzte Felder")
	void leererPatch() {
		assertThatCode(() -> BeanValidator.validate(new SchuelerFoerderempfehlungPatchRequest())).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("akzeptiert null bei Lehrer, Freitexten und Datumsangaben")
	void nullBeiOptionalenFeldern() {
		final var request = new SchuelerFoerderempfehlungPatchRequest();
		request.idLehrer = JsonNullable.of(null);
		request.diagnoseKompetenzenMethodisch = JsonNullable.of(null);
		request.verantwortlichkeitEltern = JsonNullable.of(null);
		request.datumUmsetzungVon = JsonNullable.of(null);
		request.datumUeberpruefung = JsonNullable.of(null);

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("lehnt null bei Fächern, Eingabe fertig und Abgeschlossen mit 400 ab")
	void nullBeiPflichtfeldern() {
		final var request = new SchuelerFoerderempfehlungPatchRequest();
		request.faecher = JsonNullable.of(null);
		request.eingabeFertig = JsonNullable.of(null);
		request.abgeschlossen = JsonNullable.of(null);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("faecher")
				.hasMessageContaining("eingabeFertig")
				.hasMessageContaining("abgeschlossen");
	}

	@Test
	@DisplayName("lehnt ungültige Datumsangaben mit 400 ab")
	void datumUngueltig() {
		final var request = new SchuelerFoerderempfehlungPatchRequest();
		request.datumUmsetzungBis = JsonNullable.of("31.01.2027");
		request.datumUeberpruefung = JsonNullable.of("2027-02-30");

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("datumUmsetzungBis")
				.hasMessageContaining("datumUeberpruefung");
	}

	@Test
	@DisplayName("lehnt leere oder zu lange Fächer mit 400 ab")
	void faecherUngueltig() {
		final var leer = new SchuelerFoerderempfehlungPatchRequest();
		leer.faecher = JsonNullable.of("");
		final var zuLang = new SchuelerFoerderempfehlungPatchRequest();
		zuLang.faecher = JsonNullable.of("D".repeat(256));

		assertThatThrownBy(() -> BeanValidator.validate(leer))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("faecher");
		assertThatThrownBy(() -> BeanValidator.validate(zuLang))
				.isInstanceOf(ApiOperationException.class)
				.hasMessageContaining("faecher");
	}

	@Test
	@DisplayName("lehnt führende oder nachgestellte Leerzeichen bei Freitexten mit 400 ab")
	void leerzeichenAmRand() {
		final var request = new SchuelerFoerderempfehlungPatchRequest();
		request.massnahmeLernArbeitsverhalten = JsonNullable.of(" Text");
		request.verantwortlichkeitEltern = JsonNullable.of("Text ");

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("massnahmeLernArbeitsverhalten")
				.hasMessageContaining("verantwortlichkeitEltern");
	}

}
