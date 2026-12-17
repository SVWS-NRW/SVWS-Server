package de.svws_nrw.mapper.schule.schulinternefunktion;

import de.svws_nrw.db.dto.current.schild.katalog.DTOSchulinterneFunktion;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionCreateRequest;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionPatchRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;

class SchulinterneFunktionMapperTest {

	private final SchulinterneFunktionMapper mapper = SchulinterneFunktionMapper.INSTANCE;

	private static DTOSchulinterneFunktion createEntity() {
		final var entity = new DTOSchulinterneFunktion(1L);
		entity.bezeichnung = "Schulverwaltung";
		entity.sortierung = 5;
		entity.istSichtbar = true;
		return entity;
	}

	@Test
	@DisplayName("toApi | mappt alle Felder ohne das Referenz-Flag")
	void toApi_mapsAllFields() {
		assertThat(mapper.toApi(createEntity()))
				.extracting(f -> f.id, f -> f.bezeichnung, f -> f.sortierung, f -> f.istSichtbar, f -> f.referenziertInAnderenTabellen)
				.containsExactly(1L, "Schulverwaltung", 5, true, false);
	}

	@Test
	@DisplayName("toApi | setzt Standardwerte für fehlende Werte")
	void toApi_nullValues_setsDefaults() {
		final var entity = createEntity();
		entity.bezeichnung = null;
		entity.sortierung = null;
		entity.istSichtbar = null;

		assertThat(mapper.toApi(entity))
				.extracting(f -> f.bezeichnung, f -> f.sortierung, f -> f.istSichtbar)
				.containsExactly("", 32000, false);
	}

	@Test
	@DisplayName("toApi | null liefert null")
	void toApi_null_returnsNull() {
		assertThat(mapper.toApi(null)).isNull();
	}

	@Test
	@DisplayName("toDomain | mappt den Request ohne ID")
	void toDomain_mapsRequest() {
		final var request = new SchulinterneFunktionCreateRequest();
		request.bezeichnung = "Beratung";
		request.sortierung = 7;

		assertThat(mapper.toDomain(request))
				.extracting(f -> f.id, f -> f.bezeichnung, f -> f.sortierung, f -> f.istSichtbar)
				.containsExactly(0L, "Beratung", 7, true);
	}

	@Test
	@DisplayName("toDomain | übernimmt eine fehlende Sortierung als null")
	void toDomain_sortierungNull_keepsNull() {
		final var request = new SchulinterneFunktionCreateRequest();
		request.bezeichnung = "Beratung";

		assertThat(mapper.toDomain(request).sortierung).isNull();
	}

	@Test
	@DisplayName("toDomain | null liefert null")
	void toDomain_null_returnsNull() {
		assertThat(mapper.toDomain(null)).isNull();
	}

	@Test
	@DisplayName("patch | übernimmt die gesendeten Felder")
	void patch_appliesSentFields() {
		final var request = new SchulinterneFunktionPatchRequest();
		request.bezeichnung = JsonNullable.of("Beratung");
		request.sortierung = JsonNullable.of(7);
		request.istSichtbar = JsonNullable.of(false);
		final var entity = createEntity();

		mapper.patch(request, entity);

		assertThat(entity)
				.extracting(f -> f.id, f -> f.bezeichnung, f -> f.sortierung, f -> f.istSichtbar)
				.containsExactly(1L, "Beratung", 7, false);
	}

	@Test
	@DisplayName("patch | lässt nicht gesendete Felder unverändert")
	void patch_undefinedFields_keepsValues() {
		final var request = new SchulinterneFunktionPatchRequest();
		final var entity = createEntity();

		mapper.patch(request, entity);

		assertThat(entity)
				.extracting(f -> f.id, f -> f.bezeichnung, f -> f.sortierung, f -> f.istSichtbar)
				.containsExactly(1L, "Schulverwaltung", 5, true);
	}

}
