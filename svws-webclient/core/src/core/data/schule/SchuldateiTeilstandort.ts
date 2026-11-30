import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class SchuldateiTeilstandort extends JavaObject {

	/**
	 * Die ID der Adresse in der Schuldatei.
	 */
	public id: number = 0;

	/**
	 * Die Schulnummer der Organisationseinheit, zu der der Teilstandort gehört.
	 */
	public schulnummer: string = "";

	/**
	 * Die Liegenschaftsnummer des Teilstandortes.
	 */
	public liegenschaft: number = 0;

	/**
	 * Gibt an, ob der Teilstandort der Hauptstandort ist. Ist die Kennzeichnung des Hauptstandortes in der Schuldatei fehlerhaft, ist kein Teilstandort gekennzeichnet.
	 */
	public istHauptstandort: boolean = false;

	/**
	 * Die Straße mit der Hausnummer des Teilstandortes.
	 */
	public strasse: string = "";

	/**
	 * Die Postleitzahl des Teilstandortes.
	 */
	public postleitzahl: string = "";

	/**
	 * Der Ort des Teilstandortes.
	 */
	public ort: string = "";

	/**
	 * Der Regionalschlüssel des Teilstandortes.
	 */
	public regionalschluessel: string = "";

	/**
	 * Das Datum, ab dem der Teilstandort gültig ist (ISO 8601, yyyy-MM-dd), oder null.
	 */
	public gueltigAb: string | null = null;

	/**
	 * Das Datum, bis zu dem der Teilstandort gültig ist (ISO 8601, yyyy-MM-dd), oder null.
	 */
	public gueltigBis: string | null = null;


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.schule.SchuldateiTeilstandort';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.schule.SchuldateiTeilstandort'].includes(name);
	}

	public static readonly class = new Class<SchuldateiTeilstandort>('de.svws_nrw.core.data.schule.SchuldateiTeilstandort');

	public static transpilerFromJSON(json: string): SchuldateiTeilstandort {
		const obj = JSON.parse(json) as Partial<SchuldateiTeilstandort>;
		const result = new SchuldateiTeilstandort();
		if (obj.id === undefined)
			throw new Error('invalid json format, missing attribute id');
		result.id = obj.id;
		if (obj.schulnummer === undefined)
			throw new Error('invalid json format, missing attribute schulnummer');
		result.schulnummer = obj.schulnummer;
		if (obj.liegenschaft === undefined)
			throw new Error('invalid json format, missing attribute liegenschaft');
		result.liegenschaft = obj.liegenschaft;
		if (obj.istHauptstandort === undefined)
			throw new Error('invalid json format, missing attribute istHauptstandort');
		result.istHauptstandort = obj.istHauptstandort;
		if (obj.strasse === undefined)
			throw new Error('invalid json format, missing attribute strasse');
		result.strasse = obj.strasse;
		if (obj.postleitzahl === undefined)
			throw new Error('invalid json format, missing attribute postleitzahl');
		result.postleitzahl = obj.postleitzahl;
		if (obj.ort === undefined)
			throw new Error('invalid json format, missing attribute ort');
		result.ort = obj.ort;
		if (obj.regionalschluessel === undefined)
			throw new Error('invalid json format, missing attribute regionalschluessel');
		result.regionalschluessel = obj.regionalschluessel;
		result.gueltigAb = (obj.gueltigAb === undefined) ? null : obj.gueltigAb === null ? null : obj.gueltigAb;
		result.gueltigBis = (obj.gueltigBis === undefined) ? null : obj.gueltigBis === null ? null : obj.gueltigBis;
		return result;
	}

	public static transpilerToJSON(obj: SchuldateiTeilstandort): string {
		let result = '{';
		result += '"id" : ' + obj.id.toString() + ',';
		result += '"schulnummer" : ' + JSON.stringify(obj.schulnummer) + ',';
		result += '"liegenschaft" : ' + obj.liegenschaft.toString() + ',';
		result += '"istHauptstandort" : ' + obj.istHauptstandort.toString() + ',';
		result += '"strasse" : ' + JSON.stringify(obj.strasse) + ',';
		result += '"postleitzahl" : ' + JSON.stringify(obj.postleitzahl) + ',';
		result += '"ort" : ' + JSON.stringify(obj.ort) + ',';
		result += '"regionalschluessel" : ' + JSON.stringify(obj.regionalschluessel) + ',';
		result += '"gueltigAb" : ' + ((obj.gueltigAb === null) ? 'null' : JSON.stringify(obj.gueltigAb)) + ',';
		result += '"gueltigBis" : ' + ((obj.gueltigBis === null) ? 'null' : JSON.stringify(obj.gueltigBis)) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuldateiTeilstandort>): string {
		let result = '{';
		if (obj.id !== undefined) {
			result += '"id" : ' + obj.id.toString() + ',';
		}
		if (obj.schulnummer !== undefined) {
			result += '"schulnummer" : ' + JSON.stringify(obj.schulnummer) + ',';
		}
		if (obj.liegenschaft !== undefined) {
			result += '"liegenschaft" : ' + obj.liegenschaft.toString() + ',';
		}
		if (obj.istHauptstandort !== undefined) {
			result += '"istHauptstandort" : ' + obj.istHauptstandort.toString() + ',';
		}
		if (obj.strasse !== undefined) {
			result += '"strasse" : ' + JSON.stringify(obj.strasse) + ',';
		}
		if (obj.postleitzahl !== undefined) {
			result += '"postleitzahl" : ' + JSON.stringify(obj.postleitzahl) + ',';
		}
		if (obj.ort !== undefined) {
			result += '"ort" : ' + JSON.stringify(obj.ort) + ',';
		}
		if (obj.regionalschluessel !== undefined) {
			result += '"regionalschluessel" : ' + JSON.stringify(obj.regionalschluessel) + ',';
		}
		if (obj.gueltigAb !== undefined) {
			result += '"gueltigAb" : ' + ((obj.gueltigAb === null) ? 'null' : JSON.stringify(obj.gueltigAb)) + ',';
		}
		if (obj.gueltigBis !== undefined) {
			result += '"gueltigBis" : ' + ((obj.gueltigBis === null) ? 'null' : JSON.stringify(obj.gueltigBis)) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_schule_SchuldateiTeilstandort(obj: unknown): SchuldateiTeilstandort {
	return obj as SchuldateiTeilstandort;
}
