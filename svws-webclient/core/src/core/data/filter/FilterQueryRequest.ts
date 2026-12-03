import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';
import { FilterGroup } from '../../../core/data/filter/FilterGroup';

export class FilterQueryRequest extends JavaObject {

	/**
	 * Die ID des Schuljahresabschnitts, auf den sich die Abfrage bezieht
	 */
	public idSchuljahresabschnitt: number = -1;

	/**
	 * Die Wurzelgruppe der Filterbedingungen
	 */
	public filter: FilterGroup = new FilterGroup();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.filter.FilterQueryRequest';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.filter.FilterQueryRequest'].includes(name);
	}

	public static readonly class = new Class<FilterQueryRequest>('de.svws_nrw.core.data.filter.FilterQueryRequest');

	public static transpilerFromJSON(json: string): FilterQueryRequest {
		const obj = JSON.parse(json) as Partial<FilterQueryRequest>;
		const result = new FilterQueryRequest();
		if (obj.idSchuljahresabschnitt === undefined)
			throw new Error('invalid json format, missing attribute idSchuljahresabschnitt');
		result.idSchuljahresabschnitt = obj.idSchuljahresabschnitt;
		if (obj.filter === undefined)
			throw new Error('invalid json format, missing attribute filter');
		result.filter = FilterGroup.transpilerFromJSON(JSON.stringify(obj.filter));
		return result;
	}

	public static transpilerToJSON(obj: FilterQueryRequest): string {
		let result = '{';
		result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		result += '"filter" : ' + FilterGroup.transpilerToJSON(obj.filter) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<FilterQueryRequest>): string {
		let result = '{';
		if (obj.idSchuljahresabschnitt !== undefined) {
			result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		}
		if (obj.filter !== undefined) {
			result += '"filter" : ' + FilterGroup.transpilerToJSON(obj.filter) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_filter_FilterQueryRequest(obj: unknown): FilterQueryRequest {
	return obj as FilterQueryRequest;
}
