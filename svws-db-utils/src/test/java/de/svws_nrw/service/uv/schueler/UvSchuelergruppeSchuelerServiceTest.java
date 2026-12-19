package de.svws_nrw.service.uv.schueler;

import java.util.List;
import java.util.Set;

import org.jboss.resteasy.core.ResteasyContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.svws_nrw.core.data.uv.UvSchuelergruppeSchuelerCreateRequest;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.dto.current.uv.DTOUvSchuelergruppeSchueler;
import de.svws_nrw.db.dto.current.uv.DTOUvSchuelergruppeSchuelerPK;
import de.svws_nrw.repo.uv.schueler.UvSchuelergruppeSchuelerRepositoryImpl;
import jakarta.servlet.http.HttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UvSchuelergruppeSchuelerServiceTest {

	private final DBEntityManager conn = mock(DBEntityManager.class);
	private final UvSchuelergruppeSchuelerService gruppenService = new UvSchuelergruppeSchuelerService(new UvSchuelergruppeSchuelerRepositoryImpl(conn));

	@BeforeEach
	void setup() {
		final var http = mock(HttpServletRequest.class);
		ResteasyContext.pushContext(HttpServletRequest.class, http);
		when(http.getAttribute("connection")).thenReturn(conn);
		when(conn.hasActiveTransaction()).thenReturn(true);
		when(conn.transactionPersistAll(any())).thenReturn(true);
		when(conn.transactionRemoveAll(any())).thenReturn(true);
	}

	@AfterEach
	void cleanup() {
		ResteasyContext.clearContextData();
		verify(conn, never()).queryByKey(any(), any(Object[].class));
	}

	@Test
	void loeschtDenselbenSchuelerAusZweiGruppenMitEinerAbfrage() {
		final var a = new DTOUvSchuelergruppeSchueler(3, 11, 1);
		final var b = new DTOUvSchuelergruppeSchueler(4, 11, 1);
		when(conn.queryList(anyString(), eq(DTOUvSchuelergruppeSchueler.class), eq(Set.of(3L, 4L)), eq(Set.of(11L)))).thenReturn(List.of(b, a));
		final var gruppenIds = List.of(new DTOUvSchuelergruppeSchuelerPK(3, 11), new DTOUvSchuelergruppeSchuelerPK(4, 11));
		assertThat(gruppenService.deleteMultiple(gruppenIds)).extracting(s -> s.idSchuelergruppe).containsExactly(3L, 4L);
		verify(conn).queryList(anyString(), eq(DTOUvSchuelergruppeSchueler.class), any(Object[].class));
		verify(conn).transactionRemoveAll(List.of(a, b));
	}

	@Test
	void loeschtNurAngefordertePaareAuchBeiWeiterenTreffern() {
		final var a = new DTOUvSchuelergruppeSchueler(3, 11, 1);
		final var b = new DTOUvSchuelergruppeSchueler(4, 12, 1);
		final var weitereZuordnung = new DTOUvSchuelergruppeSchueler(3, 12, 1);
		when(conn.queryList(anyString(), eq(DTOUvSchuelergruppeSchueler.class), eq(Set.of(3L, 4L)), eq(Set.of(11L, 12L))))
				.thenReturn(List.of(b, weitereZuordnung, a));
		final var auswahl = List.of(new DTOUvSchuelergruppeSchuelerPK(3, 11), new DTOUvSchuelergruppeSchuelerPK(4, 12));
		assertThat(gruppenService.deleteMultiple(auswahl)).extracting(s -> s.idSchueler).containsExactly(11L, 12L);
		verify(conn).transactionRemoveAll(List.of(a, b));
	}

	@Test
	void erstelltGruppenzuordnungenOhneErneutesLaden() {
		final var a = new UvSchuelergruppeSchuelerCreateRequest();
		a.idPlanungsabschnitt = 1L;
		a.idSchuelergruppe = 3L;
		a.idSchueler = 11L;
		final var b = new UvSchuelergruppeSchuelerCreateRequest();
		b.idPlanungsabschnitt = 1L;
		b.idSchuelergruppe = 3L;
		b.idSchueler = 12L;
		assertThat(gruppenService.createMultiple(List.of(a, b))).extracting(s -> s.idSchueler).containsExactly(11L, 12L);
		verify(conn).transactionFlush();
		verify(conn, never()).queryList(anyString(), any(), any(Object[].class));
	}

}
