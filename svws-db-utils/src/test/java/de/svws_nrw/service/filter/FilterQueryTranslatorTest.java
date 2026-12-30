package de.svws_nrw.service.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.svws_nrw.asd.types.Geschlecht;
import de.svws_nrw.core.data.filter.FilterCondition;
import de.svws_nrw.core.data.filter.FilterGroup;
import de.svws_nrw.core.data.filter.FilterQueryRequest;
import de.svws_nrw.core.types.filter.FilterAttributeType;
import de.svws_nrw.core.types.filter.FilterComparator;
import de.svws_nrw.core.types.filter.FilterDomain;
import de.svws_nrw.core.types.filter.FilterLogicalOperator;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.repo.filter.FilterConditionNode;
import de.svws_nrw.repo.filter.FilterEntityDescriptor;
import de.svws_nrw.repo.filter.FilterGroupNode;
import de.svws_nrw.repo.filter.FilterQuery;
import jakarta.ws.rs.core.Response.Status;

@DisplayName("FilterQueryTranslator")
class FilterQueryTranslatorTest {

	private static final long ID_ABSCHNITT = 42L;

	private final FilterRegistry registry = FilterRegistry.defaults();

	private final FilterEntityDescriptor descriptor = registry.getEntityDescriptor(FilterDomain.SCHUELER).orElseThrow();

	private final FilterQueryTranslator cut = new FilterQueryTranslator(registry);

	private static FilterCondition condition(final String attribute, final String comparator, final String... values) {
		final var condition = new FilterCondition();
		condition.attribute = attribute;
		condition.comparator = comparator;
		condition.values = new ArrayList<>(List.of(values));
		return condition;
	}

	private static FilterGroup group(final String logicalOperator, final List<FilterCondition> conditions, final List<FilterGroup> groups) {
		final var group = new FilterGroup();
		group.logicalOperator = logicalOperator;
		group.conditions = new ArrayList<>(conditions);
		group.groups = new ArrayList<>(groups);
		return group;
	}

	private static FilterQueryRequest request(final long idAbschnitt, final FilterGroup filter) {
		final var request = new FilterQueryRequest();
		request.idSchuljahresabschnitt = idAbschnitt;
		request.filter = filter;
		return request;
	}

	private static FilterQueryRequest request(final FilterCondition... conditions) {
		return request(ID_ABSCHNITT, group("and", List.of(conditions), List.of()));
	}

	private FilterQuery translate(final FilterQueryRequest request) {
		return cut.translate(FilterDomain.SCHUELER, descriptor, request);
	}

	private static void assertBadRequest(final ThrowingCallable call, final String... fragments) {
		assertThatThrownBy(call)
				.isInstanceOfSatisfying(ApiOperationException.class, e -> {
					assertThat(e.getStatus()).isEqualTo(Status.BAD_REQUEST);
					assertThat(e.getBody()).asString().contains(fragments);
				});
	}

	@Nested
	@DisplayName("Konstruktor")
	class Constructor {

		@Test
		@DisplayName("wirft NullPointerException, wenn die FilterRegistry null ist")
		void registryNull() {
			assertThatThrownBy(() -> new FilterQueryTranslator(null))
					.isInstanceOf(NullPointerException.class)
					.hasMessageContaining("FilterRegistry");
		}
	}

	@Nested
	@DisplayName("translate: gültige Abfragen")
	class ValidQueries {

		@Test
		@DisplayName("übernimmt den Schuljahresabschnitt und mappt das Attribut auf das Entity-Property mit typisierten Werten")
		void mapsCoreTypeAttribute() {
			final var result = translate(request(condition("schueler.status", "in", "2", "3")));

			assertThat(result)
					.isEqualTo(new FilterQuery(ID_ABSCHNITT, new FilterGroupNode(FilterLogicalOperator.AND,
							List.of(new FilterConditionNode("idStatus", FilterComparator.IN, List.of(2, 3))), List.of())));
		}

		@Test
		@DisplayName("wandelt Enum-Werte über den Namen der Konstante um")
		void mapsEnumAttribute() {
			final var result = translate(request(condition("schueler.geschlecht", "equals", "w")));

			assertThat(result.root().conditions())
					.containsExactly(new FilterConditionNode("Geschlecht", FilterComparator.EQUALS, List.of(Geschlecht.W)));
		}

		@Test
		@DisplayName("wandelt Katalog-IDs in Long um und erlaubt Bedingungen ohne Werte")
		void mapsCatalogAttribute() {
			final var result = translate(request(
					condition("schueler.wohnort", "equals", "17"),
					condition("schueler.wohnort", "is_not_null")));

			assertThat(result.root().conditions())
					.containsExactly(
							new FilterConditionNode("Ort_ID", FilterComparator.EQUALS, List.of(17L)),
							new FilterConditionNode("Ort_ID", FilterComparator.IS_NOT_NULL, List.of()));
		}

		@Test
		@DisplayName("übersetzt Untergruppen rekursiv und ignoriert Groß- und Kleinschreibung bei Verknüpfung und Komparator")
		void translatesNestedGroups() {
			final var inner = group("OR", List.of(condition("schueler.status", "EQUALS", "2")), List.of());
			final var result = translate(request(ID_ABSCHNITT, group("and", List.of(), List.of(inner))));

			assertThat(result.root().groups()).singleElement()
					.returns(FilterLogicalOperator.OR, FilterGroupNode::logicalOperator)
					.satisfies(g -> assertThat(g.conditions()).hasSize(1));
		}

		@Test
		@DisplayName("erlaubt die maximale Verschachtelungstiefe von 2 Ebenen")
		void allowsMaximumDepth() {
			assertThat(translate(request(ID_ABSCHNITT, nestedGroups(1)))).isNotNull();
		}

		@Test
		@DisplayName("erlaubt eine leere Wurzelgruppe ohne Einschränkung")
		void allowsEmptyRoot() {
			final var result = translate(request(ID_ABSCHNITT, group("and", List.of(), List.of())));

			assertThat(result.root())
					.returns(List.of(), FilterGroupNode::conditions)
					.returns(List.of(), FilterGroupNode::groups);
		}

		@Test
		@DisplayName("erlaubt die maximale Anzahl von 50 Bedingungen")
		void allowsMaximumConditions() {
			assertThat(translate(request(ID_ABSCHNITT, groupWithConditions(50))).root().conditions()).hasSize(50);
		}
	}

	@Nested
	@DisplayName("translate: ungültige Anfragen")
	class InvalidRequests {

		@Test
		@DisplayName("lehnt eine fehlende Anfrage ab")
		void requestNull() {
			assertBadRequest(() -> translate(null), "Filterabfrage");
		}

		@Test
		@DisplayName("lehnt einen fehlenden oder ungültigen Schuljahresabschnitt ab")
		void invalidAbschnitt() {
			assertBadRequest(() -> translate(request(-1, group("and", List.of(), List.of()))), "Schuljahresabschnitt");
			assertBadRequest(() -> translate(request(0, group("and", List.of(), List.of()))), "Schuljahresabschnitt");
		}

		@Test
		@DisplayName("lehnt eine fehlende Wurzelgruppe ab")
		void filterNull() {
			assertBadRequest(() -> translate(request(ID_ABSCHNITT, null)), "filter", "fehlt");
		}

		@Test
		@DisplayName("lehnt eine unbekannte Verknüpfung ab und nennt Pfad, Wert und erlaubte Werte")
		void unknownLogicalOperator() {
			assertBadRequest(() -> translate(request(ID_ABSCHNITT, group("xor", List.of(), List.of()))), "filter:", "xor", "and", "or");
		}

		@Test
		@DisplayName("lehnt fehlende Listen für Bedingungen und Untergruppen ab")
		void listsNull() {
			final var withoutConditions = group("and", List.of(), List.of());
			withoutConditions.conditions = null;
			final var withoutGroups = group("and", List.of(), List.of());
			withoutGroups.groups = null;

			assertBadRequest(() -> translate(request(ID_ABSCHNITT, withoutConditions)), "filter:", "Bedingungen");
			assertBadRequest(() -> translate(request(ID_ABSCHNITT, withoutGroups)), "filter:", "Untergruppen");
		}

		@Test
		@DisplayName("lehnt ein unbekanntes Attribut ab und nennt den Pfad der Bedingung")
		void unknownAttribute() {
			assertBadRequest(() -> translate(request(condition("schueler.status", "is_null"), condition("schueler.gibtesnicht", "is_null"))),
					"filter.conditions[1]:", "schueler.gibtesnicht", "schueler");
		}

		@Test
		@DisplayName("lehnt einen unbekannten Komparator ab")
		void unknownComparator() {
			assertBadRequest(() -> translate(request(condition("schueler.status", "like", "2"))), "filter.conditions[0]:", "like");
		}

		@Test
		@DisplayName("lehnt einen für den Typ des Attributes nicht erlaubten Komparator ab und nennt die erlaubten")
		void comparatorNotAllowed() {
			assertBadRequest(() -> translate(request(condition("schueler.status", "less_than", "2"))),
					"filter.conditions[0]:", "less_than", "schueler.status", "equals", "is_not_null");
		}

		@Test
		@DisplayName("lehnt eine falsche Anzahl an Werten ab")
		void wrongValueCount() {
			assertBadRequest(() -> translate(request(condition("schueler.status", "equals", "1", "2"))),
					"filter.conditions[0]:", "equals", "genau einen Wert");
		}

		@Test
		@DisplayName("lehnt eine fehlende Werteliste und null-Werte ab")
		void valuesNull() {
			final var withoutValues = condition("schueler.status", "equals", "1");
			withoutValues.values = null;
			final var withNullValue = condition("schueler.status", "equals", "1");
			withNullValue.values = new ArrayList<>(Collections.singletonList(null));

			assertBadRequest(() -> translate(request(withoutValues)), "filter.conditions[0]:", "Werte");
			assertBadRequest(() -> translate(request(withNullValue)), "filter.conditions[0].values[0]:");
		}

		@Test
		@DisplayName("lehnt einen nicht umwandelbaren Wert ab und nennt den Pfad des Wertes")
		void invalidValue() {
			assertBadRequest(() -> translate(request(condition("schueler.status", "in", "2", "abc"))),
					"filter.conditions[0].values[1]:", "abc");
		}

		@Test
		@DisplayName("lehnt eine unbekannte Enum-Konstante ab und nennt die erlaubten Werte")
		void invalidEnumValue() {
			assertBadRequest(() -> translate(request(condition("schueler.geschlecht", "equals", "q"))),
					"filter.conditions[0].values[0]:", "q", "Geschlecht");
		}

		@Test
		@DisplayName("lehnt mehr als 1000 Werte je Bedingung ab")
		void tooManyValues() {
			final var values = IntStream.rangeClosed(1, 1001)
					.mapToObj(Integer::toString)
					.toArray(String[]::new);

			assertBadRequest(() -> translate(request(condition("schueler.status", "in", values))), "filter.conditions[0]:", "1000");
		}

		@Test
		@DisplayName("lehnt eine zu tiefe Verschachtelung ab und nennt den Pfad der Untergruppe")
		void tooDeep() {
			assertBadRequest(() -> translate(request(ID_ABSCHNITT, nestedGroups(2))), "Verschachtelungstiefe", "2", "filter.groups[0]");
		}

		@Test
		@DisplayName("lehnt eine leere Untergruppe ab und nennt den Pfad der Untergruppe")
		void emptySubgroup() {
			final var root = group("or", List.of(condition("schueler.status", "equals", "2")), List.of(group("and", List.of(), List.of())));

			assertBadRequest(() -> translate(request(ID_ABSCHNITT, root)), "filter.groups[0]:", "Untergruppe");
		}

		@Test
		@DisplayName("lehnt mehr als 50 Bedingungen ab")
		void tooManyConditions() {
			assertBadRequest(() -> translate(request(ID_ABSCHNITT, groupWithConditions(51))), "höchstens 50 Bedingungen");
		}

		@Test
		@DisplayName("zählt die Bedingungen über alle Untergruppen hinweg")
		void countsConditionsAcrossGroups() {
			final var inner = groupWithConditions(30);
			final var outer = groupWithConditions(21);
			outer.groups.add(inner);

			assertBadRequest(() -> translate(request(ID_ABSCHNITT, outer)), "höchstens 50 Bedingungen");
		}
	}

	@Nested
	@DisplayName("translate: Kommazahlen")
	class DecimalValues {

		private static final String ATTRIBUTE = "schueler.buchkonto";

		private final FilterQueryTranslator decimalCut = new FilterQueryTranslator(createDecimalRegistry());

		private static FilterRegistry createDecimalRegistry() {
			final var key = new FilterAttributeKey(ATTRIBUTE);
			final var categoryKey = new FilterCategoryKey("schueler.test");
			final FilterAttribute attribute = new EnumFilterAttribute(key, "Buchkonto", null, categoryKey,
					FilterSection.SCHUELER_ALLGEMEIN, AttributeTarget.of(DTOSchueler.class.getName(), "BuchKonto")) {
				@Override
				public FilterAttributeType getType() {
					return FilterAttributeType.DECIMAL;
				}
			};

			return new FilterRegistry(
					Map.of(FilterDomain.SCHUELER, List.of(new FilterCategory(categoryKey, "Test", 1, List.of(key)))),
					Map.of(categoryKey, List.of(attribute)),
					Map.of(FilterDomain.SCHUELER, FilterRegistry.defaults().getEntityDescriptor(FilterDomain.SCHUELER).orElseThrow()));
		}

		@Test
		@DisplayName("wandelt die Vergleichswerte in den Typ des Entity-Properties um und rundet sie auf die Genauigkeit der Datenbankspalte")
		void translate_decimalValues_convertsToDouble() {
			final var request = request(condition(ATTRIBUTE, "between", "2.3", "2.5"));

			final var result = decimalCut.translate(FilterDomain.SCHUELER, descriptor, request);

			assertThat(result)
					.isEqualTo(new FilterQuery(ID_ABSCHNITT, new FilterGroupNode(FilterLogicalOperator.AND,
							List.of(new FilterConditionNode("BuchKonto", FilterComparator.BETWEEN, List.of((double) 2.3f, 2.5))), List.of())));
		}

		@ParameterizedTest
		@ValueSource(strings = { "equals", "not_equals", "in", "not_in" })
		@DisplayName("lehnt Komparatoren ab, die auf Gleichheit prüfen")
		void translate_equalityComparator_throwsBadRequest(final String comparator) {
			final var request = request(condition(ATTRIBUTE, comparator, "2.5"));

			assertBadRequest(() -> decimalCut.translate(FilterDomain.SCHUELER, descriptor, request),
					"filter.conditions[0]", comparator, "nicht erlaubt");
		}

		@Test
		@DisplayName("lehnt einen ungültigen Wert mit Angabe der Position ab")
		void translate_invalidDecimal_throwsBadRequest() {
			final var request = request(condition(ATTRIBUTE, "less_than", "2,5"));

			assertBadRequest(() -> decimalCut.translate(FilterDomain.SCHUELER, descriptor, request),
					"filter.conditions[0].values[0]", "2,5");
		}
	}

	@Nested
	@DisplayName("translate: Konfigurationsfehler")
	class ConfigurationErrors {

		@Test
		@DisplayName("meldet INTERNAL_SERVER_ERROR, wenn das Entity-Property eines Attributes nicht existiert")
		void unknownEntityProperty() {
			final var key = new FilterAttributeKey("schueler.kaputt");
			final var categoryKey = new FilterCategoryKey("schueler.test");
			final FilterAttribute attribute = new EnumFilterAttribute(key, "Kaputt", "Kaputt", categoryKey,
					FilterSection.SCHUELER_ALLGEMEIN, AttributeTarget.of(DTOSchueler.class.getName(), "gibtEsNicht"));
			// Ohne Entity-Zuordnung, da die Registry das unbekannte Property sonst schon beim Aufbau ablehnt.
			final var brokenRegistry = new FilterRegistry(
					Map.of(FilterDomain.SCHUELER, List.of(new FilterCategory(categoryKey, "Test", 1, List.of(key)))),
					Map.of(categoryKey, List.of(attribute)));
			final var brokenCut = new FilterQueryTranslator(brokenRegistry);
			final var request = request(condition("schueler.kaputt", "equals", "x"));

			assertThatThrownBy(() -> brokenCut.translate(FilterDomain.SCHUELER, descriptor, request))
					.isInstanceOfSatisfying(ApiOperationException.class, e -> {
						assertThat(e.getStatus()).isEqualTo(Status.INTERNAL_SERVER_ERROR);
						assertThat(e.getBody()).asString().contains("gibtEsNicht");
					});
		}

		@Test
		@DisplayName("meldet INTERNAL_SERVER_ERROR, wenn der Typ des Entity-Properties nicht zum Typ des Attributes passt")
		void unsupportedEntityType() {
			final var key = new FilterAttributeKey("schueler.buchkonto");
			final var categoryKey = new FilterCategoryKey("schueler.test");
			final FilterAttribute attribute = new EnumFilterAttribute(key, "Buchkonto", "Buchkonto", categoryKey,
					FilterSection.SCHUELER_ALLGEMEIN, AttributeTarget.of(DTOSchueler.class.getName(), "BuchKonto"));
			// Ohne Entity-Zuordnung, da die Registry den Typ sonst schon beim Aufbau ablehnt.
			final var unsupportedRegistry = new FilterRegistry(
					Map.of(FilterDomain.SCHUELER, List.of(new FilterCategory(categoryKey, "Test", 1, List.of(key)))),
					Map.of(categoryKey, List.of(attribute)));
			final var unsupportedCut = new FilterQueryTranslator(unsupportedRegistry);
			final var request = request(condition("schueler.buchkonto", "equals", "1.5"));

			assertThatThrownBy(() -> unsupportedCut.translate(FilterDomain.SCHUELER, descriptor, request))
					.isInstanceOfSatisfying(ApiOperationException.class, e -> {
						assertThat(e.getStatus()).isEqualTo(Status.INTERNAL_SERVER_ERROR);
						assertThat(e.getBody()).asString().contains("schueler.buchkonto", "Double", "Attributtyp enum");
					});
		}
	}

	// Erzeugt eine Wurzelgruppe, die "levels" weitere Untergruppen ineinander verschachtelt; die innerste enthält eine Bedingung.
	private static FilterGroup nestedGroups(final int levels) {
		var current = group("and", List.of(condition("schueler.status", "equals", "2")), List.of());
		for (int i = 0; i < levels; i++) {
			current = group("and", List.of(), List.of(current));
		}

		return current;
	}

	private static FilterGroup groupWithConditions(final int count) {
		final var conditions = IntStream.range(0, count)
				.mapToObj(i -> condition("schueler.status", "equals", "2"))
				.toList();
		return group("and", conditions, List.of());
	}
}
