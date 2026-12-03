package de.svws_nrw.repo.filter;

import java.util.List;
import java.util.Objects;

import de.svws_nrw.core.types.filter.FilterLogicalOperator;

/**
 * Eine Gruppe einer Filterabfrage im internen Filtermodell. Die Gruppe verknüpft ihre Bedingungen und Untergruppen logisch miteinander.
 *
 * @param logicalOperator die logische Verknüpfung der Bedingungen und Untergruppen
 * @param conditions die Bedingungen der Gruppe
 * @param groups die Untergruppen der Gruppe
 */
public record FilterGroupNode(FilterLogicalOperator logicalOperator, List<FilterConditionNode> conditions, List<FilterGroupNode> groups) {

	/**
	 * Erzeugt eine neue Gruppe und legt unveränderliche Kopien der Bedingungen und Untergruppen an.
	 *
	 * @param logicalOperator die logische Verknüpfung der Bedingungen und Untergruppen
	 * @param conditions die Bedingungen der Gruppe
	 * @param groups die Untergruppen der Gruppe
	 *
	 * @throws NullPointerException wenn einer der Parameter oder ein Listenelement {@code null} ist
	 */
	public FilterGroupNode {
		Objects.requireNonNull(logicalOperator, "Die Verknüpfung darf nicht null sein.");
		Objects.requireNonNull(conditions, "Die Bedingungen dürfen nicht null sein.");
		Objects.requireNonNull(groups, "Die Untergruppen dürfen nicht null sein.");
		conditions = List.copyOf(conditions);
		groups = List.copyOf(groups);
	}

	/**
	 * Prüft, ob die Gruppe keine Bedingung enthält, weder direkt noch in einer ihrer Untergruppen.
	 *
	 * @return {@code true}, wenn die Gruppe keine Bedingung enthält, sonst {@code false}
	 */
	public boolean isEmpty() {
		return conditions.isEmpty() && groups.stream()
				.allMatch(FilterGroupNode::isEmpty);
	}
}
