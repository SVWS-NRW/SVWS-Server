package de.svws_nrw.repo.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("FilterSchuljahresabschnittRelation")
class FilterSchuljahresabschnittRelationTest {

	@Test
	@DisplayName("übernimmt Entity-Klasse, Referenz-Property und Schuljahresabschnitt-Property")
	void keepsValues() {
		final var cut = new FilterSchuljahresabschnittRelation(String.class, "ref", "abschnitt");

		assertThat(cut)
				.returns(String.class, FilterSchuljahresabschnittRelation::entityClass)
				.returns("ref", FilterSchuljahresabschnittRelation::referenceProperty)
				.returns("abschnitt", FilterSchuljahresabschnittRelation::schuljahresabschnittProperty);
	}

	@Test
	@DisplayName("wirft NullPointerException, wenn die Entity-Klasse null ist")
	void entityClassNull() {
		assertThatThrownBy(() -> new FilterSchuljahresabschnittRelation(null, "ref", "abschnitt"))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Entity-Klasse");
	}

	@Test
	@DisplayName("wirft NullPointerException, wenn die Referenz-Property null ist")
	void referencePropertyNull() {
		assertThatThrownBy(() -> new FilterSchuljahresabschnittRelation(String.class, null, "abschnitt"))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Referenz-Property");
	}

	@Test
	@DisplayName("wirft NullPointerException, wenn die Schuljahresabschnitt-Property null ist")
	void abschnittPropertyNull() {
		assertThatThrownBy(() -> new FilterSchuljahresabschnittRelation(String.class, "ref", null))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Schuljahresabschnitt-Property");
	}

	@Test
	@DisplayName("wirft IllegalArgumentException, wenn die Referenz-Property leer ist")
	void referencePropertyBlank() {
		assertThatThrownBy(() -> new FilterSchuljahresabschnittRelation(String.class, " ", "abschnitt"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Referenz-Property");
	}

	@Test
	@DisplayName("wirft IllegalArgumentException, wenn die Schuljahresabschnitt-Property leer ist")
	void abschnittPropertyBlank() {
		assertThatThrownBy(() -> new FilterSchuljahresabschnittRelation(String.class, "ref", ""))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Schuljahresabschnitt-Property");
	}
}
