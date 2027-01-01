import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { ArrayList } from '../../../java/util/ArrayList';
import { Service } from '../../../core/Service';
import { Logger } from '../../../core/logger/Logger';
import { RSAbschlussManager } from '../../../core/abschluss/rs/RSAbschlussManager';
import { LogLevel } from '../../../core/logger/LogLevel';
import { Sek1AbschlussFaecherGruppe } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppe';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussRegeln } from '../../../core/abschluss/sek1/Sek1AbschlussRegeln';
import { Sek1AbschlussFaecherGruppen } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppen';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Arrays } from '../../../java/util/Arrays';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';

export class ServiceRSVersetzung extends Service {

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
		const kuerzelFG1: List<string> = RSAbschlussManager.getFaecherFG1(jahrgang, null);
		const gewertet: List<AbschlussFach> = !mahnungen ? faecher : Sek1AbschlussRegeln.beruecksichtigeMahnungen(faecher, kuerzelFG1, JavaObject.equalsTranspiler("09", (jahrgang)), { test: (angepasst: List<AbschlussFach>) => Sek1AbschlussRegeln.pruefeAnforderungenRealschule(new Sek1AbschlussFaecherGruppen(angepasst, kuerzelFG1), new Logger()) }, logger);
		return Sek1AbschlussRegeln.pruefeAnforderungenRealschule(new Sek1AbschlussFaecherGruppen(gewertet, kuerzelFG1), logger);
	}

	/**
	 * Prüft, ob in dem Jahrgang eine Versetzung stattfindet und die übergebenen Daten für die Berechnung geeignet sind.
	 *
	 * @param input    die Abschlussfächer
	 * @param logger   der Logger
	 *
	 * @return true, falls eine Berechnung möglich ist, ansonsten false
	 */
	static istBerechenbar(input: AbschlussFaecher, logger: Logger): boolean {
		if (!ServiceRSVersetzung.JAHRGAENGE.contains(input.jahrgang)) {
			logger.logLn(LogLevel.INFO, " => Fehler: In dem Jahrgang " + input.jahrgang + " findet an der Realschule keine Versetzung statt.");
			return false;
		}
		return RSAbschlussManager.pruefeFaecher(input, logger);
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
		this.logger.logLn(LogLevel.INFO, "Prüfe Versetzung (Klasse " + (((jahrgang !== null) && jahrgang.startsWith("0")) ? jahrgang.substring(1) : jahrgang) + ", § 26 APO-S I):");
		this.logger.logLn(LogLevel.DEBUG, "==============================");
		if ((jahrgang === null) || !ServiceRSVersetzung.istBerechenbar(input, this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		const faecher: List<AbschlussFach> = new Sek1AbschlussFaecherGruppe(input.faecher, null, null).getFaecher({ test: (f: AbschlussFach) => !Sek1AbschlussManager.lernbereichsnote.test(f) });
		if (ServiceRSVersetzung.istVersetzt(faecher, jahrgang, mahnungen, this.logger)) {
			this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			if (JavaObject.equalsTranspiler("09", (jahrgang))) {
				this.logger.logLn(LogLevel.INFO, " => versetzt: APO-S I § 26, damit ist auch der ESA erworben: APO-S I § 40 (4)");
				return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9, true);
			}
			this.logger.logLn(LogLevel.INFO, " => versetzt: APO-S I § 26");
			return AbschlussManager.getErgebnis(null, true);
		}
		this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		this.logger.logLn(LogLevel.INFO, " => nicht versetzt");
		const npFaecher: List<string> = JavaObject.equalsTranspiler("06", (jahrgang)) ? new ArrayList() : Sek1AbschlussManager.getNachpruefungsfaecher(faecher, Sek1AbschlussManager.mangelhaft, { test: (verbessert: List<AbschlussFach>) => ServiceRSVersetzung.istVersetzt(verbessert, jahrgang, mahnungen, new Logger()) });
		return Sek1AbschlussManager.getErgebnisNichtErreicht(null, faecher, npFaecher, this.logger);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.rs.ServiceRSVersetzung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.Service', 'de.svws_nrw.core.abschluss.rs.ServiceRSVersetzung'].includes(name);
	}

	public static readonly class = new Class<ServiceRSVersetzung>('de.svws_nrw.core.abschluss.rs.ServiceRSVersetzung');

}

export function cast_de_svws_nrw_core_abschluss_rs_ServiceRSVersetzung(obj: unknown): ServiceRSVersetzung {
	return obj as ServiceRSVersetzung;
}
