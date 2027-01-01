import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { ArrayList } from '../../../java/util/ArrayList';
import { Service } from '../../../core/Service';
import { Logger } from '../../../core/logger/Logger';
import { LogLevel } from '../../../core/logger/LogLevel';
import type { Predicate } from '../../../java/util/function/Predicate';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussFaecherGruppen } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppen';
import { HSAbschlussManager } from '../../../core/abschluss/hs/HSAbschlussManager';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';

export class ServiceHSVersetzung10B extends Service {

	/**
	 * Fächer mit einer mindestens guten Note
	 */
	private static readonly gut: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => f.note < 3 };


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	/**
	 * Prüft die Anforderungen mit den angegebenen Fächern. Die Fächer werden nicht verändert.
	 *
	 * @param faecher   die Fächer
	 * @param logger    der Logger
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	private static istErreicht(faecher: List<AbschlussFach>, logger: Logger): boolean {
		const gruppen: Sek1AbschlussFaecherGruppen = new Sek1AbschlussFaecherGruppen(faecher, HSAbschlussManager.FAECHER_DME);
		gruppen.fg2.entferneFaecher(Sek1AbschlussManager.lernbereichsnote);
		logger.logLn(LogLevel.DEBUG, " -> FG1: Fächer " + gruppen.fg1.toString());
		logger.logLn(LogLevel.DEBUG, " -> FG2: Fächer " + gruppen.fg2.toString());
		const defizite: number = gruppen.fg1.getFaecherAnzahl(Sek1AbschlussManager.defizit) + gruppen.fg2.getFaecherAnzahl(Sek1AbschlussManager.defizit);
		if (defizite > 0) {
			logger.logLn(LogLevel.INFO, " -> nicht alle Leistungen sind mindestens ausreichend (§ 25 Abs. 3 Satz 1)");
			return false;
		}
		const erweiterungskursBefriedigend: AbschlussFach | null = gruppen.fg1.getFach({ test: (f: AbschlussFach) => HSAbschlussManager.erweiterungskurs.test(f) && Sek1AbschlussManager.ausgleich.test(f) });
		if (erweiterungskursBefriedigend === null) {
			logger.logLn(LogLevel.INFO, " -> weder in Englisch noch in Mathematik eine mindestens befriedigende Leistung im Erweiterungskurs (§ 25 Abs. 3 Satz 2)");
			return false;
		}
		const erweiterungskursGut: AbschlussFach | null = gruppen.fg1.getFach({ test: (f: AbschlussFach) => HSAbschlussManager.erweiterungskurs.test(f) && ServiceHSVersetzung10B.gut.test(f) });
		const gutFG1: number = gruppen.fg1.getFaecherAnzahl(ServiceHSVersetzung10B.gut);
		const befriedigendFG1: number = gruppen.fg1.getFaecherAnzahl(Sek1AbschlussManager.ausgleich);
		const gutFG2: number = gruppen.fg2.getFaecherAnzahl(ServiceHSVersetzung10B.gut);
		const befriedigendFG2: number = gruppen.fg2.getFaecherAnzahl(Sek1AbschlussManager.ausgleich);
		if ((gutFG1 === 3) && (befriedigendFG2 >= 2) && (erweiterungskursGut !== null)) {
			logger.logLn(LogLevel.INFO, " -> D, M, E mindestens gut und zwei weitere Fächer mindestens befriedigend (§ 25 Abs. 3 Nr. 1)");
			return true;
		}
		if ((befriedigendFG1 === 3) && (gutFG2 >= 2)) {
			logger.logLn(LogLevel.INFO, " -> D, M, E mindestens befriedigend und zwei weitere Fächer mindestens gut (§ 25 Abs. 3 Nr. 2)");
			return true;
		}
		if ((befriedigendFG1 >= 2) && (gutFG2 >= 4)) {
			logger.logLn(LogLevel.INFO, " -> zwei der Fächer D, M, E mindestens befriedigend und vier weitere Fächer mindestens gut (§ 25 Abs. 3 Nr. 3)");
			return true;
		}
		logger.logLn(LogLevel.INFO, " -> keine der Bedingungen nach § 25 Abs. 3 Nr. 1 bis 3 erfüllt: D, M, E mindestens gut " + gutFG1 + ", mindestens befriedigend " + befriedigendFG1 + "; weitere Fächer mindestens gut " + gutFG2 + ", mindestens befriedigend " + befriedigendFG2);
		return false;
	}

	/**
	 * Prüft, ob die Berechtigung nur deshalb nicht festgestellt werden kann, weil in Englisch und Mathematik weder ein Grund- noch ein
	 * Erweiterungskurs angegeben ist. Dies betrifft Schulen mit einer anderen Unterrichtsorganisation (§ 14 Abs. 2 Satz 2 APO-S I). Dafür
	 * werden die Anforderungen so geprüft, als wären die Noten in beiden Fächern in einem Erweiterungskurs erbracht worden.
	 *
	 * @param faecher   die Fächer
	 *
	 * @return true, falls die Angabe der Kursart fehlt und die Noten in einem Erweiterungskurs ausreichen würden
	 */
	private static fehltKursart(faecher: List<AbschlussFach>): boolean {
		const angenommen: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		for (const fach of faecher) {
			if (HSAbschlussManager.grundkurs.test(fach) || HSAbschlussManager.erweiterungskurs.test(fach)) {
				return false;
			}
			const kopie: AbschlussFach = Sek1AbschlussManager.kopiere(fach, fach.note);
			if (JavaObject.equalsTranspiler("E", (fach.kuerzel)) || JavaObject.equalsTranspiler("M", (fach.kuerzel))) {
				kopie.kursart = HSAbschlussManager.KURSART_ERWEITERUNGSKURS;
			}
			angenommen.add(kopie);
		}
		return ServiceHSVersetzung10B.istErreicht(angenommen, new Logger());
	}

	/**
	 * Führt die Prüfung anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input    die Abschlussfächer
	 *
	 * @return das Ergebnis, erworben gibt dabei an, ob die Berechtigung zum Besuch der Klasse 10 Typ B vorliegt
	 */
	public berechne(input: AbschlussFaecher): AbschlussErgebnis {
		this.logger.logLn(LogLevel.INFO, "Prüfe Berechtigung zum Besuch der Klasse 10 Typ B (§ 25 Abs. 3 APO-S I):");
		this.logger.logLn(LogLevel.DEBUG, "==============================");
		if (!HSAbschlussManager.pruefeFaecher(input, this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (ServiceHSVersetzung10B.istErreicht(input.faecher, this.logger)) {
			this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			this.logger.logLn(LogLevel.INFO, " => versetzt in die Klasse 10 Typ B: APO-S I § 25 (3), damit ist auch der ESA erworben: APO-S I § 40 (2)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9, true);
		}
		this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		this.logger.logLn(LogLevel.INFO, " => keine Berechtigung zum Besuch der Klasse 10 Typ B");
		if (ServiceHSVersetzung10B.fehltKursart(input.faecher)) {
			this.logger.logLn(LogLevel.INFO, " -> Hinweis: In Englisch und Mathematik ist weder ein Grundkurs (G_H) noch ein Erweiterungskurs (E_H) angegeben. Die Berechtigung lässt sich daher nicht feststellen, mit den Noten in einem Erweiterungskurs wäre sie erreicht (§ 25 Abs. 3).");
		}
		const npFaecher: List<string> = Sek1AbschlussManager.getNachpruefungsfaecher(input.faecher, { test: (f: AbschlussFach) => Sek1AbschlussManager.mangelhaft.test(f) && !Sek1AbschlussManager.lernbereichsnote.test(f) }, { test: (verbessert: List<AbschlussFach>) => ServiceHSVersetzung10B.istErreicht(verbessert, new Logger()) });
		return Sek1AbschlussManager.getErgebnisNichtErreicht(null, input.faecher, npFaecher, this.logger);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.hs.ServiceHSVersetzung10B';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.hs.ServiceHSVersetzung10B', 'de.svws_nrw.core.Service'].includes(name);
	}

	public static readonly class = new Class<ServiceHSVersetzung10B>('de.svws_nrw.core.abschluss.hs.ServiceHSVersetzung10B');

}

export function cast_de_svws_nrw_core_abschluss_hs_ServiceHSVersetzung10B(obj: unknown): ServiceHSVersetzung10B {
	return obj as ServiceHSVersetzung10B;
}
