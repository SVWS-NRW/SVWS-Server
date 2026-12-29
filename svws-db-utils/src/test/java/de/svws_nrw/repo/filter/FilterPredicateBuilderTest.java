package de.svws_nrw.repo.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.types.filter.FilterComparator;
import de.svws_nrw.core.types.filter.FilterLogicalOperator;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

/**
 * Prüft die Übersetzung des Filtermodells in Predicates anhand gemockter Criteria-Objekte. Die Tests prüfen die Aufrufe auf dem
 * {@link CriteriaBuilder}, nicht die Semantik des erzeugten SQL.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FilterPredicateBuilder")
class FilterPredicateBuilderTest {

	@Mock
	private CriteriaBuilder cb;

	@Mock
	private Root<Object> root;

	@Mock
	private Path<Object> path;

	@Mock
	private Path<Object> otherPath;

	@Mock
	private Path<Integer> numberPath;

	@Mock
	private Path<Double> decimalPath;

	@Mock
	private Path<Float> floatPath;

	@Mock
	private Predicate first;

	@Mock
	private Predicate second;

	@Mock
	private Predicate third;

	@Mock
	private Predicate combined;

	private FilterPredicateBuilder cut;

	@BeforeEach
	void setUp() {
		cut = new FilterPredicateBuilder(cb, root);
	}

	private static FilterConditionNode condition(final String property, final FilterComparator comparator, final Object... values) {
		return new FilterConditionNode(property, comparator, List.of(values));
	}

	private static FilterGroupNode group(final FilterLogicalOperator logicalOperator, final List<FilterConditionNode> conditions, final List<FilterGroupNode> groups) {
		return new FilterGroupNode(logicalOperator, conditions, groups);
	}

	@Nested
	@DisplayName("Konstruktor")
	class Constructor {

		@Test
		@DisplayName("wirft NullPointerException, wenn der CriteriaBuilder null ist")
		void builderNull() {
			assertThatThrownBy(() -> new FilterPredicateBuilder(null, root))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("CriteriaBuilder");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Wurzel null ist")
		void rootNull() {
			assertThatThrownBy(() -> new FilterPredicateBuilder(cb, null))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Wurzel");
		}
	}

	@Nested
	@DisplayName("buildCondition")
	class BuildCondition {

		@Test
		@DisplayName("EQUALS | vergleicht auf Gleichheit mit dem Wert")
		void equalsComparesValue() {
			when(root.get("idStatus")).thenReturn(path);
			when(cb.equal(path, 2)).thenReturn(first);

			final var result = cut.buildCondition(condition("idStatus", FilterComparator.EQUALS, 2));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("EQUALS | übergibt auch Werte mit SQL-Sonderzeichen unverändert als Wert an den CriteriaBuilder")
		void equalsPassesSpecialCharactersAsValue() {
			final var value = "x'; DROP TABLE Schueler; --";
			when(root.get("Nachname")).thenReturn(path);
			when(cb.equal(path, value)).thenReturn(first);

			final var result = cut.buildCondition(condition("Nachname", FilterComparator.EQUALS, value));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("NOT_EQUALS | schließt Datensätze ohne Wert ein")
		void notEqualsIncludesNull() {
			when(root.get("idStatus")).thenReturn(path);
			when(cb.notEqual(path, 2)).thenReturn(first);
			when(cb.isNull(path)).thenReturn(second);
			when(cb.or(first, second)).thenReturn(combined);

			final var result = cut.buildCondition(condition("idStatus", FilterComparator.NOT_EQUALS, 2));

			assertThat(result).isSameAs(combined);
		}

		@Test
		@DisplayName("IN | prüft die Zugehörigkeit zur Liste der Werte")
		void inChecksAllValues() {
			when(root.get("idStatus")).thenReturn(path);
			when(path.in(List.of(2, 3))).thenReturn(first);

			final var result = cut.buildCondition(condition("idStatus", FilterComparator.IN, 2, 3));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("NOT_IN | negiert die Zugehörigkeit und schließt Datensätze ohne Wert ein")
		void notInIncludesNull() {
			when(root.get("Ort_ID")).thenReturn(path);
			when(path.in(List.of(5L))).thenReturn(first);
			when(cb.not(first)).thenReturn(second);
			when(cb.isNull(path)).thenReturn(third);
			when(cb.or(second, third)).thenReturn(combined);

			final var result = cut.buildCondition(condition("Ort_ID", FilterComparator.NOT_IN, 5L));

			assertThat(result).isSameAs(combined);
		}

		@Test
		@DisplayName("LESS_THAN | vergleicht mit dem Wert")
		void lessThan() {
			when(root.<Integer>get("anzahl")).thenReturn(numberPath);
			when(cb.lessThan(numberPath, 5)).thenReturn(first);

			final var result = cut.buildCondition(condition("anzahl", FilterComparator.LESS_THAN, 5));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("GREATER_THAN | vergleicht mit dem Wert")
		void greaterThan() {
			when(root.<Integer>get("anzahl")).thenReturn(numberPath);
			when(cb.greaterThan(numberPath, 5)).thenReturn(first);

			final var result = cut.buildCondition(condition("anzahl", FilterComparator.GREATER_THAN, 5));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("BETWEEN | prüft beide Grenzen")
		void between() {
			when(root.<Integer>get("anzahl")).thenReturn(numberPath);
			when(cb.between(numberPath, 1, 9)).thenReturn(first);

			final var result = cut.buildCondition(condition("anzahl", FilterComparator.BETWEEN, 1, 9));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("LESS_THAN | vergleicht mit einer Kommazahl")
		void buildCondition_lessThanDecimal_comparesValue() {
			when(root.<Double>get("betrag")).thenReturn(decimalPath);
			when(cb.lessThan(decimalPath, 2.5)).thenReturn(first);

			final var result = cut.buildCondition(condition("betrag", FilterComparator.LESS_THAN, 2.5));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("GREATER_THAN | vergleicht mit einer Kommazahl")
		void buildCondition_greaterThanDecimal_comparesValue() {
			when(root.<Double>get("betrag")).thenReturn(decimalPath);
			when(cb.greaterThan(decimalPath, 2.5)).thenReturn(first);

			final var result = cut.buildCondition(condition("betrag", FilterComparator.GREATER_THAN, 2.5));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("BETWEEN | prüft bei Float-Feldern beide Grenzen als Float")
		void buildCondition_betweenFloat_comparesBothBounds() {
			when(root.<Float>get("stunden")).thenReturn(floatPath);
			when(cb.between(floatPath, 0.1f, 2.5f)).thenReturn(first);

			final var result = cut.buildCondition(condition("stunden", FilterComparator.BETWEEN, 0.1f, 2.5f));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("IS_NULL | prüft auf fehlenden Wert")
		void isNull() {
			when(root.get("Ort_ID")).thenReturn(path);
			when(cb.isNull(path)).thenReturn(first);

			final var result = cut.buildCondition(condition("Ort_ID", FilterComparator.IS_NULL));

			assertThat(result).isSameAs(first);
		}

		@Test
		@DisplayName("IS_NOT_NULL | prüft auf vorhandenen Wert")
		void isNotNull() {
			when(root.get("Ort_ID")).thenReturn(path);
			when(cb.isNotNull(path)).thenReturn(first);

			final var result = cut.buildCondition(condition("Ort_ID", FilterComparator.IS_NOT_NULL));

			assertThat(result).isSameAs(first);
		}
	}

	@Nested
	@DisplayName("build")
	class Build {

		@Test
		@DisplayName("verknüpft die Bedingungen einer AND-Gruppe mit and")
		void andGroup() {
			when(root.get("a")).thenReturn(path);
			when(root.get("b")).thenReturn(otherPath);
			when(cb.isNull(path)).thenReturn(first);
			when(cb.isNotNull(otherPath)).thenReturn(second);
			when(cb.and(new Predicate[] { first, second })).thenReturn(combined);
			final var group = group(FilterLogicalOperator.AND,
					List.of(condition("a", FilterComparator.IS_NULL), condition("b", FilterComparator.IS_NOT_NULL)), List.of());

			assertThat(cut.build(group)).isSameAs(combined);
		}

		@Test
		@DisplayName("verknüpft die Bedingungen einer OR-Gruppe mit or")
		void orGroup() {
			when(root.get("a")).thenReturn(path);
			when(root.get("b")).thenReturn(otherPath);
			when(cb.isNull(path)).thenReturn(first);
			when(cb.isNotNull(otherPath)).thenReturn(second);
			when(cb.or(new Predicate[] { first, second })).thenReturn(combined);
			final var group = group(FilterLogicalOperator.OR,
					List.of(condition("a", FilterComparator.IS_NULL), condition("b", FilterComparator.IS_NOT_NULL)), List.of());

			assertThat(cut.build(group)).isSameAs(combined);
		}

		@Test
		@DisplayName("übersetzt Untergruppen rekursiv und hängt sie hinter die Bedingungen der Gruppe")
		void nestedGroups() {
			when(root.get("a")).thenReturn(path);
			when(root.get("b")).thenReturn(otherPath);
			when(cb.isNull(path)).thenReturn(first);
			when(cb.isNotNull(otherPath)).thenReturn(second);
			when(cb.or(new Predicate[] { second })).thenReturn(combined);
			when(cb.and(new Predicate[] { first, combined })).thenReturn(third);
			final var inner = group(FilterLogicalOperator.OR, List.of(condition("b", FilterComparator.IS_NOT_NULL)), List.of());
			final var group = group(FilterLogicalOperator.AND, List.of(condition("a", FilterComparator.IS_NULL)), List.of(inner));

			assertThat(cut.build(group)).isSameAs(third);
		}

		@Test
		@DisplayName("überspringt leere Untergruppen")
		void skipsEmptyGroups() {
			when(root.get("a")).thenReturn(path);
			when(cb.isNull(path)).thenReturn(first);
			when(cb.and(new Predicate[] { first })).thenReturn(combined);
			final var empty = group(FilterLogicalOperator.OR, List.of(), List.of());
			final var group = group(FilterLogicalOperator.AND, List.of(condition("a", FilterComparator.IS_NULL)), List.of(empty));

			assertThat(cut.build(group)).isSameAs(combined);
		}

		@Test
		@DisplayName("liefert für eine leere Gruppe eine immer wahre Bedingung")
		void emptyGroupIsConjunction() {
			when(cb.conjunction()).thenReturn(first);

			assertThat(cut.build(group(FilterLogicalOperator.OR, List.of(), List.of()))).isSameAs(first);
		}
	}
}
