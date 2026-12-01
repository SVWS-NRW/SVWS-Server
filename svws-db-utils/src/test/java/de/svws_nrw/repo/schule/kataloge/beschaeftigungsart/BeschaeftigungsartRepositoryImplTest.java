package de.svws_nrw.repo.schule.kataloge.beschaeftigungsart;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.berufskolleg.DTOBeschaeftigungsart;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BeschaeftigungsartRepositoryImplTest {

	private static final String QUERY_BEZEICHNUNG_CREATE =
			"SELECT b FROM DTOBeschaeftigungsart b WHERE LOWER(b.bezeichnung) = LOWER(?1)";
	private static final String QUERY_BEZEICHNUNG_PATCH =
			"SELECT b FROM DTOBeschaeftigungsart b WHERE LOWER(b.bezeichnung) = LOWER(?1) AND b.id != ?2";

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private BeschaeftigungsartRepositoryImpl repository;

	@Test
	@DisplayName("Konstruktor | Erfolg")
	void constructor_success() {
		final var newRepository = new BeschaeftigungsartRepositoryImpl(conn);

		assertThat(newRepository)
				.isNotNull()
				.isInstanceOf(BeschaeftigungsartRepositoryImpl.class)
				.isInstanceOf(BeschaeftigungsartRepository.class);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("bezeichnungIsAlreadyUsedCreate | Ergebnis entspricht der Datenbankabfrage")
	void bezeichnungIsAlreadyUsedCreate(final boolean exists) {
		final var bezeichnung = "Vollzeit";
		when(conn.existsBy(QUERY_BEZEICHNUNG_CREATE, DTOBeschaeftigungsart.class, bezeichnung)).thenReturn(exists);

		assertThat(repository.bezeichnungIsAlreadyUsedCreate(bezeichnung)).isEqualTo(exists);

		verify(conn, times(1)).existsBy(QUERY_BEZEICHNUNG_CREATE, DTOBeschaeftigungsart.class, bezeichnung);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("bezeichnungIsAlreadyUsedPatch | Ergebnis entspricht der Datenbankabfrage")
	void bezeichnungIsAlreadyUsedPatch(final boolean exists) {
		final var bezeichnung = "Vollzeit";
		final var id = 1L;
		when(conn.existsBy(QUERY_BEZEICHNUNG_PATCH, DTOBeschaeftigungsart.class, bezeichnung, id)).thenReturn(exists);

		assertThat(repository.bezeichnungIsAlreadyUsedPatch(bezeichnung, id)).isEqualTo(exists);

		verify(conn, times(1)).existsBy(QUERY_BEZEICHNUNG_PATCH, DTOBeschaeftigungsart.class, bezeichnung, id);
	}

	@Nested
	@DisplayName("getReferencedIds")
	class GetReferencedIds {

		@ParameterizedTest(name = "Eingabe: {0}")
		@NullAndEmptySource
		@DisplayName("Gibt leeres Set zurück bei null oder leerer Liste, ohne die Datenbank zu fragen")
		void nullOrEmpty(final List<Long> ids) {
			assertThat(repository.getReferencedIds(ids)).isEmpty();

			verify(conn, times(0)).query(any(String.class), eq(Long.class));
		}

		static Stream<Arguments> referencedIds() {
			return Stream.of(
					Arguments.of(List.of(1L, 2L, 3L), List.of(1L, 2L), Set.of(1L, 2L)),
					Arguments.of(List.of(1L), List.<Long>of(), Set.<Long>of()));
		}

		@ParameterizedTest(name = "Anfrage {0}, DB liefert {1} -> {2}")
		@MethodSource("referencedIds")
		@DisplayName("Gibt die von der Datenbank gelieferten IDs zurück")
		void referencedIds(final List<Long> ids, final List<Long> dbResult, final Set<Long> expected) {
			@SuppressWarnings("unchecked")
			final TypedQuery<Long> queryMock = mock(TypedQuery.class);
			when(conn.query(any(String.class), eq(Long.class))).thenReturn(queryMock);
			when(queryMock.setParameter(eq("ids"), any())).thenReturn(queryMock);
			when(queryMock.getResultList()).thenReturn(dbResult);

			assertThat(repository.getReferencedIds(ids)).isEqualTo(expected);
		}

		@Test
		@DisplayName("Query referenziert DTOSchuelerBetrieb über idBeschaeftigungsart")
		void queryContainsDTOSchuelerBetrieb() {
			@SuppressWarnings("unchecked")
			final TypedQuery<Long> queryMock = mock(TypedQuery.class);
			when(conn.query(any(String.class), eq(Long.class))).thenReturn(queryMock);
			when(queryMock.setParameter(eq("ids"), any())).thenReturn(queryMock);
			when(queryMock.getResultList()).thenReturn(List.of());

			repository.getReferencedIds(List.of(1L));

			final var captor = ArgumentCaptor.forClass(String.class);
			verify(conn, times(1)).query(captor.capture(), eq(Long.class));
			assertThat(captor.getValue())
					.contains("DTOSchuelerBetrieb")
					.contains("idBeschaeftigungsart");
		}
	}

}
