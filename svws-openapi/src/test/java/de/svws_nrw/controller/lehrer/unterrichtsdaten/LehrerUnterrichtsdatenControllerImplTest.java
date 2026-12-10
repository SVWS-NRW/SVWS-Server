package de.svws_nrw.controller.lehrer.unterrichtsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.lehrer.LehrerUnterrichtsdaten;
import de.svws_nrw.service.lehrer.unterrichtsdaten.LehrerUnterrichtsdatenService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse testet den {@link LehrerUnterrichtsdatenControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für LehrerUnterrichtsdatenControllerImpl")
class LehrerUnterrichtsdatenControllerImplTest {

	@Mock
	private LehrerUnterrichtsdatenService service;

	@InjectMocks
	private LehrerUnterrichtsdatenControllerImpl controller;

	@Test
	@DisplayName("get: liefert die Unterrichtsdaten einer Lehrkraft mit 200 OK")
	void get() {
		final var daten = new LehrerUnterrichtsdaten();
		when(service.getByIdLehrer(5L, 3L)).thenReturn(daten);

		try (var response = controller.get(5L, 3L)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(daten);
		}
	}

	@Test
	@DisplayName("getList: liefert die Unterrichtsdaten mehrerer Lehrkräfte mit 200 OK")
	void getList() {
		final var daten = new LehrerUnterrichtsdaten();
		when(service.getByIdsLehrer(List.of(5L, 7L), 3L)).thenReturn(daten);

		try (var response = controller.getList(List.of(5L, 7L), 3L)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(daten);
		}
	}

	@Test
	@DisplayName("getAll: liefert die Unterrichtsdaten aller Lehrkräfte mit 200 OK")
	void getAll() {
		final var daten = new LehrerUnterrichtsdaten();
		when(service.getAll(3L)).thenReturn(daten);

		try (var response = controller.getAll(3L)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(daten);
		}
	}

}
