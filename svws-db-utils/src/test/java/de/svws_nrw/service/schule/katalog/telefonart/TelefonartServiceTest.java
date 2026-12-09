package de.svws_nrw.service.schule.katalog.telefonart;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import de.svws_nrw.core.data.schule.Telefonart;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOTelefonArt;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schule.katalog.telefonart.TelefonartMapper;
import de.svws_nrw.repo.schule.kataloge.telefonart.TelefonartRepository;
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
class TelefonartServiceTest {

	@Mock
	private TelefonartRepository repository;

	@Mock
	private TelefonartMapper mapper;

	@InjectMocks
	private TelefonartService service;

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

	private static Telefonart createApiModel(final long id) {
		final var telefonart = new Telefonart();
		telefonart.id = id;
		return telefonart;
	}

	private static TelefonartCreateRequest createRequest() {
		final var request = new TelefonartCreateRequest();
		request.bezeichnung = "Mobil";
		return request;
	}

	private static TelefonartPatchRequest patchRequest() {
		final var request = new TelefonartPatchRequest();
		request.bezeichnung = JsonNullable.of("Fax");
		return request;
	}

	@Test
	@DisplayName("getAll | sortiert nach ID und setzt das Referenz-Flag")
	void getAll() {
		final var entity1 = new DTOTelefonArt(1L, "Mobil");
		final var entity2 = new DTOTelefonArt(2L, "Fax");
		final var apiModel1 = createApiModel(1L);
		final var apiModel2 = createApiModel(2L);
		when(repository.getAll()).thenReturn(List.of(entity2, entity1));
		when(repository.getReferencedIds(List.of(2L, 1L))).thenReturn(Set.of(2L));
		when(mapper.toApi(entity1)).thenReturn(apiModel1);
		when(mapper.toApi(entity2)).thenReturn(apiModel2);

		assertThat(service.getAll())
				.containsExactly(apiModel1, apiModel2)
				.extracting(t -> t.referenziertInAnderenTabellen)
				.containsExactly(false, true);
	}

	@Test
	@DisplayName("create | legt die Telefonart an")
	void create() {
		final var request = createRequest();
		final var entity = new DTOTelefonArt(1L, "Mobil");
		final var apiModel = createApiModel(1L);
		when(mapper.toDomain(request)).thenReturn(entity);
		when(repository.create(entity)).thenReturn(entity);
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.create(request)).isSameAs(apiModel);
	}

	@Test
	@DisplayName("create | BAD_REQUEST bei vergebener Bezeichnung")
	void create_bezeichnungExists() {
		final var request = createRequest();
		when(repository.bezeichnungIsAlreadyUsedCreate("Mobil")).thenReturn(true);

		assertThatException()
				.isThrownBy(() -> service.create(request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Die Bezeichnung Mobil ist bereits vorhanden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

		verify(repository, never()).create(any(DTOTelefonArt.class));
	}

	@Test
	@DisplayName("patch | ändert die Telefonart und setzt das Referenz-Flag")
	void patch() {
		final var request = patchRequest();
		final var entity = new DTOTelefonArt(1L, "Mobil");
		final var apiModel = createApiModel(1L);
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(repository.getReferencedIds(List.of(1L))).thenReturn(Set.of(1L));
		when(mapper.toApi(entity)).thenReturn(apiModel);

		assertThat(service.patch(1L, request))
				.isSameAs(apiModel)
				.extracting(t -> t.referenziertInAnderenTabellen)
				.isEqualTo(true);

		verify(mapper).patch(request, entity);
	}

	@Test
	@DisplayName("patch | prüft die Bezeichnung nicht, wenn sie nicht gesendet wird")
	void patch_withoutBezeichnung() {
		final var request = new TelefonartPatchRequest();
		final var entity = new DTOTelefonArt(1L, "Mobil");
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(mapper.toApi(entity)).thenReturn(createApiModel(1L));

		service.patch(1L, request);

		verify(repository, never()).bezeichnungIsAlreadyUsedPatch(any(), ArgumentMatchers.anyLong());
		verify(mapper).patch(request, entity);
	}

	@Test
	@DisplayName("patch | NOT_FOUND bei unbekannter ID")
	void patch_notFound() {
		final var request = patchRequest();
		when(repository.findById(1L)).thenReturn(Optional.empty());

		assertThatException()
				.isThrownBy(() -> service.patch(1L, request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Die Telefonart mit der ID 1 wurde nicht gefunden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND);
	}

	@Test
	@DisplayName("patch | BAD_REQUEST bei vergebener Bezeichnung, ohne die Entity zu ändern")
	void patch_bezeichnungExists() {
		final var request = patchRequest();
		final var entity = new DTOTelefonArt(1L, "Mobil");
		when(repository.findById(1L)).thenReturn(Optional.of(entity));
		when(repository.bezeichnungIsAlreadyUsedPatch("Fax", 1L)).thenReturn(true);

		assertThatException()
				.isThrownBy(() -> service.patch(1L, request))
				.isInstanceOf(ApiOperationException.class)
				.withMessage("Die Bezeichnung Fax ist bereits vorhanden.")
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

		verify(mapper, never()).patch(request, entity);
	}

	@Test
	@DisplayName("delete | löscht ohne Referenzprüfung")
	void delete() {
		final var entities = List.of(new DTOTelefonArt(1L, "Mobil"));
		when(repository.findListByIds(List.of(1L))).thenReturn(entities);
		when(repository.delete(entities)).thenReturn(entities);

		assertThat(service.delete(List.of(1L)))
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(tuple(1L, true));

		verify(repository, never()).getReferencedIds(any());
	}

}
