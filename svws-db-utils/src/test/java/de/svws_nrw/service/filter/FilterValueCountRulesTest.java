package de.svws_nrw.service.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.types.filter.FilterComparator;

@DisplayName("FilterValueCountRules")
class FilterValueCountRulesTest {

	@Test
	@DisplayName("findViolation | EQUALS, NOT_EQUALS, LESS_THAN und GREATER_THAN erwarten genau einen Wert")
	void singleValue() {
		for (final var comparator : new FilterComparator[] { FilterComparator.EQUALS, FilterComparator.NOT_EQUALS, FilterComparator.LESS_THAN,
				FilterComparator.GREATER_THAN }) {
			assertThat(FilterValueCountRules.findViolation(comparator, 1)).isEmpty();
			assertThat(FilterValueCountRules.findViolation(comparator, 0)).get().asString().contains(comparator.getKey(), "genau einen Wert", "0");
			assertThat(FilterValueCountRules.findViolation(comparator, 2)).get().asString().contains(comparator.getKey(), "2");
		}
	}

	@Test
	@DisplayName("findViolation | IN und NOT_IN erwarten mindestens einen Wert")
	void listValues() {
		for (final var comparator : new FilterComparator[] { FilterComparator.IN, FilterComparator.NOT_IN }) {
			assertThat(FilterValueCountRules.findViolation(comparator, 1)).isEmpty();
			assertThat(FilterValueCountRules.findViolation(comparator, 5)).isEmpty();
			assertThat(FilterValueCountRules.findViolation(comparator, 0)).get().asString().contains(comparator.getKey(), "mindestens einen Wert");
		}
	}

	@Test
	@DisplayName("findViolation | BETWEEN erwartet genau zwei Werte")
	void between() {
		assertThat(FilterValueCountRules.findViolation(FilterComparator.BETWEEN, 2)).isEmpty();
		assertThat(FilterValueCountRules.findViolation(FilterComparator.BETWEEN, 1)).get().asString().contains("between", "genau zwei Werte", "1");
		assertThat(FilterValueCountRules.findViolation(FilterComparator.BETWEEN, 3)).isPresent();
	}

	@Test
	@DisplayName("findViolation | IS_NULL und IS_NOT_NULL erwarten keine Werte")
	void noValues() {
		for (final var comparator : new FilterComparator[] { FilterComparator.IS_NULL, FilterComparator.IS_NOT_NULL }) {
			assertThat(FilterValueCountRules.findViolation(comparator, 0)).isEmpty();
			assertThat(FilterValueCountRules.findViolation(comparator, 1)).get().asString().contains(comparator.getKey(), "keine Werte");
		}
	}

	@Test
	@DisplayName("findViolation | wirft NullPointerException, wenn der Komparator null ist")
	void comparatorNull() {
		assertThatThrownBy(() -> FilterValueCountRules.findViolation(null, 1))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Komparator");
	}
}
