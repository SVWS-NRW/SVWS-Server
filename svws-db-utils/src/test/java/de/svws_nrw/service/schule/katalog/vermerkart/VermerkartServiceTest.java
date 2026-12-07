package de.svws_nrw.service.schule.katalog.vermerkart;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.VermerkartEintrag;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.katalog.DTOVermerkArt;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.vermerkart.VermerkartMapper;
import de.svws_nrw.repo.schule.kataloge.vermerkart.VermerkartRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.AfterEach;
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
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VermerkartServiceTest {

	@Mock
	private VermerkartRepository repository;

	@Mock
	private VermerkartMapper mapper;

	private VermerkartService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	private DTOVermerkArt entity;
	private VermerkartEintrag apiModel;

	@BeforeEach
	void setUp() {
		entity = new DTOVermerkArt(1L, "OGS");
		apiModel = new VermerkartEintrag();
		apiModel.id = 1L;

		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
		transactionSupport.when(() -> TransactionSupport.transactional(any(Runnable.class)))
				.thenAnswer(invocation -> {
					invocation.getArgument(0, Runnable.class).run();
					return null;
				});

		service = new VermerkartService(repository, mapper);
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static VermerkartCreateRequest createRequest() {
		final var dto = new VermerkartCreateRequest();
		dto.bezeichnung = "OGS";
		return dto;
	}

	private static VermerkartPatchRequest patchRequest(final String bezeichnung) {
		final var dto = new VermerkartPatchRequest();
		dto.bezeichnung = JsonNullable.of(bezeichnung);
		return dto;
	}

	@Nested
	@DisplayName("getAll")
	class GetAll {

		@Test
		@DisplayName("getAll | leere Liste")
		void getAll_leer() {
			when(repository.getAll()).thenReturn(List.of());
			when(repository.getReferencedIds(List.of())).thenReturn(Set.of());

			assertThat(service.getAll()).isEmpty();
		}

		@Test
		@DisplayName("getAll | sortiert nach ID und setzt referenziertInAnderenTabellen")
		void getAll() {
			final var entity2 = new DTOVermerkArt(2L, "Betreuung");
			final var apiModel2 = new VermerkartEintrag();
			apiModel2.id = 2L;

			when(repository.getAll()).thenReturn(List.of(entity2, entity));
			when(repository.getReferencedIds(List.of(2L, 1L))).thenReturn(Set.of(2L));
			when(mapper.toApi(entity)).thenReturn(apiModel);
			when(mapper.toApi(entity2)).thenReturn(apiModel2);

			assertThat(service.getAll())
					.containsExactly(apiModel, apiModel2)
					.extracting(v -> v.referenziertInAnderenTabellen)
					.containsExactly(false, true);
		}
	}

	@Nested
	@DisplayName("create")
	class Create {

		@Test
		@DisplayName("create | legt die Vermerkart an")
		void create() {
			final var dto = createRequest();
			when(mapper.toDomain(dto)).thenReturn(entity);
			when(repository.create(entity)).thenReturn(entity);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.create(dto)).isEqualTo(apiModel);
		}

		@Test
		@DisplayName("create | BAD_REQUEST bei vergebener Bezeichnung")
		void create_bezeichnungVergeben() {
			final var dto = createRequest();
			when(repository.bezeichnungIsAlreadyUsedCreate("OGS")).thenReturn(true);

			assertThatException()
					.isThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Die Bezeichnung OGS ist bereits vorhanden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verify(repository, never()).create(any(DTOVermerkArt.class));
		}
	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("patch | aktualisiert die Vermerkart")
		void patch() {
			final var dto = patchRequest("Betreuung");
			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(1L, dto)).isEqualTo(apiModel);

			verify(repository).bezeichnungIsAlreadyUsedPatch("Betreuung", 1L);
			verify(mapper).patch(dto, entity);
		}

		@Test
		@DisplayName("patch | ohne Bezeichnung keine Eindeutigkeitsprüfung")
		void patch_ohneBezeichnung() {
			final var dto = new VermerkartPatchRequest();
			when(repository.findById(1L)).thenReturn(Optional.of(entity));

			service.patch(1L, dto);

			verify(repository, never()).bezeichnungIsAlreadyUsedPatch(any(), anyLong());
			verify(mapper).patch(dto, entity);
		}

		@Test
		@DisplayName("patch | BAD_REQUEST bei vergebener Bezeichnung")
		void patch_bezeichnungVergeben() {
			final var dto = patchRequest("Betreuung");
			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(repository.bezeichnungIsAlreadyUsedPatch("Betreuung", 1L)).thenReturn(true);

			assertThatException()
					.isThrownBy(() -> service.patch(1L, dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Die Bezeichnung Betreuung ist bereits vorhanden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verifyNoInteractions(mapper);
		}

		@Test
		@DisplayName("patch | NOT_FOUND bei unbekannter ID")
		void patch_unbekannteId() {
			final var dto = patchRequest("Betreuung");
			when(repository.findById(99L)).thenReturn(Optional.empty());

			assertThatException()
					.isThrownBy(() -> service.patch(99L, dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Die Vermerkart mit der ID 99 wurde nicht gefunden.")
					.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);

			verifyNoInteractions(mapper);
		}
	}

	@Nested
	@DisplayName("delete")
	class Delete {

		@Test
		@DisplayName("delete | löscht mit Referenzprüfung")
		void delete() {
			final var ids = List.of(1L);
			final var response = new LongIdOperationResponse();

			try (MockedStatic<BulkDeleteUtils> bulkDeleteUtils = mockStatic(BulkDeleteUtils.class)) {
				bulkDeleteUtils.when(() -> BulkDeleteUtils.deleteWithReferenceCheck(
								eq(ids), eq(repository), any(), eq("Vermerkart"), eq(BulkDeleteUtils.LONG_ID)))
						.thenReturn(List.of(response));

				assertThat(service.delete(ids)).containsExactly(response);
			}
		}

		@Test
		@DisplayName("delete | referenzierte Vermerkarten werden nicht gelöscht")
		void delete_referenziert() {
			final var entity2 = new DTOVermerkArt(2L, "Betreuung");
			final var ids = List.of(1L, 2L);
			when(repository.getReferencedIds(ids)).thenReturn(Set.of(2L));
			when(repository.findListByIds(ids)).thenReturn(List.of(entity, entity2));
			doAnswer(invocation -> invocation.getArgument(0)).when(repository).delete(List.of(entity));

			assertThat(service.delete(ids))
					.extracting(r -> r.id, r -> r.success)
					.containsExactly(
							tuple(1L, true),
							tuple(2L, false));
		}

		@Test
		@DisplayName("delete | BAD_REQUEST ohne IDs")
		void delete_ohneIds() {
			assertThatException()
					.isThrownBy(() -> service.delete(null))
					.isInstanceOf(ApiOperationException.class)
					.withMessage("Die Liste der zu löschenden IDs darf nicht null sein und keine null-Werte enthalten.")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verifyNoInteractions(repository);
		}
	}

}
