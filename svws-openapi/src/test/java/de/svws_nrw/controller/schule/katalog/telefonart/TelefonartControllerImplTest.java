package de.svws_nrw.controller.schule.katalog.telefonart;

import java.util.List;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Telefonart;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartCreateRequest;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartPatchRequest;
import de.svws_nrw.service.schule.katalog.telefonart.TelefonartService;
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
class TelefonartControllerImplTest {

	@Mock
	private TelefonartService service;

	@InjectMocks
	private TelefonartControllerImpl controller;

	private static TelefonartCreateRequest createRequest(final String bezeichnung) {
		final var request = new TelefonartCreateRequest();
		request.bezeichnung = bezeichnung;
		return request;
	}

	private static TelefonartPatchRequest patchRequest(final String bezeichnung) {
		final var request = new TelefonartPatchRequest();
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
	void getAll() {
		when(service.getAll()).thenReturn(List.of(new Telefonart()));

		try (var result = controller.getAll()) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	@Test
	@DisplayName("create | 201")
	void create() {
		final var request = createRequest("Mobil");
		when(service.create(request)).thenReturn(new Telefonart());

		try (var result = controller.create(request)) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "   ", " Mobil", "Mobil " })
	@DisplayName("create | ungültige Bezeichnung wird abgelehnt")
	void create_invalidBezeichnung(final String bezeichnung) {
		final var request = createRequest(bezeichnung);

		final var thrown = catchThrowable(() -> controller.create(request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("create | zu lange Bezeichnung wird abgelehnt")
	void create_bezeichnungTooLong() {
		final var request = createRequest("x".repeat(TelefonartCreateRequest.BEZEICHNUNG_MAX_LENGTH + 1));

		final var thrown = catchThrowable(() -> controller.create(request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch | 200 mit Body")
	void patch() {
		final var request = patchRequest("Fax");
		final var telefonart = new Telefonart();
		when(service.patch(1L, request)).thenReturn(telefonart);

		try (var result = controller.patch(1L, request)) {
			assertApplicationJsonResponse(result, 200);
			assertThat(result.getEntity()).isSameAs(telefonart);
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "", " Fax" })
	@DisplayName("patch | ungültige Bezeichnung wird abgelehnt")
	void patch_invalidBezeichnung(final String bezeichnung) {
		final var request = patchRequest(bezeichnung);

		final var thrown = catchThrowable(() -> controller.patch(1L, request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch | sortierung null wird abgelehnt")
	void patch_sortierungNull() {
		final var request = new TelefonartPatchRequest();
		request.sortierung = JsonNullable.of(null);

		final var thrown = catchThrowable(() -> controller.patch(1L, request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("delete | 200")
	void delete() {
		final var ids = List.of(1L);
		when(service.delete(ids)).thenReturn(List.of(new LongIdOperationResponse()));

		try (var result = controller.delete(ids)) {
			assertApplicationJsonResponse(result, 200);
		}
	}

}
