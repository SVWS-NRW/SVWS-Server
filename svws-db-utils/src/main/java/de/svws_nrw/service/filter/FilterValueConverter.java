package de.svws_nrw.service.filter;

import java.lang.invoke.MethodType;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import de.svws_nrw.core.types.filter.FilterAttributeType;

/**
 * Wandelt Vergleichswerte einer Filterbedingung aus ihrer Textform in den Java-Typ des Entity-Feldes um, mit dem sie verglichen werden.
 *
 * <p>Unterstützt werden {@link Integer}, {@link Long}, {@link Double}, {@link Float}, {@link String}, {@link Boolean} und Enums. Enums
 * werden über den Namen der Konstante ohne Beachtung der Groß- und Kleinschreibung umgewandelt. Kommazahlen werden mit Punkt als
 * Dezimaltrennzeichen angegeben.</p>
 */
final class FilterValueConverter {

	/* Double.valueOf und Float.valueOf akzeptieren auch NaN, Infinity, Hexadezimalzahlen und Typsuffixe wie 2.5f. Das Muster schließt sie aus. */
	private static final Pattern PATTERN_DECIMAL = Pattern.compile("[+-]?[0-9]+(\\.[0-9]+)?");

	private FilterValueConverter() {
	}

	/**
	 * Prüft, ob Filterattribute des übergebenen Typs auf Entity-Felder mit dem übergebenen Zieltyp verweisen dürfen.
	 * Primitive Zieltypen werden wie ihre Wrapper-Typen behandelt.
	 *
	 * @param attributeType der Typ des Filterattributes
	 * @param targetType der Java-Typ des Entity-Feldes
	 *
	 * @return {@code true}, wenn der Zieltyp für den Typ des Filterattributes unterstützt wird, sonst {@code false}
	 *
	 * @throws NullPointerException wenn einer der Parameter {@code null} ist
	 */
	static boolean isSupported(final FilterAttributeType attributeType, final Class<?> targetType) {
		Objects.requireNonNull(attributeType, "Der Typ des Filterattributes darf nicht null sein.");
		Objects.requireNonNull(targetType, "Der Zieltyp darf nicht null sein.");
		final var type = wrap(targetType);

		return switch (attributeType) {
			case STRING, DATE -> type == String.class;
			case NUMBER -> isInteger(type);
			case DECIMAL -> (type == Double.class) || (type == Float.class);
			case BOOLEAN -> type == Boolean.class;
			case ENUM -> type.isEnum();
			case CORETYPE, CATALOG -> isInteger(type) || (type == String.class);
		};
	}

	private static boolean isInteger(final Class<?> type) {
		return (type == Integer.class) || (type == Long.class);
	}

	private static Class<?> wrap(final Class<?> type) {
		return MethodType.methodType(type).wrap().returnType();
	}

	/**
	 * Wandelt den Wert in den übergebenen Zieltyp um. Primitive Zieltypen werden wie ihre Wrapper-Typen behandelt.
	 *
	 * @param targetType der Java-Typ des Entity-Feldes
	 * @param value der Vergleichswert in Textform
	 *
	 * @return der umgewandelte Wert
	 *
	 * @throws NullPointerException wenn der Zieltyp oder der Wert {@code null} ist
	 * @throws IllegalArgumentException wenn der Zieltyp nicht unterstützt wird oder der Wert nicht umgewandelt werden kann
	 */
	static Object convert(final Class<?> targetType, final String value) {
		Objects.requireNonNull(targetType, "Der Zieltyp darf nicht null sein.");
		Objects.requireNonNull(value, "Der Wert darf nicht null sein.");

		final var type = wrap(targetType);
		if (type == String.class) {
			return value;
		}
		if (type == Integer.class) {
			return parseInteger(value);
		}
		if (type == Long.class) {
			return parseLong(value);
		}
		if (type == Double.class) {
			return parseDouble(value);
		}
		if (type == Float.class) {
			return parseFloat(value);
		}
		if (type == Boolean.class) {
			return parseBoolean(value);
		}
		if (type.isEnum()) {
			return parseEnumConstant(type, value);
		}
		throw new IllegalArgumentException("Der Typ %s wird für Filterwerte nicht unterstützt.".formatted(type.getSimpleName()));
	}

	private static Integer parseInteger(final String text) {
		try {
			return Integer.valueOf(text.trim());
		} catch (final NumberFormatException e) {
			throw createConversionError(text, Integer.class, e);
		}
	}

	private static Long parseLong(final String text) {
		try {
			return Long.valueOf(text.trim());
		} catch (final NumberFormatException e) {
			throw createConversionError(text, Long.class, e);
		}
	}

	/* Kommaspalten sind in der Datenbank float, in den Entities aber Double. Ohne die Rundung auf Float stimmen die Grenzen beim Vergleich nicht. */
	private static Double parseDouble(final String text) {
		final var value = (double) Float.parseFloat(requireDecimalFormat(text));
		if (Double.isInfinite(value)) {
			throw createOutOfRangeError(text, Double.class);
		}
		return value;
	}

	private static Float parseFloat(final String text) {
		final var value = Float.valueOf(requireDecimalFormat(text));
		if (value.isInfinite()) {
			throw createOutOfRangeError(text, Float.class);
		}
		return value;
	}

	private static String requireDecimalFormat(final String text) {
		final var trimmed = text.trim();
		if (!PATTERN_DECIMAL.matcher(trimmed).matches()) {
			throw new IllegalArgumentException(
					"Der Wert '%s' ist keine gültige Kommazahl. Erwartet wird eine Zahl mit Punkt als Dezimaltrennzeichen, z. B. 2.5.".formatted(text));
		}
		return trimmed;
	}

	private static IllegalArgumentException createOutOfRangeError(final String text, final Class<?> type) {
		return new IllegalArgumentException("Der Wert '%s' liegt außerhalb des Wertebereichs des Typs %s.".formatted(text, type.getSimpleName()));
	}

	private static Boolean parseBoolean(final String text) {
		final var trimmed = text.trim();
		if ("true".equalsIgnoreCase(trimmed)) {
			return Boolean.TRUE;
		}
		if ("false".equalsIgnoreCase(trimmed)) {
			return Boolean.FALSE;
		}
		throw new IllegalArgumentException("Der Wert '%s' kann nicht in den Typ Boolean umgewandelt werden.".formatted(text));
	}

	private static Object parseEnumConstant(final Class<?> enumType, final String text) {
		return Arrays.stream(enumType.getEnumConstants())
				.filter(constant -> ((Enum<?>) constant).name().equalsIgnoreCase(text.trim()))
				.findFirst()
				.orElseThrow(() -> createUnknownEnumConstantError(enumType, text));
	}

	private static IllegalArgumentException createUnknownEnumConstantError(final Class<?> enumType, final String text) {
		final var allowed = Arrays.stream(enumType.getEnumConstants())
				.map(constant -> ((Enum<?>) constant).name())
				.collect(Collectors.joining(", "));

		return new IllegalArgumentException("Der Wert '%s' ist für %s nicht erlaubt. Erlaubt sind: %s".formatted(text, enumType.getSimpleName(), allowed));
	}

	private static IllegalArgumentException createConversionError(final String text, final Class<?> type, final Exception cause) {
		return new IllegalArgumentException("Der Wert '%s' kann nicht in den Typ %s umgewandelt werden.".formatted(text, type.getSimpleName()), cause);
	}
}
