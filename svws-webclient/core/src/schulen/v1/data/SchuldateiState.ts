import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class SchuldateiState extends JavaObject {

	/**
	 * Der Zeitpunkt des Abrufs der Dateien beim Webservice als Zeitstempel in UTC (Format yyyy-MM-dd HH:mm:ss.SSS)
	 */
	public timestamp: string = "";

	/**
	 * Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Schuldatei
	 */
	public hashSchuldatei: string = "";

	/**
	 * Der SHA-256-Hashwert (Hex-Schreibweise) des JSON-Textes der Kataloge der Schuldatei
	 */
	public hashSchuldateiKataloge: string = "";


	/**
	 * Erstellt einen neuen leeren Datenstand
	 */
	public constructor();

	/**
	 * Erstellt einen neuen Datenstand mit den übergebenen Werten
	 *
	 * @param timestamp                der Zeitpunkt des Abrufs als Zeitstempel in UTC (Format yyyy-MM-dd HH:mm:ss.SSS)
	 * @param hashSchuldatei           der SHA-256-Hashwert des JSON-Textes der Schuldatei
	 * @param hashSchuldateiKataloge   der SHA-256-Hashwert des JSON-Textes der Kataloge
	 */
	public constructor(timestamp: string, hashSchuldatei: string, hashSchuldateiKataloge: string);

	/**
	 * Implementation for method overloads of 'constructor'
	 */
	public constructor(__param0?: string, __param1?: string, __param2?: string) {
		super();
		if ((__param0 === undefined) && (__param1 === undefined) && (__param2 === undefined)) {
			// empty method body
		} else if (((__param0 !== undefined) && (typeof __param0 === "string")) && ((__param1 !== undefined) && (typeof __param1 === "string")) && ((__param2 !== undefined) && (typeof __param2 === "string"))) {
			const timestamp: string = __param0;
			const hashSchuldatei: string = __param1;
			const hashSchuldateiKataloge: string = __param2;
			this.timestamp = timestamp;
			this.hashSchuldatei = hashSchuldatei;
			this.hashSchuldateiKataloge = hashSchuldateiKataloge;
		} else {
			throw new Error('invalid method overload');
		}
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.schulen.v1.data.SchuldateiState';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.schulen.v1.data.SchuldateiState'].includes(name);
	}

	public static readonly class = new Class<SchuldateiState>('de.svws_nrw.schulen.v1.data.SchuldateiState');

	public static transpilerFromJSON(json: string): SchuldateiState {
		const obj = JSON.parse(json) as Partial<SchuldateiState>;
		const result = new SchuldateiState();
		if (obj.timestamp === undefined)
			throw new Error('invalid json format, missing attribute timestamp');
		result.timestamp = obj.timestamp;
		if (obj.hashSchuldatei === undefined)
			throw new Error('invalid json format, missing attribute hashSchuldatei');
		result.hashSchuldatei = obj.hashSchuldatei;
		if (obj.hashSchuldateiKataloge === undefined)
			throw new Error('invalid json format, missing attribute hashSchuldateiKataloge');
		result.hashSchuldateiKataloge = obj.hashSchuldateiKataloge;
		return result;
	}

	public static transpilerToJSON(obj: SchuldateiState): string {
		let result = '{';
		result += '"timestamp" : ' + JSON.stringify(obj.timestamp) + ',';
		result += '"hashSchuldatei" : ' + JSON.stringify(obj.hashSchuldatei) + ',';
		result += '"hashSchuldateiKataloge" : ' + JSON.stringify(obj.hashSchuldateiKataloge) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuldateiState>): string {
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
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_schulen_v1_data_SchuldateiState(obj: unknown): SchuldateiState {
	return obj as SchuldateiState;
}
