package de.svws_nrw.controller.schueler.lernabschnitt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.schueler.SchuelerLernabschnittListeEintrag;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schueler.lernabschnitt.SchuelerLernabschnittListeService;
import jakarta.ws.rs.core.Response;

/**
 * Tests für den {@link SchuelerLernabschnittListeControllerImpl}.
 */
@ExtendWith(MockitoExtension.class)
class SchuelerLernabschnittListeControllerImplTest {

	private static final long ID_SCHUELER = 123L;

	@Mock
	private SchuelerLernabschnittListeService service;

	private SchuelerLernabschnittListeControllerImpl controller;

	@BeforeEach
	void setUp() {
		controller = new SchuelerLernabschnittListeControllerImpl(service);
	}

	@Test
	@DisplayName("getListByIdSchueler | Erfolg")
	void getListByIdSchueler_erfolg() {
		final var liste = List.of(new SchuelerLernabschnittListeEintrag());
		when(service.getListByIdSchueler(ID_SCHUELER)).thenReturn(liste);

		assertThat(controller.getListByIdSchueler(ID_SCHUELER))
				.hasFieldOrPropertyWithValue("status", Response.Status.OK.getStatusCode())
				.extracting(Response::getEntity)
				.isEqualTo(liste);

		verify(service).getListByIdSchueler(ID_SCHUELER);
	}

	@Test
	@DisplayName("getListByIdSchueler | Schüler nicht gefunden")
	void getListByIdSchueler_notFound() {
		when(service.getListByIdSchueler(ID_SCHUELER)).thenThrow(new ApiOperationException(Response.Status.NOT_FOUND,
				"Ein Schüler mit der ID 123 wurde nicht gefunden."));

		assertThatThrownBy(() -> controller.getListByIdSchueler(ID_SCHUELER))
				.isInstanceOf(ApiOperationException.class)
				.hasFieldOrPropertyWithValue("status", Response.Status.NOT_FOUND)
				.hasMessage("Ein Schüler mit der ID 123 wurde nicht gefunden.");
	}

}
