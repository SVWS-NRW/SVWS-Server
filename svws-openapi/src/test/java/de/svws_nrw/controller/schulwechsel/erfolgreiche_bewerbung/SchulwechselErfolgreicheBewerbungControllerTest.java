package de.svws_nrw.controller.schulwechsel.erfolgreiche_bewerbung;

import de.svws_nrw.core.data.schule.SchulwechselErfolgreicheBewerbung;
import de.svws_nrw.service.schulwechsel.erfolgreiche_bewerbung.SchulwechselErfolgreicheBewerbungService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchulwechselErfolgreicheBewerbungControllerTest {

	@Mock
	private SchulwechselErfolgreicheBewerbungService service;

	private SchulwechselErfolgreicheBewerbungControllerImpl controller;

	@BeforeEach
	void setUp() {
		controller = new SchulwechselErfolgreicheBewerbungControllerImpl(service);
	}

	@Test
	@DisplayName("createSchuelerFromBewerbung | Erfolg liefert 201 mit der verknüpften Bewerbung")
	void createSchuelerFromBewerbung_success() {
		final long idBewerbung = 42L;
		final SchulwechselErfolgreicheBewerbung bewerbung = new SchulwechselErfolgreicheBewerbung();
		bewerbung.id = idBewerbung;

		when(service.createSchuelerFromBewerbung(idBewerbung)).thenReturn(bewerbung);

		final Response response = controller.createSchuelerFromBewerbung(idBewerbung);

		assertThat(response.getStatus()).isEqualTo(Response.Status.CREATED.getStatusCode());
		assertThat(response.getEntity()).isSameAs(bewerbung);

		verify(service, times(1)).createSchuelerFromBewerbung(idBewerbung);
	}
}
