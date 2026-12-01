import { JavaObject } from '../../java/lang/JavaObject';
import { ArrayList } from '../../java/util/ArrayList';
import type { List } from '../../java/util/List';
import { Class } from '../../java/lang/Class';

export class OperationResponse extends JavaObject {

	/**
	 * Gibt an, ob die Operation erfolgreich war.
	 */
	public success: boolean = false;

	/**
	 * Das Log der Operation.
	 */
	public log: List<string> = new ArrayList<string>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.OperationResponse';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.OperationResponse'].includes(name);
	}

	public static readonly class = new Class<OperationResponse>('de.svws_nrw.core.data.OperationResponse');

	public static transpilerFromJSON(json: string): OperationResponse {
		const obj = JSON.parse(json) as Partial<OperationResponse>;
		const result = new OperationResponse();
		if (obj.success === undefined)
			throw new Error('invalid json format, missing attribute success');
		result.success = obj.success;
		if (obj.log !== undefined) {
			for (const elem of obj.log) {
				result.log.add(elem);
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: OperationResponse): string {
		let result = '{';
		result += '"success" : ' + obj.success.toString() + ',';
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

	public static transpilerToJSONPatch(obj: Partial<OperationResponse>): string {
		let result = '{';
		if (obj.success !== undefined) {
			result += '"success" : ' + obj.success.toString() + ',';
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

export function cast_de_svws_nrw_core_data_OperationResponse(obj: unknown): OperationResponse {
	return obj as OperationResponse;
}
