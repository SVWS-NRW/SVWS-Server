package de.svws_nrw.repo.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.types.filter.FilterComparator;
import de.svws_nrw.core.types.filter.FilterLogicalOperator;
import de.svws_nrw.db.DBEntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

@ExtendWith(MockitoExtension.class)
@DisplayName("FilterQueryRepositoryImpl")
class FilterQueryRepositoryImplTest {

	private static final long ID_ABSCHNITT = 42L;

	private static final FilterSchuljahresabschnittRelation RELATION =
			new FilterSchuljahresabschnittRelation(TestRelationEntity.class, "Schueler_ID", "Schuljahresabschnitts_ID");

	private static final FilterEntityDescriptor DESCRIPTOR = new FilterEntityDescriptor(TestEntity.class, "ID", RELATION);

	@Mock
	private DBEntityManager conn;

	@Mock
	private CriteriaBuilder cb;

	@Mock
	private CriteriaQuery<Long> criteriaQuery;

	@Mock
	private Root<Object> root;

	@Mock
	private Subquery<Long> subquery;

	@Mock
	private Root<Object> relationRoot;

	@Mock
	private Path<Long> referencePath;

	@Mock
	private Path<Long> idPath;

	@Mock
	private Path<Object> abschnittPath;

	@Mock
	private Path<Object> ortPath;

	@Mock
	private Path<Object> loeschvermerkPath;

	@Mock
	private Predicate referencePredicate;

	@Mock
	private Predicate abschnittEqualPredicate;

	@Mock
	private Predicate abschnittPredicate;

	@Mock
	private Predicate conditionPredicate;

	@Mock
	private Predicate filterPredicate;

	@Mock
	private Predicate loeschvermerkNullPredicate;

	@Mock
	private Predicate loeschvermerkFalsePredicate;

	@Mock
	private Predicate nichtGeloeschtPredicate;

	@Mock
	private TypedQuery<Long> typedQuery;

	private FilterQueryRepositoryImpl cut;

	@BeforeEach
	void setUp() {
		cut = new FilterQueryRepositoryImpl(conn);
	}

	private void stubQueryBasics() {
		when(conn.getCriteriaBuilder()).thenReturn(cb);
		when(cb.createQuery(Long.class)).thenReturn(criteriaQuery);
		doReturn(root).when(criteriaQuery).from(TestEntity.class);
		when(root.<Long>get("ID")).thenReturn(idPath);
		when(criteriaQuery.select(idPath)).thenReturn(criteriaQuery);
		stubSchuljahresabschnittSubquery();
		when(conn.query(criteriaQuery)).thenReturn(typedQuery);
	}

	private void stubSchuljahresabschnittSubquery() {
		when(criteriaQuery.subquery(Long.class)).thenReturn(subquery);
		doReturn(relationRoot).when(subquery).from(TestRelationEntity.class);
		when(relationRoot.<Long>get("Schueler_ID")).thenReturn(referencePath);
		when(relationRoot.get("Schuljahresabschnitts_ID")).thenReturn(abschnittPath);
		when(cb.equal(referencePath, idPath)).thenReturn(referencePredicate);
		when(cb.equal(abschnittPath, ID_ABSCHNITT)).thenReturn(abschnittEqualPredicate);
		when(subquery.select(referencePath)).thenReturn(subquery);
		when(subquery.where(referencePredicate, abschnittEqualPredicate)).thenReturn(subquery);
		when(cb.exists(subquery)).thenReturn(abschnittPredicate);
	}

	@Test
	@DisplayName("Konstruktor | wirft NullPointerException, wenn die Verbindung null ist")
	void connectionNull() {
		assertThatThrownBy(() -> new FilterQueryRepositoryImpl(null))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Verbindung");
	}

	@Test
	@DisplayName("findIds | wirft NullPointerException, wenn der Descriptor null ist")
	void descriptorNull() {
		final var query = new FilterQuery(ID_ABSCHNITT, new FilterGroupNode(FilterLogicalOperator.AND, List.of(), List.of()));

		assertThatThrownBy(() -> cut.findIds(null, query))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Descriptor");
	}

	@Test
	@DisplayName("findIds | wirft NullPointerException, wenn die Filterabfrage null ist")
	void queryNull() {
		assertThatThrownBy(() -> cut.findIds(DESCRIPTOR, null))
				.isInstanceOf(NullPointerException.class)
				.hasMessageContaining("Filterabfrage");
	}

	@Test
	@DisplayName("findIds | selektiert die IDs und beschränkt per EXISTS auf den Schuljahresabschnitt sowie auf die Filterbedingungen")
	void findIdsWithFilter() {
		stubQueryBasics();
		when(root.get("Ort_ID")).thenReturn(ortPath);
		when(cb.isNull(ortPath)).thenReturn(conditionPredicate);
		when(cb.and(new Predicate[] { conditionPredicate })).thenReturn(filterPredicate);
		when(criteriaQuery.where(new Predicate[] { abschnittPredicate, filterPredicate })).thenReturn(criteriaQuery);
		when(typedQuery.getResultList()).thenReturn(List.of(1L, 2L));
		final var filter = new FilterGroupNode(FilterLogicalOperator.AND,
				List.of(new FilterConditionNode("Ort_ID", FilterComparator.IS_NULL, List.of())), List.of());

		final var result = cut.findIds(DESCRIPTOR, new FilterQuery(ID_ABSCHNITT, filter));

		assertThat(result).containsExactly(1L, 2L);
	}

	@Test
	@DisplayName("findIds | beschränkt bei einer leeren Wurzelgruppe nur auf den Schuljahresabschnitt")
	void findIdsWithoutFilter() {
		stubQueryBasics();
		when(criteriaQuery.where(new Predicate[] { abschnittPredicate })).thenReturn(criteriaQuery);
		when(typedQuery.getResultList()).thenReturn(List.of(7L));
		final var query = new FilterQuery(ID_ABSCHNITT, new FilterGroupNode(FilterLogicalOperator.OR, List.of(), List.of()));

		final var result = cut.findIds(DESCRIPTOR, query);

		assertThat(result).containsExactly(7L);
	}

	@Test
	@DisplayName("findIds | liefert eine leere Liste, wenn kein Datensatz gefunden wird")
	void findIdsNoResult() {
		stubQueryBasics();
		when(criteriaQuery.where(new Predicate[] { abschnittPredicate })).thenReturn(criteriaQuery);
		when(typedQuery.getResultList()).thenReturn(List.of());
		final var query = new FilterQuery(ID_ABSCHNITT, new FilterGroupNode(FilterLogicalOperator.AND, List.of(), List.of()));

		assertThat(cut.findIds(DESCRIPTOR, query)).isEmpty();
	}

	@Test
	@DisplayName("findIds | schließt bei einer Entity mit Löschvermerk gelöschte Datensätze aus")
	void findIdsExcludesGeloeschte() {
		stubQueryBasics();
		when(root.get("hatLoeschvermerk")).thenReturn(loeschvermerkPath);
		when(cb.isNull(loeschvermerkPath)).thenReturn(loeschvermerkNullPredicate);
		when(cb.equal(loeschvermerkPath, Boolean.FALSE)).thenReturn(loeschvermerkFalsePredicate);
		when(cb.or(loeschvermerkNullPredicate, loeschvermerkFalsePredicate)).thenReturn(nichtGeloeschtPredicate);
		when(criteriaQuery.where(new Predicate[] { abschnittPredicate, nichtGeloeschtPredicate })).thenReturn(criteriaQuery);
		when(typedQuery.getResultList()).thenReturn(List.of(3L));
		final var descriptor = new FilterEntityDescriptor(TestEntity.class, "ID", RELATION, "hatLoeschvermerk");
		final var query = new FilterQuery(ID_ABSCHNITT, new FilterGroupNode(FilterLogicalOperator.AND, List.of(), List.of()));

		final var result = cut.findIds(descriptor, query);

		assertThat(result).containsExactly(3L);
	}

	/** Entity-Klasse, die nur als Wurzel der gemockten Abfrage dient. */
	private static final class TestEntity {
	}

	/** Entity-Klasse, die nur als Wurzel der gemockten Unterabfrage zur Abschnittszuordnung dient. */
	private static final class TestRelationEntity {
	}
}
