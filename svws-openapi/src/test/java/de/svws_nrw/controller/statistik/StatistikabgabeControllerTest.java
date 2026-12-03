package de.svws_nrw.controller.statistik;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.statistik.StatistikabgabeService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatistikabgabeController")
class StatistikabgabeControllerTest {

	@Mock
	private StatistikabgabeService statistikabgabeService;

	private StatistikabgabeController cut;

	@BeforeEach
	void setUp() {
		cut = new StatistikabgabeController(statistikabgabeService);
	}

	@Test
	@DisplayName("sendStatistik liefert Status 204 bei Erfolg")
	void sendStatistik_liefertNoContent() {
		final var response = cut.sendStatistik();

		verify(statistikabgabeService).sendStatistik();
		assertThat(response.getStatus()).isEqualTo(Response.Status.NO_CONTENT.getStatusCode());
	}

	@Test
	@DisplayName("sendStatistik gibt Fehler des Services weiter")
	void sendStatistik_gibtFehlerWeiter() {
		doThrow(new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR, "Fehler")).when(statistikabgabeService).sendStatistik();

		assertThatThrownBy(() -> cut.sendStatistik()).isInstanceOf(ApiOperationException.class);
	}

}
