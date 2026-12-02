package de.svws_nrw.controller.schueler.foerderempfehlung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import de.svws_nrw.api.common.SvwsObjectMapperResolver;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungCreateRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungPatchRequest;

/**
 * Belegt mit dem ObjectMapper der API, dass die Requests der Förderempfehlungen unbekannte und nicht erlaubte Attribute
 * ablehnen (der Server antwortet dann mit 400) und dass der PatchRequest ein nicht gesetztes Feld von einem expliziten
 * null unterscheidet.
 */
@DisplayName("SchuelerFoerderempfehlung-Requests | JSON")
class SchuelerFoerderempfehlungRequestJsonTest {

	private final ObjectMapper mapper = new SvwsObjectMapperResolver().getContext(Object.class);

	@ParameterizedTest(name = "Create lehnt das Attribut {0} ab")
	@ValueSource(strings = { "guid", "idKlasse", "datumLetzteAenderung", "unbekannt" })
	@DisplayName("Create | Unbekannte oder nicht erlaubte Attribute führen zu einem Fehler")
	void create_unbekanntesAttribut(final String attribut) {
		final var json = "{\"idLernabschnitt\":7,\"datumAngelegt\":\"2026-11-26\",\"faecher\":\"D\",\"%s\":1}".formatted(attribut);

		assertThatThrownBy(() -> mapper.readValue(json, SchuelerFoerderempfehlungCreateRequest.class))
				.isInstanceOf(UnrecognizedPropertyException.class);
	}

	@ParameterizedTest(name = "Patch lehnt das Attribut {0} ab")
	@ValueSource(strings = { "guid", "idLernabschnitt", "datumAngelegt", "idKlasse", "datumLetzteAenderung", "unbekannt" })
	@DisplayName("Patch | Unbekannte oder nicht patchbare Attribute führen zu einem Fehler")
	void patch_unbekanntesAttribut(final String attribut) {
		final var json = "{\"faecher\":\"D\",\"%s\":1}".formatted(attribut);

		assertThatThrownBy(() -> mapper.readValue(json, SchuelerFoerderempfehlungPatchRequest.class))
				.isInstanceOf(UnrecognizedPropertyException.class);
	}

	@Test
	@DisplayName("Create | Liest die Felder mit den Namen des Core-DTOs")
	void create_liestFelder() throws JsonProcessingException {
		final var json = """
				{"idLernabschnitt":7,"idLehrer":5,"datumAngelegt":"2026-11-26","faecher":"D,M",
				 "eingabeFertig":true,"abgeschlossen":false,"verantwortlichkeitEltern":"Text"}
				""";

		final var result = mapper.readValue(json, SchuelerFoerderempfehlungCreateRequest.class);

		assertThat(result)
				.returns(7L, r -> r.idLernabschnitt)
				.returns(5L, r -> r.idLehrer)
				.returns("2026-11-26", r -> r.datumAngelegt)
				.returns("D,M", r -> r.faecher)
				.returns(true, r -> r.eingabeFertig)
				.returns(false, r -> r.abgeschlossen)
				.returns("Text", r -> r.verantwortlichkeitEltern);
	}

	@Test
	@DisplayName("Patch | Unterscheidet ein nicht gesetztes Feld von einem expliziten null")
	void patch_unterscheidetUndefinedUndNull() throws JsonProcessingException {
		final var result = mapper.readValue("{\"idLehrer\":null,\"faecher\":\"D\"}", SchuelerFoerderempfehlungPatchRequest.class);

		assertThat(result)
				.returns(true, r -> r.idLehrer.isPresent())
				.returns(null, r -> r.idLehrer.get())
				.returns("D", r -> r.faecher.get())
				.returns(false, r -> r.verantwortlichkeitEltern.isPresent())
				.returns(false, r -> r.abgeschlossen.isPresent());
	}

}
