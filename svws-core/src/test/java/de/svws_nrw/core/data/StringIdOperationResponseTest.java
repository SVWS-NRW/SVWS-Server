package de.svws_nrw.core.data;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests für StringIdOperationResponse")
class StringIdOperationResponseTest {

	private static final String ID = "client-4711";

	private static final String FEHLERMELDUNG = "Der Eintrag konnte nicht gelöscht werden.";

	@Test
	@DisplayName("neue Instanz ist nicht erfolgreich, ohne ID und mit leerem Log")
	void neueInstanzHatStandardwerte() {
		final var response = new StringIdOperationResponse();

		assertThat(response)
				.isInstanceOf(OperationResponse.class)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(null, false);
		assertThat(response.log).isEmpty();
	}

	@Test
	@DisplayName("ofSuccess setzt die ID, success und lässt das Log leer")
	void ofSuccessErzeugtErfolgreicheResponse() {
		final var response = StringIdOperationResponse.ofSuccess(ID);

		assertThat(response)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(ID, true);
		assertThat(response.log).isEmpty();
	}

	@Test
	@DisplayName("ofError setzt die ID, success auf false und schreibt die Meldung ins Log")
	void ofErrorErzeugtFehlerhafteResponse() {
		final var response = StringIdOperationResponse.ofError(ID, FEHLERMELDUNG);

		assertThat(response)
				.extracting(r -> r.id, r -> r.success)
				.containsExactly(ID, false);
		assertThat(response.log).containsExactly(FEHLERMELDUNG);
	}

}
