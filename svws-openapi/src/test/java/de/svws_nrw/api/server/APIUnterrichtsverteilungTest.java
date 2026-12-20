package de.svws_nrw.api.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.controller.uv.UvPlanungsabschnittControllerFactory;
import de.svws_nrw.core.types.ServerMode;
import de.svws_nrw.core.types.benutzer.BenutzerKompetenz;
import de.svws_nrw.data.benutzer.BenutzerApiPrincipal;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.utils.ApiOperationException;
import de.svws_nrw.service.uv.schueler.UvSchuelerSyncRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response.Status;

class APIUnterrichtsverteilungTest {

	/** Ein Aufruf eines Endpunktes mit einer fehlenden Liste (null). */
	private interface Aufruf {
		void ausfuehren(APIUnterrichtsverteilung api, HttpServletRequest request);
	}

	private static Arguments aufruf(final String name, final Aufruf aufruf) {
		return Arguments.of(name, aufruf);
	}

	/* Die Endpunkte, welche die Liste bereits vor dem Aufruf des Controllers in Primärschlüssel umwandeln. */
	private static Stream<Arguments> loeschenOhneListe() {
		return Stream.of(
				aufruf("deleteUvLerngruppenSchienen", (api, request) -> api.deleteUvLerngruppenSchienen("Test", null, request)),
				aufruf("deleteUvPlanungsabschnittLehrerMultiple", (api, request) -> api.deleteUvPlanungsabschnittLehrerMultiple("Test", 1L, null, request)),
				aufruf("deleteUvPlanungsabschnittSchuelerMultiple", (api, request) -> api.deleteUvPlanungsabschnittSchuelerMultiple("Test", 1L, null, request)),
				aufruf("deleteUvSchuelergruppeSchuelerMultiple", (api, request) -> api.deleteUvSchuelergruppeSchuelerMultiple("Test", 1L, null, request)),
				aufruf("deleteUvUnterrichtLerngruppenlehrerMultiple",
						(api, request) -> api.deleteUvUnterrichtLerngruppenlehrerMultiple("Test", null, request)),
				aufruf("deleteUvUnterrichtRaeume", (api, request) -> api.deleteUvUnterrichtRaeume("Test", null, request)));
	}

	/* Fehlt die Liste, so wird 400 geliefert. */
	@ParameterizedTest(name = "{0}")
	@MethodSource("loeschenOhneListe")
	void loeschenOhneListeIstUngueltig(final String name, final Aufruf aufruf) {
		final var request = mock(HttpServletRequest.class);
		final var api = new APIUnterrichtsverteilung();
		final var factory = mock(UvPlanungsabschnittControllerFactory.class, RETURNS_DEEP_STUBS);

		try (var factoryMock = mockStatic(UvPlanungsabschnittControllerFactory.class)) {
			factoryMock.when(() -> UvPlanungsabschnittControllerFactory.withWriteAccess(any())).thenReturn(factory);
			final var fehler = assertThrows(ApiOperationException.class, () -> aufruf.ausfuehren(api, request), name);
			assertEquals(Status.BAD_REQUEST, fehler.getStatus());
			assertEquals("Der Request darf nicht null sein.", fehler.getMessage());
		}
	}

	/* Fehlen sowohl die Berechtigung als auch die Liste, so wird 403 geliefert, da die Berechtigung zuerst geprüft wird. */
	@ParameterizedTest(name = "{0}")
	@MethodSource("loeschenOhneListe")
	void loeschenOhneListeUndSchreibrechtIstVerboten(final String name, final Aufruf aufruf) {
		final var konfiguration = mock(SVWSKonfiguration.class);
		when(konfiguration.getServerMode()).thenReturn(ServerMode.DEV);
		final var benutzer = mock(Benutzer.class);
		final var principal = mock(BenutzerApiPrincipal.class);
		when(principal.getUser()).thenReturn(benutzer);
		final var request = mock(HttpServletRequest.class);
		when(request.getUserPrincipal()).thenReturn(principal);
		final var api = new APIUnterrichtsverteilung();

		try (var konfigurationMock = mockStatic(SVWSKonfiguration.class)) {
			konfigurationMock.when(SVWSKonfiguration::get).thenReturn(konfiguration);
			final var fehler = assertThrows(ApiOperationException.class, () -> aufruf.ausfuehren(api, request), name);
			assertEquals(Status.FORBIDDEN, fehler.getStatus());
		}
	}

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
