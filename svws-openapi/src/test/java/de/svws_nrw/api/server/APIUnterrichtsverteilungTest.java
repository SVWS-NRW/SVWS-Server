package de.svws_nrw.api.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.Test;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.BenutzerApiPrincipal;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.uv.schueler.UvSchuelerSyncRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response.Status;

class APIUnterrichtsverteilungTest {

	/* Ruft den Sync-Endpunkt mit einem angemeldeten Benutzer ohne UV-Schreibrechte auf und prüft die angeforderten Kompetenzen. */
	@Test
	void synchronisierungOhneSchreibrechtIstVerboten() {
		final var konfiguration = mock(SVWSKonfiguration.class);
		when(konfiguration.getServerMode()).thenReturn(ServerMode.DEV);
		final var benutzer = mock(Benutzer.class);
		final var principal = mock(BenutzerApiPrincipal.class);
		when(principal.getUser()).thenReturn(benutzer);
		final var request = mock(HttpServletRequest.class);
		when(request.getUserPrincipal()).thenReturn(principal);
		final var api = new APIUnterrichtsverteilung();
		final var auftrag = new UvSchuelerSyncRequest();

		try (var konfigurationMock = mockStatic(SVWSKonfiguration.class)) {
			konfigurationMock.when(SVWSKonfiguration::get).thenReturn(konfiguration);
			final var fehler = assertThrows(ApiOperationException.class, () -> api.syncUvPlanungsabschnittSchueler("Test", 1L, auftrag, request));
			assertEquals(Status.FORBIDDEN, fehler.getStatus());
			verify(benutzer).pruefeKompetenz(Set.of(BenutzerKompetenz.UNTERRICHTSVERTEILUNG_ALLGEMEIN_AENDERN,
					BenutzerKompetenz.UNTERRICHTSVERTEILUNG_FUNKTIONSBEZOGEN_AENDERN));
		}
	}

}
