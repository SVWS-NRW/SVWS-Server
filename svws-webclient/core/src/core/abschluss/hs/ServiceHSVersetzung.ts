import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { ArrayList } from '../../../java/util/ArrayList';
import { Service } from '../../../core/Service';
import { Logger } from '../../../core/logger/Logger';
import { LogLevel } from '../../../core/logger/LogLevel';
import { Sek1AbschlussFaecherGruppe } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppe';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussRegeln } from '../../../core/abschluss/sek1/Sek1AbschlussRegeln';
import { Sek1AbschlussFaecherGruppen } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppen';
import { HSAbschlussManager } from '../../../core/abschluss/hs/HSAbschlussManager';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Arrays } from '../../../java/util/Arrays';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';

export class ServiceHSVersetzung extends Service {

	/**
	 * Die Jahrgänge, an deren Ende eine Versetzung stattfindet
	 */
	private static readonly JAHRGAENGE: List<string> = Arrays.asList("06", "07", "08", "09");


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	/**
	 * Wendet die Regelungen für den Ersten Schulabschluss an der Hauptschule an (VV 40.2). Die übergebenen Fächer werden nicht verändert.
	 *
	 * @param faecher   die Fächer
	 * @param logger    der Logger
	 *
	 * @return die Fächer mit den gewerteten Noten
	 */
	private static getFaecherESA(faecher: List<AbschlussFach>, logger: Logger): List<AbschlussFach> {
		const result: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		for (const fach of faecher) {
			if (Sek1AbschlussManager.weitereFremdsprache.test(fach)) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": weitere Fremdsprache, wird nicht gewertet (VV 40.2)");
				continue;
			}
			const istBesserGewertet: boolean = HSAbschlussManager.erweiterungskurs.test(fach) && (fach.note > 1);
			if (istBesserGewertet) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": Note " + fach.note + " im Erweiterungskurs wird als " + (fach.note - 1) + " gewertet (VV 40.2)");
			}
			result.add(Sek1AbschlussManager.kopiere(fach, istBesserGewertet ? (fach.note - 1) : fach.note));
		}
		return result;
	}

	/**
	 * Prüft die Versetzung mit den angegebenen Fächern. Die Fächer werden nicht verändert.
	 *
	 * @param faecher     die Fächer
	 * @param jahrgang    der Jahrgang
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können
	 * @param logger      der Logger
	 *
	 * @return true, falls die Versetzungsanforderungen erfüllt sind, ansonsten false
	 */
	private static istVersetzt(faecher: List<AbschlussFach>, jahrgang: string, mahnungen: boolean, logger: Logger): boolean {
		const istKlasse9: boolean = JavaObject.equalsTranspiler("09", (jahrgang));
		const kuerzelFG1: List<string> = HSAbschlussManager.getFaecherFG1(jahrgang, null);
		const gewertet: List<AbschlussFach> = istKlasse9 ? ServiceHSVersetzung.getFaecherESA(faecher, logger) : faecher;
		const gemahnt: List<AbschlussFach> = !mahnungen ? gewertet : Sek1AbschlussRegeln.beruecksichtigeMahnungen(gewertet, kuerzelFG1, istKlasse9, { test: (angepasst: List<AbschlussFach>) => Sek1AbschlussRegeln.pruefeAnforderungenHauptschule(new Sek1AbschlussFaecherGruppen(angepasst, kuerzelFG1), new Logger()) }, logger);
		return Sek1AbschlussRegeln.pruefeAnforderungenHauptschule(new Sek1AbschlussFaecherGruppen(gemahnt, kuerzelFG1), logger);
	}

	/**
	 * Prüft, ob in dem Jahrgang eine Versetzung stattfindet und die übergebenen Daten für die Berechnung geeignet sind.
	 *
	 * @param input    die Abschlussfächer
	 * @param logger   der Logger
	 *
	 * @return true, falls eine Berechnung möglich ist, ansonsten false
	 */
	public static istBerechenbar(input: AbschlussFaecher, logger: Logger): boolean {
		if (!ServiceHSVersetzung.JAHRGAENGE.contains(input.jahrgang)) {
			logger.logLn(LogLevel.INFO, " => Fehler: In dem Jahrgang " + input.jahrgang + " findet an der Hauptschule keine Versetzung statt.");
			return false;
		}
		return HSAbschlussManager.pruefeFaecher(input, logger);
	}

	/**
	 * Prüft, ob in der Klasse 10 nach den aktuellen Noten die Versetzungsanforderungen der Hauptschule erfüllt sind, mit denen ein fehlender
	 * Erster Schulabschluss nachträglich erworben wird (§ 40 Abs. 5 APO-S I). Es gelten dieselben Anforderungen wie am Ende der Klasse 9.
	 *
	 * @param faecher   die Fächer
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	public static hatAnforderungenESA(faecher: List<AbschlussFach>): boolean {
		return ServiceHSVersetzung.istVersetzt(new Sek1AbschlussFaecherGruppe(faecher, null, null).getFaecher({ test: (f: AbschlussFach) => !Sek1AbschlussManager.lernbereichsnote.test(f) }), "09", false, new Logger());
	}

	/**
	 * Führt die Prüfung der Versetzung anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input       die Abschlussfächer
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)
	 *
	 * @return das Ergebnis, erworben gibt dabei an, ob eine Versetzung erfolgt. Am Ende der Klasse 9 wird mit der Versetzung auch
	 *         der dadurch erworbene Abschluss angegeben.
	 */
	public berechne(input: AbschlussFaecher, mahnungen: boolean): AbschlussErgebnis {
		const jahrgang: string | null = input.jahrgang;
		const istKlasse9: boolean = JavaObject.equalsTranspiler("09", (jahrgang));
		this.logger.logLn(LogLevel.INFO, istKlasse9 ? "Prüfe Versetzung in die Klasse 10 Typ A (§ 25 Abs. 1 und 2, § 40 Abs. 2 APO-S I):" : ("Prüfe Versetzung (Klasse " + (((jahrgang !== null) && jahrgang.startsWith("0")) ? jahrgang.substring(1) : jahrgang) + ", § 25 APO-S I):"));
		this.logger.logLn(LogLevel.DEBUG, "==============================");
		if ((jahrgang === null) || !ServiceHSVersetzung.istBerechenbar(input, this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		const faecher: List<AbschlussFach> = new Sek1AbschlussFaecherGruppe(input.faecher, null, null).getFaecher({ test: (f: AbschlussFach) => !Sek1AbschlussManager.lernbereichsnote.test(f) });
		if (ServiceHSVersetzung.istVersetzt(faecher, jahrgang, mahnungen, this.logger)) {
			this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			if (istKlasse9) {
				this.logger.logLn(LogLevel.INFO, " => versetzt in die Klasse 10 Typ A: APO-S I § 25, damit ist auch der ESA erworben: APO-S I § 40 (2)");
				return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9A, true);
			}
			this.logger.logLn(LogLevel.INFO, " => versetzt: APO-S I § 25");
			return AbschlussManager.getErgebnis(null, true);
		}
		this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		this.logger.logLn(LogLevel.INFO, istKlasse9 ? " => nicht in die Klasse 10 Typ A versetzt" : " => nicht versetzt");
		const npFaecher: List<string> = JavaObject.equalsTranspiler("06", (jahrgang)) ? new ArrayList() : Sek1AbschlussManager.getNachpruefungsfaecher(faecher, Sek1AbschlussManager.mangelhaft, { test: (verbessert: List<AbschlussFach>) => ServiceHSVersetzung.istVersetzt(verbessert, jahrgang, mahnungen, new Logger()) });
		return Sek1AbschlussManager.getErgebnisNichtErreicht(null, faecher, npFaecher, this.logger);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.hs.ServiceHSVersetzung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.hs.ServiceHSVersetzung', 'de.svws_nrw.core.Service'].includes(name);
	}

	public static readonly class = new Class<ServiceHSVersetzung>('de.svws_nrw.core.abschluss.hs.ServiceHSVersetzung');

}

export function cast_de_svws_nrw_core_abschluss_hs_ServiceHSVersetzung(obj: unknown): ServiceHSVersetzung {
	return obj as ServiceHSVersetzung;
}
