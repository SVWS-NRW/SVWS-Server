package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtLehrerRequest;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtLehrerService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse testet den {@link LehrerUnterrichtLehrerControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für LehrerUnterrichtLehrerControllerImpl")
class LehrerUnterrichtLehrerControllerImplTest {

	@Mock
	private LehrerUnterrichtLehrerService service;

	@InjectMocks
	private LehrerUnterrichtLehrerControllerImpl controller;

	@Test
	@DisplayName("patch: trägt die Lehrkraft aus bzw. ersetzt sie und liefert 204 NO CONTENT")
	void patch() {
		final var daten = new LehrerUnterrichtLehrerRequest();

		try (var response = controller.patch(3L, daten)) {
			assertThat(response.getStatus()).isEqualTo(Status.NO_CONTENT.getStatusCode());
		}
		verify(service).patch(3L, daten);
	}

}
