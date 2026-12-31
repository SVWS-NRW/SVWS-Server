import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { Abschlussdaten } from '../../../core/data/abschluss/Abschlussdaten';

export class Abschlussberechnung extends JavaObject {

	/**
	 * Gibt an, ob eine Berechnung möglich war. Ist dies nicht der Fall, so steht der Grund im Log.
	 */
	public istBerechnet: boolean = false;

	/**
	 * Die Abschlussdaten, welche sich aus der Berechnung ergeben. War keine Berechnung möglich, so sind dies ggf. die bereits gespeicherten Daten.
	 */
	public daten: Abschlussdaten = new Abschlussdaten();

	/**
	 * Der Log der Berechnung
	 */
	public log: List<string> = new ArrayList<string>();


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.abschluss.Abschlussberechnung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.abschluss.Abschlussberechnung'].includes(name);
	}

	public static readonly class = new Class<Abschlussberechnung>('de.svws_nrw.core.data.abschluss.Abschlussberechnung');

	public static transpilerFromJSON(json: string): Abschlussberechnung {
		const obj = JSON.parse(json) as Partial<Abschlussberechnung>;
		const result = new Abschlussberechnung();
		if (obj.istBerechnet === undefined)
			throw new Error('invalid json format, missing attribute istBerechnet');
		result.istBerechnet = obj.istBerechnet;
		if (obj.daten === undefined)
			throw new Error('invalid json format, missing attribute daten');
		result.daten = Abschlussdaten.transpilerFromJSON(JSON.stringify(obj.daten));
		if (obj.log !== undefined) {
			for (const elem of obj.log) {
				result.log.add(elem);
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: Abschlussberechnung): string {
		let result = '{';
		result += '"istBerechnet" : ' + obj.istBerechnet.toString() + ',';
		result += '"daten" : ' + Abschlussdaten.transpilerToJSON(obj.daten) + ',';
		result += '"log" : [ ';
		for (let i = 0; i < obj.log.size(); i++) {
			const elem = obj.log.get(i);
			result += JSON.stringify(elem);
			if (i < obj.log.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<Abschlussberechnung>): string {
		let result = '{';
		if (obj.istBerechnet !== undefined) {
			result += '"istBerechnet" : ' + obj.istBerechnet.toString() + ',';
		}
		if (obj.daten !== undefined) {
			result += '"daten" : ' + Abschlussdaten.transpilerToJSON(obj.daten) + ',';
		}
		if (obj.log !== undefined) {
			result += '"log" : [ ';
			for (let i = 0; i < obj.log.size(); i++) {
				const elem = obj.log.get(i);
				result += JSON.stringify(elem);
				if (i < obj.log.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_abschluss_Abschlussberechnung(obj: unknown): Abschlussberechnung {
	return obj as Abschlussberechnung;
}
