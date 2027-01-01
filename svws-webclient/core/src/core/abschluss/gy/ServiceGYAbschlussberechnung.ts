import { JavaObject } from '../../../java/lang/JavaObject';
import { ServiceSek1Abschlussberechnung } from '../../../core/abschluss/sek1/ServiceSek1Abschlussberechnung';
import { ServiceGYZulassungQ1 } from '../../../core/abschluss/gy/ServiceGYZulassungQ1';
import { ServiceGYVersetzung } from '../../../core/abschluss/gy/ServiceGYVersetzung';
import { GYAbschlussManager } from '../../../core/abschluss/gy/GYAbschlussManager';
import { Logger } from '../../../core/logger/Logger';
import { LogLevel } from '../../../core/logger/LogLevel';
import { ServiceGYAbschlussMSA } from '../../../core/abschluss/gy/ServiceGYAbschlussMSA';
import { ServiceGYAbschlussEESA } from '../../../core/abschluss/gy/ServiceGYAbschlussEESA';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Abschlussberechnung } from '../../../core/data/abschluss/Abschlussberechnung';
import { Sek1AbschlussRegeln } from '../../../core/abschluss/sek1/Sek1AbschlussRegeln';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import { ServiceGYAbschlussESA } from '../../../core/abschluss/gy/ServiceGYAbschlussESA';
import { Class } from '../../../java/lang/Class';
import { Versetzungsvermerk } from '../../../asd/types/schueler/Versetzungsvermerk';

export class ServiceGYAbschlussberechnung extends ServiceSek1Abschlussberechnung {


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super(SchulabschlussAllgemeinbildend.HA9);
	}

	protected getHinweisBildungsgang(input: AbschlussFaecher): string | null {
		return JavaObject.equalsTranspiler("GY8", (input.schulgliederung)) ? "Die Abschlussberechnung wird für das Gymnasium mit achtjährigem Bildungsgang (GY8) nicht unterstützt." : null;
	}

	protected istVersetzungBerechenbar(input: AbschlussFaecher): boolean {
		return ServiceGYVersetzung.istBerechenbar(input, this.logger);
	}

	protected berechneVersetzung(input: AbschlussFaecher, mahnungen: boolean): AbschlussErgebnis {
		const service: ServiceGYVersetzung = new ServiceGYVersetzung();
		const ergebnis: AbschlussErgebnis = service.berechne(input, mahnungen);
		this.log.append(service.getLog());
		return ergebnis;
	}

	protected berechneESA(input: AbschlussFaecher): AbschlussErgebnis {
		const service: ServiceGYAbschlussESA = new ServiceGYAbschlussESA();
		const ergebnis: AbschlussErgebnis = service.berechne(input);
		this.log.append(service.getLog());
		return ergebnis;
	}

	protected berechneAbschluesse10(input: AbschlussFaecher, istJahresende: boolean, result: Abschlussberechnung): void {
		if (!GYAbschlussManager.pruefeFaecher(input, this.logger)) {
			return;
		}
		const versetzung: AbschlussErgebnis = this.berechneVersetzung(input, true);
		const serviceEESA: ServiceGYAbschlussEESA = new ServiceGYAbschlussEESA();
		const eesa: AbschlussErgebnis = serviceEESA.berechne(input);
		this.log.append(serviceEESA.getLog());
		const serviceMSA: ServiceGYAbschlussMSA = new ServiceGYAbschlussMSA();
		const msa: AbschlussErgebnis = serviceMSA.berechne(input);
		this.log.append(serviceMSA.getLog());
		if (istJahresende && !msa.erworben && !Sek1AbschlussRegeln.pruefeLernbereichsnoten(input.faecher, "Gesellschaftslehre", "VV 41.1.3", new Logger())) {
			this.logger.logLn(LogLevel.INFO, "Es wird kein Ergebnis eingetragen, da der MSA nicht erreicht ist und der EESA nicht festgestellt werden kann.");
			return;
		}
		result.istBerechnet = true;
		if (versetzung.erworben) {
			const serviceQ1: ServiceGYZulassungQ1 = new ServiceGYZulassungQ1();
			serviceQ1.berechne(input);
			this.log.append(serviceQ1.getLog());
		}
		this.setErgebnis10MitVersetzung(input, versetzung, eesa, msa, result);
	}

	/**
	 * Fasst die Ergebnisse der einzelnen Prüfungen in der Klasse 10 zusammen. Eine Nachprüfung kann zunächst der Versetzung dienen, ansonsten
	 * dem MSA bzw. dem EESA.
	 *
	 * @param input        die Abschlussinformationen
	 * @param versetzung   das Ergebnis für die Versetzung in die Einführungsphase
	 * @param eesa         das Ergebnis für den EESA
	 * @param msa          das Ergebnis für den MSA
	 * @param result       das Gesamtergebnis
	 */
	private setErgebnis10MitVersetzung(input: AbschlussFaecher, versetzung: AbschlussErgebnis, eesa: AbschlussErgebnis, msa: AbschlussErgebnis, result: Abschlussberechnung): void {
		ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, versetzung);
		if (!versetzung.erworben && !msa.erworben && result.daten.npFaecher.isEmpty()) {
			ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, msa);
			if (!eesa.erworben && result.daten.npFaecher.isEmpty()) {
				ServiceSek1Abschlussberechnung.setNachpruefungsfaecher(result, eesa);
			}
		}
		if (msa.erworben) {
			this.setAbschluss10(input, result, versetzung.erworben ? SchulabschlussAllgemeinbildend.MSA_Q : SchulabschlussAllgemeinbildend.MSA);
		} else {
			this.setAbschluss10(input, result, eesa.erworben ? SchulabschlussAllgemeinbildend.HA10 : null);
		}
		let vermerk: Versetzungsvermerk = Versetzungsvermerk.VERSETZT;
		if (!versetzung.erworben) {
			vermerk = result.daten.npFaecher.isEmpty() ? Versetzungsvermerk.NICHT_VERSETZT : Versetzungsvermerk.NICHT_VERSETZT_NACHPRUEFUNG;
		}
		result.daten.idVersetzungsvermerk = ServiceSek1Abschlussberechnung.getIdVermerk(vermerk, input.schuljahr);
	}

	protected hatVersetzungsanforderungen10(input: AbschlussFaecher, result: Abschlussberechnung): boolean {
		return ServiceGYVersetzung.hatAnforderungen10(input);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussberechnung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.abschluss.sek1.ServiceSek1Abschlussberechnung', 'de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussberechnung', 'de.svws_nrw.core.Service'].includes(name);
	}

	public static readonly class = new Class<ServiceGYAbschlussberechnung>('de.svws_nrw.core.abschluss.gy.ServiceGYAbschlussberechnung');

}

export function cast_de_svws_nrw_core_abschluss_gy_ServiceGYAbschlussberechnung(obj: unknown): ServiceGYAbschlussberechnung {
	return obj as ServiceGYAbschlussberechnung;
}
