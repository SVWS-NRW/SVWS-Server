package de.svws_nrw.controller.schule.katalog.floskelgruppe;

import java.util.List;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Floskelgruppe;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppeCreateRequest;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppePatchRequest;
import de.svws_nrw.service.schule.katalog.floskelgruppe.FloskelgruppeService;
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
class FloskelgruppeControllerImplTest {

	@Mock
	private FloskelgruppeService floskelgruppeService;

	@InjectMocks
	private FloskelgruppeControllerImpl floskelgruppeControllerImpl;

	// -------------------------------------------------------------------------
	// getAll
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("getAll | Erfolg")
	void getAll() {
		when(floskelgruppeService.getAll())
				.thenReturn(List.of(new Floskelgruppe()));

		try (var result = floskelgruppeControllerImpl.getAll()) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	// -------------------------------------------------------------------------
	// create
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("create | Erfolg")
	void create() {
		when(floskelgruppeService.create(any(FloskelgruppeCreateRequest.class)))
				.thenReturn(new Floskelgruppe());

		try (var result = floskelgruppeControllerImpl.create(createRequest("ALLG", "Allgemeine Floskeln"))) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Erfolg - mit Floskelgruppenart")
	void create_withFloskelgruppenart() {
		final var request = createRequest("ALLG", "Allgemeine Floskeln");
		request.idFloskelgruppenart = 1L;
		when(floskelgruppeService.create(any(FloskelgruppeCreateRequest.class)))
				.thenReturn(new Floskelgruppe());

		try (var result = floskelgruppeControllerImpl.create(request)) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@Test
	@DisplayName("create | Failed - Kürzel leer")
	void create_kuerzelEmpty() {
		final var request = createRequest("", "Allgemeine Floskeln");

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Kürzel fehlt")
	void create_kuerzelMissing() {
		final var request = createRequest(null, "Allgemeine Floskeln");

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Kürzel zu lang")
	void create_kuerzelTooLong() {
		final var request = createRequest("x".repeat(FloskelgruppeCreateRequest.KUERZEL_MAX_LENGTH + 1), "Allgemeine Floskeln");

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Kürzel mit führenden Leerzeichen")
	void create_kuerzelWithLeadingWhitespace() {
		final var request = createRequest(" ALLG", "Allgemeine Floskeln");

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung leer")
	void create_bezeichnungEmpty() {
		final var request = createRequest("ALLG", "");

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung fehlt")
	void create_bezeichnungMissing() {
		final var request = createRequest("ALLG", null);

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung zu lang")
	void create_bezeichnungTooLong() {
		final var request = createRequest("ALLG", "x".repeat(FloskelgruppeCreateRequest.BEZEICHNUNG_MAX_LENGTH + 1));

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("create | Failed - Bezeichnung mit führenden Leerzeichen")
	void create_bezeichnungWithLeadingWhitespace() {
		final var request = createRequest("ALLG", " Allgemeine Floskeln");

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.create(request)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	// -------------------------------------------------------------------------
	// patch
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("patch | Erfolg")
	void patch() {
		final var patch = createPatchWithBezeichnung("Bemerkungen");
		when(floskelgruppeService.patch(1L, patch))
				.thenReturn(new Floskelgruppe());

		try (var result = floskelgruppeControllerImpl.patch(1L, patch)) {
			assertApplicationJsonResponse(result, 200);
		}
		verify(floskelgruppeService).patch(1L, patch);
	}

	@Test
	@DisplayName("patch | Erfolg - Floskelgruppenart mit null entfernen")
	void patch_clearsFloskelgruppenart() {
		final var patch = new FloskelgruppePatchRequest();
		patch.idFloskelgruppenart = JsonNullable.of(null);
		when(floskelgruppeService.patch(1L, patch))
				.thenReturn(new Floskelgruppe());

		try (var result = floskelgruppeControllerImpl.patch(1L, patch)) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	@Test
	@DisplayName("patch | Erfolg ohne gesetzte Felder")
	void patch_undefined() {
		final var patch = new FloskelgruppePatchRequest();
		when(floskelgruppeService.patch(1L, patch))
				.thenReturn(new Floskelgruppe());

		try (var result = floskelgruppeControllerImpl.patch(1L, patch)) {
			assertThat(result.getStatus()).isEqualTo(200);
		}
	}

	@Test
	@DisplayName("patch | Failed - Kürzel leer")
	void patch_kuerzelEmpty() {
		final var patch = new FloskelgruppePatchRequest();
		patch.kuerzel = JsonNullable.of("");

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - Kürzel zu lang")
	void patch_kuerzelTooLong() {
		final var patch = new FloskelgruppePatchRequest();
		patch.kuerzel = JsonNullable.of("x".repeat(FloskelgruppeCreateRequest.KUERZEL_MAX_LENGTH + 1));

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - Bezeichnung leer")
	void patch_bezeichnungEmpty() {
		final var patch = createPatchWithBezeichnung("");

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patch | Failed - Bezeichnung zu lang")
	void patch_bezeichnungTooLong() {
		final var patch = createPatchWithBezeichnung("x".repeat(FloskelgruppeCreateRequest.BEZEICHNUNG_MAX_LENGTH + 1));

		assertThat(catchThrowable(() -> floskelgruppeControllerImpl.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	// -------------------------------------------------------------------------
	// delete
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("delete | Erfolg")
	void delete() {
		final var ids = List.of(1L);
		when(floskelgruppeService.delete(ids))
				.thenReturn(List.of(new LongIdOperationResponse()));

		try (var result = floskelgruppeControllerImpl.delete(ids)) {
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

	private static FloskelgruppeCreateRequest createRequest(final String kuerzel, final String bezeichnung) {
		final var dto = new FloskelgruppeCreateRequest();
		dto.kuerzel = kuerzel;
		dto.bezeichnung = bezeichnung;
		return dto;
	}

	private static FloskelgruppePatchRequest createPatchWithBezeichnung(final String bezeichnung) {
		final var dto = new FloskelgruppePatchRequest();
		dto.bezeichnung = JsonNullable.of(bezeichnung);
		return dto;
	}

}
