package de.svws_nrw.repo.schule.kataloge.ort;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.katalog.DTOOrt;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrtRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private OrtRepositoryImpl repository;

	// -------------------------------------------------------------------------
	// Konstruktor
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("Konstruktor | Erfolg")
	void constructor_success() {
		final var newRepository = new OrtRepositoryImpl(conn);

		assertThat(newRepository)
				.isNotNull()
				.isInstanceOf(OrtRepositoryImpl.class)
				.isInstanceOf(OrtRepository.class);
	}

	// -------------------------------------------------------------------------
	// ortsnameIsUniqueForPlzCreate
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("ortsnameIsUniqueForPlzCreate")
	class OrtsnameIsUniqueForPlzCreate {

		private static final String EXPECTED_QUERY =
				"SELECT o FROM DTOOrt o WHERE LOWER(o.ortsname) = LOWER(?1) AND LOWER(o.plz) = LOWER(?2)";

		@Test
		@DisplayName("Gibt true zurück wenn Ortsname für PLZ noch nicht vergeben")
		void ortsnameIsUniqueForPlzCreate_unique() {
			when(conn.existsBy(EXPECTED_QUERY, DTOOrt.class, "Troisdorf", "53840")).thenReturn(false);

			final var result = repository.ortsnameIsUniqueForPlzCreate("Troisdorf", "53840");

			assertThat(result).isTrue();
			verify(conn, times(1)).existsBy(EXPECTED_QUERY, DTOOrt.class, "Troisdorf", "53840");
		}

		@Test
		@DisplayName("Gibt false zurück wenn Ortsname für PLZ bereits vergeben")
		void ortsnameIsUniqueForPlzCreate_notUnique() {
			when(conn.existsBy(EXPECTED_QUERY, DTOOrt.class, "Troisdorf", "53840")).thenReturn(true);

			final var result = repository.ortsnameIsUniqueForPlzCreate("Troisdorf", "53840");

			assertThat(result).isFalse();
			verify(conn, times(1)).existsBy(EXPECTED_QUERY, DTOOrt.class, "Troisdorf", "53840");
		}
	}

	// -------------------------------------------------------------------------
	// ortsnameIsUniqueForPlzPatch
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("ortsnameIsUniqueForPlzPatch")
	class OrtsnameIsUniqueForPlzPatch {

		private static final String EXPECTED_QUERY =
				"SELECT o FROM DTOOrt o WHERE LOWER(o.ortsname) = LOWER(?1) AND LOWER(o.plz) = LOWER(?2) AND o.id != ?3";

		@Test
		@DisplayName("Gibt true zurück wenn kein anderer Ort den Ortsnamen für die PLZ verwendet")
		void ortsnameIsUniqueForPlzPatch_unique() {
			when(conn.existsBy(EXPECTED_QUERY, DTOOrt.class, "Troisdorf", "53840", 1L)).thenReturn(false);

			final var result = repository.ortsnameIsUniqueForPlzPatch("Troisdorf", "53840", 1L);

			assertThat(result).isTrue();
			verify(conn, times(1)).existsBy(EXPECTED_QUERY, DTOOrt.class, "Troisdorf", "53840", 1L);
		}

		@Test
		@DisplayName("Gibt false zurück wenn ein anderer Ort den Ortsnamen für die PLZ bereits verwendet")
		void ortsnameIsUniqueForPlzPatch_notUnique() {
			when(conn.existsBy(EXPECTED_QUERY, DTOOrt.class, "Troisdorf", "53840", 1L)).thenReturn(true);

			final var result = repository.ortsnameIsUniqueForPlzPatch("Troisdorf", "53840", 1L);

			assertThat(result).isFalse();
			verify(conn, times(1)).existsBy(EXPECTED_QUERY, DTOOrt.class, "Troisdorf", "53840", 1L);
		}
	}

	// -------------------------------------------------------------------------
	// getReferencedIds
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("getReferencedIds")
	class GetReferencedIds {

		@Test
		@DisplayName("Gibt leeres Set zurück bei null")
		void getReferencedIds_null() {
			final var result = repository.getReferencedIds(null);

			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("Gibt leeres Set zurück bei leerer Liste")
		void getReferencedIds_empty() {
			final var result = repository.getReferencedIds(List.of());

			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("Gibt referenzierte IDs zurück")
		void getReferencedIds_found() {
			@SuppressWarnings("unchecked")
			final TypedQuery<Long> queryMock = mock(TypedQuery.class);
			when(conn.query(anyString(), eq(Long.class))).thenReturn(queryMock);
			when(queryMock.setParameter(eq("ids"), any())).thenReturn(queryMock);
			when(queryMock.getResultList()).thenReturn(List.of(1L, 2L));

			final var result = repository.getReferencedIds(List.of(1L, 2L, 3L));

			assertThat(result).isEqualTo(Set.of(1L, 2L));
		}

		@Test
		@DisplayName("Gibt leeres Set zurück wenn keine Referenzen gefunden")
		void getReferencedIds_noneFound() {
			@SuppressWarnings("unchecked")
			final TypedQuery<Long> queryMock = mock(TypedQuery.class);
			when(conn.query(anyString(), eq(Long.class))).thenReturn(queryMock);
			when(queryMock.setParameter(eq("ids"), any())).thenReturn(queryMock);
			when(queryMock.getResultList()).thenReturn(List.of());

			final var result = repository.getReferencedIds(List.of(1L));

			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("Query enthält alle fünf Tabellen per UNION ALL")
		void getReferencedIds_queryContainsAllTables() {
			@SuppressWarnings("unchecked")
			final TypedQuery<Long> queryMock = mock(TypedQuery.class);
			when(queryMock.setParameter(eq("ids"), any())).thenReturn(queryMock);
			when(queryMock.getResultList()).thenReturn(List.of());

			when(conn.query(anyString(), eq(Long.class))).thenAnswer(invocation -> {
				final String query = invocation.getArgument(0);
				assertThat(query)
						.contains("DTOLehrer")
						.contains("DTOSchueler")
						.contains("DTOSchuelerErzieherAdresse")
						.contains("DTOBetrieb")
						.contains("DTOOrtsteil")
						.contains("UNION ALL");
				return queryMock;
			});

			repository.getReferencedIds(List.of(1L));

			verify(conn, times(1)).query(anyString(), eq(Long.class));
		}
	}

	// -------------------------------------------------------------------------
	// existsById
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("existsById")
	class ExistsById {

		@Test
		@DisplayName("Gibt true zurück, wenn das Lehramt vorhanden ist")
		void existsById_found() {
			final long idOrt = 500L;

			when(conn.existsBy(
					DTOOrt.QUERY_BY_ID,
					DTOOrt.class,
					idOrt))
					.thenReturn(true);

			final var result = repository.existsById(idOrt);

			assertThat(result).isTrue();

			verify(conn, times(1)).existsBy(
					DTOOrt.QUERY_BY_ID,
					DTOOrt.class,
					idOrt);
		}

		@Test
		@DisplayName("Gibt false zurück, wenn das Lehramt nicht vorhanden ist")
		void existsById_notFound() {
			final long idOrt = 999L;

			when(conn.existsBy(
					DTOOrt.QUERY_BY_ID,
					DTOOrt.class,
					idOrt))
					.thenReturn(false);

			final var result = repository.existsById(idOrt);

			assertThat(result).isFalse();

			verify(conn, times(1)).existsBy(
					DTOOrt.QUERY_BY_ID,
					DTOOrt.class,
					idOrt);
		}
	}

	// -------------------------------------------------------------------------
	// existsByIds
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("existsByIds")
	class ExistsByIds {

		@Test
		@DisplayName("Gibt leeres Set zurück bei null")
		void existsByIds_null() {
			final var result = repository.existsByIds(null);

			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("Gibt leeres Set zurück bei leerer Liste")
		void existsByIds_empty() {
			final var result = repository.existsByIds(List.of());

			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("Gibt nur die gefundenen IDs zurück")
		void existsByIds_partialMatch() {
			final var dto1 = new DTOOrt(1L, "53840", "Troisdorf");
			final var dto2 = new DTOOrt(2L, "53111", "Bonn");

			when(conn.queryList(DTOOrt.QUERY_LIST_PK, DTOOrt.class, List.of(1L, 2L, 99L)))
					.thenReturn(List.of(dto1, dto2));

			final var result = repository.existsByIds(List.of(1L, 2L, 99L));

			assertThat(result).containsExactlyInAnyOrder(1L, 2L);
		}

		@Test
		@DisplayName("Gibt leeres Set zurück wenn keine IDs gefunden")
		void existsByIds_noneFound() {
			when(conn.queryList(DTOOrt.QUERY_LIST_PK, DTOOrt.class, List.of(99L)))
					.thenReturn(List.of());

			final var result = repository.existsByIds(List.of(99L));

			assertThat(result).isEmpty();
		}
	}

	// -------------------------------------------------------------------------
	// findFirstByPlzAndOrtsname
	// -------------------------------------------------------------------------

	@Nested
	@DisplayName("findFirstByPlzAndOrtsname")
	class FindFirstByPlzAndOrtsname {

		private static final String EXPECTED_QUERY =
				"SELECT o FROM DTOOrt o WHERE LOWER(o.plz) = LOWER(?1) AND LOWER(o.ortsname) = LOWER(?2) AND o.istSichtbar = ?3 ORDER BY o.sortierung, o.id";

		@Test
		@DisplayName("Gibt den sichtbaren Ort zurück und sortiert nach Sortierung und ID")
		void findFirstByPlzAndOrtsname_hit_returnsVisibleOrtOrderedBySortierungThenId() {
			final var ort = new DTOOrt(7L, "53840", "Troisdorf");
			ort.sortierung = 1;
			when(conn.queryFirst(EXPECTED_QUERY, DTOOrt.class, "53840", "TROISDORF", Boolean.TRUE)).thenReturn(Optional.of(ort));

			final var result = repository.findFirstByPlzAndOrtsname("53840", "TROISDORF");

			assertThat(result).containsSame(ort);
			verify(conn, times(1)).queryFirst(EXPECTED_QUERY, DTOOrt.class, "53840", "TROISDORF", Boolean.TRUE);
		}

		@Test
		@DisplayName("Gibt leeres Optional zurück wenn kein Ort gefunden wird")
		void findFirstByPlzAndOrtsname_noHit_returnsEmpty() {
			when(conn.queryFirst(EXPECTED_QUERY, DTOOrt.class, "53840", "Unbekannt", Boolean.TRUE)).thenReturn(Optional.empty());

			final var result = repository.findFirstByPlzAndOrtsname("53840", "Unbekannt");

			assertThat(result).isEmpty();
		}

		@Test
		@DisplayName("Gibt leeres Optional ohne Abfrage zurück wenn PLZ oder Ortsname null ist")
		void findFirstByPlzAndOrtsname_nullArguments_returnsEmptyWithoutQuery() {
			assertThat(repository.findFirstByPlzAndOrtsname(null, "Troisdorf")).isEmpty();
			assertThat(repository.findFirstByPlzAndOrtsname("53840", null)).isEmpty();

			verifyNoInteractions(conn);
		}
	}

}
