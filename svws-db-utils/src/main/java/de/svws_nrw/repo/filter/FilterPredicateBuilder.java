package de.svws_nrw.repo.filter;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import de.svws_nrw.core.types.filter.FilterLogicalOperator;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

/**
 * Übersetzt das interne Filtermodell mit der Criteria API in {@link Predicate}s für eine Abfrage auf der übergebenen Wurzel.
 *
 * <p>{@code NOT_EQUALS} und {@code NOT_IN} schließen Datensätze ein, bei denen das Feld keinen Wert hat. Leere Untergruppen
 * werden übersprungen, eine leere Gruppe ergibt eine immer wahre Bedingung.</p>
 */
public final class FilterPredicateBuilder {

	private final CriteriaBuilder cb;
	private final Root<?> root;

	/**
	 * Erzeugt einen neuen Builder für die übergebene Wurzel der Abfrage.
	 *
	 * @param cb der {@link CriteriaBuilder} zum Erzeugen der Predicates
	 * @param root die Wurzel der Abfrage, auf deren Properties sich die Bedingungen beziehen
	 *
	 * @throws NullPointerException wenn einer der Parameter {@code null} ist
	 */
	public FilterPredicateBuilder(final CriteriaBuilder cb, final Root<?> root) {
		this.cb = Objects.requireNonNull(cb, "Der CriteriaBuilder darf nicht null sein.");
		this.root = Objects.requireNonNull(root, "Die Wurzel darf nicht null sein.");
	}

	/**
	 * Übersetzt eine Gruppe samt ihrer Bedingungen und Untergruppen in ein {@link Predicate}.
	 *
	 * <p>Untergruppen werden rekursiv über diese Methode übersetzt und gleichrangig mit den Bedingungen der Gruppe per AND bzw. OR
	 * verknüpft. Die Tiefe der Rekursion begrenzt der {@code FilterQueryTranslator} im Service.</p>
	 *
	 * <p>Das Überspringen leerer Untergruppen und die immer wahre Bedingung für eine leere Gruppe greifen bei validierten Anfragen
	 * nicht: Leere Untergruppen lehnt der Translator ab, eine leere Wurzelgruppe übergibt {@link FilterQueryRepositoryImpl} gar nicht
	 * erst. Beides ist eine bewusste Absicherung für andere Aufrufer und kein toter Code.</p>
	 *
	 * @param group die Gruppe
	 *
	 * @return das Predicate der Gruppe
	 */
	public Predicate build(final FilterGroupNode group) {
		final var predicates = Stream.concat(
				group.conditions().stream()
						.map(this::buildCondition),
				group.groups().stream()
						.filter(subgroup -> !subgroup.isEmpty())
						.map(this::build))
				.toArray(Predicate[]::new);
		if (predicates.length == 0) {
			return cb.conjunction();
		}

		return (group.logicalOperator() == FilterLogicalOperator.AND) ? cb.and(predicates) : cb.or(predicates);
	}

	/**
	 * Übersetzt eine einzelne Bedingung in ein {@link Predicate}. Die Vergleichswerte müssen bereits in den Java-Typ des Properties
	 * umgewandelt und ihre Anzahl zum Komparator passend geprüft sein.
	 *
	 * @param condition die Bedingung
	 *
	 * @return das Predicate der Bedingung
	 */
	Predicate buildCondition(final FilterConditionNode condition) {
		final Path<Object> path = root.get(condition.entityProperty());
		final var values = condition.values();

		return switch (condition.comparator()) {
			case EQUALS -> cb.equal(path, values.getFirst());
			case NOT_EQUALS -> cb.or(cb.notEqual(path, values.getFirst()), cb.isNull(path));
			case IN -> path.in(values);
			case NOT_IN -> cb.or(cb.not(path.in(values)), cb.isNull(path));
			case LESS_THAN -> lessThan(path, values.getFirst());
			case GREATER_THAN -> greaterThan(path, values.getFirst());
			case BETWEEN -> between(path, values);
			case IS_NULL -> cb.isNull(path);
			case IS_NOT_NULL -> cb.isNotNull(path);
		};
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private Predicate lessThan(final Path<?> path, final Object value) {
		return cb.lessThan((Expression) path, (Comparable) value);
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private Predicate greaterThan(final Path<?> path, final Object value) {
		return cb.greaterThan((Expression) path, (Comparable) value);
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private Predicate between(final Path<?> path, final List<Object> bounds) {
		return cb.between((Expression) path, (Comparable) bounds.get(0), (Comparable) bounds.get(1));
	}
}
