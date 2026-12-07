package de.svws_nrw.controller.schule.katalog.vermerkart;

import java.util.List;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.VermerkartEintrag;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartCreateRequest;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartPatchRequest;
import de.svws_nrw.service.schule.katalog.vermerkart.VermerkartService;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VermerkartControllerImplTest {

	@Mock
	private VermerkartService vermerkartService;

	@InjectMocks
	private VermerkartControllerImpl vermerkartControllerImpl;

	// -------------------------------------------------------------------------
	// getAll
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("getAll | Erfolg")
	void getAll() {
		when(vermerkartService.getAll())
				.thenReturn(List.of(new VermerkartEintrag()));

		try (var result = vermerkartControllerImpl.getAll()) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	// -------------------------------------------------------------------------
	// create
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("create | Erfolg")
	void create() {
		when(vermerkartService.create(any(VermerkartCreateRequest.class)))
				.thenReturn(new VermerkartEintrag());

		try (var result = vermerkartControllerImpl.create(createRequest("OGS"))) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Erfolg - nur Bezeichnung gesetzt")
	void create_nurBezeichnung() {
		final var request = new VermerkartCreateRequest();
		request.bezeichnung = "OGS";

		when(vermerkartService.create(any(VermerkartCreateRequest.class)))
				.thenReturn(new VermerkartEintrag());

		try (var result = vermerkartControllerImpl.create(request)) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung leer")
	void create_bezeichnungLeer() {
		final var request = createRequest("");

		assertThat(catchThrowable(() ->
				vermerkartControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung fehlt")
	void create_bezeichnungFehlt() {
		final var request = createRequest(null);

		assertThat(catchThrowable(() ->
				vermerkartControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung zu lang")
	void create_bezeichnungZuLang() {
		final var request = createRequest("x".repeat(VermerkartCreateRequest.BEZEICHNUNG_MAX_LENGTH + 1));

		assertThat(catchThrowable(() ->
				vermerkartControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung mit führenden Leerzeichen")
	void create_bezeichnungMitLeerzeichen() {
		final var request = createRequest(" OGS");

		assertThat(catchThrowable(() ->
				vermerkartControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	// -------------------------------------------------------------------------
	// patch
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("patch | Erfolg")
	void patch() {
		final var patch = createPatchWithBezeichnung("Betreuung");
		when(vermerkartService.patch(1L, patch))
				.thenReturn(new VermerkartEintrag());

		try (var result = vermerkartControllerImpl.patch(1L, patch)) {
			assertApplicationJsonResponse(result, 200);
		}
		verify(vermerkartService).patch(1L, patch);
	}

	@Test
	@DisplayName("patch | Failed - Bezeichnung leer")
	void patch_bezeichnungLeer() {
		final var patch = createPatchWithBezeichnung("");

		assertThat(catchThrowable(() ->
				vermerkartControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - Sortierung null")
	void patch_sortierungNull() {
		final var patch = new VermerkartPatchRequest();
		patch.sortierung = JsonNullable.of(null);

		assertThat(catchThrowable(() ->
				vermerkartControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - istSichtbar null")
	void patch_istSichtbarNull() {
		final var patch = new VermerkartPatchRequest();
		patch.istSichtbar = JsonNullable.of(null);

		assertThat(catchThrowable(() ->
				vermerkartControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Erfolg ohne gesetzte Felder")
	void patch_undefined() {
		try (var result = vermerkartControllerImpl.patch(1L, new VermerkartPatchRequest())) {
			assertThat(result.getStatus()).isEqualTo(200);
		}
	}

	// -------------------------------------------------------------------------
	// delete
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("delete | Erfolg")
	void delete() {
		final var ids = List.of(1L);

		when(vermerkartService.delete(ids))
				.thenReturn(List.of(new LongIdOperationResponse()));

		try (var result = vermerkartControllerImpl.delete(ids)) {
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

	private VermerkartCreateRequest createRequest(final String bezeichnung) {
		final var dto = new VermerkartCreateRequest();
		dto.bezeichnung = bezeichnung;
		dto.sortierung = 1;
		dto.istSichtbar = true;
		return dto;
	}

	private VermerkartPatchRequest createPatchWithBezeichnung(final String bezeichnung) {
		final var dto = new VermerkartPatchRequest();
		dto.bezeichnung = JsonNullable.of(bezeichnung);
		return dto;
	}

}
