package de.svws_nrw.mapper.schule.katalog.betriebsart;

import de.svws_nrw.db.dto.current.schild.katalog.DTOBetriebsart;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartCreateRequest;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartPatchRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;

class BetriebsartMapperTest {

	private final BetriebsartMapper mapper = BetriebsartMapper.INSTANCE;

	// -------------------------------------------------------------------------
	// Hilfsmethoden
	// -------------------------------------------------------------------------

	private DTOBetriebsart createEntity(final long id) {
		return new DTOBetriebsart(id, "Kammer");
	}

	private BetriebsartCreateRequest createRequest() {
		final var dto = new BetriebsartCreateRequest();
		dto.bezeichnung = "Kammer";
		dto.sortierung = 3;
		dto.istSichtbar = true;
		return dto;
	}

	// -------------------------------------------------------------------------
	// toApi
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("toApi")
	class ToApi {

		@Test
		@DisplayName("Mappt alle Felder korrekt")
		void toApi_mapptAlleFelder() {
			final var entity = createEntity(7L);
			entity.sortierung = 3;
			entity.istSichtbar = true;

			final var result = mapper.toApi(entity);

			assertThat(result)
					.extracting(r -> r.id, r -> r.bezeichnung, r -> r.sortierung, r -> r.istSichtbar)
					.containsExactly(7L, "Kammer", 3, true);
		}

		@Test
		@DisplayName("Mappt sortierung als 0 bei null")
		void toApi_mapptSortierungBeiNull() {
			final var entity = createEntity(1L);
			entity.sortierung = null;

			final var result = mapper.toApi(entity);

			assertThat(result.sortierung).isZero();
		}

		@Test
		@DisplayName("Mappt istSichtbar als false bei null")
		void toApi_mapptIstSichtbarFalseBeiNull() {
			final var entity = createEntity(1L);
			entity.istSichtbar = null;

			final var result = mapper.toApi(entity);

			assertThat(result.istSichtbar).isFalse();
		}

		@Test
		@DisplayName("Gibt null zurück bei null")
		void toApi_nullEntity() {
			assertThat(mapper.toApi(null)).isNull();
		}

		@Test
		@DisplayName("referenziertInAnderenTabellen ist nach toApi immer false — wird extern gesetzt")
		void toApi_referenziertInAnderenTabellenIstFalse() {
			final var entity = createEntity(1L);

			final var result = mapper.toApi(entity);

			assertThat(result.referenziertInAnderenTabellen).isFalse();
		}
	}

	// -------------------------------------------------------------------------
	// toDomain
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("toDomain")
	class ToDomain {

		@Test
		@DisplayName("Mappt alle Felder korrekt")
		void toDomain_mapptAlleFelder() {
			final var result = mapper.toDomain(createRequest());

			assertThat(result)
					.extracting(r -> r.bezeichnung, r -> r.sortierung, r -> r.istSichtbar)
					.containsExactly("Kammer", 3, true);
		}

		@Test
		@DisplayName("Fehlen optionale Felder im Request, bleibt die Sortierung null und die Betriebsart ist sichtbar")
		void toDomain_optionalFieldsMissing_istSichtbarTrue() {
			final var dto = new BetriebsartCreateRequest();
			dto.bezeichnung = "Kammer";

			final var result = mapper.toDomain(dto);

			assertThat(result)
					.extracting(r -> r.bezeichnung, r -> r.sortierung, r -> r.istSichtbar)
					.containsExactly("Kammer", null, true);
		}

		@Test
		@DisplayName("id und istAenderbar werden nicht gemappt — bleiben 0 bzw. null")
		void toDomain_idUndIstAenderbarWerdenNichtGemappt() {
			final var result = mapper.toDomain(createRequest());

			assertThat(result)
					.extracting(r -> r.id, r -> r.istAenderbar)
					.containsExactly(0L, null);
		}

		@Test
		@DisplayName("Gibt null zurück bei null")
		void toDomain_nullRequest() {
			assertThat(mapper.toDomain(null)).isNull();
		}
	}

	// -------------------------------------------------------------------------
	// patch
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("Aktualisiert alle Felder korrekt")
		void patch_aktualisiertAlleFelder() {
			final var dto = new BetriebsartPatchRequest();
			dto.bezeichnung = JsonNullable.of("Handwerk");
			dto.sortierung = JsonNullable.of(9);
			dto.istSichtbar = JsonNullable.of(false);
			final var entity = createEntity(1L);

			mapper.patch(dto, entity);

			assertThat(entity)
					.extracting(e -> e.bezeichnung, e -> e.sortierung, e -> e.istSichtbar)
					.containsExactly("Handwerk", 9, false);
		}

		@Test
		@DisplayName("Lässt undefined Felder unverändert")
		void patch_laesstUndefinierteFelderUnveraendert() {
			final var dto = new BetriebsartPatchRequest();
			final var entity = createEntity(1L);
			entity.sortierung = 42;
			entity.istSichtbar = true;

			mapper.patch(dto, entity);

			assertThat(entity)
					.extracting(e -> e.bezeichnung, e -> e.sortierung, e -> e.istSichtbar)
					.containsExactly("Kammer", 42, true);
		}

		@Test
		@DisplayName("Mischt definierte und undefined Felder korrekt")
		void patch_mischtDefinierteUndUndefinierteFelder() {
			final var dto = new BetriebsartPatchRequest();
			dto.bezeichnung = JsonNullable.of("Handwerk");
			final var entity = createEntity(1L);
			entity.sortierung = 42;

			mapper.patch(dto, entity);

			assertThat(entity)
					.extracting(e -> e.bezeichnung, e -> e.sortierung)
					.containsExactly("Handwerk", 42);
		}

		@Test
		@DisplayName("id und istAenderbar werden durch patch nicht verändert")
		void patch_idUndIstAenderbarWerdenNichtVeraendert() {
			final var dto = new BetriebsartPatchRequest();
			dto.bezeichnung = JsonNullable.of("Handwerk");
			final var entity = createEntity(42L);
			entity.istAenderbar = true;

			mapper.patch(dto, entity);

			assertThat(entity)
					.extracting(e -> e.id, e -> e.istAenderbar)
					.containsExactly(42L, true);
		}

		@Test
		@DisplayName("Tut nichts bei null-Request")
		void patch_nullRequest() {
			final var entity = createEntity(1L);

			mapper.patch(null, entity);

			assertThat(entity.bezeichnung).isEqualTo("Kammer");
		}
	}
}
