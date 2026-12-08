package de.svws_nrw.controller.lehrer.unterrichtsfach;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.openapitools.jackson.nullable.JsonNullableModule;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtsfach;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachBatchPatchRequest;
import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachCreateRequest;
import de.svws_nrw.service.lehrer.unterrichtsfach.LehrerUnterrichtsfachService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse testet das Anlegen und Ändern mehrerer Einträge mit der Klasse {@link LehrerUnterrichtsfachControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für LehrerUnterrichtsfachControllerImpl")
class LehrerUnterrichtsfachControllerImplTest {

	@Mock
	private LehrerUnterrichtsfachService service;

	@InjectMocks
	private LehrerUnterrichtsfachControllerImpl controller;

	@Test
	@DisplayName("createMultiple: Ein unvollständiger Request wird abgelehnt, ohne den Service aufzurufen")
	void createMultiple_ungueltig() {
		final var createRequests = List.of(new LehrerUnterrichtsfachCreateRequest());

		assertThatThrownBy(() -> controller.createMultiple(createRequests)).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("patchMultiple: Ein aus JSON gelesener Patch mit ID wird akzeptiert und liefert 200 OK")
	void patchMultiple() throws Exception {
		final var patch = new ObjectMapper().registerModule(new JsonNullableModule())
				.readValue("{\"id\":5,\"istSek1\":true}", LehrerUnterrichtsfachBatchPatchRequest.class);
		final var daten = List.of(new LehrerUnterrichtsfach());
		when(service.patchMultiple(List.of(patch))).thenReturn(daten);

		try (var response = controller.patchMultiple(List.of(patch))) {
			assertThat(patch.id).isEqualTo(5L);
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(daten);
		}
	}

	@Test
	@DisplayName("patchMultiple: Ein Patch ohne ID wird abgelehnt, ohne den Service aufzurufen")
	void patchMultiple_ohneId() {
		final var patches = List.of(new LehrerUnterrichtsfachBatchPatchRequest());

		assertThatThrownBy(() -> controller.patchMultiple(patches)).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

}
