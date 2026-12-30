package de.svws_nrw.service.filter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import de.svws_nrw.core.types.filter.FilterDomain;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.repo.filter.FilterEntityDescriptor;
import de.svws_nrw.repo.filter.FilterSchuljahresabschnittRelation;

/**
 * Die Registry hält die konfigurierten Filterkategorien je {@link FilterDomain} sowie die Filterattribute je Kategorie.
 * Sie ist nach dem Aufbau unveränderlich.
 */
final class FilterRegistry {

	private static final String PROPERTY_ID = "ID";

	private static final String PROPERTY_SCHULJAHRESABSCHNITT_ID = "Schuljahresabschnitts_ID";

	private static final String PROPERTY_SCHUELER_ID = "Schueler_ID";

	private static final String PROPERTY_HAT_LOESCHVERMERK = "hatLoeschvermerk";

	private static final FilterRegistry DEFAULT = createDefault();

	private final Map<FilterDomain, List<FilterCategory>> categoriesByDomain;
	private final Map<FilterCategoryKey, List<FilterAttribute>> attributesByCategory;
	private final Map<FilterDomain, FilterEntityDescriptor> entitiesByDomain;

	/**
	 * Erzeugt eine neue Registry ohne Entity-Zuordnungen und legt unveränderliche Kopien der übergebenen Konfiguration an.
	 *
	 * @param categoriesByDomain Konfiguration für die Filterkategorien
	 * @param attributesByCategory Konfiguration für die Filterattribute
	 *
	 * @throws NullPointerException wenn eine Map, ein Schlüssel oder ein Wert {@code null} ist
	 */
	FilterRegistry(final Map<FilterDomain, ? extends Collection<FilterCategory>> categoriesByDomain,
			final Map<FilterCategoryKey, ? extends Collection<FilterAttribute>> attributesByCategory) {
		this(categoriesByDomain, attributesByCategory, Map.of());
	}

	/**
	 * Erzeugt eine neue Registry und legt unveränderliche Kopien der übergebenen Konfiguration an.
	 *
	 * @param categoriesByDomain Konfiguration für die Filterkategorien
	 * @param attributesByCategory Konfiguration für die Filterattribute
	 * @param entitiesByDomain Konfiguration der Entity, auf der die Filterabfragen einer Domäne ausgeführt werden
	 *
	 * @throws NullPointerException wenn eine Map, ein Schlüssel oder ein Wert {@code null} ist
	 * @throws IllegalStateException wenn ein Filterattribut einer Domäne mit Entity-Zuordnung auf ein nicht vorhandenes Entity-Property
	 *                               oder auf ein Property verweist, dessen Typ für den Typ des Filterattributes nicht unterstützt wird
	 */
	FilterRegistry(final Map<FilterDomain, ? extends Collection<FilterCategory>> categoriesByDomain,
			final Map<FilterCategoryKey, ? extends Collection<FilterAttribute>> attributesByCategory,
			final Map<FilterDomain, FilterEntityDescriptor> entitiesByDomain) {
		Objects.requireNonNull(categoriesByDomain, "Die Filterkategorien je Domäne dürfen nicht null sein.");
		Objects.requireNonNull(attributesByCategory, "Die Filterattribute je Kategorie dürfen nicht null sein.");
		Objects.requireNonNull(entitiesByDomain, "Die Entity-Zuordnungen je Domäne dürfen nicht null sein.");

		final EnumMap<FilterDomain, List<FilterCategory>> categoriesByDomainCopy = new EnumMap<>(FilterDomain.class);
		final Map<FilterCategoryKey, List<FilterAttribute>> attributesByCategoryCopy = new HashMap<>();

		categoriesByDomain.forEach((domain, categories) -> {
			Objects.requireNonNull(domain, "Die Filterdomäne darf nicht null sein.");
			Objects.requireNonNull(categories, "Die Filterkategorien der Domäne " + domain + " dürfen nicht null sein.");
			categoriesByDomainCopy.put(domain, List.copyOf(categories));
		});

		attributesByCategory.forEach((key, attributes) -> {
			Objects.requireNonNull(key, "Der Schlüssel der Filterkategorie darf nicht null sein.");
			Objects.requireNonNull(attributes, "Die Filterattribute der Kategorie " + key + " dürfen nicht null sein.");
			attributesByCategoryCopy.put(key, List.copyOf(attributes));
		});

		final EnumMap<FilterDomain, FilterEntityDescriptor> entitiesByDomainCopy = new EnumMap<>(FilterDomain.class);
		entitiesByDomain.forEach((domain, descriptor) -> {
			Objects.requireNonNull(domain, "Die Filterdomäne darf nicht null sein.");
			Objects.requireNonNull(descriptor, "Der Entity-Descriptor der Domäne " + domain + " darf nicht null sein.");
			entitiesByDomainCopy.put(domain, descriptor);
		});

		this.categoriesByDomain = Collections.unmodifiableMap(categoriesByDomainCopy);
		this.attributesByCategory = Collections.unmodifiableMap(attributesByCategoryCopy);
		this.entitiesByDomain = Collections.unmodifiableMap(entitiesByDomainCopy);

		this.entitiesByDomain.forEach(this::requireSupportedAttributeTypes);
	}

	private void requireSupportedAttributeTypes(final FilterDomain domain, final FilterEntityDescriptor descriptor) {
		getAttributesByDomain(domain).forEach(attribute -> requireSupportedAttributeType(attribute, descriptor));
	}

	private static void requireSupportedAttributeType(final FilterAttribute attribute, final FilterEntityDescriptor descriptor) {
		final var entityClass = descriptor.entityClass();
		final var property = attribute.getTarget().entityProperty();
		final var type = resolvePropertyType(attribute, entityClass, property);
		if (!FilterValueConverter.isSupported(attribute.getType(), type)) {
			throw new IllegalStateException("Das Filterattribut %s verweist auf das Property '%s' der Entity %s mit dem Typ %s, der für den Attributtyp %s nicht unterstützt wird."
					.formatted(attribute.getKey().value(), property, entityClass.getSimpleName(), type.getSimpleName(), attribute.getType().getKey()));
		}
	}

	private static Class<?> resolvePropertyType(final FilterAttribute attribute, final Class<?> entityClass, final String property) {
		try {
			return entityClass.getField(property).getType();
		} catch (final NoSuchFieldException e) {
			throw new IllegalStateException("Das Filterattribut %s verweist auf das unbekannte Property '%s' der Entity %s."
					.formatted(attribute.getKey().value(), property, entityClass.getSimpleName()), e);
		}
	}

	/**
	 * Erzeugt eine FilterRegistry mit der Default Konfiguration für Filterkategorien und Filterattribute.
	 *
	 * @return Default FilterRegistry
	 */
	static FilterRegistry defaults() {
		return DEFAULT;
	}

	/**
	 * Liefert alle Filterkategorien zu einer {@link FilterDomain} zurück.
	 *
	 * @param domain {@link FilterDomain}
	 *
	 * @return Liste mit Filterkategorien
	 */
	List<FilterCategory> getCategoriesByDomain(final FilterDomain domain) {
		if (domain == null) {
			return List.of();
		}

		return categoriesByDomain.getOrDefault(domain, List.of());
	}

	/**
	 * Liefert alle Filterattribute zu einer {@link FilterDomain} zurück. Die Attribute sind nach der Reihenfolge der Filterkategorien der
	 * Domäne und innerhalb einer Kategorie nach ihrer Registrierung sortiert.
	 *
	 * @param domain {@link FilterDomain}
	 *
	 * @return Liste mit Filterattributen
	 */
	List<FilterAttribute> getAttributesByDomain(final FilterDomain domain) {
		return getCategoriesByDomain(domain).stream()
				.flatMap(category -> attributesByCategory.getOrDefault(category.key(), Collections.emptyList()).stream())
				.toList();
	}

	/**
	 * Liefert das Filterattribut einer {@link FilterDomain} mit dem übergebenen Schlüssel zurück.
	 *
	 * @param domain {@link FilterDomain}
	 * @param key der Schlüssel des Filterattributes, z. B. {@code schueler.status}
	 *
	 * @return das Filterattribut oder {@link Optional#empty()}, wenn es in der Domäne kein Attribut mit diesem Schlüssel gibt
	 */
	Optional<FilterAttribute> getAttributeByKey(final FilterDomain domain, final String key) {
		if (key == null) {
			return Optional.empty();
		}

		return getAttributesByDomain(domain).stream()
				.filter(attribute -> attribute.getKey().value().equals(key))
				.findFirst();
	}

	/**
	 * Liefert den Descriptor der Entity zurück, auf der die Filterabfragen einer {@link FilterDomain} ausgeführt werden.
	 *
	 * @param domain {@link FilterDomain}
	 *
	 * @return der Descriptor oder {@link Optional#empty()}, wenn die Domäne {@code null} ist oder keine Entity konfiguriert ist
	 */
	Optional<FilterEntityDescriptor> getEntityDescriptor(final FilterDomain domain) {
		if (domain == null) {
			return Optional.empty();
		}

		return Optional.ofNullable(entitiesByDomain.get(domain));
	}

	private static FilterRegistry createDefault() {
		final Builder builder = new Builder();

		builder.entity(FilterDomain.SCHUELER, new FilterEntityDescriptor(
				DTOSchueler.class,
				PROPERTY_ID,
				new FilterSchuljahresabschnittRelation(DTOSchuelerLernabschnittsdaten.class, PROPERTY_SCHUELER_ID, PROPERTY_SCHULJAHRESABSCHNITT_ID),
				PROPERTY_HAT_LOESCHVERMERK
		));
		builder.domain(
				FilterDomain.SCHUELER,
				createCategoryIndividualdaten(builder)
		);

		return builder.build();
	}

	private static FilterCategory createCategoryIndividualdaten(final Builder builder) {
		return builder.category(
				FilterCategoryKeys.SCHUELER_INDIVIDUALDATEN,
				"Individualdaten",
				1,
				new EnumFilterAttribute(
						FilterAttributeKeys.SCHUELER_GESCHLECHT,
						"Geschlecht",
						"Geschlecht",
						FilterCategoryKeys.SCHUELER_INDIVIDUALDATEN,
						FilterSection.SCHUELER_ALLGEMEIN,
						AttributeTarget.of(DTOSchueler.class.getName(), "Geschlecht")
				),
				new CoreTypeFilterAttribute(
						FilterAttributeKeys.SCHUELER_STATUS,
						"Status",
						"SchuelerStatus",
						FilterCategoryKeys.SCHUELER_INDIVIDUALDATEN,
						FilterSection.SCHUELER_STATUSDATEN,
						AttributeTarget.of(DTOSchueler.class.getName(), "idStatus")
				),
				new CatalogFilterAttribute(
						FilterAttributeKeys.SCHUELER_WOHNORT,
						"Ort",
						FilterCatalog.ORTE,
						FilterCategoryKeys.SCHUELER_INDIVIDUALDATEN,
						FilterSection.SCHUELER_WOHNORT_UND_KONTAKTDATEN,
						AttributeTarget.of(DTOSchueler.class.getName(), "Ort_ID")
				)
		);
	}

	private static final class Builder {

		private final Map<FilterDomain, List<FilterCategory>> categoriesByDomain = new EnumMap<>(FilterDomain.class);
		private final Map<FilterCategoryKey, List<FilterAttribute>> attributesByCategory = new HashMap<>();
		private final Map<FilterDomain, FilterEntityDescriptor> entitiesByDomain = new EnumMap<>(FilterDomain.class);

		void entity(final FilterDomain domain, final FilterEntityDescriptor descriptor) {
			entitiesByDomain.put(domain, descriptor);
		}

		FilterCategory category(final FilterCategoryKey key, final String name, final int order, final FilterAttribute... attributes) {
			final List<FilterAttributeKey> attributesKeys = new ArrayList<>();

			for (final FilterAttribute attribute : attributes) {
				attributesByCategory.computeIfAbsent(key, ignored -> new ArrayList<>())
						.add(attribute);
				attributesKeys.add(attribute.getKey());
			}

			return new FilterCategory(key, name, order, attributesKeys);
		}

		void domain(final FilterDomain domain, final FilterCategory... categories) {
			categoriesByDomain.computeIfAbsent(domain, ignored -> new ArrayList<>())
					.addAll(List.of(categories));
		}

		FilterRegistry build() {
			return new FilterRegistry(categoriesByDomain, attributesByCategory, entitiesByDomain);
		}
	}
}
