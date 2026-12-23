package de.svws_nrw.repo.schueler.lernabschnitt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLernabschnittsdaten;

@ExtendWith(MockitoExtension.class)
class SchuelerLernabschnittRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private SchuelerLernabschnittRepositoryImpl repository;

	private final DTOSchuelerLernabschnittsdaten testSchuelerLernabschnitt1 = getTestLernabschnitt1();

	private static DTOSchuelerLernabschnittsdaten getTestLernabschnitt1() {
		final var testLernabschnitt = new DTOSchuelerLernabschnittsdaten(10L, 100L, 42L, false, false, 1L);
		testLernabschnitt.Klassen_ID = 1L;
		testLernabschnitt.WechselNr = 0;
		return testLernabschnitt;
	}

	private final DTOSchuelerLernabschnittsdaten testSchuelerLernabschnitt2 = getTestLernabschnitt2();

	private static DTOSchuelerLernabschnittsdaten getTestLernabschnitt2() {
		final var testLernabschnitt = new DTOSchuelerLernabschnittsdaten(11L, 101L, 42L, false, false, 1L);
		testLernabschnitt.Klassen_ID = 1L;
		testLernabschnitt.WechselNr = 0;
		return testLernabschnitt;
	}

	private final DTOSchuelerLernabschnittsdaten testSchuelerLernabschnitt3 = getTestLernabschnitt3();

	private static DTOSchuelerLernabschnittsdaten getTestLernabschnitt3() {
		final var testLernabschnitt = new DTOSchuelerLernabschnittsdaten(12L, 102L, 42L, false, false, 1L);
		testLernabschnitt.Klassen_ID = 2L;
		testLernabschnitt.WechselNr = 0;
		return testLernabschnitt;
	}


	@Test
	@DisplayName("existsById | Liefert true, wenn Lernabschnittsdaten mit der ID existieren")
	void existsById_vorhanden() {
		when(conn.existsBy(DTOSchuelerLernabschnittsdaten.QUERY_BY_ID, DTOSchuelerLernabschnittsdaten.class, 10L)).thenReturn(true);

		assertTrue(repository.existsById(10L));
	}

	@Test
	@DisplayName("existsById | Liefert false, wenn keine Lernabschnittsdaten mit der ID existieren")
	void existsById_nichtVorhanden() {
		when(conn.existsBy(DTOSchuelerLernabschnittsdaten.QUERY_BY_ID, DTOSchuelerLernabschnittsdaten.class, 99L)).thenReturn(false);

		assertFalse(repository.existsById(99L));
	}

	@Test
	@DisplayName("Test: Prüfe, ob getMapKlassenSchueler die Schüler-IDs anhand der Lernabschnittsdaten korrekt nach Klassen-IDs gruppiert.")
	void testGetMapKlassenSchueler() {
		final List<Long> idsKlassen = Arrays.asList(1L, 2L);

		when(conn.queryList(DTOSchuelerLernabschnittsdaten.QUERY_LIST_BY_KLASSEN_ID, DTOSchuelerLernabschnittsdaten.class, idsKlassen))
				.thenReturn(Arrays.asList(testSchuelerLernabschnitt1, testSchuelerLernabschnitt2, testSchuelerLernabschnitt3));

		final Map<Long, List<Long>> result = repository.getMapKlassenSchueler(idsKlassen);

		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals(2, result.get(1L).size());
		assertTrue(result.get(1L).contains(testSchuelerLernabschnitt1.Schueler_ID));
		assertEquals(testSchuelerLernabschnitt3.Schueler_ID, result.get(2L).get(0));
	}

	@Test
	@DisplayName("Test: Prüfe, ob getMapKlassenSchuelerAktuell nur Lernabschnitte mit WechselNr = 0 abfragt und die Schüler-IDs nach Klassen-IDs gruppiert.")
	void testGetMapKlassenSchuelerAktuell() {
		final List<Long> idsKlassen = Arrays.asList(1L, 2L);
		final String query = "SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Klassen_ID IN ?1 AND e.WechselNr = 0";

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idsKlassen))
				.thenReturn(Arrays.asList(testSchuelerLernabschnitt1, testSchuelerLernabschnitt2, testSchuelerLernabschnitt1, testSchuelerLernabschnitt3));

		final Map<Long, List<Long>> result = repository.getMapKlassenSchuelerAktuell(idsKlassen);

		assertEquals(2, result.size());
		assertEquals(List.of(testSchuelerLernabschnitt1.Schueler_ID, testSchuelerLernabschnitt2.Schueler_ID), result.get(1L));
		assertEquals(List.of(testSchuelerLernabschnitt3.Schueler_ID), result.get(2L));
		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idsKlassen);
	}

	@Test
	@DisplayName("Test: Prüfe, ob getMapKlassenSchuelerAktuell bei null oder einer leeren Liste eine leere Map ohne DB-Interaktion zurückgibt.")
	void testGetMapKlassenSchuelerAktuellEmptyInputs() {
		assertTrue(repository.getMapKlassenSchuelerAktuell(null).isEmpty());
		assertTrue(repository.getMapKlassenSchuelerAktuell(Collections.emptyList()).isEmpty());
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("findListAktuellNichtGeloeschtByKlassen | Liefert die aktuellen Lernabschnitte der Klassen im Abschnitt ohne Schüler mit Löschvermerk")
	void findListAktuellNichtGeloeschtByKlassen() {
		final List<Long> idsKlassen = Arrays.asList(1L, 2L);
		final ArgumentCaptor<String> query = ArgumentCaptor.forClass(String.class);
		when(conn.queryList(query.capture(), eq(DTOSchuelerLernabschnittsdaten.class), eq(idsKlassen), eq(42L)))
				.thenReturn(List.of(testSchuelerLernabschnitt1, testSchuelerLernabschnitt3));

		assertEquals(List.of(testSchuelerLernabschnitt1, testSchuelerLernabschnitt3), repository.findListAktuellNichtGeloeschtByKlassen(idsKlassen, 42L));
		assertTrue(query.getValue().contains("s.hatLoeschvermerk IS NULL OR s.hatLoeschvermerk = false"));
		assertTrue(query.getValue().contains("l.WechselNr = 0"));
		assertTrue(query.getValue().contains("l.Schuljahresabschnitts_ID = ?2"));
	}

	@Test
	@DisplayName("findListAktuellNichtGeloeschtByKlassen | Liefert bei null oder einer leeren Liste eine leere Liste ohne DB-Interaktion")
	void findListAktuellNichtGeloeschtByKlassen_leer() {
		assertTrue(repository.findListAktuellNichtGeloeschtByKlassen(null, 42L).isEmpty());
		assertTrue(repository.findListAktuellNichtGeloeschtByKlassen(Collections.emptyList(), 42L).isEmpty());
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: Prüfe, ob getMapAnzahlSchuelerAktuell die Anzahl der nicht gelöschten Schüler je Klasse aus den Zeilen der Abfrage bestimmt.")
	void testGetMapAnzahlSchuelerAktuell() {
		final List<Long> idsKlassen = Arrays.asList(1L, 2L, 3L);
		final String query = "SELECT l.Klassen_ID, COUNT(DISTINCT l.Schueler_ID) FROM DTOSchuelerLernabschnittsdaten l, DTOSchueler s "
				+ "WHERE l.Klassen_ID IN ?1 AND l.WechselNr = 0 AND s.ID = l.Schueler_ID "
				+ "AND (s.hatLoeschvermerk IS NULL OR s.hatLoeschvermerk = false) GROUP BY l.Klassen_ID";

		when(conn.queryList(query, Object[].class, idsKlassen)).thenReturn(List.of(new Object[] { 1L, 3L }, new Object[] { 2L, 1L }));

		final Map<Long, Long> result = repository.getMapAnzahlSchuelerAktuell(idsKlassen);

		assertEquals(Map.of(1L, 3L, 2L, 1L), result);
		verify(conn).queryList(query, Object[].class, idsKlassen);
	}

	@Test
	@DisplayName("Test: Prüfe, ob getMapAnzahlSchuelerAktuell bei null oder einer leeren Liste eine leere Map ohne DB-Interaktion zurückgibt.")
	void testGetMapAnzahlSchuelerAktuellEmptyInputs() {
		assertTrue(repository.getMapAnzahlSchuelerAktuell(null).isEmpty());
		assertTrue(repository.getMapAnzahlSchuelerAktuell(Collections.emptyList()).isEmpty());
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: getMapBySchuelerIDsAndSchuljahreabschnitt nutzt korrekte JPQL-Parameter.")
	void testGetMapBySchuelerIDsAndSchuljahreabschnitt() {
		final List<Long> idsSchueler = Arrays.asList(100L);
		final long idAbschnitt = 42L;
		final String query =
				"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 AND e.WechselNr = ?2 AND e.Schuljahresabschnitts_ID = ?3";

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0, idAbschnitt)).thenReturn(List.of(testSchuelerLernabschnitt1));

		final Map<Long, DTOSchuelerLernabschnittsdaten> result = repository.getMapBySchuelerIDsAndSchuljahreabschnitt(idsSchueler, idAbschnitt);

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(testSchuelerLernabschnitt1, result.get(testSchuelerLernabschnitt1.Schueler_ID));

		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0, idAbschnitt);
	}

	@Test
	@DisplayName("Test: Prüfe, ob getMapKlassenSchueler bei null oder einer leeren Liste eine leere Map ohne DB-Interaktion zurückgibt.")
	void testGetMapKlassenSchuelerEmptyInputs() {
		assertTrue(repository.getMapKlassenSchueler(null).isEmpty());
		assertTrue(repository.getMapKlassenSchueler(Collections.emptyList()).isEmpty());
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: Prüfe, ob getMapBySchuelerIDsAndSchuljahreabschnitt bei null oder einer leeren Liste eine leere Map ohne DB-Interaktion zurückgibt.")
	void testGetMapBySchuelerIDsAndSchuljahreabschnittEmptyInputs() {
		assertTrue(repository.getMapBySchuelerIDsAndSchuljahreabschnitt(null, 42L).isEmpty());
		assertTrue(repository.getMapBySchuelerIDsAndSchuljahreabschnitt(Collections.emptyList(), 42L).isEmpty());
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: Prüfe, ob getMapBySchuelerIDsAndSchuljahreabschnitt bei nicht-leerem Input und leerem DB-Ergebnis eine leere Map liefert.")
	void testGetMapBySchuelerIDsAndSchuljahreabschnitt_EmptyDbResult() {
		final List<Long> idsSchueler = Arrays.asList(100L, 101L);
		final long idAbschnitt = 42L;
		final String query =
				"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 AND e.WechselNr = ?2 AND e.Schuljahresabschnitts_ID = ?3";

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0, idAbschnitt)).thenReturn(Collections.emptyList());

		final Map<Long, DTOSchuelerLernabschnittsdaten> result = repository.getMapBySchuelerIDsAndSchuljahreabschnitt(idsSchueler, idAbschnitt);

		assertNotNull(result);
		assertTrue(result.isEmpty());
		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0, idAbschnitt);
	}

	@Test
	@DisplayName("Test: Prüfe, ob getMapByLernabschnittIDAndSchuljahreabschnitt bei nicht-leerem Input und leerem DB-Ergebnis eine leere Map liefert.")
	void testGetMapByLernabschnittIDAndSchuljahreabschnitt_EmptyDbResult() {
		final List<Long> idsSchueler = Arrays.asList(100L, 101L);
		final long idAbschnitt = 42L;
		final String query =
				"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 AND e.WechselNr = ?2 AND e.Schuljahresabschnitts_ID = ?3";

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0, idAbschnitt)).thenReturn(Collections.emptyList());

		final Map<Long, DTOSchuelerLernabschnittsdaten> result = repository.getMapByLernabschnittIDAndSchuljahreabschnitt(idsSchueler, idAbschnitt);

		assertNotNull(result);
		assertTrue(result.isEmpty());
		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0, idAbschnitt);
	}


	@Test
	@DisplayName("Test: Prüfe, ob die ID korrekt gesetzt wird.")
	void testCreate() {
		final DTOSchuelerLernabschnittsdaten neu = new DTOSchuelerLernabschnittsdaten(10L, 100L, 42L, false, false, 1L);
		final long neueId = 999L;

		when(conn.transactionGetNextID(DTOSchuelerLernabschnittsdaten.class)).thenReturn(neueId);
		when(conn.transactionPersist(neu)).thenReturn(true);

		final DTOSchuelerLernabschnittsdaten result = repository.create(neu);

		assertEquals(neueId, result.ID);
		verify(conn).transactionGetNextID(DTOSchuelerLernabschnittsdaten.class);
		verify(conn).transactionPersist(neu);
	}

	@Test
	@DisplayName("Test: prüfe, ob getMapByLernabschnittID(ids) bei leerem Input eine leere Map und sonst ein Mapping nach Lernabschnitts-ID liefert.")
	void testGetMapByLernabschnittID() {
		// Fall: null oder leere IDs -> leere Map ohne DB-Interaktion
		assertTrue(repository.getMapByLernabschnittID(null).isEmpty());
		assertTrue(repository.getMapByLernabschnittID(Collections.emptyList()).isEmpty());
		verifyNoInteractions(conn);

		// Fall: IDs vorhanden -> Mapping nach Lernabschnitts-ID
		final List<Long> idsSchueler = Arrays.asList(100L, 101L);
		final String query = "SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 AND e.WechselNr = ?2";

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0))
				.thenReturn(List.of(testSchuelerLernabschnitt1, testSchuelerLernabschnitt2));

		final Map<Long, DTOSchuelerLernabschnittsdaten> result = repository.getMapByLernabschnittID(idsSchueler);

		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals(testSchuelerLernabschnitt1, result.get(testSchuelerLernabschnitt1.ID));
		assertEquals(testSchuelerLernabschnitt2, result.get(testSchuelerLernabschnitt2.ID));
		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0);
	}

	@Test
	@DisplayName("Test: pruft, ob getMapByLernabschnittID(ids) bei nicht-leerem Input und leerem DB-Ergebnis eine leere Map liefert.")
	void testGetMapByLernabschnittID_EmptyDbResult() {
		final List<Long> idsSchueler = Arrays.asList(100L, 101L);
		final String query = "SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 AND e.WechselNr = ?2";

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0)).thenReturn(Collections.emptyList());

		final Map<Long, DTOSchuelerLernabschnittsdaten> result = repository.getMapByLernabschnittID(idsSchueler);

		assertNotNull(result);
		assertTrue(result.isEmpty());
		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler, 0);
	}

	@Test
	@DisplayName("Test: prüft, ob getMapAllLernabschnittIDsBySchuelerIDs bei null/leer eine leere Map ohne DB-Interaktion zurück gibt.")
	void testGetMapAllLernabschnittIDsBySchuelerIDsEmptyInputs() {
		assertTrue(repository.getMapAllLernabschnittIDsBySchuelerIDs(null).isEmpty());
		assertTrue(repository.getMapAllLernabschnittIDsBySchuelerIDs(Collections.emptyList()).isEmpty());
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: prüft, ob getMapAllLernabschnittIDsBySchuelerIDs Lernabschnitts-IDs korrekt nach Schüler-IDs gruppiert.")
	void testGetMapAllLernabschnittIDsBySchuelerIDs() {
		final List<Long> idsSchueler = Arrays.asList(100L, 101L);
		final String query = "SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1";
		final DTOSchuelerLernabschnittsdaten d4 = new DTOSchuelerLernabschnittsdaten(13L, 100L, 43L, false, false, 1L);
		d4.WechselNr = 1;

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler))
				.thenReturn(List.of(testSchuelerLernabschnitt1, testSchuelerLernabschnitt2, d4));

		final Map<Long, List<Long>> result = repository.getMapAllLernabschnittIDsBySchuelerIDs(idsSchueler);

		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals(List.of(10L, 13L), result.get(100L));
		assertEquals(List.of(11L), result.get(101L));
		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler);
	}

	@Test
	@DisplayName("Test: prüft, ob getMapAllLernabschnittIDsBySchuelerIDs bei nicht-leerem Input und leerem DB-Ergebnis eine leere Map liefert.")
	void testGetMapAllLernabschnittIDsBySchuelerIDsEmptyDbResult() {
		final List<Long> idsSchueler = Arrays.asList(100L, 101L);
		final String query = "SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1";

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler)).thenReturn(Collections.emptyList());

		final Map<Long, List<Long>> result = repository.getMapAllLernabschnittIDsBySchuelerIDs(idsSchueler);

		assertNotNull(result);
		assertTrue(result.isEmpty());
		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler);
	}

	@Test
	@DisplayName("Test: findListBySchuelerAndSchuljahresabschnitt liefert alle Lernabschnitte inkl. Wechsel in der Reihenfolge der DB.")
	void testFindListBySchuelerAndSchuljahresabschnitt() {
		final long idSchueler = testSchuelerLernabschnitt1.Schueler_ID;
		final long idSchuljahresabschnitt = testSchuelerLernabschnitt1.Schuljahresabschnitts_ID;
		final var lernabschnittVorWechsel = new DTOSchuelerLernabschnittsdaten(9L, idSchueler, idSchuljahresabschnitt, false, false, 1L);
		lernabschnittVorWechsel.WechselNr = 1;
		final String query =
				"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID = ?1 AND e.Schuljahresabschnitts_ID = ?2 ORDER BY e.ID";

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idSchueler, idSchuljahresabschnitt))
				.thenReturn(List.of(lernabschnittVorWechsel, testSchuelerLernabschnitt1));

		final List<DTOSchuelerLernabschnittsdaten> result = repository.findListBySchuelerAndSchuljahresabschnitt(idSchueler, idSchuljahresabschnitt);

		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals(lernabschnittVorWechsel, result.get(0));
		assertEquals(testSchuelerLernabschnitt1, result.get(1));

		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idSchueler, idSchuljahresabschnitt);
	}

	@Test
	@DisplayName("Test: findListBySchuelerAndSchuljahresabschnitt liefert bei leerem DB-Ergebnis eine leere Liste.")
	void testFindListBySchuelerAndSchuljahresabschnitt_EmptyDbResult() {
		final long idSchueler = 999L;
		final long idSchuljahresabschnitt = 42L;
		final String query =
				"SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID = ?1 AND e.Schuljahresabschnitts_ID = ?2 ORDER BY e.ID";

		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idSchueler, idSchuljahresabschnitt)).thenReturn(Collections.emptyList());

		final List<DTOSchuelerLernabschnittsdaten> result = repository.findListBySchuelerAndSchuljahresabschnitt(idSchueler, idSchuljahresabschnitt);

		assertNotNull(result);
		assertTrue(result.isEmpty());
		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idSchueler, idSchuljahresabschnitt);
	}

	@Test
	@DisplayName("Test: findListBySchuelerIDs liefert bei null/leer eine leere Liste ohne DB-Interaktion.")
	void testFindListBySchuelerIDsEmptyInputs() {
		assertTrue(repository.findListBySchuelerIDs(null).isEmpty());
		assertTrue(repository.findListBySchuelerIDs(Collections.emptyList()).isEmpty());
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: findListBySchuelerIDs liefert alle Lernabschnitte der Schüler in der Reihenfolge der DB.")
	void testFindListBySchuelerIDs() {
		final List<Long> idsSchueler = Arrays.asList(100L, 101L);
		final String query = "SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schueler_ID IN ?1 "
				+ "ORDER BY e.Schueler_ID, e.Schuljahresabschnitts_ID, e.WechselNr";
		when(conn.queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler))
				.thenReturn(List.of(testSchuelerLernabschnitt1, testSchuelerLernabschnitt2));

		final List<DTOSchuelerLernabschnittsdaten> result = repository.findListBySchuelerIDs(idsSchueler);

		assertEquals(List.of(testSchuelerLernabschnitt1, testSchuelerLernabschnitt2), result);
		verify(conn).queryList(query, DTOSchuelerLernabschnittsdaten.class, idsSchueler);
	}

	@Test
	@DisplayName("update…ByKlassen | Werte werden mit je einer Anfrage in die aktuellen Lernabschnitte aller Klassen übernommen")
	void updateByKlassen() {
		final List<Long> ids = List.of(1L, 2L);
		final String update = "UPDATE DTOSchuelerLernabschnittsdaten e SET ";
		final String where = " WHERE e.Klassen_ID IN ?2 AND e.WechselNr = 0";

		repository.updateJahrgangByKlassen(ids, 5L, "06");
		repository.updateSchulgliederungByKlassen(ids, "A01");
		repository.updateFachklasseByKlassen(ids, null);
		repository.updateKlassenartByKlassen(ids, "RK");
		repository.updateOrganisationsformByKlassen(ids, "V");
		repository.updateReformpaedagogikByKlassen(ids, true);
		repository.updatePruefungsordnungByKlassen(ids, "GY/APO-SI05/5-10");

		verify(conn).transactionExecuteUpdateOrThrow(update + "e.Jahrgang_ID = ?1, e.ASDJahrgang = ?2 WHERE e.Klassen_ID IN ?3 AND e.WechselNr = 0", 5L, "06", ids);
		verify(conn).transactionExecuteUpdateOrThrow(update + "e.Schulgliederung = ?1" + where, "A01", ids);
		verify(conn).transactionExecuteUpdateOrThrow(update + "e.Fachklasse_ID = ?1" + where, null, ids);
		verify(conn).transactionExecuteUpdateOrThrow(update + "e.Klassenart = ?1" + where, "RK", ids);
		verify(conn).transactionExecuteUpdateOrThrow(update + "e.OrgFormKrz = ?1" + where, "V", ids);
		verify(conn).transactionExecuteUpdateOrThrow(update + "e.RefPaed = ?1" + where, true, ids);
		verify(conn).transactionExecuteUpdateOrThrow(update + "e.PruefOrdnung = ?1" + where, "GY/APO-SI05/5-10", ids);
	}

	@Test
	@DisplayName("update…ByKlassen | Ohne Klassen werden keine Anfragen ausgeführt")
	void updateByKlassen_leer() {
		repository.updateJahrgangByKlassen(List.of(), 5L, "06");
		repository.updateSchulgliederungByKlassen(List.of(), "A01");
		repository.updateFachklasseByKlassen(List.of(), 100L);
		repository.updateKlassenartByKlassen(List.of(), "RK");
		repository.updateOrganisationsformByKlassen(List.of(), "V");
		repository.updateReformpaedagogikByKlassen(List.of(), true);
		repository.updatePruefungsordnungByKlassen(List.of(), "GY/APO-SI05/5-10");

		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: findListCurrentBySchuljahresabschnitt bestimmt die aktuellen Lernabschnitte aller Schüler im Schuljahresabschnitt.")
	void testFindListCurrentBySchuljahresabschnitt() {
		when(conn.queryList("SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.WechselNr = 0",
				DTOSchuelerLernabschnittsdaten.class, 42L)).thenReturn(List.of(testSchuelerLernabschnitt1, testSchuelerLernabschnitt2));

		assertEquals(List.of(testSchuelerLernabschnitt1, testSchuelerLernabschnitt2), repository.findListCurrentBySchuljahresabschnitt(42L));
	}

	@Test
	@DisplayName("Test: findListCurrentByJahrgaengeOrKurse bestimmt die aktuellen Lernabschnitte der Jahrgänge und der Schüler der Kurse mit einer Abfrage.")
	void testFindListCurrentByJahrgaengeOrKurse() {
		// Fall: Keine Jahrgänge oder keine Kurse übergeben
		assertTrue(repository.findListCurrentByJahrgaengeOrKurse(42L, Collections.emptyList(), List.of(7L)).isEmpty());
		assertTrue(repository.findListCurrentByJahrgaengeOrKurse(42L, List.of(3L), Collections.emptyList()).isEmpty());
		verifyNoInteractions(conn);

		// Fall: Jahrgänge und Kurse übergeben, Schüler der Kurse werden über die Leistungsdaten ergänzt
		final List<Long> idsJahrgaenge = List.of(3L, 4L);
		final List<Long> idsKurse = List.of(7L, 8L);
		when(conn.queryList("SELECT e FROM DTOSchuelerLernabschnittsdaten e WHERE e.Schuljahresabschnitts_ID = ?1 AND e.WechselNr = 0"
				+ " AND (e.Jahrgang_ID IN ?2 OR e.ID IN (SELECT l.Abschnitt_ID FROM DTOSchuelerLeistungsdaten l WHERE l.Kurs_ID IN ?3))",
				DTOSchuelerLernabschnittsdaten.class, 42L, idsJahrgaenge, idsKurse)).thenReturn(List.of(testSchuelerLernabschnitt1));

		assertEquals(List.of(testSchuelerLernabschnitt1), repository.findListCurrentByJahrgaengeOrKurse(42L, idsJahrgaenge, idsKurse));
	}

}
