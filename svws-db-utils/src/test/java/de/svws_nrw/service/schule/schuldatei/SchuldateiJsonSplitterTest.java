package de.svws_nrw.service.schule.schuldatei;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import de.svws_nrw.schulen.v1.SchuldateiReader;
import de.svws_nrw.schulen.v1.SchuldateiResources;

/**
 * Tests für das Zerlegen der JSON-Datei der Schuldatei in die Organisationseinheiten und das Zusammensetzen.
 */
@DisplayName("Teste das Zerlegen und Zusammensetzen der JSON-Datei der Schuldatei")
class SchuldateiJsonSplitterTest {

	private static final String JSON = """
			{ "organisationseinheit": [
				{ "schulnummer": "100001", "oeart": "1", "amtsbez1": "Grundschule Müller", "adressen": [ { "id": 1 } ],
					"grunddaten": { "schultraegernummer": "10100", "untereschulaufsicht": "3049", "obereschulaufsicht": "2501" } },
				{ "schulnummer": "100002", "oeart": "x", "amtsbez1": "Hauptschule" }
			] }""";

	@Test
	@DisplayName("split | liefert den kompakten JSON-Text jeder Organisationseinheit in der Reihenfolge der Datei")
	void testSplit() throws IOException {
		final Map<String, SchuldateiJsonSplitter.Part> result = SchuldateiJsonSplitter.split(JSON);

		assertThat(result.keySet()).containsExactly("100001", "100002");
		assertThat(result.get("100001").json()).isEqualTo("{\"schulnummer\":\"100001\",\"oeart\":\"1\",\"amtsbez1\":\"Grundschule Müller\",\"adressen\":[{\"id\":1}],"
				+ "\"grunddaten\":{\"schultraegernummer\":\"10100\",\"untereschulaufsicht\":\"3049\",\"obereschulaufsicht\":\"2501\"}}");
	}

	@Test
	@DisplayName("split | liefert die Art und die Verweise auf Schulaufsicht und Träger")
	void testSplitReferences() throws IOException {
		final SchuldateiJsonSplitter.Part part = SchuldateiJsonSplitter.split(JSON).get("100001");

		assertThat(part.art()).isEqualTo(1L);
		assertThat(part.schulnummerSchulaufsicht()).isEqualTo("3049");
		assertThat(part.schulnummerObereSchulaufsicht()).isEqualTo("2501");
		assertThat(part.schulnummerTraeger()).isEqualTo("10100");
	}

	@Test
	@DisplayName("split | liefert Art 0 und keine Verweise, wenn die Art nicht numerisch ist oder die Angaben fehlen")
	void testSplitMissingReferences() throws IOException {
		final SchuldateiJsonSplitter.Part part = SchuldateiJsonSplitter.split(JSON).get("100002");

		assertThat(part.art()).isEqualTo(0L);
		assertThat(part.schulnummerSchulaufsicht()).isNull();
		assertThat(part.schulnummerObereSchulaufsicht()).isNull();
		assertThat(part.schulnummerTraeger()).isNull();
	}

	@Test
	@DisplayName("split | ignoriert leere und zu lange Verweise, da die Schulnummer höchstens sechs Stellen hat")
	void testSplitInvalidReferences() throws IOException {
		final SchuldateiJsonSplitter.Part part = SchuldateiJsonSplitter.split(
				"{\"organisationseinheit\":[{\"schulnummer\":\"1\",\"oeart\":\"1\",\"grunddaten\":{\"schultraegernummer\":\"\",\"untereschulaufsicht\":\" \",\"obereschulaufsicht\":\"1234567\"}}]}").get("1");

		assertThat(part.schulnummerSchulaufsicht()).isNull();
		assertThat(part.schulnummerObereSchulaufsicht()).isNull();
		assertThat(part.schulnummerTraeger()).isNull();
	}

	@Test
	@DisplayName("split | wirft eine IOException, wenn eine Organisationseinheit keine oder keine gültige Schulnummer hat (höchstens sechs Ziffern)")
	void testSplitInvalidSchulnummer() {
		for (final String schulnummer : List.of("\"\"", "\"1234567\"", "\"abc\"", "\"../1\"", "\"10 00\"", "\"-1\"", "null", "12345678")) {
			final String json = "{ \"organisationseinheit\": [ { \"schulnummer\": \"100001\" }, { \"schulnummer\": " + schulnummer + " } ] }";
			assertThatThrownBy(() -> SchuldateiJsonSplitter.split(json)).as("Schulnummer %s", schulnummer)
					.isInstanceOf(IOException.class).hasMessageContaining("Schulnummer");
		}
		assertThatThrownBy(() -> SchuldateiJsonSplitter.split("{ \"organisationseinheit\": [ { \"amtsbez1\": \"ohne Schulnummer\" } ] }"))
				.isInstanceOf(IOException.class).hasMessageContaining("Schulnummer");
	}

	@Test
	@DisplayName("split | wirft bei doppelten Schulnummern eine IOException, da sonst Einträge verloren gingen")
	void testSplitDuplicates() {
		assertThatThrownBy(() -> SchuldateiJsonSplitter.split("{\"organisationseinheit\":[{\"schulnummer\":\"1\",\"a\":1},{\"schulnummer\":\"1\",\"a\":2}]}"))
				.isInstanceOf(IOException.class).hasMessageContaining("Schulnummer 1 ");
	}

	@Test
	@DisplayName("split | wirft eine IOException, wenn der Text kein gültiges JSON ist oder keine Liste organisationseinheit enthält")
	void testSplitInvalid() {
		assertThatThrownBy(() -> SchuldateiJsonSplitter.split("{ nicht gültig")).isInstanceOf(IOException.class);
		assertThatThrownBy(() -> SchuldateiJsonSplitter.split("{\"organisationseinheit\": 5}")).isInstanceOf(IOException.class);
		assertThatThrownBy(() -> SchuldateiJsonSplitter.split("{\"andere\": []}")).isInstanceOf(IOException.class);
	}

	@Test
	@DisplayName("assemble | setzt die Organisationseinheiten wieder zu einer lesbaren JSON-Datei zusammen")
	void testAssemble() throws IOException {
		final String assembled = SchuldateiJsonSplitter.assemble(SchuldateiJsonSplitter.split(JSON).values().stream().map(SchuldateiJsonSplitter.Part::json).toList());

		assertThat(new ObjectMapper().readTree(assembled)).isEqualTo(new ObjectMapper().readTree("""
				{ "organisationseinheit": [
					{ "schulnummer": "100001", "oeart": "1", "amtsbez1": "Grundschule Müller", "adressen": [ { "id": 1 } ],
						"grunddaten": { "schultraegernummer": "10100", "untereschulaufsicht": "3049", "obereschulaufsicht": "2501" } },
					{ "schulnummer": "100002", "oeart": "x", "amtsbez1": "Hauptschule" } ] }"""));
	}

	@Test
	@DisplayName("assemble | liefert für keine Organisationseinheiten eine leere Liste")
	void testAssembleEmpty() {
		assertThat(SchuldateiJsonSplitter.assemble(List.of())).isEqualTo("{\"organisationseinheit\":[]}");
	}

	@Test
	@DisplayName("Die mitgelieferte Schuldatei lässt sich zerlegen und wieder lesen, jede Organisationseinheit ist über find auffindbar")
	void testResourceRoundTrip() throws IOException {
		final String json = SchuldateiResources.readKonten();

		final Map<String, SchuldateiJsonSplitter.Part> parts = SchuldateiJsonSplitter.split(json);

		assertThat(parts).hasSize(SchuldateiReader.readSchuldatei(json).organisationseinheit.size());
		final String schulnummer = parts.keySet().iterator().next();
		assertThat(SchuldateiReader.readSchuldatei(SchuldateiJsonSplitter.assemble(parts.values().stream().map(SchuldateiJsonSplitter.Part::json).toList())).organisationseinheit)
				.hasSize(parts.size());
		// Alle Schulen (Art 1) haben eine Schulaufsicht und einen Träger, die als Organisationseinheit vorhanden sind
		final var schulen = parts.values().stream().filter(p -> p.art() == 1L).toList();
		assertThat(schulen).hasSizeGreaterThan(5000);
		assertThat(schulen).allSatisfy(p -> {
			assertThat(parts).containsKey(p.schulnummerSchulaufsicht());
			assertThat(parts).containsKey(p.schulnummerObereSchulaufsicht());
			assertThat(parts).containsKey(p.schulnummerTraeger());
		});
	}

}
