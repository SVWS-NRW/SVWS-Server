package de.svws_nrw.core.data;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests für LongIdOperationResponse")
class LongIdOperationResponseTest {

	private static final long ID = 4711L;

	private static final String FEHLERMELDUNG = "Der Eintrag konnte nicht gelöscht werden.";

	@Test
	@DisplayName("neue Instanz ist nicht erfolgreich, ohne ID und mit leerem Log")
	void neueInstanzHatStandardwerte() {
		final var response = new LongIdOperationResponse();

		assertThat(response)
				.isInstanceOf(OperationResponse.class)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(null, false);
		assertThat(response.log).isEmpty();
	}

	@Test
	@DisplayName("ofSuccess setzt die ID, success und lässt das Log leer")
	void ofSuccessErzeugtErfolgreicheResponse() {
		final var response = LongIdOperationResponse.ofSuccess(ID);

		assertThat(response)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(ID, true);
		assertThat(response.log).isEmpty();
	}

	@Test
	@DisplayName("ofError setzt die ID, success auf false und schreibt die Meldung ins Log")
	void ofErrorErzeugtFehlerhafteResponse() {
		final var response = LongIdOperationResponse.ofError(ID, FEHLERMELDUNG);

		assertThat(response)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(ID, false);
		assertThat(response.log).containsExactly(FEHLERMELDUNG);
	}

}
