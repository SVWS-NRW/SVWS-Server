package de.svws_nrw.controller.schule.katalog.floskel;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.schule.Floskel;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.floskel.FloskelCreateRequest;
import de.svws_nrw.service.schule.katalog.floskel.FloskelPatchRequest;
import de.svws_nrw.service.schule.katalog.floskel.FloskelService;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Named.named;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FloskelControllerImplTest {

	private static final long ID_FLOSKEL = 1L;

	/** Maximale Länge des Kürzels, entspricht der Spaltenlänge in Katalog_Floskeln. */
	private static final int KUERZEL_MAX_LENGTH = 10;

	@Mock
	private FloskelService service;

	@InjectMocks
	private FloskelControllerImpl controller;

	@Test
	@DisplayName("getAll | 200")
	void getAll() {
		when(service.getAll()).thenReturn(List.of(new Floskel()));

		try (var result = controller.getAll()) {
			assertApplicationJsonResponse(result, Response.Status.OK);
		}
	}

	@Test
	@DisplayName("create | 201")
	void create() {
		final var request = createRequest();
		when(service.create(request)).thenReturn(new Floskel());

		try (var result = controller.create(request)) {
			assertApplicationJsonResponse(result, Response.Status.CREATED);
		}
	}

	@ParameterizedTest(name = "create | BAD_REQUEST: {0}")
	@MethodSource("invalidCreateRequests")
	void create_invalid(final Consumer<FloskelCreateRequest> invalidate) {
		final var request = createRequest();
		invalidate.accept(request);

		assertThatThrownBy(() -> controller.create(request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch | 200")
	void patch() {
		final var request = new FloskelPatchRequest();
		request.text = JsonNullable.of("Neuer Text");
		when(service.patch(ID_FLOSKEL, request)).thenReturn(new Floskel());

		try (var result = controller.patch(ID_FLOSKEL, request)) {
			assertApplicationJsonResponse(result, Response.Status.OK);
		}
	}

	@Test
	@DisplayName("patch | 200 bei null für Fach und Niveau")
	void patch_clearsOptionalValues() {
		final var request = new FloskelPatchRequest();
		request.idFach = JsonNullable.of(null);
		request.niveau = JsonNullable.of(null);
		when(service.patch(ID_FLOSKEL, request)).thenReturn(new Floskel());

		try (var result = controller.patch(ID_FLOSKEL, request)) {
			assertApplicationJsonResponse(result, Response.Status.OK);
		}
	}

	@ParameterizedTest(name = "patch | BAD_REQUEST: {0}")
	@MethodSource("invalidPatchRequests")
	void patch_invalid(final Consumer<FloskelPatchRequest> invalidate) {
		final var request = new FloskelPatchRequest();
		invalidate.accept(request);

		assertThatThrownBy(() -> controller.patch(ID_FLOSKEL, request))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);

		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("delete | 200")
	void delete() {
		final var ids = List.of(ID_FLOSKEL);
		when(service.delete(ids)).thenReturn(List.of(new LongIdOperationResponse()));

		try (var result = controller.delete(ids)) {
			assertApplicationJsonResponse(result, Response.Status.OK);
		}
	}

	private static Stream<Arguments> invalidCreateRequests() {
		return Stream.of(
				invalidCreate("Kürzel fehlt", r -> r.kuerzel = null),
				invalidCreate("Kürzel leer", r -> r.kuerzel = ""),
				invalidCreate("Kürzel zu lang", r -> r.kuerzel = "x".repeat(KUERZEL_MAX_LENGTH + 1)),
				invalidCreate("Kürzel mit Leerzeichen am Rand", r -> r.kuerzel = " #103"),
				invalidCreate("Text fehlt", r -> r.text = null),
				invalidCreate("Text leer", r -> r.text = ""),
				invalidCreate("Jahrgänge null", r -> r.idsJahrgaenge = null),
				invalidCreate("Jahrgänge mit null-Eintrag", r -> r.idsJahrgaenge = Arrays.asList(1L, null)));
	}

	private static Stream<Arguments> invalidPatchRequests() {
		return Stream.of(
				invalidPatch("Kürzel null", r -> r.kuerzel = JsonNullable.of(null)),
				invalidPatch("Kürzel leer", r -> r.kuerzel = JsonNullable.of("")),
				invalidPatch("Kürzel zu lang", r -> r.kuerzel = JsonNullable.of("x".repeat(KUERZEL_MAX_LENGTH + 1))),
				invalidPatch("Kürzel mit Leerzeichen am Rand", r -> r.kuerzel = JsonNullable.of("#103 ")),
				invalidPatch("Text null", r -> r.text = JsonNullable.of(null)),
				invalidPatch("Text leer", r -> r.text = JsonNullable.of("")),
				invalidPatch("Floskelgruppe null", r -> r.idFloskelgruppe = JsonNullable.of(null)),
				invalidPatch("Sortierung null", r -> r.sortierung = JsonNullable.of(null)),
				invalidPatch("Jahrgänge null", r -> r.idsJahrgaenge = JsonNullable.of(null)),
				invalidPatch("Jahrgänge mit null-Eintrag", r -> r.idsJahrgaenge = JsonNullable.of(Arrays.asList(1L, null))));
	}

	private static Arguments invalidCreate(final String name, final Consumer<FloskelCreateRequest> invalidate) {
		return Arguments.of(named(name, invalidate));
	}

	private static Arguments invalidPatch(final String name, final Consumer<FloskelPatchRequest> invalidate) {
		return Arguments.of(named(name, invalidate));
	}

	private static FloskelCreateRequest createRequest() {
		final var request = new FloskelCreateRequest();
		request.kuerzel = "#103";
		request.text = "Text";
		return request;
	}

	private static void assertApplicationJsonResponse(final Response response, final Response.Status expectedStatus) {
		assertThat(response)
				.hasFieldOrPropertyWithValue("status", expectedStatus.getStatusCode())
				.hasFieldOrProperty("entity");
		assertThat(response.getMediaType())
				.isNotNull()
				.satisfies(mediaType -> assertThat(mediaType.isCompatible(MediaType.APPLICATION_JSON_TYPE))
						.isTrue());
	}

}
