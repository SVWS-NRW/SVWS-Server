import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { IllegalStateException } from '../../../java/lang/IllegalStateException';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { ArrayList } from '../../../java/util/ArrayList';
import { Logger } from '../../../core/logger/Logger';
import { LogLevel } from '../../../core/logger/LogLevel';
import { Sek1AbschlussFaecherGruppe } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppe';
import type { Predicate } from '../../../java/util/function/Predicate';
import { Sek1AbschlussFaecherGruppen } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppen';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Arrays } from '../../../java/util/Arrays';

export class Sek1AbschlussRegeln extends JavaObject {

	/**
	 * Die Fächer der Fächergruppe 1 beim ESA
	 */
	private static readonly FAECHER_FG1_ESA: List<string> = Arrays.asList("D", "M");

	/**
	 * Die Fächer der Fächergruppe 1 beim EESA
	 */
	private static readonly FAECHER_FG1_EESA: List<string> = Arrays.asList("D", "M", "LBNW", "LBAL");

	/**
	 * Fächer mit einer Note, die für die Berechtigung zum Besuch der gymnasialen Oberstufe ausgeglichen werden muss (§ 43 Abs. 1 APO-S I)
	 */
	private static readonly defizitOberstufe: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => f.note > 3 };

	/**
	 * Fächer mit einer Note, die für die Berechtigung zum Besuch der gymnasialen Oberstufe zum Ausgleich genutzt werden kann
	 */
	private static readonly ausgleichOberstufe: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => f.note < 3 };


	private constructor() {
		super();
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Prüft die Versetzungsanforderungen der Hauptschule (§§ 22 Abs. 1, 25 Abs. 1 und 2 APO-S I). Diese sind nicht erfüllt bei
	 * <ul>
	 *   <li>der Note ungenügend in einem Fach der Fächergruppe 1 (§ 22 Abs. 1, § 25 Abs. 1),</li>
	 *   <li>mehr als einem mangelhaften Fach in der Fächergruppe 1 (§ 25 Abs. 1 Nr. 1),</li>
	 *   <li>einem mangelhaften Fach in der Fächergruppe 1 und mehr als einem Defizit in den übrigen Fächern (§ 25 Abs. 1 Nr. 2),</li>
	 *   <li>mehr als zwei Defiziten in den übrigen Fächern (§ 25 Abs. 1 Nr. 3) oder</li>
	 *   <li>zwei Defiziten in den übrigen Fächern, die beide ungenügend sind (§ 25 Abs. 1 Nr. 3).</li>
	 * </ul>
	 *
	 * @param faecher   die Fächergruppen
	 * @param logger    der Logger
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	public static pruefeAnforderungenHauptschule(faecher: Sek1AbschlussFaecherGruppen, logger: Logger): boolean {
		logger.logLn(LogLevel.DEBUG, " -> FG1: Fächer " + faecher.fg1.toString());
		logger.logLn(LogLevel.DEBUG, " -> FG2: Fächer " + faecher.fg2.toString());
		if (faecher.fg1.getFaecherAnzahl(Sek1AbschlussManager.ungenuegend) > 0) {
			logger.logLn(LogLevel.INFO, " -> FG1: ungenügend in " + faecher.fg1.getKuerzelListe(Sek1AbschlussManager.ungenuegend) + " ist nicht zulässig (§ 22 Abs. 1, § 25 Abs. 1)");
			return false;
		}
		const defiziteFG1: number = faecher.fg1.getFaecherAnzahl(Sek1AbschlussManager.mangelhaft);
		const defiziteFG2: number = faecher.fg2.getFaecherAnzahl(Sek1AbschlussManager.defizit);
		if (defiziteFG1 > 0) {
			logger.logLn(LogLevel.DEBUG, " -> FG1: Defizite " + faecher.fg1.getKuerzelListe(Sek1AbschlussManager.mangelhaft));
		}
		if (defiziteFG2 > 0) {
			logger.logLn(LogLevel.DEBUG, " -> FG2: Defizite " + faecher.fg2.getKuerzelListe(Sek1AbschlussManager.defizit));
		}
		if (defiziteFG1 > 1) {
			logger.logLn(LogLevel.INFO, " -> FG1: höchstens ein Defizit ist zulässig, vorhanden sind " + defiziteFG1 + " (§ 25 Abs. 1 Nr. 1)");
			return false;
		}
		if ((defiziteFG1 === 1) && (defiziteFG2 > 1)) {
			logger.logLn(LogLevel.INFO, " -> neben dem Defizit in FG1 ist nur ein Defizit in FG2 zulässig, vorhanden sind " + defiziteFG2 + " (§ 25 Abs. 1 Nr. 2)");
			return false;
		}
		if (defiziteFG2 > 2) {
			logger.logLn(LogLevel.INFO, " -> FG2: höchstens zwei Defizite sind zulässig, vorhanden sind " + defiziteFG2 + " (§ 25 Abs. 1 Nr. 3)");
			return false;
		}
		if ((defiziteFG2 === 2) && (faecher.fg2.getFaecherAnzahl(Sek1AbschlussManager.ungenuegend) > 1)) {
			logger.logLn(LogLevel.INFO, " -> FG2: von zwei Defiziten darf nur eines ungenügend sein (§ 25 Abs. 1 Nr. 3)");
			return false;
		}
		return true;
	}

	/**
	 * Prüft die Versetzungsanforderungen der Realschule (§ 26 APO-S I). Diese gelten auch für den Mittleren Schulabschluss. Zulässig sind
	 * <ul>
	 *   <li>ein mangelhaftes Fach in der Fächergruppe 1, wenn es durch eine mindestens befriedigende Leistung in einem anderen Fach dieser
	 *       Fächergruppe ausgeglichen wird (Nr. 1), und daneben ein Defizit in den übrigen Fächern (Nr. 2),</li>
	 *   <li>ein Defizit in den übrigen Fächern (Nr. 3) oder</li>
	 *   <li>zwei Defizite in den übrigen Fächern, darunter höchstens ein ungenügendes, wenn eines durch eine mindestens befriedigende Leistung
	 *       in einem beliebigen Fach ausgeglichen wird (Nr. 4).</li>
	 * </ul>
	 *
	 * @param faecher   die Fächergruppen
	 * @param logger    der Logger
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	public static pruefeAnforderungenRealschule(faecher: Sek1AbschlussFaecherGruppen, logger: Logger): boolean {
		logger.logLn(LogLevel.DEBUG, " -> FG1: Fächer " + faecher.fg1.toString());
		logger.logLn(LogLevel.DEBUG, " -> FG2: Fächer " + faecher.fg2.toString());
		if (faecher.fg1.getFaecherAnzahl(Sek1AbschlussManager.ungenuegend) > 0) {
			logger.logLn(LogLevel.INFO, " -> FG1: ungenügend in " + faecher.fg1.getKuerzelListe(Sek1AbschlussManager.ungenuegend) + " kann nicht ausgeglichen werden (§ 26 Nr. 1)");
			return false;
		}
		const defiziteFG1: number = faecher.fg1.getFaecherAnzahl(Sek1AbschlussManager.mangelhaft);
		const defiziteFG2: number = faecher.fg2.getFaecherAnzahl(Sek1AbschlussManager.defizit);
		if (defiziteFG1 > 0) {
			logger.logLn(LogLevel.DEBUG, " -> FG1: Defizite " + faecher.fg1.getKuerzelListe(Sek1AbschlussManager.mangelhaft));
		}
		if (defiziteFG2 > 0) {
			logger.logLn(LogLevel.DEBUG, " -> FG2: Defizite " + faecher.fg2.getKuerzelListe(Sek1AbschlussManager.defizit));
		}
		if (defiziteFG1 > 1) {
			logger.logLn(LogLevel.INFO, " -> FG1: höchstens ein Defizit ist zulässig, vorhanden sind " + defiziteFG1 + " (§ 26 Nr. 1)");
			return false;
		}
		const ausgleichFG1: AbschlussFach | null = faecher.fg1.getFach(Sek1AbschlussManager.ausgleich);
		if (defiziteFG1 === 1) {
			if (ausgleichFG1 === null) {
				logger.logLn(LogLevel.INFO, " -> kein Ausgleich für das Defizit in FG1 durch eine mindestens befriedigende Leistung in der FG1 vorhanden (§ 26 Nr. 1)");
				return false;
			}
			logger.logLn(LogLevel.DEBUG, " -> Gleiche das Defizit in FG1 mit " + Sek1AbschlussManager.getKuerzelLog(ausgleichFG1) + " aus.");
			if (defiziteFG2 > 1) {
				logger.logLn(LogLevel.INFO, " -> neben dem Defizit in FG1 ist nur ein Defizit in FG2 zulässig, vorhanden sind " + defiziteFG2 + " (§ 26 Nr. 2)");
				return false;
			}
			return true;
		}
		if (defiziteFG2 <= 1) {
			return true;
		}
		if (defiziteFG2 > 2) {
			logger.logLn(LogLevel.INFO, " -> FG2: höchstens zwei Defizite sind zulässig, vorhanden sind " + defiziteFG2 + " (§ 26 Nr. 4)");
			return false;
		}
		if (faecher.fg2.getFaecherAnzahl(Sek1AbschlussManager.ungenuegend) > 1) {
			logger.logLn(LogLevel.INFO, " -> FG2: von zwei Defiziten darf nur eines ungenügend sein (§ 26 Nr. 4)");
			return false;
		}
		const ausgleichFG2: AbschlussFach | null = faecher.fg2.getFach(Sek1AbschlussManager.ausgleich);
		const ausgleich: AbschlussFach | null = (ausgleichFG2 !== null) ? ausgleichFG2 : ausgleichFG1;
		if (ausgleich === null) {
			logger.logLn(LogLevel.INFO, " -> kein Ausgleich für die beiden Defizite in FG2 durch eine mindestens befriedigende Leistung vorhanden (§ 26 Nr. 4)");
			return false;
		}
		logger.logLn(LogLevel.DEBUG, " -> Gleiche ein Defizit in FG2 mit " + Sek1AbschlussManager.getKuerzelLog(ausgleich) + " aus.");
		return true;
	}

	/**
	 * Prüft die Versetzungsanforderungen des Gymnasiums (§ 27 APO-S I). Zulässig sind
	 * <ul>
	 *   <li>ein mangelhaftes Fach in der Fächergruppe 1, wenn es durch eine mindestens befriedigende Leistung in einem anderen Fach dieser
	 *       Fächergruppe ausgeglichen wird (Satz 1 Nr. 1) und es in den übrigen Fächern kein Defizit gibt (Satz 2),</li>
	 *   <li>ein Defizit in den übrigen Fächern (Satz 1 Nr. 2a) oder</li>
	 *   <li>zwei Defizite in den übrigen Fächern, darunter höchstens ein ungenügendes, wenn es eine mindestens befriedigende Leistung in einem
	 *       beliebigen Fach gibt (Satz 1 Nr. 2b).</li>
	 * </ul>
	 *
	 * @param faecher   die Fächergruppen, die Fächergruppe 1 besteht aus Deutsch, Mathematik sowie der ersten und zweiten Fremdsprache
	 * @param logger    der Logger
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	public static pruefeAnforderungenGymnasium(faecher: Sek1AbschlussFaecherGruppen, logger: Logger): boolean {
		logger.logLn(LogLevel.DEBUG, " -> FG1: Fächer " + faecher.fg1.toString());
		logger.logLn(LogLevel.DEBUG, " -> FG2: Fächer " + faecher.fg2.toString());
		if (faecher.fg1.getFaecherAnzahl(Sek1AbschlussManager.ungenuegend) > 0) {
			logger.logLn(LogLevel.INFO, " -> FG1: ungenügend in " + faecher.fg1.getKuerzelListe(Sek1AbschlussManager.ungenuegend) + " kann nicht ausgeglichen werden (§ 27 Satz 1 Nr. 1)");
			return false;
		}
		const defiziteFG1: number = faecher.fg1.getFaecherAnzahl(Sek1AbschlussManager.mangelhaft);
		const defiziteFG2: number = faecher.fg2.getFaecherAnzahl(Sek1AbschlussManager.defizit);
		if (defiziteFG1 > 0) {
			logger.logLn(LogLevel.DEBUG, " -> FG1: Defizite " + faecher.fg1.getKuerzelListe(Sek1AbschlussManager.mangelhaft));
		}
		if (defiziteFG2 > 0) {
			logger.logLn(LogLevel.DEBUG, " -> FG2: Defizite " + faecher.fg2.getKuerzelListe(Sek1AbschlussManager.defizit));
		}
		if (defiziteFG1 > 1) {
			logger.logLn(LogLevel.INFO, " -> FG1: höchstens ein Defizit ist zulässig, vorhanden sind " + defiziteFG1 + " (§ 27 Satz 1 Nr. 1)");
			return false;
		}
		const ausgleichFG1: AbschlussFach | null = faecher.fg1.getFach(Sek1AbschlussManager.ausgleich);
		if (defiziteFG1 === 1) {
			if (defiziteFG2 > 0) {
				logger.logLn(LogLevel.INFO, " -> neben dem Defizit in FG1 ist kein Defizit in FG2 zulässig, vorhanden sind " + defiziteFG2 + " (§ 27 Satz 2)");
				return false;
			}
			if (ausgleichFG1 === null) {
				logger.logLn(LogLevel.INFO, " -> kein Ausgleich für das Defizit in FG1 durch eine mindestens befriedigende Leistung in der FG1 vorhanden (§ 27 Satz 1 Nr. 1)");
				return false;
			}
			logger.logLn(LogLevel.DEBUG, " -> Gleiche das Defizit in FG1 mit " + Sek1AbschlussManager.getKuerzelLog(ausgleichFG1) + " aus.");
			return true;
		}
		if (defiziteFG2 <= 1) {
			return true;
		}
		if (defiziteFG2 > 2) {
			logger.logLn(LogLevel.INFO, " -> FG2: höchstens zwei Defizite sind zulässig, vorhanden sind " + defiziteFG2 + " (§ 27 Satz 1 Nr. 2)");
			return false;
		}
		if (faecher.fg2.getFaecherAnzahl(Sek1AbschlussManager.ungenuegend) > 1) {
			logger.logLn(LogLevel.INFO, " -> FG2: von zwei Defiziten darf nur eines ungenügend sein (§ 27 Satz 1 Nr. 2b)");
			return false;
		}
		const ausgleichFG2: AbschlussFach | null = faecher.fg2.getFach(Sek1AbschlussManager.ausgleich);
		const ausgleich: AbschlussFach | null = (ausgleichFG2 !== null) ? ausgleichFG2 : ausgleichFG1;
		if (ausgleich === null) {
			logger.logLn(LogLevel.INFO, " -> kein Ausgleich für die beiden Defizite in FG2 durch eine mindestens befriedigende Leistung vorhanden (§ 27 Satz 1 Nr. 2b)");
			return false;
		}
		logger.logLn(LogLevel.DEBUG, " -> Gleiche ein Defizit in FG2 mit " + Sek1AbschlussManager.getKuerzelLog(ausgleich) + " aus.");
		return true;
	}

	/**
	 * Prüft die Anforderungen für den Ersten Schulabschluss an der Realschule und am Gymnasium, wenn am Ende der Klasse 9 keine
	 * Versetzung erfolgt. Es gelten die Versetzungsanforderungen der Hauptschule mit den Regelungen der VV 40.4:
	 * <ul>
	 *   <li>Die Fächergruppe 1 besteht aus Deutsch und Mathematik, Englisch zählt als übriges Fach.</li>
	 *   <li>Die Leistungen in Englisch und Mathematik werden um eine Notenstufe besser gewertet.</li>
	 *   <li>Andere Fremdsprachen als Englisch bleiben unberücksichtigt.</li>
	 * </ul>
	 *
	 * @param faecher   die Fächer
	 * @param logger    der Logger
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	public static pruefeAnforderungenESA(faecher: List<AbschlussFach>, logger: Logger): boolean {
		const gewertet: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		for (const fach of faecher) {
			if (Sek1AbschlussManager.lernbereichsnote.test(fach)) {
				continue;
			}
			if (Sek1AbschlussManager.weitereFremdsprache.test(fach)) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": weitere Fremdsprache, wird nicht gewertet (VV 40.4)");
				continue;
			}
			const istBesserGewertet: boolean = (JavaObject.equalsTranspiler("E", (fach.kuerzel)) || JavaObject.equalsTranspiler("M", (fach.kuerzel))) && (fach.note > 1);
			if (istBesserGewertet) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": Note " + fach.note + " wird als " + (fach.note - 1) + " gewertet (VV 40.4)");
			}
			gewertet.add(Sek1AbschlussManager.kopiere(fach, istBesserGewertet ? (fach.note - 1) : fach.note));
		}
		return Sek1AbschlussRegeln.pruefeAnforderungenHauptschule(new Sek1AbschlussFaecherGruppen(gewertet, Sek1AbschlussRegeln.FAECHER_FG1_ESA), logger);
	}

	/**
	 * Prüft, ob die Lernbereichsnoten vorhanden sind, ohne die der Erweiterte Erste Schulabschluss an der Realschule, am Gymnasium und in
	 * der Klasse 10 Typ A der Hauptschule nicht festgestellt werden kann. Nach den VV 41.1.1 (Hauptschule) und 41.1.3 (Realschule und
	 * Gymnasium) zu § 41 Abs. 1 APO-S I wird für die Lernbereiche Naturwissenschaften und Gesellschaftslehre bzw. an der Hauptschule
	 * Wirtschaft und Arbeitswelt jeweils eine Gesamtnote gebildet, welche die Fachlehrkräfte gemeinsam festsetzen. Eine zusätzliche Benotung der
	 * Einzelfächer findet nicht statt. Die Noten der Einzelfächer können eine fehlende Lernbereichsnote daher nicht ersetzen und es kann
	 * auch keine Gesamtnote aus ihnen berechnet werden. Fehlt eine Lernbereichsnote, so wird dies im Log ausgegeben.
	 *
	 * @param faecher           die Fächer
	 * @param bezeichnungLBAL   die Bezeichnung des Lernbereichs, dessen Note mit dem Kürzel LBAL übergeben wird
	 * @param vorschrift        die Verwaltungsvorschrift für die Ausgabe im Log
	 * @param logger            der Logger
	 *
	 * @return true, falls beide Lernbereichsnoten vorhanden sind, ansonsten false
	 */
	public static pruefeLernbereichsnoten(faecher: List<AbschlussFach>, bezeichnungLBAL: string, vorschrift: string, logger: Logger): boolean {
		let hatLBNW: boolean = false;
		let hatLBAL: boolean = false;
		for (const fach of faecher) {
			hatLBNW = hatLBNW || JavaObject.equalsTranspiler("LBNW", (fach.kuerzel));
			hatLBAL = hatLBAL || JavaObject.equalsTranspiler("LBAL", (fach.kuerzel));
		}
		if (hatLBNW && hatLBAL) {
			return true;
		}
		const fehlend: string = hatLBNW ? bezeichnungLBAL : (hatLBAL ? "Naturwissenschaften" : ("Naturwissenschaften und " + bezeichnungLBAL));
		logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		logger.logLn(LogLevel.INFO, " => Der EESA kann nicht festgestellt werden, es fehlt die Lernbereichsnote für " + fehlend + " (" + vorschrift + ").");
		return false;
	}

	/**
	 * Prüft die Anforderungen für den Erweiterten Ersten Schulabschluss an der Realschule und am Gymnasium (§ 41 Abs. 1 APO-S I). Es gelten
	 * die Versetzungsanforderungen der Hauptschule mit den Regelungen der VV 41.1.3:
	 * <ul>
	 *   <li>Die Fächergruppe 1 besteht aus Deutsch, Mathematik und den Lernbereichen Naturwissenschaften und Gesellschaftslehre.</li>
	 *   <li>Die Lernbereichsnote Naturwissenschaften (LBNW) ersetzt die Noten in BI, CH und PH, die Lernbereichsnote Gesellschaftslehre
	 *       (LBAL) die Noten in GE, EK, PK, PÖ, WP (Wirtschaft-Politik) und WW (Wirtschaft).</li>
	 *   <li>Englisch zählt als übriges Fach, andere Fremdsprachen bleiben unberücksichtigt.</li>
	 * </ul>
	 * Beide Lernbereichsnoten müssen vorhanden sein, siehe {@link #pruefeLernbereichsnoten}.
	 *
	 * @param faecher   die Fächer
	 * @param logger    der Logger
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	public static pruefeAnforderungenEESA(faecher: List<AbschlussFach>, logger: Logger): boolean {
		const gewertet: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		for (const fach of faecher) {
			if (Sek1AbschlussManager.weitereFremdsprache.test(fach)) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": weitere Fremdsprache, wird nicht gewertet (VV 41.1.3)");
			} else
				if (!Sek1AbschlussManager.lernbereichNW.test(fach) && !Sek1AbschlussManager.lernbereichAL.test(fach)) {
					gewertet.add(fach);
				}
		}
		Sek1AbschlussRegeln.logErsetzteFaecher(faecher, "LBNW", Sek1AbschlussManager.lernbereichNW, logger);
		Sek1AbschlussRegeln.logErsetzteFaecher(faecher, "LBAL", Sek1AbschlussManager.lernbereichAL, logger);
		return Sek1AbschlussRegeln.pruefeAnforderungenHauptschule(new Sek1AbschlussFaecherGruppen(gewertet, Sek1AbschlussRegeln.FAECHER_FG1_EESA), logger);
	}

	private static logErsetzteFaecher(faecher: List<AbschlussFach>, lernbereichsnote: string, lernbereich: Predicate<AbschlussFach>, logger: Logger): void {
		const gruppe: Sek1AbschlussFaecherGruppe = new Sek1AbschlussFaecherGruppe(faecher, null, null);
		const note: AbschlussFach | null = gruppe.getFach({ test: (f: AbschlussFach) => JavaObject.equalsTranspiler(lernbereichsnote, (f.kuerzel)) });
		if ((note !== null) && (gruppe.getFaecherAnzahl(lernbereich) > 0)) {
			logger.logLn(LogLevel.INFO, " -> " + lernbereichsnote + ": Note " + note.note + " ersetzt die Noten in " + gruppe.getKuerzelListe(lernbereich) + " (VV 41.1.3)");
		}
	}

	/**
	 * Prüft die Anforderungen für die Berechtigung zum Besuch der gymnasialen Oberstufe an der Hauptschule und der Realschule (§ 43 Abs. 1
	 * APO-S I). Alle Leistungen müssen mindestens befriedigend sein. Für schlechtere Leistungen gilt:
	 * <ul>
	 *   <li>Die Fächergruppe 1 besteht aus Deutsch, Mathematik und Englisch.</li>
	 *   <li>Die Note ungenügend kann in keinem Fach ausgeglichen werden, die Note mangelhaft nicht in der Fächergruppe 1.</li>
	 *   <li>Höchstens eine ausreichende Leistung in der Fächergruppe 1 kann durch eine mindestens gute Leistung in einem anderen Fach
	 *       dieser Fächergruppe ausgeglichen werden.</li>
	 *   <li>Höchstens drei nicht befriedigende Leistungen in den übrigen Fächern, darunter höchstens eine mangelhafte, können durch jeweils
	 *       eine mindestens gute Leistung in einem anderen Fach ausgeglichen werden.</li>
	 *   <li>Jedes Fach kann nur einmal zum Ausgleich herangezogen werden.</li>
	 * </ul>
	 *
	 * @param faecher   die Fächer
	 * @param logger    der Logger
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	public static pruefeAnforderungenOberstufe(faecher: List<AbschlussFach>, logger: Logger): boolean {
		const gruppen: Sek1AbschlussFaecherGruppen = new Sek1AbschlussFaecherGruppen(faecher, Sek1AbschlussManager.FAECHER_ZP10);
		gruppen.fg2.entferneFaecher(Sek1AbschlussManager.lernbereichsnote);
		logger.logLn(LogLevel.DEBUG, " -> FG1: Fächer " + gruppen.fg1.toString());
		logger.logLn(LogLevel.DEBUG, " -> FG2: Fächer " + gruppen.fg2.toString());
		if (gruppen.fg1.getFaecherAnzahl(Sek1AbschlussManager.defizit) > 0) {
			logger.logLn(LogLevel.INFO, " -> FG1: nicht ausreichend in " + gruppen.fg1.getKuerzelListe(Sek1AbschlussManager.defizit) + " kann nicht ausgeglichen werden (§ 43 Abs. 1)");
			return false;
		}
		if (gruppen.fg2.getFaecherAnzahl(Sek1AbschlussManager.ungenuegend) > 0) {
			logger.logLn(LogLevel.INFO, " -> FG2: ungenügend in " + gruppen.fg2.getKuerzelListe(Sek1AbschlussManager.ungenuegend) + " kann nicht ausgeglichen werden (§ 43 Abs. 1)");
			return false;
		}
		if (gruppen.fg2.getFaecherAnzahl(Sek1AbschlussManager.mangelhaft) > 1) {
			logger.logLn(LogLevel.INFO, " -> FG2: nur eine mangelhafte Leistung kann ausgeglichen werden, mangelhaft sind " + gruppen.fg2.getKuerzelListe(Sek1AbschlussManager.mangelhaft) + " (§ 43 Abs. 1)");
			return false;
		}
		const defiziteFG1: number = gruppen.fg1.getFaecherAnzahl(Sek1AbschlussRegeln.defizitOberstufe);
		const defiziteFG2: number = gruppen.fg2.getFaecherAnzahl(Sek1AbschlussRegeln.defizitOberstufe);
		if (defiziteFG1 > 0) {
			logger.logLn(LogLevel.DEBUG, " -> FG1: Defizite " + gruppen.fg1.getKuerzelListe(Sek1AbschlussRegeln.defizitOberstufe));
		}
		if (defiziteFG2 > 0) {
			logger.logLn(LogLevel.DEBUG, " -> FG2: Defizite " + gruppen.fg2.getKuerzelListe(Sek1AbschlussRegeln.defizitOberstufe));
		}
		if (defiziteFG1 > 1) {
			logger.logLn(LogLevel.INFO, " -> FG1: höchstens ein Defizit ist zulässig, vorhanden sind " + defiziteFG1 + " (§ 43 Abs. 1)");
			return false;
		}
		if (defiziteFG2 > 3) {
			logger.logLn(LogLevel.INFO, " -> FG2: höchstens drei Defizite sind zulässig, vorhanden sind " + defiziteFG2 + " (§ 43 Abs. 1)");
			return false;
		}
		const ausgleicheFG1: number = gruppen.fg1.getFaecherAnzahl(Sek1AbschlussRegeln.ausgleichOberstufe);
		if (ausgleicheFG1 < defiziteFG1) {
			logger.logLn(LogLevel.INFO, " -> kein Ausgleich für das Defizit in FG1 durch eine mindestens gute Leistung in der FG1 vorhanden (§ 43 Abs. 1)");
			return false;
		}
		const ausgleiche: number = ausgleicheFG1 + gruppen.fg2.getFaecherAnzahl(Sek1AbschlussRegeln.ausgleichOberstufe);
		if (ausgleiche < (defiziteFG1 + defiziteFG2)) {
			logger.logLn(LogLevel.INFO, " -> nicht genügend Ausgleiche vorhanden: " + ausgleiche + " für " + (defiziteFG1 + defiziteFG2) + " Defizite (§ 43 Abs. 1)");
			return false;
		}
		Sek1AbschlussRegeln.logAusgleiche(gruppen, logger);
		return true;
	}

	/**
	 * Ordnet den Defiziten die Fächer zu, die diese ausgleichen, und gibt sie im Log aus. Dabei kommt zuerst das Defizit in der
	 * Fächergruppe 1, da dieses nur mit einem Fach aus der Fächergruppe 1 ausgeglichen werden kann.
	 *
	 * @param gruppen   die Fächergruppen, in denen genügend Ausgleiche vorhanden sind
	 * @param logger    der Logger
	 */
	private static logAusgleiche(gruppen: Sek1AbschlussFaecherGruppen, logger: Logger): void {
		const defizite: List<AbschlussFach> = gruppen.fg1.getFaecher(Sek1AbschlussRegeln.defizitOberstufe);
		defizite.addAll(gruppen.fg2.getFaecher(Sek1AbschlussRegeln.defizitOberstufe));
		const ausgleiche: List<AbschlussFach> = gruppen.fg1.getFaecher(Sek1AbschlussRegeln.ausgleichOberstufe);
		ausgleiche.addAll(gruppen.fg2.getFaecher(Sek1AbschlussRegeln.ausgleichOberstufe));
		for (let i: number = 0; i < defizite.size(); i++) {
			logger.logLn(LogLevel.INFO, " -> Gleiche " + Sek1AbschlussManager.getKuerzelLog(defizite.get(i)) + " mit " + Sek1AbschlussManager.getKuerzelLog(ausgleiche.get(i)) + " aus");
		}
	}

	/**
	 * Berücksichtigt bei einer Versetzung, ob nicht ausreichende Leistungen gemahnt wurden (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG). Eine
	 * nicht gemahnte, nicht ausreichende Leistung in einem Fach bleibt unberücksichtigt und wird als ausreichend gewertet. Dies gilt
	 * nicht, wenn mit der Versetzung ein Abschluss oder eine Berechtigung verbunden ist (§ 7 Abs. 4 Satz 3). Die Fächer werden nicht verändert.
	 *
	 * @param faecher                 die Fächer
	 * @param kuerzelFG1              die Kürzel der Fächer der Fächergruppe 1
	 * @param istAbschlussVerbunden   gibt an, ob mit der Versetzung ein Abschluss oder eine Berechtigung verbunden ist
	 * @param istErreicht             prüft, ob mit den Fächern die Versetzungsanforderungen erfüllt sind
	 * @param logger                  der Logger
	 *
	 * @return die Fächer mit den gewerteten Noten
	 */
	public static beruecksichtigeMahnungen(faecher: List<AbschlussFach>, kuerzelFG1: List<string>, istAbschlussVerbunden: boolean, istErreicht: Predicate<List<AbschlussFach>>, logger: Logger): List<AbschlussFach> {
		const gruppen: Sek1AbschlussFaecherGruppen = new Sek1AbschlussFaecherGruppen(faecher, kuerzelFG1);
		const nichtGemahnt: List<AbschlussFach> = gruppen.fg1.getFaecher(Sek1AbschlussManager.nichtGemahntesDefizit);
		nichtGemahnt.addAll(gruppen.fg2.getFaecher(Sek1AbschlussManager.nichtGemahntesDefizit));
		if (istAbschlussVerbunden) {
			for (const fach of nichtGemahnt) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": nicht gemahnt, zählt aber, da mit der Versetzung ein Abschluss oder eine Berechtigung verbunden ist (§ 7 Abs. 4 Satz 3 APO-S I)");
			}
			return faecher;
		}
		for (const fach of faecher) {
			if (Sek1AbschlussManager.defizitSeitHalbjahr.test(fach)) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": nicht gemahnt, zählt aber, da die Leistung bereits im Halbjahreszeugnis nicht ausreichend war (Note " + fach.noteHalbjahr + ", § 7 Abs. 3 APO-S I)");
			}
		}
		if (nichtGemahnt.isEmpty()) {
			return faecher;
		}
		let unberuecksichtigt: AbschlussFach = nichtGemahnt.get(0);
		for (const kandidat of nichtGemahnt) {
			if (istErreicht.test(Sek1AbschlussRegeln.ohneDefizit(faecher, kandidat))) {
				unberuecksichtigt = kandidat;
				break;
			}
		}
		logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(unberuecksichtigt) + ": nicht gemahnt, die Note " + unberuecksichtigt.note + " bleibt unberücksichtigt und wird als 4 gewertet (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)");
		for (const fach of nichtGemahnt) {
			if (!JavaObject.equalsTranspiler(fach.kuerzel, (unberuecksichtigt.kuerzel))) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": nicht gemahnt, zählt aber, da nur ein Fach unberücksichtigt bleibt (§ 50 Abs. 4 SchulG)");
			}
		}
		return Sek1AbschlussRegeln.ohneDefizit(faecher, unberuecksichtigt);
	}

	/**
	 * Kopiert die Fächer und wertet dabei das angegebene Fach als ausreichend.
	 *
	 * @param faecher   die Fächer
	 * @param defizit   das Fach, dessen Defizit unberücksichtigt bleibt
	 *
	 * @return die Kopien der Fächer
	 */
	private static ohneDefizit(faecher: List<AbschlussFach>, defizit: AbschlussFach): List<AbschlussFach> {
		const result: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		for (const fach of faecher) {
			result.add(Sek1AbschlussManager.kopiere(fach, JavaObject.equalsTranspiler(fach.kuerzel, (defizit.kuerzel)) ? 4 : fach.note));
		}
		return result;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.sek1.Sek1AbschlussRegeln';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.sek1.Sek1AbschlussRegeln'].includes(name);
	}

	public static readonly class = new Class<Sek1AbschlussRegeln>('de.svws_nrw.core.abschluss.sek1.Sek1AbschlussRegeln');

}

export function cast_de_svws_nrw_core_abschluss_sek1_Sek1AbschlussRegeln(obj: unknown): Sek1AbschlussRegeln {
	return obj as Sek1AbschlussRegeln;
}
