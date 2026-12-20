package de.svws_nrw.module.reporting.types.stundenplanung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.svws_nrw.core.types.Wochentag;

/**
 * Tests des Rasters, das der Stundenplan für die Ausgabe in den Stundenplanvorlagen aufbaut.
 * <p>Das Raster ist ein vollständiges Gitter aus allen Stundennummern und allen Wochentagen des Zeitrasters. Fehlt an einem Tag eine Stunde, die
 * an anderen Tagen vorhanden ist, muss die Zelle trotzdem eine Rasterstunde tragen, denn die Vorlagen fragen jede Zelle nach ihren Unterrichten.
 * Zudem muss das Pausenraster die Lücke ohne fehlende Zeitangaben überbrücken, damit Pausenzeiten in der Lücke erhalten bleiben (#4713).</p>
 * <p>Jede Stunde dauert 45 Minuten, die Stunden beginnen stündlich ab 8 Uhr. Die Spalte 0 ist Montag, die Spalte 1 Dienstag.</p>
 */
class TestReportingStundenplanungStundenplan {

	/** Der Index der Spalte für Montag im Raster. */
	private static final int SPALTE_MONTAG = 0;

	/** Der Index der Spalte für Dienstag im Raster. */
	private static final int SPALTE_DIENSTAG = 1;


	/**
	 * Liefert den Beginn einer Stunde in Minuten seit 0 Uhr.
	 *
	 * @param stunde Die Stunde im Unterrichtsraster.
	 *
	 * @return Der Beginn der Stunde.
	 */
	private static int beginn(final int stunde) {
		return 480 + ((stunde - 1) * 60);
	}

	/**
	 * Liefert das Ende einer Stunde in Minuten seit 0 Uhr.
	 *
	 * @param stunde Die Stunde im Unterrichtsraster.
	 *
	 * @return Das Ende der Stunde.
	 */
	private static int ende(final int stunde) {
		return beginn(stunde) + 45;
	}

	/**
	 * Erzeugt die Rasterstunden für einen Wochentag.
	 *
	 * @param wochentag Der Wochentag.
	 * @param stunden   Die Stunden, die an diesem Tag im Zeitraster vorhanden sind.
	 *
	 * @return Die Rasterstunden ohne Unterrichte.
	 */
	private static List<ReportingStundenplanungUnterrichtsrasterstunde> rasterstunden(final Wochentag wochentag, final int... stunden) {
		final List<ReportingStundenplanungUnterrichtsrasterstunde> result = new ArrayList<>();
		for (final int stunde : stunden) {
			result.add(new ReportingStundenplanungUnterrichtsrasterstunde((wochentag.id * 100L) + stunde, null, beginn(stunde), ende(stunde), stunde,
					wochentag, new ArrayList<>()));
		}
		return result;
	}

	/**
	 * Erzeugt einen Stundenplan mit den angegebenen Stunden am Montag und Dienstag.
	 *
	 * @param stundenMontag   Die Stunden am Montag.
	 * @param stundenDienstag Die Stunden am Dienstag.
	 * @param pausenzeiten    Die Pausenzeiten des Stundenplans.
	 *
	 * @return Der Stundenplan.
	 */
	private static ReportingStundenplanungStundenplan stundenplan(final int[] stundenMontag, final int[] stundenDienstag,
			final List<ReportingStundenplanungPausenzeit> pausenzeiten) {
		final List<ReportingStundenplanungUnterrichtsrasterstunde> rasterstunden = new ArrayList<>();
		rasterstunden.addAll(rasterstunden(Wochentag.MONTAG, stundenMontag));
		rasterstunden.addAll(rasterstunden(Wochentag.DIENSTAG, stundenDienstag));
		return new ReportingStundenplanungStundenplan("Test", "", "", 1L, pausenzeiten, new ArrayList<>(), null, 1, null, rasterstunden);
	}

	/**
	 * Erzeugt eine Pausenzeit am Dienstag.
	 *
	 * @param beginn Der Beginn der Pausenzeit in Minuten seit 0 Uhr.
	 * @param ende   Das Ende der Pausenzeit in Minuten seit 0 Uhr.
	 *
	 * @return Die Pausenzeit.
	 */
	private static ReportingStundenplanungPausenzeit pausenzeitDienstag(final int beginn, final int ende) {
		return new ReportingStundenplanungPausenzeit(1L, null, "Pause", beginn, ende, new ArrayList<>(), new ArrayList<>(), Wochentag.DIENSTAG);
	}

	/**
	 * Liefert die Zelle des Unterrichtsrasters.
	 *
	 * @param plan   Der Stundenplan.
	 * @param zeile  Der Index der Zeile im Unterrichtsraster.
	 * @param spalte Der Index der Spalte.
	 *
	 * @return Die Zelle.
	 */
	private static ReportingStundenplanungRasterElement unterrichtszelle(final ReportingStundenplanungStundenplan plan, final int zeile, final int spalte) {
		return plan.rasterUnterrichteNachStundeUndTagen().get(zeile).rasterElemente().get(spalte);
	}

	/**
	 * Liefert die Zelle des Pausenrasters. Die Pausenzeile mit dem Index i liegt vor der Unterrichtszeile mit dem Index i.
	 *
	 * @param plan   Der Stundenplan.
	 * @param zeile  Der Index der Zeile im Pausenraster.
	 * @param spalte Der Index der Spalte.
	 *
	 * @return Die Zelle.
	 */
	private static ReportingStundenplanungRasterElement pausenzelle(final ReportingStundenplanungStundenplan plan, final int zeile, final int spalte) {
		return plan.rasterPausenNachStundeUndTagen().get(zeile).rasterElemente().get(spalte);
	}

	/**
	 * Zählt, in wie vielen Zellen beider Raster die Pausenzeit eingetragen ist.
	 *
	 * @param plan       Der Stundenplan.
	 * @param pausenzeit Die Pausenzeit.
	 *
	 * @return Die Anzahl der Zellen.
	 */
	private static long anzahlZellenMitPausenzeit(final ReportingStundenplanungStundenplan plan, final ReportingStundenplanungPausenzeit pausenzeit) {
		final List<ReportingStundenplanungRasterZeile> zeilen = new ArrayList<>(plan.rasterUnterrichteNachStundeUndTagen());
		zeilen.addAll(plan.rasterPausenNachStundeUndTagen());
		return zeilen.stream()
				.flatMap(z -> z.rasterElemente().stream())
				.filter(e -> e.pausenzeiten().contains(pausenzeit))
				.count();
	}

	/**
	 * Prüft, dass die Zelle einer fehlenden Stunde eine Rasterstunde ohne Unterrichte mit Wochentag, Stunde und einem Zeitpunkt ohne Dauer trägt.
	 *
	 * @param zelle     Die Zelle der fehlenden Stunde.
	 * @param stunde    Die fehlende Stunde.
	 * @param zeitpunkt Der erwartete Zeitpunkt in Minuten seit 0 Uhr.
	 */
	private static void pruefePlatzhalter(final ReportingStundenplanungRasterElement zelle, final int stunde, final int zeitpunkt) {
		final ReportingStundenplanungUnterrichtsrasterstunde rasterstunde = zelle.unterrichtsrasterstunde();
		assertNotNull(rasterstunde);
		assertTrue(rasterstunde.unterrichte().isEmpty());
		assertTrue(rasterstunde.unterrichteSchueler(1L, 0, true).isEmpty());
		assertTrue(rasterstunde.unterrichteLehrkraefte(List.of(1L), 0, true).isEmpty());
		assertEquals(Wochentag.DIENSTAG, zelle.wochentag());
		assertEquals(stunde, zelle.zeilennummer());
		assertEquals(zeitpunkt, zelle.beginn());
		assertEquals(zeitpunkt, zelle.ende());
		assertEquals(0, zelle.dauerInMinuten());
	}


	@Test
	void lueckeMittenAmTag() {
		final ReportingStundenplanungPausenzeit pause = pausenzeitDienstag(ende(1) + 15, beginn(3) - 10);
		final ReportingStundenplanungStundenplan plan = stundenplan(new int[] { 1, 2, 3 }, new int[] { 1, 3 }, List.of(pause));

		pruefePlatzhalter(unterrichtszelle(plan, 1, SPALTE_DIENSTAG), 2, ende(1));

		// Die Pause vor der Lücke hat keine Dauer, die Pause danach überbrückt die Lücke bis zur nächsten vorhandenen Stunde.
		final ReportingStundenplanungRasterElement pauseVorLuecke = pausenzelle(plan, 1, SPALTE_DIENSTAG);
		assertEquals(Wochentag.DIENSTAG, pauseVorLuecke.wochentag());
		assertEquals(0, pauseVorLuecke.dauerInMinuten());
		final ReportingStundenplanungRasterElement pauseNachLuecke = pausenzelle(plan, 2, SPALTE_DIENSTAG);
		assertEquals(Wochentag.DIENSTAG, pauseNachLuecke.wochentag());
		assertEquals(ende(1), pauseNachLuecke.beginn());
		assertEquals(beginn(3), pauseNachLuecke.ende());

		// Die Pausenzeit in der Lücke ist genau einmal und dort zugeordnet.
		assertTrue(pauseNachLuecke.pausenzeiten().contains(pause));
		assertEquals(1, anzahlZellenMitPausenzeit(plan, pause));
	}

	@Test
	void lueckeAmErstenWochentag() {
		final ReportingStundenplanungPausenzeit pause = pausenzeitDienstag(beginn(2) + 5, beginn(2) + 15);
		final ReportingStundenplanungStundenplan plan = stundenplan(new int[] { 1, 3 }, new int[] { 1, 2, 3 }, List.of(pause));

		assertEquals(List.of(1, 2, 3), plan.unterrichtsrasterStundennummern());
		assertTrue(unterrichtszelle(plan, 1, SPALTE_DIENSTAG).pausenzeiten().contains(pause));
		assertEquals(1, anzahlZellenMitPausenzeit(plan, pause));
	}

	@Test
	void lueckeAmTagesanfang() {
		final ReportingStundenplanungStundenplan plan = stundenplan(new int[] { 1, 2, 3 }, new int[] { 2, 3 }, new ArrayList<>());

		pruefePlatzhalter(unterrichtszelle(plan, 0, SPALTE_DIENSTAG), 1, beginn(2));
		assertEquals(beginn(2), pausenzelle(plan, 1, SPALTE_DIENSTAG).beginn());
	}

	@Test
	void lueckeAmTagesende() {
		final ReportingStundenplanungStundenplan plan = stundenplan(new int[] { 1, 2, 3 }, new int[] { 1, 2 }, new ArrayList<>());

		pruefePlatzhalter(unterrichtszelle(plan, 2, SPALTE_DIENSTAG), 3, ende(2));
		final ReportingStundenplanungRasterElement letztePause = pausenzelle(plan, 3, SPALTE_DIENSTAG);
		assertEquals(Wochentag.DIENSTAG, letztePause.wochentag());
		assertEquals(ende(2), letztePause.beginn());
	}

	@Test
	void zweiLueckenHintereinander() {
		final ReportingStundenplanungPausenzeit pause = pausenzeitDienstag(beginn(3), ende(3));
		final ReportingStundenplanungStundenplan plan = stundenplan(new int[] { 1, 2, 3, 4 }, new int[] { 1, 4 }, List.of(pause));

		pruefePlatzhalter(unterrichtszelle(plan, 1, SPALTE_DIENSTAG), 2, ende(1));
		pruefePlatzhalter(unterrichtszelle(plan, 2, SPALTE_DIENSTAG), 3, ende(1));
		final ReportingStundenplanungRasterElement pauseVorStunde4 = pausenzelle(plan, 3, SPALTE_DIENSTAG);
		assertEquals(ende(1), pauseVorStunde4.beginn());
		assertEquals(beginn(4), pauseVorStunde4.ende());
		assertTrue(pauseVorStunde4.pausenzeiten().contains(pause));
		assertEquals(1, anzahlZellenMitPausenzeit(plan, pause));
	}

	@Test
	void platzhalterNichtInRasterstunden() {
		final ReportingStundenplanungStundenplan plan = stundenplan(new int[] { 1, 2, 3 }, new int[] { 1, 3 }, new ArrayList<>());

		assertEquals(5, plan.unterrichtsrasterstunden().size());
		assertTrue(plan.unterrichtsrasterstunden().stream().allMatch(r -> r.id() > 0));
		assertNull(plan.unterrichtsrasterstunde(Wochentag.DIENSTAG, 2));
	}

	@Test
	void vollstaendigesRaster() {
		final ReportingStundenplanungStundenplan plan = stundenplan(new int[] { 1, 2, 3 }, new int[] { 1, 2, 3 }, new ArrayList<>());

		for (int zeile = 0; zeile < 3; zeile++) {
			final int stunde = zeile + 1;
			assertSame(plan.unterrichtsrasterstunde(Wochentag.MONTAG, stunde), unterrichtszelle(plan, zeile, SPALTE_MONTAG).unterrichtsrasterstunde());
			assertSame(plan.unterrichtsrasterstunde(Wochentag.DIENSTAG, stunde), unterrichtszelle(plan, zeile, SPALTE_DIENSTAG).unterrichtsrasterstunde());
		}
		assertEquals(ende(1), pausenzelle(plan, 1, SPALTE_DIENSTAG).beginn());
		assertEquals(beginn(2), pausenzelle(plan, 1, SPALTE_DIENSTAG).ende());
	}

}
