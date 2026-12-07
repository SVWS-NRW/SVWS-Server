package de.svws_nrw.mapper.schueler.sprachenfolge;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.asd.data.schueler.Sprachbelegung;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachenfolge;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgeCreateRequest;
import de.svws_nrw.service.schueler.sprachenfolge.SchuelerSprachenfolgePatchRequest;

/**
 * Tests für den {@link SchuelerSprachenfolgeMapper}.
 */
@DisplayName("Der SchuelerSprachenfolgeMapper")
class SchuelerSprachenfolgeMapperTest {

	private static final long ID_BELEGUNG = 10L;
	private static final long ID_SCHUELER = 100L;

	private final SchuelerSprachenfolgeMapper mapper = SchuelerSprachenfolgeMapper.INSTANCE;

	private static DTOSchuelerSprachenfolge createEntity() {
		final var entity = new DTOSchuelerSprachenfolge(ID_BELEGUNG, ID_SCHUELER, "E");
		entity.IstNachweis = true;
		entity.ReihenfolgeNr = 1;
		entity.ASDJahrgangVon = "05";
		entity.AbschnittVon = 1;
		entity.ASDJahrgangBis = "10";
		entity.AbschnittBis = 2;
		entity.Referenzniveau = "B1";
		entity.KleinesLatinumErreicht = false;
		entity.LatinumErreicht = true;
		entity.GraecumErreicht = false;
		entity.HebraicumErreicht = true;
		return entity;
	}

	@Test
	@DisplayName("toApi | übernimmt alle Werte des Datenbank-DTOs, das Referenzniveau unverändert")
	void toApi_entity() {
		final var result = mapper.toApi(createEntity());

		assertThat(result)
				.returns(ID_BELEGUNG, b -> b.id)
				.returns("E", b -> b.sprache)
				.returns(true, b -> b.istNachweis)
				.returns(1, b -> b.reihenfolge)
				.returns("05", b -> b.belegungVonJahrgang)
				.returns(1, b -> b.belegungVonAbschnitt)
				.returns("10", b -> b.belegungBisJahrgang)
				.returns(2, b -> b.belegungBisAbschnitt)
				.returns("B1", b -> b.referenzniveau)
				.returns(false, b -> b.hatKleinesLatinum)
				.returns(true, b -> b.hatLatinum)
				.returns(false, b -> b.hatGraecum)
				.returns(true, b -> b.hatHebraicum);
	}

	@Test
	@DisplayName("toApi | bildet nicht gesetzte Wahrheitswerte als false ab und reicht ein ungültiges Referenzniveau roh durch")
	void toApi_entityOhneWerte() {
		final var entity = new DTOSchuelerSprachenfolge(ID_BELEGUNG, ID_SCHUELER, "F");
		entity.Referenzniveau = "XY";

		final var result = mapper.toApi(entity);

		assertThat(result)
				.returns(false, b -> b.istNachweis)
				.returns(false, b -> b.hatKleinesLatinum)
				.returns(false, b -> b.hatLatinum)
				.returns(false, b -> b.hatGraecum)
				.returns(false, b -> b.hatHebraicum)
				.returns(null, b -> b.reihenfolge)
				.returns("XY", b -> b.referenzniveau);
	}

	@Test
	@DisplayName("toApi | überträgt einen Create-Request ohne ID")
	void toApi_createRequest() {
		final var request = new SchuelerSprachenfolgeCreateRequest();
		request.sprache = "L";
		request.reihenfolge = 2;
		request.belegungVonJahrgang = "07";
		request.belegungVonAbschnitt = 1;
		request.referenzniveau = "A2";
		request.hatLatinum = true;

		final var result = mapper.toApi(request);

		assertThat(result)
				.returns(-1L, b -> b.id)
				.returns("L", b -> b.sprache)
				.returns(2, b -> b.reihenfolge)
				.returns("07", b -> b.belegungVonJahrgang)
				.returns(1, b -> b.belegungVonAbschnitt)
				.returns("A2", b -> b.referenzniveau)
				.returns(true, b -> b.hatLatinum)
				.returns(false, b -> b.istNachweis);
	}

	@Test
	@DisplayName("patchDaten | übernimmt nur gesetzte Felder, ein gesetztes null leert das Feld")
	void patchDaten() {
		final var daten = mapper.toApi(createEntity());
		final var request = new SchuelerSprachenfolgePatchRequest();
		request.reihenfolge = JsonNullable.of(3);
		request.belegungBisJahrgang = JsonNullable.of(null);
		request.hatGraecum = JsonNullable.of(true);

		mapper.patchDaten(request, daten);

		assertThat(daten)
				.returns(ID_BELEGUNG, b -> b.id)
				.returns("E", b -> b.sprache)
				.returns(3, b -> b.reihenfolge)
				.returns(null, b -> b.belegungBisJahrgang)
				.returns(true, b -> b.hatGraecum)
				.returns("05", b -> b.belegungVonJahrgang)
				.returns("B1", b -> b.referenzniveau)
				.returns(true, b -> b.hatLatinum);
	}

	@Test
	@DisplayName("update | überträgt alle Werte auf das Datenbank-DTO, ID, Schüler und Sprache bleiben unverändert")
	void update() {
		final var daten = new Sprachbelegung();
		daten.id = 4711L;
		daten.sprache = "F";
		daten.istNachweis = true;
		daten.reihenfolge = 2;
		daten.belegungVonJahrgang = "06";
		daten.belegungVonAbschnitt = 2;
		daten.referenzniveau = "A2";
		daten.hatKleinesLatinum = true;
		final var entity = createEntity();

		mapper.update(daten, entity);

		assertThat(entity)
				.returns(ID_BELEGUNG, e -> e.ID)
				.returns(ID_SCHUELER, e -> e.Schueler_ID)
				.returns("E", e -> e.Sprache)
				.returns(true, e -> e.IstNachweis)
				.returns(2, e -> e.ReihenfolgeNr)
				.returns("06", e -> e.ASDJahrgangVon)
				.returns(2, e -> e.AbschnittVon)
				.returns(null, e -> e.ASDJahrgangBis)
				.returns(null, e -> e.AbschnittBis)
				.returns("A2", e -> e.Referenzniveau)
				.returns(true, e -> e.KleinesLatinumErreicht)
				.returns(false, e -> e.LatinumErreicht)
				.returns(false, e -> e.GraecumErreicht)
				.returns(false, e -> e.HebraicumErreicht);
	}

}
