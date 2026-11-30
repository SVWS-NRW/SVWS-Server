package de.svws_nrw.service.schulwechsel.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.oauth.config.OAuthResourceType;
import de.svws_nrw.oauth.OAuthHttpClient;

@ExtendWith(MockitoExtension.class)
class ErfolgreicheBewerbungenClientTest {

	private static final URI URI_BEWERBUNGEN = URI.create("https://schulbewerbung.example/v1/erfolgreiche-bewerbungen");
	private static final String SCHULKIND_ID = "123e4567-e89b-12d3-a456-426614174000";

	@Mock
	private OAuthHttpClient httpClient;

	@Mock
	private HttpResponse<ErfolgreicheBewerbungResponse[]> bewerbungenResponse;

	@Mock
	private HttpResponse<String> xschuleResponse;

	private ErfolgreicheBewerbungenClient cut;

	@BeforeEach
	void setUp() {
		cut = new ErfolgreicheBewerbungenClient(httpClient, URI_BEWERBUNGEN);
	}

	@Test
	@DisplayName("getAllBewerbungen | fordert den Token für den Ressourcentyp SCHULBEWERBUNG_ERFOLGREICHE_BEWERBUNGEN an")
	void getAllBewerbungenUsesResourceTypeSchuelerAbruf() {
		when(bewerbungenResponse.statusCode()).thenReturn(200);
		when(bewerbungenResponse.body()).thenReturn(new ErfolgreicheBewerbungResponse[] {
				new ErfolgreicheBewerbungResponse(SCHULKIND_ID, OffsetDateTime.parse("2026-11-01T10:00:00Z"), "ERFOLGREICH")
		});
		doReturn(bewerbungenResponse).when(httpClient)
				.send(any(HttpRequest.class), eq(OAuthResourceType.SCHULBEWERBUNG_ERFOLGREICHE_BEWERBUNGEN), eq(ErfolgreicheBewerbungResponse[].class));

		final var result = cut.getAllBewerbungen();

		assertThat(result).hasSize(1);
		verify(httpClient).send(any(HttpRequest.class), eq(OAuthResourceType.SCHULBEWERBUNG_ERFOLGREICHE_BEWERBUNGEN), eq(ErfolgreicheBewerbungResponse[].class));
	}

	@Test
	@DisplayName("getXSchule | fordert den Token für den Ressourcentyp SCHULBEWERBUNG_ERFOLGREICHE_BEWERBUNGEN an und ruft den XSchule-Pfad ab")
	void getXSchuleUsesResourceTypeSchuelerAbruf() {
		when(xschuleResponse.statusCode()).thenReturn(200);
		when(xschuleResponse.body()).thenReturn("<xschule/>");
		doReturn(xschuleResponse).when(httpClient)
				.send(any(HttpRequest.class), eq(OAuthResourceType.SCHULBEWERBUNG_ERFOLGREICHE_BEWERBUNGEN), any(HttpResponse.BodyHandler.class));

		final String result = cut.getXSchule(SCHULKIND_ID);

		assertThat(result).isEqualTo("<xschule/>");
		final ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
		verify(httpClient).send(requestCaptor.capture(), eq(OAuthResourceType.SCHULBEWERBUNG_ERFOLGREICHE_BEWERBUNGEN), any(HttpResponse.BodyHandler.class));
		assertThat(requestCaptor.getValue().uri()).isEqualTo(URI.create(URI_BEWERBUNGEN + "/" + SCHULKIND_ID + "/xschule"));
	}
}
