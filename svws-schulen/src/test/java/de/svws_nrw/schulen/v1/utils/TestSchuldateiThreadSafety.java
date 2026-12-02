package de.svws_nrw.schulen.v1.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.svws_nrw.schulen.v1.data.SchuldateiOrganisationseinheit;

/**
 * Prüft, dass die Manager der Schuldatei bei parallelen lesenden Zugriffen (z.B. durch mehrere Anfragen
 * auf dem Server) dieselben Ergebnisse liefern wie bei einem sequentiellen Zugriff. Die Manager füllen
 * intern Caches beim Lesen, daher ist dies nicht selbstverständlich.
 */
@DisplayName("Teste die Threadsicherheit der Manager der Schuldatei.")
class TestSchuldateiThreadSafety {

	private static final int ANZAHL_THREADS = 16;
	private static final int ANZAHL_ORGANISATIONSEINHEITEN = 400;
	private static final int ANZAHL_RUNDEN = 1;

	/**
	 * Führt eine Aktion aus und liefert deren Ergebnis oder den Typ der Exception als Text zurück.
	 *
	 * @param aktion   die Aktion
	 *
	 * @return das Ergebnis oder der Typ der Exception als Text
	 */
	private static String try_(final Callable<Object> aktion) {
		try {
			return String.valueOf(aktion.call());
		} catch (final Exception e) {
			return "EX:" + e.getClass().getSimpleName();
		}
	}

	/**
	 * Liest für die Organisationseinheit und das Schuljahr die Werte mit den Caches und gibt diese als Text zurück.
	 *
	 * @param manager       der Manager der Schuldatei
	 * @param schulnummer   die Schulnummer der Organisationseinheit
	 * @param jahr          das Schuljahr
	 *
	 * @return die gelesenen Werte als Text
	 */
	private static String readText(final SchuldateiManager manager, final String schulnummer, final int jahr) {
		final SchuldateiOrganisationseinheitManager m = manager.getOrganisationsheinheitManager(schulnummer);
		final StringBuilder sb = new StringBuilder();
		sb.append(try_(() -> m.getSchulformASD(jahr))).append('|');
		sb.append(try_(() -> m.getSchulart(jahr))).append('|');
		sb.append(try_(() -> m.getSchulform(jahr))).append('|');
		sb.append(try_(() -> m.getAdressManager(jahr).stream().map(a -> a.getID() + ":" + a.getFestnetznummern() + a.getEmailadressen()).toList())).append('|');
		sb.append(try_(() -> m.getHauptstandort(jahr).getID())).append('|');
		sb.append(try_(() -> m.getGliederungen(jahr).size())).append('|');
		sb.append(try_(() -> m.getEigenschaften(jahr).size())).append('|');
		sb.append(try_(() -> m.hatMerkmalAttributInSchuljahr(1, 1, jahr))).append('|');
		sb.append(try_(() -> m.hatMerkmalAttributInSchuljahr(3, 1, jahr))).append('|');
		sb.append(try_(() -> m.getArtBezeichnung(jahr))).append('|');
		sb.append(try_(() -> manager.katalogMerkmale.getEintraegeBySchuljahr(jahr).size())).append('|');
		sb.append(try_(() -> manager.katalogSchulformen.getEintragBySchuljahrAndWert(jahr, "20") == null)).append('|');
		sb.append(try_(() -> manager.katalogSchularten.getEintraegeBySchuljahrAndSchluessel(jahr, "").size()));
		return sb.toString();
	}


	@Test
	@DisplayName("Prüfe, dass parallele lesende Zugriffe dieselben Ergebnisse liefern wie sequentielle")
	void testParallelReads() throws Exception {
		final SchuldateiManager sequentiell = SchuldateiTestManager.createLocal();
		final List<String> schulnummern = new ArrayList<>();
		final List<SchuldateiOrganisationseinheit> liste = sequentiell.getList();
		for (int i = 0; i < liste.size() && schulnummern.size() < ANZAHL_ORGANISATIONSEINHEITEN; i += Math.max(1, liste.size() / ANZAHL_ORGANISATIONSEINHEITEN)) {
			schulnummern.add(liste.get(i).schulnummer);
		}
		// Erwartete Ergebnisse aus dem sequentiellen Zugriff
		final List<String> erwartet = new ArrayList<>();
		for (final String nummer : schulnummern) {
			for (int jahr = 1995; jahr <= 2035; jahr++) {
				erwartet.add(readText(sequentiell, nummer, jahr));
			}
		}
		// Paralleler Zugriff auf einen gemeinsamen Manager mit kalten Caches. Alle Threads starten gleichzeitig und
		// greifen in derselben Reihenfolge auf dieselben Einträge zu, damit das Befüllen der Caches möglichst oft kollidiert.
		final int anzahl = erwartet.size();
		for (int runde = 0; runde < ANZAHL_RUNDEN; runde++) {
			final SchuldateiManager gemeinsam = SchuldateiTestManager.createLocal();
			final ExecutorService pool = Executors.newFixedThreadPool(ANZAHL_THREADS);
			try {
				final CountDownLatch start = new CountDownLatch(1);
				final List<Future<List<String>>> futures = new ArrayList<>();
				for (int t = 0; t < ANZAHL_THREADS; t++) {
					futures.add(pool.submit(() -> {
						start.await();
						final List<String> ergebnis = new ArrayList<>();
						for (int k = 0; k < anzahl; k++) {
							ergebnis.add(readText(gemeinsam, schulnummern.get(k / 41), 1995 + (k % 41)));
						}
						return ergebnis;
					}));
				}
				start.countDown();
				for (final Future<List<String>> future : futures) {
					final List<String> ergebnis = future.get(120, TimeUnit.SECONDS);
					assertEquals(erwartet.size(), ergebnis.size());
					for (int i = 0; i < erwartet.size(); i++) {
						assertEquals(erwartet.get(i), ergebnis.get(i), "Abweichung bei Index " + i + " in Runde " + runde);
					}
				}
			} finally {
				pool.shutdownNow();
			}
		}
		assertTrue(erwartet.size() > 1000);
	}

}
