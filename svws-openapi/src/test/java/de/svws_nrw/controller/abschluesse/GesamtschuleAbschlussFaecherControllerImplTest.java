package de.svws_nrw.controller.abschluesse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.service.abschluesse.GesamtschuleAbschlussFaecherService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Testklasse für den {@link GesamtschuleAbschlussFaecherControllerImpl}
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für den GesamtschuleAbschlussFaecherControllerImpl")
class GesamtschuleAbschlussFaecherControllerImplTest {

	@Mock
	private GesamtschuleAbschlussFaecherService service;

	@InjectMocks
	private GesamtschuleAbschlussFaecherControllerImpl controller;

	@ParameterizedTest
	@ValueSource(booleans = { true, false })
	@DisplayName("getAktuell | liefert die Fächer im aktuellen Schuljahresabschnitt")
	void getAktuell(final boolean istQuartal) {
		final var faecher = new AbschlussFaecher();
		when(service.getAktuell(1, istQuartal)).thenReturn(faecher);

		try (var response = controller.getAktuell(1, istQuartal)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(faecher);
		}
	}

	@ParameterizedTest
	@ValueSource(booleans = { true, false })
	@DisplayName("getBySchuljahresabschnitt | liefert die Fächer in dem Schuljahresabschnitt")
	void getBySchuljahresabschnitt(final boolean istQuartal) {
		final var faecher = new AbschlussFaecher();
		when(service.getBySchuljahresabschnitt(1, 2, istQuartal)).thenReturn(faecher);

		try (var response = controller.getBySchuljahresabschnitt(1, 2, istQuartal)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(faecher);
		}
	}

}
