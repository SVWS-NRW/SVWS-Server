package de.svws_nrw.api.server;

import java.util.List;

import de.svws_nrw.controller.schule.katalog.stundentafel.StundentafelController;
import de.svws_nrw.controller.schule.katalog.stundentafel.StundentafelControllerFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("APIStundentafeln")
class APIStundentafelnTest {

	private static final String SCHEMA = "gymabi";

	private static final List<Long> IDS = List.of(1L, 2L);

	private final APIStundentafeln cut = new APIStundentafeln();

	@Test
	@DisplayName("deleteStundentafeln | erfordert den Löschzugriff")
	void deleteStundentafelnUsesDeleteAccess() {
		final var request = mock(HttpServletRequest.class);
		final var factory = mock(StundentafelControllerFactory.class);
		final var controller = mock(StundentafelController.class);
		final var expected = mock(Response.class);
		when(factory.getStundentafelController()).thenReturn(controller);
		when(controller.delete(IDS)).thenReturn(expected);
		try (MockedStatic<StundentafelControllerFactory> factoryMock = mockStatic(StundentafelControllerFactory.class)) {
			factoryMock.when(() -> StundentafelControllerFactory.withDeleteAccessStable(request)).thenReturn(factory);

			assertThat(cut.deleteStundentafeln(SCHEMA, IDS, request)).isSameAs(expected);
		}
	}

	@Test
	@DisplayName("deleteStundentafelFaecher | ändert den Inhalt einer Stundentafel und erfordert daher nur den Schreibzugriff")
	void deleteStundentafelFaecherUsesWriteAccess() {
		final var request = mock(HttpServletRequest.class);
		final var factory = mock(StundentafelControllerFactory.class);
		final var controller = mock(StundentafelController.class);
		final var expected = mock(Response.class);
		when(factory.getStundentafelController()).thenReturn(controller);
		when(controller.deleteFaecher(IDS)).thenReturn(expected);
		try (MockedStatic<StundentafelControllerFactory> factoryMock = mockStatic(StundentafelControllerFactory.class)) {
			factoryMock.when(() -> StundentafelControllerFactory.withWriteAccessStable(request)).thenReturn(factory);

			assertThat(cut.deleteStundentafelFaecher(SCHEMA, IDS, request)).isSameAs(expected);
		}
	}

}
