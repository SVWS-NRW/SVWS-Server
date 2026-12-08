package de.svws_nrw.service.schueler.telefon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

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

import de.svws_nrw.core.data.schueler.SchuelerTelefon;
import de.svws_nrw.data.TransactionSupport;
import de.svws_nrw.db.dto.current.schild.erzieher.DTOSchuelerTelefon;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.mapper.schueler.telefon.SchuelerTelefonMapper;
import de.svws_nrw.repo.schueler.SchuelerRepository;
import de.svws_nrw.repo.schueler.telefon.SchuelerTelefonRepository;
import de.svws_nrw.repo.schule.kataloge.telefonart.TelefonartRepository;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für den {@link SchuelerTelefonService}.
 */
@ExtendWith(MockitoExtension.class)
class SchuelerTelefonServiceTest {

	private static final long ID = 5L;
	private static final long ID_SCHUELER = 42L;
	private static final long ID_TELEFONART = 3L;

	@Mock
	private SchuelerTelefonRepository repository;

	@Mock
	private SchuelerRepository schuelerRepository;

	@Mock
	private TelefonartRepository telefonartRepository;

	@Mock
	private SchuelerTelefonMapper mapper;

	private SchuelerTelefonService service;

	private MockedStatic<TransactionSupport> transactionSupport;

	private DTOSchuelerTelefon entity;

	private SchuelerTelefon apiModel;

	@BeforeEach
	void setUp() {
		entity = new DTOSchuelerTelefon(ID, ID_SCHUELER);
		apiModel = new SchuelerTelefon();
		apiModel.id = ID;

		transactionSupport = mockStatic(TransactionSupport.class);
		transactionSupport.when(() -> TransactionSupport.transactional(ArgumentMatchers.<Supplier<Object>>any()))
				.thenAnswer(invocation -> invocation.getArgument(0, Supplier.class).get());

		service = new SchuelerTelefonService(repository, schuelerRepository, telefonartRepository, mapper);
	}

	@AfterEach
	void tearDown() {
		transactionSupport.close();
	}

	private static SchuelerTelefonCreateRequest createRequest(final Long idTelefonArt) {
		final var request = new SchuelerTelefonCreateRequest();
		request.idTelefonArt = idTelefonArt;
		request.telefonnummer = "0211-12345";
		return request;
	}

	private static void assertApiOperationException(final Throwable thrown, final Status status, final String message) {
		assertThat(thrown)
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", status)
				.hasMessage(message);
	}

	@Nested
	@DisplayName("getListBySchuelerId")
	class GetListBySchuelerId {

		@Test
		@DisplayName("Liefert die gemappten Telefoneinträge des Schülers")
		void getListBySchuelerId_mapptEintraege() {
			when(repository.getListBySchuelerId(ID_SCHUELER)).thenReturn(List.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.getListBySchuelerId(ID_SCHUELER)).containsExactly(apiModel);
		}

		@Test
		@DisplayName("Liefert eine leere Liste, wenn der Schüler keine Telefoneinträge hat")
		void getListBySchuelerId_leer() {
			when(repository.getListBySchuelerId(ID_SCHUELER)).thenReturn(List.of());

			assertThat(service.getListBySchuelerId(ID_SCHUELER)).isEmpty();
		}

	}

	@Nested
	@DisplayName("getListWithTelefonnummerBySchuelerIds")
	class GetListWithTelefonnummerBySchuelerIds {

		@Test
		@DisplayName("Liefert die gemappten Telefoneinträge und entfernt null-Werte aus den IDs")
		void getList_filtertNull() {
			final var ids = Arrays.asList(ID_SCHUELER, null, 43L);
			when(repository.getListWithTelefonnummerBySchuelerIds(List.of(ID_SCHUELER, 43L))).thenReturn(List.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.getListWithTelefonnummerBySchuelerIds(ids)).containsExactly(apiModel);
		}

		@Test
		@DisplayName("Liefert bei null eine leere Liste ohne Datenbankzugriff")
		void getList_null() {
			assertThat(service.getListWithTelefonnummerBySchuelerIds(null)).isEmpty();
			verifyNoInteractions(repository);
		}

	}

	@Nested
	@DisplayName("getById")
	class GetById {

		@Test
		@DisplayName("Liefert den gemappten Telefoneintrag")
		void getById_gefunden() {
			when(repository.findById(ID)).thenReturn(Optional.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.getById(ID)).isSameAs(apiModel);
		}

		@Test
		@DisplayName("Bricht mit 404 ab, wenn der Telefoneintrag nicht existiert")
		void getById_nichtGefunden() {
			when(repository.findById(ID)).thenReturn(Optional.empty());

			final var thrown = catchThrowable(() -> service.getById(ID));

			assertApiOperationException(thrown, Status.NOT_FOUND, "Ein Telefoneintrag mit der ID 5 wurde nicht gefunden.");
		}

	}

	@Nested
	@DisplayName("create")
	class Create {

		@Test
		@DisplayName("Legt den Telefoneintrag an, wenn Schüler und Telefonart existieren")
		void create_success() {
			final var request = createRequest(ID_TELEFONART);
			when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
			when(telefonartRepository.existsById(ID_TELEFONART)).thenReturn(true);
			when(mapper.toDomain(ID_SCHUELER, request)).thenReturn(entity);
			when(repository.create(entity)).thenReturn(entity);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.create(ID_SCHUELER, request)).isSameAs(apiModel);
		}

		@Test
		@DisplayName("Legt den Telefoneintrag ohne Telefonart an, ohne die Telefonart zu prüfen")
		void create_ohneTelefonart() {
			final var request = createRequest(null);
			when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
			when(mapper.toDomain(ID_SCHUELER, request)).thenReturn(entity);
			when(repository.create(entity)).thenReturn(entity);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.create(ID_SCHUELER, request)).isSameAs(apiModel);
			verifyNoInteractions(telefonartRepository);
		}

		@Test
		@DisplayName("Bricht mit 404 ab, wenn der Schüler nicht existiert")
		void create_schuelerFehlt() {
			final var request = createRequest(ID_TELEFONART);
			when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(false);

			final var thrown = catchThrowable(() -> service.create(ID_SCHUELER, request));

			assertApiOperationException(thrown, Status.NOT_FOUND, "Ein Schüler mit der ID 42 wurde nicht gefunden.");
			verify(repository, never()).create(any(DTOSchuelerTelefon.class));
		}

		@Test
		@DisplayName("Bricht mit 400 ab, wenn die ID der Telefonart negativ ist")
		void create_telefonartUngueltig() {
			final var request = createRequest(-1L);
			when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);

			final var thrown = catchThrowable(() -> service.create(ID_SCHUELER, request));

			assertApiOperationException(thrown, Status.BAD_REQUEST, "Die ID -1 ist keine gültige ID für eine Telefonart.");
			verifyNoInteractions(telefonartRepository);
		}

		@Test
		@DisplayName("Bricht mit 404 ab, wenn die Telefonart nicht existiert")
		void create_telefonartFehlt() {
			final var request = createRequest(ID_TELEFONART);
			when(schuelerRepository.existsById(ID_SCHUELER)).thenReturn(true);
			when(telefonartRepository.existsById(ID_TELEFONART)).thenReturn(false);

			final var thrown = catchThrowable(() -> service.create(ID_SCHUELER, request));

			assertApiOperationException(thrown, Status.NOT_FOUND, "Eine Telefonart mit der ID 3 wurde nicht gefunden.");
			verify(repository, never()).create(any(DTOSchuelerTelefon.class));
		}

	}

	@Nested
	@DisplayName("patch")
	class Patch {

		@Test
		@DisplayName("Wendet den Patch an und liefert den geänderten Telefoneintrag")
		void patch_success() {
			final var request = new SchuelerTelefonPatchRequest();
			request.idTelefonArt = JsonNullable.of(ID_TELEFONART);
			when(repository.findById(ID)).thenReturn(Optional.of(entity));
			when(telefonartRepository.existsById(ID_TELEFONART)).thenReturn(true);
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(ID, request)).isSameAs(apiModel);
			verify(mapper).patch(request, entity);
		}

		@Test
		@DisplayName("Prüft die Telefonart nicht, wenn sie nicht gepatcht wird")
		void patch_ohneTelefonart() {
			final var request = new SchuelerTelefonPatchRequest();
			request.telefonnummer = JsonNullable.of("0228-999");
			when(repository.findById(ID)).thenReturn(Optional.of(entity));
			when(mapper.toApi(entity)).thenReturn(apiModel);

			assertThat(service.patch(ID, request)).isSameAs(apiModel);
			verifyNoInteractions(telefonartRepository);
		}

		@Test
		@DisplayName("Bricht mit 404 ab, wenn der Telefoneintrag nicht existiert")
		void patch_nichtGefunden() {
			final var request = new SchuelerTelefonPatchRequest();
			when(repository.findById(ID)).thenReturn(Optional.empty());

			final var thrown = catchThrowable(() -> service.patch(ID, request));

			assertApiOperationException(thrown, Status.NOT_FOUND, "Ein Telefoneintrag mit der ID 5 wurde nicht gefunden.");
			verify(mapper, never()).patch(any(), any());
		}

		@Test
		@DisplayName("Bricht mit 400 ab, wenn die ID der Telefonart negativ ist")
		void patch_telefonartUngueltig() {
			final var request = new SchuelerTelefonPatchRequest();
			request.idTelefonArt = JsonNullable.of(-1L);
			when(repository.findById(ID)).thenReturn(Optional.of(entity));

			final var thrown = catchThrowable(() -> service.patch(ID, request));

			assertApiOperationException(thrown, Status.BAD_REQUEST, "Die ID -1 ist keine gültige ID für eine Telefonart.");
			verify(mapper, never()).patch(any(), any());
		}

		@Test
		@DisplayName("Bricht mit 404 ab, wenn die Telefonart nicht existiert")
		void patch_telefonartFehlt() {
			final var request = new SchuelerTelefonPatchRequest();
			request.idTelefonArt = JsonNullable.of(ID_TELEFONART);
			when(repository.findById(ID)).thenReturn(Optional.of(entity));
			when(telefonartRepository.existsById(ID_TELEFONART)).thenReturn(false);

			final var thrown = catchThrowable(() -> service.patch(ID, request));

			assertApiOperationException(thrown, Status.NOT_FOUND, "Eine Telefonart mit der ID 3 wurde nicht gefunden.");
			verify(mapper, never()).patch(any(), any());
		}

	}

	@Nested
	@DisplayName("deleteMultiple")
	class DeleteMultiple {

		@Test
		@DisplayName("Löscht die gefundenen Einträge gesammelt, meldet nicht gefundene IDs als Fehler und beantwortet doppelte IDs einmal, sortiert nach ID")
		void deleteMultiple_teilweiseGefunden() {
			when(repository.findListByIds(List.of(9L, ID))).thenReturn(List.of(entity));
			when(repository.delete(List.of(entity))).thenReturn(List.of(entity));

			final var result = service.deleteMultiple(List.of(9L, ID, 9L));

			assertThat(result)
					.extracting(r -> r.id, r -> r.success)
					.containsExactly(tuple(ID, true), tuple(9L, false));
		}

		@Test
		@DisplayName("Liefert bei leerer Liste eine leere Antwort")
		void deleteMultiple_leer() {
			assertThat(service.deleteMultiple(List.of())).isEmpty();
		}

		@Test
		@DisplayName("Bricht bei null mit 400 ab")
		void deleteMultiple_null() {
			final var thrown = catchThrowable(() -> service.deleteMultiple(null));

			assertApiOperationException(thrown, Status.BAD_REQUEST, "Die Liste der zu löschenden IDs darf nicht null sein und keine null-Werte enthalten.");
			verifyNoInteractions(repository);
		}

		@Test
		@DisplayName("Bricht bei null-Werten in der Liste mit 400 ab")
		void deleteMultiple_nullWerte() {
			final var ids = Arrays.asList(ID, null);

			final var thrown = catchThrowable(() -> service.deleteMultiple(ids));

			assertApiOperationException(thrown, Status.BAD_REQUEST, "Die Liste der zu löschenden IDs darf nicht null sein und keine null-Werte enthalten.");
			verify(repository, never()).findListByIds(anyCollection());
		}

	}

}
