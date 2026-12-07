package de.svws_nrw.controller.schueler.abitur;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import de.svws_nrw.api.common.SvwsObjectMapperResolver;
import de.svws_nrw.core.data.schueler.SchuelerAbitur;
import de.svws_nrw.core.data.schueler.SchuelerAbiturFach;
import de.svws_nrw.core.data.schueler.SchuelerAbiturFachHalbjahr;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturFachPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPatchRequest;
import de.svws_nrw.service.schueler.abitur.SchuelerAbiturPutRequest;
import de.svws_nrw.validation.BeanValidator;

/**
 * Belegt mit dem ObjectMapper der API, dass sich ein Export der Abiturdaten unverändert wieder importieren lässt und dass
 * unbekannte Attribute und unzulässige Werte abgelehnt werden.
 */
@DisplayName("SchuelerAbitur-Requests | JSON")
class SchuelerAbiturRequestJsonTest {

	private final ObjectMapper mapper = new SvwsObjectMapperResolver().getContext(Object.class);

	private static SchuelerAbitur createExport() {
		final var halbjahr = new SchuelerAbiturFachHalbjahr();
		halbjahr.halbjahr = "Q1.1";
		halbjahr.belegungsart = "S";
		halbjahr.notenpunkte = "05";
		halbjahr.markierung = "+";
		final var fach = new SchuelerAbiturFach();
		fach.idFach = 17L;
		fach.kursart = "LK";
		fach.halbjahre.add(halbjahr);
		final var result = new SchuelerAbitur();
		result.idSchueler = 1L;
		result.idSchuljahresabschnitt = 20L;
		result.block1Zulassung = "-";
		result.note = "1,0";
		result.faecher.add(fach);
		return result;
	}

	private SchuelerAbiturPutRequest toPutRequest(final SchuelerAbitur export) throws JsonProcessingException {
		return mapper.readValue(mapper.writeValueAsString(export), SchuelerAbiturPutRequest.class);
	}

	@Test
	@DisplayName("Put | Ein Export kann mit allen Attributen wieder importiert werden")
	void put_liestExport() throws JsonProcessingException {
		final var export = createExport();

		final var request = toPutRequest(export);

		assertThatCode(() -> BeanValidator.validate(request)).doesNotThrowAnyException();
		assertThat(mapper.readTree(mapper.writeValueAsString(request))).isEqualTo(mapper.readTree(mapper.writeValueAsString(export)));
	}

	@Test
	@DisplayName("Put | Unbekannte Attribute führen zu einem Fehler")
	void put_unbekanntesAttribut() {
		assertThatThrownBy(() -> mapper.readValue("{\"unbekannt\":1}", SchuelerAbiturPutRequest.class))
				.isInstanceOf(UnrecognizedPropertyException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = { "0,9", "4,1", "5", "2.1", "2,", "" })
	@DisplayName("Put | Unzulässige Abiturnoten werden abgelehnt")
	void put_unzulaessigeNote(final String note) throws JsonProcessingException {
		final var export = createExport();
		export.note = note;
		final var request = toPutRequest(export);

		assertThatThrownBy(() -> BeanValidator.validate(request)).isInstanceOf(ApiOperationException.class).hasMessageContaining("note");
	}

	@Test
	@DisplayName("Put | Unzulässige Werte in Fächern und Halbjahren werden abgelehnt")
	void put_unzulaessigeWerteInFaechern() throws JsonProcessingException {
		final var export = createExport();
		export.faecher.getFirst().kursart = "XY";
		export.faecher.getFirst().halbjahre.getFirst().notenpunkte = "16";
		final var request = toPutRequest(export);

		assertThatThrownBy(() -> BeanValidator.validate(request)).isInstanceOf(ApiOperationException.class)
				.hasMessageContainingAll("kursart", "notenpunkte");
	}

	@ParameterizedTest
	@ValueSource(strings = { "{\"kursart\":null}", "{\"kursart\":\"XY\"}", "{\"halbjahre\":null}", "{\"abiturFach\":0}",
			"{\"halbjahre\":[{\"halbjahr\":\"Q3.1\",\"belegungsart\":\"S\"}]}" })
	@DisplayName("Patch | Unzulässige Werte zu einem Fach werden abgelehnt")
	void patchFach_unzulaessigeWerte(final String json) throws JsonProcessingException {
		final var request = mapper.readValue(json, SchuelerAbiturFachPatchRequest.class);

		assertThatThrownBy(() -> BeanValidator.validate(request)).isInstanceOf(ApiOperationException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = { "idSchueler", "faecher", "unbekannt" })
	@DisplayName("Patch | Unbekannte oder nicht patchbare Attribute führen zu einem Fehler")
	void patch_unbekanntesAttribut(final String attribut) {
		assertThatThrownBy(() -> mapper.readValue("{\"%s\":1}".formatted(attribut), SchuelerAbiturPatchRequest.class))
				.isInstanceOf(UnrecognizedPropertyException.class);
	}

}
