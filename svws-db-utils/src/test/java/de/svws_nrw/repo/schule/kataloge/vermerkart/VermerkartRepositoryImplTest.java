package de.svws_nrw.repo.schule.kataloge.vermerkart;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.katalog.DTOVermerkArt;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VermerkartRepositoryImplTest {

	private static final String QUERY_BEZEICHNUNG_CREATE =
			"SELECT v FROM DTOVermerkArt v WHERE LOWER(v.bezeichnung) = LOWER(?1)";
	private static final String QUERY_BEZEICHNUNG_PATCH =
			"SELECT v FROM DTOVermerkArt v WHERE LOWER(v.bezeichnung) = LOWER(?1) AND v.id != ?2";

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private VermerkartRepositoryImpl repository;

	@Test
	@DisplayName("constructor | Erfolg")
	void constructor_success() {
		assertThat(new VermerkartRepositoryImpl(conn))
				.isInstanceOf(VermerkartRepository.class);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("bezeichnungIsAlreadyUsedCreate | Ergebnis entspricht der Datenbankabfrage")
	void bezeichnungIsAlreadyUsedCreate(final boolean exists) {
		when(conn.existsBy(QUERY_BEZEICHNUNG_CREATE, DTOVermerkArt.class, "OGS")).thenReturn(exists);

		assertThat(repository.bezeichnungIsAlreadyUsedCreate("OGS")).isEqualTo(exists);
	}

	@ParameterizedTest(name = "Datenbank liefert {0} -> Ergebnis {0}")
	@ValueSource(booleans = { true, false })
	@DisplayName("bezeichnungIsAlreadyUsedPatch | Ergebnis entspricht der Datenbankabfrage")
	void bezeichnungIsAlreadyUsedPatch(final boolean exists) {
		when(conn.existsBy(QUERY_BEZEICHNUNG_PATCH, DTOVermerkArt.class, "OGS", 1L)).thenReturn(exists);

		assertThat(repository.bezeichnungIsAlreadyUsedPatch("OGS", 1L)).isEqualTo(exists);
	}

	@Nested
	@DisplayName("getReferencedIds")
	class GetReferencedIds {

		@ParameterizedTest(name = "Eingabe: {0}")
		@NullAndEmptySource
		@DisplayName("getReferencedIds | leeres Set bei null oder leerer Liste, ohne Datenbankabfrage")
		void getReferencedIds_nullOderLeer(final List<Long> ids) {
			assertThat(repository.getReferencedIds(ids)).isEmpty();

			verify(conn, never()).query(any(String.class), eq(Long.class));
		}

		static Stream<Arguments> referencedIds() {
			return Stream.of(
					Arguments.of(List.of(1L, 2L, 3L), List.of(1L, 2L), Set.of(1L, 2L)),
					Arguments.of(List.of(1L), List.<Long>of(), Set.<Long>of()));
		}

		@ParameterizedTest(name = "Anfrage {0}, DB liefert {1} -> {2}")
		@MethodSource("referencedIds")
		@DisplayName("getReferencedIds | liefert die IDs aus der Datenbank")
		void getReferencedIds(final List<Long> ids, final List<Long> dbResult, final Set<Long> expected) {
			@SuppressWarnings("unchecked")
			final TypedQuery<Long> queryMock = mock(TypedQuery.class);
			when(conn.query(any(String.class), eq(Long.class))).thenReturn(queryMock);
			when(queryMock.setParameter("ids", ids)).thenReturn(queryMock);
			when(queryMock.getResultList()).thenReturn(dbResult);

			assertThat(repository.getReferencedIds(ids)).isEqualTo(expected);
		}

		@Test
		@DisplayName("getReferencedIds | prüft die Referenz über DTOSchuelerVermerke.VermerkArt_ID")
		void getReferencedIds_query() {
			@SuppressWarnings("unchecked")
			final TypedQuery<Long> queryMock = mock(TypedQuery.class);
			when(conn.query(any(String.class), eq(Long.class))).thenReturn(queryMock);
			when(queryMock.setParameter(eq("ids"), any())).thenReturn(queryMock);
			when(queryMock.getResultList()).thenReturn(List.of());

			repository.getReferencedIds(List.of(1L));

			final var captor = ArgumentCaptor.forClass(String.class);
			verify(conn).query(captor.capture(), eq(Long.class));
			assertThat(captor.getValue())
					.contains("DTOSchuelerVermerke")
					.contains("VermerkArt_ID");
		}
	}

}
