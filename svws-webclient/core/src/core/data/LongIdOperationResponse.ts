import { Class } from '../../java/lang/Class';
import { OperationResponse } from '../../core/data/OperationResponse';

export class LongIdOperationResponse extends OperationResponse {

	/**
	 * ID des zugehörigen Objektes.
	 */
	public id: number | null = null;


	public constructor() {
		super();
	}

	/**
	 * Erstellt eine erfolgreiche {@link LongIdOperationResponse}.
	 *
	 * @param id die ID des betroffenen Objektes
	 *
	 * @return eine erfolgreiche Response
	 */
	public static ofSuccess(id: number): LongIdOperationResponse {
		const response = new LongIdOperationResponse();
		response.id = id;
		response.success = true;
		return response;
	}

	/**
	 * Erstellt eine fehlerhafte {@link LongIdOperationResponse}.
	 *
	 * @param id      die ID des betroffenen Objektes
	 * @param message die Fehlermeldung
	 *
	 * @return eine fehlerhafte Response
	 */
	public static ofError(id: number, message: string): LongIdOperationResponse {
		const response = new LongIdOperationResponse();
		response.id = id;
		response.success = false;
		response.log.add(message);
		return response;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.LongIdOperationResponse';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.OperationResponse', 'de.svws_nrw.core.data.LongIdOperationResponse'].includes(name);
	}

	public static readonly class = new Class<LongIdOperationResponse>('de.svws_nrw.core.data.LongIdOperationResponse');

	public static transpilerFromJSON(json: string): LongIdOperationResponse {
		const obj = JSON.parse(json) as Partial<LongIdOperationResponse>;
		const result = new LongIdOperationResponse();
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

	public static transpilerToJSON(obj: LongIdOperationResponse): string {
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
		result += '"id" : ' + ((obj.id === null) ? 'null' : obj.id.toString()) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<LongIdOperationResponse>): string {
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
			result += '"id" : ' + ((obj.id === null) ? 'null' : obj.id.toString()) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_LongIdOperationResponse(obj: unknown): LongIdOperationResponse {
	return obj as LongIdOperationResponse;
}
