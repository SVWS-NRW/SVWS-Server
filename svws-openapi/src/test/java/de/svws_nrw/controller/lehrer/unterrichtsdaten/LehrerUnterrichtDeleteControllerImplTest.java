package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteResponse;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtDeleteService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse testet den {@link LehrerUnterrichtDeleteControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für LehrerUnterrichtDeleteControllerImpl")
class LehrerUnterrichtDeleteControllerImplTest {

	@Mock
	private LehrerUnterrichtDeleteService service;

	@InjectMocks
	private LehrerUnterrichtDeleteControllerImpl controller;

	@Test
	@DisplayName("check: prüft ohne Entfernen und liefert 200 OK")
	void check() {
		final var daten = new LehrerUnterrichtDeleteRequest();
		final var ergebnis = new LehrerUnterrichtDeleteResponse();
		when(service.delete(3L, daten, true)).thenReturn(ergebnis);

		try (var response = controller.check(3L, daten)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(ergebnis);
		}
	}

	@Test
	@DisplayName("delete: entfernt und liefert 200 OK")
	void delete() {
		final var daten = new LehrerUnterrichtDeleteRequest();
		final var ergebnis = new LehrerUnterrichtDeleteResponse();
		when(service.delete(3L, daten, false)).thenReturn(ergebnis);

		try (var response = controller.delete(3L, daten)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(ergebnis);
		}
	}

}
