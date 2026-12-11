package de.svws_nrw.controller.gost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.gost.GostLaufbahnplanungEmailAuftrag;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.benutzer.BenutzerKompetenzService;
import de.svws_nrw.service.gost.GostLaufbahnplanungEmailService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft, dass der Versand der Laufbahnplanungs-Dateien das Recht zum E-Mail-Versand im Rahmen des Druckens verlangt.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für das Recht zum Versand der Laufbahnplanungs-Dateien per E-Mail")
class GostLaufbahnplanungControllerImplEmailTest {

	@Mock
	private BenutzerKompetenzService benutzerKompetenzService;

	@Mock
	private GostLaufbahnplanungEmailService gostLaufbahnplanungEmailService;

	private GostLaufbahnplanungControllerImpl controller;

	@BeforeEach
	void setUp() {
		controller = new GostLaufbahnplanungControllerImpl(benutzerKompetenzService, null, null, null, null, null, null, null, null, null,
				gostLaufbahnplanungEmailService);
	}

	@Test
	@DisplayName("Ohne Versandrecht bricht der Auftrag mit 403 ab, bevor der Versand beginnt")
	void ohneVersandrechtKeinVersand() {
		when(benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.EMAIL_VERSAND_REPORTING)).thenReturn(false);

		assertThatThrownBy(() -> controller.sendEmail(new GostLaufbahnplanungEmailAuftrag()))
				.isInstanceOf(ApiOperationException.class)
				.extracting(e -> ((ApiOperationException) e).getStatus()).isEqualTo(Status.FORBIDDEN);
		verify(gostLaufbahnplanungEmailService, never()).send(any());
	}

	@Test
	@DisplayName("Mit Versandrecht geht der Auftrag an den Service")
	void mitVersandrechtVersand() {
		final GostLaufbahnplanungEmailAuftrag auftrag = new GostLaufbahnplanungEmailAuftrag();
		final Response antwort = Response.status(Status.ACCEPTED).build();
		when(benutzerKompetenzService.hatBenutzerKompetenz(BenutzerKompetenz.EMAIL_VERSAND_REPORTING)).thenReturn(true);
		when(gostLaufbahnplanungEmailService.send(auftrag)).thenReturn(antwort);

		assertThat(controller.sendEmail(auftrag)).isSameAs(antwort);
	}

}
