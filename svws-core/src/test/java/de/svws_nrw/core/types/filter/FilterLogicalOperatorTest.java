package de.svws_nrw.core.types.filter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests für {@link FilterLogicalOperator}.
 */
@DisplayName("FilterLogicalOperator")
class FilterLogicalOperatorTest {

	@Test
	@DisplayName("getKey | liefert die kleingeschriebenen Schlüssel")
	void getKey() {
		assertThat(Arrays.stream(FilterLogicalOperator.values())
				.map(FilterLogicalOperator::getKey)
				.toList())
				.containsExactly("and", "or");
	}

	@Test
	@DisplayName("getByKey | Hin- und Rückabbildung für alle Werte")
	void getByKeyRoundTrip() {
		assertThat(Arrays.stream(FilterLogicalOperator.values()))
				.allSatisfy(operator -> assertThat(FilterLogicalOperator.getByKey(operator.getKey())).isSameAs(operator));
	}

	@Test
	@DisplayName("getByKey | ignoriert die Groß- und Kleinschreibung")
	void getByKeyIgnoresCase() {
		assertThat(FilterLogicalOperator.getByKey("OR")).isSameAs(FilterLogicalOperator.OR);
	}

	@Test
	@DisplayName("getByKey | liefert null bei unbekanntem Schlüssel und bei null")
	void getByKeyUnknown() {
		assertThat(FilterLogicalOperator.getByKey("xor")).isNull();
		assertThat(FilterLogicalOperator.getByKey(null)).isNull();
	}
}
