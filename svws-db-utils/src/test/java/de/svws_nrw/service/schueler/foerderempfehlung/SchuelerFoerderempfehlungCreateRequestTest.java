package de.svws_nrw.service.schueler.foerderempfehlung;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.validation.BeanValidator;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Validierung von {@link SchuelerFoerderempfehlungCreateRequest}.
 */
@DisplayName("Die Klasse SchuelerFoerderempfehlungCreateRequest")
class SchuelerFoerderempfehlungCreateRequestTest {

	private static SchuelerFoerderempfehlungCreateRequest createGueltigenRequest() {
		final var request = new SchuelerFoerderempfehlungCreateRequest();
		request.idLernabschnitt = 7L;
		request.datumAngelegt = "2026-11-26";
		request.faecher = "D,M";
		return request;
	}

	@Test
	@DisplayName("akzeptiert einen Request mit allen Pflichtfeldern und ohne optionale Felder")
	void nurPflichtfelder() {
		assertThatCode(() -> BeanValidator.validate(createGueltigenRequest())).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("akzeptiert gültige Datumsangaben und Freitexte")
	void optionaleFelderGueltig() {
		final var request = createGueltigenRequest();
		request.idLehrer = 5L;
		request.datumUmsetzungVon = "2026-12-01";
		request.datumUmsetzungBis = "2027-01-31";
		request.datumUeberpruefung = "2027-02-15";
		request.datumNaechstesBeratungsgespraech = "2027-03-01";
		request.diagnoseKompetenzenMethodisch = "Text";
		request.verantwortlichkeitEltern = "Text";

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("lehnt fehlende Pflichtfelder mit 400 ab und nennt alle betroffenen Felder")
	void pflichtfelderFehlen() {
		final var request = new SchuelerFoerderempfehlungCreateRequest();

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("idLernabschnitt")
				.hasMessageContaining("datumAngelegt")
				.hasMessageContaining("faecher");
	}

	@Test
	@DisplayName("lehnt ungültige Datumsangaben mit 400 ab")
	void datumUngueltig() {
		final var request = createGueltigenRequest();
		request.datumAngelegt = "26.11.2026";
		request.datumUmsetzungVon = "2026-13-01";
		request.datumNaechstesBeratungsgespraech = "kein Datum";

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("datumAngelegt")
				.hasMessageContaining("datumUmsetzungVon")
				.hasMessageContaining("datumNaechstesBeratungsgespraech");
	}

	@Test
	@DisplayName("lehnt zu lange Fächer mit 400 ab")
	void faecherZuLang() {
		final var request = createGueltigenRequest();
		request.faecher = "D".repeat(256);

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("faecher");
	}

	@Test
	@DisplayName("lehnt führende oder nachgestellte Leerzeichen bei Fächern und Freitexten mit 400 ab")
	void leerzeichenAmRand() {
		final var request = createGueltigenRequest();
		request.faecher = " D,M";
		request.diagnoseKompetenzenInhaltlichProzessbezogen = "Text ";
		request.verantwortlichkeitSchueler = " Text";

		assertThatThrownBy(() -> BeanValidator.validate(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST)
				.hasMessageContaining("faecher")
				.hasMessageContaining("diagnoseKompetenzenInhaltlichProzessbezogen")
				.hasMessageContaining("verantwortlichkeitSchueler");
	}

}
