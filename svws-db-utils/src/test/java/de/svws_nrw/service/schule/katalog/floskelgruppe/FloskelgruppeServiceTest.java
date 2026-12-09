package de.svws_nrw.service.schule.katalog.floskelgruppe;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Floskelgruppe;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.katalog.DTOFloskelgruppen;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.floskelgruppe.FloskelgruppeMapper;
import de.svws_nrw.repo.schule.kataloge.floskelgruppe.FloskelgruppeRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FloskelgruppeServiceTest {

	private static final long VALID_FLOSKELGRUPPENART_ID = 0L;
	private static final long INVALID_FLOSKELGRUPPENART_ID = 9999L;

	@Mock
	private FloskelgruppeRepository repository;

	@Mock
	private FloskelgruppeMapper mapper;

	private FloskelgruppeService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	private DTOFloskelgruppen entity;
	private Floskelgruppe apiModel;

	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	@BeforeEach
	void setUp() {
		entity = new DTOFloskelgruppen(1L, "ALLG", "Allgemeine Floskeln");
		apiModel = new Floskelgruppe();
		apiModel.id = 1L;

		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
		transactionSupport.when(() -> TransactionSupport.transactional(any(Runnable.class)))
				.thenAnswer(invocation -> {
					invocation.getArgument(0, Runnable.class).run();
					return null;
				});

		service = new FloskelgruppeService(repository, mapper);
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static FloskelgruppeCreateRequest createRequest(final Long idFloskelgruppenart) {
		final var dto = new FloskelgruppeCreateRequest();
		dto.kuerzel = "ALLG";
		dto.bezeichnung = "Allgemeine Floskeln";
		dto.idFloskelgruppenart = idFloskelgruppenart;
		return dto;
	}

	@Nested
	@DisplayName("getAll")
	class GetAll {

		@Test
		@DisplayName("getAll | leere Liste")
		void getAll_empty() {
			when(repository.getAll()).thenReturn(List.of());
			when(repository.getReferencedIds(List.of())).thenReturn(Set.of());

			assertThat(service.getAll()).isEmpty();
		}

		@Test
		@DisplayName("getAll | sortiert nach ID und setzt referenziertInAnderenTabellen")
		void getAll() {
			final var entity2 = new DTOFloskelgruppen(2L, "BEM", "Bemerkungen");
			final var apiModel2 = new Floskelgruppe();
			apiModel2.id = 2L;

			when(repository.getAll()).thenReturn(List.of(entity2, entity));
			when(repository.getReferencedIds(List.of(2L, 1L))).thenReturn(Set.of(2L));
			when(mapper.toApi(entity)).thenReturn(apiModel);
			when(mapper.toApi(entity2)).thenReturn(apiModel2);

			assertThat(service.getAll())
					.containsExactly(apiModel, apiModel2)
					.extracting(f -> f.referenziertInAnderenTabellen)
					.containsExactly(false, true);
		}

	}

	@Nested
	@DisplayName("create")
	class Create {

		@Test
		@DisplayName("create | legt die Floskelgruppe an")
		void create() {
			final var dto = createRequest(VALID_FLOSKELGRUPPENART_ID);
			when(mapper.toDomain(dto)).thenReturn(entity);
			when(repository.create(entity)).thenReturn(entity);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.create(dto)).isEqualTo(apiModel);
		}

		@Test
		@DisplayName("create | ohne Floskelgruppenart")
		void create_withoutFloskelgruppenart() {
			final var dto = createRequest(null);
			when(mapper.toDomain(dto)).thenReturn(entity);
			when(repository.create(entity)).thenReturn(entity);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.create(dto)).isEqualTo(apiModel);
		}

		@Test
		@DisplayName("create | BAD_REQUEST bei vergebenem Kürzel")
		void create_kuerzelExists() {
			final var dto = createRequest(null);
			when(repository.kuerzelIsAlreadyUsedCreate("ALLG")).thenReturn(true);

			assertThatException()
					.isThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Das Kürzel ALLG ist bereits vorhanden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verify(repository, never()).create(any(DTOFloskelgruppen.class));
		}

		@Test
		@DisplayName("create | BAD_REQUEST bei vergebener Bezeichnung")
		void create_bezeichnungExists() {
			final var dto = createRequest(null);
			when(repository.bezeichnungIsAlreadyUsedCreate("Allgemeine Floskeln")).thenReturn(true);

			assertThatException()
					.isThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Die Bezeichnung Allgemeine Floskeln ist bereits vorhanden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verify(repository, never()).create(any(DTOFloskelgruppen.class));
		}

		@Test
		@DisplayName("create | NOT_FOUND bei unbekannter Floskelgruppenart")
		void create_floskelgruppenartNotFound() {
			final var dto = createRequest(INVALID_FLOSKELGRUPPENART_ID);

			assertThatException()
					.isThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Es wurde keine Floskelgruppenart zur ID 9999 gefunden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);

			verify(repository, never()).create(any(DTOFloskelgruppen.class));
		}

	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("patch | aktualisiert die Floskelgruppe und prüft alle gesendeten Felder")
		void patch() {
			final var dto = new FloskelgruppePatchRequest();
			dto.kuerzel = JsonNullable.of("BEM");
			dto.bezeichnung = JsonNullable.of("Bemerkungen");
			dto.idFloskelgruppenart = JsonNullable.of(VALID_FLOSKELGRUPPENART_ID);
			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(1L, dto)).isEqualTo(apiModel);

			verify(repository).kuerzelIsAlreadyUsedPatch("BEM", 1L);
			verify(repository).bezeichnungIsAlreadyUsedPatch("Bemerkungen", 1L);
			verify(mapper).patch(dto, entity);
		}

		@Test
		@DisplayName("patch | leerer Patch ändert nichts und prüft nichts")
		void patch_empty() {
			final var dto = new FloskelgruppePatchRequest();
			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(1L, dto)).isEqualTo(apiModel);

			verify(repository, never()).kuerzelIsAlreadyUsedPatch(any(), anyLong());
			verify(repository, never()).bezeichnungIsAlreadyUsedPatch(any(), anyLong());
			verify(mapper).patch(dto, entity);
		}

		@Test
		@DisplayName("patch | null entfernt die Floskelgruppenart ohne Prüfung")
		void patch_clearsFloskelgruppenart() {
			final var dto = new FloskelgruppePatchRequest();
			dto.idFloskelgruppenart = JsonNullable.of(null);
			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(1L, dto)).isEqualTo(apiModel);

			verify(mapper).patch(dto, entity);
		}

		@Test
		@DisplayName("patch | setzt referenziertInAnderenTabellen bei referenzierter Floskelgruppe")
		void patch_referencedFloskelgruppe_setsReferenceFlag() {
			final var dto = new FloskelgruppePatchRequest();
			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(repository.getReferencedIds(List.of(1L))).thenReturn(Set.of(1L));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(1L, dto))
					.isEqualTo(apiModel)
					.extracting(f -> f.referenziertInAnderenTabellen)
					.isEqualTo(true);
		}

		@Test
		@DisplayName("patch | BAD_REQUEST bei vergebenem Kürzel")
		void patch_kuerzelExists() {
			final var dto = new FloskelgruppePatchRequest();
			dto.kuerzel = JsonNullable.of("BEM");
			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(repository.kuerzelIsAlreadyUsedPatch("BEM", 1L)).thenReturn(true);

			assertThatException()
					.isThrownBy(() -> service.patch(1L, dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Das Kürzel BEM ist bereits vorhanden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("patch | BAD_REQUEST bei vergebener Bezeichnung")
		void patch_bezeichnungExists() {
			final var dto = new FloskelgruppePatchRequest();
			dto.bezeichnung = JsonNullable.of("Bemerkungen");
			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(repository.bezeichnungIsAlreadyUsedPatch("Bemerkungen", 1L)).thenReturn(true);

			assertThatException()
					.isThrownBy(() -> service.patch(1L, dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Die Bezeichnung Bemerkungen ist bereits vorhanden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("patch | NOT_FOUND bei unbekannter Floskelgruppenart")
		void patch_floskelgruppenartNotFound() {
			final var dto = new FloskelgruppePatchRequest();
			dto.idFloskelgruppenart = JsonNullable.of(INVALID_FLOSKELGRUPPENART_ID);
			when(repository.findById(1L)).thenReturn(Optional.of(entity));

			assertThatException()
					.isThrownBy(() -> service.patch(1L, dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Es wurde keine Floskelgruppenart zur ID 9999 gefunden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);

			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("patch | NOT_FOUND bei unbekannter ID")
		void patch_unknownId() {
			final var dto = new FloskelgruppePatchRequest();
			when(repository.findById(99L)).thenReturn(Optional.empty());

			assertThatException()
					.isThrownBy(() -> service.patch(99L, dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Die Floskelgruppe mit der ID 99 wurde nicht gefunden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);

			verifyNoInteractions(mapper);
		}

	}

	@Nested
	@DisplayName("delete")
	class Delete {

		@Test
		@DisplayName("delete | löscht ohne Referenzprüfung")
		void delete() {
			final var ids = List.of(1L);
			final var response = new LongIdOperationResponse();

			try (MockedStatic<BulkDeleteUtils> bulkDeleteUtils = mockStatic(BulkDeleteUtils.class)) {
				bulkDeleteUtils.when(() -> BulkDeleteUtils.delete(
								eq(ids), eq(repository), any(), eq("Floskelgruppe"), eq(BulkDeleteUtils.LONG_ID)))
						.thenReturn(List.of(response));

				assertThat(service.delete(ids)).containsExactly(response);
			}
		}

		@Test
		@DisplayName("delete | BAD_REQUEST ohne IDs")
		void delete_withoutIds() {
			assertThatException()
					.isThrownBy(() -> service.delete(null))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Die Liste der zu löschenden IDs darf nicht null sein und keine null-Werte enthalten.")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verifyNoInteractions(repository);
		}

	}

}
