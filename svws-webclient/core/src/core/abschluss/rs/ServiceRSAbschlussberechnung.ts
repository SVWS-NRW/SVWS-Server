import { ServiceSek1Abschlussberechnung } from '../../../core/abschluss/sek1/ServiceSek1Abschlussberechnung';
import { ServiceRSBerechtigungMSAQ } from '../../../core/abschluss/rs/ServiceRSBerechtigungMSAQ';
import { ServiceRSAbschlussEESA } from '../../../core/abschluss/rs/ServiceRSAbschlussEESA';
import { ServiceRSVersetzung } from '../../../core/abschluss/rs/ServiceRSVersetzung';
import { ServiceRSAbschlussESA } from '../../../core/abschluss/rs/ServiceRSAbschlussESA';
import { Logger } from '../../../core/logger/Logger';
import { RSAbschlussManager } from '../../../core/abschluss/rs/RSAbschlussManager';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Abschlussberechnung } from '../../../core/data/abschluss/Abschlussberechnung';
import { ServiceRSAbschlussMSA } from '../../../core/abschluss/rs/ServiceRSAbschlussMSA';
import { Sek1AbschlussRegeln } from '../../../core/abschluss/sek1/Sek1AbschlussRegeln';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import { ServiceRSAbschlussberechnungHauptschulbildungsgang } from '../../../core/abschluss/rs/ServiceRSAbschlussberechnungHauptschulbildungsgang';
import { Class } from '../../../java/lang/Class';

export class ServiceRSAbschlussberechnung extends ServiceSek1Abschlussberechnung {


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super(SchulabschlussAllgemeinbildend.HA9);
	}

	/**
	 * Für den Hauptschulbildungsgang gelten eigene Regeln, siehe {@link ServiceRSAbschlussberechnungHauptschulbildungsgang}.
	 */
	public berechne(input: AbschlussFaecher, mahnungen: boolean, anzahlAbschnitte: number): Abschlussberechnung {
		return RSAbschlussManager.istHauptschulbildungsgang(input.schulgliederung) ? new ServiceRSAbschlussberechnungHauptschulbildungsgang().berechne(input, mahnungen, anzahlAbschnitte) : super.berechne(input, mahnungen, anzahlAbschnitte);
	}

	protected getHinweisBildungsgang(input: AbschlussFaecher): string | null {
		return null;
	}

	protected istVersetzungBerechenbar(input: AbschlussFaecher): boolean {
		return ServiceRSVersetzung.istBerechenbar(input, this.logger);
	}

	protected berechneVersetzung(input: AbschlussFaecher, mahnungen: boolean): AbschlussErgebnis {
		const service: ServiceRSVersetzung = new ServiceRSVersetzung();
		const ergebnis: AbschlussErgebnis = service.berechne(input, mahnungen);
		this.log.append(service.getLog());
		return ergebnis;
	}

	protected berechneESA(input: AbschlussFaecher): AbschlussErgebnis {
		const service: ServiceRSAbschlussESA = new ServiceRSAbschlussESA();
		const ergebnis: AbschlussErgebnis = service.berechne(input);
		this.log.append(service.getLog());
		return ergebnis;
	}

	protected berechneAbschluesse10(input: AbschlussFaecher, istJahresende: boolean, result: Abschlussberechnung): void {
		if (!RSAbschlussManager.pruefeFaecher(input, this.logger)) {
			return;
		}
		result.istBerechnet = true;
		const serviceEESA: ServiceRSAbschlussEESA = new ServiceRSAbschlussEESA();
		const eesa: AbschlussErgebnis = serviceEESA.berechne(input);
		this.log.append(serviceEESA.getLog());
		const serviceMSA: ServiceRSAbschlussMSA = new ServiceRSAbschlussMSA();
		const msa: AbschlussErgebnis = serviceMSA.berechne(input);
		this.log.append(serviceMSA.getLog());
		let msaq: AbschlussErgebnis | null = null;
		if (msa.erworben) {
			const serviceMSAQ: ServiceRSBerechtigungMSAQ = new ServiceRSBerechtigungMSAQ();
			msaq = serviceMSAQ.berechne(input);
			this.log.append(serviceMSAQ.getLog());
		}
		const istEESAFeststellbar: boolean = Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, "Gesellschaftslehre", "VV 41.1.3", new Logger());
		this.setErgebnis10(input, istJahresende, istEESAFeststellbar, eesa, msa, msaq, result);
	}

	/**
	 * Die Versetzungsanforderungen der Realschule (§ 26 APO-S I) entsprechen den Anforderungen für den MSA (§ 42 Abs. 1 APO-S I).
	 */
	protected hatVersetzungsanforderungen10(input: AbschlussFaecher, result: Abschlussberechnung): boolean {
		const abschluss: SchulabschlussAllgemeinbildend | null = SchulabschlussAllgemeinbildend.data().getWertByIDOrNull(result.daten.idAbschluss);
		return (abschluss as unknown === SchulabschlussAllgemeinbildend.MSA as unknown) || (abschluss as unknown === SchulabschlussAllgemeinbildend.MSA_Q as unknown);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussberechnung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussberechnung', 'de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung', 'de.svws_nrw.core.Service'].includes(name);
	}

	public static readonly class = new Class<ServiceRSAbschlussberechnung>('de.svws_nrw.core.abschluss.rs.ServiceRSAbschlussberechnung');

}

export function cast_de_svws_nrw_core_abschluss_rs_ServiceRSAbschlussberechnung(obj: unknown): ServiceRSAbschlussberechnung {
	return obj as ServiceRSAbschlussberechnung;
}
