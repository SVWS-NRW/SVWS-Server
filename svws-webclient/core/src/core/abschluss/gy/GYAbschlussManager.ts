import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { IllegalStateException } from '../../../java/lang/IllegalStateException';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { ArrayList } from '../../../java/util/ArrayList';
import { JavaString } from '../../../java/lang/JavaString';
import { Logger } from '../../../core/logger/Logger';
import { Sek1AbschlussFaecherGruppe } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppe';
import { LogLevel } from '../../../core/logger/LogLevel';
import type { Predicate } from '../../../java/util/function/Predicate';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Arrays } from '../../../java/util/Arrays';

export class GYAbschlussManager extends JavaObject {

	/**
	 * Die Kursart der zweiten Fremdsprache
	 */
	private static readonly KURSART_ZWEITE_FREMDSPRACHE: string = "WPIGY";

	/**
	 * Die Kursarten des Wahlpflichtunterrichts der Klassen 9 und 10, der bei den Fremdsprachen nur die dritte umfasst (§ 17 Abs. 3 APO-S I)
	 */
	private static readonly KURSARTEN_DRITTE_FREMDSPRACHE: List<string> = Arrays.asList("FS3", "F3", "WPII", "SPA");

	/**
	 * Die Ziffern, die am Ende des Statistikkürzels einer Fremdsprache den Jahrgang des Beginns angeben können
	 */
	private static readonly ZIFFERN: string = "0123456789";

	/**
	 * Die Klasse, ab der die erste Fremdsprache beginnt
	 */
	private static readonly BEGINN_ERSTE_FREMDSPRACHE: number = 5;

	/**
	 * Die Klasse, ab der die zweite Fremdsprache spätestens beginnt (§ 17 Abs. 2 APO-S I)
	 */
	private static readonly BEGINN_ZWEITE_FREMDSPRACHE: number = 7;

	/**
	 * Die Jahrgänge, in denen eine Note für die zweite Fremdsprache erforderlich ist
	 */
	private static readonly JAHRGAENGE_ZWEITE_FREMDSPRACHE: List<string> = Arrays.asList("07", "08", "09", "10");

	/**
	 * Die Abschlüsse, welche am Ende der Klasse 9 erworben werden können: der ESA ohne und mit der Versetzung (§ 40 Abs. 4 APO-S I)
	 */
	private static readonly ABSCHLUESSE_09: List<SchulabschlussAllgemeinbildend> = Arrays.asList(SchulabschlussAllgemeinbildend.HA9A, SchulabschlussAllgemeinbildend.HA9);

	/**
	 * Die Abschlüsse, welche in der Klasse 10 erworben werden können (§§ 40 bis 43 APO-S I)
	 */
	private static readonly ABSCHLUESSE_10: List<SchulabschlussAllgemeinbildend> = Arrays.asList(SchulabschlussAllgemeinbildend.HA9, SchulabschlussAllgemeinbildend.HA10, SchulabschlussAllgemeinbildend.MSA, SchulabschlussAllgemeinbildend.MSA_Q, SchulabschlussAllgemeinbildend.MSA_Q1);

	/**
	 * Fremdsprachen
	 */
	private static readonly fremdsprache: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => JavaObject.equalsTranspiler("E", (f.kuerzel)) || ((f.istFremdsprache !== null) && f.istFremdsprache) };


	private constructor() {
		super();
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Bestimmt die Abschlüsse, welche in dem Jahrgang am Gymnasium erworben werden können.
	 *
	 * @param jahrgang   der Jahrgang
	 *
	 * @return die Abschlüsse, leer bei Jahrgängen ohne Abschluss
	 */
	public static getAbschluesse(jahrgang: string | null): List<SchulabschlussAllgemeinbildend> {
		if (JavaObject.equalsTranspiler("09", (jahrgang))) {
			return GYAbschlussManager.ABSCHLUESSE_09;
		}
		return JavaObject.equalsTranspiler("10", (jahrgang)) ? GYAbschlussManager.ABSCHLUESSE_10 : new ArrayList();
	}

	/**
	 * Bestimmt den Jahrgang, in dem die Fremdsprache begonnen wurde, aus der Ziffer am Ende des Statistikkürzels (z.B. F7).
	 *
	 * @param fach   die Fremdsprache
	 *
	 * @return der Jahrgang oder null, wenn das Kürzel keine Angabe enthält. Die Ziffern 0 und 1 stehen für die gymnasiale Oberstufe.
	 */
	private static getBeginn(fach: AbschlussFach): number | null {
		const kuerzel: string = (fach.kuerzelStatistik === null) ? fach.kuerzel : fach.kuerzelStatistik;
		if (kuerzel.length < 2) {
			return null;
		}
		const ziffer: number = JavaString.indexOf(GYAbschlussManager.ZIFFERN, kuerzel.substring(kuerzel.length - 1));
		if (ziffer < 0) {
			return null;
		}
		return (ziffer < 2) ? (10 + ziffer) : ziffer;
	}

	private static istVergeben(fremdsprachen: List<AbschlussFach>, position: number): boolean {
		for (const fach of fremdsprachen) {
			if ((fach.positionSprachenfolge !== null) && (fach.positionSprachenfolge === position)) {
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
	private static getPositionNachBeginn(fach: AbschlussFach): number {
		if (GYAbschlussManager.KURSARTEN_DRITTE_FREMDSPRACHE.contains(fach.kursart)) {
			return 3;
		}
		const beginn: number | null = GYAbschlussManager.getBeginn(fach);
		if (beginn !== null) {
			if (beginn <= GYAbschlussManager.BEGINN_ERSTE_FREMDSPRACHE) {
				return 1;
			}
			return (beginn <= GYAbschlussManager.BEGINN_ZWEITE_FREMDSPRACHE) ? 2 : 3;
		}
		if (JavaObject.equalsTranspiler("E", (fach.kuerzel))) {
			return 1;
		}
		return JavaObject.equalsTranspiler(GYAbschlussManager.KURSART_ZWEITE_FREMDSPRACHE, (fach.kursart)) ? 2 : 0;
	}

	/**
	 * Ergänzt die Positionen der Fremdsprachen, zu denen es keine Angabe in der Sprachenfolge des Schülers gibt, anhand ihres Beginns. Ist die
	 * Position bereits an eine andere Fremdsprache vergeben, so rückt die Fremdsprache dahinter. Die Liste muss alle Fremdsprachen des
	 * Schülers enthalten, auch solche ohne Note, da ansonsten eine andere Fremdsprache deren Position einnehmen kann. Lässt sich die erste
	 * oder zweite Position nicht eindeutig zuordnen, so bleibt die Angabe bei den betroffenen Fremdsprachen leer.
	 *
	 * @param faecher   die Fächer des Schülers
	 */
	public static setPositionenFremdsprachen(faecher: List<AbschlussFach>): void {
		const fremdsprachen: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		const ohnePosition: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		let istErsteNachBeginnVorhanden: boolean = false;
		for (const fach of faecher) {
			if (!GYAbschlussManager.fremdsprache.test(fach)) {
				continue;
			}
			fremdsprachen.add(fach);
			if (fach.positionSprachenfolge === null) {
				ohnePosition.add(fach);
				istErsteNachBeginnVorhanden = istErsteNachBeginnVorhanden || (!JavaObject.equalsTranspiler("E", (fach.kuerzel)) && (GYAbschlussManager.getPositionNachBeginn(fach) === 1));
			}
		}
		const istErsteVergeben: boolean = GYAbschlussManager.istVergeben(fremdsprachen, 1);
		const istZweiteVergeben: boolean = GYAbschlussManager.istVergeben(fremdsprachen, 2);
		for (const fach of ohnePosition) {
			let position: number = GYAbschlussManager.getPositionNachBeginn(fach);
			if ((position === 0) && istErsteVergeben && istZweiteVergeben) {
				position = 3;
			}
			if ((position === 1) && (istErsteVergeben || (JavaObject.equalsTranspiler("E", (fach.kuerzel)) && istErsteNachBeginnVorhanden))) {
				position = 2;
			}
			if ((position === 2) && istZweiteVergeben) {
				position = 3;
			}
			fach.positionSprachenfolge = (position === 0) ? null : position;
		}
		GYAbschlussManager.removeMehrfachePosition(fremdsprachen, 1);
		GYAbschlussManager.removeMehrfachePosition(fremdsprachen, 2);
	}

	private static removeMehrfachePosition(fremdsprachen: List<AbschlussFach>, position: number): void {
		const betroffen: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		let istMehrfach: boolean = false;
		for (const fach of fremdsprachen) {
			if ((fach.positionSprachenfolge !== null) && (fach.positionSprachenfolge === position)) {
				istMehrfach = istMehrfach || (!betroffen.isEmpty() && !JavaObject.equalsTranspiler(betroffen.get(0).kuerzel, (fach.kuerzel)));
				betroffen.add(fach);
			}
		}
		if (istMehrfach) {
			for (const fach of betroffen) {
				fach.positionSprachenfolge = null;
			}
		}
	}

	private static getFremdsprache(faecher: List<AbschlussFach>, position: number): AbschlussFach | null {
		return new Sek1AbschlussFaecherGruppe(faecher, null, null).getFach(GYAbschlussManager.istFremdspracheMitPosition(position));
	}

	private static istFremdspracheMitPosition(position: number): Predicate<AbschlussFach> {
		return { test: (f: AbschlussFach) => (f.positionSprachenfolge !== null) && (f.positionSprachenfolge === position) && GYAbschlussManager.fremdsprache.test(f) };
	}

	/**
	 * Bestimmt die Fächer der Fächergruppe 1 für die Versetzung: Deutsch, Mathematik sowie die erste und zweite Fremdsprache (§ 27 APO-S I).
	 *
	 * @param faecher   die Fächer des Schülers
	 *
	 * @return die Kürzel der Fächer, ohne eine zweite Fremdsprache, solange diese noch nicht begonnen wurde
	 */
	public static getFaecherFG1(faecher: List<AbschlussFach>): List<string> {
		const result: List<string> = new ArrayList<string>();
		result.add("D");
		result.add("M");
		const erste: AbschlussFach | null = GYAbschlussManager.getFremdsprache(faecher, 1);
		if (erste !== null) {
			result.add(erste.kuerzel);
		}
		const zweite: AbschlussFach | null = GYAbschlussManager.getFremdsprache(faecher, 2);
		if (zweite !== null) {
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
	static getFaecherFG1MSA(faecher: List<AbschlussFach>): List<string> {
		const result: List<string> = new ArrayList<string>();
		result.addAll(Sek1AbschlussManager.FAECHER_ZP10);
		const zweite: AbschlussFach | null = GYAbschlussManager.getFremdsprache(faecher, 2);
		const weitere: AbschlussFach | null = ((zweite !== null) && JavaObject.equalsTranspiler("E", (zweite.kuerzel))) ? GYAbschlussManager.getFremdsprache(faecher, 1) : zweite;
		if (weitere !== null) {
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
	private static getHinweisKursart(faecher: List<AbschlussFach>): string {
		let result: string = "";
		for (const fach of faecher) {
			const beginn: number | null = GYAbschlussManager.getBeginn(fach);
			if (GYAbschlussManager.fremdsprache.test(fach) && GYAbschlussManager.KURSARTEN_DRITTE_FREMDSPRACHE.contains(fach.kursart) && (beginn !== null) && (beginn <= GYAbschlussManager.BEGINN_ZWEITE_FREMDSPRACHE)) {
				result += " Das Fach " + Sek1AbschlussManager.getKuerzelLog(fach) + " hat die Kursart " + fach.kursart + " des Wahlpflichtunterrichts der Klassen 9 und 10, beginnt nach dem Statistikkürzel aber bereits in der Klasse " + beginn + ".";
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
	static pruefeFaecher(input: AbschlussFaecher, logger: Logger): boolean {
		const istKlasse10: boolean = JavaObject.equalsTranspiler("10", (input.jahrgang));
		if (!Sek1AbschlussManager.pruefeFaecher(input, istKlasse10 ? Sek1AbschlussManager.FAECHER_ZP10 : Arrays.asList("D", "M"), logger)) {
			return false;
		}
		let unklar: string = "";
		for (const fach of input.faecher) {
			if (GYAbschlussManager.fremdsprache.test(fach) && (fach.positionSprachenfolge === null)) {
				unklar += (JavaString.isEmpty(unklar) ? "" : ", ") + Sek1AbschlussManager.getKuerzelLog(fach);
			}
		}
		const istErsteVorhanden: boolean = GYAbschlussManager.getFremdsprache(input.faecher, 1) !== null;
		const istZweiteErforderlich: boolean = GYAbschlussManager.JAHRGAENGE_ZWEITE_FREMDSPRACHE.contains(input.jahrgang);
		if (JavaString.isEmpty(unklar) && istErsteVorhanden && (!istZweiteErforderlich || (GYAbschlussManager.getFremdsprache(input.faecher, 2) !== null))) {
			return true;
		}
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => Fehler: " + (JavaString.isEmpty(unklar) ? ("Es wurde keine Note für die " + (istErsteVorhanden ? "zweite" : "erste") + " Fremdsprache gefunden." + GYAbschlussManager.getHinweisKursart(input.faecher)) : ("Die Sprachenfolge ist unklar: " + unklar + " lässt sich keiner Position eindeutig zuordnen.")));
		return false;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.gy.GYAbschlussManager';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.gy.GYAbschlussManager'].includes(name);
	}

	public static readonly class = new Class<GYAbschlussManager>('de.svws_nrw.core.abschluss.gy.GYAbschlussManager');

}

export function cast_de_svws_nrw_core_abschluss_gy_GYAbschlussManager(obj: unknown): GYAbschlussManager {
	return obj as GYAbschlussManager;
}
