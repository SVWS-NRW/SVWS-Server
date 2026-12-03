package de.svws_nrw.repo.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.types.filter.FilterComparator;
import de.svws_nrw.core.types.filter.FilterLogicalOperator;

@DisplayName("Internes Filtermodell")
class FilterQueryTest {

	private static FilterConditionNode condition() {
		return new FilterConditionNode("idStatus", FilterComparator.EQUALS, List.of(2L));
	}

	private static FilterGroupNode emptyGroup() {
		return new FilterGroupNode(FilterLogicalOperator.AND, List.of(), List.of());
	}

	@Nested
	@DisplayName("FilterConditionNode")
	class ConditionNode {

		@Test
		@DisplayName("übernimmt Property, Komparator und Werte")
		void keepsValues() {
			final var cut = new FilterConditionNode("idStatus", FilterComparator.IN, List.of(2L, 3L));

			assertThat(cut)
					.returns("idStatus", FilterConditionNode::entityProperty)
					.returns(FilterComparator.IN, FilterConditionNode::comparator)
					.returns(List.of(2L, 3L), FilterConditionNode::values);
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Property null ist")
		void propertyNull() {
			final List<Object> values = List.of();

			assertThatThrownBy(() -> new FilterConditionNode(null, FilterComparator.IS_NULL, values))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Property");
		}

		@Test
		@DisplayName("wirft IllegalArgumentException, wenn die Property leer ist")
		void propertyBlank() {
			final List<Object> values = List.of();

			assertThatThrownBy(() -> new FilterConditionNode(" ", FilterComparator.IS_NULL, values))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("Property");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn der Komparator null ist")
		void comparatorNull() {
			final List<Object> values = List.of();

			assertThatThrownBy(() -> new FilterConditionNode("idStatus", null, values))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Komparator");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Werteliste null ist")
		void valuesNull() {
			assertThatThrownBy(() -> new FilterConditionNode("idStatus", FilterComparator.EQUALS, null))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Werte");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Werteliste ein null-Element enthält")
		void valuesContainNull() {
			final List<Object> values = new ArrayList<>();
			values.add(null);

			assertThatThrownBy(() -> new FilterConditionNode("idStatus", FilterComparator.EQUALS, values))
					.isInstanceOf(NullPointerException.class);
		}

		@Test
		@DisplayName("legt eine unveränderliche Kopie der Werte an")
		void copiesValues() {
			final List<Object> values = new ArrayList<>(List.of(2L));
			final var cut = new FilterConditionNode("idStatus", FilterComparator.EQUALS, values);

			values.add(3L);
			final var result = cut.values();

			assertThat(result).containsExactly(2L);
			assertThatThrownBy(() -> result.add(4L)).isInstanceOf(UnsupportedOperationException.class);
		}
	}

	@Nested
	@DisplayName("FilterGroupNode")
	class GroupNode {

		@Test
		@DisplayName("wirft NullPointerException, wenn die Verknüpfung null ist")
		void logicNull() {
			assertThatThrownBy(() -> new FilterGroupNode(null, List.of(), List.of()))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Verknüpfung");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Bedingungen null sind")
		void conditionsNull() {
			assertThatThrownBy(() -> new FilterGroupNode(FilterLogicalOperator.AND, null, List.of()))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Bedingungen");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Untergruppen null sind")
		void groupsNull() {
			assertThatThrownBy(() -> new FilterGroupNode(FilterLogicalOperator.AND, List.of(), null))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Untergruppen");
		}

		@Test
		@DisplayName("legt unveränderliche Kopien der Bedingungen und Untergruppen an")
		void copiesLists() {
			final var conditions = new ArrayList<>(List.of(condition()));
			final var groups = new ArrayList<>(List.of(emptyGroup()));
			final var cut = new FilterGroupNode(FilterLogicalOperator.OR, conditions, groups);

			conditions.clear();
			groups.clear();
			final var resultConditions = cut.conditions();
			final var resultGroups = cut.groups();
			final var otherCondition = condition();
			final var otherGroup = emptyGroup();

			assertThat(resultConditions).hasSize(1);
			assertThat(resultGroups).hasSize(1);
			assertThatThrownBy(() -> resultConditions.add(otherCondition)).isInstanceOf(UnsupportedOperationException.class);
			assertThatThrownBy(() -> resultGroups.add(otherGroup)).isInstanceOf(UnsupportedOperationException.class);
		}

		@Test
		@DisplayName("isEmpty | ist true ohne Bedingungen und Untergruppen")
		void isEmptyWithoutContent() {
			assertThat(emptyGroup().isEmpty()).isTrue();
		}

		@Test
		@DisplayName("isEmpty | ist true, wenn nur leere Untergruppen vorhanden sind")
		void isEmptyWithOnlyEmptyGroups() {
			final var cut = new FilterGroupNode(FilterLogicalOperator.AND, List.of(), List.of(emptyGroup(), emptyGroup()));

			assertThat(cut.isEmpty()).isTrue();
		}

		@Test
		@DisplayName("isEmpty | ist false bei einer eigenen Bedingung")
		void isNotEmptyWithCondition() {
			final var cut = new FilterGroupNode(FilterLogicalOperator.AND, List.of(condition()), List.of());

			assertThat(cut.isEmpty()).isFalse();
		}

		@Test
		@DisplayName("isEmpty | ist false, wenn eine verschachtelte Untergruppe eine Bedingung enthält")
		void isNotEmptyWithNestedCondition() {
			final var nested = new FilterGroupNode(FilterLogicalOperator.OR, List.of(condition()), List.of());
			final var cut = new FilterGroupNode(FilterLogicalOperator.AND, List.of(), List.of(emptyGroup(), nested));

			assertThat(cut.isEmpty()).isFalse();
		}
	}

	@Nested
	@DisplayName("FilterQuery")
	class Query {

		@Test
		@DisplayName("übernimmt Schuljahresabschnitt und Wurzelgruppe")
		void keepsValues() {
			final var root = emptyGroup();

			final var cut = new FilterQuery(42L, root);

			assertThat(cut)
					.returns(42L, FilterQuery::idSchuljahresabschnitt)
					.returns(root, FilterQuery::root);
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Wurzelgruppe null ist")
		void rootNull() {
			assertThatThrownBy(() -> new FilterQuery(42L, null))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Wurzelgruppe");
		}
	}
}
