package de.svws_nrw.data.gost;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.ThrowingConsumer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Prüft, dass die Methoden der Kursplanung, die eine Liste im Request erwarten, eine fehlende Liste (null)
 * mit dem Status 400 ablehnen, ohne auf die Datenbank zuzugreifen.
 */
@DisplayName("Kursplanung: Fehlende Liste im Request")
@ExtendWith(MockitoExtension.class)
class DataGostBlockungNullBodyTest {

	private static final long ID = 1L;

	private static Stream<Arguments> methods() {
		return Stream.of(
				method("addErgebnisse", conn -> new DataGostBlockungsergebnisse(conn).addErgebnisse(ID, null)),
				method("deleteMultiple (Ergebnisse)", conn -> new DataGostBlockungsergebnisse(conn).deleteMultiple(null)),
				method("deleteKursSchieneZuordnungen", conn -> new DataGostBlockungsergebnisse(conn).deleteKursSchieneZuordnungen(ID, null)),
				method("deleteKursSchuelerZuordnungen", conn -> new DataGostBlockungsergebnisse(conn).deleteKursSchuelerZuordnungen(ID, null)),
				method("addRegeln", conn -> new DataGostBlockungRegel(conn).addRegeln(ID, null)),
				method("deleteMultiple (Regeln)", conn -> new DataGostBlockungRegel(conn).deleteMultiple(null)));
	}

	private static Arguments method(final String name, final ThrowingConsumer<DBEntityManager> call) {
		return Arguments.of(name, call);
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("methods")
	@DisplayName("Fehlende Liste: 400 ohne Datenbankzugriff")
	void nullBody_badRequest(final String name, final ThrowingConsumer<DBEntityManager> call) {
		final DBEntityManager conn = mock(DBEntityManager.class);

		final var e = catchThrowableOfType(ApiOperationException.class, () -> call.accept(conn));

		assertThat(e).isNotNull();
		assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST);
		assertThat(e.getMessage()).isEqualTo("Der Request darf nicht null sein.");
		verifyNoInteractions(conn);
	}

}
