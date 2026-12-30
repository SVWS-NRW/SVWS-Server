package de.svws_nrw.mapper.filter;

import java.util.List;

import de.svws_nrw.core.types.filter.FilterAttributeType;
import de.svws_nrw.service.filter.AttributeTarget;
import de.svws_nrw.service.filter.CatalogFilterAttribute;
import de.svws_nrw.service.filter.CoreTypeFilterAttribute;
import de.svws_nrw.service.filter.EnumFilterAttribute;
import de.svws_nrw.service.filter.FilterCatalog;
import de.svws_nrw.service.filter.FilterAttribute;
import de.svws_nrw.service.filter.FilterAttributeKey;
import de.svws_nrw.service.filter.FilterCategoryKey;
import de.svws_nrw.service.filter.FilterSection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FilterAttributeMapperTest {

	private static final FilterAttributeKey KEY = new FilterAttributeKey("schueler.testattribut");
	private static final FilterCategoryKey KEY_CATEGORY = new FilterCategoryKey("schueler.individualdaten");
	private static final FilterSection SECTION = FilterSection.SCHUELER_STATUSDATEN;
	private static final AttributeTarget TARGET = AttributeTarget.of("Entity", "property");

	private final FilterAttributeMapper mapper = FilterAttributeMapper.INSTANCE;

	@Test
	@DisplayName("toApi: Enum-Attribut übernimmt Schlüssel, Anzeigename, Kategorie, Abschnitt sowie Typ und Quelle")
	void toApi_mapsEnumAttribute() {
		final FilterAttribute domain = new EnumFilterAttribute(KEY, "Geschlecht", "Geschlecht", KEY_CATEGORY, SECTION, TARGET);

		final var result = mapper.toApi(domain);

		assertThat(result)
				.extracting(r -> r.key, r -> r.label, r -> r.keyCategory, r -> r.section, r -> r.type, r -> r.source)
				.containsExactly("schueler.testattribut", "Geschlecht", "schueler.individualdaten", "Statusdaten", "enum", "Geschlecht");
	}

	@Test
	@DisplayName("toApi: übernimmt die erlaubten Komparatoren als Schlüssel in der Reihenfolge der Regel")
	void toApi_mapsComparatorsAsKeys() {
		final FilterAttribute domain = new EnumFilterAttribute(KEY, "Geschlecht", "Geschlecht", KEY_CATEGORY, SECTION, TARGET);

		final var result = mapper.toApi(domain);

		assertThat(result.comparators)
				.containsExactly("equals", "not_equals", "in", "not_in", "is_null", "is_not_null");
	}

	@Test
	@DisplayName("toApi: CoreType-Attribut übernimmt Typ coretype und den Namen des CoreTypes als Quelle")
	void toApi_mapsCoreTypeAttribute() {
		final FilterAttribute domain = new CoreTypeFilterAttribute(KEY, "Status", "SchuelerStatus", KEY_CATEGORY, SECTION, TARGET);

		final var result = mapper.toApi(domain);

		assertThat(result)
				.extracting(r -> r.type, r -> r.source)
				.containsExactly("coretype", "SchuelerStatus");
	}

	@Test
	@DisplayName("toApi: Katalog-Attribut übernimmt Typ catalog und den Namen des Katalogs als Quelle")
	void toApi_mapsCatalogAttribute() {
		final FilterAttribute domain = new CatalogFilterAttribute(KEY, "Ort", FilterCatalog.ORTE, KEY_CATEGORY, SECTION, TARGET);

		final var result = mapper.toApi(domain);

		assertThat(result)
				.extracting(r -> r.type, r -> r.source)
				.containsExactly("catalog", "Orte");
	}

	@Test
	@DisplayName("toApi: Attribut für Kommazahlen übernimmt Typ decimal und die erlaubten Komparatoren")
	void toApi_decimalAttribute_mapsTypeAndComparators() {
		final FilterAttribute domain = new EnumFilterAttribute(KEY, "Kommazahl", null, KEY_CATEGORY, SECTION, TARGET) {
			@Override
			public FilterAttributeType getType() {
				return FilterAttributeType.DECIMAL;
			}
		};

		final var result = mapper.toApi(domain);

		assertThat(result)
				.returns("decimal", r -> r.type)
				.returns(List.of("less_than", "greater_than", "between", "is_null", "is_not_null"), r -> r.comparators);
	}

	@Test
	@DisplayName("toApi: Attribut ohne Abschnitt ergibt null")
	void toApi_withoutSection_mapsSectionToNull() {
		final FilterAttribute domain = new EnumFilterAttribute(KEY, "Geschlecht", "Geschlecht", KEY_CATEGORY, null, TARGET);

		final var result = mapper.toApi(domain);

		assertThat(result.section).isNull();
	}

	@Test
	@DisplayName("toApi: gibt null zurück, wenn das Attribut null ist")
	void toApi_nullReturnsNull() {
		assertThat(mapper.toApi(null)).isNull();
	}
}
