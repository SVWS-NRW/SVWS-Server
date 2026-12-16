package de.svws_nrw.mapper.schule.katalog.floskel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import de.svws_nrw.db.dto.current.katalog.DTOFloskeln;
import de.svws_nrw.service.schule.katalog.floskel.FloskelCreateRequest;
import de.svws_nrw.service.schule.katalog.floskel.FloskelPatchRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

class FloskelMapperTest {

	private final FloskelMapper mapper = FloskelMapper.INSTANCE;

	private static DTOFloskeln createEntity() {
		final var entity = new DTOFloskeln(7L, "#101", "Arbeitet gut mit.");
		entity.idFloskelgruppe = 1L;
		entity.idFach = 8L;
		entity.niveau = 2;
		entity.sortierung = 3;
		entity.istSichtbar = false;
		return entity;
	}

	private static FloskelCreateRequest createRequest() {
		final var dto = new FloskelCreateRequest();
		dto.kuerzel = "#102";
		dto.text = "Ist hilfsbereit.";
		dto.idFloskelgruppe = 4L;
		dto.idFach = 9L;
		dto.niveau = 1;
		dto.sortierung = 5;
		dto.idsJahrgaenge = List.of(11L);
		return dto;
	}

	@Nested
	@DisplayName("toApi")
	class ToApi {

		@Test
		@DisplayName("toApi | mappt alle Felder ohne Jahrgänge")
		void toApi() {
			assertThat(mapper.toApi(createEntity()))
					.extracting(r -> r.id, r -> r.kuerzel, r -> r.text, r -> r.idFloskelgruppe, r -> r.idFach, r -> r.niveau, r -> r.sortierung,
							r -> r.idsJahrgaenge)
					.containsExactly(7L, "#101", "Arbeitet gut mit.", 1L, 8L, 2, 3, List.of());
		}

		@Test
		@DisplayName("toApi | fehlende Sortierung wird zu 32000")
		void toApi_withoutSortierung() {
			final var entity = createEntity();
			entity.sortierung = null;

			assertThat(mapper.toApi(entity).sortierung).isEqualTo(32000);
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
		@DisplayName("toDomain | mappt alle Felder und ist sichtbar")
		void toDomain() {
			assertThat(mapper.toDomain(createRequest()))
					.extracting(r -> r.id, r -> r.kuerzel, r -> r.text, r -> r.idFloskelgruppe, r -> r.idFach, r -> r.niveau, r -> r.sortierung,
							r -> r.istSichtbar)
					.containsExactly(0L, "#102", "Ist hilfsbereit.", 4L, 9L, 1, 5, true);
		}

		@Test
		@DisplayName("toDomain | fehlende Sortierung wird zu 32000")
		void toDomain_withoutSortierung() {
			final var request = createRequest();
			request.sortierung = null;

			assertThat(mapper.toDomain(request).sortierung).isEqualTo(32000);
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
		@DisplayName("patch | übernimmt alle gesetzten Felder")
		void patch() {
			final var dto = new FloskelPatchRequest();
			dto.kuerzel = JsonNullable.of("#103");
			dto.text = JsonNullable.of("Neuer Text");
			dto.idFloskelgruppe = JsonNullable.of(4L);
			dto.idFach = JsonNullable.of(9L);
			dto.niveau = JsonNullable.of(1);
			dto.sortierung = JsonNullable.of(5);
			final var entity = createEntity();

			mapper.patch(dto, entity);

			assertThat(entity)
					.extracting(r -> r.id, r -> r.kuerzel, r -> r.text, r -> r.idFloskelgruppe, r -> r.idFach, r -> r.niveau, r -> r.sortierung,
							r -> r.istSichtbar)
					.containsExactly(7L, "#103", "Neuer Text", 4L, 9L, 1, 5, false);
		}

		@Test
		@DisplayName("patch | nicht gesetzte Felder bleiben unverändert")
		void patch_undefined() {
			final var entity = createEntity();

			mapper.patch(new FloskelPatchRequest(), entity);

			assertThat(entity)
					.extracting(r -> r.kuerzel, r -> r.text, r -> r.idFloskelgruppe, r -> r.idFach, r -> r.niveau, r -> r.sortierung)
					.containsExactly("#101", "Arbeitet gut mit.", 1L, 8L, 2, 3);
		}

		@Test
		@DisplayName("patch | idFach null entfernt das Fach")
		void patch_idFachNull() {
			final var dto = new FloskelPatchRequest();
			dto.idFach = JsonNullable.of(null);
			final var entity = createEntity();

			mapper.patch(dto, entity);

			assertThat(entity.idFach).isNull();
		}

		@Test
		@DisplayName("patch | niveau null entfernt das Niveau")
		void patch_niveauNull() {
			final var dto = new FloskelPatchRequest();
			dto.niveau = JsonNullable.of(null);
			final var entity = createEntity();

			mapper.patch(dto, entity);

			assertThat(entity.niveau).isNull();
		}

		@Test
		@DisplayName("patch | null als Request ändert nichts")
		void patch_null() {
			final var entity = createEntity();

			mapper.patch(null, entity);

			assertThat(entity.kuerzel).isEqualTo("#101");
		}

	}

}
