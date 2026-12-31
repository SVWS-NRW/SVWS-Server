package de.svws_nrw.controller.abschluesse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.svws_nrw.core.data.abschluss.Abschlussberechnung;
import de.svws_nrw.core.data.abschluss.AbschlussberechnungRequest;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.abschluesse.AbschlussberechnungService;
import jakarta.ws.rs.core.Response.Status;

/**
 * Testklasse für den {@link AbschlussberechnungControllerImpl}
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests für den AbschlussberechnungControllerImpl")
class AbschlussberechnungControllerImplTest {

	@Mock
	private AbschlussberechnungService service;

	private AbschlussberechnungController controller;

	@BeforeEach
	void setUp() {
		controller = new AbschlussberechnungControllerImpl(service);
	}

	@Test
	@DisplayName("getFaecher | liefert die Abschlussinformationen des Schülers")
	void getFaecher() {
		final var faecher = new AbschlussFaecher();
		when(service.getFaecher(List.of(1L), 2)).thenReturn(List.of(faecher));

		try (var response = controller.getFaecher(1, 2)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isSameAs(faecher);
		}
	}

	@Test
	@DisplayName("getFaecherMultiple | liefert die Abschlussinformationen aller Schüler")
	void getFaecherMultiple() {
		final var faecher = List.of(new AbschlussFaecher(), new AbschlussFaecher());
		when(service.getFaecher(List.of(1L, 3L), 2)).thenReturn(faecher);

		try (var response = controller.getFaecherMultiple(List.of(1L, 3L), 2)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isEqualTo(faecher);
		}
	}

	@Test
	@DisplayName("berechneMultiple | liefert die Ergebnisse der Berechnung")
	void berechneMultiple() {
		final var request = new AbschlussberechnungRequest();
		request.idsSchueler = List.of(1L);
		final var ergebnisse = List.of(new Abschlussberechnung());
		when(service.berechne(request, 2)).thenReturn(ergebnisse);

		try (var response = controller.berechneMultiple(request, 2)) {
			assertThat(response.getStatus()).isEqualTo(Status.OK.getStatusCode());
			assertThat(response.getEntity()).isEqualTo(ergebnisse);
		}
	}

	@Test
	@DisplayName("fehlende Angaben und null als ID führen zu BAD_REQUEST")
	void ungueltigeEingaben() {
		final var idsMitNull = Arrays.asList(1L, null);
		final var ohneIds = new AbschlussberechnungRequest();
		ohneIds.idsSchueler = null;

		assertBadRequest(() -> controller.getFaecherMultiple(null, 2));
		assertBadRequest(() -> controller.getFaecherMultiple(idsMitNull, 2));
		assertBadRequest(() -> controller.berechneMultiple(null, 2));
		assertBadRequest(() -> controller.berechneMultiple(ohneIds, 2));
		verifyNoInteractions(service);
	}

	private static void assertBadRequest(final ThrowingCallable aufruf) {
		assertThatThrownBy(aufruf).isInstanceOf(ApiOperationException.class).hasFieldOrPropertyWithValue("status", Status.BAD_REQUEST);
	}

}
