package de.svws_nrw.data.benutzer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.logger.LogConsumerList;
import de.svws_nrw.core.logger.Logger;
import de.svws_nrw.data.ThrowingFunction;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Tests für die Behandlung von Exceptions bei der Ausführung von Aufgaben über {@link DBBenutzerUtils}.
 */
@DisplayName("DBBenutzerUtils: Fehler bei der Ausführung einer Aufgabe")
class DBBenutzerUtilsErrorResponseTest {

	private final DBEntityManager conn = mock(DBEntityManager.class);
	private final LogConsumerList log = new LogConsumerList();

	@BeforeEach
	void setup() {
		Logger.global().addConsumer(log);
	}

	@AfterEach
	void tearDown() {
		Logger.global().removeConsumer(log);
	}

	private Response run(final ThrowingFunction<DBEntityManager, Response> task) {
		return DBBenutzerUtils.runWithTransaction(task, conn);
	}

	private String logText() {
		return String.join("\n", log.getStrings());
	}

	@Test
	@DisplayName("Unerwartete Exception: 500 mit allgemeinem Hinweis, die Ursache steht nur im Log")
	void run_unexpectedException_logsCauseAndReturnsGenericMessage() {
		try (Response response = run(c -> {
			throw new IllegalStateException("geheime Details");
		})) {
			assertThat(response.getStatus()).isEqualTo(Status.INTERNAL_SERVER_ERROR.getStatusCode());
			assertThat(response.getEntity()).isEqualTo(DBBenutzerUtils.MESSAGE_INTERNAL_ERROR);
		}
		assertThat(logText()).contains("IllegalStateException: geheime Details", getClass().getSimpleName());
	}

	@Test
	@DisplayName("ApiOperationException mit Status 500 und Ursache: Body unverändert, die Ursache steht im Log")
	void run_internalApiOperationException_logsCause() {
		try (Response response = run(c -> {
			throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, new IllegalStateException("Ursache"), "Meldung");
		})) {
			assertThat(response.getStatus()).isEqualTo(Status.INTERNAL_SERVER_ERROR.getStatusCode());
			assertThat(response.getEntity()).isEqualTo("Meldung");
		}
		assertThat(logText()).contains("IllegalStateException: Ursache");
	}

	@Test
	@DisplayName("ApiOperationException mit einem erwarteten Fehler: kein Log-Eintrag")
	void run_expectedApiOperationException_logsNothing() {
		try (Response response = run(c -> {
			throw new ApiOperationException(Status.NOT_FOUND, new IllegalStateException("Ursache"), "Nicht gefunden");
		})) {
			assertThat(response.getStatus()).isEqualTo(Status.NOT_FOUND.getStatusCode());
			assertThat(response.getEntity()).isEqualTo("Nicht gefunden");
		}
		assertThat(log.getStrings()).isEmpty();
	}

}
