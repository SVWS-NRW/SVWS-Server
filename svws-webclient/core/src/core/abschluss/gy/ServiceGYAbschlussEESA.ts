import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { Service } from '../../../core/Service';
import { GYAbschlussManager } from '../../../core/abschluss/gy/GYAbschlussManager';
import { Logger } from '../../../core/logger/Logger';
import { LogLevel } from '../../../core/logger/LogLevel';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussRegeln } from '../../../core/abschluss/sek1/Sek1AbschlussRegeln';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';

export class ServiceGYAbschlussEESA extends Service {


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	/**
	 * Führt die Abschlussberechnung anhand der übergebenen Abschlussfächer durch
	 * und gibt das Berechnungsergebnis zurück.
	 *
	 * @param input    die Abschlussfächer
	 *
	 * @return das Ergebnis der Abschlussberechnung
	 */
	public berechne(input: AbschlussFaecher): AbschlussErgebnis {
		this.logger.logLn(LogLevel.INFO, "Prüfe EESA (Erweiterter Erster Schulabschluss, Klasse 10, § 41 Abs. 1 APO-S I):");
		this.logger.logLn(LogLevel.DEBUG, "==============================");
		if (!GYAbschlussManager.pruefeFaecher(input, this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (!Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, "Gesellschaftslehre", "VV 41.1.3", this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (Sek1AbschlussRegeln.pruefeAnforderungenEESA(input.faecher, this.logger)) {
			this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			this.logger.logLn(LogLevel.INFO, " => EESA: APO-S I § 41 (1)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA10, true);
		}
		this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		this.logger.logLn(LogLevel.INFO, " => kein EESA");
		const npFaecher: List<string> = Sek1AbschlussManager.getNachpruefungsfaecher10(input.faecher, Sek1AbschlussManager.mangelhaft, { test: (verbessert: List<AbschlussFach>) => Sek1AbschlussRegeln.pruefeAnforderungenEESA(verbessert, new Logger()) }, this.logger);
		return Sek1AbschlussManager.getErgebnisNichtErreicht(SchulabschlussAllgemeinbildend.HA10, input.faecher, npFaecher, this.logger);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussEESA';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussEESA', 'de.svws_nrw.core.Service'].includes(name);
	}

	public static readonly class = new Class<ServiceGYAbschlussEESA>('de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussEESA');

}

export function cast_de_svws_nrw_core_abschluss_gy_ServiceGYAbschlussEESA(obj: unknown): ServiceGYAbschlussEESA {
	return obj as ServiceGYAbschlussEESA;
}
