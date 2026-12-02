package de.svws_nrw.service.schule.katalog.beschaeftigungsart;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Beschaeftigungsart;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOBeschaeftigungsart;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.beschaeftigungsart.BeschaeftigungsartMapper;
import de.svws_nrw.repo.schule.kataloge.beschaeftigungsart.BeschaeftigungsartRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BeschaeftigungsartServiceTest {

	@Mock
	private BeschaeftigungsartRepository repository;

	@Mock
	private BeschaeftigungsartMapper mapper;

	private BeschaeftigungsartService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	private DTOBeschaeftigungsart entity;
	private Beschaeftigungsart apiModel;

	@BeforeEach
	void setUp() {
		entity = new DTOBeschaeftigungsart(1L, "Praktikant");

		apiModel = new Beschaeftigungsart();
		apiModel.id = 1L;
		apiModel.bezeichnung = "Praktikant";

		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());

		service = new BeschaeftigungsartService(repository, mapper);
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private BeschaeftigungsartCreateRequest createRequest() {
		final var dto = new BeschaeftigungsartCreateRequest();
		dto.bezeichnung = "Praktikant";
		dto.sortierung = 1;
		dto.istSichtbar = true;
		return dto;
	}

	// -------------------------------------------------------------------------
	// getAll
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getAll")
	class GetAll {

		@Test
		@DisplayName("Gibt leere Liste zurück, wenn keine Beschäftigungsarten vorhanden sind")
		void getAll_leer() {
			when(repository.getAll()).thenReturn(List.of());
			when(repository.getReferencedIds(List.of())).thenReturn(Set.of());

			assertThat(service.getAll()).isEmpty();
			verify(mapper, never()).toApi(any());
		}

		@Test
		@DisplayName("Gibt alle Beschäftigungsarten gemappt zurück und setzt referenziertInAnderenTabellen korrekt")
		void getAll_setztReferenzFlag() {
			final var entity2 = new DTOBeschaeftigungsart(2L, "Auszubildender");
			final var apiModel2 = new Beschaeftigungsart();
			apiModel2.id = 2L;

			when(repository.getAll()).thenReturn(List.of(entity, entity2));
			when(repository.getReferencedIds(List.of(1L, 2L))).thenReturn(Set.of(2L));
			when(mapper.toApi(entity)).thenReturn(apiModel);
			when(mapper.toApi(entity2)).thenReturn(apiModel2);

			final var result = service.getAll();

			assertThat(result).containsExactly(apiModel, apiModel2);
			assertThat(apiModel.referenziertInAnderenTabellen).isFalse();
			assertThat(apiModel2.referenziertInAnderenTabellen).isTrue();
		}

		@Test
		@DisplayName("Sortiert die Beschäftigungsarten aufsteigend nach ID")
		void getAll_sortiertNachId() {
			final var entity2 = new DTOBeschaeftigungsart(2L, "Auszubildender");
			final var apiModel2 = new Beschaeftigungsart();
			apiModel2.id = 2L;

			when(repository.getAll()).thenReturn(List.of(entity2, entity));
			when(repository.getReferencedIds(List.of(2L, 1L))).thenReturn(Set.of());
			when(mapper.toApi(entity)).thenReturn(apiModel);
			when(mapper.toApi(entity2)).thenReturn(apiModel2);

			final var result = service.getAll();

			assertThat(result).containsExactly(apiModel, apiModel2);
		}
	}

	// -------------------------------------------------------------------------
	// create
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("create")
	class Create {

		@Test
		@DisplayName("Legt Beschäftigungsart korrekt an")
		void create() {
			final var dto = createRequest();

			when(repository.bezeichnungIsAlreadyUsedCreate(dto.bezeichnung)).thenReturn(false);
			when(mapper.toDomain(dto)).thenReturn(entity);
			when(repository.create(entity)).thenReturn(entity);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			final var result = service.create(dto);

			assertThat(result).isEqualTo(apiModel);
			verify(repository).create(entity);
		}

		@Test
		@DisplayName("Wirft BAD_REQUEST, wenn die Bezeichnung bereits vergeben ist")
		void create_bezeichnungNichtEindeutig() {
			final var dto = createRequest();

			when(repository.bezeichnungIsAlreadyUsedCreate(dto.bezeichnung)).thenReturn(true);

			assertThatException()
					.isThrownBy(() -> service.create(dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessageContaining(dto.bezeichnung)
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verify(repository, never()).create(any(DTOBeschaeftigungsart.class));
			verify(mapper, never()).toDomain(any(BeschaeftigungsartCreateRequest.class));
		}
	}

	// -------------------------------------------------------------------------
	// patch
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("Aktualisiert Beschäftigungsart korrekt (Bezeichnung gesetzt)")
		void patch_bezeichnung() {
			final var dto = new BeschaeftigungsartPatchRequest();
			dto.bezeichnung = JsonNullable.of("Neue Bezeichnung");

			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(repository.bezeichnungIsAlreadyUsedPatch("Neue Bezeichnung", 1L)).thenReturn(false);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			final var result = service.patch(1L, dto);

			assertThat(result).isEqualTo(apiModel);
			verify(mapper).patch(dto, entity);
		}

		@Test
		@DisplayName("Wirft BAD_REQUEST, wenn die Bezeichnung bei einer anderen Beschäftigungsart vergeben ist")
		void patch_bezeichnungNichtEindeutig() {
			final var dto = new BeschaeftigungsartPatchRequest();
			dto.bezeichnung = JsonNullable.of("Auszubildender");

			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(repository.bezeichnungIsAlreadyUsedPatch("Auszubildender", 1L)).thenReturn(true);

			assertThatException()
					.isThrownBy(() -> service.patch(1L, dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessageContaining("Auszubildender")
					.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

			verify(mapper, never()).patch(any(), any(DTOBeschaeftigungsart.class));
		}

		@Test
		@DisplayName("Prüft die Eindeutigkeit mit Ausschluss der eigenen ID")
		void patch_schliesstEigeneIdAus() {
			final var dto = new BeschaeftigungsartPatchRequest();
			dto.bezeichnung = JsonNullable.of("Praktikant");

			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(repository.bezeichnungIsAlreadyUsedPatch("Praktikant", 1L)).thenReturn(false);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			service.patch(1L, dto);

			verify(repository).bezeichnungIsAlreadyUsedPatch("Praktikant", 1L);
			verify(repository, never()).bezeichnungIsAlreadyUsedCreate(any());
		}

		@Test
		@DisplayName("Lässt undefined Felder unverändert — keine Eindeutigkeitsprüfung")
		void patch_allUndefined() {
			final var dto = new BeschaeftigungsartPatchRequest();

			when(repository.findById(1L)).thenReturn(Optional.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			service.patch(1L, dto);

			verify(repository, never()).bezeichnungIsAlreadyUsedPatch(any(), anyLong());
			verify(mapper).patch(dto, entity);
		}

		@Test
		@DisplayName("Wirft NOT_FOUND, wenn keine Beschäftigungsart zur ID existiert")
		void patch_unbekannteId() {
			final var dto = new BeschaeftigungsartPatchRequest();
			dto.bezeichnung = JsonNullable.of("Neue Bezeichnung");

			when(repository.findById(99L)).thenReturn(Optional.empty());

			assertThatException()
					.isThrownBy(() -> service.patch(99L, dto))
					.isInstanceOf(ApiOperationException.class)
					.withMessageContaining("99")
					.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);

			verify(repository, never()).bezeichnungIsAlreadyUsedPatch(any(), anyLong());
			verify(mapper, never()).patch(any(), any(DTOBeschaeftigungsart.class));
		}
	}

	// -------------------------------------------------------------------------
	// delete
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("delete")
	class Delete {

		@Test
		@DisplayName("Delegiert an BulkDeleteUtils.deleteWithReferenceCheck(...) und liefert das Ergebnis zurück")
		void delete_delegiert() {
			final var ids = List.of(2L, 1L);

			final var r1 = new LongIdOperationResponse();
			r1.id = 1L;
			r1.success = true;

			final var r2 = new LongIdOperationResponse();
			r2.id = 2L;
			r2.success = false;

			try (MockedStatic<BulkDeleteUtils> bulkDeleteUtils = mockStatic(BulkDeleteUtils.class)) {
				bulkDeleteUtils.when(() -> BulkDeleteUtils.deleteWithReferenceCheck(
								eq(ids),
								eq(repository),
								any(),
								eq("Beschäftigungsart"),
								eq(BulkDeleteUtils.LONG_ID)))
						.thenReturn(List.of(r1, r2));

				final var result = service.delete(ids);

				assertThat(result).containsExactly(r1, r2);
				bulkDeleteUtils.verify(() -> BulkDeleteUtils.deleteWithReferenceCheck(
						eq(ids),
						eq(repository),
						any(),
						eq("Beschäftigungsart"),
						eq(BulkDeleteUtils.LONG_ID)));
			}
		}
	}
}
