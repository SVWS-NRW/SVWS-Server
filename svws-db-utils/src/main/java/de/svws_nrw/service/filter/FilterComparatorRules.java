package de.svws_nrw.service.filter;

import java.util.List;
import java.util.Objects;

import de.svws_nrw.core.types.filter.FilterAttributeType;
import de.svws_nrw.core.types.filter.FilterComparator;

/**
 * Die Regeln, welche {@link FilterComparator} für welchen {@link FilterAttributeType} in einer Filterbedingung erlaubt sind.
 */
final class FilterComparatorRules {

	private static final List<FilterComparator> COMPARATORS_AUSWAHL = List.of(
			FilterComparator.EQUALS,
			FilterComparator.NOT_EQUALS,
			FilterComparator.IN,
			FilterComparator.NOT_IN,
			FilterComparator.IS_NULL,
			FilterComparator.IS_NOT_NULL
	);

	private static final List<FilterComparator> COMPARATORS_NUMBER = List.of(
			FilterComparator.EQUALS,
			FilterComparator.NOT_EQUALS,
			FilterComparator.IN,
			FilterComparator.NOT_IN,
			FilterComparator.LESS_THAN,
			FilterComparator.GREATER_THAN,
			FilterComparator.BETWEEN,
			FilterComparator.IS_NULL,
			FilterComparator.IS_NOT_NULL
	);

	private static final List<FilterComparator> COMPARATORS_DECIMAL = List.of(
			FilterComparator.LESS_THAN,
			FilterComparator.GREATER_THAN,
			FilterComparator.BETWEEN,
			FilterComparator.IS_NULL,
			FilterComparator.IS_NOT_NULL
	);

	private static final List<FilterComparator> COMPARATORS_DATE = List.of(
			FilterComparator.EQUALS,
			FilterComparator.NOT_EQUALS,
			FilterComparator.LESS_THAN,
			FilterComparator.GREATER_THAN,
			FilterComparator.BETWEEN,
			FilterComparator.IS_NULL,
			FilterComparator.IS_NOT_NULL
	);

	private static final List<FilterComparator> COMPARATORS_BOOLEAN = List.of(
			FilterComparator.EQUALS,
			FilterComparator.IS_NULL,
			FilterComparator.IS_NOT_NULL
	);

	private FilterComparatorRules() {
	}

	/**
	 * Liefert die Vergleichsoperatoren zurück, die für Filterattribute des übergebenen Typs erlaubt sind.
	 *
	 * @param type der Typ des Filterattributes
	 *
	 * @return unveränderliche Liste mit den erlaubten Vergleichsoperatoren
	 *
	 * @throws NullPointerException wenn der Typ {@code null} ist
	 */
	static List<FilterComparator> getAllowedComparators(final FilterAttributeType type) {
		Objects.requireNonNull(type, "Der Typ des Filterattributes darf nicht null sein.");

		return switch (type) {
			case STRING, ENUM, CORETYPE, CATALOG -> COMPARATORS_AUSWAHL;
			case NUMBER -> COMPARATORS_NUMBER;
			case DECIMAL -> COMPARATORS_DECIMAL;
			case DATE -> COMPARATORS_DATE;
			case BOOLEAN -> COMPARATORS_BOOLEAN;
		};
	}
}
