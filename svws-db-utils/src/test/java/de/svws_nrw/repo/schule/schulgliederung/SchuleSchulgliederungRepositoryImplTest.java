package de.svws_nrw.repo.schule.schulgliederung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schule.DTOSchulformen;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Teste das SchuleSchulgliederungRepositoryImpl")
class SchuleSchulgliederungRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private SchuleSchulgliederungRepositoryImpl repository;

	@Test
	@DisplayName("Beim Anlegen wird eine neue ID vergeben")
	void create() {
		final var neu = new DTOSchulformen(-1L);
		when(conn.transactionGetNextID(DTOSchulformen.class)).thenReturn(42L);
		when(conn.transactionPersist(neu)).thenReturn(true);

		assertThat(repository.create(neu).ID).isEqualTo(42L);
	}

	@Test
	@DisplayName("Die Prüfung auf ein vorhandenes Kürzel nutzt die Abfrage über die Spalte SGL")
	void existsByKuerzel() {
		when(conn.existsBy(DTOSchulformen.QUERY_BY_SGL, DTOSchulformen.class, "A01")).thenReturn(true);

		assertThat(repository.existsByKuerzel("A01")).isTrue();
	}

	@Nested
	@DisplayName("getReferencedIds")
	class GetReferencedIds {

		@Test
		@DisplayName("Gibt bei null oder einer leeren Liste ein leeres Set zurück, ohne eine Abfrage auszuführen")
		void leer() {
			assertThat(repository.getReferencedIds(null)).isEmpty();
			assertThat(repository.getReferencedIds(List.of())).isEmpty();
			verifyNoInteractions(conn);
		}

		@Test
		@DisplayName("Gibt die referenzierten IDs ohne Duplikate zurück")
		void gefunden() {
			final var query = mockQuery(List.of(1L, 2L, 2L));

			assertThat(repository.getReferencedIds(List.of(1L, 2L, 3L))).isEqualTo(Set.of(1L, 2L));
			verify(query).setParameter("ids", List.of(1L, 2L, 3L));
		}

		@Test
		@DisplayName("Die Abfrage prüft Klassen, Klassen der Unterrichtsverteilung, Jahrgänge, Lernabschnitte, Stundentafeln, Ankreuzfloskeln und Fachgliederungen")
		void tabellen() {
			mockQuery(List.of());

			repository.getReferencedIds(List.of(1L));

			verify(conn).query(argThat((String q) -> q.contains("DTOKlassen") && q.contains("DTOUvKlasse")
					&& q.contains("DTOJahrgang") && q.contains("DTOSchuelerLernabschnittsdaten")
					&& q.contains("DTOStundentafel") && q.contains("DTOAnkreuzkompetenz") && q.contains("DTOFachgliederungen")), eq(Long.class));
		}

		private TypedQuery<Long> mockQuery(final List<Long> resultList) {
			@SuppressWarnings("unchecked")
			final TypedQuery<Long> query = mock(TypedQuery.class);
			when(conn.query(anyString(), eq(Long.class))).thenReturn(query);
			when(query.setParameter(eq("ids"), any())).thenReturn(query);
			when(query.getResultList()).thenReturn(resultList);
			return query;
		}

	}

}
