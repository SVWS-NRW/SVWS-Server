package de.svws_nrw.controller.klassen.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.klassen.KlassenUnterrichtsdaten;
import de.svws_nrw.service.klassen.unterrichtsdaten.KlassenUnterrichtsdatenService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse testet den {@link KlassenUnterrichtsdatenControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für KlassenUnterrichtsdatenControllerImpl")
class KlassenUnterrichtsdatenControllerImplTest {

	@Mock
	private KlassenUnterrichtsdatenService service;

	@InjectMocks
	private KlassenUnterrichtsdatenControllerImpl controller;

	@Test
	@DisplayName("get: liefert die Unterrichtsdaten der Klasse mit 200 OK")
	void get() {
		final var daten = new KlassenUnterrichtsdaten();
		when(service.getByIdKlasse(12L)).thenReturn(daten);

		try (var response = controller.get(12L)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(daten);
		}
	}

}
