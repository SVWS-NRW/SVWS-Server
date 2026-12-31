import { JavaObject } from '../../../java/lang/JavaObject';
import { ServiceGEAbschlussHA10 } from '../../../core/abschluss/ge/ServiceGEAbschlussHA10';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { ServiceGEAbschlussHA9 } from '../../../core/abschluss/ge/ServiceGEAbschlussHA9';
import { Service } from '../../../core/Service';
import { LogLevel } from '../../../core/logger/LogLevel';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import { ServiceGEBerechtigungMSAQ } from '../../../core/abschluss/ge/ServiceGEBerechtigungMSAQ';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';
import { ServiceGEAbschlussMSA } from '../../../core/abschluss/ge/ServiceGEAbschlussMSA';

export class ServiceGEPrognose extends Service {


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	/**
	 * Prüft, ob Lernbereichsnoten bei den Abschlussfächern zur Verfügung stehen oder nicht.
	 *
	 * @param faecher   die Abschlussfächer
	 *
	 * @return true, falls die Lernbereichsnoten vorhanden sind, ansonsten false
	 */
	private static hatLernbereichsnoten(faecher: AbschlussFaecher): boolean {
		let hatLBNW: boolean = false;
		let hatLBAL: boolean = false;
		if (faecher.faecher === null) {
			return false;
		}
		const tmp: List<AbschlussFach> = faecher.faecher;
		for (const fach of tmp) {
			if (fach === null) {
				continue;
			}
			hatLBNW = hatLBNW || JavaObject.equalsTranspiler("LBNW", (fach.kuerzel));
			hatLBAL = hatLBAL || JavaObject.equalsTranspiler("LBAL", (fach.kuerzel));
		}
		return hatLBNW && hatLBAL;
	}

	/**
	 * Führt die Prognoseberechnung anhand der übergebenen Abschlussfächer durch
	 * und gibt das Berechnungsergebnis zurück.
	 *
	 * @param input    die Abschlussfächer
	 *
	 * @return das Ergebnis der Prognoseberechnung
	 */
	public berechne(input: AbschlussFaecher): AbschlussErgebnis {
		if (!AbschlussManager.pruefeHat4LeistungsdifferenzierteFaecher(input)) {
			this.logger.logLn(LogLevel.DEBUG, "Fehler: Es wurden nicht genügend leistungsdiffernzierte Fächer gefunden.");
			const prognose: AbschlussErgebnis = AbschlussManager.getErgebnis(null, false);
			prognose.log = this.log.getStrings();
			return prognose;
		}
		if (!AbschlussManager.pruefeKuerzelDuplikate(input)) {
			this.logger.logLn(LogLevel.DEBUG, "Fehler: Es wurden Fächer mit dem gleichen Kürzel zur Abschlussprüfung übergeben. Dies ist nicht zulässig.");
			const prognose: AbschlussErgebnis = AbschlussManager.getErgebnis(null, false);
			prognose.log = this.log.getStrings();
			return prognose;
		}
		let abschluss: SchulabschlussAllgemeinbildend = SchulabschlussAllgemeinbildend.OA;
		let npFaecher: List<string> | null = null;
		if (!JavaObject.equalsTranspiler("10", (input.jahrgang))) {
			const ha9: ServiceGEAbschlussHA9 = new ServiceGEAbschlussHA9();
			const ha9output: AbschlussErgebnis = ha9.berechne(input);
			npFaecher = ha9output.npFaecher;
			if (ha9output.erworben) {
				abschluss = SchulabschlussAllgemeinbildend.HA9;
			}
			this.log.append(ha9.getLog());
			this.logger.logLn(LogLevel.INFO, "");
		} else
			if (JavaObject.equalsTranspiler("10", (input.jahrgang))) {
				abschluss = SchulabschlussAllgemeinbildend.HA9;
			}
		const ha10: ServiceGEAbschlussHA10 = new ServiceGEAbschlussHA10();
		const ha10output: AbschlussErgebnis = ha10.berechne(input);
		if (ha10output.erworben) {
			abschluss = SchulabschlussAllgemeinbildend.HA10;
		} else
			if (JavaObject.equalsTranspiler("10", (input.jahrgang)) || (JavaObject.equalsTranspiler(SchulabschlussAllgemeinbildend.HA9, (abschluss)))) {
				npFaecher = ha10output.npFaecher;
			}
		this.log.append(ha10.getLog());
		if ((!JavaObject.equalsTranspiler(SchulabschlussAllgemeinbildend.OA, (abschluss))) || (!ServiceGEPrognose.hatLernbereichsnoten(input))) {
			const msa: ServiceGEAbschlussMSA = new ServiceGEAbschlussMSA();
			const msaOutput: AbschlussErgebnis = msa.berechne(input);
			this.logger.logLn(LogLevel.INFO, "");
			this.log.append(msa.getLog());
			if (msaOutput.erworben) {
				abschluss = SchulabschlussAllgemeinbildend.MSA;
				const msaq: ServiceGEBerechtigungMSAQ = new ServiceGEBerechtigungMSAQ();
				const msaqOutput: AbschlussErgebnis = msaq.berechne(input);
				if (msaqOutput.erworben) {
					abschluss = SchulabschlussAllgemeinbildend.MSA_Q;
				} else {
					npFaecher = msaqOutput.npFaecher;
				}
				this.logger.logLn(LogLevel.INFO, "");
				this.log.append(msaq.getLog());
			} else {
				npFaecher = msaOutput.npFaecher;
			}
		}
		const prognose: AbschlussErgebnis = AbschlussManager.getErgebnisNachpruefung(abschluss, npFaecher);
		prognose.erworben = (!JavaObject.equalsTranspiler(SchulabschlussAllgemeinbildend.OA, (abschluss)));
		prognose.log = this.log.getStrings();
		return prognose;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.ge.ServiceGEPrognose';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.Service', 'de.svws_nrw.core.abschluss.ge.ServiceGEPrognose'].includes(name);
	}

	public static readonly class = new Class<ServiceGEPrognose>('de.svws_nrw.core.abschluss.ge.ServiceGEPrognose');

}

export function cast_de_svws_nrw_core_abschluss_ge_ServiceGEPrognose(obj: unknown): ServiceGEPrognose {
	return obj as ServiceGEPrognose;
}
