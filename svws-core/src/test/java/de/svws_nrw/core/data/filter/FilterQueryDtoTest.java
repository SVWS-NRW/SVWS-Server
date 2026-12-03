package de.svws_nrw.core.data.filter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.types.filter.FilterLogicalOperator;

/**
 * Tests für die Standardwerte der Core-DTOs einer Filterabfrage. Die Listen dürfen nie {@code null} sein, damit der
 * transpilierte TypeScript-Code und der Server ohne Null-Prüfungen damit arbeiten können.
 */
@DisplayName("Filterabfrage-DTOs")
class FilterQueryDtoTest {

	@Nested
	@DisplayName("FilterCondition")
	class Condition {

		@Test
		@DisplayName("hat leere Werte sowie ein leeres Attribut und einen leeren Komparator")
		void defaults() {
			final var cut = new FilterCondition();

			assertThat(cut)
					.returns("", c -> c.attribute)
					.returns("", c -> c.comparator)
					.returns(List.of(), c -> c.values);
		}
	}

	@Nested
	@DisplayName("FilterGroup")
	class Group {

		@Test
		@DisplayName("verknüpft standardmäßig mit AND und hat leere Listen für Bedingungen und Untergruppen")
		void defaults() {
			final var cut = new FilterGroup();

			assertThat(cut)
					.returns(FilterLogicalOperator.AND.getKey(), g -> g.logicalOperator)
					.returns(List.of(), g -> g.conditions)
					.returns(List.of(), g -> g.groups);
		}

		@Test
		@DisplayName("kann Untergruppen rekursiv aufnehmen")
		void nesting() {
			final var cut = new FilterGroup();
			final var child = new FilterGroup();
			child.logicalOperator = FilterLogicalOperator.OR.getKey();

			cut.groups.add(child);

			assertThat(cut.groups).singleElement()
					.returns(FilterLogicalOperator.OR.getKey(), g -> g.logicalOperator);
		}
	}

	@Nested
	@DisplayName("FilterQueryRequest")
	class Request {

		@Test
		@DisplayName("hat ohne Angabe keinen gültigen Schuljahresabschnitt und eine leere Wurzelgruppe")
		void defaults() {
			final var cut = new FilterQueryRequest();

			assertThat(cut)
					.returns(-1L, r -> r.idSchuljahresabschnitt)
					.extracting(r -> r.filter)
					.isNotNull()
					.returns(List.of(), g -> g.conditions)
					.returns(List.of(), g -> g.groups);
		}
	}

	@Nested
	@DisplayName("FilterQueryResponse")
	class Response {

		@Test
		@DisplayName("hat eine leere ID-Liste")
		void defaults() {
			final var cut = new FilterQueryResponse();

			assertThat(cut.ids).isNotNull().isEmpty();
		}
	}
}
