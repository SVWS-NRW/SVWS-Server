package de.svws_nrw.core.utils.schule;

import java.util.ArrayList;
import java.util.List;

import de.svws_nrw.asd.data.schule.FachklasseKatalogEintrag;
import de.svws_nrw.asd.data.schule.PruefungsordnungKatalogEintrag;
import de.svws_nrw.asd.types.jahrgang.Jahrgaenge;
import de.svws_nrw.asd.types.klassen.Klassenart;
import de.svws_nrw.asd.types.schule.Pruefungsordnung;
import de.svws_nrw.asd.types.schule.Schulform;
import de.svws_nrw.asd.types.schule.Schulgliederung;
import jakarta.validation.constraints.NotNull;

/**
 * Diese Klasse stellt Hilfsmethoden zur Verfügung, um die bei Klassen und Lernabschnitten zulässigen Prüfungsordnungen
 * zu bestimmen.
 * <p>
 * <b>Hintergrund:</b> Bei Klassen und Lernabschnitten wird die Prüfungsordnung als Kürzel gespeichert. Zur Kompatibilität
 * mit Schild 3 werden dabei die Kürzel aus dem Prüfungsordnungs-Katalog von Schild 3 verwendet. Diese Kürzel kodieren
 * neben der Verordnung teilweise auch die Schulform, den Bildungsgang und den Jahrgangsbereich (z.B. {@code GE/APO-SI20/5-10}
 * oder {@code APO-BK-15/E-Agrar-1}). Die Angaben zur Schulform in den Kürzeln sind historisch gewachsen und entsprechen
 * nicht immer der Schulform, an der das Kürzel verwendet wird (z.B. {@code S/AOSF-SI05/5-10} an allen Schulformen).
 * Langfristig soll diese Kodierung entfallen, da sich die benötigten Informationen aus der Schulform, der Schulgliederung,
 * dem Jahrgang und der Fachklasse ergeben.
 * <p>
 * <b>Vorgehen:</b> Welche Fassungen einer Verordnung in einem Schuljahr bei einer Schulform zulässig sind, ergibt sich aus
 * dem Core-Type {@link Pruefungsordnung} unter Berücksichtigung der Auslaufdauer
 * (siehe {@link Pruefungsordnung#getEintraegeWithAuslaufdauer(int, Schulform)}). Zu jeder zulässigen Fassung bildet diese
 * Klasse anhand fest einkodierter Regeln die Schild-Kürzel. Der Katalog von Schild 3 selbst wird dafür nicht verwendet.
 * <p>
 * <b>Regeln für die Bildung der Kürzel:</b>
 * <ul>
 *   <li><b>AO-GS</b> (G, V, PS): {@code G/AO-GS00/1-4} bzw. {@code G/AO-GS05/1-4} in den Jahrgängen 1 bis 4.</li>
 *   <li><b>AO-SI99</b>: an GE und SK {@code GE/AO-SI99/5-10} in den Jahrgängen 5 bis 10, an der Förderschule S
 *       {@code S/AO-SI99/5-9}, {@code S/AO-SI99/10A} und {@code S/AO-SI99/10B} (siehe Hauptschule).</li>
 *   <li><b>APO-SI05</b>: an GE, SK, PS und V {@code GE/APO-SI05/5-10}, an GY und SG {@code GY/APO-SI05/5-10}, an R und SR
 *       {@code R/APO-SI05/5-10}, jeweils in den Jahrgängen 5 bis 10. An H, S und V die Kürzel der Hauptschule
 *       {@code H/APO-SI05/5-9} (Jahrgänge 5 bis 9) sowie {@code H/APO-SI05/10A} und {@code H/APO-SI05/10B} (Jahrgang 10).
 *       Die Klasse 10 der Hauptschule wird nach § 14 Abs. 3 APO-S I als Typ A oder Typ B geführt. Für die Auswahl wird mit
 *       der Klassenart 1A nur Typ A und mit der Klassenart 1B nur Typ B angeboten. Bei anderen Klassenarten (z.B. AB, eine
 *       gemeinsame Klasse nach § 14 Abs. 3 Satz 2 APO-S I) oder ohne Klassenart werden beide angeboten. Die Prüfung beim
 *       Speichern berücksichtigt die Klassenart nicht.</li>
 *   <li><b>APO-SI20</b> (GE, SK, PS): {@code GE/APO-SI20/5-10} in den Jahrgängen 5 bis 10.</li>
 *   <li><b>AO-LB86</b> (S): {@code S/AO-LB86/10} im Jahrgang 10.</li>
 *   <li><b>AO-SF</b>: an allen laut Core-Type zulässigen Schulformen {@code S/AOSF-SI05/5-10}, auch an der Grundschule in
 *       den Jahrgängen 1 bis 4 und an den Förderschulen S, SR, SG sowie der Klinikschule. Nur in den Jahrgängen der
 *       gymnasialen Oberstufe wird das Kürzel nicht verwendet.</li>
 *   <li><b>APO-GOSt</b> (GE, GY, SG): {@code APO-GOSt01/11-13} und {@code APO-GOSt02/11-13} in den Jahrgängen 11 bis 13,
 *       {@code APO-GOSt(C)10/G9} (an GE {@code APO-GOSt(C)10}) in den Jahrgängen 11 bis 13, {@code APO-GOSt(B)10/G8}
 *       (auch für den G9-Bildungsgang) in den Jahrgängen EF, Q1 und Q2, an GE zusätzlich in den Jahrgängen 11 bis 13.
 *       Für die APO-GOSt(2027) existiert in Schild 3 noch kein Kürzel, vorläufig wird mit gleichen Jahrgängen wie bei der
 *       APO-GOSt(B)10 das Kürzel {@code APO-GOSt(2027)} des Core-Types verwendet.</li>
 *   <li><b>APO-WbK</b> (WB, HI): Das Kürzel richtet sich nach dem Bildungsgang (Gliederung). Für das Abendgymnasium (G02)
 *       {@code APO-WbK-00/AG} bzw. {@code APO-WBK10-AG}, für das Kolleg (K02) {@code APO-WbK-00/KL} bzw.
 *       {@code APO-WBK10-KL}. Für die Abendrealschule (R02) wird unabhängig von der Fassung {@code APO-WbK-00/AR} verwendet,
 *       da die Änderung der APO-WbK von 2010 (GV. NRW. 2010 S. 149) nur das Abendgymnasium und das Kolleg betrifft.</li>
 *   <li><b>APO-BK-15</b> (BK, SB): Das Kürzel richtet sich nach der Gliederung (Anlage und Bildungsgang), bei C13 zusätzlich
 *       nach dem Jahrgang (siehe {@link #addKuerzelAPOBK15(List, Schulform, Schulgliederung, Jahrgaenge, boolean,
 *       FachklasseKatalogEintrag)}). Bei den Fachschulen (Anlage E) existieren zusätzlich Varianten je Fachbereich bzw.
 *       Fachrichtung, die Schild 3 in die Abschlussberechnung einbezieht. Für die Auswahl wird hier nur die zur Fachklasse
 *       passende Variante angeboten, ansonsten das allgemeine Kürzel {@code APO-BK-15/E}. An der Hibernia wird für die
 *       Berufsgrundbildung und die Berufsausbildung (H01, H02) das Kürzel {@code APO-BK-15} des Core-Types verwendet.</li>
 *   <li><b>Ältere Fassungen der APO-BK</b> (APO-BK-99, -03, -11 und -13): Es werden keine Kürzel angeboten. Bei der Prüfung
 *       wird ein vorhandenes Kürzel als zulässig angesehen, wenn der Teil mit der Verordnung zu einer zulässigen Fassung
 *       passt (z.B. {@code APO-BK-13/A-FK}).</li>
 *   <li><b>Alle übrigen Fälle</b>, für die in Schild 3 kein Kürzel existiert (z.B. die Waldorf-Prüfungsordnungen): Es wird
 *       der Schlüssel des Core-Types als Kürzel verwendet (z.B. {@code PO-Waldorf-SI}).</li>
 * </ul>
 * Ist die Gliederung oder der Jahrgang nicht angegeben, so wird danach nicht eingeschränkt.
 */
public final class PruefungsordnungUtils {

	/** Die Schlüssel der älteren Fassungen, bei denen nur der Teil des Kürzels mit der Verordnung geprüft wird */
	private static final @NotNull List<String> fassungenNurVerordnungsteil = List.of("APO-BK-99", "APO-BK-03", "APO-BK-11", "APO-BK-13");

	private PruefungsordnungUtils() {
		throw new IllegalStateException("Instantiation not allowed");
	}


	/**
	 * Gibt die Kürzel der Prüfungsordnungen zurück, die in dem Schuljahr bei der Schulform, der Gliederung und dem Jahrgang
	 * zulässig sind. Die Klassenart und die Fachklasse werden dabei nicht berücksichtigt. Ist die Gliederung oder der
	 * Jahrgang nicht angegeben, so wird danach nicht eingeschränkt.
	 *
	 * @param schuljahr    das Schuljahr
	 * @param schulform    die Schulform
	 * @param gliederung   die Schulgliederung oder null
	 * @param jahrgang     der Jahrgang oder null
	 *
	 * @return die Liste der zulässigen Kürzel
	 */
	public static @NotNull List<String> getZulaessigeKuerzel(final int schuljahr, final @NotNull Schulform schulform,
			final Schulgliederung gliederung, final Jahrgaenge jahrgang) {
		return getKuerzel(schuljahr, schulform, gliederung, jahrgang, false, null, null);
	}


	/**
	 * Gibt die Kürzel der Prüfungsordnungen zurück, die in dem Schuljahr bei der Schulform, der Gliederung und dem Jahrgang
	 * zur Auswahl angeboten werden. Dies ist eine Teilmenge der zulässigen Kürzel (siehe
	 * {@link #getZulaessigeKuerzel(int, Schulform, Schulgliederung, Jahrgaenge)}), die zusätzlich über die Klassenart
	 * (Typ A bzw. B der Klasse 10 der Hauptschule) und die Fachklasse (Varianten der Fachschulen am Berufskolleg)
	 * eingeschränkt wird.
	 *
	 * @param schuljahr    das Schuljahr
	 * @param schulform    die Schulform
	 * @param gliederung   die Schulgliederung oder null
	 * @param jahrgang     der Jahrgang oder null
	 * @param klassenart   die Klassenart oder null
	 * @param fachklasse   der Eintrag der Fachklasse oder null
	 *
	 * @return die Liste der Kürzel für die Auswahl
	 */
	public static @NotNull List<String> getAuswahl(final int schuljahr, final @NotNull Schulform schulform, final Schulgliederung gliederung,
			final Jahrgaenge jahrgang, final Klassenart klassenart, final FachklasseKatalogEintrag fachklasse) {
		return getKuerzel(schuljahr, schulform, gliederung, jahrgang, true, klassenart, fachklasse);
	}


	/**
	 * Prüft, ob das Kürzel in dem Schuljahr bei der Schulform, der Gliederung und dem Jahrgang als Prüfungsordnung zulässig
	 * ist (siehe {@link #getZulaessigeKuerzel(int, Schulform, Schulgliederung, Jahrgaenge)}). Bei den älteren Fassungen der
	 * APO-BK wird nur der Teil des Kürzels mit der Verordnung geprüft.
	 *
	 * @param kuerzel      das zu prüfende Kürzel
	 * @param schuljahr    das Schuljahr
	 * @param schulform    die Schulform
	 * @param gliederung   die Schulgliederung oder null
	 * @param jahrgang     der Jahrgang oder null
	 *
	 * @return true, wenn das Kürzel zulässig ist, und ansonsten false
	 */
	public static boolean istZulaessig(final @NotNull String kuerzel, final int schuljahr, final @NotNull Schulform schulform,
			final Schulgliederung gliederung, final Jahrgaenge jahrgang) {
		if (getZulaessigeKuerzel(schuljahr, schulform, gliederung, jahrgang).contains(kuerzel)) {
			return true;
		}
		final PruefungsordnungKatalogEintrag eintrag = getEintrag(Pruefungsordnung.getEintraegeWithAuslaufdauer(schuljahr, schulform), kuerzel);
		return (eintrag != null) && fassungenNurVerordnungsteil.contains(eintrag.schluessel);
	}


	/**
	 * Bestimmt die Kürzel zu allen in dem Schuljahr bei der Schulform zulässigen Fassungen. Für Fassungen, zu denen bei der
	 * Schulform keine Regel existiert, wird der Schlüssel des Core-Types verwendet.
	 *
	 * @param schuljahr     das Schuljahr
	 * @param schulform     die Schulform
	 * @param gliederung    die Schulgliederung oder null
	 * @param jahrgang      der Jahrgang oder null
	 * @param fuerAuswahl   gibt an, ob die Kürzel für die Auswahl über Klassenart und Fachklasse eingeschränkt werden
	 * @param klassenart    die Klassenart oder null
	 * @param fachklasse    der Eintrag der Fachklasse oder null
	 *
	 * @return die Liste der Kürzel ohne Duplikate
	 */
	private static @NotNull List<String> getKuerzel(final int schuljahr, final @NotNull Schulform schulform, final Schulgliederung gliederung,
			final Jahrgaenge jahrgang, final boolean fuerAuswahl, final Klassenart klassenart, final FachklasseKatalogEintrag fachklasse) {
		final @NotNull List<String> result = new ArrayList<>();
		for (final @NotNull PruefungsordnungKatalogEintrag eintrag : Pruefungsordnung.getEintraegeWithAuslaufdauer(schuljahr, schulform)) {
			final boolean hatRegel = addKuerzel(result, eintrag.schluessel, schulform, gliederung, jahrgang, fuerAuswahl, klassenart, fachklasse);
			if (!hatRegel) {
				add(result, eintrag.schluessel);
			}
		}
		return result;
	}


	/**
	 * Fügt die Kürzel zu der Fassung mit dem übergebenen Schlüssel hinzu, sofern für die Fassung bei der Schulform eine Regel
	 * existiert. Die Regeln sind in der Beschreibung der Klasse zusammengefasst.
	 *
	 * @param result        die Liste, zu der die Kürzel hinzugefügt werden
	 * @param schluessel    der Schlüssel der Fassung im Core-Type
	 * @param schulform     die Schulform
	 * @param gliederung    die Schulgliederung oder null
	 * @param jahrgang      der Jahrgang oder null
	 * @param fuerAuswahl   gibt an, ob die Kürzel für die Auswahl über Klassenart und Fachklasse eingeschränkt werden
	 * @param klassenart    die Klassenart oder null
	 * @param fachklasse    der Eintrag der Fachklasse oder null
	 *
	 * @return true, wenn für die Fassung bei der Schulform eine Regel existiert, auch wenn aufgrund der Gliederung oder des
	 *         Jahrgangs kein Kürzel hinzugefügt wurde, und false, wenn der Schlüssel des Core-Types verwendet werden soll
	 */
	private static boolean addKuerzel(final @NotNull List<String> result, final @NotNull String schluessel, final @NotNull Schulform schulform,
			final Schulgliederung gliederung, final Jahrgaenge jahrgang, final boolean fuerAuswahl, final Klassenart klassenart,
			final FachklasseKatalogEintrag fachklasse) {
		if (fassungenNurVerordnungsteil.contains(schluessel)) {
			return true;
		}
		if ("AO-GS00".equals(schluessel) || "AO-GS05".equals(schluessel)) {
			return addKuerzelAOGS(result, schluessel, schulform, jahrgang);
		}
		if ("AO-SI99".equals(schluessel)) {
			return addKuerzelAOSI99(result, schulform, jahrgang, fuerAuswahl, klassenart);
		}
		if ("APO-SI05".equals(schluessel)) {
			return addKuerzelAPOSI05(result, schulform, jahrgang, fuerAuswahl, klassenart);
		}
		if ("APO-SI20".equals(schluessel)) {
			return addKuerzelAPOSI20(result, schulform, jahrgang);
		}
		if ("AO-LB86".equals(schluessel)) {
			return addKuerzelAOLB86(result, schulform, jahrgang);
		}
		if ("AOSF-SI05".equals(schluessel)) {
			if (!istOberstufe(jahrgang)) {
				add(result, "S/AOSF-SI05/5-10");
			}
			return true;
		}
		if ("APO-GOSt01".equals(schluessel) || "APO-GOSt02".equals(schluessel) || "APO-GOSt(C)10".equals(schluessel)
				|| "APO-GOSt(B)10".equals(schluessel) || "APO-GOSt(2027)".equals(schluessel)) {
			return addKuerzelAPOGOSt(result, schluessel, schulform, jahrgang);
		}
		if ("APO-WbK-00".equals(schluessel) || "APO-WBK10".equals(schluessel)) {
			return addKuerzelAPOWbK(result, schluessel, schulform, gliederung);
		}
		if ("APO-BK-15".equals(schluessel)) {
			return addKuerzelAPOBK15(result, schulform, gliederung, jahrgang, fuerAuswahl, fachklasse);
		}
		return false;
	}


	/**
	 * Fügt die Kürzel der AO-GS hinzu: An G, V und PS {@code G/AO-GS00/1-4} bzw. {@code G/AO-GS05/1-4} in den
	 * Jahrgängen 1 bis 4.
	 *
	 * @param result       die Liste, zu der die Kürzel hinzugefügt werden
	 * @param schluessel   der Schlüssel der Fassung ({@code AO-GS00} oder {@code AO-GS05})
	 * @param schulform    die Schulform
	 * @param jahrgang     der Jahrgang oder null
	 *
	 * @return true, wenn für die Schulform eine Regel existiert
	 */
	private static boolean addKuerzelAOGS(final @NotNull List<String> result, final @NotNull String schluessel, final @NotNull Schulform schulform,
			final Jahrgaenge jahrgang) {
		if ((schulform != Schulform.G) && (schulform != Schulform.V) && (schulform != Schulform.PS)) {
			return false;
		}
		if (istPrimarstufe(jahrgang)) {
			add(result, "G/" + schluessel + "/1-4");
		}
		return true;
	}


	/**
	 * Fügt die Kürzel der AO-SI99 hinzu: An GE und SK {@code GE/AO-SI99/5-10} in den Jahrgängen 5 bis 10, an der Förderschule S
	 * die Kürzel nach dem Muster der Hauptschule (siehe {@link #addKuerzelHauptschule(List, String, Jahrgaenge, boolean, Klassenart)}).
	 *
	 * @param result        die Liste, zu der die Kürzel hinzugefügt werden
	 * @param schulform     die Schulform
	 * @param jahrgang      der Jahrgang oder null
	 * @param fuerAuswahl   gibt an, ob für die Auswahl über die Klassenart eingeschränkt wird
	 * @param klassenart    die Klassenart oder null
	 *
	 * @return true, wenn für die Schulform eine Regel existiert
	 */
	private static boolean addKuerzelAOSI99(final @NotNull List<String> result, final @NotNull Schulform schulform, final Jahrgaenge jahrgang,
			final boolean fuerAuswahl, final Klassenart klassenart) {
		if ((schulform == Schulform.GE) || (schulform == Schulform.SK)) {
			if (istSekI(jahrgang)) {
				add(result, "GE/AO-SI99/5-10");
			}
			return true;
		}
		if (schulform == Schulform.S) {
			addKuerzelHauptschule(result, "S/AO-SI99", jahrgang, fuerAuswahl, klassenart);
			return true;
		}
		return false;
	}


	/**
	 * Fügt die Kürzel der APO-SI05 hinzu. Das Präfix des Kürzels richtet sich nach der Schulform: {@code GE} an GE, SK, PS
	 * und V, {@code GY} an GY und SG sowie {@code R} an R und SR, jeweils mit dem Jahrgangsbereich 5-10. An H, S und V werden
	 * zusätzlich die Kürzel der Hauptschule verwendet (siehe
	 * {@link #addKuerzelHauptschule(List, String, Jahrgaenge, boolean, Klassenart)}).
	 *
	 * @param result        die Liste, zu der die Kürzel hinzugefügt werden
	 * @param schulform     die Schulform
	 * @param jahrgang      der Jahrgang oder null
	 * @param fuerAuswahl   gibt an, ob für die Auswahl über die Klassenart eingeschränkt wird
	 * @param klassenart    die Klassenart oder null
	 *
	 * @return true, wenn für die Schulform eine Regel existiert
	 */
	private static boolean addKuerzelAPOSI05(final @NotNull List<String> result, final @NotNull Schulform schulform, final Jahrgaenge jahrgang,
			final boolean fuerAuswahl, final Klassenart klassenart) {
		boolean hatRegel = false;
		if ((schulform == Schulform.GE) || (schulform == Schulform.SK) || (schulform == Schulform.PS) || (schulform == Schulform.V)) {
			if (istSekI(jahrgang)) {
				add(result, "GE/APO-SI05/5-10");
			}
			hatRegel = true;
		}
		if ((schulform == Schulform.GY) || (schulform == Schulform.SG)) {
			if (istSekI(jahrgang)) {
				add(result, "GY/APO-SI05/5-10");
			}
			hatRegel = true;
		}
		if ((schulform == Schulform.R) || (schulform == Schulform.SR)) {
			if (istSekI(jahrgang)) {
				add(result, "R/APO-SI05/5-10");
			}
			hatRegel = true;
		}
		if ((schulform == Schulform.H) || (schulform == Schulform.S) || (schulform == Schulform.V)) {
			addKuerzelHauptschule(result, "H/APO-SI05", jahrgang, fuerAuswahl, klassenart);
			hatRegel = true;
		}
		return hatRegel;
	}


	/**
	 * Fügt die Kürzel nach dem Muster der Hauptschule hinzu: {@code <praefix>/5-9} in den Jahrgängen 5 bis 9 sowie
	 * {@code <praefix>/10A} und {@code <praefix>/10B} für die Klasse 10 Typ A bzw. Typ B (§ 14 Abs. 3 APO-S I). Für die
	 * Auswahl wird bei der Klassenart 1A nur Typ A und bei der Klassenart 1B nur Typ B angeboten.
	 *
	 * @param result        die Liste, zu der die Kürzel hinzugefügt werden
	 * @param praefix       das Präfix des Kürzels, z.B. {@code H/APO-SI05}
	 * @param jahrgang      der Jahrgang oder null
	 * @param fuerAuswahl   gibt an, ob für die Auswahl über die Klassenart eingeschränkt wird
	 * @param klassenart    die Klassenart oder null
	 */
	private static void addKuerzelHauptschule(final @NotNull List<String> result, final @NotNull String praefix, final Jahrgaenge jahrgang,
			final boolean fuerAuswahl, final Klassenart klassenart) {
		if ((jahrgang == null) || (istSekI(jahrgang) && (jahrgang != Jahrgaenge.JAHRGANG_10))) {
			add(result, praefix + "/5-9");
		}
		if ((jahrgang == null) || (jahrgang == Jahrgaenge.JAHRGANG_10)) {
			if (!fuerAuswahl || (klassenart != Klassenart.HA_1B)) {
				add(result, praefix + "/10A");
			}
			if (!fuerAuswahl || (klassenart != Klassenart.HA_1A)) {
				add(result, praefix + "/10B");
			}
		}
	}


	/**
	 * Fügt das Kürzel der APO-SI20 hinzu: An GE, SK und PS {@code GE/APO-SI20/5-10} in den Jahrgängen 5 bis 10.
	 *
	 * @param result      die Liste, zu der die Kürzel hinzugefügt werden
	 * @param schulform   die Schulform
	 * @param jahrgang    der Jahrgang oder null
	 *
	 * @return true, wenn für die Schulform eine Regel existiert
	 */
	private static boolean addKuerzelAPOSI20(final @NotNull List<String> result, final @NotNull Schulform schulform, final Jahrgaenge jahrgang) {
		if ((schulform != Schulform.GE) && (schulform != Schulform.SK) && (schulform != Schulform.PS)) {
			return false;
		}
		if (istSekI(jahrgang)) {
			add(result, "GE/APO-SI20/5-10");
		}
		return true;
	}


	/**
	 * Fügt das Kürzel der AO-LB86 hinzu: An der Förderschule S {@code S/AO-LB86/10} im Jahrgang 10.
	 *
	 * @param result      die Liste, zu der die Kürzel hinzugefügt werden
	 * @param schulform   die Schulform
	 * @param jahrgang    der Jahrgang oder null
	 *
	 * @return true, wenn für die Schulform eine Regel existiert
	 */
	private static boolean addKuerzelAOLB86(final @NotNull List<String> result, final @NotNull Schulform schulform, final Jahrgaenge jahrgang) {
		if (schulform != Schulform.S) {
			return false;
		}
		if ((jahrgang == null) || (jahrgang == Jahrgaenge.JAHRGANG_10)) {
			add(result, "S/AO-LB86/10");
		}
		return true;
	}


	/**
	 * Fügt die Kürzel der APO-GOSt hinzu (GE, GY, SG):
	 * <ul>
	 *   <li>{@code APO-GOSt01/11-13} und {@code APO-GOSt02/11-13} in den Jahrgängen 11 bis 13,</li>
	 *   <li>{@code APO-GOSt(C)10/G9} bzw. an der Gesamtschule {@code APO-GOSt(C)10} in den Jahrgängen 11 bis 13,</li>
	 *   <li>{@code APO-GOSt(B)10/G8} in den Jahrgängen EF, Q1 und Q2, an der Gesamtschule auch 11 bis 13. Schild 3 verwendet
	 *       dieses Kürzel auch für den G9-Bildungsgang.</li>
	 *   <li>{@code APO-GOSt(2027)} vorläufig als Kürzel des Core-Types mit den Jahrgängen wie bei der APO-GOSt(B)10.</li>
	 * </ul>
	 * Für die APO-OStG existiert keine Regel, daher wird dort der Schlüssel des Core-Types verwendet.
	 *
	 * @param result       die Liste, zu der die Kürzel hinzugefügt werden
	 * @param schluessel   der Schlüssel der Fassung
	 * @param schulform    die Schulform
	 * @param jahrgang     der Jahrgang oder null
	 *
	 * @return true, wenn für die Schulform eine Regel existiert
	 */
	private static boolean addKuerzelAPOGOSt(final @NotNull List<String> result, final @NotNull String schluessel, final @NotNull Schulform schulform,
			final Jahrgaenge jahrgang) {
		if ((schulform != Schulform.GE) && (schulform != Schulform.GY) && (schulform != Schulform.SG)) {
			return false;
		}
		final boolean istJahrgang11bis13 = (jahrgang == null) || (jahrgang == Jahrgaenge.JAHRGANG_11) || (jahrgang == Jahrgaenge.JAHRGANG_12)
				|| (jahrgang == Jahrgaenge.JAHRGANG_13);
		final boolean istJahrgangEFbisQ2 = (jahrgang == null) || (jahrgang == Jahrgaenge.EF) || (jahrgang == Jahrgaenge.Q1)
				|| (jahrgang == Jahrgaenge.Q2);
		if ("APO-GOSt01".equals(schluessel) || "APO-GOSt02".equals(schluessel)) {
			if (istJahrgang11bis13) {
				add(result, schluessel + "/11-13");
			}
		} else if ("APO-GOSt(C)10".equals(schluessel)) {
			if (istJahrgang11bis13) {
				add(result, (schulform == Schulform.GE) ? schluessel : (schluessel + "/G9"));
			}
		} else {
			final @NotNull String kuerzel = "APO-GOSt(B)10".equals(schluessel) ? "APO-GOSt(B)10/G8" : schluessel;
			if (istJahrgangEFbisQ2 || ((schulform == Schulform.GE) && istJahrgang11bis13)) {
				add(result, kuerzel);
			}
		}
		return true;
	}


	/**
	 * Fügt die Kürzel der APO-WbK hinzu (WB, HI). Das Kürzel richtet sich nach dem Bildungsgang (Gliederung):
	 * <ul>
	 *   <li>Abendgymnasium (G02): {@code APO-WbK-00/AG} bzw. {@code APO-WBK10-AG},</li>
	 *   <li>Kolleg (K02): {@code APO-WbK-00/KL} bzw. {@code APO-WBK10-KL},</li>
	 *   <li>Abendrealschule (R02, nur WB): unabhängig von der Fassung {@code APO-WbK-00/AR}, da die Änderung von 2010
	 *       (GV. NRW. 2010 S. 149) nur das Abendgymnasium und das Kolleg betrifft.</li>
	 * </ul>
	 *
	 * @param result       die Liste, zu der die Kürzel hinzugefügt werden
	 * @param schluessel   der Schlüssel der Fassung ({@code APO-WbK-00} oder {@code APO-WBK10})
	 * @param schulform    die Schulform
	 * @param gliederung   die Schulgliederung oder null
	 *
	 * @return true, wenn für die Schulform eine Regel existiert
	 */
	private static boolean addKuerzelAPOWbK(final @NotNull List<String> result, final @NotNull String schluessel, final @NotNull Schulform schulform,
			final Schulgliederung gliederung) {
		if ((schulform != Schulform.WB) && (schulform != Schulform.HI)) {
			return false;
		}
		final boolean istWbK00 = "APO-WbK-00".equals(schluessel);
		if ((schulform == Schulform.WB) && ((gliederung == null) || (gliederung == Schulgliederung.G02))) {
			add(result, istWbK00 ? "APO-WbK-00/AG" : "APO-WBK10-AG");
		}
		if ((gliederung == null) || (gliederung == Schulgliederung.K02)) {
			add(result, istWbK00 ? "APO-WbK-00/KL" : "APO-WBK10-KL");
		}
		if ((schulform == Schulform.WB) && ((gliederung == null) || (gliederung == Schulgliederung.R02))) {
			add(result, "APO-WbK-00/AR");
		}
		return true;
	}


	/**
	 * Fügt die Kürzel der APO-BK-15 hinzu. An der Hibernia (HI) wird für die Berufsgrundbildung und die Berufsausbildung
	 * (H01, H02) das Kürzel {@code APO-BK-15} des Core-Types verwendet. Am Berufskolleg (BK, SB) richtet sich das Kürzel
	 * {@code APO-BK-15/<Bildungsgang>} nach der Gliederung:
	 * <ul>
	 *   <li>{@code A-FK} (Fachklassen): A01 bis A04, A16 sowie A15 (nur BK),</li>
	 *   <li>{@code A-AV} (Ausbildungsvorbereitung): A12, A13, A17 bis A19 sowie A14 (nur BK),</li>
	 *   <li>{@code A-VBG} (nur SB): A13, A14 und A19,</li>
	 *   <li>{@code B}: B04 bis B10,</li>
	 *   <li>{@code C-BFS-BAB}: C01, C02, C12 sowie C13 im Jahrgang 3,</li>
	 *   <li>{@code C-BFS-BK}: C03, C04 sowie C13 in den Jahrgängen 1 und 2,</li>
	 *   <li>{@code C-FOS}: C05 bis C08 und C11,</li>
	 *   <li>{@code D-BAB}: D01 und D02,</li>
	 *   <li>{@code D-FOS13}: D05 und D06,</li>
	 *   <li>{@code E} und die Varianten der Fachschulen: siehe
	 *       {@link #addKuerzelFachschulen(List, Schulgliederung, boolean, FachklasseKatalogEintrag)}.</li>
	 * </ul>
	 *
	 * @param result        die Liste, zu der die Kürzel hinzugefügt werden
	 * @param schulform     die Schulform
	 * @param gliederung    die Schulgliederung oder null
	 * @param jahrgang      der Jahrgang oder null
	 * @param fuerAuswahl   gibt an, ob für die Auswahl über die Fachklasse eingeschränkt wird
	 * @param fachklasse    der Eintrag der Fachklasse oder null
	 *
	 * @return true, wenn für die Schulform eine Regel existiert
	 */
	private static boolean addKuerzelAPOBK15(final @NotNull List<String> result, final @NotNull Schulform schulform, final Schulgliederung gliederung,
			final Jahrgaenge jahrgang, final boolean fuerAuswahl, final FachklasseKatalogEintrag fachklasse) {
		if (schulform == Schulform.HI) {
			if (gliederung != Schulgliederung.K02) {
				add(result, "APO-BK-15");
			}
			return true;
		}
		if ((schulform != Schulform.BK) && (schulform != Schulform.SB)) {
			return false;
		}
		final boolean istSB = (schulform == Schulform.SB);
		if (istIn(gliederung, List.of(Schulgliederung.A01, Schulgliederung.A02, Schulgliederung.A03, Schulgliederung.A04, Schulgliederung.A16))
				|| (!istSB && istIn(gliederung, List.of(Schulgliederung.A15)))) {
			add(result, "APO-BK-15/A-FK");
		}
		if (istIn(gliederung, List.of(Schulgliederung.A12, Schulgliederung.A13, Schulgliederung.A17, Schulgliederung.A18, Schulgliederung.A19))
				|| (!istSB && istIn(gliederung, List.of(Schulgliederung.A14)))) {
			add(result, "APO-BK-15/A-AV");
		}
		if (istSB && istIn(gliederung, List.of(Schulgliederung.A13, Schulgliederung.A14, Schulgliederung.A19))) {
			add(result, "APO-BK-15/A-VBG");
		}
		if (istIn(gliederung, List.of(Schulgliederung.B04, Schulgliederung.B05, Schulgliederung.B06, Schulgliederung.B07, Schulgliederung.B08,
				Schulgliederung.B09, Schulgliederung.B10))) {
			add(result, "APO-BK-15/B");
		}
		final boolean istC13 = istIn(gliederung, List.of(Schulgliederung.C13));
		if (istIn(gliederung, List.of(Schulgliederung.C01, Schulgliederung.C02, Schulgliederung.C12))
				|| (istC13 && ((jahrgang == null) || (jahrgang == Jahrgaenge.JAHRGANG_03)))) {
			add(result, "APO-BK-15/C-BFS-BAB");
		}
		if (istIn(gliederung, List.of(Schulgliederung.C03, Schulgliederung.C04))
				|| (istC13 && ((jahrgang == null) || (jahrgang == Jahrgaenge.JAHRGANG_01) || (jahrgang == Jahrgaenge.JAHRGANG_02)))) {
			add(result, "APO-BK-15/C-BFS-BK");
		}
		if (istIn(gliederung, List.of(Schulgliederung.C05, Schulgliederung.C06, Schulgliederung.C07, Schulgliederung.C08, Schulgliederung.C11))) {
			add(result, "APO-BK-15/C-FOS");
		}
		if (istIn(gliederung, List.of(Schulgliederung.D01, Schulgliederung.D02))) {
			add(result, "APO-BK-15/D-BAB");
		}
		if (istIn(gliederung, List.of(Schulgliederung.D05, Schulgliederung.D06))) {
			add(result, "APO-BK-15/D-FOS13");
		}
		addKuerzelFachschulen(result, gliederung, fuerAuswahl, fachklasse);
		return true;
	}


	/**
	 * Fügt die Kürzel der Fachschulen (Anlage E der APO-BK-15) hinzu. Neben dem allgemeinen Kürzel {@code APO-BK-15/E}
	 * (E01 bis E05, E07, E09, E10 und E13) existieren in Schild 3 Varianten je Fachbereich bzw. Fachrichtung, die in Schild 3
	 * in die Abschlussberechnung einfließen. Die Varianten dienen nur der Kompatibilität mit Schild 3, da sich die Angaben
	 * auch aus der Fachklasse ergeben. Die Zuordnung zur Fachklasse erfolgt über deren Fachbereich ({@code ebene1}) und
	 * bei den Varianten des Sozialwesens zusätzlich über die Fachrichtung ({@code ebene2}):
	 * <ul>
	 *   <li>E01, E02 (2400 Stunden): {@code E-Agrar-2} (Agrarwirtschaft), {@code E-Ernäh-2} (Ernährungs- und
	 *       Versorgungsmanagement), {@code E-Wirt-2} (Wirtschaft), {@code E-Gestalt} (Gestaltung), {@code E-Technik} (Technik),</li>
	 *   <li>E03, E04 (1200 Stunden): {@code E-Agrar-1}, {@code E-Ernäh-1}, {@code E-Wirt-1}, {@code E-Heilpäd}
	 *       (Sozialwesen/Heilpädagogik), {@code E-Motopäd} (Sozialwesen/Motopädie),</li>
	 *   <li>E05, E07 (Sozialwesen mit Berufspraktikum): {@code E-SozPäd} (Sozialwesen/Sozialpädagogik), {@code E-HeilerzP}
	 *       (Sozialwesen/Heilerziehungspflege), {@code E-FamPfleg} (Sozialwesen/Familienpflege).</li>
	 * </ul>
	 * Für die Prüfung sind das allgemeine Kürzel und alle Varianten der Gliederung zulässig. Für die Auswahl werden nur die
	 * zur Fachklasse passenden Varianten angeboten und nur wenn keine passt, das allgemeine Kürzel.
	 *
	 * @param result        die Liste, zu der die Kürzel hinzugefügt werden
	 * @param gliederung    die Schulgliederung oder null
	 * @param fuerAuswahl   gibt an, ob für die Auswahl über die Fachklasse eingeschränkt wird
	 * @param fachklasse    der Eintrag der Fachklasse oder null
	 */
	private static void addKuerzelFachschulen(final @NotNull List<String> result, final Schulgliederung gliederung, final boolean fuerAuswahl,
			final FachklasseKatalogEintrag fachklasse) {
		final @NotNull List<Schulgliederung> gl2400 = List.of(Schulgliederung.E01, Schulgliederung.E02);
		final @NotNull List<Schulgliederung> gl1200 = List.of(Schulgliederung.E03, Schulgliederung.E04);
		final @NotNull List<Schulgliederung> glSozialwesen = List.of(Schulgliederung.E05, Schulgliederung.E07);
		final @NotNull List<String> varianten = new ArrayList<>();
		addVariante(varianten, "APO-BK-15/E-Agrar-2", gliederung, gl2400, fuerAuswahl, fachklasse, "Agrarwirtschaft", null);
		addVariante(varianten, "APO-BK-15/E-Ernäh-2", gliederung, gl2400, fuerAuswahl, fachklasse, "Ernährungs- und Versorgungsmanagement", null);
		addVariante(varianten, "APO-BK-15/E-Wirt-2", gliederung, gl2400, fuerAuswahl, fachklasse, "Wirtschaft", null);
		addVariante(varianten, "APO-BK-15/E-Gestalt", gliederung, gl2400, fuerAuswahl, fachklasse, "Gestaltung", null);
		addVariante(varianten, "APO-BK-15/E-Technik", gliederung, gl2400, fuerAuswahl, fachklasse, "Technik", null);
		addVariante(varianten, "APO-BK-15/E-Agrar-1", gliederung, gl1200, fuerAuswahl, fachklasse, "Agrarwirtschaft", null);
		addVariante(varianten, "APO-BK-15/E-Ernäh-1", gliederung, gl1200, fuerAuswahl, fachklasse, "Ernährungs- und Versorgungsmanagement", null);
		addVariante(varianten, "APO-BK-15/E-Wirt-1", gliederung, gl1200, fuerAuswahl, fachklasse, "Wirtschaft", null);
		addVariante(varianten, "APO-BK-15/E-Heilpäd", gliederung, gl1200, fuerAuswahl, fachklasse, "Sozialwesen", "Heilpädagogik");
		addVariante(varianten, "APO-BK-15/E-Motopäd", gliederung, gl1200, fuerAuswahl, fachklasse, "Sozialwesen", "Motopädie");
		addVariante(varianten, "APO-BK-15/E-SozPäd", gliederung, glSozialwesen, fuerAuswahl, fachklasse, "Sozialwesen", "Sozialpädagogik");
		addVariante(varianten, "APO-BK-15/E-HeilerzP", gliederung, glSozialwesen, fuerAuswahl, fachklasse, "Sozialwesen", "Heilerziehungspflege");
		addVariante(varianten, "APO-BK-15/E-FamPfleg", gliederung, glSozialwesen, fuerAuswahl, fachklasse, "Sozialwesen", "Familienpflege");
		final boolean mitAllgemeinemKuerzel = istIn(gliederung, List.of(Schulgliederung.E01, Schulgliederung.E02, Schulgliederung.E03,
				Schulgliederung.E04, Schulgliederung.E05, Schulgliederung.E07, Schulgliederung.E09, Schulgliederung.E10, Schulgliederung.E13));
		if (mitAllgemeinemKuerzel && (!fuerAuswahl || varianten.isEmpty())) {
			add(result, "APO-BK-15/E");
		}
		for (final @NotNull String kuerzel : varianten) {
			add(result, kuerzel);
		}
	}


	/**
	 * Fügt die Variante zur Liste hinzu, wenn die Gliederung passt und - für die Auswahl - die Fachklasse zum Fachbereich und
	 * ggf. zur Fachrichtung der Variante passt.
	 *
	 * @param varianten      die Liste der Varianten
	 * @param kuerzel        das Kürzel der Variante
	 * @param gliederung     die Schulgliederung oder null
	 * @param gliederungen   die Gliederungen, bei denen die Variante zulässig ist
	 * @param fuerAuswahl    gibt an, ob für die Auswahl über die Fachklasse eingeschränkt wird
	 * @param fachklasse     der Eintrag der Fachklasse oder null
	 * @param fachbereich    der Fachbereich der Variante
	 * @param fachrichtung   die Fachrichtung der Variante oder null, wenn nur der Fachbereich geprüft wird
	 */
	private static void addVariante(final @NotNull List<String> varianten, final @NotNull String kuerzel, final Schulgliederung gliederung,
			final @NotNull List<Schulgliederung> gliederungen, final boolean fuerAuswahl, final FachklasseKatalogEintrag fachklasse,
			final @NotNull String fachbereich, final String fachrichtung) {
		if (!istIn(gliederung, gliederungen)) {
			return;
		}
		if (fuerAuswahl && ((fachklasse == null) || !fachbereich.equals(fachklasse.ebene1)
				|| ((fachrichtung != null) && !fachrichtung.equals(fachklasse.ebene2)))) {
			return;
		}
		varianten.add(kuerzel);
	}


	/**
	 * Fügt das Kürzel zur Liste hinzu, sofern es noch nicht enthalten ist.
	 *
	 * @param result    die Liste
	 * @param kuerzel   das Kürzel
	 */
	private static void add(final @NotNull List<String> result, final @NotNull String kuerzel) {
		if (!result.contains(kuerzel)) {
			result.add(kuerzel);
		}
	}


	/**
	 * Prüft, ob die Gliederung in der Liste enthalten ist. Ist keine Gliederung angegeben, so wird nicht eingeschränkt.
	 *
	 * @param gliederung     die Schulgliederung oder null
	 * @param gliederungen   die Liste der Gliederungen
	 *
	 * @return true, wenn keine Gliederung angegeben oder sie in der Liste enthalten ist
	 */
	private static boolean istIn(final Schulgliederung gliederung, final @NotNull List<Schulgliederung> gliederungen) {
		return (gliederung == null) || gliederungen.contains(gliederung);
	}


	/**
	 * Prüft, ob der Jahrgang zur Primarstufe (Jahrgänge 1 bis 4) gehört. Ist kein Jahrgang angegeben, so wird nicht eingeschränkt.
	 *
	 * @param jahrgang   der Jahrgang oder null
	 *
	 * @return true, wenn kein Jahrgang angegeben ist oder er zu den Jahrgängen 1 bis 4 gehört
	 */
	private static boolean istPrimarstufe(final Jahrgaenge jahrgang) {
		return (jahrgang == null) || (jahrgang == Jahrgaenge.JAHRGANG_01) || (jahrgang == Jahrgaenge.JAHRGANG_02)
				|| (jahrgang == Jahrgaenge.JAHRGANG_03) || (jahrgang == Jahrgaenge.JAHRGANG_04);
	}


	/**
	 * Prüft, ob der Jahrgang zur Sekundarstufe I (Jahrgänge 5 bis 10) gehört. Ist kein Jahrgang angegeben, so wird nicht eingeschränkt.
	 *
	 * @param jahrgang   der Jahrgang oder null
	 *
	 * @return true, wenn kein Jahrgang angegeben ist oder er zu den Jahrgängen 5 bis 10 gehört
	 */
	private static boolean istSekI(final Jahrgaenge jahrgang) {
		return (jahrgang == null) || (jahrgang == Jahrgaenge.JAHRGANG_05) || (jahrgang == Jahrgaenge.JAHRGANG_06)
				|| (jahrgang == Jahrgaenge.JAHRGANG_07) || (jahrgang == Jahrgaenge.JAHRGANG_08) || (jahrgang == Jahrgaenge.JAHRGANG_09)
				|| (jahrgang == Jahrgaenge.JAHRGANG_10);
	}


	/**
	 * Prüft, ob der Jahrgang zur gymnasialen Oberstufe (Jahrgänge 11 bis 13 bzw. EF, Q1 und Q2) gehört.
	 *
	 * @param jahrgang   der Jahrgang oder null
	 *
	 * @return true, wenn ein Jahrgang der gymnasialen Oberstufe angegeben ist
	 */
	private static boolean istOberstufe(final Jahrgaenge jahrgang) {
		return (jahrgang == Jahrgaenge.JAHRGANG_11) || (jahrgang == Jahrgaenge.JAHRGANG_12) || (jahrgang == Jahrgaenge.JAHRGANG_13)
				|| (jahrgang == Jahrgaenge.EF) || (jahrgang == Jahrgaenge.Q1) || (jahrgang == Jahrgaenge.Q2);
	}


	/**
	 * Sucht in der Liste der Historien-Einträge den Eintrag, dessen Schlüssel zu dem Kürzel der Prüfungsordnung passt.
	 * Dabei werden die durch "/" getrennten Teile des Kürzels zunächst vollständig und dann ohne einen ggf.
	 * vorhandenen Zusatz nach dem letzten "-" verglichen.
	 *
	 * @param eintraege       die Historien-Einträge
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung
	 *
	 * @return der Eintrag oder null, falls keiner passt
	 */
	private static PruefungsordnungKatalogEintrag getEintrag(final @NotNull List<PruefungsordnungKatalogEintrag> eintraege,
			final @NotNull String kuerzelSchild) {
		for (final @NotNull String teil : kuerzelSchild.split("/")) {
			final int pos = teil.lastIndexOf('-');
			final @NotNull String teilOhneZusatz = (pos > 0) ? teil.substring(0, pos) : teil;
			for (final @NotNull PruefungsordnungKatalogEintrag eintrag : eintraege) {
				if (teil.equals(eintrag.schluessel) || teilOhneZusatz.equals(eintrag.schluessel)) {
					return eintrag;
				}
			}
		}
		return null;
	}

}
