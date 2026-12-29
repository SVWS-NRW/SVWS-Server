package de.svws_nrw.service.filter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import de.svws_nrw.core.data.filter.FilterCondition;
import de.svws_nrw.core.data.filter.FilterGroup;
import de.svws_nrw.core.data.filter.FilterQueryRequest;
import de.svws_nrw.core.types.filter.FilterComparator;
import de.svws_nrw.core.types.filter.FilterDomain;
import de.svws_nrw.core.types.filter.FilterLogicalOperator;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.filter.FilterConditionNode;
import de.svws_nrw.repo.filter.FilterEntityDescriptor;
import de.svws_nrw.repo.filter.FilterGroupNode;
import de.svws_nrw.repo.filter.FilterQuery;
import jakarta.ws.rs.core.Response.Status;

/**
 * Validiert eine Filterabfrage aus der API und übersetzt sie in das interne Filtermodell des Repositories.
 *
 * <p>Jeder Fehler wird als {@link ApiOperationException} mit dem Status BAD_REQUEST gemeldet. Die Meldung beginnt mit der Position der
 * fehlerhaften Stelle im JSON der Anfrage, z. B. {@code filter.groups[0].conditions[1].values[2]}.</p>
 */
final class FilterQueryTranslator {

	/* Die Tiefe der Wurzelgruppe. Die Tiefen werden beginnend ab 1 (1=oberste Ebene) angegeben. */
	private static final int ROOT_DEPTH = 1;

	/* Die erlaubte Verschachtelungstiefe der Filterabfrage. Die Wurzelgruppe zählt mit, erlaubt ist also eine Ebene von Untergruppen. */
	private static final int MAX_DEPTH = 2;

	/* Die maximale Anzahl an Bedingungen in der gesamten Filterabfrage, summiert über alle Gruppen und Untergruppen. Begrenzt den Aufwand der erzeugten Abfrage. */
	private static final int MAX_CONDITIONS = 50;

	/* Die maximale Anzahl an Vergleichswerten einer einzelnen Bedingung, z. B. bei einem IN-Vergleich. */
	private static final int MAX_VALUES_PER_CONDITION = 1000;

	/* Der Name der Wurzel in der Fehlerposition, mit dem Fehlermeldungen beginnen (z. B. "filter.groups[0]"). Er entspricht dem Feld "filter" der Anfrage. */
	private static final String LOCATION_ROOT = "filter";

	private final FilterRegistry filterRegistry;

	/**
	 * Erzeugt einen neuen Übersetzer.
	 *
	 * @param filterRegistry die Registry mit den Filterattributen
	 *
	 * @throws NullPointerException wenn die Registry {@code null} ist
	 */
	FilterQueryTranslator(final FilterRegistry filterRegistry) {
		this.filterRegistry = Objects.requireNonNull(filterRegistry, "Die FilterRegistry darf nicht null sein.");
	}

	/**
	 * Validiert die Anfrage und übersetzt sie in das interne Filtermodell. Die Vergleichswerte werden dabei in den Typ des Entity-Feldes umgewandelt.
	 * Eine ungültige Anfrage wird mit dem Status BAD_REQUEST gemeldet, eine fehlerhafte Konfiguration mit INTERNAL_SERVER_ERROR.
	 *
	 * @param domain die Filterdomäne
	 * @param descriptor die Entity, auf der die Abfrage ausgeführt wird
	 * @param request die Anfrage
	 *
	 * @return das interne Filtermodell
	 */
	FilterQuery translate(final FilterDomain domain, final FilterEntityDescriptor descriptor, final FilterQueryRequest request) {
		requireValidRequest(request);
		final var context = new TranslationContext(domain, descriptor);

		return new FilterQuery(request.idSchuljahresabschnitt, context.translateGroup(LOCATION_ROOT, ROOT_DEPTH, request.filter));
	}

	private static void requireValidRequest(final FilterQueryRequest request) {
		if (request == null) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Die Filterabfrage fehlt.");
		}
		if (request.idSchuljahresabschnitt <= 0) {
			throw new ApiOperationException(Status.BAD_REQUEST, "Der Schuljahresabschnitt fehlt oder ist ungültig.");
		}
	}

	private static ApiOperationException createBadRequest(final String location, final String message, final Object... args) {
		return new ApiOperationException(Status.BAD_REQUEST, "%s: %s".formatted(location, message.formatted(args)));
	}

	private static String joinKeys(final List<FilterComparator> comparators) {
		return comparators.stream()
				.map(FilterComparator::getKey)
				.collect(Collectors.joining(", "));
	}

	/** Der Zustand einer einzelnen Übersetzung, in dem die Anzahl der Bedingungen mitgezählt wird. */
	private final class TranslationContext {

		/* Die Filterdomäne, für die die Attribute der Anfrage aufgelöst werden. */
		private final FilterDomain domain;

		/* Die Entity, auf der die Abfrage ausgeführt wird. Aus ihr wird der Typ des Zielfeldes bestimmt, in den die Werte umgewandelt werden. */
		private final FilterEntityDescriptor descriptor;

		/* Die Anzahl der bisher übersetzten Bedingungen. Sie wird für das Limit MAX_CONDITIONS über alle Gruppen hinweg mitgezählt. */
		private int conditionCount;

		private TranslationContext(final FilterDomain domain, final FilterEntityDescriptor descriptor) {
			this.domain = domain;
			this.descriptor = descriptor;
		}

		/*
		 * Übersetzt eine Gruppe rekursiv: Zuerst werden die Bedingungen der Gruppe übersetzt, danach ruft sich die Methode für jede
		 * Untergruppe mit depth + 1 und der um "groups[i]" erweiterten Fehlerposition selbst auf. MAX_DEPTH begrenzt die Tiefe der
		 * Rekursion, conditionCount zählt die Bedingungen über alle Ebenen hinweg.
		 *
		 * location ist die Position der Gruppe im JSON der Anfrage (z. B. "filter.groups[0]") und nicht ein Pfad der Criteria API.
		 */
		private FilterGroupNode translateGroup(final String location, final int depth, final FilterGroup group) {
			requireGroup(location, depth, group);
			final var logicalOperator = parseLogicalOperator(location, group.logicalOperator);
			final var conditions = IntStream.range(0, group.conditions.size())
					.mapToObj(i -> translateCondition("%s.conditions[%d]".formatted(location, i), group.conditions.get(i)))
					.toList();
			final var groups = IntStream.range(0, group.groups.size())
					.mapToObj(i -> translateGroup("%s.groups[%d]".formatted(location, i), depth + 1, group.groups.get(i)))
					.toList();

			return new FilterGroupNode(logicalOperator, conditions, groups);
		}

		private void requireGroup(final String location, final int depth, final FilterGroup group) {
			if (group == null) {
				throw createBadRequest(location, "Die Gruppe fehlt.");
			}
			if (depth > MAX_DEPTH) {
				throw createBadRequest(location, "Die maximale Verschachtelungstiefe von %d wurde überschritten.", MAX_DEPTH);
			}
			if (group.conditions == null) {
				throw createBadRequest(location, "Die Bedingungen der Gruppe fehlen.");
			}
			if (group.groups == null) {
				throw createBadRequest(location, "Die Untergruppen der Gruppe fehlen.");
			}
			if (isEmptySubgroup(depth, group)) {
				throw createBadRequest(location, "Die Untergruppe enthält weder Bedingungen noch Untergruppen.");
			}
		}

		/* Eine leere Wurzelgruppe ist erlaubt und bedeutet keine Einschränkung. Eine leere Untergruppe hätte je nach Verknüpfung eine andere Wirkung und wird abgelehnt. */
		private boolean isEmptySubgroup(final int depth, final FilterGroup group) {
			return (depth > ROOT_DEPTH) && group.conditions.isEmpty() && group.groups.isEmpty();
		}

		private FilterLogicalOperator parseLogicalOperator(final String location, final String key) {
			final var logicalOperator = FilterLogicalOperator.getByKey(key);
			if (logicalOperator == null) {
				final var allowed = Arrays.stream(FilterLogicalOperator.values())
						.map(FilterLogicalOperator::getKey)
						.collect(Collectors.joining(", "));
				throw createBadRequest(location, "Die Verknüpfung '%s' ist unbekannt. Erlaubt sind: %s.", key, allowed);
			}

			return logicalOperator;
		}

		private FilterConditionNode translateCondition(final String location, final FilterCondition condition) {
			requireCondition(location, condition);
			final var attribute = findAttribute(location, condition.attribute);
			final var comparator = parseComparator(location, condition.comparator, attribute);
			requireValues(location, condition.values, comparator);
			final var entityType = resolveEntityType(attribute);
			final var values = IntStream.range(0, condition.values.size())
					.mapToObj(i -> convertValue("%s.values[%d]".formatted(location, i), entityType, condition.values.get(i)))
					.toList();

			return new FilterConditionNode(attribute.getTarget().entityProperty(), comparator, values);
		}

		private void requireCondition(final String location, final FilterCondition condition) {
			if (condition == null) {
				throw createBadRequest(location, "Die Bedingung fehlt.");
			}
			conditionCount++;
			if (conditionCount > MAX_CONDITIONS) {
				throw createBadRequest(location, "Es sind höchstens %d Bedingungen erlaubt.", MAX_CONDITIONS);
			}
		}

		private FilterAttribute findAttribute(final String location, final String key) {
			return filterRegistry.getAttributeByKey(domain, key)
					.orElseThrow(() -> createBadRequest(location, "Das Filterattribut '%s' ist für die Domäne %s unbekannt.", key, domain.getKey()));
		}

		private FilterComparator parseComparator(final String location, final String key, final FilterAttribute attribute) {
			final var comparator = FilterComparator.getByKey(key);
			if (comparator == null) {
				throw createBadRequest(location, "Der Komparator '%s' ist unbekannt.", key);
			}
			if (!attribute.getComparators().contains(comparator)) {
				throw createBadRequest(location, "Der Komparator %s ist für das Attribut %s nicht erlaubt. Erlaubt sind: %s.", comparator.getKey(),
						attribute.getKey().value(), joinKeys(attribute.getComparators()));
			}

			return comparator;
		}

		private void requireValues(final String location, final List<String> values, final FilterComparator comparator) {
			if (values == null) {
				throw createBadRequest(location, "Die Werte der Bedingung fehlen.");
			}
			if (values.size() > MAX_VALUES_PER_CONDITION) {
				throw createBadRequest(location, "Es sind höchstens %d Werte je Bedingung erlaubt.", MAX_VALUES_PER_CONDITION);
			}
			IntStream.range(0, values.size())
					.filter(i -> values.get(i) == null)
					.findFirst()
					.ifPresent(i -> {
						throw createBadRequest("%s.values[%d]".formatted(location, i), "Der Wert fehlt.");
					});
			FilterValueCountRules.findViolation(comparator, values.size())
					.ifPresent(message -> {
						throw createBadRequest(location, "%s", message);
					});
		}

		private Class<?> resolveEntityType(final FilterAttribute attribute) {
			final var type = findEntityType(attribute);
			if (!FilterValueConverter.isSupported(attribute.getType(), type)) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, "Das Filterattribut %s verweist auf ein Property der Entity %s mit dem Typ %s, der für den Attributtyp %s nicht unterstützt wird."
						.formatted(attribute.getKey().value(), descriptor.entityClass().getSimpleName(), type.getSimpleName(), attribute.getType().getKey()));
			}

			return type;
		}

		private Class<?> findEntityType(final FilterAttribute attribute) {
			final var property = attribute.getTarget().entityProperty();
			try {
				return descriptor.entityClass().getField(property).getType();
			} catch (final NoSuchFieldException e) {
				throw new ApiOperationException(Status.INTERNAL_SERVER_ERROR, e, "Das Filterattribut %s verweist auf das unbekannte Property '%s' der Entity %s."
						.formatted(attribute.getKey().value(), property, descriptor.entityClass().getSimpleName()));
			}
		}

		private Object convertValue(final String location, final Class<?> entityType, final String value) {
			try {
				return FilterValueConverter.convert(entityType, value);
			} catch (final IllegalArgumentException e) {
				throw createBadRequest(location, "%s", e.getMessage());
			}
		}
	}
}
