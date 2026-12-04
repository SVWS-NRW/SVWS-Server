package de.svws_nrw.mapper.schule.katalog.entlassgrund;

import de.svws_nrw.db.dto.current.schild.schueler.DTOEntlassarten;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundCreateRequest;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundPatchRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;

class EntlassgrundMapperTest {

	private final EntlassgrundMapper mapper = EntlassgrundMapper.INSTANCE;

	private static DTOEntlassarten createEntity(final long id) {
		return new DTOEntlassarten(id, "Abschluss");
	}

	private static EntlassgrundCreateRequest createRequest() {
		final var dto = new EntlassgrundCreateRequest();
		dto.bezeichnung = "Abschluss";
		dto.sortierung = 3;
		dto.istSichtbar = false;
		return dto;
	}

	@Test
	@DisplayName("toApi | Mappt alle Felder")
	void toApi_mapptAlleFelder() {
		final var entity = createEntity(7L);
		entity.sortierung = 3;
		entity.istSichtbar = false;

		assertThat(mapper.toApi(entity))
				.extracting(r -> r.id, r -> r.bezeichnung, r -> r.sortierung, r -> r.istSichtbar, r -> r.referenziertInAnderenTabellen)
				.containsExactly(7L, "Abschluss", 3, false, false);
	}

	@Test
	@DisplayName("toApi | Verwendet die Defaults des Core-DTOs bei null")
	void toApi_defaultsBeiNull() {
		final var entity = createEntity(1L);
		entity.bezeichnung = null;
		entity.sortierung = null;
		entity.istSichtbar = null;

		assertThat(mapper.toApi(entity))
				.extracting(r -> r.bezeichnung, r -> r.sortierung, r -> r.istSichtbar)
				.containsExactly("", 32000, true);
	}

	@Test
	@DisplayName("toApi | Gibt null zurück bei null")
	void toApi_nullEntity() {
		assertThat(mapper.toApi(null)).isNull();
	}

	@Test
	@DisplayName("toDomain | Mappt alle Felder")
	void toDomain_mapptAlleFelder() {
		assertThat(mapper.toDomain(createRequest()))
				.extracting(r -> r.bezeichnung, r -> r.sortierung, r -> r.istSichtbar)
				.containsExactly("Abschluss", 3, false);
	}

	@Test
	@DisplayName("toDomain | id und istAenderbar werden nicht gemappt")
	void toDomain_idUndIstAenderbarWerdenNichtGemappt() {
		assertThat(mapper.toDomain(createRequest()))
				.extracting(r -> r.id, r -> r.istAenderbar)
				.containsExactly(0L, null);
	}

	@Test
	@DisplayName("toDomain | Gibt null zurück bei null")
	void toDomain_nullRequest() {
		assertThat(mapper.toDomain(null)).isNull();
	}

	@Test
	@DisplayName("patch | Aktualisiert die gesetzten Felder")
	void patch_aktualisiertFelder() {
		final var dto = new EntlassgrundPatchRequest();
		dto.sortierung = JsonNullable.of(9);
		dto.istSichtbar = JsonNullable.of(false);
		final var entity = createEntity(1L);

		mapper.patch(dto, entity);

		assertThat(entity)
				.extracting(e -> e.sortierung, e -> e.istSichtbar)
				.containsExactly(9, false);
	}

	@Test
	@DisplayName("patch | id, bezeichnung und istAenderbar werden nicht verändert")
	void patch_idBezeichnungUndIstAenderbarWerdenNichtVeraendert() {
		final var dto = new EntlassgrundPatchRequest();
		dto.sortierung = JsonNullable.of(9);
		final var entity = createEntity(42L);
		entity.istAenderbar = true;
		entity.istSichtbar = true;

		mapper.patch(dto, entity);

		assertThat(entity)
				.extracting(e -> e.id, e -> e.bezeichnung, e -> e.istAenderbar, e -> e.istSichtbar)
				.containsExactly(42L, "Abschluss", true, true);
	}

	@Test
	@DisplayName("patch | Tut nichts bei null-Request")
	void patch_nullRequest() {
		final var entity = createEntity(1L);

		mapper.patch(null, entity);

		assertThat(entity.bezeichnung).isEqualTo("Abschluss");
	}

}
