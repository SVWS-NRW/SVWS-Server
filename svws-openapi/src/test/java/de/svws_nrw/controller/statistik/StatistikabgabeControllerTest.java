package de.svws_nrw.controller.statistik;

import de.svws_nrw.core.data.OperationResponse;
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
import static org.mockito.Mockito.when;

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
	@DisplayName("sendStatistik liefert Status 200 mit der OperationResponse des Services")
	void sendStatistik_success_returnsOkWithOperationResponse() {
		final var operationResponse = new OperationResponse();
		operationResponse.success = true;
		when(statistikabgabeService.sendStatistik()).thenReturn(operationResponse);

		final var response = cut.sendStatistik();

		assertThat(response)
				.satisfies(r -> assertThat(r.getStatus()).isEqualTo(Response.Status.OK.getStatusCode()))
				.satisfies(r -> assertThat(r.getEntity()).isSameAs(operationResponse));
	}

	@Test
	@DisplayName("sendStatistik gibt Fehler des Services weiter")
	void sendStatistik_serviceThrows_rethrowsException() {
		final var fehler = new ApiOperationException(Response.Status.BAD_GATEWAY, "Fehler");
		when(statistikabgabeService.sendStatistik()).thenThrow(fehler);

		assertThatThrownBy(() -> cut.sendStatistik()).isSameAs(fehler);
	}

}
