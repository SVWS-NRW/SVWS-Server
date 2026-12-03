package de.svws_nrw.repo.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("FilterEntityDescriptor")
class FilterEntityDescriptorTest {

	private static final FilterSchuljahresabschnittRelation RELATION = new FilterSchuljahresabschnittRelation(Integer.class, "ref", "abschnitt");

	@Test
	@DisplayName("übernimmt Entity-Klasse, ID-Property, Abschnittszuordnung und Löschvermerk-Property")
	void keepsValues() {
		final var cut = new FilterEntityDescriptor(String.class, "id", RELATION, "geloescht");

		assertThat(cut)
				.returns(String.class, FilterEntityDescriptor::entityClass)
				.returns("id", FilterEntityDescriptor::idProperty)
				.returns(RELATION, FilterEntityDescriptor::schuljahresabschnittRelation)
				.returns("geloescht", FilterEntityDescriptor::loeschvermerkProperty)
				.returns(true, FilterEntityDescriptor::hasLoeschvermerk);
	}

	@Test
	@DisplayName("hat ohne Angabe einer Löschvermerk-Property keinen Löschvermerk")
	void withoutLoeschvermerk() {
		final var cut = new FilterEntityDescriptor(String.class, "id", RELATION);

		assertThat(cut)
				.returns(null, FilterEntityDescriptor::loeschvermerkProperty)
				.returns(false, FilterEntityDescriptor::hasLoeschvermerk);
	}

	@Test
	@DisplayName("wirft NullPointerException, wenn die Entity-Klasse null ist")
	void entityClassNull() {
		assertThatThrownBy(() -> new FilterEntityDescriptor(null, "id", RELATION))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Entity-Klasse");
	}

	@Test
	@DisplayName("wirft NullPointerException, wenn die ID-Property null ist")
	void idPropertyNull() {
		assertThatThrownBy(() -> new FilterEntityDescriptor(String.class, null, RELATION))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("ID-Property");
	}

	@Test
	@DisplayName("wirft NullPointerException, wenn die Abschnittszuordnung null ist")
	void relationNull() {
		assertThatThrownBy(() -> new FilterEntityDescriptor(String.class, "id", null))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Zuordnung");
	}

	@Test
	@DisplayName("wirft IllegalArgumentException, wenn die ID-Property leer ist")
	void idPropertyBlank() {
		assertThatThrownBy(() -> new FilterEntityDescriptor(String.class, " ", RELATION))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("ID-Property");
	}

	@Test
	@DisplayName("wirft IllegalArgumentException, wenn die Löschvermerk-Property leer ist")
	void loeschvermerkPropertyBlank() {
		assertThatThrownBy(() -> new FilterEntityDescriptor(String.class, "id", RELATION, " "))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Löschvermerk-Property");
	}
}
