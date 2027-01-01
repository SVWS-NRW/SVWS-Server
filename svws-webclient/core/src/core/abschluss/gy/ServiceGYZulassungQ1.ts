import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { Sek1AbschlussManager } from '../../../core/abschluss/sek1/Sek1AbschlussManager';
import { ArrayList } from '../../../java/util/ArrayList';
import { Service } from '../../../core/Service';
import { GYAbschlussManager } from '../../../core/abschluss/gy/GYAbschlussManager';
import { LogLevel } from '../../../core/logger/LogLevel';
import type { Predicate } from '../../../java/util/function/Predicate';
import { AbschlussErgebnis } from '../../../core/data/abschluss/AbschlussErgebnis';
import { SchulabschlussAllgemeinbildend } from '../../../asd/types/schule/SchulabschlussAllgemeinbildend';
import { Sek1AbschlussFaecherGruppen } from '../../../core/abschluss/sek1/Sek1AbschlussFaecherGruppen';
import { AbschlussFaecher } from '../../../core/data/abschluss/AbschlussFaecher';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { AbschlussManager } from '../../../core/abschluss/AbschlussManager';

export class ServiceGYZulassungQ1 extends Service {

	/**
	 * Fächer mit einer mindestens guten Note
	 */
	private static readonly gut: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => f.note < 3 };

	/**
	 * Fächer, deren Note schlechter als gut ist
	 */
	private static readonly nichtGut: Predicate<AbschlussFach> = { test: (f: AbschlussFach) => f.note > 2 };


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	private getErgebnis(istErfuellt: boolean): AbschlussErgebnis {
		this.logger.logLn(LogLevel.DEBUG, Sek1AbschlussManager.LOG_SEPERATOR);
		this.logger.logLn(LogLevel.INFO, istErfuellt ? " => Die Voraussetzungen sind erfüllt. Über die Zulassung beschließt die Versetzungskonferenz: APO-S I § 43 (3)" : " => Die Voraussetzungen sind nicht erfüllt.");
		return AbschlussManager.getErgebnis(istErfuellt ? SchulabschlussAllgemeinbildend.MSA_Q1 : null, istErfuellt);
	}

	/**
	 * Führt die Prüfung der Voraussetzungen anhand der übergebenen Abschlussfächer durch.
	 *
	 * @param input   die Abschlussfächer
	 *
	 * @return das Ergebnis, erworben gibt dabei an, ob die Voraussetzungen erfüllt sind
	 */
	public berechne(input: AbschlussFaecher): AbschlussErgebnis {
		this.logger.logLn(LogLevel.INFO, "Prüfe Voraussetzungen für die Zulassung zur Qualifikationsphase (Klasse 10, § 43 Abs. 3 APO-S I):");
		this.logger.logLn(LogLevel.DEBUG, "==============================");
		if (!GYAbschlussManager.pruefeFaecher(input, this.logger)) {
			return AbschlussManager.getErgebnis(null, false);
		}
		const gruppen: Sek1AbschlussFaecherGruppen = new Sek1AbschlussFaecherGruppen(input.faecher, GYAbschlussManager.getFaecherFG1(input.faecher));
		if (gruppen.fg1.getFaecherAnzahl(ServiceGYZulassungQ1.nichtGut) > 0) {
			this.logger.logLn(LogLevel.INFO, " -> D, M und die erste und zweite Fremdsprache müssen mindestens gut sein, dies fehlt in " + gruppen.fg1.getKuerzelListe(ServiceGYZulassungQ1.nichtGut));
			return this.getErgebnis(false);
		}
		const fachGL: AbschlussFach | null = gruppen.fg2.getFach({ test: (f: AbschlussFach) => Sek1AbschlussManager.lernbereichAL.test(f) && ServiceGYZulassungQ1.gut.test(f) });
		const fachNW: AbschlussFach | null = gruppen.fg2.getFach({ test: (f: AbschlussFach) => Sek1AbschlussManager.lernbereichNW.test(f) && ServiceGYZulassungQ1.gut.test(f) });
		if ((fachGL === null) || (fachNW === null)) {
			this.logger.logLn(LogLevel.INFO, " -> kein mindestens gutes Fach im Lernbereich " + ((fachGL === null) ? "Gesellschaftslehre" : "Naturwissenschaften"));
			return this.getErgebnis(false);
		}
		const uebrige: List<AbschlussFach> = new ArrayList<AbschlussFach>();
		let anzahlGut: number = 0;
		for (const fach of gruppen.fg2.getFaecher({ test: (f: AbschlussFach) => !Sek1AbschlussManager.lernbereichsnote.test(f) && !JavaObject.equalsTranspiler(f.kuerzel, (fachGL.kuerzel)) && !JavaObject.equalsTranspiler(f.kuerzel, (fachNW.kuerzel)) })) {
			uebrige.add(fach);
			if (ServiceGYZulassungQ1.gut.test(fach)) {
				anzahlGut++;
			}
		}
		this.logger.logLn(LogLevel.INFO, " -> " + anzahlGut + " von " + uebrige.size() + " übrigen Fächern sind mindestens gut");
		return this.getErgebnis(uebrige.isEmpty() || ((2 * anzahlGut) > uebrige.size()));
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.abschluss.gy.ServiceGYZulassungQ1';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.Service', 'de.svws_nrw.core.abschluss.gy.ServiceGYZulassungQ1'].includes(name);
	}

	public static readonly class = new Class<ServiceGYZulassungQ1>('de.svws_nrw.core.abschluss.gy.ServiceGYZulassungQ1');

}

export function cast_de_svws_nrw_core_abschluss_gy_ServiceGYZulassungQ1(obj: unknown): ServiceGYZulassungQ1 {
	return obj as ServiceGYZulassungQ1;
}
