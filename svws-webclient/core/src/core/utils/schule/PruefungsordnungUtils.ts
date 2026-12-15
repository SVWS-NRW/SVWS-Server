import { JavaObject } from '../../../java/lang/JavaObject';
import { IllegalStateException } from '../../../java/lang/IllegalStateException';
import { Jahrgaenge } from '../../../asd/types/jahrgang/Jahrgaenge';
import { Schulform } from '../../../asd/types/schule/Schulform';
import { ArrayList } from '../../../java/util/ArrayList';
import { Schulgliederung } from '../../../asd/types/schule/Schulgliederung';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Klassenart } from '../../../asd/types/klassen/Klassenart';
import { PruefungsordnungKatalogEintrag } from '../../../asd/data/schule/PruefungsordnungKatalogEintrag';
import { FachklasseKatalogEintrag } from '../../../asd/data/schule/FachklasseKatalogEintrag';
import { Pruefungsordnung } from '../../../asd/types/schule/Pruefungsordnung';

export class PruefungsordnungUtils extends JavaObject {

	/**
	 * Die Schlüssel der älteren Fassungen, bei denen nur der Teil des Kürzels mit der Verordnung geprüft wird
	 */
	private static readonly fassungenNurVerordnungsteil: List<string> = ArrayList.of("APO-BK-99", "APO-BK-03", "APO-BK-11", "APO-BK-13");


	private constructor() {
		super();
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
	public static getZulaessigeKuerzel(schuljahr: number, schulform: Schulform, gliederung: Schulgliederung | null, jahrgang: Jahrgaenge | null): List<string> {
		return PruefungsordnungUtils.getKuerzel(schuljahr, schulform, gliederung, jahrgang, false, null, null);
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
	public static getAuswahl(schuljahr: number, schulform: Schulform, gliederung: Schulgliederung | null, jahrgang: Jahrgaenge | null, klassenart: Klassenart | null, fachklasse: FachklasseKatalogEintrag | null): List<string> {
		return PruefungsordnungUtils.getKuerzel(schuljahr, schulform, gliederung, jahrgang, true, klassenart, fachklasse);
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
	public static istZulaessig(kuerzel: string, schuljahr: number, schulform: Schulform, gliederung: Schulgliederung | null, jahrgang: Jahrgaenge | null): boolean {
		if (PruefungsordnungUtils.getZulaessigeKuerzel(schuljahr, schulform, gliederung, jahrgang).contains(kuerzel)) {
			return true;
		}
		const eintrag: PruefungsordnungKatalogEintrag | null = PruefungsordnungUtils.getEintrag(Pruefungsordnung.getEintraegeWithAuslaufdauer(schuljahr, schulform), kuerzel);
		return (eintrag !== null) && PruefungsordnungUtils.fassungenNurVerordnungsteil.contains(eintrag.schluessel);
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
	private static getKuerzel(schuljahr: number, schulform: Schulform, gliederung: Schulgliederung | null, jahrgang: Jahrgaenge | null, fuerAuswahl: boolean, klassenart: Klassenart | null, fachklasse: FachklasseKatalogEintrag | null): List<string> {
		const result: List<string> = new ArrayList<string>();
		for (const eintrag of Pruefungsordnung.getEintraegeWithAuslaufdauer(schuljahr, schulform)) {
			const hatRegel: boolean = PruefungsordnungUtils.addKuerzel(result, eintrag.schluessel, schulform, gliederung, jahrgang, fuerAuswahl, klassenart, fachklasse);
			if (!hatRegel) {
				PruefungsordnungUtils.add(result, eintrag.schluessel);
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
	private static addKuerzel(result: List<string>, schluessel: string, schulform: Schulform, gliederung: Schulgliederung | null, jahrgang: Jahrgaenge | null, fuerAuswahl: boolean, klassenart: Klassenart | null, fachklasse: FachklasseKatalogEintrag | null): boolean {
		if (PruefungsordnungUtils.fassungenNurVerordnungsteil.contains(schluessel)) {
			return true;
		}
		if (JavaObject.equalsTranspiler("AO-GS00", (schluessel)) || JavaObject.equalsTranspiler("AO-GS05", (schluessel))) {
			return PruefungsordnungUtils.addKuerzelAOGS(result, schluessel, schulform, jahrgang);
		}
		if (JavaObject.equalsTranspiler("AO-SI99", (schluessel))) {
			return PruefungsordnungUtils.addKuerzelAOSI99(result, schulform, jahrgang, fuerAuswahl, klassenart);
		}
		if (JavaObject.equalsTranspiler("APO-SI05", (schluessel))) {
			return PruefungsordnungUtils.addKuerzelAPOSI05(result, schulform, jahrgang, fuerAuswahl, klassenart);
		}
		if (JavaObject.equalsTranspiler("APO-SI20", (schluessel))) {
			return PruefungsordnungUtils.addKuerzelAPOSI20(result, schulform, jahrgang);
		}
		if (JavaObject.equalsTranspiler("AO-LB86", (schluessel))) {
			return PruefungsordnungUtils.addKuerzelAOLB86(result, schulform, jahrgang);
		}
		if (JavaObject.equalsTranspiler("AOSF-SI05", (schluessel))) {
			if (!PruefungsordnungUtils.istOberstufe(jahrgang)) {
				PruefungsordnungUtils.add(result, "S/AOSF-SI05/5-10");
			}
			return true;
		}
		if (JavaObject.equalsTranspiler("APO-GOSt01", (schluessel)) || JavaObject.equalsTranspiler("APO-GOSt02", (schluessel)) || JavaObject.equalsTranspiler("APO-GOSt(C)10", (schluessel)) || JavaObject.equalsTranspiler("APO-GOSt(B)10", (schluessel)) || JavaObject.equalsTranspiler("APO-GOSt(2027)", (schluessel))) {
			return PruefungsordnungUtils.addKuerzelAPOGOSt(result, schluessel, schulform, jahrgang);
		}
		if (JavaObject.equalsTranspiler("APO-WbK-00", (schluessel)) || JavaObject.equalsTranspiler("APO-WBK10", (schluessel))) {
			return PruefungsordnungUtils.addKuerzelAPOWbK(result, schluessel, schulform, gliederung);
		}
		if (JavaObject.equalsTranspiler("APO-BK-15", (schluessel))) {
			return PruefungsordnungUtils.addKuerzelAPOBK15(result, schulform, gliederung, jahrgang, fuerAuswahl, fachklasse);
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
	private static addKuerzelAOGS(result: List<string>, schluessel: string, schulform: Schulform, jahrgang: Jahrgaenge | null): boolean {
		if ((schulform as unknown !== Schulform.G as unknown) && (schulform as unknown !== Schulform.V as unknown) && (schulform as unknown !== Schulform.PS as unknown)) {
			return false;
		}
		if (PruefungsordnungUtils.istPrimarstufe(jahrgang)) {
			PruefungsordnungUtils.add(result, "G/" + schluessel + "/1-4");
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
	private static addKuerzelAOSI99(result: List<string>, schulform: Schulform, jahrgang: Jahrgaenge | null, fuerAuswahl: boolean, klassenart: Klassenart | null): boolean {
		if ((schulform as unknown === Schulform.GE as unknown) || (schulform as unknown === Schulform.SK as unknown)) {
			if (PruefungsordnungUtils.istSekI(jahrgang)) {
				PruefungsordnungUtils.add(result, "GE/AO-SI99/5-10");
			}
			return true;
		}
		if (schulform as unknown === Schulform.S as unknown) {
			PruefungsordnungUtils.addKuerzelHauptschule(result, "S/AO-SI99", jahrgang, fuerAuswahl, klassenart);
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
	private static addKuerzelAPOSI05(result: List<string>, schulform: Schulform, jahrgang: Jahrgaenge | null, fuerAuswahl: boolean, klassenart: Klassenart | null): boolean {
		let hatRegel: boolean = false;
		if ((schulform as unknown === Schulform.GE as unknown) || (schulform as unknown === Schulform.SK as unknown) || (schulform as unknown === Schulform.PS as unknown) || (schulform as unknown === Schulform.V as unknown)) {
			if (PruefungsordnungUtils.istSekI(jahrgang)) {
				PruefungsordnungUtils.add(result, "GE/APO-SI05/5-10");
			}
			hatRegel = true;
		}
		if ((schulform as unknown === Schulform.GY as unknown) || (schulform as unknown === Schulform.SG as unknown)) {
			if (PruefungsordnungUtils.istSekI(jahrgang)) {
				PruefungsordnungUtils.add(result, "GY/APO-SI05/5-10");
			}
			hatRegel = true;
		}
		if ((schulform as unknown === Schulform.R as unknown) || (schulform as unknown === Schulform.SR as unknown)) {
			if (PruefungsordnungUtils.istSekI(jahrgang)) {
				PruefungsordnungUtils.add(result, "R/APO-SI05/5-10");
			}
			hatRegel = true;
		}
		if ((schulform as unknown === Schulform.H as unknown) || (schulform as unknown === Schulform.S as unknown) || (schulform as unknown === Schulform.V as unknown)) {
			PruefungsordnungUtils.addKuerzelHauptschule(result, "H/APO-SI05", jahrgang, fuerAuswahl, klassenart);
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
	private static addKuerzelHauptschule(result: List<string>, praefix: string, jahrgang: Jahrgaenge | null, fuerAuswahl: boolean, klassenart: Klassenart | null): void {
		if ((jahrgang === null) || (PruefungsordnungUtils.istSekI(jahrgang) && (jahrgang as unknown !== Jahrgaenge.JAHRGANG_10 as unknown))) {
			PruefungsordnungUtils.add(result, praefix + "/5-9");
		}
		if ((jahrgang === null) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_10 as unknown)) {
			if (!fuerAuswahl || (klassenart as unknown !== Klassenart.HA_1B as unknown)) {
				PruefungsordnungUtils.add(result, praefix + "/10A");
			}
			if (!fuerAuswahl || (klassenart as unknown !== Klassenart.HA_1A as unknown)) {
				PruefungsordnungUtils.add(result, praefix + "/10B");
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
	private static addKuerzelAPOSI20(result: List<string>, schulform: Schulform, jahrgang: Jahrgaenge | null): boolean {
		if ((schulform as unknown !== Schulform.GE as unknown) && (schulform as unknown !== Schulform.SK as unknown) && (schulform as unknown !== Schulform.PS as unknown)) {
			return false;
		}
		if (PruefungsordnungUtils.istSekI(jahrgang)) {
			PruefungsordnungUtils.add(result, "GE/APO-SI20/5-10");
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
	private static addKuerzelAOLB86(result: List<string>, schulform: Schulform, jahrgang: Jahrgaenge | null): boolean {
		if (schulform as unknown !== Schulform.S as unknown) {
			return false;
		}
		if ((jahrgang === null) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_10 as unknown)) {
			PruefungsordnungUtils.add(result, "S/AO-LB86/10");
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
	private static addKuerzelAPOGOSt(result: List<string>, schluessel: string, schulform: Schulform, jahrgang: Jahrgaenge | null): boolean {
		if ((schulform as unknown !== Schulform.GE as unknown) && (schulform as unknown !== Schulform.GY as unknown) && (schulform as unknown !== Schulform.SG as unknown)) {
			return false;
		}
		const istJahrgang11bis13: boolean = (jahrgang === null) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_11 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_12 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_13 as unknown);
		const istJahrgangEFbisQ2: boolean = (jahrgang === null) || (jahrgang as unknown === Jahrgaenge.EF as unknown) || (jahrgang as unknown === Jahrgaenge.Q1 as unknown) || (jahrgang as unknown === Jahrgaenge.Q2 as unknown);
		if (JavaObject.equalsTranspiler("APO-GOSt01", (schluessel)) || JavaObject.equalsTranspiler("APO-GOSt02", (schluessel))) {
			if (istJahrgang11bis13) {
				PruefungsordnungUtils.add(result, schluessel + "/11-13");
			}
		} else
			if (JavaObject.equalsTranspiler("APO-GOSt(C)10", (schluessel))) {
				if (istJahrgang11bis13) {
					PruefungsordnungUtils.add(result, (schulform as unknown === Schulform.GE as unknown) ? schluessel : (schluessel + "/G9"));
				}
			} else {
				const kuerzel: string = JavaObject.equalsTranspiler("APO-GOSt(B)10", (schluessel)) ? "APO-GOSt(B)10/G8" : schluessel;
				if (istJahrgangEFbisQ2 || ((schulform as unknown === Schulform.GE as unknown) && istJahrgang11bis13)) {
					PruefungsordnungUtils.add(result, kuerzel);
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
	private static addKuerzelAPOWbK(result: List<string>, schluessel: string, schulform: Schulform, gliederung: Schulgliederung | null): boolean {
		if ((schulform as unknown !== Schulform.WB as unknown) && (schulform as unknown !== Schulform.HI as unknown)) {
			return false;
		}
		const istWbK00: boolean = JavaObject.equalsTranspiler("APO-WbK-00", (schluessel));
		if ((schulform as unknown === Schulform.WB as unknown) && ((gliederung === null) || (gliederung as unknown === Schulgliederung.G02 as unknown))) {
			PruefungsordnungUtils.add(result, istWbK00 ? "APO-WbK-00/AG" : "APO-WBK10-AG");
		}
		if ((gliederung === null) || (gliederung as unknown === Schulgliederung.K02 as unknown)) {
			PruefungsordnungUtils.add(result, istWbK00 ? "APO-WbK-00/KL" : "APO-WBK10-KL");
		}
		if ((schulform as unknown === Schulform.WB as unknown) && ((gliederung === null) || (gliederung as unknown === Schulgliederung.R02 as unknown))) {
			PruefungsordnungUtils.add(result, "APO-WbK-00/AR");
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
	private static addKuerzelAPOBK15(result: List<string>, schulform: Schulform, gliederung: Schulgliederung | null, jahrgang: Jahrgaenge | null, fuerAuswahl: boolean, fachklasse: FachklasseKatalogEintrag | null): boolean {
		if (schulform as unknown === Schulform.HI as unknown) {
			if (gliederung as unknown !== Schulgliederung.K02 as unknown) {
				PruefungsordnungUtils.add(result, "APO-BK-15");
			}
			return true;
		}
		if ((schulform as unknown !== Schulform.BK as unknown) && (schulform as unknown !== Schulform.SB as unknown)) {
			return false;
		}
		const istSB: boolean = (schulform as unknown === Schulform.SB as unknown);
		if (PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.A01, Schulgliederung.A02, Schulgliederung.A03, Schulgliederung.A04, Schulgliederung.A16)) || (!istSB && PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.A15)))) {
			PruefungsordnungUtils.add(result, "APO-BK-15/A-FK");
		}
		if (PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.A12, Schulgliederung.A13, Schulgliederung.A17, Schulgliederung.A18, Schulgliederung.A19)) || (!istSB && PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.A14)))) {
			PruefungsordnungUtils.add(result, "APO-BK-15/A-AV");
		}
		if (istSB && PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.A13, Schulgliederung.A14, Schulgliederung.A19))) {
			PruefungsordnungUtils.add(result, "APO-BK-15/A-VBG");
		}
		if (PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.B04, Schulgliederung.B05, Schulgliederung.B06, Schulgliederung.B07, Schulgliederung.B08, Schulgliederung.B09, Schulgliederung.B10))) {
			PruefungsordnungUtils.add(result, "APO-BK-15/B");
		}
		const istC13: boolean = PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.C13));
		if (PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.C01, Schulgliederung.C02, Schulgliederung.C12)) || (istC13 && ((jahrgang === null) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_03 as unknown)))) {
			PruefungsordnungUtils.add(result, "APO-BK-15/C-BFS-BAB");
		}
		if (PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.C03, Schulgliederung.C04)) || (istC13 && ((jahrgang === null) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_01 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_02 as unknown)))) {
			PruefungsordnungUtils.add(result, "APO-BK-15/C-BFS-BK");
		}
		if (PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.C05, Schulgliederung.C06, Schulgliederung.C07, Schulgliederung.C08, Schulgliederung.C11))) {
			PruefungsordnungUtils.add(result, "APO-BK-15/C-FOS");
		}
		if (PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.D01, Schulgliederung.D02))) {
			PruefungsordnungUtils.add(result, "APO-BK-15/D-BAB");
		}
		if (PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.D05, Schulgliederung.D06))) {
			PruefungsordnungUtils.add(result, "APO-BK-15/D-FOS13");
		}
		PruefungsordnungUtils.addKuerzelFachschulen(result, gliederung, fuerAuswahl, fachklasse);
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
	private static addKuerzelFachschulen(result: List<string>, gliederung: Schulgliederung | null, fuerAuswahl: boolean, fachklasse: FachklasseKatalogEintrag | null): void {
		const gl2400: List<Schulgliederung> = ArrayList.of(Schulgliederung.E01, Schulgliederung.E02);
		const gl1200: List<Schulgliederung> = ArrayList.of(Schulgliederung.E03, Schulgliederung.E04);
		const glSozialwesen: List<Schulgliederung> = ArrayList.of(Schulgliederung.E05, Schulgliederung.E07);
		const varianten: List<string> = new ArrayList<string>();
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Agrar-2", gliederung, gl2400, fuerAuswahl, fachklasse, "Agrarwirtschaft", null);
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Ernäh-2", gliederung, gl2400, fuerAuswahl, fachklasse, "Ernährungs- und Versorgungsmanagement", null);
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Wirt-2", gliederung, gl2400, fuerAuswahl, fachklasse, "Wirtschaft", null);
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Gestalt", gliederung, gl2400, fuerAuswahl, fachklasse, "Gestaltung", null);
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Technik", gliederung, gl2400, fuerAuswahl, fachklasse, "Technik", null);
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Agrar-1", gliederung, gl1200, fuerAuswahl, fachklasse, "Agrarwirtschaft", null);
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Ernäh-1", gliederung, gl1200, fuerAuswahl, fachklasse, "Ernährungs- und Versorgungsmanagement", null);
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Wirt-1", gliederung, gl1200, fuerAuswahl, fachklasse, "Wirtschaft", null);
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Heilpäd", gliederung, gl1200, fuerAuswahl, fachklasse, "Sozialwesen", "Heilpädagogik");
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-Motopäd", gliederung, gl1200, fuerAuswahl, fachklasse, "Sozialwesen", "Motopädie");
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-SozPäd", gliederung, glSozialwesen, fuerAuswahl, fachklasse, "Sozialwesen", "Sozialpädagogik");
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-HeilerzP", gliederung, glSozialwesen, fuerAuswahl, fachklasse, "Sozialwesen", "Heilerziehungspflege");
		PruefungsordnungUtils.addVariante(varianten, "APO-BK-15/E-FamPfleg", gliederung, glSozialwesen, fuerAuswahl, fachklasse, "Sozialwesen", "Familienpflege");
		const mitAllgemeinemKuerzel: boolean = PruefungsordnungUtils.istIn(gliederung, ArrayList.of(Schulgliederung.E01, Schulgliederung.E02, Schulgliederung.E03, Schulgliederung.E04, Schulgliederung.E05, Schulgliederung.E07, Schulgliederung.E09, Schulgliederung.E10, Schulgliederung.E13));
		if (mitAllgemeinemKuerzel && (!fuerAuswahl || varianten.isEmpty())) {
			PruefungsordnungUtils.add(result, "APO-BK-15/E");
		}
		for (const kuerzel of varianten) {
			PruefungsordnungUtils.add(result, kuerzel);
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
	private static addVariante(varianten: List<string>, kuerzel: string, gliederung: Schulgliederung | null, gliederungen: List<Schulgliederung>, fuerAuswahl: boolean, fachklasse: FachklasseKatalogEintrag | null, fachbereich: string, fachrichtung: string | null): void {
		if (!PruefungsordnungUtils.istIn(gliederung, gliederungen)) {
			return;
		}
		if (fuerAuswahl && ((fachklasse === null) || !JavaObject.equalsTranspiler(fachbereich, (fachklasse.ebene1)) || ((fachrichtung !== null) && !JavaObject.equalsTranspiler(fachrichtung, (fachklasse.ebene2))))) {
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
	private static add(result: List<string>, kuerzel: string): void {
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
	private static istIn(gliederung: Schulgliederung | null, gliederungen: List<Schulgliederung>): boolean {
		return (gliederung === null) || gliederungen.contains(gliederung);
	}

	/**
	 * Prüft, ob der Jahrgang zur Primarstufe (Jahrgänge 1 bis 4) gehört. Ist kein Jahrgang angegeben, so wird nicht eingeschränkt.
	 *
	 * @param jahrgang   der Jahrgang oder null
	 *
	 * @return true, wenn kein Jahrgang angegeben ist oder er zu den Jahrgängen 1 bis 4 gehört
	 */
	private static istPrimarstufe(jahrgang: Jahrgaenge | null): boolean {
		return (jahrgang === null) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_01 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_02 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_03 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_04 as unknown);
	}

	/**
	 * Prüft, ob der Jahrgang zur Sekundarstufe I (Jahrgänge 5 bis 10) gehört. Ist kein Jahrgang angegeben, so wird nicht eingeschränkt.
	 *
	 * @param jahrgang   der Jahrgang oder null
	 *
	 * @return true, wenn kein Jahrgang angegeben ist oder er zu den Jahrgängen 5 bis 10 gehört
	 */
	private static istSekI(jahrgang: Jahrgaenge | null): boolean {
		return (jahrgang === null) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_05 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_06 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_07 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_08 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_09 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_10 as unknown);
	}

	/**
	 * Prüft, ob der Jahrgang zur gymnasialen Oberstufe (Jahrgänge 11 bis 13 bzw. EF, Q1 und Q2) gehört.
	 *
	 * @param jahrgang   der Jahrgang oder null
	 *
	 * @return true, wenn ein Jahrgang der gymnasialen Oberstufe angegeben ist
	 */
	private static istOberstufe(jahrgang: Jahrgaenge | null): boolean {
		return (jahrgang as unknown === Jahrgaenge.JAHRGANG_11 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_12 as unknown) || (jahrgang as unknown === Jahrgaenge.JAHRGANG_13 as unknown) || (jahrgang as unknown === Jahrgaenge.EF as unknown) || (jahrgang as unknown === Jahrgaenge.Q1 as unknown) || (jahrgang as unknown === Jahrgaenge.Q2 as unknown);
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
	private static getEintrag(eintraege: List<PruefungsordnungKatalogEintrag>, kuerzelSchild: string): PruefungsordnungKatalogEintrag | null {
		for (const teil of kuerzelSchild.split("/")) {
			const pos: number = teil.lastIndexOf('-');
			const teilOhneZusatz: string = (pos > 0) ? teil.substring(0, pos) : teil;
			for (const eintrag of eintraege) {
				if (JavaObject.equalsTranspiler(teil, (eintrag.schluessel)) || JavaObject.equalsTranspiler(teilOhneZusatz, (eintrag.schluessel))) {
					return eintrag;
				}
			}
		}
		return null;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.utils.schule.PruefungsordnungUtils';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.utils.schule.PruefungsordnungUtils'].includes(name);
	}

	public static readonly class = new Class<PruefungsordnungUtils>('de.svws_nrw.core.utils.schule.PruefungsordnungUtils');

}

export function cast_de_svws_nrw_core_utils_schule_PruefungsordnungUtils(obj: unknown): PruefungsordnungUtils {
	return obj as PruefungsordnungUtils;
}
