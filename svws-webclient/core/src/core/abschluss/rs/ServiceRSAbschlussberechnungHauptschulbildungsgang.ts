import { JavaObject } from '../../../java/lang/JavaObject';
import { ServiceHSVersetzung } from '../../../core/abschluss/hs/ServiceHSVersetzung';
import { ServiceSek1Abschlussberechnung } from '../../../core/abschluss/sek1/ServiceSek1Abschlussberechnung';
import { ServiceRSAbschlussEESA } from '../../../core/abschluss/rs/ServiceRSAbschlussEESA';
import { Logger } from '../../../core/logger/Logger';
import { LogLevel } from '../../../core/logger/LogLevel';
import { RSAbschlussManager } from '../../../core/abschluss/rs/RSAbschlussManager';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Abschlussberechnung } from '../../../core/data/abschluss/Abschlussberechnung';
import { Sek1AbschlussRegeln } from '../../../core/abschluss/sek1/Sek1AbschlussRegeln';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import { Class } from '../../../java/lang/Class';
import { ServiceHSAbschlussberechnung } from '../../../core/abschluss/hs/ServiceHSAbschlussberechnung';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';

export class ServiceRSAbschlussberechnungHauptschulbildungsgang extends ServiceSek1Abschlussberechnung {


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super(SchulabschlussAllgemeinbildend.HA9);
	}

	protected getHinweisBildungsgang(input: AbschlussFaecher): string | null {
		return (JavaObject.equalsTranspiler("05", (input.jahrgang)) || JavaObject.equalsTranspiler("06", (input.jahrgang))) ? "Der Hauptschulbildungsgang an der Realschule beginnt erst mit der Klasse 7 (§ 16 Abs. 1 APO-S I)." : null;
	}

	protected istVersetzungBerechenbar(input: AbschlussFaecher): boolean {
		return ServiceHSVersetzung.istBerechenbar(input, this.logger);
	}

	protected berechneVersetzung(input: AbschlussFaecher, mahnungen: boolean): AbschlussErgebnis {
		const ergebnis: AbschlussErgebnis = ServiceHSAbschlussberechnung.berechneVersetzungHauptschule(input, mahnungen, this.log);
		if (!JavaObject.equalsTranspiler("09", (input.jahrgang)) || !ergebnis.erworben) {
			return ergebnis;
		}
		const istUebergangRealschule: boolean = JavaObject.equalsTranspiler(SchulabschlussAllgemeinbildend.HA9.name(), (ergebnis.abschluss));
		this.logger.logLn(LogLevel.INFO, istUebergangRealschule ? " => Übergang in die Klasse 10 im Bildungsgang der Realschule: APO-S I § 16 (4)" : " => Übergang in die Klasse 10 im Hauptschulbildungsgang: APO-S I § 16 (4)");
		ergebnis.abschluss = SchulabschlussAllgemeinbildend.HA9.name();
		return ergebnis;
	}

	/**
	 * Im Hauptschulbildungsgang wird der ESA nur mit der Versetzung erworben (§ 16 Abs. 4 und § 40 Abs. 2 APO-S I).
	 */
	protected berechneESA(input: AbschlussFaecher): AbschlussErgebnis {
		return AbschlussManager.getErgebnis(null, false);
	}

	protected berechneAbschluesse10(input: AbschlussFaecher, istJahresende: boolean, result: Abschlussberechnung): void {
		if (!RSAbschlussManager.pruefeFaecher(input, this.logger)) {
			return;
		}
		result.istBerechnet = true;
		const service: ServiceRSAbschlussEESA = new ServiceRSAbschlussEESA();
		const eesa: AbschlussErgebnis = service.berechne(input);
		this.log.append(service.getLog());
		const istFeststellbar: boolean = Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, "Gesellschaftslehre", "VV 41.1.3", new Logger());
		this.setErgebnis10(input, istJahresende, istFeststellbar, eesa, null, null, result);
	}

	protected hatVersetzungsanforderungen10(input: AbschlussFaecher, result: Abschlussberechnung): boolean {
		return ServiceHSVersetzung.hatAnforderungenESA(input.faecher);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussberechnungHauptschulbildungsgang';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung', 'de.svws_nrw.core.Service', 'de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussberechnungHauptschulbildungsgang'].includes(name);
	}

	public static readonly class = new Class<ServiceRSAbschlussberechnungHauptschulbildungsgang>('de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussberechnungHauptschulbildungsgang');

}

export function cast_de_svws_nrw_core_abschluss_rs_ServiceRSAbschlussberechnungHauptschulbildungsgang(obj: unknown): ServiceRSAbschlussberechnungHauptschulbildungsgang {
	return obj as ServiceRSAbschlussberechnungHauptschulbildungsgang;
}
