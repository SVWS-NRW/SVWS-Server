package de.svws_nrw.api.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotAllowedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Umwandlung unerwarteter Exceptions in eine HTTP-Response.
 */
@DisplayName("GenericExceptionMapper")
class GenericExceptionMapperTest {

	private final GenericExceptionMapper mapper = new GenericExceptionMapper();

	@Test
	@DisplayName("NotFoundException, z. B. bei einem unbekannten Pfad: 404")
	void toResponse_notFoundException_returnsNotFound() {
		final Response response = mapper.toResponse(new NotFoundException());

		assertThat(response.getStatus()).isEqualTo(Status.NOT_FOUND.getStatusCode());
	}

	@Test
	@DisplayName("NotAllowedException bei einer nicht unterstützten HTTP-Methode: 405")
	void toResponse_notAllowedException_returnsMethodNotAllowed() {
		final Response response = mapper.toResponse(new NotAllowedException("GET"));

		assertThat(response.getStatus()).isEqualTo(Status.METHOD_NOT_ALLOWED.getStatusCode());
	}

	@Test
	@DisplayName("Sonstige Exception: 500 mit allgemeinem Hinweis ohne Details")
	void toResponse_otherException_returnsInternalServerError() {
		final Response response = mapper.toResponse(new IllegalStateException("geheime Details"));

		assertThat(response.getStatus()).isEqualTo(Status.INTERNAL_SERVER_ERROR.getStatusCode());
		assertThat(response.getEntity())
				.isEqualTo("Es ist ein interner Serverfehler aufgetreten. Weitere Informationen finden sie im Log des SVWS-Servers.");
	}

}
