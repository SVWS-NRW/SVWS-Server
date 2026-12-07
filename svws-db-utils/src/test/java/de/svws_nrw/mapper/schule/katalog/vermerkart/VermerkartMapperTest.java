package de.svws_nrw.mapper.schule.katalog.vermerkart;

import de.svws_nrw.db.dto.current.schild.katalog.DTOVermerkArt;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartCreateRequest;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartPatchRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;

class VermerkartMapperTest {

	private final VermerkartMapper mapper = VermerkartMapper.INSTANCE;

	private static DTOVermerkArt createEntity(final long id) {
		return new DTOVermerkArt(id, "OGS");
	}

	private static VermerkartCreateRequest createRequest() {
		final var dto = new VermerkartCreateRequest();
		dto.bezeichnung = "OGS";
		dto.sortierung = 3;
		dto.istSichtbar = false;
		return dto;
	}

	@Nested
	@DisplayName("toApi")
	class ToApi {

		@Test
		@DisplayName("toApi | mappt alle Felder")
		void toApi() {
			final var entity = createEntity(7L);
			entity.sortierung = 3;
			entity.istSichtbar = true;

			assertThat(mapper.toApi(entity))
					.extracting(r -> r.id, r -> r.bezeichnung, r -> r.sortierung, r -> r.istSichtbar, r -> r.referenziertInAnderenTabellen)
					.containsExactly(7L, "OGS", 3, true, false);
		}

		@Test
		@DisplayName("toApi | fehlende Sortierung wird 32000, fehlende Sichtbarkeit bleibt beim Vorgabewert true")
		void toApi_nullWerte() {
			assertThat(mapper.toApi(createEntity(1L)))
					.extracting(r -> r.sortierung, r -> r.istSichtbar)
					.containsExactly(32000, true);
		}

		@Test
		@DisplayName("toApi | null liefert null")
		void toApi_null() {
			assertThat(mapper.toApi(null)).isNull();
		}
	}

	@Nested
	@DisplayName("toDomain")
	class ToDomain {

		@Test
		@DisplayName("toDomain | mappt alle Felder")
		void toDomain() {
			assertThat(mapper.toDomain(createRequest()))
					.extracting(r -> r.bezeichnung, r -> r.sortierung, r -> r.istSichtbar)
					.containsExactly("OGS", 3, false);
		}

		@Test
		@DisplayName("toDomain | übernimmt die Vorgabewerte des Requests")
		void toDomain_vorgabewerte() {
			final var dto = new VermerkartCreateRequest();
			dto.bezeichnung = "OGS";

			assertThat(mapper.toDomain(dto))
					.extracting(r -> r.sortierung, r -> r.istSichtbar)
					.containsExactly(32000, true);
		}

		@Test
		@DisplayName("toDomain | id und istAenderbar werden nicht gemappt")
		void toDomain_idUndIstAenderbarWerdenNichtGemappt() {
			assertThat(mapper.toDomain(createRequest()))
					.extracting(r -> r.id, r -> r.istAenderbar)
					.containsExactly(0L, null);
		}

		@Test
		@DisplayName("toDomain | null liefert null")
		void toDomain_null() {
			assertThat(mapper.toDomain(null)).isNull();
		}
	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("patch | aktualisiert alle Felder")
		void patch() {
			final var dto = new VermerkartPatchRequest();
			dto.bezeichnung = JsonNullable.of("Betreuung");
			dto.sortierung = JsonNullable.of(9);
			dto.istSichtbar = JsonNullable.of(false);
			final var entity = createEntity(1L);

			mapper.patch(dto, entity);

			assertThat(entity)
					.extracting(e -> e.bezeichnung, e -> e.sortierung, e -> e.istSichtbar)
					.containsExactly("Betreuung", 9, false);
		}

		@Test
		@DisplayName("patch | undefined Felder bleiben unverändert")
		void patch_undefined() {
			final var entity = createEntity(1L);
			entity.sortierung = 42;
			entity.istSichtbar = true;

			mapper.patch(new VermerkartPatchRequest(), entity);

			assertThat(entity)
					.extracting(e -> e.bezeichnung, e -> e.sortierung, e -> e.istSichtbar)
					.containsExactly("OGS", 42, true);
		}

		@Test
		@DisplayName("patch | id und istAenderbar bleiben unverändert")
		void patch_idUndIstAenderbarWerdenNichtVeraendert() {
			final var dto = new VermerkartPatchRequest();
			dto.bezeichnung = JsonNullable.of("Betreuung");
			final var entity = createEntity(42L);
			entity.istAenderbar = true;

			mapper.patch(dto, entity);

			assertThat(entity)
					.extracting(e -> e.id, e -> e.istAenderbar)
					.containsExactly(42L, true);
		}

		@Test
		@DisplayName("patch | null-Request ändert nichts")
		void patch_null() {
			final var entity = createEntity(1L);

			mapper.patch(null, entity);

			assertThat(entity.bezeichnung).isEqualTo("OGS");
		}
	}

}
