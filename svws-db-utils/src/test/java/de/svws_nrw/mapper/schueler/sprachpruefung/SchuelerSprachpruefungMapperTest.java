package de.svws_nrw.mapper.schueler.sprachpruefung;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.types.fach.Sprachpruefungniveau;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachpruefungen;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungCreateRequest;
import de.svws_nrw.service.schueler.sprachpruefung.SchuelerSprachpruefungPatchRequest;

/**
 * Tests für den {@link SchuelerSprachpruefungMapper}.
 */
@DisplayName("Der SchuelerSprachpruefungMapper")
class SchuelerSprachpruefungMapperTest {

	private static final long ID_PRUEFUNG = 10L;
	private static final long ID_SCHUELER = 100L;

	private final SchuelerSprachpruefungMapper mapper = SchuelerSprachpruefungMapper.INSTANCE;

	@BeforeAll
	static void setUpAll() {
		ASDCoreTypeUtils.initAll();
	}

	private static DTOSchuelerSprachpruefungen createEntity() {
		final var entity = new DTOSchuelerSprachpruefungen(ID_PRUEFUNG, ID_SCHUELER, "IM");
		entity.ASDJahrgang = "09";
		entity.Anspruchsniveau = Sprachpruefungniveau.MSA;
		entity.Pruefungsdatum = "2025-06-15";
		entity.IstHSUPruefung = true;
		entity.IstFeststellungspruefung = false;
		entity.KannErstePflichtfremdspracheErsetzen = true;
		entity.KannZweitePflichtfremdspracheErsetzen = false;
		entity.KannWahlpflichtfremdspracheErsetzen = true;
		entity.KannBelegungAlsFortgefuehrteSpracheErlauben = true;
		entity.Referenzniveau = "B1";
		entity.NotePruefung = 2;
		entity.Zeugnisbezeichnung = "Italienisch (HSU)";
		return entity;
	}

	@Test
	@DisplayName("toApi | übernimmt alle Werte des Datenbank-DTOs und bestimmt die ersetzte Sprache")
	void toApi_entity() {
		final var result = mapper.toApi(createEntity());

		assertThat(result)
				.returns(ID_PRUEFUNG, p -> p.id)
				.returns("IM", p -> p.sprache)
				.returns("09", p -> p.jahrgang)
				.returns(Sprachpruefungniveau.MSA.daten.id, p -> p.anspruchsniveauId)
				.returns("2025-06-15", p -> p.pruefungsdatum)
				.returns("I", p -> p.ersetzteSprache)
				.returns(true, p -> p.istHSUPruefung)
				.returns(false, p -> p.istFeststellungspruefung)
				.returns(true, p -> p.kannErstePflichtfremdspracheErsetzen)
				.returns(false, p -> p.kannZweitePflichtfremdspracheErsetzen)
				.returns(true, p -> p.kannWahlpflichtfremdspracheErsetzen)
				.returns(true, p -> p.kannBelegungAlsFortgefuehrteSpracheErlauben)
				.returns("B1", p -> p.referenzniveau)
				.returns(2, p -> p.note)
				.returns("Italienisch (HSU)", p -> p.zeugnisbezeichnung);
	}

	@Test
	@DisplayName("toApi | bildet nicht gesetzte Werte als false bzw. null ab und reicht Referenzniveau und Note roh durch")
	void toApi_entityOhneWerte() {
		final var entity = new DTOSchuelerSprachpruefungen(ID_PRUEFUNG, ID_SCHUELER, "E");
		entity.Referenzniveau = "XY";
		entity.NotePruefung = 9;

		final var result = mapper.toApi(entity);

		assertThat(result)
				.returns(null, p -> p.anspruchsniveauId)
				.returns(null, p -> p.ersetzteSprache)
				.returns(false, p -> p.istHSUPruefung)
				.returns(false, p -> p.istFeststellungspruefung)
				.returns(false, p -> p.kannErstePflichtfremdspracheErsetzen)
				.returns(false, p -> p.kannZweitePflichtfremdspracheErsetzen)
				.returns(false, p -> p.kannWahlpflichtfremdspracheErsetzen)
				.returns(false, p -> p.kannBelegungAlsFortgefuehrteSpracheErlauben)
				.returns("XY", p -> p.referenzniveau)
				.returns(9, p -> p.note);
	}

	@Test
	@DisplayName("toApi | nimmt ohne eigene Zeugnisbezeichnung die Bezeichnung des Faches, beim HSU nur den Teil nach dem Bindestrich")
	void toApi_zeugnisbezeichnungAusFach() {
		final var hsu = new DTOSchuelerSprachpruefungen(ID_PRUEFUNG, ID_SCHUELER, "IM");
		final var englisch = new DTOSchuelerSprachpruefungen(ID_PRUEFUNG, ID_SCHUELER, "E");
		final var unbekannt = new DTOSchuelerSprachpruefungen(ID_PRUEFUNG, ID_SCHUELER, "ZZ");

		assertThat(mapper.toApi(hsu).zeugnisbezeichnung).isEqualTo("Italienisch");
		assertThat(mapper.toApi(englisch).zeugnisbezeichnung).isEqualTo("Englisch");
		assertThat(mapper.toApi(unbekannt).zeugnisbezeichnung).isEmpty();
	}

	@Test
	@DisplayName("applyCreateRequest | überträgt den Create-Request und legt nicht übergebene Wahrheitswerte als false an")
	void applyCreateRequest() {
		final var request = new SchuelerSprachpruefungCreateRequest();
		request.sprache = "IM";
		request.jahrgang = "09";
		request.anspruchsniveauId = Sprachpruefungniveau.EF.daten.id;
		request.pruefungsdatum = "2025-06-15";
		request.istHSUPruefung = true;
		request.referenzniveau = "B2";
		request.note = 3;
		request.zeugnisbezeichnung = "Italienisch";
		final var entity = new DTOSchuelerSprachpruefungen(0L, ID_SCHUELER, "IM");

		mapper.applyCreateRequest(request, entity);

		assertThat(entity)
				.returns(0L, e -> e.ID)
				.returns(ID_SCHUELER, e -> e.Schueler_ID)
				.returns("IM", e -> e.Sprache)
				.returns("09", e -> e.ASDJahrgang)
				.returns(Sprachpruefungniveau.EF, e -> e.Anspruchsniveau)
				.returns("2025-06-15", e -> e.Pruefungsdatum)
				.returns(true, e -> e.IstHSUPruefung)
				.returns(false, e -> e.IstFeststellungspruefung)
				.returns(false, e -> e.KannErstePflichtfremdspracheErsetzen)
				.returns(false, e -> e.KannZweitePflichtfremdspracheErsetzen)
				.returns(false, e -> e.KannWahlpflichtfremdspracheErsetzen)
				.returns(false, e -> e.KannBelegungAlsFortgefuehrteSpracheErlauben)
				.returns("B2", e -> e.Referenzniveau)
				.returns(3, e -> e.NotePruefung)
				.returns("Italienisch", e -> e.Zeugnisbezeichnung);
	}

	@Test
	@DisplayName("patch | übernimmt nur gesetzte Felder, ein gesetztes null leert das Feld")
	void patch() {
		final var entity = createEntity();
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.anspruchsniveauId = JsonNullable.of(Sprachpruefungniveau.ESA.daten.id);
		request.istFeststellungspruefung = JsonNullable.of(true);
		request.referenzniveau = JsonNullable.of(null);
		request.note = JsonNullable.of(4);

		mapper.patch(request, entity);

		assertThat(entity)
				.returns(ID_PRUEFUNG, e -> e.ID)
				.returns("IM", e -> e.Sprache)
				.returns("09", e -> e.ASDJahrgang)
				.returns(Sprachpruefungniveau.ESA, e -> e.Anspruchsniveau)
				.returns(true, e -> e.IstHSUPruefung)
				.returns(true, e -> e.IstFeststellungspruefung)
				.returns(null, e -> e.Referenzniveau)
				.returns(4, e -> e.NotePruefung)
				.returns("Italienisch (HSU)", e -> e.Zeugnisbezeichnung);
	}

	@Test
	@DisplayName("patch | leert das Anspruchsniveau bei einem gesetzten null")
	void patch_anspruchsniveauNull() {
		final var entity = createEntity();
		final var request = new SchuelerSprachpruefungPatchRequest();
		request.anspruchsniveauId = JsonNullable.of(null);

		mapper.patch(request, entity);

		assertThat(entity.Anspruchsniveau).isNull();
	}

	@Test
	@DisplayName("mapAnspruchsniveauPatch | liefert null für einen fehlenden oder nicht gesetzten Wert")
	void mapAnspruchsniveauPatch_ohneWert() {
		assertThat(mapper.mapAnspruchsniveauPatch(null)).isNull();
		assertThat(mapper.mapAnspruchsniveauPatch(JsonNullable.undefined())).isNull();
	}

}
