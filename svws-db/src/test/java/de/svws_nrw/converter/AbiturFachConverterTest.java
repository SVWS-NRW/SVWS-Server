package de.svws_nrw.converter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.db.converter.current.gost.AbiturFachConverter;

@DisplayName("Diese Testklasse testet die Klasse AbiturFachConverter")
class AbiturFachConverterTest {

	private final AbiturFachConverter converter = new AbiturFachConverter();

	@ParameterizedTest
	@ValueSource(ints = { 1, 5, 6, 8 })
	@DisplayName("Die Nummern 1 bis 8 werden in beide Richtungen konvertiert")
	void testGueltigeNummer(final int nummer) {
		assertThat(converter.convertToDatabaseColumn(nummer)).isEqualTo(String.valueOf(nummer));
		assertThat(converter.convertToEntityAttribute(String.valueOf(nummer))).isEqualTo(nummer);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", " ", "-", "0", "9" })
	@DisplayName("convertToEntityAttribute | null und ungültige Werte werden zu null")
	void testUngueltigerDatenbankwert(final String wert) {
		assertThat(converter.convertToEntityAttribute(wert)).isNull();
	}

	@Test
	@DisplayName("convertToDatabaseColumn | null bleibt null")
	void testConvertToDatabaseColumnNull() {
		assertThat(converter.convertToDatabaseColumn(null)).isNull();
	}

}
