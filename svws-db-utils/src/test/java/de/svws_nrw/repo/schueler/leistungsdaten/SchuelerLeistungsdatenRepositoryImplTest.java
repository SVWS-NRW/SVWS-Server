package de.svws_nrw.repo.schueler.leistungsdaten;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.endsWith;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.adt.map.HashMap2D;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;

@ExtendWith(MockitoExtension.class)
class SchuelerLeistungsdatenRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private SchuelerLeistungsdatenRepositoryImpl repository;

	@Test
	@DisplayName("Test: Erstelle einen neuen Eintrag und prüfe die Zuweisung der neuen ID.")
	void testCreate() {
		final long idAlt = -1L;
		final long idAbschnitt = 4711L;
		final long idFach = 77L;
		final DTOSchuelerLeistungsdaten neu = new DTOSchuelerLeistungsdaten(idAlt, idAbschnitt, idFach);

		final long idNeu = 42L;

		when(conn.transactionGetNextID(DTOSchuelerLeistungsdaten.class)).thenReturn(idNeu);
		when(conn.transactionPersist(neu)).thenReturn(true);

		final DTOSchuelerLeistungsdaten result = repository.create(neu);

		assertNotNull(result);
		assertEquals(idNeu, result.ID, "Die ID wurde nicht korrekt gesetzt.");
		verify(conn).transactionGetNextID(DTOSchuelerLeistungsdaten.class);
		verify(conn).transactionPersist(neu);
	}

	@Test
	@DisplayName("Test: Der Konstruktor setzt die ID-Zugriffe (getId/setId) korrekt auf das ID-Feld.")
	void testConstructorAndIdAccess() {
		// Teste getId indirekt via getMap()
		final DTOSchuelerLeistungsdaten k = new DTOSchuelerLeistungsdaten(999L, 24L, 42L);
		when(conn.queryAll(DTOSchuelerLeistungsdaten.class)).thenReturn(List.of(k));
		assertThat(repository.getMap()).containsEntry(999L, k);

		// Teste setId über die create-Methode
		when(conn.transactionGetNextID(DTOSchuelerLeistungsdaten.class)).thenReturn(1000L);
		when(conn.transactionPersist(k)).thenReturn(true);
		repository.create(k);
		assertThat(k.ID).isEqualTo(1000L);
	}


	@Test
	@DisplayName("Test: findListByLernabschnitt(ids) bestimmt die Liste der Leistungsdaten für Lernabschnitte.")
	void testFindListByLernabschnitt() {
		// Fall: Keine Lernabschnitt-IDs übergeben
		assertThat(repository.findListByLernabschnitt(Collections.emptyList())).isEmpty();
		verifyNoInteractions(conn);

		// Fall: Es gibt Lernabschnitt-IDs und ein Datensatz wird gefunden
		final Collection<Long> abschnittIds = List.of(1L, 2L);
		final DTOSchuelerLeistungsdaten d1 = new DTOSchuelerLeistungsdaten(100L, 1L, 42L);

		when(conn.queryList(DTOSchuelerLeistungsdaten.QUERY_LIST_BY_ABSCHNITT_ID, DTOSchuelerLeistungsdaten.class, abschnittIds))
				.thenReturn(List.of(d1));

		final List<DTOSchuelerLeistungsdaten> result = repository.findListByLernabschnitt(abschnittIds);

		assertThat(result).containsExactly(d1);
	}

	@Test
	@DisplayName("Test: findListBySchuljahresabschnittAndLehrer(abschnitt, lehrerIds) bestimmt die Leistungsdaten mit Lehrkraft als Fachlehrer oder Zusatzkraft.")
	void testFindListBySchuljahresabschnittAndLehrer() {
		// Fall: Keine Lehrer-IDs übergeben
		assertThat(repository.findListBySchuljahresabschnittAndLehrer(3L, Collections.emptyList())).isEmpty();
		verifyNoInteractions(conn);

		// Fall: Lehrer-IDs übergeben, gesucht wird über die Lernabschnitte mit Wechselnummer 0 des Schuljahresabschnitts
		final Collection<Long> idsLehrer = List.of(5L, 6L);
		final DTOSchuelerLeistungsdaten d1 = new DTOSchuelerLeistungsdaten(100L, 1L, 42L);
		d1.Fachlehrer_ID = 5L;
		final DTOSchuelerLeistungsdaten d2 = new DTOSchuelerLeistungsdaten(101L, 1L, 43L);
		d2.Zusatzkraft_ID = 6L;
		final String expectedQuery = "SELECT e FROM DTOSchuelerLeistungsdaten e, DTOSchuelerLernabschnittsdaten a WHERE e.Abschnitt_ID = a.ID"
				+ " AND a.Schuljahresabschnitts_ID = ?1 AND a.WechselNr = 0 AND (e.Fachlehrer_ID IN ?2 OR e.Zusatzkraft_ID IN ?2)";
		when(conn.queryList(expectedQuery, DTOSchuelerLeistungsdaten.class, 3L, idsLehrer)).thenReturn(List.of(d1, d2));

		assertThat(repository.findListBySchuljahresabschnittAndLehrer(3L, idsLehrer)).containsExactly(d1, d2);
	}

	@Test
	@DisplayName("Test: findListByLernabschnittAndFachlehrer(ids, lehrerIds) bestimmt die Liste der Leistungsdaten für Lernabschnitte.")
	void testFindListByLernabschnittAndFachlehrer() {
		// Fälle: Liste der Lernabschnitt-IDs oder der Fachlehrer-IDs leer
		assertThat(repository.findListByLernabschnittAndFachlehrer(Collections.emptyList(), List.of(1L))).isEmpty();
		assertThat(repository.findListByLernabschnittAndFachlehrer(List.of(1L), Collections.emptyList())).isEmpty();
		verifyNoInteractions(conn);

		// Fall: Es werden Lernabschnitts-IDs und Fachlehrer-IDs angegeben und es wird ein Fachlehrer-Datensatz gefunden
		final Collection<Long> idsLernabschnitte = List.of(10L);
		final Collection<Long> idsFachlehrer = List.of(5L);
		final DTOSchuelerLeistungsdaten d1 = new DTOSchuelerLeistungsdaten(100L, 1L, 42L);
		d1.Fachlehrer_ID = 5L;

		final String expectedQuery = "SELECT e FROM DTOSchuelerLeistungsdaten e WHERE e.Abschnitt_ID IN ?1 AND e.Fachlehrer_ID IN ?2";

		when(conn.queryList(expectedQuery, DTOSchuelerLeistungsdaten.class, idsLernabschnitte, idsFachlehrer)).thenReturn(List.of(d1));

		final List<DTOSchuelerLeistungsdaten> result = repository.findListByLernabschnittAndFachlehrer(idsLernabschnitte, idsFachlehrer);

		assertThat(result).containsExactly(d1);
	}

	@Test
	@DisplayName("Test: getMapByLernabschnittsIds(ids) liefert eine 2D-Map (Abschnitt_ID, Fach_ID) -> DTOSchuelerLeistungsdaten.")
	void testGetMapByLernabschnittsIds() {
		// Fall: Keine IDs uebergeben -> leere Map ohne Datenbankzugriff
		final HashMap2D<Long, Long, DTOSchuelerLeistungsdaten> emptyResult = repository.getMapByLernabschnittsIds(Collections.emptyList());
		assertNotNull(emptyResult);
		assertEquals(0, emptyResult.size());
		verifyNoInteractions(conn);

		// Fall: IDs vorhanden -> DTOs werden anhand (Abschnitt_ID, Fach_ID) in die 2D-Map übernommen
		final Collection<Long> abschnittIds = List.of(1L, 2L);
		final DTOSchuelerLeistungsdaten d1 = new DTOSchuelerLeistungsdaten(100L, 1L, 42L);
		final DTOSchuelerLeistungsdaten d2 = new DTOSchuelerLeistungsdaten(101L, 2L, 43L);

		when(conn.queryList(DTOSchuelerLeistungsdaten.QUERY_LIST_BY_ABSCHNITT_ID, DTOSchuelerLeistungsdaten.class, abschnittIds))
				.thenReturn(List.of(d1, d2));

		final HashMap2D<Long, Long, DTOSchuelerLeistungsdaten> result = repository.getMapByLernabschnittsIds(abschnittIds);

		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals(d1, result.getOrException(1L, 42L));
		assertEquals(d2, result.getOrException(2L, 43L));
		verify(conn).queryList(DTOSchuelerLeistungsdaten.QUERY_LIST_BY_ABSCHNITT_ID, DTOSchuelerLeistungsdaten.class, abschnittIds);
	}

	@Test
	@DisplayName("Test: Ohne Kurse werden keine Anfragen ausgeführt.")
	void testKurseLeer() {
		repository.updateFachlehrerByKurse(List.of(), 7L);
		repository.updateFachByKurse(List.of(), 8L, 80);
		repository.updateSchulnummerByKurse(List.of(), 123456);
		repository.updateKursartByIds(List.of(), "LK", "LK1", "1");
		assertThat(repository.findAbiturfaecherByKurseAndAbweichenderKursart(List.of(), "LK")).isEmpty();
		assertThat(repository.findIdsSchuelerMitDoppeltemFach(List.of(), 8L)).isEmpty();
		assertThat(repository.findIdsWithTeilleistungsnoten(List.of())).isEmpty();
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: Die Leistungsdaten mit benoteten Teilleistungen werden mit einer Anfrage bestimmt, Teilleistungen ohne Note zählen nicht.")
	void testFindIdsWithTeilleistungsnoten() {
		final List<Long> ids = List.of(1L, 2L, 3L);
		when(conn.queryList("SELECT DISTINCT e.Leistung_ID FROM DTOSchuelerTeilleistung e"
				+ " WHERE e.Leistung_ID IN ?1 AND e.NotenKrz IS NOT NULL AND TRIM(e.NotenKrz) <> ''", Long.class, ids))
				.thenReturn(List.of(2L));

		assertThat(repository.findIdsWithTeilleistungsnoten(ids)).containsExactly(2L);
	}

	@Test
	@DisplayName("Test: Änderungen an Kursen werden mit je einer Anfrage für alle Kurse übernommen.")
	void testUpdateByKurse() {
		final List<Long> ids = List.of(1L, 2L);

		repository.updateFachlehrerByKurse(ids, 7L);
		repository.updateFachlehrerByKurse(ids, null);
		repository.updateFachByKurse(ids, 8L, 80);
		repository.updateSchulnummerByKurse(ids, 123456);
		repository.updateSchulnummerByKurse(ids, null);
		repository.updateKursartByIds(ids, "GK", "GKM", null);

		verify(conn).transactionExecuteUpdateOrThrow(contains("SET e.Fachlehrer_ID = ?1"), eq(7L), eq(ids));
		verify(conn).transactionExecuteUpdateOrThrow(contains("SET e.Fachlehrer_ID = NULL"), eq(ids));
		verify(conn).transactionExecuteUpdateOrThrow(contains("SET e.Fach_ID = ?1, e.Sortierung = ?2"), eq(8L), eq(80), eq(ids));
		verify(conn).transactionExecuteUpdateOrThrow(contains("SET e.SchulNr = ?1"), eq(123456), eq(ids));
		verify(conn).transactionExecuteUpdateOrThrow(contains("SET e.SchulNr = NULL"), eq(ids));
		verify(conn).transactionExecuteUpdateOrThrow(endsWith("WHERE e.ID IN ?1"), eq(ids), eq("GK"), eq("GKM"), isNull());
	}

	@Test
	@DisplayName("Test: Abiturfach, Jahrgang und Kursart der Leistungsdaten mit abweichender Kursart werden mit einer Anfrage bestimmt.")
	void testFindAbiturfaecherByKurseAndAbweichenderKursart() {
		final List<Long> ids = List.of(1L, 2L);
		when(conn.queryList(contains("SELECT e.ID, e.AbiFach, a.ASDJahrgang, e.Kursart"), eq(Object[].class), eq(ids), eq("GK")))
				.thenReturn(List.of(new Object[] { 11L, "3", "Q1", "GKS" }, new Object[] { 12L, null, null, null }));

		assertThat(repository.findAbiturfaecherByKurseAndAbweichenderKursart(ids, "GK"))
				.containsExactly(new SchuelerLeistungsdatenAbiturfach(11L, "3", "Q1", "GKS"),
						new SchuelerLeistungsdatenAbiturfach(12L, null, null, null));
	}

	@Test
	@DisplayName("Test: findListBySchuljahresabschnittAndFaecher bestimmt die Leistungsdaten in den Fächern über die aktuellen Lernabschnitte des Schuljahresabschnitts.")
	void testFindListBySchuljahresabschnittAndFaecher() {
		// Fall: Keine Fächer übergeben
		assertThat(repository.findListBySchuljahresabschnittAndFaecher(3L, Collections.emptyList())).isEmpty();
		verifyNoInteractions(conn);

		// Fall: Fächer übergeben
		final Collection<Long> idsFaecher = List.of(42L, 43L);
		final DTOSchuelerLeistungsdaten d1 = new DTOSchuelerLeistungsdaten(100L, 1L, 42L);
		final String expectedQuery = "SELECT e FROM DTOSchuelerLeistungsdaten e, DTOSchuelerLernabschnittsdaten a WHERE e.Abschnitt_ID = a.ID"
				+ " AND a.Schuljahresabschnitts_ID = ?1 AND a.WechselNr = 0 AND e.Fach_ID IN ?2";
		when(conn.queryList(expectedQuery, DTOSchuelerLeistungsdaten.class, 3L, idsFaecher)).thenReturn(List.of(d1));

		assertThat(repository.findListBySchuljahresabschnittAndFaecher(3L, idsFaecher)).containsExactly(d1);
	}

	@Test
	@DisplayName("Test: getMap2DKursartOfLastAbschnitt bestimmt mit einer Abfrage die Kursarten der Schüler in den Fächern im letzten Abschnitt des Schuljahres.")
	void testGetMap2DKursartOfLastAbschnitt() {
		// Fall: Keine Schüler, Fächer oder Kursarten übergeben
		assertThat(repository.getMap2DKursartOfLastAbschnitt(2024, Collections.emptyList(), List.of(5L), List.of("E")).size()).isZero();
		assertThat(repository.getMap2DKursartOfLastAbschnitt(2024, List.of(1L), Collections.emptyList(), List.of("E")).size()).isZero();
		assertThat(repository.getMap2DKursartOfLastAbschnitt(2024, List.of(1L), List.of(5L), Collections.emptyList()).size()).isZero();
		verifyNoInteractions(conn);

		// Fall: Je Schüler und Fach zählt der erste Treffer
		final List<Long> idsSchueler = List.of(1L, 2L);
		final List<Long> idsFaecher = List.of(5L);
		final List<String> kursarten = List.of("E", "G");
		final String expectedQuery = "SELECT a.Schueler_ID, e.Fach_ID, e.Kursart FROM DTOSchuelerLeistungsdaten e, DTOSchuelerLernabschnittsdaten a,"
				+ " DTOSchuljahresabschnitte s WHERE e.Abschnitt_ID = a.ID AND a.Schuljahresabschnitts_ID = s.ID AND a.WechselNr = 0 AND s.Jahr = ?1"
				+ " AND s.Abschnitt = (SELECT MAX(t.Abschnitt) FROM DTOSchuljahresabschnitte t WHERE t.Jahr = ?1)"
				+ " AND a.Schueler_ID IN ?2 AND e.Fach_ID IN ?3 AND e.Kursart IN ?4";
		when(conn.queryList(expectedQuery, Object[].class, 2024, idsSchueler, idsFaecher, kursarten))
				.thenReturn(List.of(new Object[] { 1L, 5L, "E" }, new Object[] { 1L, 5L, "G" }, new Object[] { 2L, 5L, "G" }));

		final var result = repository.getMap2DKursartOfLastAbschnitt(2024, idsSchueler, idsFaecher, kursarten);

		assertThat(result.getOrNull(1L, 5L)).isEqualTo("E");
		assertThat(result.getOrNull(2L, 5L)).isEqualTo("G");
	}

}
