package de.svws_nrw.repo.schule.schuldatei;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.asd.utils.ASDCoreTypeUtils;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.DBException;
import de.svws_nrw.db.dto.current.schuldatei.DTOSchuldateiOrganisationseinheit;
import de.svws_nrw.repo.RepositoryException;

/**
 * Tests für das {@link SchuldateiOrganisationseinheitRepositoryImpl}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SchuldateiOrganisationseinheitRepositoryImpl")
class SchuldateiOrganisationseinheitRepositoryImplTest {

	private static final String DELETE_ALL = "DELETE FROM DTOSchuldateiOrganisationseinheit";

	@Mock
	private DBEntityManager conn;

	/** Das Schema der Datenbank benötigt die initialisierten Core-Types */
	@BeforeAll
	static void initCoreTypes() {
		ASDCoreTypeUtils.initAll();
	}

	@Test
	@DisplayName("deleteAll | entfernt alle Organisationseinheiten mit einer einzigen Anfrage")
	void deleteAll_executesSingleDelete() {
		when(conn.transactionExecuteDelete(DELETE_ALL)).thenReturn(8639);

		assertThatCode(() -> new SchuldateiOrganisationseinheitRepositoryImpl(conn).deleteAll()).doesNotThrowAnyException();

		verify(conn).transactionExecuteDelete(DELETE_ALL);
	}

	@Test
	@DisplayName("findByArt | liefert die Organisationseinheiten der Art über die Abfrage nach der Art")
	void findByArt_queriesByArt() {
		final List<DTOSchuldateiOrganisationseinheit> rows = List.of(new DTOSchuldateiOrganisationseinheit("100000", 1L, "{}"));
		when(conn.queryList(DTOSchuldateiOrganisationseinheit.QUERY_BY_ART, DTOSchuldateiOrganisationseinheit.class, 1L)).thenReturn(rows);

		assertThat(new SchuldateiOrganisationseinheitRepositoryImpl(conn).findByArt(1L)).isSameAs(rows);
	}

	@Test
	@DisplayName("deleteAll | wirft eine RepositoryException, wenn das Löschen fehlschlägt")
	void deleteAll_failure() {
		when(conn.transactionExecuteDelete(DELETE_ALL)).thenReturn(Integer.MIN_VALUE);

		assertThatThrownBy(() -> new SchuldateiOrganisationseinheitRepositoryImpl(conn).deleteAll()).isInstanceOf(RepositoryException.class);
	}


	private static DTOSchuldateiOrganisationseinheit dto(final int nr, final String json) {
		final DTOSchuldateiOrganisationseinheit dto = new DTOSchuldateiOrganisationseinheit(String.valueOf(100000 + nr), 1L, json);
		dto.schulnummerSchulaufsicht = "2501";
		dto.schulnummerObereSchulaufsicht = "2100";
		dto.schulnummerTraeger = null;
		return dto;
	}

	private static List<DTOSchuldateiOrganisationseinheit> dtos(final int count, final String json) {
		return IntStream.range(0, count).mapToObj(i -> dto(i, json)).toList();
	}

	@Test
	@DisplayName("insertAll | schreibt die Zeilen in Blöcken von 250 Zeilen mit mehrzeiligen INSERT-Anweisungen")
	void insertAll_writesBlocksOf250() throws Exception {
		new SchuldateiOrganisationseinheitRepositoryImpl(conn).insertAll(dtos(600, "{}"));

		final ArgumentCaptor<Integer> first = ArgumentCaptor.forClass(Integer.class);
		final ArgumentCaptor<Integer> last = ArgumentCaptor.forClass(Integer.class);
		verify(conn, times(3)).transactionInsertRangeNativeOrThrow(eq("Schuldatei_Organisationseinheiten"), any(), any(), first.capture(), last.capture());
		assertThat(first.getAllValues()).containsExactly(0, 250, 500);
		assertThat(last.getAllValues()).containsExactly(249, 499, 599);
	}

	@Test
	@DisplayName("insertAll | schreibt bei genau einem Block und bei keinen Zeilen das Erwartete")
	void insertAll_edgeCases() throws Exception {
		final SchuldateiOrganisationseinheitRepositoryImpl repository = new SchuldateiOrganisationseinheitRepositoryImpl(conn);

		repository.insertAll(List.of());
		verify(conn, never()).transactionInsertRangeNativeOrThrow(any(), any(), any(), anyInt(), anyInt());

		repository.insertAll(dtos(250, "{}"));
		verify(conn, times(1)).transactionInsertRangeNativeOrThrow(any(), any(), any(), eq(0), eq(249));

		repository.insertAll(dtos(1, "{}"));
		verify(conn).transactionInsertRangeNativeOrThrow(any(), any(), any(), eq(0), eq(0));
	}

	@Test
	@DisplayName("insertAll | beendet einen Block auch vor dem Erreichen von 250 Zeilen, wenn der Text einer Anweisung sonst etwa 1 MB überschreitet")
	void insertAll_limitsBlockBySize() throws Exception {
		final String large = "x".repeat(600_000);

		new SchuldateiOrganisationseinheitRepositoryImpl(conn).insertAll(dtos(3, large));

		final ArgumentCaptor<Integer> first = ArgumentCaptor.forClass(Integer.class);
		final ArgumentCaptor<Integer> last = ArgumentCaptor.forClass(Integer.class);
		verify(conn, times(3)).transactionInsertRangeNativeOrThrow(any(), any(), any(), first.capture(), last.capture());
		assertThat(first.getAllValues()).containsExactly(0, 1, 2);
		assertThat(last.getAllValues()).containsExactly(0, 1, 2);
	}

	@Test
	@DisplayName("insertAll | übergibt die Werte nur als Parameter: Tabelle und Spalten sind feste Namen, auch Hochkommas und SQL im JSON-Text sind nur Werte")
	void insertAll_passesValuesOnlyAsParameters() throws Exception {
		final String malicious = "{\"amtsbez1\":\"'); DROP TABLE Schuldatei_Organisationseinheiten; -- \\\" ' \\\\ \u0000 ?\"}";
		final DTOSchuldateiOrganisationseinheit dto = dto(1, malicious);
		dto.schulnummerTraeger = "1' OR '1'='1";

		new SchuldateiOrganisationseinheitRepositoryImpl(conn).insertAll(List.of(dto));

		final ArgumentCaptor<String> table = ArgumentCaptor.forClass(String.class);
		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<String>> columns = ArgumentCaptor.forClass(List.class);
		@SuppressWarnings("unchecked")
		final ArgumentCaptor<List<Object[]>> rows = ArgumentCaptor.forClass(List.class);
		verify(conn).transactionInsertRangeNativeOrThrow(table.capture(), columns.capture(), rows.capture(), eq(0), eq(0));
		assertThat(table.getValue()).isEqualTo("Schuldatei_Organisationseinheiten");
		assertThat(columns.getValue()).containsExactly("schulnummer", "art", "schulnummerSchulaufsicht", "schulnummerObereSchulaufsicht", "schulnummerTraeger", "json");
		assertThat(columns.getValue()).allSatisfy(name -> assertThat(name).matches("[A-Za-z]+"));
		assertThat(rows.getValue()).hasSize(1);
		assertThat(rows.getValue().getFirst()).containsExactly("100001", 1L, "2501", "2100", "1' OR '1'='1", malicious);
	}

	@Test
	@DisplayName("insertAll | meldet einen Fehler der Datenbank als RepositoryException mit der Ursache")
	void insertAll_wrapsDatabaseError() throws Exception {
		doThrow(new DBException("Datenbankfehler", new SQLException("Packet too large"))).when(conn).transactionInsertRangeNativeOrThrow(any(), any(), any(), anyInt(), anyInt());

		assertThatThrownBy(() -> new SchuldateiOrganisationseinheitRepositoryImpl(conn).insertAll(dtos(3, "{}")))
				.isInstanceOf(RepositoryException.class)
				.hasMessageContaining("Organisationseinheiten")
				.hasRootCauseInstanceOf(SQLException.class);
	}

}
