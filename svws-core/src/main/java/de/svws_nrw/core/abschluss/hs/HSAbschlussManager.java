package de.svws_nrw.core.abschluss.hs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussManager;
import de.svws_nrw.core.data.abschluss.AbschlussFach;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse stellt gemeinsame Hilfsmethoden für die Abschlussberechnung an der Hauptschule zur Verfügung.
 */
public final class HSAbschlussManager {

	/** Die Klasse 10 Typ A, die zum Erwerb des EESA führt (§ 14 Abs. 3 Nr. 1 APO-S I) */
	public static final @NotNull String TYP_A = "A";

	/** Die Klasse 10 Typ B, die zum Erwerb des MSA führt (§ 14 Abs. 3 Nr. 2 APO-S I) */
	public static final @NotNull String TYP_B = "B";

	/** Die Bezeichnung des Lernbereichs, dessen Note beim EESA mit dem Kürzel LBAL übergeben wird */
	static final @NotNull String LERNBEREICH_LBAL = "Wirtschaft und Arbeitswelt";

	/** Die Fächer Deutsch, Mathematik und Englisch, die für jede Berechnung vorhanden sein müssen */
	static final @NotNull List<String> FAECHER_DME = Arrays.asList("D", "M", "E");

	/** Die Fächer der Fächergruppe 1, wenn Englisch zu den übrigen Fächern zählt (§ 25 Abs. 2 APO-S I) */
	static final @NotNull List<String> FAECHER_DM = Arrays.asList("D", "M");

	/** Die Fächer der Fächergruppe 1 in der Klasse 10 Typ A: Deutsch, Mathematik und die Noten der beiden Lernbereiche (VV 41.1.1) */
	static final @NotNull List<String> FAECHER_FG1_TYP_A = Arrays.asList("D", "M", "LBNW", "LBAL");

	/** Die Kursart eines Erweiterungskurses in Englisch oder Mathematik (§ 14 Abs. 2 APO-S I) */
	static final @NotNull String KURSART_ERWEITERUNGSKURS = "E_H";

	/** Die Kursart eines Grundkurses in Englisch oder Mathematik (§ 14 Abs. 2 APO-S I) */
	private static final @NotNull String KURSART_GRUNDKURS = "G_H";

	/**
	 * Die Kürzel der Fächer des Lernbereichs Wirtschaft und Arbeitswelt: Technik, Wirtschaft und Hauswirtschaft, auch als Schwerpunkte der
	 * Arbeitslehre (AH, AT, AW) bzw. von Wirtschaft und Arbeitswelt (WX, WY, WZ)
	 */
	private static final @NotNull List<String> FAECHER_LBAL = Arrays.asList("AH", "AT", "AW", "HW", "TC", "WW", "WX", "WY", "WZ");

	/** Fächer des Wahlpflichtunterrichts */
	static final @NotNull Predicate<AbschlussFach> wahlpflicht = (final @NotNull AbschlussFach f) -> (f.kursart != null) && f.kursart.startsWith("WP");

	/** Englisch oder Mathematik in einem Erweiterungskurs */
	static final @NotNull Predicate<AbschlussFach> erweiterungskurs = (final @NotNull AbschlussFach f) -> ("E".equals(f.kuerzel) || "M".equals(f.kuerzel))
			&& KURSART_ERWEITERUNGSKURS.equals(f.kursart);

	/** Englisch oder Mathematik in einem Grundkurs */
	static final @NotNull Predicate<AbschlussFach> grundkurs = (final @NotNull AbschlussFach f) -> ("E".equals(f.kuerzel) || "M".equals(f.kuerzel))
			&& KURSART_GRUNDKURS.equals(f.kursart);

	/** Fächer des Lernbereichs Wirtschaft und Arbeitswelt. Fächer des Wahlpflichtunterrichts gehören nicht dazu. */
	static final @NotNull Predicate<AbschlussFach> lernbereichAL = (final @NotNull AbschlussFach f) -> FAECHER_LBAL.contains(f.kuerzel)
			&& ((f.kursart == null) || !f.kursart.startsWith("WP"));

	private HSAbschlussManager() {
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Bestimmt die Fächer der Fächergruppe 1 für die Versetzung bzw. für den Abschluss, zu dem die Klasse 10 führt. Englisch gehört bei der
	 * Versetzung in die Klassen 9 und 10 nicht dazu (§ 25 Abs. 2 APO-S I).
	 *
	 * @param jahrgang      der Jahrgang
	 * @param typKlasse10   der Typ der Klasse 10 oder null, wenn dieser nicht bekannt ist
	 *
	 * @return die Kürzel der Fächer
	 */
	public static @NotNull List<String> getFaecherFG1(final String jahrgang, final String typKlasse10) {
		if ("08".equals(jahrgang) || "09".equals(jahrgang)) {
			return FAECHER_DM;
		}
		return ("10".equals(jahrgang) && TYP_A.equals(typKlasse10)) ? FAECHER_FG1_TYP_A : FAECHER_DME;
	}

	/**
	 * Bestimmt die Abschlüsse, welche in dem Jahrgang an der Hauptschule erworben werden können. In der Klasse 10 Typ A ist dies höchstens
	 * der EESA (§ 14 Abs. 3 APO-S I).
	 *
	 * @param jahrgang      der Jahrgang
	 * @param typKlasse10   der Typ der Klasse 10 oder null, wenn dieser nicht bekannt ist
	 *
	 * @return die Abschlüsse, leer bei Jahrgängen ohne Abschluss
	 */
	public static @NotNull List<SchulabschlussAllgemeinbildend> getAbschluesse(final String jahrgang, final String typKlasse10) {
		final @NotNull List<SchulabschlussAllgemeinbildend> result = new ArrayList<>();
		final boolean istKlasse10 = "10".equals(jahrgang);
		if (!istKlasse10 && !"09".equals(jahrgang)) {
			return result;
		}
		result.add(SchulabschlussAllgemeinbildend.HA9A);
		result.add(SchulabschlussAllgemeinbildend.HA9);
		if (istKlasse10) {
			result.add(SchulabschlussAllgemeinbildend.HA10);
			if (!TYP_A.equals(typKlasse10)) {
				result.add(SchulabschlussAllgemeinbildend.MSA);
				result.add(SchulabschlussAllgemeinbildend.MSA_Q);
			}
		}
		return result;
	}

	/**
	 * Prüft, ob die übergebenen Daten für eine Berechnung an der Hauptschule geeignet sind. Dafür müssen die Fächer Deutsch, Mathematik und
	 * Englisch vorhanden sein, siehe {@link Sek1AbschlussManager#pruefeFaecher}.
	 *
	 * @param input    die Abschlussfächer
	 * @param logger   der Logger
	 *
	 * @return true, falls die Daten für eine Berechnung geeignet sind, ansonsten false
	 */
	static boolean pruefeFaecher(final @NotNull AbschlussFaecher input, final @NotNull Logger logger) {
		return Sek1AbschlussManager.pruefeFaecher(input, FAECHER_DME, logger);
	}

}
