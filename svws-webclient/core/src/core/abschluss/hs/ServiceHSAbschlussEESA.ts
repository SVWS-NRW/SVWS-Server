import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { ArrayList } from '../../../java/util/ArrayList';
import { Service } from '../../../core/Service';
import { Logger } from '../../../core/logger/Logger';
import { LogLevel } from '../../../core/logger/LogLevel';
import { Sek1AbschlussFaecherGruppe } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppe';
import type { Predicate } from '../../../java/util/function/Predicate';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussRegeln } from '../../../core/abschluss/sek1/Sek1AbschlussRegeln';
import { Sek1AbschlussFaecherGruppen } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppen';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import { HSAbschlussManager } from '../../../core/abschluss/hs/HSAbschlussManager';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';

export class ServiceHSAbschlussEESA extends Service {


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	/**
	 * Prüft, ob der EESA mit den vorhandenen Noten festgestellt werden kann. In der Klasse 10 Typ A sind dafür nach der VV 41.1.1 die
	 * Gesamtnoten der Lernbereiche erforderlich, die Noten der Einzelfächer genügen nicht.
	 *
	 * @param input    die Abschlussfächer
	 * @param logger   der Logger
	 *
	 * @return true, falls der EESA festgestellt werden kann, ansonsten false
	 */
	static istFeststellbar(input: AbschlussFaecher, logger: Logger): boolean {
		return !JavaObject.equalsTranspiler(HSAbschlussManager.TYP_A, (input.typKlasse10)) || Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, HSAbschlussManager.LERNBEREICH_LBAL, "VV 41.1.1", logger);
	}

	/**
	 * Bestimmt die Fächer, die für den EESA gewertet werden.
	 *
	 * @param faecher   die Fächer
	 * @param istTypA   gibt an, ob es sich um eine Klasse 10 Typ A handelt
	 * @param logger    der Logger
	 *
	 * @return die gewerteten Fächer
	 */
	private static getGewerteteFaecher(faecher: List<AbschlussFach>, istTypA: boolean, logger: Logger): List<AbschlussFach> {
		const result: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		for (const fach of faecher) {
			if (Sek1AbschlussManager.weitereFremdsprache.test(fach)) {
				logger.logLn(LogLevel.INFO, " -> " + Sek1AbschlussManager.getKuerzelLog(fach) + ": weitere Fremdsprache, wird nicht gewertet");
				continue;
			}
			const istErsetzt: boolean = istTypA ? (Sek1AbschlussManager.lernbereichNW.test(fach) || HSAbschlussManager.lernbereichAL.test(fach)) : Sek1AbschlussManager.lernbereichsnote.test(fach);
			if (!istErsetzt) {
				result.add(fach);
			}
		}
		return result;
	}

	private static logErsetzteFaecher(faecher: List<AbschlussFach>, lernbereichsnote: string, lernbereich: Predicate<AbschlussFach>, logger: Logger): void {
		const gruppe: Sek1AbschlussFaecherGruppe = new Sek1AbschlussFaecherGruppe(faecher, null, null);
		if (gruppe.getFaecherAnzahl(lernbereich) > 0) {
			logger.logLn(LogLevel.INFO, " -> " + lernbereichsnote + " ersetzt die Noten in " + gruppe.getKuerzelListe(lernbereich) + " (VV 41.1.1)");
		}
	}

	private static istErreicht(faecher: List<AbschlussFach>, istTypA: boolean, logger: Logger): boolean {
		const gewertet: List<AbschlussFach> = ServiceHSAbschlussEESA.getGewerteteFaecher(faecher, istTypA, logger);
		if (istTypA) {
			ServiceHSAbschlussEESA.logErsetzteFaecher(faecher, "LBNW", Sek1AbschlussManager.lernbereichNW, logger);
			ServiceHSAbschlussEESA.logErsetzteFaecher(faecher, "LBAL", HSAbschlussManager.lernbereichAL, logger);
		}
		return Sek1AbschlussRegeln.pruefeAnforderungenHauptschule(new Sek1AbschlussFaecherGruppen(gewertet, istTypA ? HSAbschlussManager.FAECHER_FG1_TYP_A : HSAbschlussManager.FAECHER_DM), logger);
	}

	/**
	 * Führt die Abschlussberechnung anhand der übergebenen Abschlussfächer durch
	 * und gibt das Berechnungsergebnis zurück.
	 *
	 * @param input    die Abschlussfächer mit dem Typ der Klasse 10
	 *
	 * @return das Ergebnis der Abschlussberechnung
	 */
	public berechne(input: AbschlussFaecher): AbschlussErgebnis {
		this.logger.logLn(LogLevel.INFO, "Prüfe EESA (Erweiterter Erster Schulabschluss, Klasse 10 Typ " + input.typKlasse10 + ", § 41 Abs. 1 APO-S I):");
		this.logger.logLn(LogLevel.DEBUG, "==============================");
		if (!HSAbschlussManager.pruefeFaecher(input, this.logger) || !ServiceHSAbschlussEESA.istFeststellbar(input, this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		const istTypA: boolean = JavaObject.equalsTranspiler(HSAbschlussManager.TYP_A, (input.typKlasse10));
		if (ServiceHSAbschlussEESA.istErreicht(input.faecher, istTypA, this.logger)) {
			this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			this.logger.logLn(LogLevel.INFO, " => EESA: APO-S I § 41 (1)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA10, true);
		}
		this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		this.logger.logLn(LogLevel.INFO, " => kein EESA");
		const npFaecher: List<string> = Sek1AbschlussManager.getNachpruefungsfaecher10(input.faecher, Sek1AbschlussManager.mangelhaft, { test: (verbessert: List<AbschlussFach>) => ServiceHSAbschlussEESA.istErreicht(verbessert, istTypA, new Logger()) }, this.logger);
		return Sek1AbschlussManager.getErgebnisNichtErreicht(SchulabschlussAllgemeinbildend.HA10, input.faecher, npFaecher, this.logger);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.hs.ServiceHSAbschlussEESA';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.hs.ServiceHSAbschlussEESA', 'de.svws_nrw.core.Service'].includes(name);
	}

	public static readonly class = new Class<ServiceHSAbschlussEESA>('de.svws_nrw.core.abschluss.hs.ServiceHSAbschlussEESA');

}

export function cast_de_svws_nrw_core_abschluss_hs_ServiceHSAbschlussEESA(obj: unknown): ServiceHSAbschlussEESA {
	return obj as ServiceHSAbschlussEESA;
}
