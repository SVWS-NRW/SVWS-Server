package de.svws_nrw.core.types.filter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests für {@link FilterComparator}.
 */
@DisplayName("FilterComparator")
class FilterComparatorTest {

	@Test
	@DisplayName("getKey | liefert die kleingeschriebenen Schlüssel in der Reihenfolge der Deklaration")
	void getKey() {
		assertThat(Arrays.stream(FilterComparator.values())
				.map(FilterComparator::getKey)
				.toList())
				.containsExactly("equals", "not_equals", "in", "not_in", "less_than", "greater_than", "between", "is_null", "is_not_null");
	}

	@Test
	@DisplayName("getKey | die Schlüssel sind eindeutig")
	void getKeyIsUnique() {
		assertThat(Arrays.stream(FilterComparator.values())
				.map(FilterComparator::getKey)
				.distinct()
				.count())
				.isEqualTo(FilterComparator.values().length);
	}

	@Test
	@DisplayName("getByKey | Hin- und Rückabbildung für alle Werte")
	void getByKeyRoundTrip() {
		assertThat(Arrays.stream(FilterComparator.values()))
				.allSatisfy(comparator -> assertThat(FilterComparator.getByKey(comparator.getKey())).isSameAs(comparator));
	}

	@Test
	@DisplayName("getByKey | ignoriert die Groß- und Kleinschreibung")
	void getByKeyIgnoresCase() {
		assertThat(FilterComparator.getByKey("NOT_IN")).isSameAs(FilterComparator.NOT_IN);
	}

	@Test
	@DisplayName("getByKey | liefert null bei unbekanntem Schlüssel und bei null")
	void getByKeyUnknown() {
		assertThat(FilterComparator.getByKey("unbekannt")).isNull();
		assertThat(FilterComparator.getByKey("")).isNull();
		assertThat(FilterComparator.getByKey(null)).isNull();
	}
}
