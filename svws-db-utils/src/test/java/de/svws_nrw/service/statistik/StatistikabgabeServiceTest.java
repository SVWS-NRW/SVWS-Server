package de.svws_nrw.service.statistik;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import de.svws_nrw.core.data.OperationResponse;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.EigeneSchuleService;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatistikabgabeService")
class StatistikabgabeServiceTest {

	private static final int SCHULNUMMER = 112233;
	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T15:30:45.678Z"), ZoneId.of("Europe/Berlin"));

	@Mock
	private StatistikabgabeClient client;

	@Mock
	private EigeneSchuleService eigeneSchuleService;

	private StatistikabgabeService cut;

	@BeforeEach
	void setUp() {
		cut = new StatistikabgabeService(client, eigeneSchuleService, CLOCK);
		when(eigeneSchuleService.getSchulnummer()).thenReturn(SCHULNUMMER);
	}

	@Nested
	@DisplayName("sendStatistik")
	class SendStatistik {

		@Test
		@DisplayName("sendet ein Dokument mit Schulnummer, Zeitstempel der Clock, Status 1 und leerer Payload")
		void sendStatistik_success_sendsDokument() {
			cut.sendStatistik();

			final var captor = ArgumentCaptor.forClass(StatistikabgabeDokument.class);
			verify(client).sendDokument(captor.capture());
			assertThat(captor.getValue())
					.satisfies(d -> assertThat(d.producer()).isEqualTo("112233"))
					.satisfies(d -> assertThat(d.producerCreated()).isEqualTo("2026-12-01T16:30:45"))
					.satisfies(d -> assertThat(d.status()).isEqualTo(1))
					.satisfies(d -> assertThat(d.payload()).isEmpty());
		}

		@Test
		@DisplayName("liefert bei Erfolg eine erfolgreiche OperationResponse mit Log")
		void sendStatistik_success_returnsSuccessfulOperationResponse() {
			final var result = cut.sendStatistik();

			assertThat(result)
					.satisfies(r -> assertThat(r.success).isTrue())
					.satisfies(r -> assertThat(r.log).containsExactly("Die Statistikabgabe an IT.NRW wurde erfolgreich abgeschlossen."));
		}

		@Test
		@DisplayName("wirft bei Fehler des Clients eine ApiOperationException mit dessen Status und einer OperationResponse als Body")
		void sendStatistik_clientThrowsApiOperationException_throwsWithStatusAndOperationResponse() {
			final var fehler = new ApiOperationException(Response.Status.BAD_GATEWAY, "Fehlende Berechtigung");
			doThrow(fehler).when(client).sendDokument(any());

			assertThatThrownBy(() -> cut.sendStatistik())
					.isInstanceOfSatisfying(ApiOperationException.class, e -> {
						assertThat(e.getStatus()).isEqualTo(Response.Status.BAD_GATEWAY);
						assertThat(e.getCause()).isSameAs(fehler);
						assertThat(e.getMimeType()).isEqualTo(MediaType.APPLICATION_JSON);
						assertThat(e.getBody()).isInstanceOfSatisfying(OperationResponse.class, r -> assertThat(r)
								.satisfies(response -> assertThat(response.success).isFalse())
								.satisfies(response -> assertThat(response.log).containsExactly("Fehler bei der Statistikabgabe an IT.NRW: Fehlende Berechtigung")));
					});
		}

		@Test
		@DisplayName("wirft bei unerwartetem Fehler eine ApiOperationException mit Status 500")
		void sendStatistik_clientThrowsRuntimeException_throwsInternalServerError() {
			final var fehler = new IllegalStateException("Unerwartet");
			doThrow(fehler).when(client).sendDokument(any());

			assertThatThrownBy(() -> cut.sendStatistik())
					.isInstanceOfSatisfying(ApiOperationException.class, e -> {
						assertThat(e.getStatus()).isEqualTo(Response.Status.INTERNAL_SERVER_ERROR);
						assertThat(e.getCause()).isSameAs(fehler);
						assertThat(e.getBody()).isInstanceOfSatisfying(OperationResponse.class,
								r -> assertThat(r.log).endsWith("Fehler bei der Statistikabgabe an IT.NRW: Unerwartet"));
					});
		}

		@Test
		@DisplayName("protokolliert einen unbekannten Fehler, wenn die Exception keine Meldung hat")
		void sendStatistik_exceptionWithoutMessage_logsUnknownError() {
			final var fehler = new ApiOperationException(Response.Status.GATEWAY_TIMEOUT);
			doThrow(fehler).when(client).sendDokument(any());

			assertThatThrownBy(() -> cut.sendStatistik())
					.isInstanceOfSatisfying(ApiOperationException.class, e -> {
						assertThat(e.getStatus()).isEqualTo(Response.Status.GATEWAY_TIMEOUT);
						assertThat(e.getBody()).isInstanceOfSatisfying(OperationResponse.class,
								r -> assertThat(r.log).endsWith("Fehler bei der Statistikabgabe an IT.NRW: Unbekannter Fehler"));
					});
		}

	}

}
