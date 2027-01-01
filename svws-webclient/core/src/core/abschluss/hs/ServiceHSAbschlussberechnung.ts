import { JavaObject } from '../../../java/lang/JavaObject';
import { ServiceHSVersetzung } from '../../../core/abschluss/hs/ServiceHSVersetzung';
import { ServiceHSAbschlussMSA } from '../../../core/abschluss/hs/ServiceHSAbschlussMSA';
import { ServiceSek1Abschlussberechnung } from '../../../core/abschluss/sek1/ServiceSek1Abschlussberechnung';
import { ServiceHSVersetzung10B } from '../../../core/abschluss/hs/ServiceHSVersetzung10B';
import { Logger } from '../../../core/logger/Logger';
import { LogLevel } from '../../../core/logger/LogLevel';
import { ServiceHSAbschlussEESA } from '../../../core/abschluss/hs/ServiceHSAbschlussEESA';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Abschlussberechnung } from '../../../core/data/abschluss/Abschlussberechnung';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import { HSAbschlussManager } from '../../../core/abschluss/hs/HSAbschlussManager';
import { LogConsumerList } from '../../../core/logger/LogConsumerList';
import { Class } from '../../../java/lang/Class';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';
import { ServiceHSBerechtigungMSAQ } from '../../../core/abschluss/hs/ServiceHSBerechtigungMSAQ';

export class ServiceHSAbschlussberechnung extends ServiceSek1Abschlussberechnung {


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super(SchulabschlussAllgemeinbildend.HA9A);
	}

	protected getHinweisBildungsgang(input: AbschlussFaecher): string | null {
		return null;
	}

	protected istVersetzungBerechenbar(input: AbschlussFaecher): boolean {
		return ServiceHSVersetzung.istBerechenbar(input, this.logger);
	}

	protected berechneVersetzung(input: AbschlussFaecher, mahnungen: boolean): AbschlussErgebnis {
		return ServiceHSAbschlussberechnung.berechneVersetzungHauptschule(input, mahnungen, this.log);
	}

	/**
	 * Berechnet die Versetzung nach den Regeln der Hauptschule. Am Ende der Klasse 9 wird neben der Versetzung in die Klasse 10 Typ A auch die
	 * Berechtigung zum Besuch der Klasse 10 Typ B geprüft. Wird diese nur mit einer Nachprüfung erreicht, so enthält das Ergebnis die dafür
	 * möglichen Nachprüfungsfächer.
	 *
	 * @param input       die Abschlussfächer
	 * @param mahnungen   gibt an, ob nicht gemahnte Leistungen unberücksichtigt bleiben können
	 * @param log         das Log, an welches die Logs der einzelnen Prüfungen angehängt werden
	 *
	 * @return das Ergebnis
	 */
	public static berechneVersetzungHauptschule(input: AbschlussFaecher, mahnungen: boolean, log: LogConsumerList): AbschlussErgebnis {
		const service: ServiceHSVersetzung = new ServiceHSVersetzung();
		const ergebnis: AbschlussErgebnis = service.berechne(input, mahnungen);
		log.append(service.getLog());
		if (!JavaObject.equalsTranspiler("09", (input.jahrgang))) {
			return ergebnis;
		}
		const service10B: ServiceHSVersetzung10B = new ServiceHSVersetzung10B();
		const ergebnis10B: AbschlussErgebnis = service10B.berechne(input);
		log.append(service10B.getLog());
		if (ergebnis10B.erworben) {
			return ergebnis10B;
		}
		if (ergebnis.erworben) {
			ergebnis.npFaecher = ergebnis10B.npFaecher;
		}
		return ergebnis;
	}

	/**
	 * An der Hauptschule wird der ESA nur mit der Versetzung erworben (§ 40 Abs. 2 APO-S I).
	 */
	protected berechneESA(input: AbschlussFaecher): AbschlussErgebnis {
		return AbschlussManager.getErgebnis(null, false);
	}

	protected berechneAbschluesse10(input: AbschlussFaecher, istJahresende: boolean, result: Abschlussberechnung): void {
		const istTypB: boolean = JavaObject.equalsTranspiler(HSAbschlussManager.TYP_B, (input.typKlasse10));
		if (!istTypB && !JavaObject.equalsTranspiler(HSAbschlussManager.TYP_A, (input.typKlasse10))) {
			this.logger.logLn(LogLevel.INFO, " => Fehler: Es ist nicht angegeben, ob es sich um eine Klasse 10 Typ A oder Typ B handelt. Dies wird anhand der Prüfungsordnung in dem Lernabschnitt bestimmt.");
			return;
		}
		if (!HSAbschlussManager.pruefeFaecher(input, this.logger)) {
			return;
		}
		result.istBerechnet = true;
		const serviceEESA: ServiceHSAbschlussEESA = new ServiceHSAbschlussEESA();
		const eesa: AbschlussErgebnis = serviceEESA.berechne(input);
		this.log.append(serviceEESA.getLog());
		let msa: AbschlussErgebnis | null = null;
		let msaq: AbschlussErgebnis | null = null;
		if (istTypB) {
			const serviceMSA: ServiceHSAbschlussMSA = new ServiceHSAbschlussMSA();
			msa = serviceMSA.berechne(input);
			this.log.append(serviceMSA.getLog());
			if (msa.erworben) {
				const serviceMSAQ: ServiceHSBerechtigungMSAQ = new ServiceHSBerechtigungMSAQ();
				msaq = serviceMSAQ.berechne(input);
				this.log.append(serviceMSAQ.getLog());
			}
		}
		this.setErgebnis10(input, istJahresende, ServiceHSAbschlussEESA.istFeststellbar(input, new Logger()), eesa, msa, msaq, result);
	}

	protected hatVersetzungsanforderungen10(input: AbschlussFaecher, result: Abschlussberechnung): boolean {
		return ServiceHSVersetzung.hatAnforderungenESA(input.faecher);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.hs.ServiceHSAbschlussberechnung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung', 'de.svws_nrw.core.Service', 'de.svws_nrw.core.abschluss.hs.ServiceHSAbschlussberechnung'].includes(name);
	}

	public static readonly class = new Class<ServiceHSAbschlussberechnung>('de.svws_nrw.core.abschluss.hs.ServiceHSAbschlussberechnung');

}

export function cast_de_svws_nrw_core_abschluss_hs_ServiceHSAbschlussberechnung(obj: unknown): ServiceHSAbschlussberechnung {
	return obj as ServiceHSAbschlussberechnung;
}
