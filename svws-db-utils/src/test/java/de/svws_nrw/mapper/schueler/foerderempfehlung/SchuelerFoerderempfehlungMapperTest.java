package de.svws_nrw.mapper.schueler.foerderempfehlung;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerFoerderempfehlung;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungCreateRequest;
import de.svws_nrw.service.schueler.foerderempfehlung.SchuelerFoerderempfehlungPatchRequest;

/**
 * Tests für den {@link SchuelerFoerderempfehlungMapper}.
 */
@DisplayName("SchuelerFoerderempfehlungMapper")
class SchuelerFoerderempfehlungMapperTest {

	private static final String GUID = "guid-1";
	private static final String DATUM_ANGELEGT = "2026-11-26";

	private final SchuelerFoerderempfehlungMapper mapper = SchuelerFoerderempfehlungMapper.INSTANCE;

	private static DTOSchuelerFoerderempfehlung createEntity() {
		final var entity = new DTOSchuelerFoerderempfehlung(GUID, DATUM_ANGELEGT);
		entity.idLernabschnitt = 7L;
		entity.idKlasse = 3L;
		entity.idLehrer = 5L;
		entity.datumAenderungSchild = "2026-11-27 10:00:00";
		entity.datumAenderungSchildWeb = "2026-11-28 11:00:00";
		entity.diagnoseKompetenzenInhaltlichProzessbezogen = "Diagnose IP";
		entity.diagnoseKompetenzenMethodisch = "Diagnose M";
		entity.diagnoseLernUndArbeitsverhalten = "Diagnose LA";
		entity.massnahmeKompetenzenInhaltlichProzessbezogen = "Maßnahme IP";
		entity.massnahmeKompetenzenMethodische = "Maßnahme M";
		entity.massnahmeLernArbeitsverhalten = "Maßnahme LA";
		entity.verantwortlichkeitEltern = "Eltern";
		entity.verantwortlichkeitSchueler = "Schüler";
		entity.datumUmsetzungVon = "2026-12-01";
		entity.datumUmsetzungBis = "2027-01-31";
		entity.datumUeberpruefung = "2027-02-15";
		entity.datumNaechstesBeratungsgespraech = "2027-03-01";
		entity.eingabeFertig = true;
		entity.faecher = "D,M";
		entity.abgeschlossen = true;
		return entity;
	}

	private static SchuelerFoerderempfehlungCreateRequest createRequest() {
		final var request = new SchuelerFoerderempfehlungCreateRequest();
		request.idLernabschnitt = 7L;
		request.idLehrer = 5L;
		request.datumAngelegt = DATUM_ANGELEGT;
		request.diagnoseKompetenzenInhaltlichProzessbezogen = "Diagnose IP";
		request.diagnoseKompetenzenMethodisch = "Diagnose M";
		request.diagnoseLernUndArbeitsverhalten = "Diagnose LA";
		request.massnahmeKompetenzenInhaltlichProzessbezogen = "Maßnahme IP";
		request.massnahmeKompetenzenMethodische = "Maßnahme M";
		request.massnahmeLernArbeitsverhalten = "Maßnahme LA";
		request.verantwortlichkeitEltern = "Eltern";
		request.verantwortlichkeitSchueler = "Schüler";
		request.datumUmsetzungVon = "2026-12-01";
		request.datumUmsetzungBis = "2027-01-31";
		request.datumUeberpruefung = "2027-02-15";
		request.datumNaechstesBeratungsgespraech = "2027-03-01";
		request.eingabeFertig = true;
		request.faecher = "D,M";
		request.abgeschlossen = true;
		return request;
	}

	@Nested
	@DisplayName("toApi")
	class ToApi {

		@Test
		@DisplayName("Mappt alle Felder der API")
		void toApi_mapptAlleFelder() {
			final var result = mapper.toApi(createEntity());

			assertThat(result)
					.hasFieldOrPropertyWithValue("guid", GUID)
					.hasFieldOrPropertyWithValue("idLernabschnitt", 7L)
					.hasFieldOrPropertyWithValue("idLehrer", 5L)
					.hasFieldOrPropertyWithValue("datumAngelegt", DATUM_ANGELEGT)
					.hasFieldOrPropertyWithValue("diagnoseKompetenzenInhaltlichProzessbezogen", "Diagnose IP")
					.hasFieldOrPropertyWithValue("diagnoseKompetenzenMethodisch", "Diagnose M")
					.hasFieldOrPropertyWithValue("diagnoseLernUndArbeitsverhalten", "Diagnose LA")
					.hasFieldOrPropertyWithValue("massnahmeKompetenzenInhaltlichProzessbezogen", "Maßnahme IP")
					.hasFieldOrPropertyWithValue("massnahmeKompetenzenMethodische", "Maßnahme M")
					.hasFieldOrPropertyWithValue("massnahmeLernArbeitsverhalten", "Maßnahme LA")
					.hasFieldOrPropertyWithValue("verantwortlichkeitEltern", "Eltern")
					.hasFieldOrPropertyWithValue("verantwortlichkeitSchueler", "Schüler")
					.hasFieldOrPropertyWithValue("datumUmsetzungVon", "2026-12-01")
					.hasFieldOrPropertyWithValue("datumUmsetzungBis", "2027-01-31")
					.hasFieldOrPropertyWithValue("datumUeberpruefung", "2027-02-15")
					.hasFieldOrPropertyWithValue("datumNaechstesBeratungsgespraech", "2027-03-01")
					.hasFieldOrPropertyWithValue("eingabeFertig", true)
					.hasFieldOrPropertyWithValue("faecher", "D,M")
					.hasFieldOrPropertyWithValue("abgeschlossen", true);
		}

		@Test
		@DisplayName("Reicht leere Werte als null durch und mappt fehlende Booleans als false")
		void toApi_leereWerte() {
			final var entity = new DTOSchuelerFoerderempfehlung(GUID, DATUM_ANGELEGT);

			final var result = mapper.toApi(entity);

			assertThat(result)
					.hasFieldOrPropertyWithValue("idLernabschnitt", null)
					.hasFieldOrPropertyWithValue("idLehrer", null)
					.hasFieldOrPropertyWithValue("diagnoseKompetenzenInhaltlichProzessbezogen", null)
					.hasFieldOrPropertyWithValue("faecher", null)
					.hasFieldOrPropertyWithValue("datumUmsetzungVon", null)
					.hasFieldOrPropertyWithValue("eingabeFertig", false)
					.hasFieldOrPropertyWithValue("abgeschlossen", false);
		}

		@Test
		@DisplayName("Gibt null zurück bei null")
		void toApi_null() {
			assertThat(mapper.toApi(null)).isNull();
		}

	}

	@Nested
	@DisplayName("toDomain")
	class ToDomain {

		@Test
		@DisplayName("Übernimmt die GUID und alle Felder des Requests")
		void toDomain_mapptAlleFelder() {
			final var result = mapper.toDomain(GUID, createRequest());

			assertThat(result)
					.hasFieldOrPropertyWithValue("guid", GUID)
					.hasFieldOrPropertyWithValue("idLernabschnitt", 7L)
					.hasFieldOrPropertyWithValue("idLehrer", 5L)
					.hasFieldOrPropertyWithValue("datumAngelegt", DATUM_ANGELEGT)
					.hasFieldOrPropertyWithValue("diagnoseKompetenzenInhaltlichProzessbezogen", "Diagnose IP")
					.hasFieldOrPropertyWithValue("diagnoseKompetenzenMethodisch", "Diagnose M")
					.hasFieldOrPropertyWithValue("diagnoseLernUndArbeitsverhalten", "Diagnose LA")
					.hasFieldOrPropertyWithValue("massnahmeKompetenzenInhaltlichProzessbezogen", "Maßnahme IP")
					.hasFieldOrPropertyWithValue("massnahmeKompetenzenMethodische", "Maßnahme M")
					.hasFieldOrPropertyWithValue("massnahmeLernArbeitsverhalten", "Maßnahme LA")
					.hasFieldOrPropertyWithValue("verantwortlichkeitEltern", "Eltern")
					.hasFieldOrPropertyWithValue("verantwortlichkeitSchueler", "Schüler")
					.hasFieldOrPropertyWithValue("datumUmsetzungVon", "2026-12-01")
					.hasFieldOrPropertyWithValue("datumUmsetzungBis", "2027-01-31")
					.hasFieldOrPropertyWithValue("datumUeberpruefung", "2027-02-15")
					.hasFieldOrPropertyWithValue("datumNaechstesBeratungsgespraech", "2027-03-01")
					.hasFieldOrPropertyWithValue("eingabeFertig", true)
					.hasFieldOrPropertyWithValue("faecher", "D,M")
					.hasFieldOrPropertyWithValue("abgeschlossen", true);
		}

		@Test
		@DisplayName("Lässt Klasse und Änderungsdaten leer")
		void toDomain_nichtGenutzteSpaltenBleibenLeer() {
			final var result = mapper.toDomain(GUID, createRequest());

			assertThat(result)
					.hasFieldOrPropertyWithValue("idKlasse", null)
					.hasFieldOrPropertyWithValue("datumAenderungSchild", null)
					.hasFieldOrPropertyWithValue("datumAenderungSchildWeb", null);
		}

	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("Aktualisiert alle gesetzten Felder")
		void patch_aktualisiertAlleFelder() {
			final var request = new SchuelerFoerderempfehlungPatchRequest();
			request.idLehrer = JsonNullable.of(9L);
			request.diagnoseKompetenzenInhaltlichProzessbezogen = JsonNullable.of("Neu IP");
			request.diagnoseKompetenzenMethodisch = JsonNullable.of("Neu M");
			request.diagnoseLernUndArbeitsverhalten = JsonNullable.of("Neu LA");
			request.massnahmeKompetenzenInhaltlichProzessbezogen = JsonNullable.of("Neue Maßnahme IP");
			request.massnahmeKompetenzenMethodische = JsonNullable.of("Neue Maßnahme M");
			request.massnahmeLernArbeitsverhalten = JsonNullable.of("Neue Maßnahme LA");
			request.verantwortlichkeitEltern = JsonNullable.of("Neu Eltern");
			request.verantwortlichkeitSchueler = JsonNullable.of("Neu Schüler");
			request.datumUmsetzungVon = JsonNullable.of("2027-04-01");
			request.datumUmsetzungBis = JsonNullable.of("2027-05-31");
			request.datumUeberpruefung = JsonNullable.of("2027-06-15");
			request.datumNaechstesBeratungsgespraech = JsonNullable.of("2027-07-01");
			request.eingabeFertig = JsonNullable.of(false);
			request.faecher = JsonNullable.of("E");
			request.abgeschlossen = JsonNullable.of(false);
			final var entity = createEntity();

			mapper.patch(request, entity);

			assertThat(entity)
					.hasFieldOrPropertyWithValue("idLehrer", 9L)
					.hasFieldOrPropertyWithValue("diagnoseKompetenzenInhaltlichProzessbezogen", "Neu IP")
					.hasFieldOrPropertyWithValue("diagnoseKompetenzenMethodisch", "Neu M")
					.hasFieldOrPropertyWithValue("diagnoseLernUndArbeitsverhalten", "Neu LA")
					.hasFieldOrPropertyWithValue("massnahmeKompetenzenInhaltlichProzessbezogen", "Neue Maßnahme IP")
					.hasFieldOrPropertyWithValue("massnahmeKompetenzenMethodische", "Neue Maßnahme M")
					.hasFieldOrPropertyWithValue("massnahmeLernArbeitsverhalten", "Neue Maßnahme LA")
					.hasFieldOrPropertyWithValue("verantwortlichkeitEltern", "Neu Eltern")
					.hasFieldOrPropertyWithValue("verantwortlichkeitSchueler", "Neu Schüler")
					.hasFieldOrPropertyWithValue("datumUmsetzungVon", "2027-04-01")
					.hasFieldOrPropertyWithValue("datumUmsetzungBis", "2027-05-31")
					.hasFieldOrPropertyWithValue("datumUeberpruefung", "2027-06-15")
					.hasFieldOrPropertyWithValue("datumNaechstesBeratungsgespraech", "2027-07-01")
					.hasFieldOrPropertyWithValue("eingabeFertig", false)
					.hasFieldOrPropertyWithValue("faecher", "E")
					.hasFieldOrPropertyWithValue("abgeschlossen", false);
		}

		@Test
		@DisplayName("Lässt nicht gesetzte Felder unverändert")
		void patch_laesstUndefinierteFelderUnveraendert() {
			final var entity = createEntity();

			mapper.patch(new SchuelerFoerderempfehlungPatchRequest(), entity);

			assertThat(entity)
					.usingRecursiveComparison()
					.isEqualTo(createEntity());
		}

		@Test
		@DisplayName("Übernimmt ein explizites null bei Lehrer und Freitext")
		void patch_uebernimmtExplizitesNull() {
			final var request = new SchuelerFoerderempfehlungPatchRequest();
			request.idLehrer = JsonNullable.of(null);
			request.verantwortlichkeitEltern = JsonNullable.of(null);
			request.datumUeberpruefung = JsonNullable.of(null);
			final var entity = createEntity();

			mapper.patch(request, entity);

			assertThat(entity)
					.hasFieldOrPropertyWithValue("idLehrer", null)
					.hasFieldOrPropertyWithValue("verantwortlichkeitEltern", null)
					.hasFieldOrPropertyWithValue("datumUeberpruefung", null)
					.hasFieldOrPropertyWithValue("faecher", "D,M");
		}

		@Test
		@DisplayName("Verändert GUID, Lernabschnitt, Anlegedatum, Klasse und Änderungsdaten nicht")
		void patch_nichtPatchbareFelderBleibenUnveraendert() {
			final var request = new SchuelerFoerderempfehlungPatchRequest();
			request.faecher = JsonNullable.of("E");
			final var entity = createEntity();

			mapper.patch(request, entity);

			assertThat(entity)
					.hasFieldOrPropertyWithValue("guid", GUID)
					.hasFieldOrPropertyWithValue("idLernabschnitt", 7L)
					.hasFieldOrPropertyWithValue("datumAngelegt", DATUM_ANGELEGT)
					.hasFieldOrPropertyWithValue("idKlasse", 3L)
					.hasFieldOrPropertyWithValue("datumAenderungSchild", "2026-11-27 10:00:00")
					.hasFieldOrPropertyWithValue("datumAenderungSchildWeb", "2026-11-28 11:00:00");
		}

		@Test
		@DisplayName("Tut nichts bei null-Request")
		void patch_nullRequest() {
			final var entity = createEntity();

			mapper.patch(null, entity);

			assertThat(entity)
					.usingRecursiveComparison()
					.isEqualTo(createEntity());
		}

	}

}
