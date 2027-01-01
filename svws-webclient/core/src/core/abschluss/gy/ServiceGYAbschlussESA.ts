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

export class ServiceGYAbschlussESA extends Service {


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
		this.logger.logLn(LogLevel.INFO, "Prüfe ESA (Erster Schulabschluss, Klasse 9, § 40 Abs. 4 APO-S I):");
		this.logger.logLn(LogLevel.DEBUG, "==============================");
		if (!GYAbschlussManager.pruefeFaecher(input, this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (Sek1AbschlussRegeln.pruefeAnforderungenESA(input.faecher, this.logger)) {
			this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			this.logger.logLn(LogLevel.INFO, " => ESA: APO-S I § 40 (4)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.HA9A, true);
		}
		this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		this.logger.logLn(LogLevel.INFO, " => kein ESA");
		const npFaecher: List<string> = Sek1AbschlussManager.getNachpruefungsfaecher(input.faecher, Sek1AbschlussManager.mangelhaft, { test: (verbessert: List<AbschlussFach>) => Sek1AbschlussRegeln.pruefeAnforderungenESA(verbessert, new Logger()) });
		return Sek1AbschlussManager.getErgebnisNichtErreicht(SchulabschlussAllgemeinbildend.HA9A, input.faecher, npFaecher, this.logger);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussESA';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.Service', 'de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussESA'].includes(name);
	}

	public static readonly class = new Class<ServiceGYAbschlussESA>('de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussESA');

}

export function cast_de_svws_nrw_core_abschluss_gy_ServiceGYAbschlussESA(obj: unknown): ServiceGYAbschlussESA {
	return obj as ServiceGYAbschlussESA;
}
