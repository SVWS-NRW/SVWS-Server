package de.svws_nrw.mapper.schueler.telefon;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.core.data.schueler.SchuelerTelefon;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOSchuelerTelefon;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonCreateRequest;
import de.svws_nrw.service.schueler.telefon.SchuelerTelefonPatchRequest;

/**
 * Tests für den {@link SchuelerTelefonMapper}.
 */
@DisplayName("SchuelerTelefonMapper")
class SchuelerTelefonMapperTest {

	private static final long ID = 5L;
	private static final long ID_SCHUELER = 42L;

	private final SchuelerTelefonMapper mapper = SchuelerTelefonMapper.INSTANCE;

	private static DTOSchuelerTelefon createEntity() {
		final var entity = new DTOSchuelerTelefon(ID, ID_SCHUELER);
		entity.idTelefonArt = 3L;
		entity.telefonnummer = "0211-12345";
		entity.bemerkung = "Mutter";
		entity.sortierung = 2;
		entity.istGesperrt = true;
		return entity;
	}

	@Nested
	@DisplayName("toApi")
	class ToApi {

		@Test
		@DisplayName("Mappt alle Felder")
		void toApi_mapptAlleFelder() {
			final var result = mapper.toApi(createEntity());

			assertThat(result)
					.returns(ID, r -> r.id)
					.returns(ID_SCHUELER, r -> r.idSchueler)
					.returns(3L, r -> r.idTelefonArt)
					.returns("0211-12345", r -> r.telefonnummer)
					.returns("Mutter", r -> r.bemerkung)
					.returns(2, r -> r.sortierung)
					.returns(true, r -> r.istGesperrt);
		}

		@Test
		@DisplayName("Lässt bei null-Werten aus der Datenbank die Initialwerte des Core-DTOs stehen")
		void toApi_nullWerte() {
			final var entity = new DTOSchuelerTelefon(ID, ID_SCHUELER);
			final var initial = new SchuelerTelefon();

			final var result = mapper.toApi(entity);

			assertThat(result)
					.returns(initial.idTelefonArt, r -> r.idTelefonArt)
					.returns(initial.sortierung, r -> r.sortierung)
					.returns(initial.istGesperrt, r -> r.istGesperrt)
					.returns(null, r -> r.telefonnummer)
					.returns(null, r -> r.bemerkung);
		}

		@Test
		@DisplayName("Liefert null für null")
		void toApi_null() {
			assertThat(mapper.toApi(null)).isNull();
		}

	}

	@Nested
	@DisplayName("toDomain")
	class ToDomain {

		@Test
		@DisplayName("Übernimmt alle Felder und die ID des Schülers")
		void toDomain_uebernimmtFelder() {
			final var request = new SchuelerTelefonCreateRequest();
			request.idTelefonArt = 3L;
			request.telefonnummer = "0211-12345";
			request.bemerkung = "Mutter";
			request.sortierung = 2;
			request.istGesperrt = true;

			final var result = mapper.toDomain(ID_SCHUELER, request);

			assertThat(result)
					.returns(ID_SCHUELER, e -> e.idSchueler)
					.returns(3L, e -> e.idTelefonArt)
					.returns("0211-12345", e -> e.telefonnummer)
					.returns("Mutter", e -> e.bemerkung)
					.returns(2, e -> e.sortierung)
					.returns(true, e -> e.istGesperrt);
		}

		@Test
		@DisplayName("Übernimmt fehlende Werte als null, ohne Vorbelegung")
		void toDomain_ohneDefaults() {
			final var request = new SchuelerTelefonCreateRequest();
			request.telefonnummer = "0211-12345";

			final var result = mapper.toDomain(ID_SCHUELER, request);

			assertThat(result)
					.returns(ID_SCHUELER, e -> e.idSchueler)
					.returns(null, e -> e.idTelefonArt)
					.returns(null, e -> e.bemerkung)
					.returns(null, e -> e.sortierung)
					.returns(null, e -> e.istGesperrt);
		}

	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("Übernimmt alle gesetzten Felder")
		void patch_uebernimmtGesetzteFelder() {
			final var entity = createEntity();
			final var request = new SchuelerTelefonPatchRequest();
			request.idTelefonArt = JsonNullable.of(4L);
			request.telefonnummer = JsonNullable.of("0228-999");
			request.bemerkung = JsonNullable.of("Vater");
			request.sortierung = JsonNullable.of(7);
			request.istGesperrt = JsonNullable.of(false);

			mapper.patch(request, entity);

			assertThat(entity)
					.returns(ID, e -> e.id)
					.returns(ID_SCHUELER, e -> e.idSchueler)
					.returns(4L, e -> e.idTelefonArt)
					.returns("0228-999", e -> e.telefonnummer)
					.returns("Vater", e -> e.bemerkung)
					.returns(7, e -> e.sortierung)
					.returns(false, e -> e.istGesperrt);
		}

		@Test
		@DisplayName("Lässt nicht gesetzte Felder unverändert")
		void patch_leererPatch() {
			final var entity = createEntity();

			mapper.patch(new SchuelerTelefonPatchRequest(), entity);

			assertThat(entity)
					.returns(3L, e -> e.idTelefonArt)
					.returns("0211-12345", e -> e.telefonnummer)
					.returns("Mutter", e -> e.bemerkung)
					.returns(2, e -> e.sortierung)
					.returns(true, e -> e.istGesperrt);
		}

		@Test
		@DisplayName("Leert die Bemerkung bei explizitem null")
		void patch_bemerkungNull() {
			final var entity = createEntity();
			final var request = new SchuelerTelefonPatchRequest();
			request.bemerkung = JsonNullable.of(null);

			mapper.patch(request, entity);

			assertThat(entity.bemerkung).isNull();
		}

		@Test
		@DisplayName("Ändert nichts bei einem null-Request")
		void patch_nullRequest() {
			final var entity = createEntity();

			mapper.patch(null, entity);

			assertThat(entity.telefonnummer).isEqualTo("0211-12345");
		}

	}

}
