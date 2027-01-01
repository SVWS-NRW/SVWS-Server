import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { IllegalStateException } from '../../../java/lang/IllegalStateException';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Arrays } from '../../../java/util/Arrays';
import { Logger } from '../../../core/logger/Logger';
import type { Predicate } from '../../../java/util/function/Predicate';

export class HSAbschlussManager extends JavaObject {

	/**
	 * Die Klasse 10 Typ A, die zum Erwerb des EESA führt (§ 14 Abs. 3 Nr. 1 APO-S I)
	 */
	public static readonly TYP_A: string = "A";

	/**
	 * Die Klasse 10 Typ B, die zum Erwerb des MSA führt (§ 14 Abs. 3 Nr. 2 APO-S I)
	 */
	public static readonly TYP_B: string = "B";

	/**
	 * Die Bezeichnung des Lernbereichs, dessen Note beim EESA mit dem Kürzel LBAL übergeben wird
	 */
	static readonly LERNBEREICH_LBAL: string = "Wirtschaft und Arbeitswelt";

	/**
	 * Die Fächer Deutsch, Mathematik und Englisch, die für jede Berechnung vorhanden sein müssen
	 */
	static readonly FAECHER_DME: List<string> = Arrays.asList("D", "M", "E");

	/**
	 * Die Fächer der Fächergruppe 1, wenn Englisch zu den übrigen Fächern zählt (§ 25 Abs. 2 APO-S I)
	 */
	static readonly FAECHER_DM: List<string> = Arrays.asList("D", "M");

	/**
	 * Die Fächer der Fächergruppe 1 in der Klasse 10 Typ A: Deutsch, Mathematik und die Noten der beiden Lernbereiche (VV 41.1.1)
	 */
	static readonly FAECHER_FG1_TYP_A: List<string> = Arrays.asList("D", "M", "LBNW", "LBAL");

	/**
	 * Die Kursart eines Erweiterungskurses in Englisch oder Mathematik (§ 14 Abs. 2 APO-S I)
	 */
	static readonly KURSART_ERWEITERUNGSKURS: string = "E_H";

	/**
	 * Die Kursart eines Grundkurses in Englisch oder Mathematik (§ 14 Abs. 2 APO-S I)
	 */
	private static readonly KURSART_GRUNDKURS: string = "G_H";

	/**
	 *  Die Kürzel der Fächer des Lernbereichs Wirtschaft und Arbeitswelt: Technik, Wirtschaft und Hauswirtschaft, auch als Schwerpunkte der
	 *  Arbeitslehre (AH, AT, AW) bzw. von Wirtschaft und Arbeitswelt (WX, WY, WZ)
	 */
	private static readonly FAECHER_LBAL: List<string> = Arrays.asList("AH", "AT", "AW", "HW", "TC", "WW", "WX", "WY", "WZ");

	/**
	 * Fächer des Wahlpflichtunterrichts
	 */
	static readonly wahlpflicht: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => (f.kursart !== null) && f.kursart.startsWith("WP") };

	/**
	 * Englisch oder Mathematik in einem Erweiterungskurs
	 */
	static readonly erweiterungskurs: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => (JavaObject.equalsTranspiler("E", (f.kuerzel)) || JavaObject.equalsTranspiler("M", (f.kuerzel))) && JavaObject.equalsTranspiler(HSAbschlussManager.KURSART_ERWEITERUNGSKURS, (f.kursart)) };

	/**
	 * Englisch oder Mathematik in einem Grundkurs
	 */
	static readonly grundkurs: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => (JavaObject.equalsTranspiler("E", (f.kuerzel)) || JavaObject.equalsTranspiler("M", (f.kuerzel))) && JavaObject.equalsTranspiler(HSAbschlussManager.KURSART_GRUNDKURS, (f.kursart)) };

	/**
	 * Fächer des Lernbereichs Wirtschaft und Arbeitswelt. Fächer des Wahlpflichtunterrichts gehören nicht dazu.
	 */
	static readonly lernbereichAL: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => HSAbschlussManager.FAECHER_LBAL.contains(f.kuerzel) && ((f.kursart === null) || !f.kursart.startsWith("WP")) };


	private constructor() {
		super();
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
	public static getFaecherFG1(jahrgang: string | null, typKlasse10: string | null): List<string> {
		if (JavaObject.equalsTranspiler("08", (jahrgang)) || JavaObject.equalsTranspiler("09", (jahrgang))) {
			return HSAbschlussManager.FAECHER_DM;
		}
		return (JavaObject.equalsTranspiler("10", (jahrgang)) && JavaObject.equalsTranspiler(HSAbschlussManager.TYP_A, (typKlasse10))) ? HSAbschlussManager.FAECHER_FG1_TYP_A : HSAbschlussManager.FAECHER_DME;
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
	public static getAbschluesse(jahrgang: string | null, typKlasse10: string | null): List<SchulabschlussAllgemeinbildend> {
		const result: List<SchulabschlussAllgemeinbildend> = new ArrayList<SchulabschlussAllgemeinbildend>();
		const istKlasse10: boolean = JavaObject.equalsTranspiler("10", (jahrgang));
		if (!istKlasse10 && !JavaObject.equalsTranspiler("09", (jahrgang))) {
			return result;
		}
		result.add(SchulabschlussAllgemeinbildend.HA9A);
		result.add(SchulabschlussAllgemeinbildend.HA9);
		if (istKlasse10) {
			result.add(SchulabschlussAllgemeinbildend.HA10);
			if (!JavaObject.equalsTranspiler(HSAbschlussManager.TYP_A, (typKlasse10))) {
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
	static pruefeFaecher(input: AbschlussFaecher, logger: Logger): boolean {
		return Sek1AbschlussManager.pruefeFaecher(input, HSAbschlussManager.FAECHER_DME, logger);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.hs.HSAbschlussManager';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.hs.HSAbschlussManager'].includes(name);
	}

	public static readonly class = new Class<HSAbschlussManager>('de.svws_nrw.core.abschluss.hs.HSAbschlussManager');

}

export function cast_de_svws_nrw_core_abschluss_hs_HSAbschlussManager(obj: unknown): HSAbschlussManager {
	return obj as HSAbschlussManager;
}
