import { JavaObject } from '../../../java/lang/JavaObject';
import { FilterCondition } from '../../../core/data/filter/FilterCondition';
import { FilterLogicalOperator } from '../../../core/types/filter/FilterLogicalOperator';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class FilterGroup extends JavaObject {

	/**
	 * Der Schlüssel der logischen Verknüpfung
	 */
	public logicalOperator: string = FilterLogicalOperator.AND.getKey();

	/**
	 * Die Bedingungen der Gruppe
	 */
	public conditions: List<FilterCondition> = new ArrayList<FilterCondition>();

	/**
	 * Die Untergruppen der Gruppe
	 */
	public groups: List<FilterGroup> = new ArrayList<FilterGroup>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.filter.FilterGroup';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.filter.FilterGroup'].includes(name);
	}

	public static readonly class = new Class<FilterGroup>('de.svws_nrw.core.data.filter.FilterGroup');

	public static transpilerFromJSON(json: string): FilterGroup {
		const obj = JSON.parse(json) as Partial<FilterGroup>;
		const result = new FilterGroup();
		if (obj.logicalOperator === undefined)
			throw new Error('invalid json format, missing attribute logicalOperator');
		result.logicalOperator = obj.logicalOperator;
		if (obj.conditions !== undefined) {
			for (const elem of obj.conditions) {
				result.conditions.add(FilterCondition.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.groups !== undefined) {
			for (const elem of obj.groups) {
				result.groups.add(FilterGroup.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: FilterGroup): string {
		let result = '{';
		result += '"logicalOperator" : ' + JSON.stringify(obj.logicalOperator) + ',';
		result += '"conditions" : [ ';
		for (let i = 0; i < obj.conditions.size(); i++) {
			const elem = obj.conditions.get(i);
			result += FilterCondition.transpilerToJSON(elem);
			if (i < obj.conditions.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"groups" : [ ';
		for (let i = 0; i < obj.groups.size(); i++) {
			const elem = obj.groups.get(i);
			result += FilterGroup.transpilerToJSON(elem);
			if (i < obj.groups.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<FilterGroup>): string {
		let result = '{';
		if (obj.logicalOperator !== undefined) {
			result += '"logicalOperator" : ' + JSON.stringify(obj.logicalOperator) + ',';
		}
		if (obj.conditions !== undefined) {
			result += '"conditions" : [ ';
			for (let i = 0; i < obj.conditions.size(); i++) {
				const elem = obj.conditions.get(i);
				result += FilterCondition.transpilerToJSON(elem);
				if (i < obj.conditions.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.groups !== undefined) {
			result += '"groups" : [ ';
			for (let i = 0; i < obj.groups.size(); i++) {
				const elem = obj.groups.get(i);
				result += FilterGroup.transpilerToJSON(elem);
				if (i < obj.groups.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_filter_FilterGroup(obj: unknown): FilterGroup {
	return obj as FilterGroup;
}
