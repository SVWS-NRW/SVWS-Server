package de.svws_nrw.controller.schule.katalog.stundentafel;

import java.util.List;

import de.svws_nrw.core.data.LongIdOperationResponse;
import de.svws_nrw.core.data.jahrgang.Stundentafel;
import de.svws_nrw.core.data.jahrgang.StundentafelFach;
import de.svws_nrw.core.data.jahrgang.StundentafelTransferRequest;
import de.svws_nrw.core.data.jahrgang.StundentafelTransferResponse;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachCreateRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelFachPatchRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelPatchRequest;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelService;
import de.svws_nrw.service.schule.katalog.stundentafel.StundentafelTransferService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StundentafelControllerImpl")
class StundentafelControllerImplTest {

	@Mock
	private StundentafelService stundentafelService;

	@Mock
	private StundentafelTransferService transferService;

	private StundentafelControllerImpl controller;

	@BeforeEach
	void setUp() {
		controller = new StundentafelControllerImpl(stundentafelService, transferService);
	}

	@Test
	@DisplayName("getAll | 200 mit den Stundentafeln")
	void getAll() {
		final var daten = List.of(new Stundentafel());
		when(stundentafelService.getAll()).thenReturn(daten);
		try (Response result = controller.getAll()) {
			assertThat(result.getStatus()).isEqualTo(200);
			assertThat(result.getEntity()).isEqualTo(daten);
		}
	}

	@Test
	@DisplayName("create | 201 mit der angelegten Stundentafel")
	void create() {
		final var request = new StundentafelCreateRequest();
		request.idJahrgang = 5L;
		request.bezeichnung = "Stundentafel 5";
		final var daten = new Stundentafel();
		when(stundentafelService.create(request)).thenReturn(daten);
		try (Response result = controller.create(request)) {
			assertThat(result.getStatus()).isEqualTo(201);
			assertThat(result.getEntity()).isEqualTo(daten);
		}
	}

	@Test
	@DisplayName("create | 400 bei leerer Bezeichnung (Bean-Validation)")
	void create_invalid() {
		final var request = new StundentafelCreateRequest();
		request.idJahrgang = 5L;
		request.bezeichnung = " ";
		assertThatThrownBy(() -> controller.create(request)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
		verify(stundentafelService, never()).create(any());
	}

	@Test
	@DisplayName("patch | 400 bei negativer Sortierung (Bean-Validation)")
	void patch_invalid() {
		final var request = new StundentafelPatchRequest();
		request.sortierung = JsonNullable.of(-1);
		assertThatThrownBy(() -> controller.patch(1, request)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
		verify(stundentafelService, never()).patch(any(Long.class), any());
	}

	@Test
	@DisplayName("delete | 200 mit den Ergebnissen")
	void delete() {
		final var daten = List.of(new LongIdOperationResponse());
		when(stundentafelService.delete(List.of(1L))).thenReturn(daten);
		try (Response result = controller.delete(List.of(1L))) {
			assertThat(result.getStatus()).isEqualTo(200);
			assertThat(result.getEntity()).isEqualTo(daten);
		}
	}

	@Test
	@DisplayName("createFach | 201 mit dem angelegten Fach")
	void createFach() {
		final var request = new StundentafelFachCreateRequest();
		request.idStundentafel = 1L;
		request.idFach = 2L;
		final var daten = new StundentafelFach();
		when(stundentafelService.createFach(request)).thenReturn(daten);
		try (Response result = controller.createFach(request)) {
			assertThat(result.getStatus()).isEqualTo(201);
			assertThat(result.getEntity()).isEqualTo(daten);
		}
	}

	@Test
	@DisplayName("createFach | 400 bei negativen Wochenstunden (Bean-Validation)")
	void createFach_invalid() {
		final var request = new StundentafelFachCreateRequest();
		request.idStundentafel = 1L;
		request.idFach = 2L;
		request.wochenstunden = -1;
		assertThatThrownBy(() -> controller.createFach(request)).isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.BAD_REQUEST);
	}

	@Test
	@DisplayName("patchFach | 200 mit dem geänderten Fach")
	void patchFach() {
		final var request = new StundentafelFachPatchRequest();
		request.wochenstunden = JsonNullable.of(3);
		final var daten = new StundentafelFach();
		when(stundentafelService.patchFach(1, request)).thenReturn(daten);
		try (Response result = controller.patchFach(1, request)) {
			assertThat(result.getStatus()).isEqualTo(200);
			assertThat(result.getEntity()).isEqualTo(daten);
		}
	}

	@Test
	@DisplayName("deleteFaecher | 200 mit den Ergebnissen")
	void deleteFaecher() {
		final var daten = List.of(new LongIdOperationResponse());
		when(stundentafelService.deleteFaecher(List.of(1L))).thenReturn(daten);
		try (Response result = controller.deleteFaecher(List.of(1L))) {
			assertThat(result.getStatus()).isEqualTo(200);
		}
	}

	@Test
	@DisplayName("uebernehmen | 201 mit dem Ergebnis")
	void transfer() {
		final var request = new StundentafelTransferRequest();
		final var daten = new StundentafelTransferResponse();
		when(transferService.transfer(3, request)).thenReturn(daten);
		try (Response result = controller.transfer(3, request)) {
			assertThat(result.getStatus()).isEqualTo(201);
			assertThat(result.getEntity()).isEqualTo(daten);
		}
	}

	@Test
	@DisplayName("transferToLernabschnitt | 201 mit dem Ergebnis")
	void transferToLernabschnitt() {
		final var daten = new StundentafelTransferResponse();
		when(transferService.transferToLernabschnitt(1, 53)).thenReturn(daten);
		try (Response result = controller.transferToLernabschnitt(1, 53)) {
			assertThat(result.getStatus()).isEqualTo(201);
			assertThat(result.getEntity()).isEqualTo(daten);
		}
	}

}
