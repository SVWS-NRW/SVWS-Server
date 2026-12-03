package de.svws_nrw.service.statistik;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.oauth.OAuthHttpClient;
import de.svws_nrw.oauth.config.OAuthResourceType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatistikabgabeClient")
class StatistikabgabeClientTest {

	private static final URI URI_DOKUMENT = URI.create("https://test.it-nrw.de/asdTransfer/api/document");

	private static final StatistikabgabeDokument DOKUMENT = new StatistikabgabeDokument("112233", "2026-09-21T09:09:09", 1, Map.of());

	@Mock
	private OAuthHttpClient httpClient;

	@Mock
	private HttpResponse<String> response;

	private StatistikabgabeClient cut;

	@BeforeEach
	void setUp() {
		cut = new StatistikabgabeClient(httpClient, URI_DOKUMENT, new ObjectMapper());
	}

	private void antwortetMitStatus(final int statusCode) {
		when(response.statusCode()).thenReturn(statusCode);
		when(httpClient.send(any(HttpRequest.class), eq(OAuthResourceType.IT_NRW_STATISTIKABGABE), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
				.thenReturn(response);
	}

	@Test
	@DisplayName("sendDokument sendet einen POST mit JSON an die konfigurierte URI")
	void sendDokument_sendetPostAnKonfigurierteUri() {
		antwortetMitStatus(201);

		cut.sendDokument(DOKUMENT);

		final var captor = ArgumentCaptor.forClass(HttpRequest.class);
		verify(httpClient).send(captor.capture(), eq(OAuthResourceType.IT_NRW_STATISTIKABGABE), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any());
		assertThat(captor.getValue())
				.satisfies(r -> assertThat(r.method()).isEqualTo("POST"))
				.satisfies(r -> assertThat(r.uri()).isEqualTo(URI_DOKUMENT))
				.satisfies(r -> assertThat(r.headers().firstValue("Content-Type")).contains("application/json"));
	}

	@ParameterizedTest(name = "Status {0} wird zu HTTP {1}")
	@CsvSource({"400,400", "401,502", "403,502", "422,400", "500,502", "200,502", "502,502"})
	@DisplayName("sendDokument wirft bei Fehlerstatus eine passende ApiOperationException")
	void sendDokument_wirftBeiFehlerstatus(final int remoteStatus, final int erwarteterStatus) {
		antwortetMitStatus(remoteStatus);

		assertThatThrownBy(() -> cut.sendDokument(DOKUMENT))
				.isInstanceOfSatisfying(ApiOperationException.class,
						e -> assertThat(e.getStatus().getStatusCode()).isEqualTo(erwarteterStatus))
				.hasMessageContaining(String.valueOf(remoteStatus));
	}

	@Test
	@DisplayName("sendDokument wirft Status 500, wenn das Dokument nicht serialisiert werden kann")
	void sendDokument_wirftBeiSerialisierungsfehler() throws JsonProcessingException {
		final var objectMapper = mock(ObjectMapper.class);
		when(objectMapper.writeValueAsString(any())).thenThrow(JsonProcessingException.class);
		final var clientMitFehler = new StatistikabgabeClient(httpClient, URI_DOKUMENT, objectMapper);

		assertThatThrownBy(() -> clientMitFehler.sendDokument(DOKUMENT))
				.isInstanceOfSatisfying(ApiOperationException.class,
						e -> assertThat(e.getStatus()).isEqualTo(Response.Status.INTERNAL_SERVER_ERROR));
	}

}
