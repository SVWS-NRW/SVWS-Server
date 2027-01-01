import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { ArrayList } from '../../../java/util/ArrayList';
import { Service } from '../../../core/Service';
import { GYAbschlussManager } from '../../../core/abschluss/gy/GYAbschlussManager';
import { Logger } from '../../../core/logger/Logger';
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

export class ServiceGYVersetzung extends Service {

	/**
	 * Die Jahrgänge, an deren Ende eine Versetzung stattfindet
	 */
	private static readonly JAHRGAENGE: List<string> = Arrays.asList("06", "07", "08", "09", "10");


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
		const kuerzelFG1: List<string> = GYAbschlussManager.getFaecherFG1(faecher);
		const gewertet: List<AbschlussFach> = !mahnungen ? faecher : Sek1AbschlussRegeln.beruecksichtigeMahnungen(faecher, kuerzelFG1, JavaObject.equalsTranspiler("09", (jahrgang)) || JavaObject.equalsTranspiler("10", (jahrgang)), { test: (angepasst: List<AbschlussFach>) => Sek1AbschlussRegeln.pruefeAnforderungenGymnasium(new Sek1AbschlussFaecherGruppen(angepasst, kuerzelFG1), new Logger()) }, logger);
		return Sek1AbschlussRegeln.pruefeAnforderungenGymnasium(new Sek1AbschlussFaecherGruppen(gewertet, kuerzelFG1), logger);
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
		if (!ServiceGYVersetzung.JAHRGAENGE.contains(input.jahrgang)) {
			logger.logLn(LogLevel.INFO, " => Fehler: In dem Jahrgang " + input.jahrgang + " findet am Gymnasium keine Versetzung nach der APO-S I statt.");
			return false;
		}
		return GYAbschlussManager.pruefeFaecher(input, logger);
	}

	private static getFaecher(input: AbschlussFaecher): List<AbschlussFach> {
		return new Sek1AbschlussFaecherGruppe(input.faecher, null, null).getFaecher({ test: (f: AbschlussFach) => !Sek1AbschlussManager.lernbereichsnote.test(f) });
	}

	/**
	 * Prüft, ob in der Klasse 10 nach den aktuellen Noten die Versetzungsanforderungen erfüllt sind. Damit wird ein fehlender Erster
	 * Schulabschluss nachträglich erworben (§ 40 Abs. 5 APO-S I).
	 *
	 * @param input   die Abschlussfächer
	 *
	 * @return true, falls die Anforderungen erfüllt sind, ansonsten false
	 */
	static hatAnforderungen10(input: AbschlussFaecher): boolean {
		return ServiceGYVersetzung.istVersetzt(ServiceGYVersetzung.getFaecher(input), "10", false, new Logger());
	}

	private static getMeldungVersetzt(jahrgang: string): string {
		if (JavaObject.equalsTranspiler("09", (jahrgang))) {
			return " => versetzt: APO-S I § 27, damit ist auch der ESA erworben: APO-S I § 40 (4)";
		}
		return JavaObject.equalsTranspiler("10", (jahrgang)) ? " => versetzt: APO-S I § 27, damit ist auch die Berechtigung zum Besuch der gymnasialen Oberstufe erworben: APO-S I § 43 (3)" : " => versetzt: APO-S I § 27";
	}

	/**
	 * Führt die Prüfung der Versetzung anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input       die Abschlussfächer
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG)
	 *
	 * @return das Ergebnis, erworben gibt dabei an, ob eine Versetzung erfolgt. Am Ende der Klassen 9 und 10 wird mit der Versetzung auch
	 *         der dadurch erworbene Abschluss bzw. die Berechtigung angegeben.
	 */
	public berechne(input: AbschlussFaecher, mahnungen: boolean): AbschlussErgebnis {
		const jahrgang: string | null = input.jahrgang;
		this.logger.logLn(LogLevel.INFO, "Prüfe Versetzung (Klasse " + (((jahrgang !== null) && jahrgang.startsWith("0")) ? jahrgang.substring(1) : jahrgang) + ", § 27 APO-S I):");
		this.logger.logLn(LogLevel.DEBUG, "==============================");
		if ((jahrgang === null) || !ServiceGYVersetzung.istBerechenbar(input, this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		const faecher: List<AbschlussFach> = ServiceGYVersetzung.getFaecher(input);
		if (ServiceGYVersetzung.istVersetzt(faecher, jahrgang, mahnungen, this.logger)) {
			this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			this.logger.logLn(LogLevel.INFO, ServiceGYVersetzung.getMeldungVersetzt(jahrgang));
			if (JavaObject.equalsTranspiler("09", (jahrgang))) {
				return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9, true);
			}
			return AbschlussManager.getErgebnis(JavaObject.equalsTranspiler("10", (jahrgang)) ? SchulabschlussAllgemeinbildend.MSA_Q : null, true);
		}
		this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		this.logger.logLn(LogLevel.INFO, " => nicht versetzt");
		return Sek1AbschlussManager.getErgebnisNichtErreicht(null, faecher, this.getNachpruefungsfaecher(faecher, jahrgang, mahnungen), this.logger);
	}

	private getNachpruefungsfaecher(faecher: List<AbschlussFach>, jahrgang: string, mahnungen: boolean): List<string> {
		if (JavaObject.equalsTranspiler("06", (jahrgang))) {
			return new ArrayList();
		}
		if (JavaObject.equalsTranspiler("10", (jahrgang))) {
			return Sek1AbschlussManager.getNachpruefungsfaecher10(faecher, Sek1AbschlussManager.mangelhaft, { test: (verbessert: List<AbschlussFach>) => ServiceGYVersetzung.istVersetzt(verbessert, jahrgang, mahnungen, new Logger()) }, this.logger);
		}
		return Sek1AbschlussManager.getNachpruefungsfaecher(faecher, Sek1AbschlussManager.mangelhaft, { test: (verbessert: List<AbschlussFach>) => ServiceGYVersetzung.istVersetzt(verbessert, jahrgang, mahnungen, new Logger()) });
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.gy.ServiceGYVersetzung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.Service', 'de.svws_nrw.core.abschluss.gy.ServiceGYVersetzung'].includes(name);
	}

	public static readonly class = new Class<ServiceGYVersetzung>('de.svws_nrw.core.abschluss.gy.ServiceGYVersetzung');

}

export function cast_de_svws_nrw_core_abschluss_gy_ServiceGYVersetzung(obj: unknown): ServiceGYVersetzung {
	return obj as ServiceGYVersetzung;
}
