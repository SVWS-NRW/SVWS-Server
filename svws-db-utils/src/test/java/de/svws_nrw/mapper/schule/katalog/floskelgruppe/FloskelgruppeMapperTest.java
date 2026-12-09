package de.svws_nrw.mapper.schule.katalog.floskelgruppe;

import static org.assertj.core.api.Assertions.assertThat;

import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppeCreateRequest;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppePatchRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

class FloskelgruppeMapperTest {

	private final FloskelgruppeMapper mapper = FloskelgruppeMapper.INSTANCE;

	private static DTOFloskelgruppen createEntity(final long id) {
		return new DTOFloskelgruppen(id, "ALLG", "Allgemeine Floskeln");
	}

	private static FloskelgruppeCreateRequest createRequest() {
		final var dto = new FloskelgruppeCreateRequest();
		dto.kuerzel = "ALLG";
		dto.bezeichnung = "Allgemeine Floskeln";
		dto.idFloskelgruppenart = 2L;
		return dto;
	}

	@Nested
	@DisplayName("toApi")
	class ToApi {

		@Test
		@DisplayName("toApi | mappt alle Felder")
		void toApi() {
			final var entity = createEntity(7L);
			entity.idFloskelgruppenart = 2L;

			assertThat(mapper.toApi(entity))
					.extracting(r -> r.id, r -> r.kuerzel, r -> r.bezeichnung, r -> r.idFloskelgruppenart, r -> r.referenziertInAnderenTabellen)
					.containsExactly(7L, "ALLG", "Allgemeine Floskeln", 2L, false);
		}

		@Test
		@DisplayName("toApi | fehlende Floskelgruppenart bleibt null")
		void toApi_withoutFloskelgruppenart() {
			assertThat(mapper.toApi(createEntity(1L)).idFloskelgruppenart).isNull();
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
					.extracting(r -> r.kuerzel, r -> r.bezeichnung, r -> r.idFloskelgruppenart)
					.containsExactly("ALLG", "Allgemeine Floskeln", 2L);
		}

		@Test
		@DisplayName("toDomain | id wird nicht gemappt")
		void toDomain_idIsNotMapped() {
			assertThat(mapper.toDomain(createRequest()).id).isZero();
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
			final var dto = new FloskelgruppePatchRequest();
			dto.kuerzel = JsonNullable.of("BEM");
			dto.bezeichnung = JsonNullable.of("Bemerkungen");
			dto.idFloskelgruppenart = JsonNullable.of(3L);
			final var entity = createEntity(1L);

			mapper.patch(dto, entity);

			assertThat(entity)
					.extracting(e -> e.kuerzel, e -> e.bezeichnung, e -> e.idFloskelgruppenart)
					.containsExactly("BEM", "Bemerkungen", 3L);
		}

		@Test
		@DisplayName("patch | undefined Felder bleiben unverändert")
		void patch_undefined() {
			final var entity = createEntity(1L);
			entity.idFloskelgruppenart = 2L;

			mapper.patch(new FloskelgruppePatchRequest(), entity);

			assertThat(entity)
					.extracting(e -> e.kuerzel, e -> e.bezeichnung, e -> e.idFloskelgruppenart)
					.containsExactly("ALLG", "Allgemeine Floskeln", 2L);
		}

		@Test
		@DisplayName("patch | null entfernt die Floskelgruppenart")
		void patch_clearsFloskelgruppenart() {
			final var dto = new FloskelgruppePatchRequest();
			dto.idFloskelgruppenart = JsonNullable.of(null);
			final var entity = createEntity(1L);
			entity.idFloskelgruppenart = 2L;

			mapper.patch(dto, entity);

			assertThat(entity.idFloskelgruppenart).isNull();
		}

		@Test
		@DisplayName("patch | id bleibt unverändert")
		void patch_idIsNotChanged() {
			final var dto = new FloskelgruppePatchRequest();
			dto.kuerzel = JsonNullable.of("BEM");
			final var entity = createEntity(42L);

			mapper.patch(dto, entity);

			assertThat(entity.id).isEqualTo(42L);
		}

		@Test
		@DisplayName("patch | null-Request ändert nichts")
		void patch_null() {
			final var entity = createEntity(1L);

			mapper.patch(null, entity);

			assertThat(entity.kuerzel).isEqualTo("ALLG");
		}

	}

}
