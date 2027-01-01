import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { IllegalStateException } from '../../../java/lang/IllegalStateException';
import { StringBuilder } from '../../../java/lang/StringBuilder';
import { ArrayList } from '../../../java/util/ArrayList';
import { JavaString } from '../../../java/lang/JavaString';
import { Logger } from '../../../core/logger/Logger';
import { LogLevel } from '../../../core/logger/LogLevel';
import { Sek1AbschlussFaecherGruppe } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppe';
import type { Predicate } from '../../../java/util/function/Predicate';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Arrays } from '../../../java/util/Arrays';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';
import { HashSet } from '../../../java/util/HashSet';

export class Sek1AbschlussManager extends JavaObject {

	/**
	 * Die Fächer der zentralen Prüfungen in Klasse 10. In diesen ist keine Nachprüfung möglich (§ 44 Abs. 3 Nr. 1 APO-S I).
	 */
	public static readonly FAECHER_ZP10: List<string> = Arrays.asList("D", "M", "E");

	/**
	 * Die Kürzel der Fächer, welche beim EESA durch die Lernbereichsnote Naturwissenschaften ersetzt werden
	 */
	private static readonly FAECHER_LBNW: List<string> = Arrays.asList("BI", "CH", "PH");

	/**
	 * Die Kürzel der Fächer, welche beim EESA durch die Lernbereichsnote Gesellschaftslehre ersetzt werden
	 */
	private static readonly FAECHER_LBAL: List<string> = Arrays.asList("GE", "EK", "PK", "PÖ", "WP", "WW");

	/**
	 * Die Kürzel der Fächer Wirtschaft und Arbeitswelt, welche an der Realschule nur im Wahlpflichtunterricht angeboten werden (§ 15 Abs. 2 APO-S I)
	 */
	private static readonly FAECHER_WIRTSCHAFT_ARBEITSWELT: List<string> = Arrays.asList("WX", "WY", "WZ");

	/**
	 * Die Zeichenkette, welche zum Trennen von Teilen des Logs verwendet wird.
	 */
	public static readonly LOG_SEPERATOR: string = "______________________________";

	/**
	 * Fächer mit einer nicht ausreichenden Note
	 */
	public static readonly defizit: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => f.note > 4 };

	/**
	 * Fächer mit der Note mangelhaft
	 */
	public static readonly mangelhaft: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => f.note === 5 };

	/**
	 * Fächer mit der Note ungenügend
	 */
	public static readonly ungenuegend: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => f.note === 6 };

	/**
	 * Fächer mit einer mindestens befriedigenden Note, welche ein Defizit ausgleichen können
	 */
	public static readonly ausgleich: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => f.note < 4 };

	/**
	 * Nicht ausreichende Leistungen, die weder gemahnt wurden noch bereits im Halbjahreszeugnis standen (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)
	 */
	public static readonly nichtGemahntesDefizit: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => (f.note > 4) && (f.istGemahnt !== null) && !f.istGemahnt && ((f.noteHalbjahr === null) || (f.noteHalbjahr < 5)) };

	/**
	 * Nicht gemahnte, aber bereits im Halbjahreszeugnis nicht ausreichende Leistungen (§ 7 Abs. 3 APO-S I)
	 */
	public static readonly defizitSeitHalbjahr: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => (f.note > 4) && (f.istGemahnt !== null) && !f.istGemahnt && (f.noteHalbjahr !== null) && (f.noteHalbjahr > 4) };

	/**
	 * Fremdsprachen außer Englisch, sie bleiben bei ESA und EESA unberücksichtigt
	 */
	public static readonly weitereFremdsprache: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => (f.istFremdsprache !== null) && f.istFremdsprache && !JavaObject.equalsTranspiler("E", (f.kuerzel)) };

	/**
	 * Fächer des Lernbereichs Naturwissenschaften
	 */
	public static readonly lernbereichNW: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => Sek1AbschlussManager.FAECHER_LBNW.contains(f.kuerzel) };

	/**
	 * Fächer des Lernbereichs Gesellschaftslehre. Fächer mit einer Kursart des Wahlpflichtunterrichts gehören nicht dazu.
	 */
	public static readonly lernbereichAL: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => Sek1AbschlussManager.FAECHER_LBAL.contains(f.kuerzel) && ((f.kursart === null) || !f.kursart.startsWith("WP")) };

	/**
	 * Lernbereichsnoten, diese werden nur beim EESA berücksichtigt
	 */
	public static readonly lernbereichsnote: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => JavaObject.equalsTranspiler("LBNW", (f.kuerzel)) || JavaObject.equalsTranspiler("LBAL", (f.kuerzel)) };


	private constructor() {
		super();
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Erstellt eine Kopie des Faches mit der angegebenen Note.
	 *
	 * @param fach   das Fach
	 * @param note   die Note der Kopie
	 *
	 * @return die Kopie
	 */
	public static kopiere(fach: AbschlussFach, note: number): AbschlussFach {
		const kopie: AbschlussFach = new AbschlussFach();
		kopie.kuerzel = fach.kuerzel;
		kopie.kuerzelSchule = fach.kuerzelSchule;
		kopie.kuerzelStatistik = fach.kuerzelStatistik;
		kopie.bezeichnung = fach.bezeichnung;
		kopie.note = note;
		kopie.istFremdsprache = fach.istFremdsprache;
		kopie.positionSprachenfolge = fach.positionSprachenfolge;
		kopie.kursart = fach.kursart;
		kopie.istGemahnt = fach.istGemahnt;
		kopie.noteHalbjahr = fach.noteHalbjahr;
		return kopie;
	}

	/**
	 * Gibt das Kürzel zurück, unter dem das Fach an der Schule geführt wird.
	 *
	 * @param fach   das Fach
	 *
	 * @return das Kürzel der Schule bzw. das in der Berechnung verwendete Kürzel, wenn keines angegeben ist
	 */
	public static getKuerzelSchule(fach: AbschlussFach): string {
		return ((fach.kuerzelSchule === null) || JavaString.isBlank(fach.kuerzelSchule)) ? fach.kuerzel : fach.kuerzelSchule;
	}

	/**
	 * Gibt das Kürzel für die Ausgabe im Log zurück. Weicht das in der Berechnung verwendete Kürzel von dem Kürzel der Schule ab, so
	 * wird es in Klammern ergänzt, z.B. F (WP1).
	 *
	 * @param fach   das Fach
	 *
	 * @return der Text für das Log
	 */
	public static getKuerzelLog(fach: AbschlussFach): string {
		const kuerzelSchule: string = Sek1AbschlussManager.getKuerzelSchule(fach);
		return JavaObject.equalsTranspiler(kuerzelSchule, (fach.kuerzel)) ? fach.kuerzel : (kuerzelSchule + " (" + fach.kuerzel + ")");
	}

	/**
	 * Prüft, ob die übergebenen Daten für eine Berechnung geeignet sind: Jedes Fach muss ein eindeutiges Kürzel und eine
	 * Note von 1 bis 6 haben und die Pflichtfächer müssen vorhanden sein. Ein Fehler wird im Log ausgegeben.
	 *
	 * @param input            die Abschlussfächer
	 * @param pflichtfaecher   die Kürzel der Fächer, die vorhanden sein müssen
	 * @param logger           der Logger
	 *
	 * @return true, falls die Daten für eine Berechnung geeignet sind, ansonsten false
	 */
	public static pruefeFaecher(input: AbschlussFaecher, pflichtfaecher: List<string>, logger: Logger): boolean {
		if (input.faecher === null) {
			return Sek1AbschlussManager.fehler(logger, "Es wurden keine Fächer zur Abschlussprüfung übergeben.");
		}
		const kuerzel: HashSet<string> = new HashSet<string>();
		for (const fach of input.faecher) {
			if ((fach === null) || (fach.kuerzel === null) || JavaString.isBlank(fach.kuerzel)) {
				return Sek1AbschlussManager.fehler(logger, "Es wurde ein Fach ohne Kürzel zur Abschlussprüfung übergeben.");
			}
			if ((fach.note < 1) || (fach.note > 6)) {
				return Sek1AbschlussManager.fehler(logger, "Das Fach " + Sek1AbschlussManager.getKuerzelLog(fach) + " hat keine gültige Note.");
			}
			if (!kuerzel.add(fach.kuerzel)) {
				return Sek1AbschlussManager.fehler(logger, "Das Fach " + Sek1AbschlussManager.getKuerzelLog(fach) + " wurde mehrfach zur Abschlussprüfung übergeben. Dies ist nicht zulässig.");
			}
		}
		for (const pflichtfach of pflichtfaecher) {
			if (!kuerzel.contains(pflichtfach)) {
				return Sek1AbschlussManager.fehler(logger, JavaObject.equalsTranspiler("WP1", (pflichtfach)) ? ("Es wurde keine Note für das Fach des Wahlpflichtunterrichts (WP1) gefunden." + Sek1AbschlussManager.getHinweisKursartWahlpflicht(input.faecher)) : ("Es wurde keine Note für das Fach " + pflichtfach + " gefunden."));
			}
		}
		return true;
	}

	/**
	 * Erstellt den Hinweis auf Fächer, die dem Wahlpflichtunterricht zuzuordnen sind, aber nicht die passende Kursart haben.
	 *
	 * @param faecher   die Fächer
	 *
	 * @return der Hinweis, leer, falls es keine solchen Fächer gibt
	 */
	private static getHinweisKursartWahlpflicht(faecher: List<AbschlussFach>): string {
		const sb: StringBuilder = new StringBuilder();
		for (const fach of faecher) {
			if (Sek1AbschlussManager.FAECHER_WIRTSCHAFT_ARBEITSWELT.contains(fach.kuerzel)) {
				sb.append(" Das Fach " + Sek1AbschlussManager.getKuerzelLog(fach) + " hat " + (((fach.kursart === null) || JavaString.isBlank(fach.kursart)) ? "keine Kursart" : ("die Kursart " + fach.kursart)) + ", erwartet wird eine Kursart, die mit WP1 beginnt.");
			}
		}
		return sb.toString();
	}

	private static fehler(logger: Logger, meldung: string): boolean {
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => Fehler: " + meldung);
		return false;
	}

	/**
	 * Bestimmt die Fächer, in welchen eine Verbesserung um eine Notenstufe durch eine Nachprüfung zum Erfolg führt. In einem mit
	 * ungenügend bewerteten Fach ist keine Nachprüfung möglich (VV 44.3), dies muss der Filter berücksichtigen.
	 *
	 * @param faecher       die Fächer
	 * @param kandidaten    der Filter für die Fächer, in denen eine Nachprüfung zulässig ist
	 * @param istErreicht   prüft, ob mit den Fächern das Ziel erreicht ist
	 *
	 * @return die Kürzel der möglichen Nachprüfungsfächer
	 */
	public static getNachpruefungsfaecher(faecher: List<AbschlussFach>, kandidaten: Predicate<AbschlussFach>, istErreicht: Predicate<List<AbschlussFach>>): List<string> {
		const result: List<string> = new ArrayList<string>();
		for (const kandidat of faecher) {
			if (!kandidaten.test(kandidat)) {
				continue;
			}
			const verbessert: List<AbschlussFach> = new ArrayList<AbschlussFach>();
			for (const fach of faecher) {
				verbessert.add(Sek1AbschlussManager.kopiere(fach, JavaObject.equalsTranspiler(fach.kuerzel, (kandidat.kuerzel)) ? (fach.note - 1) : fach.note));
			}
			if (istErreicht.test(verbessert)) {
				result.add(kandidat.kuerzel);
			}
		}
		return result;
	}

	/**
	 * Bestimmt die möglichen Nachprüfungsfächer in der Klasse 10. In den Fächern der zentralen Prüfungen ist keine Nachprüfung möglich
	 * (§ 44 Abs. 3 Nr. 1 APO-S I). Scheitert eine Nachprüfung nur daran, so wird dies im Log ausgegeben.
	 *
	 * @param faecher       die Fächer
	 * @param kandidaten    der Filter für die Fächer, deren Note durch eine Nachprüfung verbessert werden kann
	 * @param istErreicht   prüft, ob mit den Fächern das Ziel erreicht ist
	 * @param logger        der Logger
	 *
	 * @return die Kürzel der möglichen Nachprüfungsfächer
	 */
	public static getNachpruefungsfaecher10(faecher: List<AbschlussFach>, kandidaten: Predicate<AbschlussFach>, istErreicht: Predicate<List<AbschlussFach>>, logger: Logger): List<string> {
		const result: List<string> = new ArrayList<string>();
		for (const kuerzel of Sek1AbschlussManager.getNachpruefungsfaecher(faecher, kandidaten, istErreicht)) {
			if (Sek1AbschlussManager.FAECHER_ZP10.contains(kuerzel)) {
				logger.logLn(LogLevel.INFO, " -> In " + kuerzel + " ist keine Nachprüfung möglich, da es ein Fach der zentralen Prüfungen ist (§ 44 Abs. 3 Nr. 1)");
			} else {
				result.add(kuerzel);
			}
		}
		return result;
	}

	/**
	 * Erzeugt das Ergebnis für einen nicht erreichten Abschluss und gibt die Nachprüfungsmöglichkeiten im Log aus.
	 *
	 * @param abschluss    der Abschluss oder null bei einer Versetzung
	 * @param faecher      die Fächer
	 * @param npFaecher    die Kürzel der möglichen Nachprüfungsfächer
	 * @param logger       der Logger
	 *
	 * @return das Ergebnis
	 */
	public static getErgebnisNichtErreicht(abschluss: SchulabschlussAllgemeinbildend | null, faecher: List<AbschlussFach>, npFaecher: List<string>, logger: Logger): AbschlussErgebnis {
		const ergebnis: AbschlussErgebnis = AbschlussManager.getErgebnisNachpruefung(abschluss, npFaecher);
		if (AbschlussManager.hatNachpruefungsmoeglichkeit(ergebnis)) {
			logger.logLn(LogLevel.INFO, " -> Nachprüfungsmöglichkeit(en) in " + new Sek1AbschlussFaecherGruppe(faecher, npFaecher, null).getKuerzelListe({ test: (f: AbschlussFach) => true }));
		} else {
			logger.logLn(LogLevel.INFO, " -> KEINE Nachprüfungsmöglichkeiten!");
		}
		return ergebnis;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.sek1.Sek1AbschlussManager';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.sek1.Sek1AbschlussManager'].includes(name);
	}

	public static readonly class = new Class<Sek1AbschlussManager>('de.svws_nrw.core.abschluss.sek1.Sek1AbschlussManager');

}

export function cast_de_svws_nrw_core_abschluss_sek1_Sek1AbschlussManager(obj: unknown): Sek1AbschlussManager {
	return obj as Sek1AbschlussManager;
}
