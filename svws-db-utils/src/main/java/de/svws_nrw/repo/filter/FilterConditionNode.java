package de.svws_nrw.repo.filter;

import java.util.List;
import java.util.Objects;

import de.svws_nrw.core.types.filter.FilterComparator;

/**
 * Eine einzelne Bedingung einer Filterabfrage im internen Filtermodell. Sie vergleicht den Wert eines Entity-Feldes mit den angegebenen Werten.
 *
 * @param entityProperty Name des Entity-Properties, dessen Wert verglichen wird
 * @param comparator der Vergleichsoperator
 * @param values die bereits typisierten Vergleichswerte; bei {@link FilterComparator#IS_NULL} und {@link FilterComparator#IS_NOT_NULL} leer
 */
public record FilterConditionNode(String entityProperty, FilterComparator comparator, List<Object> values) {

	/**
	 * Erzeugt eine neue Bedingung und legt eine unveränderliche Kopie der Werte an.
	 *
	 * @param entityProperty Name des Entity-Properties, dessen Wert verglichen wird
	 * @param comparator der Vergleichsoperator
	 * @param values die bereits typisierten Vergleichswerte
	 *
	 * @throws NullPointerException wenn einer der Parameter oder ein Wert {@code null} ist
	 * @throws IllegalArgumentException wenn die Property leer ist
	 */
	public FilterConditionNode {
		Objects.requireNonNull(entityProperty, "Die Property darf nicht null sein.");
		Objects.requireNonNull(comparator, "Der Komparator darf nicht null sein.");
		Objects.requireNonNull(values, "Die Werte dürfen nicht null sein.");
		if (entityProperty.isBlank()) {
			throw new IllegalArgumentException("Die Property darf nicht leer sein.");
		}
		values = List.copyOf(values);
	}
}
