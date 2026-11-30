import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class SchuldateiUploadMetadata extends JavaObject {

	/**
	 * Der Abrufzeitpunkt (UTC) der Dateien beim Webservice.
	 */
	public timestamp: string = "";

	/**
	 * Die Länge des JSON-Textes der Konten in Bytes. Der Rest der Binärdaten ist der JSON-Text der Kataloge.
	 */
	public lengthKonten: number = 0;


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.schule.SchuldateiUploadMetadata';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.schule.SchuldateiUploadMetadata'].includes(name);
	}

	public static readonly class = new Class<SchuldateiUploadMetadata>('de.svws_nrw.core.data.schule.SchuldateiUploadMetadata');

	public static transpilerFromJSON(json: string): SchuldateiUploadMetadata {
		const obj = JSON.parse(json) as Partial<SchuldateiUploadMetadata>;
		const result = new SchuldateiUploadMetadata();
		if (obj.timestamp === undefined)
			throw new Error('invalid json format, missing attribute timestamp');
		result.timestamp = obj.timestamp;
		if (obj.lengthKonten === undefined)
			throw new Error('invalid json format, missing attribute lengthKonten');
		result.lengthKonten = obj.lengthKonten;
		return result;
	}

	public static transpilerToJSON(obj: SchuldateiUploadMetadata): string {
		let result = '{';
		result += '"timestamp" : ' + JSON.stringify(obj.timestamp) + ',';
		result += '"lengthKonten" : ' + obj.lengthKonten.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuldateiUploadMetadata>): string {
		let result = '{';
		if (obj.timestamp !== undefined) {
			result += '"timestamp" : ' + JSON.stringify(obj.timestamp) + ',';
		}
		if (obj.lengthKonten !== undefined) {
			result += '"lengthKonten" : ' + obj.lengthKonten.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_schule_SchuldateiUploadMetadata(obj: unknown): SchuldateiUploadMetadata {
	return obj as SchuldateiUploadMetadata;
}
