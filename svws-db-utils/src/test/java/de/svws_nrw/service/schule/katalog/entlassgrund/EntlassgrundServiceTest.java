package de.svws_nrw.service.schule.katalog.entlassgrund;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.kataloge.KatalogEntlassgrund;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.schueler.DTOEntlassarten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.entlassgrund.EntlassgrundMapper;
import de.svws_nrw.repo.schule.kataloge.entlassgrund.EntlassgrundRepository;
import de.svws_nrw.service.utils.BulkDeleteUtils;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntlassgrundServiceTest {

	@Mock
	private EntlassgrundRepository repository;

	@Mock
	private EntlassgrundMapper mapper;

	private EntlassgrundService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	private DTOEntlassarten entity;
	private KatalogEntlassgrund apiModel;

	@BeforeEach
	void setUp() {
		entity = new DTOEntlassarten(1L, "Abschluss");
		apiModel = new KatalogEntlassgrund();
		apiModel.id = 1L;

		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());

		service = new EntlassgrundService(repository, mapper);
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static void assertApiException(final Runnable call, final Response.Status status) {
		assertThatException()
				.isThrownBy(call::run)
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", status);
	}

	@Test
	@DisplayName("getAll | Sortiert nach ID und setzt das Referenz-Flag")
	void getAll() {
		final var entity2 = new DTOEntlassarten(2L, "Wechsel");
		final var apiModel2 = new KatalogEntlassgrund();
		apiModel2.id = 2L;
		when(repository.getAll()).thenReturn(List.of(entity2, entity));
		when(repository.getReferencedIds(List.of(2L, 1L))).thenReturn(Set.of(2L));
		when(mapper.toApi(entity)).thenReturn(apiModel);
		when(mapper.toApi(entity2)).thenReturn(apiModel2);

		assertThat(service.getAll())
				.containsExactly(apiModel, apiModel2)
				.extracting(e -> e.referenziertInAnderenTabellen)
				.containsExactly(false, true);
	}

	@Test
	@DisplayName("getIdsByBezeichnung | Liefert die IDs zu den Bezeichnungen")
	void getIdsByBezeichnung() {
		when(repository.getAll()).thenReturn(List.of(entity, new DTOEntlassarten(2L, "Wechsel")));

		assertThat(service.getIdsByBezeichnung()).containsExactlyInAnyOrderEntriesOf(Map.of("Abschluss", 1L, "Wechsel", 2L));
	}

	@Test
	@DisplayName("getBezeichnungById | Erfolg")
	void getBezeichnungById() {
		when(repository.findById(1L)).thenReturn(Optional.of(entity));

		assertThat(service.getBezeichnungById(1L)).isEqualTo("Abschluss");
	}

	@Test
	@DisplayName("getBezeichnungById | BAD_REQUEST bei null")
	void getBezeichnungById_null() {
		assertApiException(() -> service.getBezeichnungById(null), Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("getBezeichnungById | NOT_FOUND bei unbekannter ID")
	void getBezeichnungById_unbekannt() {
		when(repository.findById(99L)).thenReturn(Optional.empty());

		assertApiException(() -> service.getBezeichnungById(99L), Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("getIdByBezeichnung | Erfolg")
	void getIdByBezeichnung() {
		when(repository.getListByBezeichnung("Abschluss")).thenReturn(List.of(entity));

		assertThat(service.getIdByBezeichnung("Abschluss")).isEqualTo(1L);
	}

	@Test
	@DisplayName("getIdByBezeichnung | BAD_REQUEST bei null")
	void getIdByBezeichnung_null() {
		assertApiException(() -> service.getIdByBezeichnung(null), Response.Status.BAD_REQUEST);
	}

	@ParameterizedTest(name = "{0} Treffer")
	@ValueSource(ints = { 0, 2 })
	@DisplayName("getIdByBezeichnung | BAD_REQUEST, wenn nicht eindeutig")
	void getIdByBezeichnung_nichtEindeutig(final int treffer) {
		when(repository.getListByBezeichnung("Abschluss")).thenReturn(Collections.nCopies(treffer, entity));

		assertApiException(() -> service.getIdByBezeichnung("Abschluss"), Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Erfolg")
	void create() {
		final var dto = new EntlassgrundCreateRequest();
		dto.bezeichnung = "Abschluss";
		when(mapper.toDomain(dto)).thenReturn(entity);
		when(repository.create(entity)).thenReturn(entity);
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.create(dto)).isSameAs(apiModel);
	}

	@Test
	@DisplayName("create | BAD_REQUEST, wenn die Bezeichnung vergeben ist")
	void create_bezeichnungVergeben() {
		final var dto = new EntlassgrundCreateRequest();
		dto.bezeichnung = "Abschluss";
		when(repository.bezeichnungIsAlreadyUsedCreate("Abschluss")).thenReturn(true);

		assertApiException(() -> service.create(dto), Response.Status.BAD_REQUEST);
		verify(repository, never()).create(any(DTOEntlassarten.class));
	}

	@Test
	@DisplayName("patch | Erfolg")
	void patch() {
		final var dto = new EntlassgrundPatchRequest();
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.patch(1L, dto)).isSameAs(apiModel);
		verify(mapper).patch(dto, entity);
	}

	@Test
	@DisplayName("patch | NOT_FOUND bei unbekannter ID")
	void patch_unbekannt() {
		when(repository.findById(99L)).thenReturn(Optional.empty());

		final var dto = new EntlassgrundPatchRequest();
		assertApiException(() -> service.patch(99L, dto), Response.Status.NOT_FOUND);
		verify(mapper, never()).patch(any(), any(DTOEntlassarten.class));
	}

	@Test
	@DisplayName("delete | Delegiert an BulkDeleteUtils")
	void delete() {
		final var ids = List.of(1L);
		final var response = new LongIdOperationResponse();
		try (MockedStatic<BulkDeleteUtils> bulkDeleteUtils = mockStatic(BulkDeleteUtils.class)) {
			bulkDeleteUtils.when(
							() -> BulkDeleteUtils.deleteWithReferenceCheck(eq(ids), eq(repository), any(), eq("Entlassgrund"), eq(BulkDeleteUtils.LONG_ID)))
					.thenReturn(List.of(response));

			assertThat(service.delete(ids)).containsExactly(response);
		}
	}

}
