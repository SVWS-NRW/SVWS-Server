package de.svws_nrw.service.uv.schueler;

import java.util.List;

import org.jboss.resteasy.core.ResteasyContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import de.svws_nrw.asd.types.Geschlecht;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchueler;
import de.svws_nrw.db.dto.current.uv.DTOUvPlanungsabschnittSchueler;
import de.svws_nrw.db.dto.current.uv.DTOUvPlanungsabschnittSchuelerPK;
import de.svws_nrw.repo.RepositoryException;
import de.svws_nrw.repo.uv.schueler.UvPlanungsabschnittSchuelerRepositoryImpl;
import jakarta.servlet.http.HttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UvPlanungsabschnittSchuelerServiceTest {

	private final DBEntityManager conn = mock(DBEntityManager.class);
	private final UvPlanungsabschnittSchuelerService planService = new UvPlanungsabschnittSchuelerService(new UvPlanungsabschnittSchuelerRepositoryImpl(conn));
	private final DTOUvPlanungsabschnittSchueler erster = new DTOUvPlanungsabschnittSchueler(1, 11, 5);
	private final DTOUvPlanungsabschnittSchueler zweiter = new DTOUvPlanungsabschnittSchueler(1, 12, 5);
	private final List<DTOUvPlanungsabschnittSchuelerPK> ids = List.of(new DTOUvPlanungsabschnittSchuelerPK(1, 11), new DTOUvPlanungsabschnittSchuelerPK(1, 12));

	@BeforeEach
	void setup() {
		final var http = mock(HttpServletRequest.class);
		ResteasyContext.pushContext(HttpServletRequest.class, http);
		when(http.getAttribute("connection")).thenReturn(conn);
		final var a = new DTOSchueler(11, "a", 2, false);
		final var b = new DTOSchueler(12, "b", 2, false);
		a.Geschlecht = Geschlecht.W;
		b.Geschlecht = Geschlecht.M;
		when(conn.queryByKeyList(DTOSchueler.class, List.of(11L, 12L))).thenReturn(List.of(a, b));
		when(conn.hasActiveTransaction()).thenReturn(true);
		when(conn.transactionPersistAll(any())).thenReturn(true);
		when(conn.transactionRemoveAll(any())).thenReturn(true);
		when(conn.queryList(anyString(), eq(DTOUvPlanungsabschnittSchueler.class), eq(1L), eq(List.of(11L, 12L)))).thenReturn(List.of(zweiter, erster));
	}

	@AfterEach
	void cleanup() {
		ResteasyContext.clearContextData();
		verify(conn, never()).queryByKey(any(), any(Object[].class));
	}

	@Test
	void getListErhaeltReihenfolge() {
		assertThat(planService.getList(ids)).extracting(s -> s.idSchueler).containsExactly(11L, 12L);
		verify(conn).queryList(anyString(), eq(DTOUvPlanungsabschnittSchueler.class), any(Object[].class));
	}

	@Test
	void patchMultipleOrdnetPatchesDenRichtigenSchuelernZu() {
		final var a = new UvPlanungsabschnittSchuelerPatchRequest();
		a.idPlanungsabschnitt = 1L;
		a.idSchueler = 11L;
		a.idJahrgang = JsonNullable.of(6L);
		final var b = new UvPlanungsabschnittSchuelerPatchRequest();
		b.idPlanungsabschnitt = 1L;
		b.idSchueler = 12L;
		b.idJahrgang = JsonNullable.of(7L);
		assertThat(planService.patchMultiple(List.of(a, b))).extracting(s -> s.idJahrgang).containsExactly(6L, 7L);
		assertThat(erster.Jahrgang_ID).isEqualTo(6L);
		assertThat(zweiter.Jahrgang_ID).isEqualTo(7L);
		verify(conn).transactionPersistAll(List.of(erster, zweiter));
	}

	@Test
	void loeschtMehrerePlanungszuordnungen() {
		assertThat(planService.deleteMultiple(ids)).extracting(s -> s.idSchueler).containsExactly(11L, 12L);
		verify(conn).transactionRemoveAll(List.of(erster, zweiter));
	}

	@Test
	void fehlendeZuordnungVerhindertGesamteLoeschung() {
		when(conn.queryList(anyString(), eq(DTOUvPlanungsabschnittSchueler.class), any(Object[].class))).thenReturn(List.of(erster));
		assertThatThrownBy(() -> planService.deleteMultiple(ids)).isInstanceOf(RepositoryException.class);
		verify(conn, never()).transactionRemoveAll(any());
	}

	@Test
	void laedtJePlanungsabschnittUndErhaeltReihenfolge() {
		final var andererAbschnitt = new DTOUvPlanungsabschnittSchueler(2, 11, 6);
		when(conn.queryList(anyString(), eq(DTOUvPlanungsabschnittSchueler.class), eq(2L), eq(List.of(11L)))).thenReturn(List.of(andererAbschnitt));
		when(conn.queryList(anyString(), eq(DTOUvPlanungsabschnittSchueler.class), eq(1L), eq(List.of(12L)))).thenReturn(List.of(zweiter));
		final var auswahl = List.of(new DTOUvPlanungsabschnittSchuelerPK(2, 11), ids.getLast());
		assertThat(planService.getList(auswahl)).extracting(s -> s.idPlanungsabschnitt).containsExactly(2L, 1L);
	}

}
