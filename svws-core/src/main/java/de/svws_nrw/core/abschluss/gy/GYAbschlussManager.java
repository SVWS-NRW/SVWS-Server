package de.svws_nrw.core.abschluss.gy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussFaecherGruppe;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussManager;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.LogLevel;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse stellt gemeinsame Hilfsmethoden für die Abschlussberechnung in der Sekundarstufe I am Gymnasium mit neunjährigem
 * Bildungsgang zur Verfügung.
 */
public final class GYAbschlussManager {

	/** Die Kursart der zweiten Fremdsprache */
	private static final @NotNull String KURSART_ZWEITE_FREMDSPRACHE = "WPIGY";

	/** Die Kursarten des Wahlpflichtunterrichts der Klassen 9 und 10, der bei den Fremdsprachen nur die dritte umfasst (§ 17 Abs. 3 APO-S I) */
	private static final @NotNull List<String> KURSARTEN_DRITTE_FREMDSPRACHE = Arrays.asList("FS3", "F3", "WPII", "SPA");

	/** Die Ziffern, die am Ende des Statistikkürzels einer Fremdsprache den Jahrgang des Beginns angeben können */
	private static final @NotNull String ZIFFERN = "0123456789";

	/** Die Klasse, ab der die erste Fremdsprache beginnt */
	private static final int BEGINN_ERSTE_FREMDSPRACHE = 5;

	/** Die Klasse, ab der die zweite Fremdsprache spätestens beginnt (§ 17 Abs. 2 APO-S I) */
	private static final int BEGINN_ZWEITE_FREMDSPRACHE = 7;

	/** Die Jahrgänge, in denen eine Note für die zweite Fremdsprache erforderlich ist */
	private static final @NotNull List<String> JAHRGAENGE_ZWEITE_FREMDSPRACHE = Arrays.asList("07", "08", "09", "10");

	/** Die Abschlüsse, welche am Ende der Klasse 9 erworben werden können: der ESA ohne und mit der Versetzung (§ 40 Abs. 4 APO-S I) */
	private static final @NotNull List<SchulabschlussAllgemeinbildend> ABSCHLUESSE_09 = Arrays.asList(SchulabschlussAllgemeinbildend.HA9A,
			SchulabschlussAllgemeinbildend.HA9);

	/** Die Abschlüsse, welche in der Klasse 10 erworben werden können (§§ 40 bis 43 APO-S I) */
	private static final @NotNull List<SchulabschlussAllgemeinbildend> ABSCHLUESSE_10 = Arrays.asList(SchulabschlussAllgemeinbildend.HA9,
			SchulabschlussAllgemeinbildend.HA10, SchulabschlussAllgemeinbildend.MSA, SchulabschlussAllgemeinbildend.MSA_Q,
			SchulabschlussAllgemeinbildend.MSA_Q1);

	/** Fremdsprachen */
	private static final @NotNull Predicate<AbschlussFach> fremdsprache = (final @NotNull AbschlussFach f) -> "E".equals(f.kuerzel)
			|| ((f.istFremdsprache != null) && f.istFremdsprache);

	private GYAbschlussManager() {
		throw new IllegalStateException("Instantiation not allowed");
	}


	/**
	 * Bestimmt die Abschlüsse, welche in dem Jahrgang am Gymnasium erworben werden können.
	 *
	 * @param jahrgang   der Jahrgang
	 *
	 * @return die Abschlüsse, leer bei Jahrgängen ohne Abschluss
	 */
	public static @NotNull List<SchulabschlussAllgemeinbildend> getAbschluesse(final String jahrgang) {
		if ("09".equals(jahrgang)) {
			return ABSCHLUESSE_09;
		}
		return "10".equals(jahrgang) ? ABSCHLUESSE_10 : new ArrayList<>();
	}


	/**
	 * Bestimmt den Jahrgang, in dem die Fremdsprache begonnen wurde, aus der Ziffer am Ende des Statistikkürzels (z.B. F7).
	 *
	 * @param fach   die Fremdsprache
	 *
	 * @return der Jahrgang oder null, wenn das Kürzel keine Angabe enthält. Die Ziffern 0 und 1 stehen für die gymnasiale Oberstufe.
	 */
	private static Integer getBeginn(final @NotNull AbschlussFach fach) {
		final @NotNull String kuerzel = (fach.kuerzelStatistik == null) ? fach.kuerzel : fach.kuerzelStatistik;
		if (kuerzel.length() < 2) {
			return null;
		}
		final int ziffer = ZIFFERN.indexOf(kuerzel.substring(kuerzel.length() - 1));
		if (ziffer < 0) {
			return null;
		}
		return (ziffer < 2) ? (10 + ziffer) : ziffer;
	}


	private static boolean istVergeben(final @NotNull List<AbschlussFach> fremdsprachen, final int position) {
		for (final @NotNull AbschlussFach fach : fremdsprachen) {
			if ((fach.positionSprachenfolge != null) && (fach.positionSprachenfolge == position)) {
				return true;
			}
		}
		return false;
	}


	/**
	 * Bestimmt die Position, an der die Fremdsprache nach ihrem Beginn regulär steht: ab der Klasse 5 die erste, ab der Klasse 6 (GY8) oder 7
	 * (GY9) die zweite und danach die dritte. Eine Fremdsprache im Wahlpflichtunterricht der Klassen 9 und 10 ist unabhängig davon die dritte.
	 * Ohne Angabe zum Beginn ist Englisch die erste Fremdsprache und eine Fremdsprache mit der Kursart WPIGY die zweite.
	 *
	 * @param fach   die Fremdsprache
	 *
	 * @return die Position oder 0, wenn sich diese nicht bestimmen lässt
	 */
	private static int getPositionNachBeginn(final @NotNull AbschlussFach fach) {
		if (KURSARTEN_DRITTE_FREMDSPRACHE.contains(fach.kursart)) {
			return 3;
		}
		final Integer beginn = getBeginn(fach);
		if (beginn != null) {
			if (beginn <= BEGINN_ERSTE_FREMDSPRACHE) {
				return 1;
			}
			return (beginn <= BEGINN_ZWEITE_FREMDSPRACHE) ? 2 : 3;
		}
		if ("E".equals(fach.kuerzel)) {
			return 1;
		}
		return KURSART_ZWEITE_FREMDSPRACHE.equals(fach.kursart) ? 2 : 0;
	}


	/**
	 * Ergänzt die Positionen der Fremdsprachen, zu denen es keine Angabe in der Sprachenfolge des Schülers gibt, anhand ihres Beginns. Ist die
	 * Position bereits an eine andere Fremdsprache vergeben, so rückt die Fremdsprache dahinter. Die Liste muss alle Fremdsprachen des
	 * Schülers enthalten, auch solche ohne Note, da ansonsten eine andere Fremdsprache deren Position einnehmen kann. Lässt sich die erste
	 * oder zweite Position nicht eindeutig zuordnen, so bleibt die Angabe bei den betroffenen Fremdsprachen leer.
	 *
	 * @param faecher   die Fächer des Schülers
	 */
	public static void setPositionenFremdsprachen(final @NotNull List<AbschlussFach> faecher) {
		final @NotNull List<AbschlussFach> fremdsprachen = new ArrayList<>();
		final @NotNull List<AbschlussFach> ohnePosition = new ArrayList<>();
		boolean istErsteNachBeginnVorhanden = false;
		for (final @NotNull AbschlussFach fach : faecher) {
			if (!fremdsprache.test(fach)) {
				continue;
			}
			fremdsprachen.add(fach);
			if (fach.positionSprachenfolge == null) {
				ohnePosition.add(fach);
				istErsteNachBeginnVorhanden = istErsteNachBeginnVorhanden || (!"E".equals(fach.kuerzel) && (getPositionNachBeginn(fach) == 1));
			}
		}
		final boolean istErsteVergeben = istVergeben(fremdsprachen, 1);
		final boolean istZweiteVergeben = istVergeben(fremdsprachen, 2);
		for (final @NotNull AbschlussFach fach : ohnePosition) {
			int position = getPositionNachBeginn(fach);
			if ((position == 0) && istErsteVergeben && istZweiteVergeben) {
				position = 3;
			}
			if ((position == 1) && (istErsteVergeben || ("E".equals(fach.kuerzel) && istErsteNachBeginnVorhanden))) {
				position = 2;
			}
			if ((position == 2) && istZweiteVergeben) {
				position = 3;
			}
			fach.positionSprachenfolge = (position == 0) ? null : position;
		}
		removeMehrfachePosition(fremdsprachen, 1);
		removeMehrfachePosition(fremdsprachen, 2);
	}


	private static void removeMehrfachePosition(final @NotNull List<AbschlussFach> fremdsprachen, final int position) {
		final @NotNull List<AbschlussFach> betroffen = new ArrayList<>();
		boolean istMehrfach = false;
		for (final @NotNull AbschlussFach fach : fremdsprachen) {
			if ((fach.positionSprachenfolge != null) && (fach.positionSprachenfolge == position)) {
				istMehrfach = istMehrfach || (!betroffen.isEmpty() && !betroffen.get(0).kuerzel.equals(fach.kuerzel));
				betroffen.add(fach);
			}
		}
		if (istMehrfach) {
			for (final @NotNull AbschlussFach fach : betroffen) {
				fach.positionSprachenfolge = null;
			}
		}
	}


	private static AbschlussFach getFremdsprache(final @NotNull List<AbschlussFach> faecher, final int position) {
		return new Sek1AbschlussFaecherGruppe(faecher, null, null).getFach(istFremdspracheMitPosition(position));
	}


	private static @NotNull Predicate<AbschlussFach> istFremdspracheMitPosition(final int position) {
		return (final @NotNull AbschlussFach f) -> (f.positionSprachenfolge != null) && (f.positionSprachenfolge == position) && fremdsprache.test(f);
	}


	/**
	 * Bestimmt die Fächer der Fächergruppe 1 für die Versetzung: Deutsch, Mathematik sowie die erste und zweite Fremdsprache (§ 27 APO-S I).
	 *
	 * @param faecher   die Fächer des Schülers
	 *
	 * @return die Kürzel der Fächer, ohne eine zweite Fremdsprache, solange diese noch nicht begonnen wurde
	 */
	public static @NotNull List<String> getFaecherFG1(final @NotNull List<AbschlussFach> faecher) {
		final @NotNull List<String> result = new ArrayList<>();
		result.add("D");
		result.add("M");
		final AbschlussFach erste = getFremdsprache(faecher, 1);
		if (erste != null) {
			result.add(erste.kuerzel);
		}
		final AbschlussFach zweite = getFremdsprache(faecher, 2);
		if (zweite != null) {
			result.add(zweite.kuerzel);
		}
		return result;
	}


	/**
	 * Bestimmt die Fächer der Fächergruppe 1 für den MSA: Deutsch, Mathematik, Englisch und die zweite Fremdsprache als Fach des
	 * Wahlpflichtunterrichts (§§ 26 und 42 Abs. 1 APO-S I, VV 42.1). Ist Englisch die zweite Fremdsprache, so ist es die erste Fremdsprache.
	 *
	 * @param faecher   die Fächer des Schülers
	 *
	 * @return die Kürzel der Fächer
	 */
	static @NotNull List<String> getFaecherFG1MSA(final @NotNull List<AbschlussFach> faecher) {
		final @NotNull List<String> result = new ArrayList<>();
		result.addAll(Sek1AbschlussManager.FAECHER_ZP10);
		final AbschlussFach zweite = getFremdsprache(faecher, 2);
		final AbschlussFach weitere = ((zweite != null) && "E".equals(zweite.kuerzel)) ? getFremdsprache(faecher, 1) : zweite;
		if (weitere != null) {
			result.add(weitere.kuerzel);
		}
		return result;
	}


	/**
	 * Erstellt den Hinweis auf Fremdsprachen, deren Kursart zum Wahlpflichtunterricht der Klassen 9 und 10 gehört, obwohl sie nach dem
	 * Statistikkürzel bereits als erste oder zweite Fremdsprache begonnen wurden.
	 *
	 * @param faecher   die Fächer
	 *
	 * @return der Hinweis, leer, falls es keine solchen Fremdsprachen gibt
	 */
	private static @NotNull String getHinweisKursart(final @NotNull List<AbschlussFach> faecher) {
		@NotNull String result = "";
		for (final @NotNull AbschlussFach fach : faecher) {
			final Integer beginn = getBeginn(fach);
			if (fremdsprache.test(fach) && KURSARTEN_DRITTE_FREMDSPRACHE.contains(fach.kursart) && (beginn != null) && (beginn <= BEGINN_ZWEITE_FREMDSPRACHE)) {
				result += " Das Fach " + Sek1AbschlussManager.getKuerzelLog(fach) + " hat die Kursart " + fach.kursart
						+ " des Wahlpflichtunterrichts der Klassen 9 und 10, beginnt nach dem Statistikkürzel aber bereits in der Klasse " + beginn + ".";
			}
		}
		return result;
	}


	/**
	 * Prüft, ob die übergebenen Daten für eine Berechnung am Gymnasium geeignet sind, siehe {@link Sek1AbschlussManager#pruefeFaecher}. Dafür
	 * müssen Deutsch, Mathematik und die erste Fremdsprache vorhanden sein, ab der Klasse 7 auch die zweite Fremdsprache und in der Klasse 10
	 * Englisch. Die Positionen aller Fremdsprachen müssen bekannt sein, siehe {@link GYAbschlussManager#setPositionenFremdsprachen}.
	 *
	 * @param input    die Abschlussfächer
	 * @param logger   der Logger
	 *
	 * @return true, falls die Daten für eine Berechnung geeignet sind, ansonsten false
	 */
	static boolean pruefeFaecher(final @NotNull AbschlussFaecher input, final @NotNull Logger logger) {
		final boolean istKlasse10 = "10".equals(input.jahrgang);
		if (!Sek1AbschlussManager.pruefeFaecher(input, istKlasse10 ? Sek1AbschlussManager.FAECHER_ZP10 : Arrays.asList("D", "M"), logger)) {
			return false;
		}
		@NotNull String unklar = "";
		for (final @NotNull AbschlussFach fach : input.faecher) {
			if (fremdsprache.test(fach) && (fach.positionSprachenfolge == null)) {
				unklar += (unklar.isEmpty() ? "" : ", ") + Sek1AbschlussManager.getKuerzelLog(fach);
			}
		}
		final boolean istErsteVorhanden = getFremdsprache(input.faecher, 1) != null;
		final boolean istZweiteErforderlich = JAHRGAENGE_ZWEITE_FREMDSPRACHE.contains(input.jahrgang);
		if (unklar.isEmpty() && istErsteVorhanden && (!istZweiteErforderlich || (getFremdsprache(input.faecher, 2) != null))) {
			return true;
		}
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => Fehler: " + (unklar.isEmpty()
				? ("Es wurde keine Note für die " + (istErsteVorhanden ? "zweite" : "erste") + " Fremdsprache gefunden." + getHinweisKursart(input.faecher))
				: ("Die Sprachenfolge ist unklar: " + unklar + " lässt sich keiner Position eindeutig zuordnen.")));
		return false;
	}

}
