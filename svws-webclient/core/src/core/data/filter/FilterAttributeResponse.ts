import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class FilterAttributeResponse extends JavaObject {

	/**
	 * Der Schlüssel des Attributes
	 */
	public key: string | null = null;

	/**
	 * Der Anzeigename des Attributes
	 */
	public label: string | null = null;

	/**
	 * Der Schlüssel der Kategorie
	 */
	public keyCategory: string | null = null;

	/**
	 * Der Anzeigename des Abschnitts innerhalb der Kategorie oder null, wenn das Attribut zu keinem Abschnitt gehört
	 */
	public section: string | null = null;

	/**
	 * Der Typ des Attributes
	 */
	public type: string | null = null;

	/**
	 * Der Name des Enums, CoreTypes oder Katalogs, aus dem die Werte stammen
	 */
	public source: string | null = null;

	/**
	 * Die Schlüssel der Vergleichsoperatoren, die für das Attribut erlaubt sind
	 */
	public comparators: List<string> = new ArrayList<string>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.filter.FilterAttributeResponse';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.filter.FilterAttributeResponse'].includes(name);
	}

	public static readonly class = new Class<FilterAttributeResponse>('de.svws_nrw.core.data.filter.FilterAttributeResponse');

	public static transpilerFromJSON(json: string): FilterAttributeResponse {
		const obj = JSON.parse(json) as Partial<FilterAttributeResponse>;
		const result = new FilterAttributeResponse();
		result.key = (obj.key === undefined) ? null : obj.key === null ? null : obj.key;
		result.label = (obj.label === undefined) ? null : obj.label === null ? null : obj.label;
		result.keyCategory = (obj.keyCategory === undefined) ? null : obj.keyCategory === null ? null : obj.keyCategory;
		result.section = (obj.section === undefined) ? null : obj.section === null ? null : obj.section;
		result.type = (obj.type === undefined) ? null : obj.type === null ? null : obj.type;
		result.source = (obj.source === undefined) ? null : obj.source === null ? null : obj.source;
		if (obj.comparators !== undefined) {
			for (const elem of obj.comparators) {
				result.comparators.add(elem);
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: FilterAttributeResponse): string {
		let result = '{';
		result += '"key" : ' + ((obj.key === null) ? 'null' : JSON.stringify(obj.key)) + ',';
		result += '"label" : ' + ((obj.label === null) ? 'null' : JSON.stringify(obj.label)) + ',';
		result += '"keyCategory" : ' + ((obj.keyCategory === null) ? 'null' : JSON.stringify(obj.keyCategory)) + ',';
		result += '"section" : ' + ((obj.section === null) ? 'null' : JSON.stringify(obj.section)) + ',';
		result += '"type" : ' + ((obj.type === null) ? 'null' : JSON.stringify(obj.type)) + ',';
		result += '"source" : ' + ((obj.source === null) ? 'null' : JSON.stringify(obj.source)) + ',';
		result += '"comparators" : [ ';
		for (let i = 0; i < obj.comparators.size(); i++) {
			const elem = obj.comparators.get(i);
			result += JSON.stringify(elem);
			if (i < obj.comparators.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<FilterAttributeResponse>): string {
		let result = '{';
		if (obj.key !== undefined) {
			result += '"key" : ' + ((obj.key === null) ? 'null' : JSON.stringify(obj.key)) + ',';
		}
		if (obj.label !== undefined) {
			result += '"label" : ' + ((obj.label === null) ? 'null' : JSON.stringify(obj.label)) + ',';
		}
		if (obj.keyCategory !== undefined) {
			result += '"keyCategory" : ' + ((obj.keyCategory === null) ? 'null' : JSON.stringify(obj.keyCategory)) + ',';
		}
		if (obj.section !== undefined) {
			result += '"section" : ' + ((obj.section === null) ? 'null' : JSON.stringify(obj.section)) + ',';
		}
		if (obj.type !== undefined) {
			result += '"type" : ' + ((obj.type === null) ? 'null' : JSON.stringify(obj.type)) + ',';
		}
		if (obj.source !== undefined) {
			result += '"source" : ' + ((obj.source === null) ? 'null' : JSON.stringify(obj.source)) + ',';
		}
		if (obj.comparators !== undefined) {
			result += '"comparators" : [ ';
			for (let i = 0; i < obj.comparators.size(); i++) {
				const elem = obj.comparators.get(i);
				result += JSON.stringify(elem);
				if (i < obj.comparators.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_filter_FilterAttributeResponse(obj: unknown): FilterAttributeResponse {
	return obj as FilterAttributeResponse;
}
