import { JavaObject } from '../../../java/lang/JavaObject';
import { ServiceSek1Abschlussberechnung } from '../../../core/abschluss/sek1/ServiceSek1Abschlussberechnung';
import { ServiceRSBerechtigungMSAQ } from '../../../core/abschluss/rs/ServiceRSBerechtigungMSAQ';
import { ServiceRSAbschlussEESA } from '../../../core/abschluss/rs/ServiceRSAbschlussEESA';
import { ServiceRSVersetzung } from '../../../core/abschluss/rs/ServiceRSVersetzung';
import { ServiceRSAbschlussESA } from '../../../core/abschluss/rs/ServiceRSAbschlussESA';
import { Logger } from '../../../core/logger/Logger';
import { RSAbschlussManager } from '../../../core/abschluss/rs/RSAbschlussManager';
import { LogLevel } from '../../../core/logger/LogLevel';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { Abschlussberechnung } from '../../../core/data/abschluss/Abschlussberechnung';
import { ServiceRSAbschlussMSA } from '../../../core/abschluss/rs/ServiceRSAbschlussMSA';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussRegeln } from '../../../core/abschluss/sek1/Sek1AbschlussRegeln';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import { Class } from '../../../java/lang/Class';
import { Versetzungsvermerk } from '../../../asd/types/schueler/Versetzungsvermerk';

export class ServiceRSAbschlussberechnung extends ServiceSek1Abschlussberechnung {


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	protected getHinweisBildungsgang(input: AbschlussFaecher): string | null {
		return JavaObject.equalsTranspiler("H", (input.schulgliederung)) ? "Die Abschlussberechnung wird für den Bildungsgang der Hauptschule an der Realschule aktuell nicht unterstützt." : null;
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
		if (msa.erworben) {
			const serviceMSAQ: ServiceRSBerechtigungMSAQ = new ServiceRSBerechtigungMSAQ();
			const msaq: AbschlussErgebnis = serviceMSAQ.berechne(input);
			this.log.append(serviceMSAQ.getLog());
			this.setAbschluss10(input, result, msaq.erworben ? SchulabschlussAllgemeinbildend.MSA_Q : SchulabschlussAllgemeinbildend.MSA);
			result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(Versetzungsvermerk.ABSCHLUSS, input.schuljahr);
			ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, msaq);
			return;
		}
		if (istJahresende && !Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, new Logger())) {
			this.logger.logLn(LogLevel.INFO, "Es wird kein Ergebnis eingetragen, da der MSA nicht erreicht ist und der EESA nicht festgestellt werden kann.");
			result.istBerechnet = false;
			return;
		}
		ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, msa);
		if (eesa.erworben) {
			this.setAbschluss10(input, result, SchulabschlussAllgemeinbildend.HA10);
			result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(Versetzungsvermerk.ABSCHLUSS, input.schuljahr);
			return;
		}
		if (result.daten.npFaecher.isEmpty()) {
			ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, eesa);
		}
		result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(result.daten.npFaecher.isEmpty() ? Versetzungsvermerk.NICHT_VERSETZT : Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG, input.schuljahr);
		this.setAbschluss10(input, result, null);
	}

	/**
	 * Die Versetzungsanforderungen der Realschule (§ 26 APO-S I) entsprechen den Anforderungen für den MSA (§ 42 Abs. 1 APO-S I).
	 */
	protected hatVersetzungsanforderungen10(result: Abschlussberechnung): boolean {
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
