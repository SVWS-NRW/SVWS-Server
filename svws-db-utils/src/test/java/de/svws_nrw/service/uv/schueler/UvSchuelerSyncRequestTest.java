package de.svws_nrw.service.uv.schueler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;
import org.openapitools.jackson.nullable.JsonNullableModule;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import de.svws_nrw.core.utils.uv.schueler.UvSchuelerImportManager;
import de.svws_nrw.core.utils.uv.schueler.UvSchuelerZielauswahl;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.validation.BeanValidator;

/** Prüft das JSON-Format des Assistenten und die Patch-Semantik des Sync-Endpunkts. */
class UvSchuelerSyncRequestTest {

	private final ObjectMapper mapper = new ObjectMapper().registerModule(new JsonNullableModule());

	@Test
	void liestDieVomAssistentenErzeugtenAenderungenAlsCreateUndPatchRequests() throws JsonProcessingException {
		final var anlage = new UvSchuelerZielauswahl();
		anlage.idSchueler = 1;
		anlage.idJahrgang = 5L;
		anlage.kuerzelNeueKlasse = "05a";
		anlage.idVorlagenklasse = 7L;
		anlage.idsJahrgaengeErlaubt.addAll(List.of(5L, 6L));
		final var aenderung = new UvSchuelerZielauswahl();
		aenderung.idSchueler = 2;
		aenderung.imPlan = true;
		aenderung.idJahrgang = 6L;

		final var daten = UvSchuelerImportManager.erstelleSyncAuftrag(4, 9, List.of(anlage, aenderung), List.of(3L));
		final var request = mapper.readValue(mapper.writeValueAsString(daten), UvSchuelerSyncRequest.class);
		BeanValidator.validate(request);

		assertThat(request.neueKlassen).hasSize(1);
		final var klasse = request.neueKlassen.getFirst();
		assertThat(klasse.id).isNegative();
		assertThat(klasse.idsJahrgaengeErlaubt).containsExactly(5L, 6L);
		assertThat(klasse.idSchuljahresabschnitt).isEqualTo(9L);
		assertThat(klasse.kuerzel).isEqualTo("05a");
		assertThat(klasse.idVorlagenklasse).isEqualTo(7L);
		assertThat(request.anlagen).hasSize(1);
		assertThat(request.anlagen.getFirst().idKlasse).isEqualTo(klasse.id);
		assertThat(request.anlagen.getFirst().idSchueler).isEqualTo(1L);
		assertThat(request.aenderungen).hasSize(1);
		assertThat(request.aenderungen.getFirst().idSchueler).isEqualTo(2L);
		assertThat(request.aenderungen.getFirst().idJahrgang).isEqualTo(JsonNullable.of(6L));
		assertThat(request.aenderungen.getFirst().idKlasse).isEqualTo(JsonNullable.of(null));
		assertThat(request.idsZuEntfernen).containsExactly(3L);
	}

	@Test
	void unterscheidetFehlendeUndExplizitLeereKlasse() throws JsonProcessingException {
		final var request = mapper.readValue("""
				{"aenderungen": [
				  {"idPlanungsabschnitt":4,"idSchueler":1,"idJahrgang":5,"idKlasse":null},
				  {"idPlanungsabschnitt":4,"idSchueler":2,"idJahrgang":5},
				  {"idPlanungsabschnitt":4,"idSchueler":3,"idKlasse":-2}
				], "neueKlassen":[{"id":-2,"idSchuljahresabschnitt":9,"kuerzel":"05a"}]}
				""", UvSchuelerSyncRequest.class);
		BeanValidator.validate(request);
		assertThat(request.aenderungen.get(0).idKlasse).isEqualTo(JsonNullable.of(null));
		assertThat(request.aenderungen.get(1).idKlasse).isEqualTo(JsonNullable.undefined());
		assertThat(request.aenderungen.get(2).idKlasse).isEqualTo(JsonNullable.of(-2L));
		assertThat(request.aenderungen.get(2).idJahrgang).isEqualTo(JsonNullable.undefined());
	}

	@Test
	void explizitLeererJahrgangIstUngueltig() throws JsonProcessingException {
		final var request = mapper.readValue("""
				{"aenderungen":[{"idPlanungsabschnitt":4,"idSchueler":1,"idJahrgang":null}]}
				""", UvSchuelerSyncRequest.class);
		assertThatThrownBy(() -> BeanValidator.validate(request)).isInstanceOf(ApiOperationException.class);
	}
}
