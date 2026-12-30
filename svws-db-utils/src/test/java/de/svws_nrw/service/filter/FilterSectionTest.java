package de.svws_nrw.service.filter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FilterSection")
class FilterSectionTest {

	@ParameterizedTest
	@CsvSource({
			"SCHUELER_ALLGEMEIN, Allgemein",
			"SCHUELER_STATUSDATEN, Statusdaten",
			"SCHUELER_WOHNORT_UND_KONTAKTDATEN, Wohnort und Kontaktdaten"
	})
	@DisplayName("getLabel | liefert den Anzeigenamen des Abschnitts")
	void getLabel_eachSection_returnsLabel(final FilterSection section, final String label) {
		assertThat(section.getLabel()).isEqualTo(label);
	}
}
