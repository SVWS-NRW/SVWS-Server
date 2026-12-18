package de.svws_nrw.controller.kurse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.kurse.KursSchuelerZuordnung;
import de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.kurse.KursSchuelerZuordnungService;
import jakarta.ws.rs.core.Response;

/**
 * Testklasse für den {@link KursSchuelerZuordnungControllerImpl}
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für den KursSchuelerZuordnungControllerImpl")
class KursSchuelerZuordnungControllerImplTest {

	@Mock
	private KursSchuelerZuordnungService service;

	private KursSchuelerZuordnungControllerImpl controller;

	@BeforeEach
	void setUp() {
		controller = new KursSchuelerZuordnungControllerImpl(service);
	}

	private static KursSchuelerZuordnungRequest request(final long idKurs, final Long... idsSchueler) {
		final var request = new KursSchuelerZuordnungRequest();
		request.idKurs = idKurs;
		request.idsSchueler.addAll(Arrays.asList(idsSchueler));
		return request;
	}

	private static void assertBadRequest(final Runnable call) {
		assertThatThrownBy(call::run).isInstanceOfSatisfying(ApiOperationException.class,
				e -> assertThat(e.getStatus()).isEqualTo(Response.Status.BAD_REQUEST));
	}

	@Test
	@DisplayName("T3.1 getMultiple | liefert 200 mit den Schülerzuordnungen der Kurse in der Reihenfolge der IDs")
	void getMultiple_success() {
		final List<KursSchuelerZuordnung> zuordnungen = List.of(mock(KursSchuelerZuordnung.class), mock(KursSchuelerZuordnung.class));
		when(service.getByKursIds(List.of(2L, 1L))).thenReturn(zuordnungen);

		assertThat(controller.getMultiple(List.of(2L, 1L))).hasFieldOrPropertyWithValue("status", Response.Status.OK.getStatusCode())
				.extracting(Response::getEntity)
				.isEqualTo(zuordnungen);
	}

	@Test
	@DisplayName("getMultiple | fehlende Liste oder null in der Liste ergibt 400")
	void getMultiple_invalid() {
		assertBadRequest(() -> controller.getMultiple(null));
		assertBadRequest(() -> controller.getMultiple(Arrays.asList(1L, null)));
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("T3.3 assignMultiple | übergibt alle Anfragen in einem Aufruf, zugeordnet zur ID des Kurses")
	void assignMultiple_success() {
		final var request1 = request(1L, 100L);
		final var request2 = request(2L, 101L);
		final List<KursSchuelerZuordnung> zuordnungen = List.of(mock(KursSchuelerZuordnung.class));
		when(service.assign(Map.of(1L, request1, 2L, request2))).thenReturn(zuordnungen);

		assertThat(controller.assignMultiple(List.of(request1, request2))).hasFieldOrPropertyWithValue("status", Response.Status.OK.getStatusCode())
				.extracting(Response::getEntity)
				.isEqualTo(zuordnungen);
	}

	@Test
	@DisplayName("removeMultiple und setKursartMultiple | übergeben alle Anfragen in einem Aufruf")
	void removeAndSetKursartMultiple_success() {
		final var request1 = request(1L, 100L);
		final var request2 = request(2L, 101L);
		request2.kursart = "E";

		controller.removeMultiple(List.of(request1, request2));
		controller.setKursartMultiple(List.of(request1, request2));

		verify(service).remove(Map.of(1L, request1, 2L, request2));
		verify(service).setKursart(Map.of(1L, request1, 2L, request2));
	}

	@Test
	@DisplayName("Bulk | fehlende Liste, null-Einträge, ungültige Schülerlisten oder ein Kurs mehrfach ergeben 400")
	void multiple_invalid() {
		final List<KursSchuelerZuordnungRequest> withNull = new ArrayList<>();
		withNull.add(null);
		assertBadRequest(() -> controller.assignMultiple(null));
		assertBadRequest(() -> controller.assignMultiple(withNull));
		assertBadRequest(() -> controller.removeMultiple(List.of(request(1L, 100L, null))));
		assertBadRequest(() -> controller.setKursartMultiple(List.of(request(1L, 100L), request(1L, 101L))));
		verifyNoInteractions(service);
	}

	@Test
	@DisplayName("Einzelner Kurs | die ID des Kurses kommt aus dem Pfad, nicht aus der Anfrage")
	void single_usesIdFromPath() {
		final var request = request(-1L, 100L);
		when(service.assign(Map.of(5L, request))).thenReturn(List.of(mock(KursSchuelerZuordnung.class)));

		assertThat(controller.assign(5L, request)).hasFieldOrPropertyWithValue("status", Response.Status.OK.getStatusCode());
	}

}
