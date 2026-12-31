import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { Service } from '../../../core/Service';
import { Logger } from '../../../core/logger/Logger';
import { RSAbschlussManager } from '../../../core/abschluss/rs/RSAbschlussManager';
import { LogLevel } from '../../../core/logger/LogLevel';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussFaecherGruppen } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppen';
import { Sek1AbschlussRegeln } from '../../../core/abschluss/sek1/Sek1AbschlussRegeln';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';

export class ServiceRSAbschlussMSA extends Service {


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	private static istErreicht(faecher: List<AbschlussFach>, logger: Logger): boolean {
		const gruppen: Sek1AbschlussFaecherGruppen = new Sek1AbschlussFaecherGruppen(faecher, RSAbschlussManager.FAECHER_FG1);
		gruppen.fg2.entferneFaecher(Sek1AbschlussManager.lernbereichsnote);
		return Sek1AbschlussRegeln.pruefeAnforderungenRealschule(gruppen, logger);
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
		this.logger.logLn(LogLevel.INFO, "Prüfe MSA (Mittlerer Schulabschluss, Klasse 10, § 42 Abs. 1 APO-S I):");
		this.logger.logLn(LogLevel.DEBUG, "==============================");
		if (!RSAbschlussManager.pruefeFaecher(input, this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		if (ServiceRSAbschlussMSA.istErreicht(input.faecher, this.logger)) {
			this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
			this.logger.logLn(LogLevel.INFO, " => MSA: APO-S I § 42 (1)");
			return AbschlussManager.getErgebnis(SchulabschlussAllgemeinbildend.MSA, true);
		}
		this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		this.logger.logLn(LogLevel.INFO, " => kein MSA");
		const npFaecher: List<string> = Sek1AbschlussManager.getNachpruefungsfaecher10(input.faecher, Sek1AbschlussManager.mangelhaft, { test: (verbessert: List<AbschlussFach>) => ServiceRSAbschlussMSA.istErreicht(verbessert, new Logger()) }, this.logger);
		return Sek1AbschlussManager.getErgebnisNichtErreicht(SchulabschlussAllgemeinbildend.MSA, input.faecher, npFaecher, this.logger);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussMSA';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.Service', 'de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussMSA'].includes(name);
	}

	public static readonly class = new Class<ServiceRSAbschlussMSA>('de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussMSA');

}

export function cast_de_svws_nrw_core_abschluss_rs_ServiceRSAbschlussMSA(obj: unknown): ServiceRSAbschlussMSA {
	return obj as ServiceRSAbschlussMSA;
}
