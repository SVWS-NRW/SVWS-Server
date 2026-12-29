package de.svws_nrw.service.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.core.types.filter.FilterAttributeType;

@DisplayName("FilterValueConverter")
class FilterValueConverterTest {

	private static final List<Class<?>> TARGET_TYPES = List.of(Integer.class, int.class, Long.class, long.class, Double.class, double.class,
			Float.class, float.class, Boolean.class, boolean.class, String.class, TestEnum.class, BigDecimal.class);

	private enum TestEnum {
		ERSTER, ZWEITER
	}

	@Nested
	@DisplayName("Parameterprüfung")
	class Parameters {

		@Test
		@DisplayName("wirft NullPointerException, wenn der Zieltyp null ist")
		void targetTypeNull() {
			assertThatThrownBy(() -> FilterValueConverter.convert(null, "1"))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Zieltyp");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn der Wert null ist")
		void valueNull() {
			assertThatThrownBy(() -> FilterValueConverter.convert(Integer.class, null))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Wert");
		}
	}

	@Nested
	@DisplayName("Integer")
	class IntegerTarget {

		@Test
		@DisplayName("wandelt eine Zeichenkette in einen Integer um und unterstützt primitive Zieltypen")
		void fromStringAndPrimitive() {
			assertThat(FilterValueConverter.convert(int.class, " 7 ")).isInstanceOf(Integer.class).isEqualTo(7);
		}

		@Test
		@DisplayName("lehnt eine Zahl außerhalb des Integer-Bereichs ab")
		void outOfRange() {
			assertThatThrownBy(() -> FilterValueConverter.convert(Integer.class, "3000000000"))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("Integer");
		}

		@Test
		@DisplayName("lehnt eine nicht numerische Zeichenkette ab und nennt den Wert")
		void notNumeric() {
			assertThatThrownBy(() -> FilterValueConverter.convert(Integer.class, "abc"))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("abc");
		}
	}

	@Nested
	@DisplayName("Long")
	class LongTarget {

		@Test
		@DisplayName("wandelt eine Zeichenkette in einen Long um und unterstützt primitive Zieltypen")
		void fromStringAndPrimitive() {
			assertThat(FilterValueConverter.convert(long.class, "6")).isInstanceOf(Long.class).isEqualTo(6L);
		}

		@Test
		@DisplayName("lehnt eine nicht numerische Zeichenkette ab")
		void notNumeric() {
			assertThatThrownBy(() -> FilterValueConverter.convert(Long.class, "x1"))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("x1");
		}
	}

	@Nested
	@DisplayName("Double")
	class DoubleTarget {

		@ParameterizedTest
		@CsvSource({ "2.5, 2.5", "2, 2.0", "-0.75, -0.75", "+1.5, 1.5", "' 2.5 ', 2.5" })
		@DisplayName("wandelt Kommazahlen und ganze Zahlen um")
		void convert_validValue_returnsDouble(final String value, final double expected) {
			assertThat(FilterValueConverter.convert(Double.class, value)).isEqualTo(expected);
		}

		@Test
		@DisplayName("unterstützt den primitiven Zieltyp")
		void convert_primitiveTarget_returnsDouble() {
			assertThat(FilterValueConverter.convert(double.class, "2.5")).isEqualTo(2.5);
		}

		@ParameterizedTest
		@ValueSource(strings = { "abc", "2,5", "NaN", "Infinity", "-Infinity", "", " ", "2.5f", "2.5d", "1e3", "0x1p3", "1.000.5", "2.", ".5" })
		@DisplayName("lehnt ungültige Werte ab und nennt den Wert und das erwartete Format")
		void convert_invalidValue_throwsException(final String value) {
			assertThatThrownBy(() -> FilterValueConverter.convert(Double.class, value))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("'" + value + "'")
					.hasMessageContaining("Punkt als Dezimaltrennzeichen");
		}

		@Test
		@DisplayName("rundet auf den Wert, den die float-Spalte der Datenbank speichert")
		void convert_valueNotExactlyRepresentable_equalsFloatColumnValue() {
			assertThat(FilterValueConverter.convert(Double.class, "0.1"))
					.isEqualTo((double) 0.1f)
					.isNotEqualTo(0.1);
		}

		@ParameterizedTest
		@ValueSource(ints = { 40, 400 })
		@DisplayName("lehnt eine Zahl außerhalb des Wertebereichs der float-Spalte ab")
		void convert_outOfRange_throwsException(final int digits) {
			final var value = "9".repeat(digits);

			assertThatThrownBy(() -> FilterValueConverter.convert(Double.class, value))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("Wertebereichs")
					.hasMessageContaining("Double");
		}
	}

	@Nested
	@DisplayName("Float")
	class FloatTarget {

		@ParameterizedTest
		@CsvSource({ "2.5, 2.5", "2, 2.0", "-0.75, -0.75", "+1.5, 1.5", "0.1, 0.1", "' 2.5 ', 2.5" })
		@DisplayName("wandelt Kommazahlen und ganze Zahlen um")
		void convert_validValue_returnsFloat(final String value, final float expected) {
			assertThat(FilterValueConverter.convert(Float.class, value)).isEqualTo(expected);
		}

		@Test
		@DisplayName("unterstützt den primitiven Zieltyp")
		void convert_primitiveTarget_returnsFloat() {
			assertThat(FilterValueConverter.convert(float.class, "2.5")).isEqualTo(2.5f);
		}

		@ParameterizedTest
		@ValueSource(strings = { "abc", "2,5", "NaN", "Infinity", "-Infinity", "", " ", "2.5f", "2.5d", "1e3", "0x1p3", "1.000.5", "2.", ".5" })
		@DisplayName("lehnt ungültige Werte ab und nennt den Wert und das erwartete Format")
		void convert_invalidValue_throwsException(final String value) {
			assertThatThrownBy(() -> FilterValueConverter.convert(Float.class, value))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("'" + value + "'")
					.hasMessageContaining("Punkt als Dezimaltrennzeichen");
		}

		@Test
		@DisplayName("lehnt eine Zahl außerhalb des Wertebereichs ab")
		void convert_outOfRange_throwsException() {
			final var value = "9".repeat(40);

			assertThatThrownBy(() -> FilterValueConverter.convert(Float.class, value))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("Wertebereichs")
					.hasMessageContaining("Float");
		}

		@Test
		@DisplayName("rundet auf denselben Wert wie das Float-Feld und nicht auf den davon abweichenden Double-Wert")
		void convert_valueNotExactlyRepresentable_equalsFloatFieldValue() {
			assertThat(FilterValueConverter.convert(Float.class, "0.1"))
					.isEqualTo(0.1f)
					.isNotEqualTo(0.1);
		}
	}

	@Nested
	@DisplayName("String")
	class StringTarget {

		@Test
		@DisplayName("übernimmt eine Zeichenkette unverändert")
		void fromString() {
			assertThat(FilterValueConverter.convert(String.class, "2010-05-01")).isEqualTo("2010-05-01");
		}
	}

	@Nested
	@DisplayName("Boolean")
	class BooleanTarget {

		@Test
		@DisplayName("wandelt true und false ohne Beachtung der Groß- und Kleinschreibung um")
		void fromString() {
			assertThat(FilterValueConverter.convert(Boolean.class, "TRUE")).isEqualTo(true);
			assertThat(FilterValueConverter.convert(boolean.class, "false")).isEqualTo(false);
		}

		@Test
		@DisplayName("lehnt andere Zeichenketten ab")
		void invalid() {
			assertThatThrownBy(() -> FilterValueConverter.convert(Boolean.class, "ja"))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("ja");
		}
	}

	@Nested
	@DisplayName("Enum")
	class EnumTarget {

		@Test
		@DisplayName("ermittelt die Konstante über den Namen ohne Beachtung der Groß- und Kleinschreibung")
		void fromName() {
			assertThat(FilterValueConverter.convert(TestEnum.class, "zweiter")).isSameAs(TestEnum.ZWEITER);
		}

		@Test
		@DisplayName("lehnt einen unbekannten Namen ab und nennt die erlaubten Werte")
		void unknownName() {
			assertThatThrownBy(() -> FilterValueConverter.convert(TestEnum.class, "dritter"))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("dritter")
					.hasMessageContaining("ERSTER")
					.hasMessageContaining("ZWEITER");
		}
	}

	private static Stream<Arguments> supportedTargetTypes() {
		return Stream.of(
				arguments(FilterAttributeType.STRING, List.of(String.class)),
				arguments(FilterAttributeType.NUMBER, List.of(Integer.class, int.class, Long.class, long.class)),
				arguments(FilterAttributeType.DECIMAL, List.of(Double.class, double.class, Float.class, float.class)),
				arguments(FilterAttributeType.DATE, List.of(String.class)),
				arguments(FilterAttributeType.BOOLEAN, List.of(Boolean.class, boolean.class)),
				arguments(FilterAttributeType.ENUM, List.of(TestEnum.class)),
				arguments(FilterAttributeType.CORETYPE, List.of(Integer.class, int.class, Long.class, long.class, String.class)),
				arguments(FilterAttributeType.CATALOG, List.of(Integer.class, int.class, Long.class, long.class, String.class)));
	}

	@ParameterizedTest
	@MethodSource("supportedTargetTypes")
	@DisplayName("isSupported: erlaubt je Attributtyp genau die dazu passenden Zieltypen")
	void isSupported_attributeType_acceptsOnlyMatchingTargetTypes(final FilterAttributeType attributeType, final List<Class<?>> expected) {
		final var supported = TARGET_TYPES.stream()
				.filter(targetType -> FilterValueConverter.isSupported(attributeType, targetType))
				.toList();

		assertThat(supported).isEqualTo(expected);
	}

	@Test
	@DisplayName("isSupported: die Testdaten decken jeden Attributtyp ab")
	void isSupported_testData_coversEveryAttributeType() {
		assertThat(supportedTargetTypes().map(arguments -> arguments.get()[0]))
				.containsExactlyInAnyOrder((Object[]) FilterAttributeType.values());
	}

	@Test
	@DisplayName("isSupported: wirft NullPointerException, wenn der Typ des Filterattributes null ist")
	void isSupported_attributeTypeNull_throwsException() {
		assertThatThrownBy(() -> FilterValueConverter.isSupported(null, Double.class))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Filterattributes");
	}

	@Test
	@DisplayName("isSupported: wirft NullPointerException, wenn der Zieltyp null ist")
	void isSupported_targetTypeNull_throwsException() {
		assertThatThrownBy(() -> FilterValueConverter.isSupported(FilterAttributeType.NUMBER, null))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Zieltyp");
	}

	@Test
	@DisplayName("lehnt nicht unterstützte Zieltypen ab")
	void unsupportedType() {
		assertThatThrownBy(() -> FilterValueConverter.convert(BigDecimal.class, "1.5"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("BigDecimal")
				.hasMessageContaining("nicht unterstützt");
	}
}
