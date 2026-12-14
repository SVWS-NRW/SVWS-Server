package de.svws_nrw.service.schule.katalog.kindergarten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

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

import de.svws_nrw.core.data.schule.Kindergarten;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.grundschule.DTOKindergarten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.kindergarten.KindergartenMapper;
import de.svws_nrw.repo.schule.kataloge.kindergarten.KindergartenRepository;
import jakarta.ws.rs.core.Response;

/**
 * Tests für den {@link KindergartenService}.
 */
@ExtendWith(MockitoExtension.class)
class KindergartenServiceTest {

	@Mock
	private KindergartenRepository repository;

	@Mock
	private KindergartenMapper mapper;

	@InjectMocks
	private KindergartenService service;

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

	private static DTOKindergarten createEntity(final long id, final String bezeichnung) {
		final var entity = new DTOKindergarten(id);
		entity.bezeichnung = bezeichnung;
		return entity;
	}

	private static Kindergarten createApiModel(final long id) {
		final var kindergarten = new Kindergarten();
		kindergarten.id = id;
		return kindergarten;
	}

	private static KindergartenCreateRequest createRequest() {
		final var request = new KindergartenCreateRequest();
		request.bezeichnung = "Kita Sonnenschein";
		return request;
	}

	private static KindergartenPatchRequest patchRequest() {
		final var request = new KindergartenPatchRequest();
		request.bezeichnung = JsonNullable.of("Kita Regenbogen");
		return request;
	}

	@Test
	@DisplayName("getAll")
	void getAll() {
		final var entity1 = createEntity(1L, "Kita Sonnenschein");
		final var entity2 = createEntity(2L, "Kita Regenbogen");
		final var apiModel1 = createApiModel(1L);
		final var apiModel2 = createApiModel(2L);
		when(repository.getAll()).thenReturn(List.of(entity2, entity1));
		when(repository.getReferencedIds(List.of(2L, 1L))).thenReturn(Set.of(2L));
		when(mapper.toApi(entity1)).thenReturn(apiModel1);
		when(mapper.toApi(entity2)).thenReturn(apiModel2);

		assertThat(service.getAll())
				.containsExactly(apiModel1, apiModel2)
				.extracting(k -> k.referenziertInAnderenTabellen)
				.containsExactly(false, true);
	}

	@Test
	@DisplayName("create")
	void create() {
		final var request = createRequest();
		final var entity = createEntity(1L, "Kita Sonnenschein");
		final var apiModel = createApiModel(1L);
		when(mapper.toDomain(request)).thenReturn(entity);
		when(repository.create(entity)).thenReturn(entity);
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.create(request)).isSameAs(apiModel);
	}

	@Test
	@DisplayName("create_bezeichnungExists")
	void create_bezeichnungExists() {
		final var request = createRequest();
		when(repository.bezeichnungIsAlreadyUsedCreate("Kita Sonnenschein")).thenReturn(true);

		assertThatException()
				.isThrownBy(() -> service.create(request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Die Bezeichnung Kita Sonnenschein ist bereits vorhanden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

		verify(repository, never()).create(any(DTOKindergarten.class));
	}

	@Test
	@DisplayName("patch")
	void patch() {
		final var request = patchRequest();
		final var entity = createEntity(1L, "Kita Sonnenschein");
		final var apiModel = createApiModel(1L);
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(repository.getReferencedIds(List.of(1L))).thenReturn(Set.of(1L));
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.patch(1L, request))
				.isSameAs(apiModel)
				.extracting(k -> k.referenziertInAnderenTabellen)
				.isEqualTo(true);

		verify(mapper).patch(request, entity);
	}

	@Test
	@DisplayName("patch_withoutBezeichnung")
	void patch_withoutBezeichnung() {
		final var request = new KindergartenPatchRequest();
		final var entity = createEntity(1L, "Kita Sonnenschein");
		final var apiModel = createApiModel(1L);
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(mapper.toApi(entity)).thenReturn(apiModel);

		service.patch(1L, request);

		verify(repository, never()).bezeichnungIsAlreadyUsedPatch(any(), ArgumentMatchers.anyLong());
		verify(mapper).patch(request, entity);
	}

	@Test
	@DisplayName("patch_notFound")
	void patch_notFound() {
		final var request = patchRequest();
		when(repository.findById(1L)).thenReturn(Optional.empty());

		assertThatException()
				.isThrownBy(() -> service.patch(1L, request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Es wurde kein Kindergarten mit der ID 1 gefunden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("patch_bezeichnungExists")
	void patch_bezeichnungExists() {
		final var request = patchRequest();
		final var entity = createEntity(1L, "Kita Sonnenschein");
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(repository.bezeichnungIsAlreadyUsedPatch("Kita Regenbogen", 1L)).thenReturn(true);

		assertThatException()
				.isThrownBy(() -> service.patch(1L, request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Die Bezeichnung Kita Regenbogen ist bereits vorhanden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

		verify(mapper, never()).patch(request, entity);
	}

	@Test
	@DisplayName("delete_withoutReferenceCheck")
	void delete_withoutReferenceCheck() {
		final var entities = List.of(createEntity(1L, "Kita Sonnenschein"));
		when(repository.findListByIds(List.of(1L))).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(entities);

		assertThat(service.delete(List.of(1L)))
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(tuple(1L, true));

		verify(repository, never()).getReferencedIds(any());
	}

}
