package de.svws_nrw.core.data.uv;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import de.svws_nrw.core.data.uv.regel.UvBlockungRegelPrioritaet;

/**
 * Tests für die DTOs eines UV-Blockungsergebnisses.
 */
@DisplayName("UV-Blockungsergebnis")
class TestUvBlockungsergebnis {

	/** Der Mapper für die JSON-Tests. */
	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Test
	@DisplayName("hat die erwarteten Standardwerte")
	void testDefaults() {
		final UvBlockungsergebnis ergebnis = new UvBlockungsergebnis();

		assertThat(ergebnis.id).isEqualTo(-1);
		assertThat(ergebnis.idStundenplanKonfiguration).isEqualTo(-1);
		assertThat(ergebnis.name).isEqualTo("Blockung");
		assertThat(ergebnis.bewertung).isNotNull();
		assertThat(ergebnis.bewertung.malusByPrioritaet).hasSize(UvBlockungRegelPrioritaet.values().length).containsOnly(0);
		assertThat(ergebnis.bewertung.malusByPrioritaet[UvBlockungRegelPrioritaet.DEAKTIVIERT.nr]).isZero();
		assertThat(ergebnis.lerngruppenLehrer).isNotNull().isEmpty();
		assertThat(ergebnis.klassenLehrer).isNotNull().isEmpty();
	}

	@Test
	@DisplayName("kann vollständig nach JSON serialisiert und wieder eingelesen werden")
	void testJsonRoundtrip() throws Exception {
		final UvBlockungsergebnis ergebnis = new UvBlockungsergebnis();
		ergebnis.id = 42;
		ergebnis.idStundenplanKonfiguration = 815;
		ergebnis.name = "Testblockung";

		ergebnis.bewertung.malusByPrioritaet[UvBlockungRegelPrioritaet.SEHR_HOCH.nr] = 3;
		ergebnis.bewertung.malusByPrioritaet[UvBlockungRegelPrioritaet.MITTEL.nr] = 4;

		final UvLerngruppenLehrer lehrer = new UvLerngruppenLehrer();
		lehrer.id = -1;
		lehrer.idPlanungsabschnitt = 815;
		lehrer.idLerngruppe = 2001;
		lehrer.idLehrer = 3001;
		lehrer.reihenfolge = 1;
		lehrer.wochenstunden = 4.0;
		lehrer.wochenstundenAngerechnet = 4.0;
		ergebnis.lerngruppenLehrer.add(lehrer);

		final UvKlassenLehrer klassenLehrer = new UvKlassenLehrer();
		klassenLehrer.id = -1;
		klassenLehrer.idPlanungsabschnitt = 815;
		klassenLehrer.idKlasse = 4001;
		klassenLehrer.idLehrer = 3002;
		klassenLehrer.reihenfolge = 1;
		ergebnis.klassenLehrer.add(klassenLehrer);

		final String json = MAPPER.writeValueAsString(ergebnis);
		final UvBlockungsergebnis wiederEingelesen = MAPPER.readValue(json, UvBlockungsergebnis.class);

		assertThat(wiederEingelesen).usingRecursiveComparison().isEqualTo(ergebnis);
		assertThat(wiederEingelesen.bewertung.malusByPrioritaet).hasSize(UvBlockungRegelPrioritaet.values().length);
		assertThat(wiederEingelesen.bewertung.malusByPrioritaet[UvBlockungRegelPrioritaet.DEAKTIVIERT.nr]).isZero();
	}

}
