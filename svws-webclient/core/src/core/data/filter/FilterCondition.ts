import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class FilterCondition extends JavaObject {

	/**
	 * Der Schlüssel des Filterattributes
	 */
	public attribute: string = "";

	/**
	 * Der Schlüssel des Vergleichsoperators
	 */
	public comparator: string = "";

	/**
	 * Die Vergleichswerte als Zeichenketten
	 */
	public values: List<string> = new ArrayList<string>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.filter.FilterCondition';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.filter.FilterCondition'].includes(name);
	}

	public static readonly class = new Class<FilterCondition>('de.svws_nrw.core.data.filter.FilterCondition');

	public static transpilerFromJSON(json: string): FilterCondition {
		const obj = JSON.parse(json) as Partial<FilterCondition>;
		const result = new FilterCondition();
		if (obj.attribute === undefined)
			throw new Error('invalid json format, missing attribute attribute');
		result.attribute = obj.attribute;
		if (obj.comparator === undefined)
			throw new Error('invalid json format, missing attribute comparator');
		result.comparator = obj.comparator;
		if (obj.values !== undefined) {
			for (const elem of obj.values) {
				result.values.add(elem);
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: FilterCondition): string {
		let result = '{';
		result += '"attribute" : ' + JSON.stringify(obj.attribute) + ',';
		result += '"comparator" : ' + JSON.stringify(obj.comparator) + ',';
		result += '"values" : [ ';
		for (let i = 0; i < obj.values.size(); i++) {
			const elem = obj.values.get(i);
			result += JSON.stringify(elem);
			if (i < obj.values.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<FilterCondition>): string {
		let result = '{';
		if (obj.attribute !== undefined) {
			result += '"attribute" : ' + JSON.stringify(obj.attribute) + ',';
		}
		if (obj.comparator !== undefined) {
			result += '"comparator" : ' + JSON.stringify(obj.comparator) + ',';
		}
		if (obj.values !== undefined) {
			result += '"values" : [ ';
			for (let i = 0; i < obj.values.size(); i++) {
				const elem = obj.values.get(i);
				result += JSON.stringify(elem);
				if (i < obj.values.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_filter_FilterCondition(obj: unknown): FilterCondition {
	return obj as FilterCondition;
}
