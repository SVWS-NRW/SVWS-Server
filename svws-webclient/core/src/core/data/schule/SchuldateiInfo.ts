import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class SchuldateiInfo extends JavaObject {

	/**
	 * Der Abrufzeitpunkt (UTC) der Schuldatei, welche für die Schule gilt.
	 */
	public timestamp: string = "";

	/**
	 * Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Schuldatei.
	 */
	public hashSchuldatei: string = "";

	/**
	 * Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Kataloge der Schuldatei.
	 */
	public hashSchuldateiKataloge: string = "";

	/**
	 * Gibt an, ob ein von der Schule abgerufener oder hochgeladener Stand gilt. Ansonsten gilt die mit dem Server ausgelieferte Schuldatei.
	 */
	public istSchulspezifisch: boolean = false;

	/**
	 * Der Abrufzeitpunkt (UTC) der mit dem Server ausgelieferten Schuldatei.
	 */
	public timestampResources: string = "";

	/**
	 * Gibt an, ob die Schuldatei ohne Erzwingen abgerufen werden kann, weil die Mindestwartezeit seit dem aktuellen Stand abgelaufen ist (Uhr des Servers).
	 */
	public istAbrufMoeglich: boolean = false;


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.schule.SchuldateiInfo';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.schule.SchuldateiInfo'].includes(name);
	}

	public static readonly class = new Class<SchuldateiInfo>('de.svws_nrw.core.data.schule.SchuldateiInfo');

	public static transpilerFromJSON(json: string): SchuldateiInfo {
		const obj = JSON.parse(json) as Partial<SchuldateiInfo>;
		const result = new SchuldateiInfo();
		if (obj.timestamp === undefined)
			throw new Error('invalid json format, missing attribute timestamp');
		result.timestamp = obj.timestamp;
		if (obj.hashSchuldatei === undefined)
			throw new Error('invalid json format, missing attribute hashSchuldatei');
		result.hashSchuldatei = obj.hashSchuldatei;
		if (obj.hashSchuldateiKataloge === undefined)
			throw new Error('invalid json format, missing attribute hashSchuldateiKataloge');
		result.hashSchuldateiKataloge = obj.hashSchuldateiKataloge;
		if (obj.istSchulspezifisch === undefined)
			throw new Error('invalid json format, missing attribute istSchulspezifisch');
		result.istSchulspezifisch = obj.istSchulspezifisch;
		if (obj.timestampResources === undefined)
			throw new Error('invalid json format, missing attribute timestampResources');
		result.timestampResources = obj.timestampResources;
		if (obj.istAbrufMoeglich === undefined)
			throw new Error('invalid json format, missing attribute istAbrufMoeglich');
		result.istAbrufMoeglich = obj.istAbrufMoeglich;
		return result;
	}

	public static transpilerToJSON(obj: SchuldateiInfo): string {
		let result = '{';
		result += '"timestamp" : ' + JSON.stringify(obj.timestamp) + ',';
		result += '"hashSchuldatei" : ' + JSON.stringify(obj.hashSchuldatei) + ',';
		result += '"hashSchuldateiKataloge" : ' + JSON.stringify(obj.hashSchuldateiKataloge) + ',';
		result += '"istSchulspezifisch" : ' + obj.istSchulspezifisch.toString() + ',';
		result += '"timestampResources" : ' + JSON.stringify(obj.timestampResources) + ',';
		result += '"istAbrufMoeglich" : ' + obj.istAbrufMoeglich.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuldateiInfo>): string {
		let result = '{';
		if (obj.timestamp !== undefined) {
			result += '"timestamp" : ' + JSON.stringify(obj.timestamp) + ',';
		}
		if (obj.hashSchuldatei !== undefined) {
			result += '"hashSchuldatei" : ' + JSON.stringify(obj.hashSchuldatei) + ',';
		}
		if (obj.hashSchuldateiKataloge !== undefined) {
			result += '"hashSchuldateiKataloge" : ' + JSON.stringify(obj.hashSchuldateiKataloge) + ',';
		}
		if (obj.istSchulspezifisch !== undefined) {
			result += '"istSchulspezifisch" : ' + obj.istSchulspezifisch.toString() + ',';
		}
		if (obj.timestampResources !== undefined) {
			result += '"timestampResources" : ' + JSON.stringify(obj.timestampResources) + ',';
		}
		if (obj.istAbrufMoeglich !== undefined) {
			result += '"istAbrufMoeglich" : ' + obj.istAbrufMoeglich.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_schule_SchuldateiInfo(obj: unknown): SchuldateiInfo {
	return obj as SchuldateiInfo;
}
