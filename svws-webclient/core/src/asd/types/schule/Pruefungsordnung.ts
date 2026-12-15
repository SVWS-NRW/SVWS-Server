import { JavaEnum } from '../../../java/lang/JavaEnum';
import { JavaObject } from '../../../java/lang/JavaObject';
import { HashMap } from '../../../java/util/HashMap';
import { CoreTypeDataManager } from '../../../asd/utils/CoreTypeDataManager';
import { Schulform } from '../../../asd/types/schule/Schulform';
import { ArrayList } from '../../../java/util/ArrayList';
import { NullPointerException } from '../../../java/lang/NullPointerException';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import type { CoreType } from '../../../asd/types/CoreType';
import { de_svws_nrw_asd_types_CoreType_getManager, de_svws_nrw_asd_types_CoreType_daten, de_svws_nrw_asd_types_CoreType_id, de_svws_nrw_asd_types_CoreType_statistikId, de_svws_nrw_asd_types_CoreType_historie } from '../../../asd/types/CoreType';
import { PruefungsordnungKatalogEintrag } from '../../../asd/data/schule/PruefungsordnungKatalogEintrag';
import type { JavaMap } from '../../../java/util/JavaMap';

export class Pruefungsordnung extends JavaEnum<Pruefungsordnung> implements CoreType<PruefungsordnungKatalogEintrag, Pruefungsordnung> {

	/** an array containing all values of this enumeration */
	static readonly all_values_by_ordinal: Array<Pruefungsordnung> = [];

	/** an array containing all values of this enumeration indexed by their name*/
	static readonly all_values_by_name: Map<string, Pruefungsordnung> = new Map<string, Pruefungsordnung>();

	/**
	 * APO-BK: Verordnung über die Ausbildung und Prüfung in den Bildungsgängen des Berufskollegs
	 */
	public static readonly APO_BK: Pruefungsordnung = new Pruefungsordnung("APO_BK", 0);

	/**
	 * APO-GOSt: Verordnung über den Bildungsgang und die Abiturprüfung in der gymnasialen Oberstufe
	 */
	public static readonly APO_GOST: Pruefungsordnung = new Pruefungsordnung("APO_GOST", 1);

	/**
	 * APO-GOSt(C)10: Fassung der APO-GOSt für den Eintritt in die gymnasiale Oberstufe im Schuljahr 2010/11 nach sechs Jahren Sekundarstufe I
	 */
	public static readonly APO_GOST_C10: Pruefungsordnung = new Pruefungsordnung("APO_GOST_C10", 2);

	/**
	 * APO-WbK: Verordnung über die Ausbildung und Prüfung in den Bildungsgängen des Weiterbildungskollegs
	 */
	public static readonly APO_WBK: Pruefungsordnung = new Pruefungsordnung("APO_WBK", 3);

	/**
	 * AO-GS: Verordnung über den Bildungsgang in der Grundschule
	 */
	public static readonly AO_GS: Pruefungsordnung = new Pruefungsordnung("AO_GS", 4);

	/**
	 * AO-S I: Verordnung über die Ausbildung in der Sekundarstufe I
	 */
	public static readonly AO_SI: Pruefungsordnung = new Pruefungsordnung("AO_SI", 5);

	/**
	 * APO-S I: Verordnung über die Ausbildung und die Abschlussprüfungen in der Sekundarstufe I
	 */
	public static readonly APO_SI: Pruefungsordnung = new Pruefungsordnung("APO_SI", 6);

	/**
	 * APO-SI20: APO-S I mit den Änderungen der Vierten Änderungsverordnung für Gesamtschulen, Sekundarschulen und PRIMUS-Schulen
	 */
	public static readonly APO_SI20: Pruefungsordnung = new Pruefungsordnung("APO_SI20", 7);

	/**
	 * AO-LB: Bildungsgang Schule für Lernbehinderte (bis AO-SF 2005)
	 */
	public static readonly AO_LB: Pruefungsordnung = new Pruefungsordnung("AO_LB", 8);

	/**
	 * AO-SF: Verordnung über die sonderpädagogische Förderung, den Hausunterricht und die Klinikschule
	 */
	public static readonly AOSF: Pruefungsordnung = new Pruefungsordnung("AOSF", 9);

	/**
	 * PO-Waldorf-S I: Verordnung über den Erwerb von Abschlüssen der Sekundarstufe I an Waldorfschulen
	 */
	public static readonly PO_WALDORF_SI: Pruefungsordnung = new Pruefungsordnung("PO_WALDORF_SI", 10);

	/**
	 * PO-Waldorf: Verordnung über die Abiturprüfung für Schülerinnen und Schüler an Waldorfschulen
	 */
	public static readonly PO_WALDORF: Pruefungsordnung = new Pruefungsordnung("PO_WALDORF", 11);

	private static readonly _mapBySchuljahrAndSchulform: JavaMap<number, JavaMap<Schulform, List<PruefungsordnungKatalogEintrag>>> = new HashMap<number, JavaMap<Schulform, List<PruefungsordnungKatalogEintrag>>>();

	private static readonly _mapByKuerzelSchild: JavaMap<string, Pruefungsordnung | null> = new HashMap<string, Pruefungsordnung | null>();

	private static readonly _mapEintragByKuerzelSchild: JavaMap<string, PruefungsordnungKatalogEintrag | null> = new HashMap<string, PruefungsordnungKatalogEintrag | null>();

	private constructor(name: string, ordinal: number) {
		super(name, ordinal);
		Pruefungsordnung.all_values_by_ordinal.push(this);
		Pruefungsordnung.all_values_by_name.set(name, this);
	}

	/**
	 * Initialisiert den Core-Type mit dem angegebenen Manager.
	 *
	 * @param manager   der Manager für die Daten des Core-Types
	 */
	public static init(manager: CoreTypeDataManager<PruefungsordnungKatalogEintrag, Pruefungsordnung>): void {
		CoreTypeDataManager.putManager(Pruefungsordnung.class, manager);
		Pruefungsordnung._mapBySchuljahrAndSchulform.clear();
		Pruefungsordnung._mapByKuerzelSchild.clear();
		Pruefungsordnung._mapEintragByKuerzelSchild.clear();
	}

	/**
	 * Gibt den Daten-Manager für den Zugriff auf die Core-Type-Daten zurück, sofern dieser initialisiert wurde.
	 *
	 * @return der Daten-Manager
	 */
	public static data(): CoreTypeDataManager<PruefungsordnungKatalogEintrag, Pruefungsordnung> {
		return CoreTypeDataManager.getManager(Pruefungsordnung.class);
	}

	/**
	 * Gibt alle Historien-Einträge zurück, die in dem angegebenen Schuljahr unter Berücksichtigung
	 * der Auslaufdauer bei der angegebenen Schulform zulässig sind.
	 *
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 *
	 * @return die Liste der zulässigen Historien-Einträge
	 */
	public static getEintraegeWithAuslaufdauer(schuljahr: number, schulform: Schulform): List<PruefungsordnungKatalogEintrag> {
		const mapBySchulform: JavaMap<Schulform, List<PruefungsordnungKatalogEintrag>> | null = Pruefungsordnung._mapBySchuljahrAndSchulform.computeIfAbsent(schuljahr, { apply: (k: number | null) => new HashMap<Schulform, List<PruefungsordnungKatalogEintrag>>() });
		if (mapBySchulform === null) {
			throw new NullPointerException("computeIfAbsent darf nicht null liefern");
		}
		let result: List<PruefungsordnungKatalogEintrag> | null = mapBySchulform.get(schulform);
		if (result === null) {
			result = new ArrayList();
			for (const po of Pruefungsordnung.values()) {
				for (const eintrag of po.historie()) {
					if (Pruefungsordnung.data().isGueltigMitAuslaufdauer(eintrag.id, schuljahr) && (eintrag.schulformen.isEmpty() || eintrag.schulformen.contains(schulform.name()))) {
						result.add(eintrag);
					}
				}
			}
			mapBySchulform.put(schulform, result);
		}
		return new ArrayList<PruefungsordnungKatalogEintrag>(result);
	}

	/**
	 * Ermittelt den Core-Type-Wert zu dem Kürzel einer Prüfungsordnung, wie es in Schild NRW verwendet wird
	 * (z.B. "GE/APO-SI20/5-10", "APO-GOSt(B)10/G8" oder "APO-WBK10-AG"). Dabei werden die durch "/" getrennten
	 * Teile des Kürzels mit den Schlüsseln der Historien-Einträge verglichen, zunächst vollständig und dann ohne
	 * einen ggf. vorhandenen Zusatz nach dem letzten "-".
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild NRW
	 *
	 * @return der Core-Type-Wert oder null, wenn keiner zugeordnet werden kann
	 */
	public static getByKuerzelSchild(kuerzelSchild: string): Pruefungsordnung | null {
		if (Pruefungsordnung._mapByKuerzelSchild.containsKey(kuerzelSchild)) {
			return Pruefungsordnung._mapByKuerzelSchild.get(kuerzelSchild);
		}
		const result: Pruefungsordnung | null = Pruefungsordnung.findByKuerzelSchild(kuerzelSchild);
		Pruefungsordnung._mapByKuerzelSchild.put(kuerzelSchild, result);
		return result;
	}

	/**
	 * Sucht den Core-Type-Wert zu dem Kürzel einer Prüfungsordnung, wie es in Schild NRW verwendet wird,
	 * ohne den Cache zu verwenden (siehe {@link #getByKuerzelSchild(String)}).
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild NRW
	 *
	 * @return der Core-Type-Wert oder null, wenn keiner zugeordnet werden kann
	 */
	private static findByKuerzelSchild(kuerzelSchild: string): Pruefungsordnung | null {
		for (const teil of kuerzelSchild.split("/")) {
			const po: Pruefungsordnung | null = Pruefungsordnung.data().getWertBySchluessel(teil);
			if (po !== null) {
				return po;
			}
			const pos: number = teil.lastIndexOf('-');
			if (pos > 0) {
				const poOhneZusatz: Pruefungsordnung | null = Pruefungsordnung.data().getWertBySchluessel(teil.substring(0, pos));
				if (poOhneZusatz !== null) {
					return poOhneZusatz;
				}
			}
		}
		return null;
	}

	/**
	 * Ermittelt den Historien-Eintrag zu dem Kürzel einer Prüfungsordnung, wie es in Schild NRW verwendet wird. Das Kürzel
	 * bezeichnet eine bestimmte Fassung, daher hängt das Ergebnis nicht vom Schuljahr ab. Die Teile des Kürzels werden wie bei
	 * {@link #getByKuerzelSchild(String)} mit den Schlüsseln der Historien-Einträge verglichen. Gibt es mehrere Einträge mit
	 * demselben Schlüssel, so wird der letzte geliefert.
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild NRW
	 *
	 * @return der Historien-Eintrag oder null, wenn keiner zugeordnet werden kann
	 */
	public static getEintragByKuerzelSchild(kuerzelSchild: string): PruefungsordnungKatalogEintrag | null {
		if (Pruefungsordnung._mapEintragByKuerzelSchild.containsKey(kuerzelSchild)) {
			return Pruefungsordnung._mapEintragByKuerzelSchild.get(kuerzelSchild);
		}
		const result: PruefungsordnungKatalogEintrag | null = Pruefungsordnung.findEintragByKuerzelSchild(kuerzelSchild);
		Pruefungsordnung._mapEintragByKuerzelSchild.put(kuerzelSchild, result);
		return result;
	}

	/**
	 * Sucht den Historien-Eintrag zu dem Kürzel einer Prüfungsordnung, wie es in Schild NRW verwendet wird,
	 * ohne den Cache zu verwenden (siehe {@link #getEintragByKuerzelSchild(String)}).
	 *
	 * @param kuerzelSchild   das Kürzel der Prüfungsordnung in Schild NRW
	 *
	 * @return der Historien-Eintrag oder null, wenn keiner zugeordnet werden kann
	 */
	private static findEintragByKuerzelSchild(kuerzelSchild: string): PruefungsordnungKatalogEintrag | null {
		for (const teil of kuerzelSchild.split("/")) {
			const eintrag: PruefungsordnungKatalogEintrag | null = Pruefungsordnung.findLetztenEintragBySchluessel(teil);
			if (eintrag !== null) {
				return eintrag;
			}
			const pos: number = teil.lastIndexOf('-');
			if (pos > 0) {
				const eintragOhneZusatz: PruefungsordnungKatalogEintrag | null = Pruefungsordnung.findLetztenEintragBySchluessel(teil.substring(0, pos));
				if (eintragOhneZusatz !== null) {
					return eintragOhneZusatz;
				}
			}
		}
		return null;
	}

	/**
	 * Sucht den letzten Historien-Eintrag mit dem angegebenen Schlüssel.
	 *
	 * @param schluessel   der Schlüssel des Historien-Eintrags
	 *
	 * @return der letzte Historien-Eintrag mit dem Schlüssel oder null, wenn es keinen gibt
	 */
	private static findLetztenEintragBySchluessel(schluessel: string): PruefungsordnungKatalogEintrag | null {
		const po: Pruefungsordnung | null = Pruefungsordnung.data().getWertBySchluessel(schluessel);
		if (po === null) {
			return null;
		}
		const historie: List<PruefungsordnungKatalogEintrag> = po.historie();
		for (let i: number = historie.size() - 1; i >= 0; i--) {
			const eintrag: PruefungsordnungKatalogEintrag = historie.get(i);
			if (JavaObject.equalsTranspiler(schluessel, (eintrag.schluessel))) {
				return eintrag;
			}
		}
		return null;
	}

	/**
	 * Returns an array with enumeration values.
	 *
	 * @returns the array with enumeration values
	 */
	public static values(): Array<Pruefungsordnung> {
		return [...this.all_values_by_ordinal];
	}

	/**
	 * Returns the enumeration value with the specified name.
	 *
	 * @param name   the name of the enumeration value
	 *
	 * @returns the enumeration values or null
	 */
	public static valueOf(name: string): Pruefungsordnung | null {
		const tmp = this.all_values_by_name.get(name);
		return tmp ?? null;
	}

	public getManager(): CoreTypeDataManager<PruefungsordnungKatalogEintrag, Pruefungsordnung> {
		return de_svws_nrw_asd_types_CoreType_getManager(this);
	}

	public daten(schuljahr: number): PruefungsordnungKatalogEintrag | null {
		return de_svws_nrw_asd_types_CoreType_daten(this, schuljahr);
	}

	public id(schuljahr: number): number | null {
		return de_svws_nrw_asd_types_CoreType_id(this, schuljahr);
	}

	public statistikId(): string | null {
		return de_svws_nrw_asd_types_CoreType_statistikId(this);
	}

	public historie(): List<PruefungsordnungKatalogEintrag> {
		return de_svws_nrw_asd_types_CoreType_historie(this);
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.types.schule.Pruefungsordnung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.types.CoreType', 'java.lang.Comparable', 'de.svws_nrw.asd.types.schule.Pruefungsordnung', 'java.lang.Enum', 'java.lang.Comparable'].includes(name);
	}

	public static readonly class = new Class<Pruefungsordnung>('de.svws_nrw.asd.types.schule.Pruefungsordnung');

}

export function cast_de_svws_nrw_asd_types_schule_Pruefungsordnung(obj: unknown): Pruefungsordnung {
	return obj as Pruefungsordnung;
}
