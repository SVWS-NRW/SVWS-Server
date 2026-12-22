package de.svws_nrw.data.gost;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.db.dto.current.gost.DTOGostSchuelerFachbelegungen;

@DisplayName("Abiturfach der Leistungsdaten beim Aktivieren und Synchronisieren einer Blockung")
class DataGostBlockungsergebnisseAbiturfachTest {

	@ParameterizedTest(name = "{0}, Abiturfach {1} der Fachwahl: {2}")
	@CsvSource(nullValues = "null", value = {
			// In der EF gibt es noch kein Abiturfach
			"EF1, 1,    null",
			"EF2, 3,    null",
			"EF2, null, null",
			"Q11, 1,    1",
			"Q12, 3,    3",
			"Q21, 4,    4",
			"Q22, 5,    5",
			"Q11, null, null"
	})
	@DisplayName("getAbiturfach")
	void getAbiturfach(final GostHalbjahr halbjahr, final Integer abiturfach, final String erwartet) {
		final DTOGostSchuelerFachbelegungen fachwahl = new DTOGostSchuelerFachbelegungen(1L, 2L);
		fachwahl.AbiturFach = abiturfach;
		assertThat(DataGostBlockungsergebnisse.getAbiturfach(fachwahl, halbjahr)).isEqualTo(erwartet);
	}

}
