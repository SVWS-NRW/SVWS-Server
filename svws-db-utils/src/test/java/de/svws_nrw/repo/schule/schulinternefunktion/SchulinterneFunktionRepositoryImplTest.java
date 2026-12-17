package de.svws_nrw.repo.schule.schulinternefunktion;

import java.util.List;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.katalog.DTOSchulinterneFunktion;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchulinterneFunktionRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@Mock
	private TypedQuery<Long> query;

	@InjectMocks
	private SchulinterneFunktionRepositoryImpl repository;

	@Test
	@DisplayName("Konstruktor | Erfolg")
	void constructor_success() {
		final var newRepository = new SchulinterneFunktionRepositoryImpl(conn);

		assertThat(newRepository)
				.isNotNull()
				.isInstanceOf(SchulinterneFunktionRepositoryImpl.class)
				.isInstanceOf(SchulinterneFunktionRepository.class);
	}

	@Test
	@DisplayName("existsById | Gibt true zurück wenn Eintrag vorhanden")
	void existsById_returnsTrue_whenEntityExists() {
		final var id = 1L;
		final var entity = new DTOSchulinterneFunktion(1L);
		entity.id = id;

		when(conn.queryByKey(DTOSchulinterneFunktion.class, id)).thenReturn(entity);

		final var result = repository.findById(id);

		assertThat(result).isPresent().contains(entity);
		verify(conn, times(1)).queryByKey(DTOSchulinterneFunktion.class, id);
	}

	@Test
	@DisplayName("existsById | Gibt false zurück wenn Eintrag nicht vorhanden")
	void existsById_returnsFalse_whenEntityDoesNotExist() {
		final var id = 999L;

		when(conn.queryByKey(DTOSchulinterneFunktion.class, id)).thenReturn(null);

		final var result = repository.findById(id);

		assertThat(result).isEmpty();
		verify(conn, times(1)).queryByKey(DTOSchulinterneFunktion.class, id);
	}

	@Test
	@DisplayName("getReferencedIds | Liefert die IDs der bei Lehrkräften verwendeten Funktionen")
	void getReferencedIds_returnsReferencedIds() {
		final var ids = List.of(1L, 2L);
		when(conn.query("SELECT DISTINCT lf.idFunktion FROM DTOLehrerFunktion lf WHERE lf.idFunktion IN :ids", Long.class)).thenReturn(query);
		when(query.setParameter("ids", ids)).thenReturn(query);
		when(query.getResultList()).thenReturn(List.of(2L));

		assertThat(repository.getReferencedIds(ids)).containsExactly(2L);
	}

	@Test
	@DisplayName("getReferencedIds | Fragt bei leerer Liste nicht in der Datenbank nach")
	void getReferencedIds_emptyList_returnsEmptySet() {
		assertThat(repository.getReferencedIds(List.of())).isEmpty();

		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("getReferencedIds | Fragt bei null nicht in der Datenbank nach")
	void getReferencedIds_null_returnsEmptySet() {
		assertThat(repository.getReferencedIds(null)).isEmpty();

		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("bezeichnungIsAlreadyUsedCreate | Prüft ohne Beachtung der Groß-/Kleinschreibung")
	void bezeichnungIsAlreadyUsedCreate_returnsTrue() {
		when(conn.existsBy("SELECT e FROM DTOSchulinterneFunktion e WHERE LOWER(e.bezeichnung) = LOWER(?1)",
				DTOSchulinterneFunktion.class, "Beratung")).thenReturn(true);

		assertThat(repository.bezeichnungIsAlreadyUsedCreate("Beratung")).isTrue();
	}

	@Test
	@DisplayName("bezeichnungIsAlreadyUsedPatch | Prüft ohne die eigene ID")
	void bezeichnungIsAlreadyUsedPatch_returnsTrue() {
		when(conn.existsBy("SELECT e FROM DTOSchulinterneFunktion e WHERE LOWER(e.bezeichnung) = LOWER(?1) AND e.id <> ?2",
				DTOSchulinterneFunktion.class, "Beratung", 3L)).thenReturn(true);

		assertThat(repository.bezeichnungIsAlreadyUsedPatch("Beratung", 3L)).isTrue();
	}

}
