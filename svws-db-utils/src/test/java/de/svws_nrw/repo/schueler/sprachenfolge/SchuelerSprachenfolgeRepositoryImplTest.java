package de.svws_nrw.repo.schueler.sprachenfolge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerSprachenfolge;

@ExtendWith(MockitoExtension.class)
class SchuelerSprachenfolgeRepositoryImplTest {

	@Mock
	private DBEntityManager conn;

	@InjectMocks
	private SchuelerSprachenfolgeRepositoryImpl repository;

	private final DTOSchuelerSprachenfolge testSprachenfolge1 = getTestSprachenfolge1();

	private static DTOSchuelerSprachenfolge getTestSprachenfolge1() {
		final var testSprachenfolge = new DTOSchuelerSprachenfolge(10L, 100L, "E");
		testSprachenfolge.IstNachweis = true;
		testSprachenfolge.ReihenfolgeNr = 1;
		testSprachenfolge.ASDJahrgangVon = "05";
		testSprachenfolge.ASDJahrgangBis = "10";
		testSprachenfolge.AbschnittVon = 1;
		testSprachenfolge.AbschnittBis = 2;
		testSprachenfolge.Referenzniveau = "B1";
		testSprachenfolge.KleinesLatinumErreicht = false;
		testSprachenfolge.LatinumErreicht = true;
		testSprachenfolge.GraecumErreicht = false;
		testSprachenfolge.HebraicumErreicht = false;
		return testSprachenfolge;
	}

	private final DTOSchuelerSprachenfolge testSprachenfolge2 = getTestSprachenfolge2();

	private static DTOSchuelerSprachenfolge getTestSprachenfolge2() {
		final var testSprachenfolge = new DTOSchuelerSprachenfolge(11L, 101L, "F");
		testSprachenfolge.IstNachweis = false;
		testSprachenfolge.ReihenfolgeNr = 2;
		return testSprachenfolge;
	}

	private final DTOSchuelerSprachenfolge testSprachenfolge3 = getTestSprachenfolge3();

	private static DTOSchuelerSprachenfolge getTestSprachenfolge3() {
		final var testSprachenfolge = new DTOSchuelerSprachenfolge(12L, 100L, "L");
		testSprachenfolge.ReihenfolgeNr = 3;
		return testSprachenfolge;
	}

	@Test
	@DisplayName("Test: prüfe, ob getListBySchuelerIds bei null/leer eine leere Liste ohne DB-Interaktion zurück gibt.")
	void testGetListBySchuelerIdsEmptyInputs() {
		assertThat(repository.getListBySchuelerIds(null)).isEmpty();
		assertThat(repository.getListBySchuelerIds(Collections.emptyList())).isEmpty();
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: prüfe, ob getListBySchuelerIds die Trefferliste für Schüler-IDs liefert.")
	void testGetListBySchuelerIds() {
		final var idsSchueler = Arrays.asList(100L, 101L);

		when(conn.queryList(DTOSchuelerSprachenfolge.QUERY_LIST_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, idsSchueler))
				.thenReturn(List.of(testSprachenfolge1, testSprachenfolge2));

		final var result = repository.getListBySchuelerIds(idsSchueler);

		assertThat(result).containsExactly(testSprachenfolge1, testSprachenfolge2);
		verify(conn).queryList(DTOSchuelerSprachenfolge.QUERY_LIST_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, idsSchueler);
	}

	@Test
	@DisplayName("Test: prüfe, ob getListBySchuelerIds bei nicht-leerem Input und leerem DB-Ergebnis eine leere Liste liefert.")
	void testGetListBySchuelerIdsEmptyDbResult() {
		final var idsSchueler = Arrays.asList(100L, 101L);

		when(conn.queryList(DTOSchuelerSprachenfolge.QUERY_LIST_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, idsSchueler))
				.thenReturn(Collections.emptyList());

		final var result = repository.getListBySchuelerIds(idsSchueler);

		assertThat(result).isNotNull().isEmpty();
		verify(conn).queryList(DTOSchuelerSprachenfolge.QUERY_LIST_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, idsSchueler);
	}

	@Test
	@DisplayName("Test: prüfe, ob getMapBySchuelerIds bei null/leer eine leere Map ohne DB-Interaktion zurück gibt.")
	void testGetMapBySchuelerIdsEmptyInputs() {
		assertThat(repository.getMapBySchuelerIds(null)).isEmpty();
		assertThat(repository.getMapBySchuelerIds(Collections.emptyList())).isEmpty();
		verifyNoInteractions(conn);
	}

	@Test
	@DisplayName("Test: prüfe, ob getMapBySchuelerIds Sprachenfolgen korrekt nach Schüler-ID gruppiert.")
	void testGetMapBySchuelerIds() {
		final var idsSchueler = Arrays.asList(100L, 101L);
		final var query = "SELECT e FROM DTOSchuelerSprachenfolge e WHERE e.Schueler_ID IN ?1";

		when(conn.queryList(query, DTOSchuelerSprachenfolge.class, idsSchueler))
				.thenReturn(List.of(testSprachenfolge1, testSprachenfolge2, testSprachenfolge3));

		final var result = repository.getMapBySchuelerIds(idsSchueler);

		assertThat(result).hasSize(2)
				.containsEntry(100L, List.of(testSprachenfolge1, testSprachenfolge3))
				.containsEntry(101L, List.of(testSprachenfolge2));
		verify(conn).queryList(query, DTOSchuelerSprachenfolge.class, idsSchueler);
	}

	@Test
	@DisplayName("Test: prüfe, ob getMapBySchuelerIds bei nicht-leerem Input und leerem DB-Ergebnis eine leere Map liefert.")
	void testGetMapBySchuelerIdsEmptyDbResult() {
		final var idsSchueler = Arrays.asList(100L, 101L);
		final var query = "SELECT e FROM DTOSchuelerSprachenfolge e WHERE e.Schueler_ID IN ?1";

		when(conn.queryList(query, DTOSchuelerSprachenfolge.class, idsSchueler)).thenReturn(Collections.emptyList());

		final var result = repository.getMapBySchuelerIds(idsSchueler);

		assertThat(result).isNotNull().isEmpty();
		verify(conn).queryList(query, DTOSchuelerSprachenfolge.class, idsSchueler);
	}

	@Test
	@DisplayName("Test: Prüfe, ob die ID korrekt gesetzt wird.")
	void testCreate() {
		final var neu = new DTOSchuelerSprachenfolge(10L, 100L, "E");
		final var neueId = 999L;

		when(conn.transactionGetNextID(DTOSchuelerSprachenfolge.class)).thenReturn(neueId);
		when(conn.transactionPersist(neu)).thenReturn(true);

		final var result = repository.create(neu);

		assertThat(result.ID).isEqualTo(neueId);
		verify(conn).transactionGetNextID(DTOSchuelerSprachenfolge.class);
		verify(conn).transactionPersist(neu);
	}

	@Test
	@DisplayName("Test: prüfe, ob getListBySchuelerId die Sprachbelegungen des Schülers liefert.")
	void testGetListBySchuelerId() {
		when(conn.queryList(DTOSchuelerSprachenfolge.QUERY_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, 100L))
				.thenReturn(List.of(testSprachenfolge1, testSprachenfolge3));

		final var result = repository.getListBySchuelerId(100L);

		assertThat(result).containsExactly(testSprachenfolge1, testSprachenfolge3);
		verify(conn).queryList(DTOSchuelerSprachenfolge.QUERY_BY_SCHUELER_ID, DTOSchuelerSprachenfolge.class, 100L);
	}

	@Test
	@DisplayName("Test: prüfe, ob getListBySchuelerIdAndSprache die Sprachbelegung zu Schüler und Sprachkürzel liefert.")
	void testGetListBySchuelerIdAndSprache() {
		final var query = "SELECT e FROM DTOSchuelerSprachenfolge e WHERE e.Schueler_ID = ?1 AND e.Sprache = ?2";
		when(conn.queryList(query, DTOSchuelerSprachenfolge.class, 100L, "E")).thenReturn(List.of(testSprachenfolge1));

		final var result = repository.getListBySchuelerIdAndSprache(100L, "E");

		assertThat(result).containsExactly(testSprachenfolge1);
		verify(conn).queryList(query, DTOSchuelerSprachenfolge.class, 100L, "E");
	}
}
