package de.svws_nrw.controller.schule.katalog.kindergarten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Kindergarten;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenCreateRequest;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenPatchRequest;
import de.svws_nrw.service.schule.katalog.kindergarten.KindergartenService;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Tests für den {@link KindergartenControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
class KindergartenControllerImplTest {

	@Mock
	private KindergartenService service;

	@InjectMocks
	private KindergartenControllerImpl controller;

	private static KindergartenCreateRequest createRequest(final String bezeichnung) {
		final var request = new KindergartenCreateRequest();
		request.bezeichnung = bezeichnung;
		return request;
	}

	private static KindergartenPatchRequest patchRequest(final String bezeichnung) {
		final var request = new KindergartenPatchRequest();
		request.bezeichnung = JsonNullable.of(bezeichnung);
		return request;
	}

	private static void assertApplicationJsonResponse(final Response response, final int status) {
		assertThat(response)
				.returns(status, Response::getStatus)
				.returns(MediaType.APPLICATION_JSON_TYPE, Response::getMediaType);
	}

	@Test
	@DisplayName("getAll")
	void getAll() {
		when(service.getAll()).thenReturn(List.of(new Kindergarten()));

		try (var result = controller.getAll()) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	@Test
	@DisplayName("create")
	void create() {
		final var request = createRequest("Kita Sonnenschein");
		when(service.create(request)).thenReturn(new Kindergarten());

		try (var result = controller.create(request)) {
			assertApplicationJsonResponse(result, 201);
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "   ", " Kita", "Kita " })
	@DisplayName("create_invalidBezeichnung")
	void create_invalidBezeichnung(final String bezeichnung) {
		final var request = createRequest(bezeichnung);

		final var thrown = catchThrowable(() -> controller.create(request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("create_bezeichnungTooLong")
	void create_bezeichnungTooLong() {
		final var request = createRequest("x".repeat(101));

		final var thrown = catchThrowable(() -> controller.create(request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("create_emailTooLong")
	void create_emailTooLong() {
		final var request = createRequest("Kita Sonnenschein");
		request.email = "x".repeat(41);

		final var thrown = catchThrowable(() -> controller.create(request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch")
	void patch() {
		final var request = patchRequest("Kita Regenbogen");
		final var kindergarten = new Kindergarten();
		when(service.patch(1L, request)).thenReturn(kindergarten);

		try (var result = controller.patch(1L, request)) {
			assertApplicationJsonResponse(result, 200);
			assertThat(result.getEntity()).isSameAs(kindergarten);
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "", " Kita" })
	@DisplayName("patch_invalidBezeichnung")
	void patch_invalidBezeichnung(final String bezeichnung) {
		final var request = patchRequest(bezeichnung);

		final var thrown = catchThrowable(() -> controller.patch(1L, request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch_sortierungNull")
	void patch_sortierungNull() {
		final var request = new KindergartenPatchRequest();
		request.sortierung = JsonNullable.of(null);

		final var thrown = catchThrowable(() -> controller.patch(1L, request));

		assertThat(thrown).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch_optionalFieldNull")
	void patch_optionalFieldNull() {
		final var request = new KindergartenPatchRequest();
		request.email = JsonNullable.of(null);
		final var kindergarten = new Kindergarten();
		when(service.patch(1L, request)).thenReturn(kindergarten);

		try (var result = controller.patch(1L, request)) {
			assertApplicationJsonResponse(result, 200);
		}
	}

	@Test
	@DisplayName("delete")
	void delete() {
		final var ids = List.of(1L);
		when(service.delete(ids)).thenReturn(List.of(new LongIdOperationResponse()));

		try (var result = controller.delete(ids)) {
			assertApplicationJsonResponse(result, 200);
		}
	}

}
