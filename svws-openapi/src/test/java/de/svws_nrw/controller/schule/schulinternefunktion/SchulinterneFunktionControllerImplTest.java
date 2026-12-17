package de.svws_nrw.controller.schule.schulinternefunktion;

import java.util.List;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.SchulinterneFunktion;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionCreateRequest;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionPatchRequest;
import de.svws_nrw.service.schule.schulinternefunktion.SchulinterneFunktionService;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchulinterneFunktionControllerImplTest {

	@Mock
	private SchulinterneFunktionService service;

	@InjectMocks
	private SchulinterneFunktionControllerImpl controller;

	private static SchulinterneFunktionCreateRequest createRequest(final String bezeichnung) {
		final var request = new SchulinterneFunktionCreateRequest();
		request.bezeichnung = bezeichnung;
		return request;
	}

	private static SchulinterneFunktionPatchRequest patchRequest(final String bezeichnung) {
		final var request = new SchulinterneFunktionPatchRequest();
		request.bezeichnung = JsonNullable.of(bezeichnung);
		return request;
	}

	private static void assertApplicationJsonResponse(final Response response, final int status) {
		assertThat(response)
				.returns(status, Response::getStatus)
				.returns(MediaType.APPLICATION_JSON_TYPE, Response::getMediaType);
	}

	@Test
	@DisplayName("getAll | 200")
	void getAll_returnsOk() {
		when(service.getAll()).thenReturn(List.of(new SchulinterneFunktion()));

		try (var result = controller.getAll()) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	@Test
	@DisplayName("create | 201")
	void create_returnsCreated() {
		final var request = createRequest("Schulverwaltung");
		when(service.create(request)).thenReturn(new SchulinterneFunktion());

		try (var result = controller.create(request)) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "   ", " Beratung", "Beratung " })
	@DisplayName("create | ungültige Bezeichnung wird abgelehnt")
	void create_invalidBezeichnung_isRejected(final String bezeichnung) {
		final var request = createRequest(bezeichnung);

		final var thrown = catchThrowable(() -> controller.create(request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("create | zu lange Bezeichnung wird abgelehnt")
	void create_bezeichnungTooLong_isRejected() {
		final var request = createRequest("x".repeat(SchulinterneFunktionCreateRequest.BEZEICHNUNG_MAX_LENGTH + 1));

		final var thrown = catchThrowable(() -> controller.create(request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("create | istSichtbar null wird abgelehnt")
	void create_istSichtbarNull_isRejected() {
		final var request = createRequest("Beratung");
		request.istSichtbar = null;

		final var thrown = catchThrowable(() -> controller.create(request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch | 200 mit Body")
	void patch_returnsOkWithBody() {
		final var request = patchRequest("Beratung");
		final var funktion = new SchulinterneFunktion();
		when(service.patch(1L, request)).thenReturn(funktion);

		try (var result = controller.patch(1L, request)) {
			assertApplicationJsonResponse(result, 200);
			assertThat(result.getEntity()).isSameAs(funktion);
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "", " Beratung" })
	@DisplayName("patch | ungültige Bezeichnung wird abgelehnt")
	void patch_invalidBezeichnung_isRejected(final String bezeichnung) {
		final var request = patchRequest(bezeichnung);

		final var thrown = catchThrowable(() -> controller.patch(1L, request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch | sortierung null wird abgelehnt")
	void patch_sortierungNull_isRejected() {
		final var request = new SchulinterneFunktionPatchRequest();
		request.sortierung = JsonNullable.of(null);

		final var thrown = catchThrowable(() -> controller.patch(1L, request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch | istSichtbar null wird abgelehnt")
	void patch_istSichtbarNull_isRejected() {
		final var request = new SchulinterneFunktionPatchRequest();
		request.istSichtbar = JsonNullable.of(null);

		final var thrown = catchThrowable(() -> controller.patch(1L, request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("delete | 200")
	void delete_returnsOk() {
		final var ids = List.of(1L);
		when(service.delete(ids)).thenReturn(List.of(new LongIdOperationResponse()));

		try (var result = controller.delete(ids)) {
			assertApplicationJsonResponse(result, 200);
		}
	}

}
