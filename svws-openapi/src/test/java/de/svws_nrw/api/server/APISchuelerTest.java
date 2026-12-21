package de.svws_nrw.api.server;

import java.util.List;

import de.svws_nrw.controller.schueler.SchuelerControllerFactory;
import de.svws_nrw.controller.schueler.liste.SchuelerListeController;
import de.svws_nrw.controller.schueler.stammdaten.SchuelerStammdatenController;
import de.svws_nrw.db.utils.ApiOperationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("APISchueler")
class APISchuelerTest {

	private static final String SCHEMA = "gymabi";

	private static final long ID_SCHUELER = 42L;

	private static final long ID_ABSCHNITT = 13L;

	private final APISchueler cut = new APISchueler();

	@Test
	@DisplayName("getSchuelerAuswahllisteFuerAbschnitt | holt die Factory mit Lesezugriff und delegiert den Abschnitt an den Controller")
	void getSchuelerAuswahllisteFuerAbschnittUsesReadAccess() {
		final var request = mock(HttpServletRequest.class);
		final var factory = mock(SchuelerControllerFactory.class);
		final var controller = mock(SchuelerListeController.class);
		final var expected = mock(Response.class);
		when(factory.getSchuelerListeController()).thenReturn(controller);
		when(controller.getBySchuljahresabschnitt(ID_ABSCHNITT)).thenReturn(expected);
		try (MockedStatic<SchuelerControllerFactory> factoryMock = mockStatic(SchuelerControllerFactory.class)) {
			factoryMock.when(() -> SchuelerControllerFactory.withReadAccess(request)).thenReturn(factory);

			final var result = cut.getSchuelerAuswahllisteFuerAbschnitt(SCHEMA, ID_ABSCHNITT, request);

			assertThat(result).isSameAs(expected);
			verify(controller).getBySchuljahresabschnitt(ID_ABSCHNITT);
			factoryMock.verify(() -> SchuelerControllerFactory.withNoAccess(any()), never());
		}
	}

	@Test
	@DisplayName("getSchuelerAuswahllisteFuerAbschnitt | reicht FORBIDDEN der Factory ohne Kompetenz weiter")
	void getSchuelerAuswahllisteFuerAbschnittForbidden() {
		final var request = mock(HttpServletRequest.class);
		final var error = new ApiOperationException(Status.FORBIDDEN);
		try (MockedStatic<SchuelerControllerFactory> factoryMock = mockStatic(SchuelerControllerFactory.class)) {
			factoryMock.when(() -> SchuelerControllerFactory.withReadAccess(request)).thenThrow(error);

			assertThatThrownBy(() -> cut.getSchuelerAuswahllisteFuerAbschnitt(SCHEMA, ID_ABSCHNITT, request)).isSameAs(error);
		}
	}

	@Test
	@DisplayName("getSchuelerStammdaten | holt die Factory mit Lesezugriff und delegiert die ID an den Controller")
	void getSchuelerStammdatenUsesReadAccess() {
		final var request = mock(HttpServletRequest.class);
		final var factory = mock(SchuelerControllerFactory.class);
		final var controller = mock(SchuelerStammdatenController.class);
		final var expected = mock(Response.class);
		when(factory.getSchuelerStammdatenController()).thenReturn(controller);
		when(controller.get(ID_SCHUELER)).thenReturn(expected);
		try (MockedStatic<SchuelerControllerFactory> factoryMock = mockStatic(SchuelerControllerFactory.class)) {
			factoryMock.when(() -> SchuelerControllerFactory.withReadAccess(request)).thenReturn(factory);

			final var result = cut.getSchuelerStammdaten(SCHEMA, ID_SCHUELER, request);

			assertThat(result).isSameAs(expected);
			verify(controller).get(ID_SCHUELER);
			factoryMock.verify(() -> SchuelerControllerFactory.withNoAccess(any()), never());
		}
	}

	@Test
	@DisplayName("getSchuelerStammdaten | reicht FORBIDDEN der Factory ohne Kompetenz weiter")
	void getSchuelerStammdatenForbidden() {
		final var request = mock(HttpServletRequest.class);
		final var error = new ApiOperationException(Status.FORBIDDEN);
		try (MockedStatic<SchuelerControllerFactory> factoryMock = mockStatic(SchuelerControllerFactory.class)) {
			factoryMock.when(() -> SchuelerControllerFactory.withReadAccess(request)).thenThrow(error);

			assertThatThrownBy(() -> cut.getSchuelerStammdaten(SCHEMA, ID_SCHUELER, request)).isSameAs(error);
		}
	}

	@Test
	@DisplayName("getSchuelerStammdatenMultiple | holt die Factory mit Lesezugriff und delegiert die IDs an den Controller")
	void getSchuelerStammdatenMultipleUsesReadAccess() {
		final var request = mock(HttpServletRequest.class);
		final var factory = mock(SchuelerControllerFactory.class);
		final var controller = mock(SchuelerStammdatenController.class);
		final var expected = mock(Response.class);
		final var ids = List.of(ID_SCHUELER, 43L);
		when(factory.getSchuelerStammdatenController()).thenReturn(controller);
		when(controller.getList(ids)).thenReturn(expected);
		try (MockedStatic<SchuelerControllerFactory> factoryMock = mockStatic(SchuelerControllerFactory.class)) {
			factoryMock.when(() -> SchuelerControllerFactory.withReadAccess(request)).thenReturn(factory);

			final var result = cut.getSchuelerStammdatenMultiple(SCHEMA, ids, request);

			assertThat(result).isSameAs(expected);
			verify(controller).getList(ids);
			factoryMock.verify(() -> SchuelerControllerFactory.withNoAccess(any()), never());
		}
	}

	@Test
	@DisplayName("getSchuelerStammdatenMultiple | reicht FORBIDDEN der Factory ohne Kompetenz weiter")
	void getSchuelerStammdatenMultipleForbidden() {
		final var request = mock(HttpServletRequest.class);
		final var error = new ApiOperationException(Status.FORBIDDEN);
		final var ids = List.of(ID_SCHUELER);
		try (MockedStatic<SchuelerControllerFactory> factoryMock = mockStatic(SchuelerControllerFactory.class)) {
			factoryMock.when(() -> SchuelerControllerFactory.withReadAccess(request)).thenThrow(error);

			assertThatThrownBy(() -> cut.getSchuelerStammdatenMultiple(SCHEMA, ids, request)).isSameAs(error);
		}
	}

}
