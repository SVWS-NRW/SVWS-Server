package de.svws_nrw.core.abschluss.rs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import de.svws_nrw.asd.types.schule.SchulabschlussAllgemeinbildend;
import de.svws_nrw.core.abschluss.hs.HSAbschlussManager;
import de.svws_nrw.core.abschluss.sek1.Sek1AbschlussManager;
import de.svws_nrw.core.data.abschluss.AbschlussFaecher;
import de.svws_nrw.core.logger.Logger;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse stellt gemeinsame Hilfsmethoden für die Abschlussberechnung an der Realschule zur Verfügung.
 */
public final class RSAbschlussManager {

	/** Die Fächer der Fächergruppe 1 nach § 26 APO-S I ab der Klasse 7 */
	static final @NotNull List<String> FAECHER_FG1 = Arrays.asList("D", "M", "E", "WP1");

	/** Die Schulgliederung des Hauptschulbildungsgangs, der an einer Realschule ab der Klasse 7 eingerichtet sein kann (§ 16 APO-S I) */
	private static final @NotNull String GLIEDERUNG_HAUPTSCHULBILDUNGSGANG = "H";

	/** Die Fächer Deutsch, Mathematik und Englisch */
	private static final @NotNull List<String> FAECHER_DME = Arrays.asList("D", "M", "E");

	/** Die Abschlüsse, welche am Ende der Klasse 9 erworben werden können (§ 40 APO-S I) */
	private static final @NotNull List<SchulabschlussAllgemeinbildend> ABSCHLUESSE_09 = Arrays.asList(SchulabschlussAllgemeinbildend.HA9);

	/** Die Abschlüsse, welche in der Klasse 10 erworben werden können (§§ 40 bis 43 APO-S I) */
	private static final @NotNull List<SchulabschlussAllgemeinbildend> ABSCHLUESSE_10 = Arrays.asList(SchulabschlussAllgemeinbildend.HA9,
			SchulabschlussAllgemeinbildend.HA10, SchulabschlussAllgemeinbildend.MSA, SchulabschlussAllgemeinbildend.MSA_Q);

	/** Die Abschlüsse, welche im Hauptschulbildungsgang in der Klasse 10 erworben werden können (§ 16 Abs. 4 und 5 APO-S I) */
	private static final @NotNull List<SchulabschlussAllgemeinbildend> ABSCHLUESSE_10_HAUPTSCHULBILDUNGSGANG = Arrays.asList(
			SchulabschlussAllgemeinbildend.HA9, SchulabschlussAllgemeinbildend.HA10);

	private RSAbschlussManager() {
		throw new IllegalStateException("Instantiation not allowed");
	}


	/**
	 * Gibt an, ob es sich um den Hauptschulbildungsgang an einer Realschule handelt.
	 *
	 * @param schulgliederung   das Kürzel der Schulgliederung
	 *
	 * @return true, wenn es sich um den Hauptschulbildungsgang handelt
	 */
	public static boolean istHauptschulbildungsgang(final String schulgliederung) {
		return GLIEDERUNG_HAUPTSCHULBILDUNGSGANG.equals(schulgliederung);
	}


	/**
	 * Bestimmt die Fächer der Fächergruppe 1 für die Versetzung. Das Fach des Wahlpflichtunterrichts gehört erst ab
	 * der Klasse 7 dazu. Im Hauptschulbildungsgang gelten die Fächer der Hauptschule, in der Klasse 10 die für den EESA.
	 *
	 * @param jahrgang          der Jahrgang
	 * @param schulgliederung   das Kürzel der Schulgliederung
	 *
	 * @return die Kürzel der Fächer
	 */
	public static @NotNull List<String> getFaecherFG1(final String jahrgang, final String schulgliederung) {
		if (istHauptschulbildungsgang(schulgliederung)) {
			return HSAbschlussManager.getFaecherFG1(jahrgang, HSAbschlussManager.TYP_A);
		}
		return "06".equals(jahrgang) ? FAECHER_DME : FAECHER_FG1;
	}


	/**
	 * Bestimmt die Abschlüsse, welche in dem Jahrgang an der Realschule erworben werden können.
	 *
	 * @param jahrgang          der Jahrgang
	 * @param schulgliederung   das Kürzel der Schulgliederung
	 *
	 * @return die Abschlüsse, leer bei Jahrgängen ohne Abschluss
	 */
	public static @NotNull List<SchulabschlussAllgemeinbildend> getAbschluesse(final String jahrgang, final String schulgliederung) {
		if ("09".equals(jahrgang)) {
			return ABSCHLUESSE_09;
		}
		if (!"10".equals(jahrgang)) {
			return new ArrayList<>();
		}
		return istHauptschulbildungsgang(schulgliederung) ? ABSCHLUESSE_10_HAUPTSCHULBILDUNGSGANG : ABSCHLUESSE_10;
	}


	/**
	 * Prüft, ob die übergebenen Daten für eine Berechnung an der Realschule geeignet sind. Dafür müssen die Fächer der Fächergruppe 1
	 * vorhanden sein, im Hauptschulbildungsgang die Fächer Deutsch, Mathematik und Englisch, siehe {@link Sek1AbschlussManager#pruefeFaecher}.
	 *
	 * @param input    die Abschlussfächer
	 * @param logger   der Logger
	 *
	 * @return true, falls die Daten für eine Berechnung geeignet sind, ansonsten false
	 */
	static boolean pruefeFaecher(final @NotNull AbschlussFaecher input, final @NotNull Logger logger) {
		return Sek1AbschlussManager.pruefeFaecher(input,
				istHauptschulbildungsgang(input.schulgliederung) ? FAECHER_DME : getFaecherFG1(input.jahrgang, input.schulgliederung), logger);
	}

}
