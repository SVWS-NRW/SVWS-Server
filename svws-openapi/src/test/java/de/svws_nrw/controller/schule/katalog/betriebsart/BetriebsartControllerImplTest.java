package de.svws_nrw.controller.schule.katalog.betriebsart;

import java.util.List;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Betriebsart;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartCreateRequest;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartPatchRequest;
import de.svws_nrw.service.schule.katalog.betriebsart.BetriebsartService;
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
class BetriebsartControllerImplTest {

	@Mock
	private BetriebsartService betriebsartService;

	@InjectMocks
	private BetriebsartControllerImpl betriebsartControllerImpl;

	// -------------------------------------------------------------------------
	// getAll
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("getAll | Erfolg")
	void getAll() {
		when(betriebsartService.getAll())
				.thenReturn(List.of(new Betriebsart()));

		try (var result = betriebsartControllerImpl.getAll()) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	// -------------------------------------------------------------------------
	// create
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("create | Erfolg")
	void create() {
		when(betriebsartService.create(any(BetriebsartCreateRequest.class)))
				.thenReturn(new Betriebsart());

		try (var result = betriebsartControllerImpl.create(createRequest("Kammer"))) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Erfolg - nur Bezeichnung gesetzt")
	void create_nurBezeichnung() {
		final var request = new BetriebsartCreateRequest();
		request.bezeichnung = "Kammer";

		when(betriebsartService.create(any(BetriebsartCreateRequest.class)))
				.thenReturn(new Betriebsart());

		try (var result = betriebsartControllerImpl.create(request)) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung leer")
	void create_bezeichnungLeer() {
		final var request = createRequest("");

		assertThat(catchThrowable(() ->
				betriebsartControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung fehlt")
	void create_bezeichnungFehlt() {
		final var request = createRequest(null);

		assertThat(catchThrowable(() ->
				betriebsartControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung zu lang")
	void create_bezeichnungZuLang() {
		final var request = createRequest("x".repeat(BetriebsartCreateRequest.BEZEICHNUNG_MAX_LENGTH + 1));

		assertThat(catchThrowable(() ->
				betriebsartControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung mit führenden Leerzeichen")
	void create_bezeichnungMitLeerzeichen() {
		final var request = createRequest(" Kammer");

		assertThat(catchThrowable(() ->
				betriebsartControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	// -------------------------------------------------------------------------
	// patch
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("patch | Erfolg")
	void patch() {
		when(betriebsartService.patch(anyLong(), any(BetriebsartPatchRequest.class)))
				.thenReturn(new Betriebsart());

		try (var result = betriebsartControllerImpl.patch(1L, createPatchWithBezeichnung("Handwerk"))) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	@Test
	@DisplayName("patch | Failed - Bezeichnung leer")
	void patch_bezeichnungLeer() {
		final var patch = createPatchWithBezeichnung("");

		assertThat(catchThrowable(() ->
				betriebsartControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - Sortierung null")
	void patch_sortierungNull() {
		final var patch = new BetriebsartPatchRequest();
		patch.sortierung = JsonNullable.of(null);

		assertThat(catchThrowable(() ->
				betriebsartControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - istSichtbar null")
	void patch_istSichtbarNull() {
		final var patch = new BetriebsartPatchRequest();
		patch.istSichtbar = JsonNullable.of(null);

		assertThat(catchThrowable(() ->
				betriebsartControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Erfolg ohne gesetzte Felder")
	void patch_undefined() {
		when(betriebsartService.patch(anyLong(), any(BetriebsartPatchRequest.class)))
				.thenReturn(new Betriebsart());

		try (var result = betriebsartControllerImpl.patch(1L, new BetriebsartPatchRequest())) {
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

		when(betriebsartService.delete(ids))
				.thenReturn(List.of(new LongIdOperationResponse()));

		try (var result = betriebsartControllerImpl.delete(ids)) {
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

	private BetriebsartCreateRequest createRequest(final String bezeichnung) {
		final var dto = new BetriebsartCreateRequest();
		dto.bezeichnung = bezeichnung;
		dto.sortierung = 1;
		dto.istSichtbar = true;
		return dto;
	}

	private BetriebsartPatchRequest createPatchWithBezeichnung(final String bezeichnung) {
		final var dto = new BetriebsartPatchRequest();
		dto.bezeichnung = JsonNullable.of(bezeichnung);
		return dto;
	}

}
