package de.svws_nrw.repo.schule.kataloge.entlassgrund;

import java.util.List;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOEntlassarten;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntlassgrundRepositoryImplTest {

	private static final String QUERY_BEZEICHNUNG_CREATE =
			"SELECT e FROM DTOEntlassarten e WHERE LOWER(e.bezeichnung) = LOWER(?1)";

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private EntlassgrundRepositoryImpl repository;

	@Test
	@DisplayName("Konstruktor | Erfolg")
	void constructor_success() {
		assertThat(new EntlassgrundRepositoryImpl(conn)).isInstanceOf(EntlassgrundRepository.class);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("bezeichnungIsAlreadyUsedCreate | Ergebnis entspricht der Datenbankabfrage")
	void bezeichnungIsAlreadyUsedCreate(final boolean exists) {
		when(conn.existsBy(QUERY_BEZEICHNUNG_CREATE, DTOEntlassarten.class, "Abschluss")).thenReturn(exists);

		assertThat(repository.bezeichnungIsAlreadyUsedCreate("Abschluss")).isEqualTo(exists);
	}

	@Test
	@DisplayName("getListByBezeichnung | Liefert die gefundenen Einträge")
	void getListByBezeichnung() {
		final var entity = new DTOEntlassarten(1L, "Abschluss");
		when(conn.queryList(DTOEntlassarten.QUERY_BY_BEZEICHNUNG, DTOEntlassarten.class, "Abschluss")).thenReturn(List.of(entity));

		assertThat(repository.getListByBezeichnung("Abschluss")).containsExactly(entity);
	}

	@ParameterizedTest(name = "Eingabe: {0}")
	@NullAndEmptySource
	@DisplayName("getReferencedIds | Leeres Set bei null oder leerer Liste, ohne die Datenbank zu fragen")
	void getReferencedIds_nullOrEmpty(final List<Long> ids) {
		assertThat(repository.getReferencedIds(ids)).isEmpty();

		verify(conn, never()).query(any(String.class), eq(Long.class));
	}

	@Test
	@DisplayName("getReferencedIds | Prüft beide Entlassgrund-Spalten der Schüler")
	void getReferencedIds() {
		@SuppressWarnings("unchecked")
		final TypedQuery<Long> queryMock = mock(TypedQuery.class);
		when(conn.query(any(String.class), eq(Long.class))).thenReturn(queryMock);
		when(queryMock.setParameter("ids", List.of(1L, 2L))).thenReturn(queryMock);
		when(queryMock.getResultList()).thenReturn(List.of(2L));

		assertThat(repository.getReferencedIds(List.of(1L, 2L))).isEqualTo(Set.of(2L));

		final var captor = ArgumentCaptor.forClass(String.class);
		verify(conn).query(captor.capture(), eq(Long.class));
		assertThat(captor.getValue()).contains("s.Entlassgrund = e.bezeichnung", "s.LSEntlassgrund = e.bezeichnung");
	}

}
