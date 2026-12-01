import { Class } from '../../java/lang/Class';
import { OperationResponse } from '../../core/data/OperationResponse';

export class StringIdOperationResponse extends OperationResponse {

	/**
	 * ID des zugehörigen Objektes.
	 */
	public id: string | null = null;


	public constructor() {
		super();
	}

	/**
	 * Erstellt eine erfolgreiche {@link StringIdOperationResponse}.
	 *
	 * @param id die ID des betroffenen Objektes
	 *
	 * @return eine erfolgreiche Response
	 */
	public static ofSuccess(id: string): StringIdOperationResponse {
		const response = new StringIdOperationResponse();
		response.id = id;
		response.success = true;
		return response;
	}

	/**
	 * Erstellt eine fehlerhafte {@link StringIdOperationResponse}.
	 *
	 * @param id      die ID des betroffenen Objektes
	 * @param message die Fehlermeldung
	 *
	 * @return eine fehlerhafte Response
	 */
	public static ofError(id: string, message: string): StringIdOperationResponse {
		const response = new StringIdOperationResponse();
		response.id = id;
		response.success = false;
		response.log.add(message);
		return response;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.StringIdOperationResponse';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.OperationResponse', 'de.svws_nrw.core.data.StringIdOperationResponse'].includes(name);
	}

	public static readonly class = new Class<StringIdOperationResponse>('de.svws_nrw.core.data.StringIdOperationResponse');

	public static transpilerFromJSON(json: string): StringIdOperationResponse {
		const obj = JSON.parse(json) as Partial<StringIdOperationResponse>;
		const result = new StringIdOperationResponse();
		if (obj.success === undefined)
			throw new Error('invalid json format, missing attribute success');
		result.success = obj.success;
		if (obj.log !== undefined) {
			for (const elem of obj.log) {
				result.log.add(elem);
			}
		}
		result.id = (obj.id === undefined) ? null : obj.id === null ? null : obj.id;
		return result;
	}

	public static transpilerToJSON(obj: StringIdOperationResponse): string {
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
		result += '"id" : ' + ((obj.id === null) ? 'null' : JSON.stringify(obj.id)) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<StringIdOperationResponse>): string {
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
		if (obj.id !== undefined) {
			result += '"id" : ' + ((obj.id === null) ? 'null' : JSON.stringify(obj.id)) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_StringIdOperationResponse(obj: unknown): StringIdOperationResponse {
	return obj as StringIdOperationResponse;
}
