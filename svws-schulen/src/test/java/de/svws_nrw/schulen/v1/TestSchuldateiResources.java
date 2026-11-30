package de.svws_nrw.schulen.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.schulen.v1.SchuldateiResources.Verweis;
import de.svws_nrw.schulen.v1.generator.SchuldateiResourceGenerator;
import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;

/**
 * Tests für den schnellen Zugriff auf die Organisationseinheiten der mitgelieferten Schuldatei über die Schulnummer.
 */
@DisplayName("Teste den Zugriff auf die Organisationseinheiten der mitgelieferten Schuldatei.")
class TestSchuldateiResources {

	@Test
	@DisplayName("Eine Organisationseinheit lässt sich über die Schulnummer lesen und einlesen")
	void testReadOrganisationseinheit() throws IOException {
		final String json = SchuldateiResources.readOrganisationseinheit("100000");

		assertNotNull(json);
		final SchuldateiOrganisationseinheit oe = SchuldateiReader.createObjectMapper().readValue(json, SchuldateiOrganisationseinheit.class);
		assertEquals("100000", oe.schulnummer);
		assertEquals("10100", oe.grunddaten.schultraegernummer);
	}

	@Test
	@DisplayName("Auch Organisationseinheiten mit kurzer Schulnummer (z.B. Schulaufsichtsbehörden) sind lesbar")
	void testReadShortSchulnummer() {
		assertNotNull(SchuldateiResources.readOrganisationseinheit("2501"));
	}

	@Test
	@DisplayName("Für eine unbekannte oder ungültige Schulnummer wird null geliefert")
	void testUnknownSchulnummer() {
		assertNull(SchuldateiResources.readOrganisationseinheit("999999"));
		assertNull(SchuldateiResources.readOrganisationseinheit(""));
		assertNull(SchuldateiResources.readOrganisationseinheit("1234567"));
		assertNull(SchuldateiResources.readOrganisationseinheit("../1"));
		assertNull(SchuldateiResources.readOrganisationseinheit("10 0"));
	}

	@Test
	@DisplayName("Der Verweis-Index enthält jede Organisationseinheit der Schuldatei mit Art, Schulaufsicht und Träger")
	void testVerweise() throws IOException {
		final List<Verweis> verweise = SchuldateiResources.readVerweise();

		assertEquals(SchuldateiReader.readSchuldatei(SchuldateiResources.readKonten()).organisationseinheit.size(), verweise.size());
		final Verweis schule = verweise.stream().filter(v -> v.schulnummer().equals("100000")).findFirst().orElseThrow();
		assertEquals(1L, schule.art());
		assertEquals("10100", schule.schultraeger());
		assertEquals("2501", schule.untereSchulaufsicht());
		assertEquals("2501", schule.obereSchulaufsicht());
		final Verweis behoerde = verweise.stream().filter(v -> v.schulnummer().equals("2501")).findFirst().orElseThrow();
		assertEquals(3L, behoerde.art());
		assertNull(behoerde.schultraeger());
	}

	@Test
	@DisplayName("Die Organisationseinheiten einer Art werden über den Index gelesen, ohne die übrigen zu lesen")
	void testReadByArt() throws IOException {
		final List<String> schulen = SchuldateiResources.readOrganisationseinheiten(1L);

		assertEquals(SchuldateiResources.readVerweise().stream().filter(v -> v.art() == 1L).count(), schulen.size());
		assertTrue(schulen.size() > 5000);
		assertTrue(schulen.getFirst().contains("\"oeart\":\"1\""));
	}

	@Test
	@DisplayName("Die Konten werden aus den einzelnen Ressourcen in der Reihenfolge des Index zusammengesetzt")
	void testReadKonten() throws IOException {
		final List<Verweis> verweise = SchuldateiResources.readVerweise();

		final var konten = SchuldateiReader.readSchuldatei(SchuldateiResources.readKonten()).organisationseinheit;

		assertEquals(verweise.size(), konten.size());
		assertEquals(verweise.getFirst().schulnummer(), konten.getFirst().schulnummer);
		assertEquals(verweise.getLast().schulnummer(), konten.getLast().schulnummer);
	}

	@Test
	@DisplayName("Die eingecheckten Dateien der Organisationseinheiten und der Verweis-Index passen zueinander")
	void testIndexMatchesFiles() throws IOException {
		final Path dir = Path.of("src/main/resources/de/svws_nrw/schulen/v1/data");
		final var mapper = SchuldateiReader.createObjectMapper();
		final Set<String> dateien;
		try (Stream<Path> files = Files.list(dir.resolve(SchuldateiResourceGenerator.DIR_ORGANISATIONSEINHEITEN))) {
			dateien = files.map(f -> f.getFileName().toString()).collect(Collectors.toSet());
		}
		final Set<String> indexiert = new HashSet<>();
		for (final Verweis verweis : SchuldateiResources.readVerweise()) {
			assertTrue(indexiert.add(verweis.schulnummer()), "Doppelter Eintrag im Verweis-Index: " + verweis.schulnummer());
			final String json = SchuldateiResources.readOrganisationseinheit(verweis.schulnummer());
			assertNotNull(json, "Die Datei der Organisationseinheit fehlt: " + verweis.schulnummer());
			final var node = mapper.readTree(json);
			assertEquals(verweis.schulnummer(), node.path("schulnummer").asText(), "Die Datei enthält eine andere Schulnummer.");
			assertEquals(verweis.art(), node.path("oeart").asLong(0L), "Die Art im Verweis-Index weicht ab: " + verweis.schulnummer());
		}
		assertEquals(indexiert.stream().map(n -> n + ".json").collect(Collectors.toSet()), dateien,
				"Es gibt Dateien, die nicht im Verweis-Index stehen, oder Einträge ohne Datei.");
	}

}
