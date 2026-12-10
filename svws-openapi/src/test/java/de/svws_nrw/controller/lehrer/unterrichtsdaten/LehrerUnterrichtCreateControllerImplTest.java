package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest;
import de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateResponse;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtCreateService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse testet den {@link LehrerUnterrichtCreateControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für LehrerUnterrichtCreateControllerImpl")
class LehrerUnterrichtCreateControllerImplTest {

	@Mock
	private LehrerUnterrichtCreateService service;

	@InjectMocks
	private LehrerUnterrichtCreateControllerImpl controller;

	@Test
	@DisplayName("pruefen: prüft ohne Anlegen und liefert 200 OK")
	void check() {
		final var daten = new LehrerUnterrichtCreateRequest();
		final var ergebnis = new LehrerUnterrichtCreateResponse();
		when(service.create(3L, daten, true)).thenReturn(ergebnis);

		try (var response = controller.check(3L, daten)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(ergebnis);
		}
	}

	@Test
	@DisplayName("anlegen: legt an und liefert 201 CREATED")
	void create() {
		final var daten = new LehrerUnterrichtCreateRequest();
		final var ergebnis = new LehrerUnterrichtCreateResponse();
		when(service.create(3L, daten, false)).thenReturn(ergebnis);

		try (var response = controller.create(3L, daten)) {
			assertThat(response.getStatus()).isEqualTo(Status.CREATED.getStatusCode());
			assertThat(response.getEntity()).isSameAs(ergebnis);
		}
	}

}
