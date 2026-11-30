import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class SchuldateiIssue extends JavaObject {

	/**
	 * Die Schulnummer der Organisationseinheit, bei der der Befund festgestellt wurde. Bei Befunden, die keiner Organisationseinheit zugeordnet sind, ist der Wert leer.
	 */
	public schulnummer: string = "";

	/**
	 * Der Bereich, in dem der Befund festgestellt wurde (z.B. Katalog, Grunddaten, Schulform, Adressen, Merkmale)
	 */
	public bereich: string = "";

	/**
	 * Die Beschreibung des Befunds
	 */
	public message: string = "";


	/**
	 * Erstellt einen neuen leeren Befund
	 */
	public constructor();

	/**
	 * Erstellt einen neuen Befund mit den übergebenen Werten
	 *
	 * @param schulnummer   die Schulnummer der betroffenen Organisationseinheit (leer, falls keine betroffen ist)
	 * @param bereich       der Bereich, in dem der Befund festgestellt wurde
	 * @param message       die Beschreibung des Befunds
	 */
	public constructor(schulnummer: string, bereich: string, message: string);

	/**
	 * Implementation for method overloads of 'constructor'
	 */
	public constructor(__param0?: string, __param1?: string, __param2?: string) {
		super();
		if ((__param0 === undefined) && (__param1 === undefined) && (__param2 === undefined)) {
			// empty method body
		} else if (((__param0 !== undefined) && (typeof __param0 === "string")) && ((__param1 !== undefined) && (typeof __param1 === "string")) && ((__param2 !== undefined) && (typeof __param2 === "string"))) {
			const schulnummer: string = __param0;
			const bereich: string = __param1;
			const message: string = __param2;
			this.schulnummer = schulnummer;
			this.bereich = bereich;
			this.message = message;
		} else {
			throw new Error('invalid method overload');
		}
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.schulen.v1.data.SchuldateiIssue';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.schulen.v1.data.SchuldateiIssue'].includes(name);
	}

	public static readonly class = new Class<SchuldateiIssue>('de.svws_nrw.schulen.v1.data.SchuldateiIssue');

	public static transpilerFromJSON(json: string): SchuldateiIssue {
		const obj = JSON.parse(json) as Partial<SchuldateiIssue>;
		const result = new SchuldateiIssue();
		if (obj.schulnummer === undefined)
			throw new Error('invalid json format, missing attribute schulnummer');
		result.schulnummer = obj.schulnummer;
		if (obj.bereich === undefined)
			throw new Error('invalid json format, missing attribute bereich');
		result.bereich = obj.bereich;
		if (obj.message === undefined)
			throw new Error('invalid json format, missing attribute message');
		result.message = obj.message;
		return result;
	}

	public static transpilerToJSON(obj: SchuldateiIssue): string {
		let result = '{';
		result += '"schulnummer" : ' + JSON.stringify(obj.schulnummer) + ',';
		result += '"bereich" : ' + JSON.stringify(obj.bereich) + ',';
		result += '"message" : ' + JSON.stringify(obj.message) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuldateiIssue>): string {
		let result = '{';
		if (obj.schulnummer !== undefined) {
			result += '"schulnummer" : ' + JSON.stringify(obj.schulnummer) + ',';
		}
		if (obj.bereich !== undefined) {
			result += '"bereich" : ' + JSON.stringify(obj.bereich) + ',';
		}
		if (obj.message !== undefined) {
			result += '"message" : ' + JSON.stringify(obj.message) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_schulen_v1_data_SchuldateiIssue(obj: unknown): SchuldateiIssue {
	return obj as SchuldateiIssue;
}
