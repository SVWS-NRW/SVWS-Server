package de.svws_nrw.controller.schule.katalog.beschaeftigungsart;

import java.util.List;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Beschaeftigungsart;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartCreateRequest;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartPatchRequest;
import de.svws_nrw.service.schule.katalog.beschaeftigungsart.BeschaeftigungsartService;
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
class BeschaeftigungsartControllerImplTest {

	@Mock
	private BeschaeftigungsartService beschaeftigungsartService;

	@InjectMocks
	private BeschaeftigungsartControllerImpl beschaeftigungsartControllerImpl;

	// -------------------------------------------------------------------------
	// getAll
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("getAll | Erfolg")
	void getAll() {
		when(beschaeftigungsartService.getAll())
				.thenReturn(List.of(new Beschaeftigungsart()));

		try (var result = beschaeftigungsartControllerImpl.getAll()) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	// -------------------------------------------------------------------------
	// create
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("create | Erfolg")
	void create() {
		when(beschaeftigungsartService.create(any(BeschaeftigungsartCreateRequest.class)))
				.thenReturn(new Beschaeftigungsart());

		try (var result = beschaeftigungsartControllerImpl.create(createRequest("Praktikant"))) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Erfolg - nur Bezeichnung gesetzt")
	void create_nurBezeichnung() {
		final var request = new BeschaeftigungsartCreateRequest();
		request.bezeichnung = "Praktikant";

		when(beschaeftigungsartService.create(any(BeschaeftigungsartCreateRequest.class)))
				.thenReturn(new Beschaeftigungsart());

		try (var result = beschaeftigungsartControllerImpl.create(request)) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung leer")
	void create_bezeichnungLeer() {
		assertThat(catchThrowable(() ->
				beschaeftigungsartControllerImpl.create(createRequest(""))))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung fehlt")
	void create_bezeichnungFehlt() {
		assertThat(catchThrowable(() ->
				beschaeftigungsartControllerImpl.create(createRequest(null))))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung zu lang")
	void create_bezeichnungZuLang() {
		assertThat(catchThrowable(() ->
				beschaeftigungsartControllerImpl.create(createRequest("x".repeat(BeschaeftigungsartCreateRequest.BEZEICHNUNG_MAX_LENGTH + 1)))))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung mit führenden Leerzeichen")
	void create_bezeichnungMitLeerzeichen() {
		assertThat(catchThrowable(() ->
				beschaeftigungsartControllerImpl.create(createRequest(" Praktikant"))))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	// -------------------------------------------------------------------------
	// patch
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("patch | Erfolg")
	void patch() {
		when(beschaeftigungsartService.patch(anyLong(), any(BeschaeftigungsartPatchRequest.class)))
				.thenReturn(new Beschaeftigungsart());

		try (var result = beschaeftigungsartControllerImpl.patch(1L, createPatchWithBezeichnung("Auszubildender"))) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	@Test
	@DisplayName("patch | Failed - Bezeichnung leer")
	void patch_bezeichnungLeer() {
		assertThat(catchThrowable(() ->
				beschaeftigungsartControllerImpl.patch(1L, createPatchWithBezeichnung(""))))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - Sortierung null")
	void patch_sortierungNull() {
		final var patch = new BeschaeftigungsartPatchRequest();
		patch.sortierung = JsonNullable.of(null);

		assertThat(catchThrowable(() ->
				beschaeftigungsartControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - istSichtbar null")
	void patch_istSichtbarNull() {
		final var patch = new BeschaeftigungsartPatchRequest();
		patch.istSichtbar = JsonNullable.of(null);

		assertThat(catchThrowable(() ->
				beschaeftigungsartControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Erfolg ohne gesetzte Felder")
	void patch_undefined() {
		when(beschaeftigungsartService.patch(anyLong(), any(BeschaeftigungsartPatchRequest.class)))
				.thenReturn(new Beschaeftigungsart());

		try (var result = beschaeftigungsartControllerImpl.patch(1L, new BeschaeftigungsartPatchRequest())) {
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

		when(beschaeftigungsartService.delete(ids))
				.thenReturn(List.of(new LongIdOperationResponse()));

		try (var result = beschaeftigungsartControllerImpl.delete(ids)) {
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

	private BeschaeftigungsartCreateRequest createRequest(final String bezeichnung) {
		final var dto = new BeschaeftigungsartCreateRequest();
		dto.bezeichnung = bezeichnung;
		dto.sortierung = 1;
		dto.istSichtbar = true;
		return dto;
	}

	private BeschaeftigungsartPatchRequest createPatchWithBezeichnung(final String bezeichnung) {
		final var dto = new BeschaeftigungsartPatchRequest();
		dto.bezeichnung = JsonNullable.of(bezeichnung);
		return dto;
	}

}
