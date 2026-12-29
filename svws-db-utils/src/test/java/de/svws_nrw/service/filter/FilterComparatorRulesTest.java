package de.svws_nrw.service.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.types.filter.FilterAttributeType;
import de.svws_nrw.core.types.filter.FilterComparator;

@DisplayName("FilterComparatorRules")
class FilterComparatorRulesTest {

	private static final FilterComparator[] AUSWAHL_KOMPARATOREN = {
			FilterComparator.EQUALS, FilterComparator.NOT_EQUALS, FilterComparator.IN, FilterComparator.NOT_IN,
			FilterComparator.IS_NULL, FilterComparator.IS_NOT_NULL
	};

	@Test
	@DisplayName("getAllowedComparators | wirft NullPointerException, wenn der Typ null ist")
	void typeNull() {
		assertThatThrownBy(() -> FilterComparatorRules.getAllowedComparators(null))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Typ");
	}

	@Test
	@DisplayName("getAllowedComparators | jeder Typ erlaubt mindestens die NULL-Prüfungen")
	void everyTypeSupportsNullChecks() {
		assertThat(Arrays.stream(FilterAttributeType.values()))
				.allSatisfy(type -> assertThat(FilterComparatorRules.getAllowedComparators(type))
						.contains(FilterComparator.IS_NULL, FilterComparator.IS_NOT_NULL));
	}

	@Test
	@DisplayName("getAllowedComparators | String, Enum, CoreType und Katalog erlauben die Auswahl-Komparatoren")
	void auswahlTypes() {
		final var result = Stream.of(FilterAttributeType.STRING, FilterAttributeType.ENUM, FilterAttributeType.CORETYPE, FilterAttributeType.CATALOG)
				.map(FilterComparatorRules::getAllowedComparators)
				.toList();

		assertThat(result)
				.hasSize(4)
				.allSatisfy(comparators -> assertThat(comparators).containsExactly(AUSWAHL_KOMPARATOREN));
	}

	@Test
	@DisplayName("getAllowedComparators | Zahl erlaubt zusätzlich Vergleiche und BETWEEN")
	void numberType() {
		assertThat(FilterComparatorRules.getAllowedComparators(FilterAttributeType.NUMBER))
				.containsExactly(FilterComparator.EQUALS, FilterComparator.NOT_EQUALS, FilterComparator.IN, FilterComparator.NOT_IN,
						FilterComparator.LESS_THAN, FilterComparator.GREATER_THAN, FilterComparator.BETWEEN,
						FilterComparator.IS_NULL, FilterComparator.IS_NOT_NULL);
	}

	@Test
	@DisplayName("getAllowedComparators | Kommazahl erlaubt Vergleiche und BETWEEN, aber keine Prüfung auf Gleichheit")
	void getAllowedComparators_decimalType_excludesEqualityComparators() {
		assertThat(FilterComparatorRules.getAllowedComparators(FilterAttributeType.DECIMAL))
				.containsExactly(FilterComparator.LESS_THAN, FilterComparator.GREATER_THAN, FilterComparator.BETWEEN,
						FilterComparator.IS_NULL, FilterComparator.IS_NOT_NULL);
	}

	@Test
	@DisplayName("getAllowedComparators | Datum erlaubt Vergleiche und BETWEEN, aber keine Listen")
	void dateType() {
		assertThat(FilterComparatorRules.getAllowedComparators(FilterAttributeType.DATE))
				.containsExactly(FilterComparator.EQUALS, FilterComparator.NOT_EQUALS,
						FilterComparator.LESS_THAN, FilterComparator.GREATER_THAN, FilterComparator.BETWEEN,
						FilterComparator.IS_NULL, FilterComparator.IS_NOT_NULL);
	}

	@Test
	@DisplayName("getAllowedComparators | Wahrheitswert erlaubt nur Gleichheit und die NULL-Prüfungen")
	void booleanType() {
		assertThat(FilterComparatorRules.getAllowedComparators(FilterAttributeType.BOOLEAN))
				.containsExactly(FilterComparator.EQUALS, FilterComparator.IS_NULL, FilterComparator.IS_NOT_NULL);
	}

	@Test
	@DisplayName("getAllowedComparators | die Liste ist unveränderlich")
	void listIsImmutable() {
		final var result = FilterComparatorRules.getAllowedComparators(FilterAttributeType.ENUM);

		assertThatThrownBy(() -> result.add(FilterComparator.BETWEEN))
				.isInstanceOf(UnsupportedOperationException.class);
	}
}
