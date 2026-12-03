package de.svws_nrw.service.statistik;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.schule.EigeneSchuleService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

	@Test
	@DisplayName("sendStatistik sendet ein Dokument mit Schulnummer, Zeitstempel der Clock und Status 1")
	void sendStatistik_sendetDokumentMitSchulnummerZeitstempelUndStatus() {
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
	@DisplayName("sendStatistik gibt Fehler des Clients weiter")
	void sendStatistik_wirftFehlerDesClientsWeiter() {
		final var fehler = new ApiOperationException(Response.Status.INTERNAL_SERVER_ERROR, "Fehler bei IT.NRW");
		doThrow(fehler).when(client).sendDokument(any());

		assertThatThrownBy(() -> cut.sendStatistik()).isSameAs(fehler);
	}

}
