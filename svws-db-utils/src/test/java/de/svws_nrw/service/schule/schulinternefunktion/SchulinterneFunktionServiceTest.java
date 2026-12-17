package de.svws_nrw.service.schule.schulinternefunktion;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.core.data.schule.SchulinterneFunktion;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchulinterneFunktion;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.schulinternefunktion.SchulinterneFunktionMapper;
import de.svws_nrw.repo.schule.schulinternefunktion.SchulinterneFunktionRepository;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchulinterneFunktionServiceTest {

	@Mock
	private SchulinterneFunktionRepository repository;

	@Mock
	private SchulinterneFunktionMapper mapper;

	@InjectMocks
	private SchulinterneFunktionService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	@BeforeEach
	void setUp() {
		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static DTOSchulinterneFunktion createEntity(final long id, final String bezeichnung) {
		final var entity = new DTOSchulinterneFunktion(id);
		entity.bezeichnung = bezeichnung;
		return entity;
	}

	private static SchulinterneFunktion createApiModel(final long id) {
		final var funktion = new SchulinterneFunktion();
		funktion.id = id;
		return funktion;
	}

	private static SchulinterneFunktionCreateRequest createRequest() {
		final var request = new SchulinterneFunktionCreateRequest();
		request.bezeichnung = "Schulverwaltung";
		return request;
	}

	private static SchulinterneFunktionPatchRequest patchRequest() {
		final var request = new SchulinterneFunktionPatchRequest();
		request.bezeichnung = JsonNullable.of("Beratung");
		return request;
	}

	@Test
	@DisplayName("getAll | sortiert nach ID und setzt das Referenz-Flag")
	void getAll_sortsByIdAndSetsReferenceFlag() {
		final var entity1 = createEntity(1L, "Schulverwaltung");
		final var entity2 = createEntity(2L, "Beratung");
		final var apiModel1 = createApiModel(1L);
		final var apiModel2 = createApiModel(2L);
		when(repository.getAll()).thenReturn(List.of(entity2, entity1));
		when(repository.getReferencedIds(List.of(2L, 1L))).thenReturn(Set.of(2L));
		when(mapper.toApi(entity1)).thenReturn(apiModel1);
		when(mapper.toApi(entity2)).thenReturn(apiModel2);

		assertThat(service.getAll())
				.containsExactly(apiModel1, apiModel2)
				.extracting(f -> f.referenziertInAnderenTabellen)
				.containsExactly(false, true);
	}

	@Test
	@DisplayName("create | legt die schulinterne Funktion an")
	void create_createsEntity() {
		final var request = createRequest();
		final var entity = createEntity(1L, "Schulverwaltung");
		final var apiModel = createApiModel(1L);
		when(mapper.toDomain(request)).thenReturn(entity);
		when(repository.create(entity)).thenReturn(entity);
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.create(request)).isSameAs(apiModel);
	}

	@Test
	@DisplayName("create | BAD_REQUEST bei vergebener Bezeichnung")
	void create_bezeichnungExists_throwsBadRequest() {
		final var request = createRequest();
		when(repository.bezeichnungIsAlreadyUsedCreate("Schulverwaltung")).thenReturn(true);

		assertThatException()
				.isThrownBy(() -> service.create(request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Die Bezeichnung Schulverwaltung ist bereits vorhanden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

		verify(repository, never()).create(any(DTOSchulinterneFunktion.class));
	}

	@Test
	@DisplayName("patch | ändert die schulinterne Funktion und setzt das Referenz-Flag")
	void patch_updatesEntityAndSetsReferenceFlag() {
		final var request = patchRequest();
		final var entity = createEntity(1L, "Schulverwaltung");
		final var apiModel = createApiModel(1L);
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(repository.getReferencedIds(List.of(1L))).thenReturn(Set.of(1L));
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.patch(1L, request))
				.isSameAs(apiModel)
				.extracting(f -> f.referenziertInAnderenTabellen)
				.isEqualTo(true);

		verify(repository).bezeichnungIsAlreadyUsedPatch("Beratung", 1L);
		verify(mapper).patch(request, entity);
	}

	@Test
	@DisplayName("patch | prüft die Bezeichnung nicht, wenn sie nicht gesendet wird")
	void patch_withoutBezeichnung_skipsValidation() {
		final var request = new SchulinterneFunktionPatchRequest();
		final var entity = createEntity(1L, "Schulverwaltung");
		final var apiModel = createApiModel(1L);
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(mapper.toApi(entity)).thenReturn(apiModel);

		service.patch(1L, request);

		verify(repository, never()).bezeichnungIsAlreadyUsedPatch(any(), ArgumentMatchers.anyLong());
		verify(mapper).patch(request, entity);
	}

	@Test
	@DisplayName("patch | NOT_FOUND bei unbekannter ID")
	void patch_unknownId_throwsNotFound() {
		final var request = patchRequest();
		when(repository.findById(1L)).thenReturn(Optional.empty());

		assertThatException()
				.isThrownBy(() -> service.patch(1L, request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Die schulinterne Funktion mit der ID 1 wurde nicht gefunden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("patch | BAD_REQUEST bei vergebener Bezeichnung, ohne die Entity zu ändern")
	void patch_bezeichnungExists_throwsBadRequest() {
		final var request = patchRequest();
		final var entity = createEntity(1L, "Schulverwaltung");
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(repository.bezeichnungIsAlreadyUsedPatch("Beratung", 1L)).thenReturn(true);

		assertThatException()
				.isThrownBy(() -> service.patch(1L, request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Die Bezeichnung Beratung ist bereits vorhanden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

		verify(mapper, never()).patch(request, entity);
	}

	@Test
	@DisplayName("delete | löscht nicht referenzierte Funktionen und lehnt referenzierte ab")
	void delete_referencedId_isRejected() {
		final var entity1 = createEntity(1L, "Schulverwaltung");
		final var entity2 = createEntity(2L, "Beratung");
		when(repository.getReferencedIds(List.of(2L, 1L))).thenReturn(Set.of(2L));
		when(repository.findListByIds(List.of(2L, 1L))).thenReturn(List.of(entity1, entity2));
		when(repository.delete(List.of(entity1))).thenReturn(List.of(entity1));

		assertThat(service.delete(List.of(2L, 1L)))
				.extracting(r -> r.id, r -> r.success, r -> r.log)
				.containsExactly(
						tuple(1L, true, List.of()),
						tuple(2L, false, List.of("Schulinterne Funktion mit ID 2 ist referenziert und kann nicht gelöscht werden.")));
	}

	@Test
	@DisplayName("delete | markiert unbekannte IDs als nicht gefunden")
	void delete_unknownId_isMarkedAsNotFound() {
		when(repository.getReferencedIds(List.of(9L))).thenReturn(Set.of());
		when(repository.findListByIds(List.of(9L))).thenReturn(List.of());
		when(repository.delete(List.of())).thenReturn(List.of());

		assertThat(service.delete(List.of(9L)))
				.extracting(r -> r.id, r -> r.success, r -> r.log)
				.containsExactly(tuple(9L, false, List.of("Schulinterne Funktion mit ID 9 wurde nicht gefunden.")));
	}

	@Test
	@DisplayName("delete | BAD_REQUEST bei null")
	void delete_null_throwsBadRequest() {
		assertThatException()
				.isThrownBy(() -> service.delete(null))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

}
