package de.svws_nrw.controller.schule.katalog.entlassgrund;

import java.util.List;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.kataloge.KatalogEntlassgrund;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundCreateRequest;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundPatchRequest;
import de.svws_nrw.service.schule.katalog.entlassgrund.EntlassgrundService;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntlassgrundControllerImplTest {

	@Mock
	private EntlassgrundService entlassgrundService;

	@InjectMocks
	private EntlassgrundControllerImpl entlassgrundControllerImpl;

	// -------------------------------------------------------------------------
	// getAll
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("getAll | Erfolg")
	void getAll() {
		when(entlassgrundService.getAll())
				.thenReturn(List.of(new KatalogEntlassgrund()));

		try (var result = entlassgrundControllerImpl.getAll()) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	// -------------------------------------------------------------------------
	// create
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("create | Erfolg")
	void create() {
		when(entlassgrundService.create(any(EntlassgrundCreateRequest.class)))
				.thenReturn(new KatalogEntlassgrund());

		try (var result = entlassgrundControllerImpl.create(createRequest("Abschluss"))) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Erfolg - nur Bezeichnung gesetzt")
	void create_nurBezeichnung() {
		final var request = new EntlassgrundCreateRequest();
		request.bezeichnung = "Abschluss";

		when(entlassgrundService.create(any(EntlassgrundCreateRequest.class)))
				.thenReturn(new KatalogEntlassgrund());

		try (var result = entlassgrundControllerImpl.create(request)) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung leer")
	void create_bezeichnungLeer() {
		final var request = createRequest("");

		assertThat(catchThrowable(() ->
				entlassgrundControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung fehlt")
	void create_bezeichnungFehlt() {
		final var request = createRequest(null);

		assertThat(catchThrowable(() ->
				entlassgrundControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung zu lang")
	void create_bezeichnungZuLang() {
		final var request = createRequest("x".repeat(EntlassgrundCreateRequest.BEZEICHNUNG_MAX_LENGTH + 1));

		assertThat(catchThrowable(() ->
				entlassgrundControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung mit führenden Leerzeichen")
	void create_bezeichnungMitLeerzeichen() {
		final var request = createRequest(" Abschluss");

		assertThat(catchThrowable(() ->
				entlassgrundControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	// -------------------------------------------------------------------------
	// patch
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("patch | Erfolg")
	void patch() {
		when(entlassgrundService.patch(anyLong(), any(EntlassgrundPatchRequest.class)))
				.thenReturn(new KatalogEntlassgrund());
		final var patch = new EntlassgrundPatchRequest();
		patch.sortierung = JsonNullable.of(2);

		try (var result = entlassgrundControllerImpl.patch(1L, patch)) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	@Test
	@DisplayName("patch | Failed - Sortierung null")
	void patch_sortierungNull() {
		final var patch = new EntlassgrundPatchRequest();
		patch.sortierung = JsonNullable.of(null);

		assertThat(catchThrowable(() ->
				entlassgrundControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - istSichtbar null")
	void patch_istSichtbarNull() {
		final var patch = new EntlassgrundPatchRequest();
		patch.istSichtbar = JsonNullable.of(null);

		assertThat(catchThrowable(() ->
				entlassgrundControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Erfolg ohne gesetzte Felder")
	void patch_undefined() {
		when(entlassgrundService.patch(anyLong(), any(EntlassgrundPatchRequest.class)))
				.thenReturn(new KatalogEntlassgrund());

		try (var result = entlassgrundControllerImpl.patch(1L, new EntlassgrundPatchRequest())) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	// -------------------------------------------------------------------------
	// delete
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("delete | Erfolg")
	void delete() {
		final List<Long> ids = List.of(1L);

		when(entlassgrundService.delete(ids))
				.thenReturn(List.of(new LongIdOperationResponse()));

		try (var result = entlassgrundControllerImpl.delete(ids)) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	// -------------------------------------------------------------------------
	// Hilfsmethoden
	// -------------------------------------------------------------------------

	private static void assertApplicationJsonResponse(
			final Response response,
			final int expectedStatus) {
		assertThat(response)
				.hasFieldOrPropertyWithValue("status", expectedStatus)
				.hasFieldOrProperty("entity");

		assertThat(response.getMediaType())
				.isNotNull()
				.satisfies(mediaType ->
						assertThat(mediaType.isCompatible(MediaType.APPLICATION_JSON_TYPE))
								.isTrue());
	}

	private EntlassgrundCreateRequest createRequest(final String bezeichnung) {
		final var dto = new EntlassgrundCreateRequest();
		dto.bezeichnung = bezeichnung;
		dto.sortierung = 1;
		dto.istSichtbar = true;
		return dto;
	}

}
