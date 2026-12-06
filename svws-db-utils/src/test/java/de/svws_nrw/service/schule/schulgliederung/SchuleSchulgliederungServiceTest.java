package de.svws_nrw.service.schule.schulgliederung;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchulformen;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.schule.schulgliederung.SchuleSchulgliederungRepository;
import de.svws_nrw.service.schule.EigeneSchuleService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Teste den SchuleSchulgliederungService")
class SchuleSchulgliederungServiceTest {

	@Mock
	private SchuleSchulgliederungRepository repository;

	@Mock
	private EigeneSchuleService eigeneSchuleService;

	private SchuleSchulgliederungService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	@BeforeAll
	static void setupCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
		service = new SchuleSchulgliederungService(repository, eigeneSchuleService);
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private void schule(final Schulform schulform, final int schuljahr) {
		when(eigeneSchuleService.getSchulform()).thenReturn(schulform);
		when(eigeneSchuleService.getSchuljahr()).thenReturn(schuljahr);
	}

	private static DTOSchulformen entity(final long id, final String sgl) {
		final var dto = new DTOSchulformen(id);
		dto.SGL = sgl;
		dto.DoppelQualifikation = false;
		dto.Sortierung = 1;
		dto.Sichtbar = true;
		return dto;
	}

	@Nested
	@DisplayName("getKatalogEintrag")
	class GetKatalogEintrag {

		@Test
		@DisplayName("Liefert den im Schuljahr gültigen Historieneintrag")
		void gueltigImSchuljahr() {
			assertThat(SchuleSchulgliederungService.getKatalogEintrag(Schulgliederung.A12, 2024).id).isEqualTo(1012001L);
			assertThat(SchuleSchulgliederungService.getKatalogEintrag(Schulgliederung.A12, 2025).id).isEqualTo(1012002L);
		}

		@Test
		@DisplayName("Ist die Schulgliederung im Schuljahr nicht mehr gültig, wird der letzte gültige Historieneintrag geliefert")
		void nichtMehrGueltig() {
			assertThat(SchuleSchulgliederungService.getKatalogEintrag(Schulgliederung.B01, 2025).id).isEqualTo(2001001L);
		}

		@Test
		@DisplayName("Ist die Schulgliederung im Schuljahr noch nicht gültig, wird der früheste Historieneintrag geliefert")
		void nochNichtGueltig() {
			assertThat(SchuleSchulgliederungService.getKatalogEintrag(Schulgliederung.A12, 2010).id).isEqualTo(1012000L);
		}

	}

	@Nested
	@DisplayName("setDatenAusKatalogEintrag")
	class SetDatenAusKatalogEintrag {

		@Test
		@DisplayName("Übernimmt Kürzel, Statistikkürzel, Bezeichnung und BK-Index aus dem Historieneintrag")
		void uebernimmtDaten() {
			final var dto = new DTOSchulformen(1L);
			SchuleSchulgliederungService.setDatenAusKatalogEintrag(dto, "BK", Schulgliederung.A01.daten(2025));
			assertThat(dto.SGL).isEqualTo("A01");
			assertThat(dto.SF_SGL).isEqualTo("BKA01");
			assertThat(dto.Schulform).isEqualTo("Fachklassen (BS; TZ)");
			assertThat(dto.BKIndex).isEqualTo(10);
			assertThat(dto.Schulform2).isEqualTo("A01: Fachklassen (BS; TZ)");
		}

		@Test
		@DisplayName("Kürzt die zusammengesetzte Bezeichnung auf die Spaltenlänge von 100 Zeichen")
		void kuerztSchulform2() {
			final var eintrag = Schulgliederung.A01.daten(2025);
			final var langerEintrag = new de.svws_nrw.asd.data.schule.SchulgliederungKatalogEintrag();
			langerEintrag.kuerzel = eintrag.kuerzel;
			langerEintrag.text = "x".repeat(98);
			final var dto = new DTOSchulformen(1L);
			SchuleSchulgliederungService.setDatenAusKatalogEintrag(dto, "BK", langerEintrag);
			assertThat(dto.Schulform2).hasSize(100).startsWith("A01: ");
		}

	}

	@Nested
	@DisplayName("getAll")
	class GetAll {

		@Test
		@DisplayName("Mappt die Einträge, ermittelt die ID des Historieneintrags zum angegebenen Schuljahr und setzt die Referenzen")
		void getAll() {
			final var a12 = entity(1, "A12");
			a12.DoppelQualifikation = true;
			a12.Sortierung = 5;
			a12.Sichtbar = false;
			final var a01 = entity(2, "A01");
			when(repository.getAll()).thenReturn(List.of(a12, a01));
			when(repository.getReferencedIds(List.of(1L, 2L))).thenReturn(Set.of(2L));

			final var result = SchuleSchulgliederungService.getAll(repository, 2024);

			assertThat(result).hasSize(2);
			assertThat(result.get(0).id).isEqualTo(1L);
			assertThat(result.get(0).idSchulgliederung).isEqualTo(1012001L);
			assertThat(result.get(0).istDoppelqualifikation).isTrue();
			assertThat(result.get(0).sortierung).isEqualTo(5);
			assertThat(result.get(0).istSichtbar).isFalse();
			assertThat(result.get(0).referenziertInAnderenTabellen).isFalse();
			assertThat(result.get(1).idSchulgliederung).isEqualTo(1001000L);
			assertThat(result.get(1).referenziertInAnderenTabellen).isTrue();
		}

		@Test
		@DisplayName("Ein dem Core-Type unbekanntes Kürzel liefert die ID -1")
		void unbekanntesKuerzel() {
			when(repository.getAll()).thenReturn(List.of(entity(1, "XYZ")));
			when(repository.getReferencedIds(List.of(1L))).thenReturn(Set.of());

			assertThat(SchuleSchulgliederungService.getAll(repository, 2025).getFirst().idSchulgliederung).isEqualTo(-1L);
		}

		@Test
		@DisplayName("Fehlende Werte werden mit den Standardwerten der Tabelle belegt")
		void standardwerte() {
			final var dto = new DTOSchulformen(1L);
			dto.SGL = "GY9";
			when(repository.getAll()).thenReturn(List.of(dto));
			when(repository.getReferencedIds(List.of(1L))).thenReturn(Set.of());

			final var result = SchuleSchulgliederungService.getAll(repository, 2025).getFirst();
			assertThat(result.sortierung).isEqualTo(32000);
			assertThat(result.istSichtbar).isTrue();
			assertThat(result.istDoppelqualifikation).isFalse();
		}

	}

	@Nested
	@DisplayName("create")
	class Create {

		private SchuleSchulgliederungCreateRequest request(final long idSchulgliederung) {
			final var request = new SchuleSchulgliederungCreateRequest();
			request.idSchulgliederung = idSchulgliederung;
			return request;
		}

		@Test
		@DisplayName("Legt die Schulgliederung mit den Daten des Historieneintrags an")
		void create() {
			schule(Schulform.BK, 2025);
			when(repository.existsByKuerzel("A12")).thenReturn(false);
			when(repository.getNextID()).thenReturn(7L);
			when(repository.create(any(DTOSchulformen.class))).thenAnswer(inv -> inv.getArgument(0));
			when(repository.getReferencedIds(List.of(7L))).thenReturn(Set.of());
			final var request = request(1012002L);
			request.istDoppelqualifikation = true;
			request.sortierung = 3;
			request.istSichtbar = false;

			final var result = service.create(request);

			final var captor = ArgumentCaptor.forClass(DTOSchulformen.class);
			verify(repository).create(captor.capture());
			final var dto = captor.getValue();
			assertThat(dto.ID).isEqualTo(7L);
			assertThat(dto.SGL).isEqualTo("A12");
			assertThat(dto.SF_SGL).isEqualTo("BKA12");
			assertThat(dto.DoppelQualifikation).isTrue();
			assertThat(dto.Sortierung).isEqualTo(3);
			assertThat(dto.Sichtbar).isFalse();
			assertThat(result.id).isEqualTo(7L);
			assertThat(result.idSchulgliederung).isEqualTo(1012002L);
		}

		@Test
		@DisplayName("Ohne Angaben werden Sortierung 32000, sichtbar und keine Doppelqualifikation gesetzt")
		void createStandardwerte() {
			schule(Schulform.GY, 2025);
			when(repository.create(any(DTOSchulformen.class))).thenAnswer(inv -> inv.getArgument(0));
			when(repository.getReferencedIds(anyList())).thenReturn(Set.of());

			final var result = service.create(request(60003000L));

			assertThat(result.sortierung).isEqualTo(32000);
			assertThat(result.istSichtbar).isTrue();
			assertThat(result.istDoppelqualifikation).isFalse();
		}

		@Test
		@DisplayName("Eine unbekannte ID des Core-Types wird abgelehnt")
		void unbekannteId() {
			schule(Schulform.BK, 2025);
			assertThatException().isThrownBy(() -> service.create(request(123L)))
					.isInstanceOf(ApiOperationException.class)
					.satisfies(e -> assertThat(((ApiOperationException) e).getStatus()).isEqualTo(Response.Status.BAD_REQUEST));
			verify(repository, never()).create(any(DTOSchulformen.class));
		}

		@Test
		@DisplayName("Eine Schulgliederung einer anderen Schulform wird abgelehnt")
		void andereSchulform() {
			schule(Schulform.GY, 2025);
			assertThatException().isThrownBy(() -> service.create(request(1001000L)))
					.isInstanceOf(ApiOperationException.class);
			verify(repository, never()).create(any(DTOSchulformen.class));
		}

		@Test
		@DisplayName("Ein im Schuljahr der Schule nicht gültiger Historieneintrag wird abgelehnt")
		void nichtGueltigImSchuljahr() {
			schule(Schulform.BK, 2025);
			assertThatException().isThrownBy(() -> service.create(request(1012001L)))
					.isInstanceOf(ApiOperationException.class);
			verify(repository, never()).create(any(DTOSchulformen.class));
		}

		@Test
		@DisplayName("Eine bereits vorhandene Schulgliederung wird abgelehnt")
		void bereitsVorhanden() {
			schule(Schulform.BK, 2025);
			when(repository.existsByKuerzel("A01")).thenReturn(true);
			assertThatException().isThrownBy(() -> service.create(request(1001000L)))
					.isInstanceOf(ApiOperationException.class);
			verify(repository, never()).create(any(DTOSchulformen.class));
		}

		@Test
		@DisplayName("Die Doppelqualifikation wird außerhalb von BK und SB abgelehnt")
		void doppelqualifikationNurBkSb() {
			schule(Schulform.GY, 2025);
			final var request = request(60003000L);
			request.istDoppelqualifikation = true;
			assertThatException().isThrownBy(() -> service.create(request))
					.isInstanceOf(ApiOperationException.class);
			verify(repository, never()).create(any(DTOSchulformen.class));
		}

		@Test
		@DisplayName("Die Doppelqualifikation ist an einer Schule der Schulform SB zulässig")
		void doppelqualifikationSb() {
			schule(Schulform.SB, 2025);
			when(repository.create(any(DTOSchulformen.class))).thenAnswer(inv -> inv.getArgument(0));
			when(repository.getReferencedIds(anyList())).thenReturn(Set.of());
			final var request = request(1001000L);
			request.istDoppelqualifikation = true;

			assertThat(service.create(request).istDoppelqualifikation).isTrue();
		}

	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("Ändert Doppelqualifikation, Sortierung und Sichtbarkeit")
		void patch() {
			schule(Schulform.BK, 2025);
			final var dto = entity(1, "A01");
			when(repository.findById(1L)).thenReturn(Optional.of(dto));
			when(repository.getReferencedIds(List.of(1L))).thenReturn(Set.of());
			final var patch = new SchuleSchulgliederungPatchRequest();
			patch.istDoppelqualifikation = JsonNullable.of(true);
			patch.sortierung = JsonNullable.of(4);
			patch.istSichtbar = JsonNullable.of(false);

			final var result = service.patch(1L, patch);

			assertThat(dto.DoppelQualifikation).isTrue();
			assertThat(dto.Sortierung).isEqualTo(4);
			assertThat(dto.Sichtbar).isFalse();
			assertThat(dto.SGL).isEqualTo("A01");
			assertThat(result.istDoppelqualifikation).isTrue();
		}

		@Test
		@DisplayName("Nicht gesetzte Felder bleiben unverändert")
		void patchTeilweise() {
			schule(Schulform.BK, 2025);
			final var dto = entity(1, "A01");
			when(repository.findById(1L)).thenReturn(Optional.of(dto));
			when(repository.getReferencedIds(List.of(1L))).thenReturn(Set.of());
			final var patch = new SchuleSchulgliederungPatchRequest();
			patch.sortierung = JsonNullable.of(9);

			service.patch(1L, patch);

			assertThat(dto.Sortierung).isEqualTo(9);
			assertThat(dto.Sichtbar).isTrue();
			assertThat(dto.DoppelQualifikation).isFalse();
		}

		@Test
		@DisplayName("Die Doppelqualifikation kann außerhalb von BK und SB nicht gesetzt werden")
		void doppelqualifikationNurBkSb() {
			schule(Schulform.GY, 2025);
			when(repository.findById(1L)).thenReturn(Optional.of(entity(1, "GY9")));
			final var patch = new SchuleSchulgliederungPatchRequest();
			patch.istDoppelqualifikation = JsonNullable.of(true);

			assertThatException().isThrownBy(() -> service.patch(1L, patch))
					.isInstanceOf(ApiOperationException.class)
					.satisfies(e -> assertThat(((ApiOperationException) e).getStatus()).isEqualTo(Response.Status.BAD_REQUEST));
		}

		@Test
		@DisplayName("Eine unbekannte ID führt zu NOT_FOUND")
		void nichtGefunden() {
			schule(Schulform.BK, 2025);
			when(repository.findById(1L)).thenReturn(Optional.empty());

			assertThatException().isThrownBy(() -> service.patch(1L, new SchuleSchulgliederungPatchRequest()))
					.isInstanceOf(ApiOperationException.class)
					.satisfies(e -> assertThat(((ApiOperationException) e).getStatus()).isEqualTo(Response.Status.NOT_FOUND));
		}

	}

	@Nested
	@DisplayName("deleteMultiple")
	class DeleteMultiple {

		@Test
		@DisplayName("Null wird mit BAD_REQUEST abgelehnt")
		void nullIds() {
			assertThatException().isThrownBy(() -> service.deleteMultiple(null))
					.isInstanceOf(ApiOperationException.class)
					.satisfies(e -> assertThat(((ApiOperationException) e).getStatus()).isEqualTo(Response.Status.BAD_REQUEST));
		}

		@Test
		@DisplayName("Eine leere Liste liefert eine leere Antwort")
		void leereListe() {
			assertThat(service.deleteMultiple(List.of())).isEmpty();
			verify(repository, never()).delete(anyList());
		}

		@Test
		@DisplayName("Löscht nicht referenzierte Einträge und markiert referenzierte als Fehler")
		void loeschtUnreferenzierte() {
			final var a = entity(1, "A01");
			final var b = entity(2, "A12");
			final var c = entity(3, "B01");
			when(repository.getAll()).thenReturn(List.of(a, b, c));
			when(repository.getReferencedIds(List.of(1L, 2L))).thenReturn(Set.of(2L));
			when(repository.findListByIds(List.of(1L, 2L))).thenReturn(List.of(a, b));
			when(repository.delete(List.of(a))).thenReturn(List.of(a));

			final List<LongIdOperationResponse> result = service.deleteMultiple(List.of(1L, 2L, 1L));

			assertThat(result).hasSize(2);
			assertThat(result.get(0).id).isEqualTo(1L);
			assertThat(result.get(0).success).isTrue();
			assertThat(result.get(1).id).isEqualTo(2L);
			assertThat(result.get(1).success).isFalse();
		}

		@Test
		@DisplayName("Die letzte Schulgliederung der Schule kann nicht gelöscht werden")
		void letzteGliederung() {
			final var a = entity(1, "A01");
			final var b = entity(2, "A12");
			when(repository.getAll()).thenReturn(List.of(a, b));
			when(repository.getReferencedIds(List.of(1L, 2L))).thenReturn(Set.of());

			assertThatException().isThrownBy(() -> service.deleteMultiple(List.of(1L, 2L)))
					.isInstanceOf(ApiOperationException.class)
					.satisfies(e -> assertThat(((ApiOperationException) e).getStatus()).isEqualTo(Response.Status.BAD_REQUEST));
			verify(repository, never()).delete(anyList());
		}

		@Test
		@DisplayName("Bleibt eine referenzierte Schulgliederung erhalten, ist das Löschen der übrigen zulässig")
		void referenzierteBleibt() {
			final var a = entity(1, "A01");
			final var b = entity(2, "A12");
			when(repository.getAll()).thenReturn(List.of(a, b));
			when(repository.getReferencedIds(List.of(1L, 2L))).thenReturn(Set.of(2L));
			when(repository.findListByIds(List.of(1L, 2L))).thenReturn(List.of(a, b));
			when(repository.delete(List.of(a))).thenReturn(List.of(a));

			final var result = service.deleteMultiple(List.of(1L, 2L));

			assertThat(result).extracting(r -> r.success).containsExactly(true, false);
		}

	}

}
