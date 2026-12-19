package de.svws_nrw.service.uv.schueler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.jboss.resteasy.core.ResteasyContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.svws_nrw.config.SVWSKonfiguration;
import de.svws_nrw.core.data.uv.UvPlanungsabschnitt;
import de.svws_nrw.db.Benutzer;
import de.svws_nrw.db.DBConfig;
import de.svws_nrw.db.DBDriver;
import de.svws_nrw.db.DBEntityManager;
import de.svws_nrw.db.PersistenceUnits;
import de.svws_nrw.repo.klassen.KlassenRepository;
import de.svws_nrw.repo.schule.kataloge.jahrgang.JahrgangRepository;
import de.svws_nrw.repo.uv.schueler.UvPlanungsabschnittSchuelerRepositoryImpl;
import de.svws_nrw.repo.uv.schueler.UvSchuelergruppeSchuelerRepositoryImpl;
import de.svws_nrw.service.schule.SchuljahresabschnittService;
import de.svws_nrw.service.uv.UvUnterrichtsstrukturService;
import de.svws_nrw.service.uv.klassen.UvKlasseService;
import de.svws_nrw.service.uv.planungsabschnitte.UvPlanungsabschnittService;
import jakarta.servlet.http.HttpServletRequest;

class UvSchuelerSyncRollbackTest {

	/* Prüft über eine zweite Verbindung, dass ein später Fehler die bereits ausgeführte Gruppenlöschung zurückrollt. */
	@Test
	void fehlerNachGruppenloeschungErhaeltZuordnungen(@TempDir final Path verzeichnis) throws Exception {
		final String datei = verzeichnis.resolve("uv.sqlite").toString();
		final String url = "jdbc:sqlite:" + datei;
		erstelleTestdaten(url);
		final var config = new DBConfig(PersistenceUnits.SVWS_DB, DBDriver.SQLITE, datei, null, false, "", "", false, false);
		final var konfiguration = mock(SVWSKonfiguration.class);
		try (var konfigurationMock = mockStatic(SVWSKonfiguration.class)) {
			konfigurationMock.when(SVWSKonfiguration::get).thenReturn(konfiguration);
			try (var conn = Benutzer.create(config).getEntityManager()) {
				final var request = mock(HttpServletRequest.class);
				when(request.getAttribute("connection")).thenReturn(conn);
				ResteasyContext.pushContext(HttpServletRequest.class, request);
				try {
					pruefeRollback(conn);
				} finally {
					ResteasyContext.clearContextData();
				}
			}
		}

		try (var verbindung = DriverManager.getConnection(url); var statement = verbindung.createStatement();
				var zeilen = statement.executeQuery("SELECT Schueler_ID FROM UV_Schuelergruppen_Schueler ORDER BY Schueler_ID")) {
			final var ids = new ArrayList<Long>();
			while (zeilen.next()) {
				ids.add(zeilen.getLong(1));
			}
			assertEquals(List.of(2L, 3L), ids);
		}
	}

	/* Legt ausschließlich die beiden von den Sammelabfragen benötigten Tabellen in der temporären Datenbank an. */
	private static void erstelleTestdaten(final String url) throws SQLException {
		try (var verbindung = DriverManager.getConnection(url); var statement = verbindung.createStatement()) {
			statement.executeUpdate("CREATE TABLE UV_Planungsabschnitte_Schueler (Planungsabschnitt_ID INTEGER, Schueler_ID INTEGER, "
					+ "Jahrgang_ID INTEGER, Klasse_ID INTEGER, PRIMARY KEY (Planungsabschnitt_ID, Schueler_ID))");
			statement.executeUpdate("CREATE TABLE UV_Schuelergruppen_Schueler (Schuelergruppe_ID INTEGER, Schueler_ID INTEGER, "
					+ "Planungsabschnitt_ID INTEGER, PRIMARY KEY (Schuelergruppe_ID, Schueler_ID))");
			statement.executeUpdate("INSERT INTO UV_Planungsabschnitte_Schueler VALUES (1, 2, 5, NULL), (1, 3, 5, NULL)");
			statement.executeUpdate("INSERT INTO UV_Schuelergruppen_Schueler VALUES (4, 2, 1), (6, 3, 1)");
		}
	}

	/* Führt beide Sammelabfragen aus und provoziert beim Nachladen der Schülerstammdaten einen Fehler nach dem Flush. */
	private static void pruefeRollback(final DBEntityManager conn) {
		final var plan = new UvPlanungsabschnitt();
		plan.id = 1L;
		final var planungsabschnittService = mock(UvPlanungsabschnittService.class);
		when(planungsabschnittService.get(1L)).thenReturn(plan);
		final var schuelerRepository = spy(new UvPlanungsabschnittSchuelerRepositoryImpl(conn));
		final var gruppenRepository = new UvSchuelergruppeSchuelerRepositoryImpl(conn);
		final var fehler = new IllegalStateException("Fehler nach dem Entfernen der Gruppenzuordnungen");
		doAnswer(aufruf -> {
			conn.transactionFlush();
			assertEquals(0, conn.queryNative("SELECT Schueler_ID FROM UV_Schuelergruppen_Schueler").size());
			throw fehler;
		}).when(schuelerRepository).getSchuelerByIds(anyCollection());

		final var syncService = new UvPlanungsabschnittSchuelerSyncService(mock(SchuljahresabschnittService.class),
				mock(JahrgangRepository.class), mock(KlassenRepository.class), schuelerRepository, planungsabschnittService,
				new UvPlanungsabschnittSchuelerService(schuelerRepository), mock(UvKlasseService.class), mock(UvUnterrichtsstrukturService.class),
				mock(UvSchuelergruppeService.class), new UvSchuelergruppeSchuelerService(gruppenRepository));
		final var auftrag = new UvSchuelerSyncRequest();
		auftrag.idsZuEntfernen.addAll(List.of(2L, 3L));

		assertSame(fehler, assertThrows(IllegalStateException.class, () -> syncService.synchronisiereSchueler(1L, auftrag)));
		assertFalse(conn.hasActiveTransaction());
	}

}
