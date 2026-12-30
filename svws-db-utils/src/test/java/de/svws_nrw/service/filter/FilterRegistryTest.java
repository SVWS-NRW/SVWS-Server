package de.svws_nrw.service.filter;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.svws_nrw.core.types.filter.FilterAttributeType;
import de.svws_nrw.core.types.filter.FilterDomain;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;
import de.svws_nrw.repo.filter.FilterEntityDescriptor;
import de.svws_nrw.repo.filter.FilterSchuljahresabschnittRelation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

@DisplayName("FilterRegistry")
class FilterRegistryTest {

	private static final FilterCategoryKey KEY_CATEGORY = new FilterCategoryKey("schueler.test");
	private static final FilterAttributeKey KEY_ATTRIBUTE = new FilterAttributeKey("schueler.testattribut");
	private static final FilterSchuljahresabschnittRelation RELATION_LERNABSCHNITTE =
			new FilterSchuljahresabschnittRelation(DTOSchuelerLernabschnittsdaten.class, "Schueler_ID", "Schuljahresabschnitts_ID");

	private static FilterCategory category(final FilterCategoryKey key) {
		return new FilterCategory(key, "Test", 1, List.of(KEY_ATTRIBUTE));
	}

	private static FilterAttribute attribute() {
		return new EnumFilterAttribute(KEY_ATTRIBUTE, "Testattribut", "TestEnum", KEY_CATEGORY, FilterSection.SCHUELER_ALLGEMEIN,
				AttributeTarget.of("Entity", "property"));
	}

	@Nested
	@DisplayName("Konstruktor")
	class Constructor {

		@Test
		@DisplayName("wirft NullPointerException, wenn die Kategorien-Map null ist")
		void categoriesNull() {
			final Map<FilterCategoryKey, List<FilterAttribute>> attributes = Map.of();

			assertThatThrownBy(() -> new FilterRegistry(null, attributes))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Filterkategorien je Domäne");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Attribute-Map null ist")
		void attributesNull() {
			final Map<FilterDomain, List<FilterCategory>> categories = Map.of();

			assertThatThrownBy(() -> new FilterRegistry(categories, null))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Filterattribute je Kategorie");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Kategorienliste einer Domäne null ist")
		void categoryListNull() {
			final Map<FilterDomain, List<FilterCategory>> categories = new EnumMap<>(FilterDomain.class);
			categories.put(FilterDomain.SCHUELER, null);

			assertThatThrownBy(() -> new FilterRegistry(categories, Map.of()))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining(FilterDomain.SCHUELER.toString());
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn der Kategorie-Schlüssel null ist")
		void attributeKeyNull() {
			final Map<FilterCategoryKey, List<FilterAttribute>> attributes = new HashMap<>();
			attributes.put(null, List.of());

			assertThatThrownBy(() -> new FilterRegistry(Map.of(), attributes))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Schlüssel der Filterkategorie");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Attributliste einer Kategorie null ist")
		void attributeListNull() {
			final Map<FilterCategoryKey, List<FilterAttribute>> attributes = new HashMap<>();
			attributes.put(KEY_CATEGORY, null);

			assertThatThrownBy(() -> new FilterRegistry(Map.of(), attributes))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining(KEY_CATEGORY.toString());
		}

		@Test
		@DisplayName("legt defensive Kopien an: spätere Änderungen an der übergebenen Konfiguration wirken sich nicht aus")
		void copiesConfiguration() {
			final List<FilterCategory> categoryList = new ArrayList<>(List.of(category(KEY_CATEGORY)));
			final Map<FilterDomain, List<FilterCategory>> categories = new EnumMap<>(FilterDomain.class);
			categories.put(FilterDomain.SCHUELER, categoryList);
			final FilterRegistry cut = new FilterRegistry(categories, Map.of(KEY_CATEGORY, List.of(attribute())));

			categoryList.clear();
			categories.clear();

			assertThat(cut.getCategoriesByDomain(FilterDomain.SCHUELER)).hasSize(1);
		}
	}

	@Nested
	@DisplayName("getCategoriesByDomain")
	class GetCategoriesByDomain {

		@Test
		@DisplayName("liefert die konfigurierten Kategorien der Domäne")
		void returnsConfiguredCategories() {
			final FilterCategory category = category(KEY_CATEGORY);
			final FilterRegistry cut = new FilterRegistry(Map.of(FilterDomain.SCHUELER, List.of(category)), Map.of());

			assertThat(cut.getCategoriesByDomain(FilterDomain.SCHUELER)).containsExactly(category);
		}

		@Test
		@DisplayName("liefert eine leere Liste, wenn für die Domäne nichts konfiguriert ist")
		void unknownDomainReturnsEmptyList() {
			final FilterRegistry cut = new FilterRegistry(Map.of(), Map.of());

			assertThat(cut.getCategoriesByDomain(FilterDomain.SCHUELER)).isEmpty();
		}

		@Test
		@DisplayName("liefert eine leere Liste, wenn die Domäne null ist")
		void nullDomainReturnsEmptyList() {
			final FilterRegistry cut = new FilterRegistry(Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))), Map.of());

			assertThat(cut.getCategoriesByDomain(null)).isEmpty();
		}

		@Test
		@DisplayName("liefert eine unveränderliche Liste")
		void returnedListIsImmutable() {
			final FilterRegistry cut = new FilterRegistry(Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))), Map.of());
			final List<FilterCategory> result = cut.getCategoriesByDomain(FilterDomain.SCHUELER);
			final FilterCategory other = category(new FilterCategoryKey("schueler.andere"));

			assertThatThrownBy(() -> result.add(other)).isInstanceOf(UnsupportedOperationException.class);
		}
	}

	@Nested
	@DisplayName("getAttributesByDomain")
	class GetAttributesByDomain {

		@Test
		@DisplayName("liefert die Attribute aller Kategorien der Domäne in der Reihenfolge der Kategorien")
		void returnsAttributesOfAllCategoriesInOrder() {
			final var keyCategoryOther = new FilterCategoryKey("schueler.andere");
			final var keyAttributeOther = new FilterAttributeKey("schueler.anderesattribut");
			final var attributeFirst = attribute();
			final var attributeOther = new EnumFilterAttribute(keyAttributeOther, "Anderes", "AndererEnum", keyCategoryOther,
					FilterSection.SCHUELER_ALLGEMEIN, AttributeTarget.of("Entity", "other"));
			final var cut = new FilterRegistry(
					Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY), new FilterCategory(keyCategoryOther, "Andere", 2, List.of(keyAttributeOther)))),
					Map.of(KEY_CATEGORY, List.of(attributeFirst), keyCategoryOther, List.of(attributeOther)));

			assertThat(cut.getAttributesByDomain(FilterDomain.SCHUELER)).containsExactly(attributeFirst, attributeOther);
		}

		@Test
		@DisplayName("liefert eine leere Liste, wenn für die Kategorie keine Attribute registriert sind")
		void categoryWithoutAttributes() {
			final var cut = new FilterRegistry(Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))), Map.of());

			assertThat(cut.getAttributesByDomain(FilterDomain.SCHUELER)).isEmpty();
		}

		@Test
		@DisplayName("liefert eine leere Liste, wenn für die Domäne nichts konfiguriert ist")
		void unknownDomainReturnsEmptyList() {
			final var cut = new FilterRegistry(Map.of(), Map.of(KEY_CATEGORY, List.of(attribute())));

			assertThat(cut.getAttributesByDomain(FilterDomain.SCHUELER)).isEmpty();
		}

		@Test
		@DisplayName("liefert eine leere Liste, wenn die Domäne null ist")
		void nullDomainReturnsEmptyList() {
			final var cut = new FilterRegistry(Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))), Map.of(KEY_CATEGORY, List.of(attribute())));

			assertThat(cut.getAttributesByDomain(null)).isEmpty();
		}

		@Test
		@DisplayName("liefert eine unveränderliche Liste")
		void returnedListIsImmutable() {
			final var cut = new FilterRegistry(Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))), Map.of(KEY_CATEGORY, List.of(attribute())));
			final var result = cut.getAttributesByDomain(FilterDomain.SCHUELER);
			final var other = attribute();

			assertThatThrownBy(() -> result.add(other)).isInstanceOf(UnsupportedOperationException.class);
		}
	}

	@Nested
	@DisplayName("defaults")
	class Defaults {

		@Test
		@DisplayName("enthält für SCHUELER die Attribute Geschlecht (Enum), Status (CoreType) und Wohnort (Katalog) in dieser Reihenfolge")
		void containsSchuelerAttributes() {
			final var result = FilterRegistry.defaults().getAttributesByDomain(FilterDomain.SCHUELER);

			assertThat(result)
					.extracting(FilterAttribute::getKey, FilterAttribute::getType, FilterAttribute::getSource, FilterAttribute::getKeyCategory)
					.containsExactly(
							tuple(FilterAttributeKeys.SCHUELER_GESCHLECHT, FilterAttributeType.ENUM, "Geschlecht", FilterCategoryKeys.SCHUELER_INDIVIDUALDATEN),
							tuple(FilterAttributeKeys.SCHUELER_STATUS, FilterAttributeType.CORETYPE, "SchuelerStatus", FilterCategoryKeys.SCHUELER_INDIVIDUALDATEN),
							tuple(FilterAttributeKeys.SCHUELER_WOHNORT, FilterAttributeType.CATALOG, "Orte", FilterCategoryKeys.SCHUELER_INDIVIDUALDATEN));
		}

		@Test
		@DisplayName("verweist beim Katalog-Attribut Wohnort auf den Katalog der Orte")
		void wohnortUsesCatalogOrte() {
			final var result = FilterRegistry.defaults().getAttributesByDomain(FilterDomain.SCHUELER);

			final var catalogAttributes = result.stream()
					.filter(CatalogFilterAttribute.class::isInstance)
					.map(CatalogFilterAttribute.class::cast)
					.toList();

			assertThat(catalogAttributes)
					.extracting(FilterAttribute::getKey, CatalogFilterAttribute::getCatalog)
					.containsExactly(tuple(FilterAttributeKeys.SCHUELER_WOHNORT, FilterCatalog.ORTE));
		}

		@Test
		@DisplayName("liefert immer dieselbe Instanz")
		void isSingleton() {
			final FilterRegistry first = FilterRegistry.defaults();
			assertThat(first).isSameAs(FilterRegistry.defaults());
		}

		@Test
		@DisplayName("enthält für SCHUELER die Kategorie Individualdaten mit Geschlecht, Status und Wohnort")
		void containsSchuelerIndividualdaten() {
			final List<FilterCategory> result = FilterRegistry.defaults().getCategoriesByDomain(FilterDomain.SCHUELER);

			assertThat(result).singleElement()
					.returns(FilterCategoryKeys.SCHUELER_INDIVIDUALDATEN, FilterCategory::key)
					.returns("Individualdaten", FilterCategory::label)
					.returns(1, FilterCategory::order)
					.returns(List.of(FilterAttributeKeys.SCHUELER_GESCHLECHT, FilterAttributeKeys.SCHUELER_STATUS, FilterAttributeKeys.SCHUELER_WOHNORT),
							FilterCategory::attributes);
		}
	}

	@Nested
	@DisplayName("getAttributeByKey")
	class GetAttributeByKey {

		@Test
		@DisplayName("liefert das Attribut der Domäne mit dem übergebenen Schlüssel")
		void returnsAttribute() {
			final var attribute = attribute();
			final var cut = new FilterRegistry(Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))), Map.of(KEY_CATEGORY, List.of(attribute)));

			assertThat(cut.getAttributeByKey(FilterDomain.SCHUELER, "schueler.testattribut")).containsSame(attribute);
		}

		@Test
		@DisplayName("liefert Optional.empty bei unbekanntem Schlüssel")
		void unknownKey() {
			final var cut = new FilterRegistry(Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))), Map.of(KEY_CATEGORY, List.of(attribute())));

			assertThat(cut.getAttributeByKey(FilterDomain.SCHUELER, "schueler.gibtesnicht")).isEmpty();
		}

		@Test
		@DisplayName("liefert Optional.empty, wenn die Domäne nicht konfiguriert ist")
		void unknownDomain() {
			final var cut = new FilterRegistry(Map.of(), Map.of(KEY_CATEGORY, List.of(attribute())));

			assertThat(cut.getAttributeByKey(FilterDomain.SCHUELER, "schueler.testattribut")).isEmpty();
		}

		@Test
		@DisplayName("liefert Optional.empty, wenn Domäne oder Schlüssel null sind")
		void nullArguments() {
			final var cut = new FilterRegistry(Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))), Map.of(KEY_CATEGORY, List.of(attribute())));

			assertThat(cut.getAttributeByKey(null, "schueler.testattribut")).isEmpty();
			assertThat(cut.getAttributeByKey(FilterDomain.SCHUELER, null)).isEmpty();
		}
	}

	@Nested
	@DisplayName("Konstruktor: Prüfung der Entity-Properties")
	class EntityPropertyValidation {

		private final FilterEntityDescriptor descriptor = new FilterEntityDescriptor(DTOSchueler.class, "ID", RELATION_LERNABSCHNITTE);

		private FilterRegistry createRegistry(final String property) {
			final var attribute = new EnumFilterAttribute(KEY_ATTRIBUTE, "Testattribut", "TestEnum", KEY_CATEGORY,
					FilterSection.SCHUELER_ALLGEMEIN, AttributeTarget.of(DTOSchueler.class.getName(), property));

			return new FilterRegistry(
					Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))),
					Map.of(KEY_CATEGORY, List.of(attribute)),
					Map.of(FilterDomain.SCHUELER, descriptor));
		}

		@Test
		@DisplayName("akzeptiert Attribute, deren Property einen unterstützten Typ hat")
		void acceptsSupportedType() {
			assertThat(createRegistry("Geschlecht").getAttributesByDomain(FilterDomain.SCHUELER)).hasSize(1);
		}

		@Test
		@DisplayName("wirft IllegalStateException, wenn der Typ des Properties nicht unterstützt wird")
		void rejectsUnsupportedType() {
			assertThatThrownBy(() -> createRegistry("BuchKonto"))
					.isInstanceOf(IllegalStateException.class)
					.hasMessageContaining("schueler.testattribut")
					.hasMessageContaining("BuchKonto")
					.hasMessageContaining("Double");
		}

		@Test
		@DisplayName("wirft IllegalStateException, wenn der Typ des Properties nicht zum Typ des Attributes passt")
		void constructor_propertyTypeNotMatchingAttributeType_throwsException() {
			assertThatThrownBy(() -> createRegistry("idStatus"))
					.isInstanceOf(IllegalStateException.class)
					.hasMessageContaining("idStatus")
					.hasMessageContaining("int")
					.hasMessageContaining("Attributtyp enum");
		}

		@Test
		@DisplayName("wirft IllegalStateException, wenn das Property nicht existiert")
		void rejectsUnknownProperty() {
			assertThatThrownBy(() -> createRegistry("gibtEsNicht"))
					.isInstanceOf(IllegalStateException.class)
					.hasMessageContaining("schueler.testattribut")
					.hasMessageContaining("gibtEsNicht");
		}

		@Test
		@DisplayName("prüft Attribute nicht, solange keine Entity-Zuordnung konfiguriert ist")
		void skipsValidationWithoutEntity() {
			final var cut = new FilterRegistry(
					Map.of(FilterDomain.SCHUELER, List.of(category(KEY_CATEGORY))),
					Map.of(KEY_CATEGORY, List.of(attribute())));

			assertThat(cut.getAttributesByDomain(FilterDomain.SCHUELER)).hasSize(1);
		}
	}

	@Nested
	@DisplayName("getEntityDescriptor")
	class GetEntityDescriptor {

		private final FilterEntityDescriptor descriptor = new FilterEntityDescriptor(String.class, "id", RELATION_LERNABSCHNITTE);

		@Test
		@DisplayName("liefert den konfigurierten Descriptor der Domäne")
		void returnsConfiguredDescriptor() {
			final var cut = new FilterRegistry(Map.of(), Map.of(), Map.of(FilterDomain.SCHUELER, descriptor));

			assertThat(cut.getEntityDescriptor(FilterDomain.SCHUELER)).contains(descriptor);
		}

		@Test
		@DisplayName("liefert Optional.empty, wenn für die Domäne kein Descriptor konfiguriert ist")
		void unknownDomainReturnsEmpty() {
			final var cut = new FilterRegistry(Map.of(), Map.of(), Map.of());

			assertThat(cut.getEntityDescriptor(FilterDomain.SCHUELER)).isEmpty();
		}

		@Test
		@DisplayName("liefert Optional.empty, wenn die Domäne null ist")
		void nullDomainReturnsEmpty() {
			final var cut = new FilterRegistry(Map.of(), Map.of(), Map.of(FilterDomain.SCHUELER, descriptor));

			assertThat(cut.getEntityDescriptor(null)).isEmpty();
		}

		@Test
		@DisplayName("der Konstruktor ohne Entity-Zuordnungen konfiguriert keine Descriptoren")
		void twoArgumentConstructorHasNoDescriptors() {
			final var cut = new FilterRegistry(Map.of(), Map.of());

			assertThat(cut.getEntityDescriptor(FilterDomain.SCHUELER)).isEmpty();
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn die Map der Entity-Zuordnungen null ist")
		void entitiesNull() {
			assertThatThrownBy(() -> new FilterRegistry(Map.of(), Map.of(), null))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("Entity-Zuordnungen");
		}

		@Test
		@DisplayName("wirft NullPointerException, wenn der Descriptor einer Domäne null ist")
		void descriptorNull() {
			final Map<FilterDomain, FilterEntityDescriptor> entities = new EnumMap<>(FilterDomain.class);
			entities.put(FilterDomain.SCHUELER, null);

			assertThatThrownBy(() -> new FilterRegistry(Map.of(), Map.of(), entities))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining(FilterDomain.SCHUELER.toString());
		}

		@Test
		@DisplayName("legt defensive Kopien an: spätere Änderungen an der übergebenen Map wirken sich nicht aus")
		void copiesEntities() {
			final Map<FilterDomain, FilterEntityDescriptor> entities = new EnumMap<>(FilterDomain.class);
			entities.put(FilterDomain.SCHUELER, descriptor);
			final var cut = new FilterRegistry(Map.of(), Map.of(), entities);

			entities.clear();

			assertThat(cut.getEntityDescriptor(FilterDomain.SCHUELER)).contains(descriptor);
		}
	}

	@Nested
	@DisplayName("defaults: Entity-Zuordnung")
	class DefaultEntityMapping {

		@Test
		@DisplayName("ordnet SCHUELER der Entity DTOSchueler mit ID, Abschnittszuordnung über die Lernabschnitte und Löschvermerk zu")
		void schuelerDescriptor() {
			assertThat(FilterRegistry.defaults().getEntityDescriptor(FilterDomain.SCHUELER))
					.contains(new FilterEntityDescriptor(DTOSchueler.class, "ID", RELATION_LERNABSCHNITTE, "hatLoeschvermerk"));
		}

		@Test
		@DisplayName("alle Attribute verweisen auf die Entity der Domäne und auf ein existierendes Feld")
		void attributeTargetsExistInEntity() {
			final var registry = FilterRegistry.defaults();
			final var entityClass = registry.getEntityDescriptor(FilterDomain.SCHUELER).orElseThrow().entityClass();
			final var fieldNames = Arrays.stream(entityClass.getFields())
					.map(Field::getName)
					.toList();

			assertThat(registry.getAttributesByDomain(FilterDomain.SCHUELER))
					.isNotEmpty()
					.allSatisfy(attribute -> assertThat(attribute.getTarget())
							.returns(entityClass.getName(), AttributeTarget::entityName)
							.satisfies(target -> assertThat(fieldNames).contains(target.entityProperty())));
		}

		@Test
		@DisplayName("die ID-Property existiert in der Entity und ist vom Typ long")
		void idFieldExistsInEntity() throws NoSuchFieldException {
			final var descriptor = FilterRegistry.defaults().getEntityDescriptor(FilterDomain.SCHUELER).orElseThrow();

			assertThat(descriptor.entityClass().getField(descriptor.idProperty()).getType()).isEqualTo(long.class);
		}

		@Test
		@DisplayName("die Properties der Abschnittszuordnung existieren in deren Entity und sind vom Typ long")
		void relationFieldsExistInEntity() throws NoSuchFieldException {
			final var relation = FilterRegistry.defaults().getEntityDescriptor(FilterDomain.SCHUELER).orElseThrow().schuljahresabschnittRelation();
			final var relationClass = relation.entityClass();

			assertThat(relationClass.getField(relation.referenceProperty()).getType()).isEqualTo(long.class);
			assertThat(relationClass.getField(relation.schuljahresabschnittProperty()).getType()).isEqualTo(long.class);
		}

		@Test
		@DisplayName("die Löschvermerk-Property existiert in der Entity und ist vom Typ Boolean")
		void loeschvermerkFieldExistsInEntity() throws NoSuchFieldException {
			final var descriptor = FilterRegistry.defaults().getEntityDescriptor(FilterDomain.SCHUELER).orElseThrow();

			assertThat(descriptor.entityClass().getField(descriptor.loeschvermerkProperty()).getType()).isEqualTo(Boolean.class);
		}
	}
}
