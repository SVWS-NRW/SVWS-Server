import { JavaObject } from '../../../java/lang/JavaObject';
import { IllegalStateException } from '../../../java/lang/IllegalStateException';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { HSAbschlussManager } from '../../../core/abschluss/hs/HSAbschlussManager';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Arrays } from '../../../java/util/Arrays';
import { Logger } from '../../../core/logger/Logger';

export class RSAbschlussManager extends JavaObject {

	/**
	 * Die Fächer der Fächergruppe 1 nach § 26 APO-S I ab der Klasse 7
	 */
	static readonly FAECHER_FG1: List<string> = Arrays.asList("D", "M", "E", "WP1");

	/**
	 * Die Schulgliederung des Hauptschulbildungsgangs, der an einer Realschule ab der Klasse 7 eingerichtet sein kann (§ 16 APO-S I)
	 */
	private static readonly GLIEDERUNG_HAUPTSCHULBILDUNGSGANG: string = "H";

	/**
	 * Die Fächer Deutsch, Mathematik und Englisch
	 */
	private static readonly FAECHER_DME: List<string> = Arrays.asList("D", "M", "E");

	/**
	 * Die Abschlüsse, welche am Ende der Klasse 9 erworben werden können (§ 40 APO-S I)
	 */
	private static readonly ABSCHLUESSE_09: List<SchulabschlussAllgemeinbildend> = Arrays.asList(SchulabschlussAllgemeinbildend.HA9);

	/**
	 * Die Abschlüsse, welche in der Klasse 10 erworben werden können (§§ 40 bis 43 APO-S I)
	 */
	private static readonly ABSCHLUESSE_10: List<SchulabschlussAllgemeinbildend> = Arrays.asList(SchulabschlussAllgemeinbildend.HA9, SchulabschlussAllgemeinbildend.HA10, SchulabschlussAllgemeinbildend.MSA, SchulabschlussAllgemeinbildend.MSA_Q);

	/**
	 * Die Abschlüsse, welche im Hauptschulbildungsgang in der Klasse 10 erworben werden können (§ 16 Abs. 4 und 5 APO-S I)
	 */
	private static readonly ABSCHLUESSE_10_HAUPTSCHULBILDUNGSGANG: List<SchulabschlussAllgemeinbildend> = Arrays.asList(SchulabschlussAllgemeinbildend.HA9, SchulabschlussAllgemeinbildend.HA10);


	private constructor() {
		super();
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Gibt an, ob es sich um den Hauptschulbildungsgang an einer Realschule handelt.
	 *
	 * @param schulgliederung   das Kürzel der Schulgliederung
	 *
	 * @return true, wenn es sich um den Hauptschulbildungsgang handelt
	 */
	public static istHauptschulbildungsgang(schulgliederung: string | null): boolean {
		return JavaObject.equalsTranspiler(RSAbschlussManager.GLIEDERUNG_HAUPTSCHULBILDUNGSGANG, (schulgliederung));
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
	public static getFaecherFG1(jahrgang: string | null, schulgliederung: string | null): List<string> {
		if (RSAbschlussManager.istHauptschulbildungsgang(schulgliederung)) {
			return HSAbschlussManager.getFaecherFG1(jahrgang, HSAbschlussManager.TYP_A);
		}
		return JavaObject.equalsTranspiler("06", (jahrgang)) ? RSAbschlussManager.FAECHER_DME : RSAbschlussManager.FAECHER_FG1;
	}

	/**
	 * Bestimmt die Abschlüsse, welche in dem Jahrgang an der Realschule erworben werden können.
	 *
	 * @param jahrgang          der Jahrgang
	 * @param schulgliederung   das Kürzel der Schulgliederung
	 *
	 * @return die Abschlüsse, leer bei Jahrgängen ohne Abschluss
	 */
	public static getAbschluesse(jahrgang: string | null, schulgliederung: string | null): List<SchulabschlussAllgemeinbildend> {
		if (JavaObject.equalsTranspiler("09", (jahrgang))) {
			return RSAbschlussManager.ABSCHLUESSE_09;
		}
		if (!JavaObject.equalsTranspiler("10", (jahrgang))) {
			return new ArrayList();
		}
		return RSAbschlussManager.istHauptschulbildungsgang(schulgliederung) ? RSAbschlussManager.ABSCHLUESSE_10_HAUPTSCHULBILDUNGSGANG : RSAbschlussManager.ABSCHLUESSE_10;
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
	static pruefeFaecher(input: AbschlussFaecher, logger: Logger): boolean {
		return Sek1AbschlussManager.pruefeFaecher(input, RSAbschlussManager.istHauptschulbildungsgang(input.schulgliederung) ? RSAbschlussManager.FAECHER_DME : RSAbschlussManager.getFaecherFG1(input.jahrgang, input.schulgliederung), logger);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.rs.RSAbschlussManager';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.rs.RSAbschlussManager'].includes(name);
	}

	public static readonly class = new Class<RSAbschlussManager>('de.svws_nrw.core.abschluss.rs.RSAbschlussManager');

}

export function cast_de_svws_nrw_core_abschluss_rs_RSAbschlussManager(obj: unknown): RSAbschlussManager {
	return obj as RSAbschlussManager;
}
