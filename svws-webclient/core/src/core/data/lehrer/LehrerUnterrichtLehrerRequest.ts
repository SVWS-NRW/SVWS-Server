import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class LehrerUnterrichtLehrerRequest extends JavaObject {

	/**
	 *  Die ID der Lehrkraft, welche ausgetragen bzw. ersetzt wird, oder null, wenn die neue Lehrkraft dort als Fachlehrer bzw. Kursleitung
	 *  nachgetragen wird, wo noch keine Lehrkraft eingetragen ist.
	 */
	public idLehrer: number | null = null;

	/**
	 * Die ID der Lehrkraft, welche die bisherige Lehrkraft ersetzt, oder null, wenn die Lehrkraft nur ausgetragen wird.
	 */
	public idLehrerNeu: number | null = null;

	/**
	 * Die ID des Kurses bei Kursunterricht oder null bei Klassenunterricht.
	 */
	public idKurs: number | null = null;

	/**
	 * Die ID der Klasse bei Klassenunterricht oder null bei Kursunterricht.
	 */
	public idKlasse: number | null = null;

	/**
	 * Die ID des Faches bei Klassenunterricht (bei Kursunterricht bestimmt der Kurs das Fach).
	 */
	public idFach: number = -1;

	/**
	 * Die Kursart der Leistungsdaten bei Klassenunterricht oder null, wenn sie keine Kursart haben.
	 */
	public kursart: string | null = null;

	/**
	 *  Gibt an, ob die Lehrkraft als Zusatzkraft ausgetragen bzw. ersetzt wird: bei Kursunterricht als weitere Lehrkraft des Kurses,
	 *  sonst als Fachlehrer bzw. Kursleitung.
	 */
	public istZusatzkraft: boolean = false;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.lehrer.LehrerUnterrichtLehrerRequest';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.lehrer.LehrerUnterrichtLehrerRequest'].includes(name);
	}

	public static readonly class = new Class<LehrerUnterrichtLehrerRequest>('de.svws_nrw.core.data.lehrer.LehrerUnterrichtLehrerRequest');

	public static transpilerFromJSON(json: string): LehrerUnterrichtLehrerRequest {
		const obj = JSON.parse(json) as Partial<LehrerUnterrichtLehrerRequest>;
		const result = new LehrerUnterrichtLehrerRequest();
		result.idLehrer = (obj.idLehrer === undefined) ? null : obj.idLehrer === null ? null : obj.idLehrer;
		result.idLehrerNeu = (obj.idLehrerNeu === undefined) ? null : obj.idLehrerNeu === null ? null : obj.idLehrerNeu;
		result.idKurs = (obj.idKurs === undefined) ? null : obj.idKurs === null ? null : obj.idKurs;
		result.idKlasse = (obj.idKlasse === undefined) ? null : obj.idKlasse === null ? null : obj.idKlasse;
		if (obj.idFach === undefined)
			throw new Error('invalid json format, missing attribute idFach');
		result.idFach = obj.idFach;
		result.kursart = (obj.kursart === undefined) ? null : obj.kursart === null ? null : obj.kursart;
		if (obj.istZusatzkraft === undefined)
			throw new Error('invalid json format, missing attribute istZusatzkraft');
		result.istZusatzkraft = obj.istZusatzkraft;
		return result;
	}

	public static transpilerToJSON(obj: LehrerUnterrichtLehrerRequest): string {
		let result = '{';
		result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		result += '"idLehrerNeu" : ' + ((obj.idLehrerNeu === null) ? 'null' : obj.idLehrerNeu.toString()) + ',';
		result += '"idKurs" : ' + ((obj.idKurs === null) ? 'null' : obj.idKurs.toString()) + ',';
		result += '"idKlasse" : ' + ((obj.idKlasse === null) ? 'null' : obj.idKlasse.toString()) + ',';
		result += '"idFach" : ' + obj.idFach.toString() + ',';
		result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		result += '"istZusatzkraft" : ' + obj.istZusatzkraft.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<LehrerUnterrichtLehrerRequest>): string {
		let result = '{';
		if (obj.idLehrer !== undefined) {
			result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		}
		if (obj.idLehrerNeu !== undefined) {
			result += '"idLehrerNeu" : ' + ((obj.idLehrerNeu === null) ? 'null' : obj.idLehrerNeu.toString()) + ',';
		}
		if (obj.idKurs !== undefined) {
			result += '"idKurs" : ' + ((obj.idKurs === null) ? 'null' : obj.idKurs.toString()) + ',';
		}
		if (obj.idKlasse !== undefined) {
			result += '"idKlasse" : ' + ((obj.idKlasse === null) ? 'null' : obj.idKlasse.toString()) + ',';
		}
		if (obj.idFach !== undefined) {
			result += '"idFach" : ' + obj.idFach.toString() + ',';
		}
		if (obj.kursart !== undefined) {
			result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		}
		if (obj.istZusatzkraft !== undefined) {
			result += '"istZusatzkraft" : ' + obj.istZusatzkraft.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_lehrer_LehrerUnterrichtLehrerRequest(obj: unknown): LehrerUnterrichtLehrerRequest {
	return obj as LehrerUnterrichtLehrerRequest;
}
