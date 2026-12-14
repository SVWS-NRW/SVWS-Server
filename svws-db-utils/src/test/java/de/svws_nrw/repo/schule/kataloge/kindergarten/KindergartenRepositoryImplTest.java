package de.svws_nrw.repo.schule.kataloge.kindergarten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.grundschule.DTOKindergarten;
import jakarta.persistence.TypedQuery;

/**
 * Tests für die Klasse {@link KindergartenRepositoryImpl}.
 */
@ExtendWith(MockitoExtension.class)
class KindergartenRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@Mock
	private TypedQuery<Long> query;

	@InjectMocks
	private KindergartenRepositoryImpl repository;

	@Test
	@DisplayName("constructor_success")
	void constructor_success() {
		final var newRepository = new KindergartenRepositoryImpl(conn);

		assertThat(newRepository)
				.isNotNull()
				.isInstanceOf(KindergartenRepository.class);
	}

	@Test
	@DisplayName("create_assignsNextId")
	void create_assignsNextId() {
		final var entity = new DTOKindergarten(0L);
		when(conn.transactionGetNextID(DTOKindergarten.class)).thenReturn(3L);
		when(conn.transactionPersist(entity)).thenReturn(true);

		assertThat(repository.create(entity))
				.isSameAs(entity)
				.returns(3L, e -> e.id);
	}

	@Test
	@DisplayName("getMap_keyedById")
	void getMap_keyedById() {
		final var entity = new DTOKindergarten(3L);
		when(conn.queryAll(DTOKindergarten.class)).thenReturn(List.of(entity));

		assertThat(repository.getMap()).containsExactlyEntriesOf(Map.of(3L, entity));
	}

	@Test
	@DisplayName("getReferencedIds_returnsIdsUsedBySchueler")
	void getReferencedIds_returnsIdsUsedBySchueler() {
		final var ids = List.of(1L, 2L);
		when(conn.query("SELECT DISTINCT s.Kindergarten_ID FROM DTOSchueler s WHERE s.Kindergarten_ID IN :ids", Long.class)).thenReturn(query);
		when(query.setParameter("ids", ids)).thenReturn(query);
		when(query.getResultList()).thenReturn(List.of(2L));

		assertThat(repository.getReferencedIds(ids)).containsExactly(2L);
	}

	@Test
	@DisplayName("getReferencedIds_emptyList")
	void getReferencedIds_emptyList() {
		assertThat(repository.getReferencedIds(List.of())).isEmpty();

		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("getReferencedIds_null")
	void getReferencedIds_null() {
		assertThat(repository.getReferencedIds(null)).isEmpty();

		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("bezeichnungIsAlreadyUsedCreate_ignoresCase")
	void bezeichnungIsAlreadyUsedCreate_ignoresCase() {
		when(conn.existsBy("SELECT e FROM DTOKindergarten e WHERE LOWER(e.bezeichnung) = LOWER(?1)", DTOKindergarten.class, "Kita Sonnenschein"))
				.thenReturn(true);

		assertThat(repository.bezeichnungIsAlreadyUsedCreate("Kita Sonnenschein")).isTrue();
	}

	@Test
	@DisplayName("bezeichnungIsAlreadyUsedPatch_excludesOwnId")
	void bezeichnungIsAlreadyUsedPatch_excludesOwnId() {
		when(conn.existsBy("SELECT e FROM DTOKindergarten e WHERE LOWER(e.bezeichnung) = LOWER(?1) AND e.id <> ?2", DTOKindergarten.class,
				"Kita Sonnenschein", 3L))
				.thenReturn(true);

		assertThat(repository.bezeichnungIsAlreadyUsedPatch("Kita Sonnenschein", 3L)).isTrue();
	}

}
