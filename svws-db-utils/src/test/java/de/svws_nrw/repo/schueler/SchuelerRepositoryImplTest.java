package de.svws_nrw.repo.schueler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.asd.types.schueler.SchuelerStatus;
import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;

/**
 * Testklasse für das SchuelerRepositoryImpl zur Validierung der
 * schülerspezifischen Abfragen.
 */
@ExtendWith(MockitoExtension.class)
class SchuelerRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private SchuelerRepositoryImpl repository;

	private final DTOSchueler testSchueler1 = getTestSchueler1();

	private static DTOSchueler getTestSchueler1() {
		final var testSchueler = new DTOSchueler(1L, "Fake-GU-ID 1", 2, false);
		testSchueler.Vorname = "Vorname 1";
		testSchueler.Nachname = "Nachname 1";
		testSchueler.Schuljahresabschnitts_ID = 42L;
		return testSchueler;
	}

	private final DTOSchueler testSchueler2 = getTestSchueler2();

	private static DTOSchueler getTestSchueler2() {
		final var testSchueler = new DTOSchueler(2L, "Fake-GU-ID 2", 2, false);
		testSchueler.Vorname = "Vorname 2";
		testSchueler.Nachname = "Nachname 2";
		testSchueler.Schuljahresabschnitts_ID = 42L;
		return testSchueler;
	}

	/**
	 * Initialisiere die Core-Types, u.a. den für den Schüler-Status
	 */
	@BeforeAll
	static void init() {
		ASDCoreTypeUtils.initAll();
	}


	@Test
	@DisplayName("Test: getListAktiveBySchuljahresabschnitt liest die Schüler aus der Datenbank")
	void testGetListAktiveBySchuljahresabschnitt() {
		// Die erwartetet Datenbank-Anfrage und ihre Parameter
		final String query = "SELECT e FROM DTOSchueler e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.idStatus = ?2 AND e.hatLoeschvermerk = ?3";
		final long idAbschnitt = 42L;
		final long idStatus = SchuelerStatus.AKTIV.historie().getLast().id;

		when(conn.queryList(query, DTOSchueler.class, idAbschnitt, idStatus, false)).thenReturn(Arrays.asList(testSchueler1, testSchueler2));
		final List<DTOSchueler> result = repository.getListAktiveBySchuljahresabschnitt(idAbschnitt);

		// Prüfe, ob die Liste die beiden Test-Schüler beinhaltet
		assertNotNull(result);
		assertEquals(2, result.size());
		verify(conn).queryList(query, DTOSchueler.class, idAbschnitt, idStatus, false);
	}

	@Test
	@DisplayName("Test: getMapAktiveBySchuljahresabschnitt liefert eine Map der aktiven Schüler des Schuljahresabschnittes anhand ihrer ID.")
	void testGetMapAktiveBySchuljahresabschnitt() {
		// Die erwartetet Datenbank-Anfrage und ihre Parameter
		final String query = "SELECT e FROM DTOSchueler e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.idStatus = ?2 AND e.hatLoeschvermerk = ?3";
		final long idAbschnitt = 42L;
		final long idStatus = SchuelerStatus.AKTIV.historie().getLast().id;

		when(conn.queryList(query, DTOSchueler.class, idAbschnitt, idStatus, false)).thenReturn(List.of(testSchueler1, testSchueler2));
		final Map<Long, DTOSchueler> result = repository.getMapAktiveBySchuljahresabschnitt(idAbschnitt);

		// Prüfe, ob die Map die beiden Test-Schüler beinhaltet
		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals(testSchueler1, result.get(1L));
		assertEquals(testSchueler2, result.get(2L));
		verify(conn).queryList(query, DTOSchueler.class, idAbschnitt, idStatus, false);
	}


	@Test
	@DisplayName("Test: getListByStatusAndSchuljahresabschnitt liefert die Schüler mit einer der angegebenen Status-IDs und dem angegebenen Schuljahresabschnitt.")
	void testGetListByStatusAndSchuljahresabschnitt() {
		final String query = "SELECT e FROM DTOSchueler e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.idStatus IN ?2 AND e.hatLoeschvermerk = ?3";
		final long idAbschnitt = 42L;
		final List<Long> statusIds = List.of(2L, 6L);

		when(conn.queryList(query, DTOSchueler.class, idAbschnitt, statusIds, false))
				.thenReturn(List.of(testSchueler1, testSchueler2));

		final List<DTOSchueler> result = repository.getListByStatusAndSchuljahresabschnitt(idAbschnitt, statusIds);

		assertThat(result).hasSize(2).containsExactlyInAnyOrder(testSchueler1, testSchueler2);
		verify(conn).queryList(query, DTOSchueler.class, idAbschnitt, statusIds, false);
	}

	@Test
	@DisplayName("Test: getListByStatusAndSchuljahresabschnitt gibt bei fehlenden Status-IDs ohne DB-Zugriff eine leere Liste zurück.")
	void testGetListByStatusAndSchuljahresabschnittEmptyStatus() {
		final List<DTOSchueler> result = repository.getListByStatusAndSchuljahresabschnitt(42L, List.of());
		assertThat(result).isEmpty();
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: getMapByStatusAndSchuljahresabschnitt liefert eine Map der Schüler mit einer der angegebenen Status-IDs und dem angegebenen Schuljahresabschnitt indiziert nach den Schüler-IDs")
	void testGetMapByStatusAndSchuljahresabschnitt() {
		final String query = "SELECT e FROM DTOSchueler e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.idStatus IN ?2 AND e.hatLoeschvermerk = ?3";
		final long idAbschnitt = 42L;
		final List<Long> statusIds = List.of(2L);

		when(conn.queryList(query, DTOSchueler.class, idAbschnitt, statusIds, false))
				.thenReturn(List.of(testSchueler1));

		final Map<Long, DTOSchueler> result = repository.getMapByStatusAndSchuljahresabschnitt(idAbschnitt, statusIds);

		assertThat(result)
				.hasSize(1)
				.containsEntry(testSchueler1.ID, testSchueler1);
	}


	@Test
	@DisplayName("Test: getListNichtGeloescht liefert ohne nurAktive alle Schüler ohne Löschvermerk.")
	void testGetListNichtGeloescht() {
		final String query = "SELECT e FROM DTOSchueler e WHERE (e.hatLoeschvermerk IS NULL OR e.hatLoeschvermerk = false)";

		when(conn.queryList(query, DTOSchueler.class)).thenReturn(List.of(testSchueler1, testSchueler2));

		final List<DTOSchueler> result = repository.getListNichtGeloescht(false);

		assertThat(result).hasSize(2).containsExactlyInAnyOrder(testSchueler1, testSchueler2);
		verify(conn).queryList(query, DTOSchueler.class);
	}

	@Test
	@DisplayName("Test: getListNichtGeloescht liefert mit nurAktive zusätzlich nur Schüler mit dem Status AKTIV.")
	void testGetListNichtGeloeschtNurAktive() {
		final String query = "SELECT e FROM DTOSchueler e WHERE (e.hatLoeschvermerk IS NULL OR e.hatLoeschvermerk = false) AND e.idStatus = ?1";
		final long idStatus = SchuelerStatus.AKTIV.historie().getLast().id;

		when(conn.queryList(query, DTOSchueler.class, idStatus)).thenReturn(List.of(testSchueler1));

		final List<DTOSchueler> result = repository.getListNichtGeloescht(true);

		assertThat(result).containsExactly(testSchueler1);
		verify(conn).queryList(query, DTOSchueler.class, idStatus);
	}

	@Test
	@DisplayName("Test: getListNichtGeloescht liefert eine leere Liste, wenn keine Schüler gefunden werden.")
	void testGetListNichtGeloeschtLeer() {
		when(conn.queryList(anyString(), eq(DTOSchueler.class))).thenReturn(List.of());

		assertThat(repository.getListNichtGeloescht(false)).isEmpty();
	}

	@Test
	@DisplayName("Test: Prüfe, ob die ID korrekt gesetzt wird.")
	void testCreate() {
		final DTOSchueler neu = new DTOSchueler(1L, "Fake-GU-ID 1", 0, false);
		final long neueId = 999L;

		when(conn.transactionGetNextID(DTOSchueler.class)).thenReturn(neueId);
		when(conn.transactionPersist(neu)).thenReturn(true);

		final DTOSchueler result = repository.create(neu);

		assertEquals(neueId, result.ID);
		verify(conn).transactionGetNextID(DTOSchueler.class);
		verify(conn).transactionPersist(neu);
	}

	@Test
	@DisplayName("Test: Prüfe, ob getAllIds die IDs aller Schüler über die Datenbank-Verbindung bestimmt.")
	void testGetAllIds() {
		when(conn.queryList("SELECT e.ID FROM DTOSchueler e ORDER BY e.ID", Long.class)).thenReturn(List.of(1L, 2L, 3L));

		assertThat(repository.getAllIds()).containsExactly(1L, 2L, 3L);
	}

	@Test
	@DisplayName("Test: Prüfe, ob existsById true liefert, wenn der Schüler existiert.")
	void testExistsByIdFound() {
		when(conn.existsBy(DTOSchueler.QUERY_BY_ID, DTOSchueler.class, 1L)).thenReturn(true);

		assertThat(repository.existsById(1L)).isTrue();
	}

	@Test
	@DisplayName("Test: Prüfe, ob existsById false liefert, wenn der Schüler nicht existiert.")
	void testExistsByIdNotFound() {
		when(conn.existsBy(DTOSchueler.QUERY_BY_ID, DTOSchueler.class, 1L)).thenReturn(false);

		assertThat(repository.existsById(1L)).isFalse();
	}

	private static final String QUERY_DUPLICATE = "SELECT e FROM DTOSchueler e WHERE LOWER(TRIM(e.Nachname)) = ?1 "
			+ "AND (LOWER(TRIM(e.AlleVornamen)) = ?2 OR ((e.AlleVornamen IS NULL OR TRIM(e.AlleVornamen) = '') AND LOWER(TRIM(e.Vorname)) = ?2)) "
			+ "AND e.Geburtsdatum = ?3";

	@Test
	@DisplayName("Test: findByNachnameAndVornamenAndGeburtsdatum liefert die Treffer und übergibt normalisierte Parameter.")
	void findByNachnameAndVornamenAndGeburtsdatum_hit_returnsSchuelerWithNormalizedParameters() {
		when(conn.queryList(QUERY_DUPLICATE, DTOSchueler.class, "müller", "anna maria", "2019-11-17"))
				.thenReturn(List.of(testSchueler1, testSchueler2));

		final List<DTOSchueler> result = repository.findByNachnameAndVornamenAndGeburtsdatum("  MÜLLER ", " ANNA Maria ", "2019-11-17");

		assertThat(result).containsExactly(testSchueler1, testSchueler2);
		verify(conn).queryList(QUERY_DUPLICATE, DTOSchueler.class, "müller", "anna maria", "2019-11-17");
	}

	@Test
	@DisplayName("Test: findByNachnameAndVornamenAndGeburtsdatum liefert eine leere Liste, wenn kein Schüler passt.")
	void findByNachnameAndVornamenAndGeburtsdatum_noHit_returnsEmptyList() {
		when(conn.queryList(QUERY_DUPLICATE, DTOSchueler.class, "meier", "anna", "2019-11-17")).thenReturn(List.of());

		final List<DTOSchueler> result = repository.findByNachnameAndVornamenAndGeburtsdatum("Meier", "Anna", "2019-11-17");

		assertThat(result).isEmpty();
		verify(conn).queryList(QUERY_DUPLICATE, DTOSchueler.class, "meier", "anna", "2019-11-17");
	}

	@Test
	@DisplayName("Test: findByNachnameAndVornamenAndGeburtsdatum liefert ohne Abfrage eine leere Liste, wenn die Vornamen fehlen.")
	void findByNachnameAndVornamenAndGeburtsdatum_blankVornamen_returnsEmptyListWithoutQuery() {
		assertThat(repository.findByNachnameAndVornamenAndGeburtsdatum("Müller", null, "2019-11-17")).isEmpty();
		assertThat(repository.findByNachnameAndVornamenAndGeburtsdatum("Müller", "  ", "2019-11-17")).isEmpty();

		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: findByNachnameAndVornamenAndGeburtsdatum liefert ohne Abfrage eine leere Liste, wenn der Nachname fehlt.")
	void findByNachnameAndVornamenAndGeburtsdatum_blankNachname_returnsEmptyListWithoutQuery() {
		assertThat(repository.findByNachnameAndVornamenAndGeburtsdatum(null, "Anna", "2019-11-17")).isEmpty();
		assertThat(repository.findByNachnameAndVornamenAndGeburtsdatum("  ", "Anna", "2019-11-17")).isEmpty();

		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: findByNachnameAndVornamenAndGeburtsdatum liefert ohne Abfrage eine leere Liste, wenn das Geburtsdatum fehlt.")
	void findByNachnameAndVornamenAndGeburtsdatum_missingGeburtsdatum_returnsEmptyListWithoutQuery() {
		assertThat(repository.findByNachnameAndVornamenAndGeburtsdatum("Müller", "Anna", null)).isEmpty();

		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: existsByIdsWithoutLoeschvermerk liefert mit einer Abfrage nur die IDs vorhandener Schüler ohne Löschvermerk, "
			+ "ohne die Schüler zu laden.")
	void testExistsByIdsWithoutLoeschvermerk() {
		final var ids = List.of(1L, 2L, 999L);
		when(conn.queryList("SELECT e.ID FROM DTOSchueler e WHERE e.ID IN ?1 AND (e.hatLoeschvermerk IS NULL OR e.hatLoeschvermerk = false)",
				Long.class, ids)).thenReturn(List.of(1L, 2L));

		assertThat(repository.existsByIdsWithoutLoeschvermerk(ids)).containsExactlyInAnyOrder(1L, 2L);
	}

	@Test
	@DisplayName("Test: existsByIdsWithoutLoeschvermerk führt bei null oder einer leeren Liste keine Abfrage aus.")
	void testExistsByIdsWithoutLoeschvermerkEmpty() {
		assertThat(repository.existsByIdsWithoutLoeschvermerk(null)).isEmpty();
		assertThat(repository.existsByIdsWithoutLoeschvermerk(List.of())).isEmpty();

		verifyNoInteractions(conn);
	}
}
