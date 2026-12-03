import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class FilterQueryResponse extends JavaObject {

	/**
	 * Die IDs der Datensätze, welche die Filterbedingungen erfüllen
	 */
	public ids: List<number> = new ArrayList<number>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.filter.FilterQueryResponse';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.filter.FilterQueryResponse'].includes(name);
	}

	public static readonly class = new Class<FilterQueryResponse>('de.svws_nrw.core.data.filter.FilterQueryResponse');

	public static transpilerFromJSON(json: string): FilterQueryResponse {
		const obj = JSON.parse(json) as Partial<FilterQueryResponse>;
		const result = new FilterQueryResponse();
		if (obj.ids !== undefined) {
			for (const elem of obj.ids) {
				result.ids.add(elem);
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: FilterQueryResponse): string {
		let result = '{';
		result += '"ids" : [ ';
		for (let i = 0; i < obj.ids.size(); i++) {
			const elem = obj.ids.get(i);
			result += elem.toString();
			if (i < obj.ids.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<FilterQueryResponse>): string {
		let result = '{';
		if (obj.ids !== undefined) {
			result += '"ids" : [ ';
			for (let i = 0; i < obj.ids.size(); i++) {
				const elem = obj.ids.get(i);
				result += elem.toString();
				if (i < obj.ids.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_filter_FilterQueryResponse(obj: unknown): FilterQueryResponse {
	return obj as FilterQueryResponse;
}
