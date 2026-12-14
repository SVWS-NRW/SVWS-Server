package de.svws_nrw.mapper.schule.katalog.kindergarten;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.db.dto.current.schild.grundschule.DTOKindergarten;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenCreateRequest;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenPatchRequest;

/**
 * Tests für den {@link KindergartenMapper}.
 */
class KindergartenMapperTest {

	private final KindergartenMapper mapper = KindergartenMapper.INSTANCE;

	private static DTOKindergarten createEntity() {
		final var entity = new DTOKindergarten(1L);
		entity.bezeichnung = "Kita Sonnenschein";
		entity.bemerkung = "Ist geschlossen";
		entity.tel = "00007-4711";
		entity.email = "kita@sonnenschein.de";
		entity.strassenname = "Musterweg";
		entity.hausNr = "12";
		entity.hausNrZusatz = "a";
		entity.plz = "42287";
		entity.ort = "Wuppertal";
		entity.sortierung = 5;
		entity.istSichtbar = true;
		return entity;
	}

	@Test
	@DisplayName("toApi")
	void toApi() {
		assertThat(mapper.toApi(createEntity()))
				.extracting(k -> k.id, k -> k.bezeichnung, k -> k.bemerkung, k -> k.tel, k -> k.email, k -> k.strassenname, k -> k.hausNr,
						k -> k.hausNrZusatz, k -> k.plz, k -> k.ort, k -> k.sortierung, k -> k.istSichtbar, k -> k.referenziertInAnderenTabellen)
				.containsExactly(1L, "Kita Sonnenschein", "Ist geschlossen", "00007-4711", "kita@sonnenschein.de", "Musterweg", "12",
						"a", "42287", "Wuppertal", 5, true, false);
	}

	@Test
	@DisplayName("toApi_defaultValues")
	void toApi_defaultValues() {
		final var entity = createEntity();
		entity.bezeichnung = null;
		entity.sortierung = null;
		entity.istSichtbar = null;

		assertThat(mapper.toApi(entity))
				.extracting(k -> k.bezeichnung, k -> k.sortierung, k -> k.istSichtbar)
				.containsExactly("", 32000, false);
	}

	@Test
	@DisplayName("toApi_null")
	void toApi_null() {
		assertThat(mapper.toApi(null)).isNull();
	}

	@Test
	@DisplayName("toDomain_ignoresId")
	void toDomain_ignoresId() {
		final var request = new KindergartenCreateRequest();
		request.bezeichnung = "Kita Regenbogen";
		request.bemerkung = "Neu";
		request.tel = "0202-123";
		request.email = "kita@regenbogen.de";
		request.strassenname = "Hauptstraße";
		request.hausNr = "3";
		request.hausNrZusatz = "b";
		request.plz = "42103";
		request.ort = "Wuppertal";
		request.sortierung = 7;

		assertThat(mapper.toDomain(request))
				.extracting(k -> k.id, k -> k.bezeichnung, k -> k.bemerkung, k -> k.tel, k -> k.email, k -> k.strassenname, k -> k.hausNr,
						k -> k.hausNrZusatz, k -> k.plz, k -> k.ort, k -> k.sortierung, k -> k.istSichtbar)
				.containsExactly(0L, "Kita Regenbogen", "Neu", "0202-123", "kita@regenbogen.de", "Hauptstraße", "3",
						"b", "42103", "Wuppertal", 7, true);
	}

	@Test
	@DisplayName("toDomain_null")
	void toDomain_null() {
		assertThat(mapper.toDomain(null)).isNull();
	}

	@Test
	@DisplayName("patch_ignoresId")
	void patch_ignoresId() {
		final var request = new KindergartenPatchRequest();
		request.bezeichnung = JsonNullable.of("Kita Regenbogen");
		request.bemerkung = JsonNullable.of("Neu");
		request.tel = JsonNullable.of("0202-123");
		request.email = JsonNullable.of("kita@regenbogen.de");
		request.strassenname = JsonNullable.of("Hauptstraße");
		request.hausNr = JsonNullable.of("3");
		request.hausNrZusatz = JsonNullable.of("b");
		request.plz = JsonNullable.of("42103");
		request.ort = JsonNullable.of("Solingen");
		request.sortierung = JsonNullable.of(7);
		request.istSichtbar = JsonNullable.of(false);
		final var entity = createEntity();

		mapper.patch(request, entity);

		assertThat(entity)
				.extracting(k -> k.id, k -> k.bezeichnung, k -> k.bemerkung, k -> k.tel, k -> k.email, k -> k.strassenname, k -> k.hausNr,
						k -> k.hausNrZusatz, k -> k.plz, k -> k.ort, k -> k.sortierung, k -> k.istSichtbar)
				.containsExactly(1L, "Kita Regenbogen", "Neu", "0202-123", "kita@regenbogen.de", "Hauptstraße", "3",
						"b", "42103", "Solingen", 7, false);
	}

	@Test
	@DisplayName("patch_undefined")
	void patch_undefined() {
		final var request = new KindergartenPatchRequest();
		final var entity = createEntity();

		mapper.patch(request, entity);

		assertThat(entity)
				.extracting(k -> k.id, k -> k.bezeichnung, k -> k.bemerkung, k -> k.tel, k -> k.email, k -> k.strassenname, k -> k.hausNr,
						k -> k.hausNrZusatz, k -> k.plz, k -> k.ort, k -> k.sortierung, k -> k.istSichtbar)
				.containsExactly(1L, "Kita Sonnenschein", "Ist geschlossen", "00007-4711", "kita@sonnenschein.de", "Musterweg", "12",
						"a", "42287", "Wuppertal", 5, true);
	}

	@Test
	@DisplayName("patch_setsOptionalFieldsToNull")
	void patch_setsOptionalFieldsToNull() {
		final var request = new KindergartenPatchRequest();
		request.bemerkung = JsonNullable.of(null);
		request.tel = JsonNullable.of(null);
		request.email = JsonNullable.of(null);
		request.strassenname = JsonNullable.of(null);
		request.hausNr = JsonNullable.of(null);
		request.hausNrZusatz = JsonNullable.of(null);
		request.plz = JsonNullable.of(null);
		request.ort = JsonNullable.of(null);
		final var entity = createEntity();

		mapper.patch(request, entity);

		assertThat(entity)
				.extracting(k -> k.bemerkung, k -> k.tel, k -> k.email, k -> k.strassenname, k -> k.hausNr, k -> k.hausNrZusatz, k -> k.plz,
						k -> k.ort)
				.containsOnlyNulls();
	}

}
