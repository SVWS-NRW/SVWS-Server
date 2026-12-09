package de.svws_nrw.mapper.schule.katalog.telefonart;

import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartCreateRequest;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartPatchRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;

class TelefonartMapperTest {

	private final TelefonartMapper mapper = TelefonartMapper.INSTANCE;

	private static DTOTelefonArt createEntity() {
		final var entity = new DTOTelefonArt(1L, "Mobil");
		entity.sortierung = 5;
		entity.istSichtbar = true;
		entity.istAenderbar = true;
		return entity;
	}

	@Test
	@DisplayName("toApi | mappt alle Felder ohne das Referenz-Flag")
	void toApi() {
		assertThat(mapper.toApi(createEntity()))
				.extracting(t -> t.id, t -> t.bezeichnung, t -> t.sortierung, t -> t.istSichtbar, t -> t.referenziertInAnderenTabellen)
				.containsExactly(1L, "Mobil", 5, true, false);
	}

	@Test
	@DisplayName("toApi | setzt Standardwerte für fehlende Werte")
	void toApi_defaultValues() {
		final var entity = createEntity();
		entity.bezeichnung = null;
		entity.sortierung = null;
		entity.istSichtbar = null;

		assertThat(mapper.toApi(entity))
				.extracting(t -> t.bezeichnung, t -> t.sortierung, t -> t.istSichtbar)
				.containsExactly("", 32000, false);
	}

	@Test
	@DisplayName("toApi | null liefert null")
	void toApi_null() {
		assertThat(mapper.toApi(null)).isNull();
	}

	@Test
	@DisplayName("toDomain | mappt den Request ohne ID und Änderbarkeit")
	void toDomain() {
		final var request = new TelefonartCreateRequest();
		request.bezeichnung = "Fax";
		request.sortierung = 7;

		assertThat(mapper.toDomain(request))
				.extracting(t -> t.id, t -> t.bezeichnung, t -> t.sortierung, t -> t.istSichtbar, t -> t.istAenderbar)
				.containsExactly(0L, "Fax", 7, true, null);
	}

	@Test
	@DisplayName("toDomain | null liefert null")
	void toDomain_null() {
		assertThat(mapper.toDomain(null)).isNull();
	}

	@Test
	@DisplayName("patch | übernimmt die gesendeten Felder")
	void patch() {
		final var request = new TelefonartPatchRequest();
		request.bezeichnung = JsonNullable.of("Fax");
		request.sortierung = JsonNullable.of(7);
		request.istSichtbar = JsonNullable.of(false);
		final var entity = createEntity();

		mapper.patch(request, entity);

		assertThat(entity)
				.extracting(t -> t.id, t -> t.bezeichnung, t -> t.sortierung, t -> t.istSichtbar, t -> t.istAenderbar)
				.containsExactly(1L, "Fax", 7, false, true);
	}

	@Test
	@DisplayName("patch | lässt nicht gesendete Felder unverändert")
	void patch_undefined() {
		final var entity = createEntity();

		mapper.patch(new TelefonartPatchRequest(), entity);

		assertThat(entity)
				.extracting(t -> t.id, t -> t.bezeichnung, t -> t.sortierung, t -> t.istSichtbar, t -> t.istAenderbar)
				.containsExactly(1L, "Mobil", 5, true, true);
	}

}
