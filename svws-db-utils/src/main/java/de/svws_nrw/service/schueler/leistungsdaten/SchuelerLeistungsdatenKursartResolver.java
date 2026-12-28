package de.svws_nrw.service.schueler.leistungsdaten;

import de.svws_nrw.asd.types.kurse.ZulaessigeKursart;
import de.svws_nrw.core.types.gost.GostHalbjahr;
import de.svws_nrw.core.types.gost.GostKursart;
import de.svws_nrw.db.dto.current.schild.kurse.DTOKurs;
import de.svws_nrw.db.dto.current.schild.schueler.DTOSchuelerLeistungsdaten;

/**
 * Bestimmt Kursart, Abiturfach und Fachlehrer der Leistungsdaten, wenn ein Kurs zugeordnet
 * oder eine Kursart gesetzt wird.
 *
 * <p>In der EF gibt es noch kein Abiturfach, es wird bei einem Grundkurs daher entfernt. In der Q1 ergibt das dritte bis fünfte Abiturfach
 * die Kursart GKS, da diese Fächer immer schriftlich belegt werden. Die Kursarten AB3 bis AB5 werden dort nicht automatisch gesetzt.</p>
 */
public final class SchuelerLeistungsdatenKursartResolver {

	private static final String ABIFACH_1 = "1";
	private static final String ABIFACH_2 = "2";
	private static final String ABIFACH_3 = "3";
	private static final String ABIFACH_4 = "4";
	private static final String ABIFACH_5 = "5";

	/**
	 * Die Kursart und das Abiturfach von Leistungsdaten.
	 *
	 * @param kursart   das Kürzel der Kursart
	 * @param abifach   das Abiturfach oder null
	 */
	public record KursartUndAbifach(String kursart, String abifach) { }

	private SchuelerLeistungsdatenKursartResolver() {
		// Nur statische Methoden
	}

	/**
	 * Ordnet die Leistungsdaten dem Kurs zu. Der Fachlehrer wird auf den Lehrer des Kurses gesetzt, die
	 * Schulnummer bei externem Unterricht auf die des Kurses. Weicht die allgemeine Kursart des Kurses von der der
	 * Leistungsdaten ab, so werden Kursart und ggf. Abiturfach angepasst. Bei der allgemeinen Kursart DK bleibt die
	 * Kursart E erhalten, sonst wird G gesetzt.
	 *
	 * @param entity      die Leistungsdaten
	 * @param kurs        der Kurs, dem die Leistungsdaten zugeordnet werden
	 * @param schuljahr   das Schuljahr des Lernabschnitts der Leistungsdaten
	 * @param jahrgang    der Statistik-Jahrgang des Lernabschnitts der Leistungsdaten oder null
	 */
	public static void assignKurs(final DTOSchuelerLeistungsdaten entity, final DTOKurs kurs, final int schuljahr, final String jahrgang) {
		entity.Fachlehrer_ID = kurs.Lehrer_ID;
		entity.Kurs_ID = kurs.ID;
		entity.SchulNr = kurs.SchulNr;
		if (hatAbweichendeKursart(entity, kurs)) {
			entity.KursartAllg = kurs.KursartAllg;
			entity.Kursart = determineKursart(entity, kurs.KursartAllg, schuljahr, jahrgang);
		}
	}

	/**
	 * Setzt die Kursart und die zugehörige allgemeine Kursart der Leistungsdaten.
	 *
	 * @param entity      die Leistungsdaten
	 * @param kursart     die zu setzende Kursart
	 * @param schuljahr   das Schuljahr des Lernabschnitts der Leistungsdaten
	 */
	public static void assignKursart(final DTOSchuelerLeistungsdaten entity, final ZulaessigeKursart kursart, final int schuljahr) {
		final var daten = kursart.daten(schuljahr);
		entity.Kursart = daten.kuerzel;
		entity.KursartAllg = (daten.kuerzelAllg == null) ? daten.kuerzel : daten.kuerzelAllg;
	}

	/**
	 * Bestimmt, welche Kursart und welches Abiturfach Leistungsdaten bekommen, wenn sich die allgemeine Kursart ihres
	 * Kurses ändert. Es gelten dieselben Regeln wie beim Zuordnen zu einem Kurs.
	 *
	 * @param kursartAllg   die neue allgemeine Kursart des Kurses
	 * @param kursart       die bisherige Kursart der Leistungsdaten oder null
	 * @param abifach       das bisherige Abiturfach der Leistungsdaten oder null
	 * @param schuljahr     das Schuljahr des Kurses
	 * @param jahrgang      der Statistik-Jahrgang des Lernabschnitts der Leistungsdaten oder null
	 *
	 * @return die Kursart und das Abiturfach
	 */
	public static KursartUndAbifach resolve(final String kursartAllg, final String kursart, final String abifach, final int schuljahr,
			final String jahrgang) {
		final var entity = new DTOSchuelerLeistungsdaten(-1L, -1L, -1L);
		entity.Kursart = kursart;
		entity.AbiFach = abifach;
		final var kursartNeu = determineKursart(entity, kursartAllg, schuljahr, jahrgang);

		return new KursartUndAbifach(kursartNeu, entity.AbiFach);
	}

	/**
	 * Gibt zurück, ob der Jahrgang die Einführungsphase der gymnasialen Oberstufe ist.
	 *
	 * @param jahrgang   der Statistik-Jahrgang oder null
	 *
	 * @return true, wenn es die EF ist
	 */
	static boolean isEinfuehrungsphase(final String jahrgang) {
		return GostHalbjahr.EF1.jahrgang.equals(jahrgang);
	}

	/**
	 * Gibt zurück, ob die Kursart ein Abiturfach voraussetzt (LK1, LK2, AB3, AB4 oder AB5).
	 *
	 * @param kursart   die Kursart oder null
	 *
	 * @return true, wenn die Kursart ein Abiturfach voraussetzt
	 */
	static boolean isAbiturfachKursart(final ZulaessigeKursart kursart) {
		return (kursart == ZulaessigeKursart.LK1) || (kursart == ZulaessigeKursart.LK2) || (kursart == ZulaessigeKursart.AB3)
				|| (kursart == ZulaessigeKursart.AB4) || (kursart == ZulaessigeKursart.AB5);
	}

	/**
	 * Gibt zurück, ob die allgemeine Kursart ein Leistungskurs der gymnasialen Oberstufe ist.
	 *
	 * @param kursartAllg   die allgemeine Kursart oder null
	 *
	 * @return true, wenn es ein Leistungskurs ist
	 */
	static boolean isLeistungskurs(final String kursartAllg) {
		return GostKursart.fromKuerzel(kursartAllg) == GostKursart.LK;
	}

	private static boolean hatAbweichendeKursart(final DTOSchuelerLeistungsdaten entity, final DTOKurs kurs) {
		return (kurs.KursartAllg != null) && !kurs.KursartAllg.equals(entity.KursartAllg);
	}

	private static String determineKursart(final DTOSchuelerLeistungsdaten entity, final String kursartAllg, final int schuljahr,
			final String jahrgang) {
		final var kuerzelE = ZulaessigeKursart.E.daten(schuljahr);
		final var kuerzelG = ZulaessigeKursart.G.daten(schuljahr);
		if (kursartAllg.equals(kuerzelE.kuerzel)) {
			return kuerzelE.kuerzel;
		}
		if (kursartAllg.equals(kuerzelG.kuerzel)) {
			return kuerzelG.kuerzel;
		}
		// Die Kursart E gehört auch zur allgemeinen Kursart DK und bleibt daher erhalten
		if (kursartAllg.equals(kuerzelE.kuerzelAllg)) {
			return kuerzelE.kuerzel.equals(entity.Kursart) ? kuerzelE.kuerzel : kuerzelG.kuerzel;
		}
		if (kursartAllg.equals(ZulaessigeKursart.GKM.daten(schuljahr).kuerzelAllg)) {
			return determineGrundkursart(entity, schuljahr, jahrgang);
		}
		if (kursartAllg.equals(ZulaessigeKursart.LK1.daten(schuljahr).kuerzelAllg)) {
			return determineLeistungskursart(entity, schuljahr);
		}

		return determineErsteZulaessigeKursart(kursartAllg, schuljahr);
	}

	// Bestimmt die Grundkursart. Dabei wird das Abiturfach 1 oder 2 entfernt, weil diese nur für Leistungskurse gelten, in der EF jedes Abiturfach.
	private static String determineGrundkursart(final DTOSchuelerLeistungsdaten entity, final int schuljahr, final String jahrgang) {
		if (isEinfuehrungsphase(jahrgang) || ABIFACH_1.equals(entity.AbiFach) || ABIFACH_2.equals(entity.AbiFach)) {
			entity.AbiFach = null;
		}
		final var kursart = determineGrundkursartByAbifach(entity.AbiFach, schuljahr, jahrgang);

		return kursart.daten(schuljahr).kuerzel;
	}

	private static ZulaessigeKursart determineGrundkursartByAbifach(final String abifach, final int schuljahr, final String jahrgang) {
		final boolean isAbifach3Bis5 = ABIFACH_3.equals(abifach) || ABIFACH_4.equals(abifach) || ABIFACH_5.equals(abifach);
		if (isAbifach3Bis5 && GostHalbjahr.Q11.jahrgang.equals(jahrgang)) {
			return ZulaessigeKursart.GKS;
		}
		if (ABIFACH_3.equals(abifach)) {
			return ZulaessigeKursart.AB3;
		}
		if (ABIFACH_4.equals(abifach)) {
			return ZulaessigeKursart.AB4;
		}
		// Das 5. Abiturfach ist als Grundkurs schriftlich, die Kursart AB5 gibt es erst ab dem Schuljahr 2028/29
		if (ABIFACH_5.equals(abifach)) {
			return (ZulaessigeKursart.AB5.daten(schuljahr) == null) ? ZulaessigeKursart.GKS : ZulaessigeKursart.AB5;
		}

		return ZulaessigeKursart.GKM;
	}

	// Bestimmt die Leistungskursart. Ist kein Abiturfach gesetzt, so wird das Abiturfach 1 gesetzt.
	private static String determineLeistungskursart(final DTOSchuelerLeistungsdaten entity, final int schuljahr) {
		final var kursart = ABIFACH_2.equals(entity.AbiFach) ? ZulaessigeKursart.LK2 : ZulaessigeKursart.LK1;
		if (entity.AbiFach == null) {
			entity.AbiFach = ABIFACH_1;
		}

		return kursart.daten(schuljahr).kuerzel;
	}

	private static String determineErsteZulaessigeKursart(final String kursartAllg, final int schuljahr) {
		final var kursarten = ZulaessigeKursart.getByAllgemeinerKursart(schuljahr, kursartAllg);

		return kursarten.isEmpty() ? null : kursarten.getFirst().daten(schuljahr).kuerzel;
	}

}
