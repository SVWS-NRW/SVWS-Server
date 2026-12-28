package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartResponse;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtKursartService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse testet den {@link LehrerUnterrichtKursartControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für LehrerUnterrichtKursartControllerImpl")
class LehrerUnterrichtKursartControllerImplTest {

	@Mock
	private LehrerUnterrichtKursartService service;

	@InjectMocks
	private LehrerUnterrichtKursartControllerImpl controller;

	@Test
	@DisplayName("check: prüft ohne Änderung und liefert 200 OK")
	void check() {
		final var daten = new LehrerUnterrichtKursartRequest();
		final var ergebnis = new LehrerUnterrichtKursartResponse();
		when(service.patch(3L, daten, true)).thenReturn(ergebnis);

		try (var response = controller.check(3L, daten)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(ergebnis);
		}
	}

	@Test
	@DisplayName("patch: ändert die Kursart und liefert 200 OK")
	void patch() {
		final var daten = new LehrerUnterrichtKursartRequest();
		final var ergebnis = new LehrerUnterrichtKursartResponse();
		when(service.patch(3L, daten, false)).thenReturn(ergebnis);

		try (var response = controller.patch(3L, daten)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(ergebnis);
		}
	}

}
