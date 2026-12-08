package de.svws_nrw.controller.lehrer.mehrleistung;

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

import de.svws_nrw.asd.data.lehrer.LehrerPersonalabschnittsdatenAnrechnungsstunden;
import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.lehrer.mehrleistung.LehrerMehrleistungCreateRequest;
import de.svws_nrw.service.lehrer.mehrleistung.LehrerMehrleistungService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Diese Klasse testet das Anlegen und Löschen mehrerer Einträge mit der Klasse {@link LehrerMehrleistungControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für LehrerMehrleistungControllerImpl")
class LehrerMehrleistungControllerImplTest {

	@Mock
	private LehrerMehrleistungService service;

	@InjectMocks
	private LehrerMehrleistungControllerImpl controller;

	private static LehrerMehrleistungCreateRequest createRequest(final Double anzahl) {
		final var createRequest = new LehrerMehrleistungCreateRequest();
		createRequest.idAbschnittsdaten = 1L;
		createRequest.idGrund = 2L;
		createRequest.anzahl = anzahl;
		return createRequest;
	}

	@Test
	@DisplayName("createMultiple: Liefert 201 CREATED nach Neuanlage")
	void createMultiple() {
		final var createRequests = List.of(createRequest(0.5), createRequest(0.0));
		final var daten = List.of(new LehrerPersonalabschnittsdatenAnrechnungsstunden());
		when(service.createMultiple(createRequests)).thenReturn(daten);

		try (var response = controller.createMultiple(createRequests)) {
			assertThat(response.getStatus()).isEqualTo(Status.CREATED.getStatusCode());
			assertThat(response.getEntity()).isSameAs(daten);
		}
	}

	@Test
	@DisplayName("createMultiple: Ist ein Request ungültig, so wird der Service nicht aufgerufen")
	void createMultiple_ungueltig() {
		final var negativ = List.of(createRequest(1.0), createRequest(-1.0));
		final var ohneAnzahl = List.of(createRequest(null));

		assertThatThrownBy(() -> controller.createMultiple(negativ)).isInstanceOf(ApiOperationException.class);
		assertThatThrownBy(() -> controller.createMultiple(ohneAnzahl)).isInstanceOf(ApiOperationException.class);
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("deleteMultiple: Liefert 200 OK mit den Ergebnissen")
	void deleteMultiple() {
		final var ergebnisse = List.of(LongIdOperationResponse.ofSuccess(1L));
		when(service.deleteMultiple(List.of(1L))).thenReturn(ergebnisse);

		try (var response = controller.deleteMultiple(List.of(1L))) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(ergebnisse);
		}
	}

}
