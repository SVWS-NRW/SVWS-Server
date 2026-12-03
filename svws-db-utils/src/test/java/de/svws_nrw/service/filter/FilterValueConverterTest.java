package de.svws_nrw.service.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("FilterValueConverter")
class FilterValueConverterTest {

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

	@Test
	@DisplayName("isSupported: erkennt unterstützte Typen inklusive primitiver Typen und Enums")
	void isSupported() {
		assertThat(FilterValueConverter.isSupported(Integer.class)).isTrue();
		assertThat(FilterValueConverter.isSupported(long.class)).isTrue();
		assertThat(FilterValueConverter.isSupported(Boolean.class)).isTrue();
		assertThat(FilterValueConverter.isSupported(String.class)).isTrue();
		assertThat(FilterValueConverter.isSupported(TestEnum.class)).isTrue();
	}

	@Test
	@DisplayName("isSupported: lehnt nicht unterstützte Typen ab und wirft bei null eine NullPointerException")
	void isSupportedRejects() {
		assertThat(FilterValueConverter.isSupported(Double.class)).isFalse();
		assertThatThrownBy(() -> FilterValueConverter.isSupported(null))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Zieltyp");
	}

	@Test
	@DisplayName("lehnt nicht unterstützte Zieltypen ab")
	void unsupportedType() {
		assertThatThrownBy(() -> FilterValueConverter.convert(Double.class, "1.5"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Double")
				.hasMessageContaining("nicht unterstützt");
	}
}
