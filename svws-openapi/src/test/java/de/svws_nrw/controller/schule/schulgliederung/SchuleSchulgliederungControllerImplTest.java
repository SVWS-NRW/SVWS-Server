package de.svws_nrw.controller.schule.schulgliederung;

import java.util.List;

import de.svws_nrw.asd.data.schule.SchuleSchulgliederung;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungCreateRequest;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungPatchRequest;
import de.svws_nrw.service.schule.schulgliederung.SchuleSchulgliederungService;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchuleSchulgliederungControllerImplTest {

	@Mock
	private SchuleSchulgliederungService service;

	@InjectMocks
	private SchuleSchulgliederungControllerImpl controller;

	@Test
	@DisplayName("create | liefert 201 und die angelegte Schulgliederung")
	void create() {
		final var created = new SchuleSchulgliederung();
		final var request = new SchuleSchulgliederungCreateRequest();
		request.idSchulgliederung = 1001000L;
		when(service.create(request)).thenReturn(created);

		try (var result = controller.create(request)) {
			assertApplicationJsonResponse(result, 201);
			assertThat(result.getEntity()).isSameAs(created);
		}
	}

	@Test
	@DisplayName("create | ohne ID der Schulgliederung wird BAD_REQUEST geliefert, ohne den Service aufzurufen")
	void createOhneId() {
		assertThat(catchThrowable(() -> controller.create(new SchuleSchulgliederungCreateRequest())))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patch | liefert 200 und die geänderte Schulgliederung")
	void patch() {
		final var updated = new SchuleSchulgliederung();
		final var patch = new SchuleSchulgliederungPatchRequest();
		patch.sortierung = JsonNullable.of(3);
		when(service.patch(1L, patch)).thenReturn(updated);

		try (var result = controller.patch(1L, patch)) {
			assertApplicationJsonResponse(result, 200);
			assertThat(result.getEntity()).isSameAs(updated);
		}
	}

	@Test
	@DisplayName("patch | null für die Sichtbarkeit wird mit BAD_REQUEST abgelehnt, ohne den Service aufzurufen")
	void patchNull() {
		final var patch = new SchuleSchulgliederungPatchRequest();
		patch.istSichtbar = JsonNullable.of(null);

		assertThat(catchThrowable(() -> controller.patch(1L, patch)))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("delete | liefert 200 und das Ergebnis der Lösch-Operationen")
	void delete() {
		final var deleted = List.of(LongIdOperationResponse.ofSuccess(1L));
		when(service.deleteMultiple(List.of(1L))).thenReturn(deleted);

		try (var result = controller.delete(List.of(1L))) {
			assertApplicationJsonResponse(result, 200);
			assertThat(result.getEntity()).isEqualTo(deleted);
		}
		verify(service).deleteMultiple(List.of(1L));
	}

	private static void assertApplicationJsonResponse(final Response response, final int expectedStatus) {
		assertThat(response)
				.hasFieldOrPropertyWithValue("status", expectedStatus)
				.hasFieldOrProperty("entity");
		assertThat(response.getMediaType())
				.isNotNull()
				.satisfies(mediaType -> assertThat(mediaType.isCompatible(MediaType.APPLICATION_JSON_TYPE)).isTrue());
	}

}
