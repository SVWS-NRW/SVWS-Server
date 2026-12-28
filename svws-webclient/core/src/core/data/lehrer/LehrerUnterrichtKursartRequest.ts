import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class LehrerUnterrichtKursartRequest extends JavaObject {

	/**
	 * Die ID der Lehrkraft, welche Fachlehrer des Unterrichts ist, oder null, wenn dort keine Lehrkraft eingetragen ist.
	 */
	public idLehrer: number | null = null;

	/**
	 * Die ID der Klasse.
	 */
	public idKlasse: number = -1;

	/**
	 * Die ID des Faches.
	 */
	public idFach: number = -1;

	/**
	 * Die bisherige Kursart der Leistungsdaten oder null, wenn sie keine Kursart haben.
	 */
	public kursart: string | null = null;

	/**
	 * Die neue Kursart der Leistungsdaten.
	 */
	public kursartNeu: string | null = null;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartRequest';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartRequest'].includes(name);
	}

	public static readonly class = new Class<LehrerUnterrichtKursartRequest>('de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartRequest');

	public static transpilerFromJSON(json: string): LehrerUnterrichtKursartRequest {
		const obj = JSON.parse(json) as Partial<LehrerUnterrichtKursartRequest>;
		const result = new LehrerUnterrichtKursartRequest();
		result.idLehrer = (obj.idLehrer === undefined) ? null : obj.idLehrer === null ? null : obj.idLehrer;
		if (obj.idKlasse === undefined)
			throw new Error('invalid json format, missing attribute idKlasse');
		result.idKlasse = obj.idKlasse;
		if (obj.idFach === undefined)
			throw new Error('invalid json format, missing attribute idFach');
		result.idFach = obj.idFach;
		result.kursart = (obj.kursart === undefined) ? null : obj.kursart === null ? null : obj.kursart;
		result.kursartNeu = (obj.kursartNeu === undefined) ? null : obj.kursartNeu === null ? null : obj.kursartNeu;
		return result;
	}

	public static transpilerToJSON(obj: LehrerUnterrichtKursartRequest): string {
		let result = '{';
		result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		result += '"idKlasse" : ' + obj.idKlasse.toString() + ',';
		result += '"idFach" : ' + obj.idFach.toString() + ',';
		result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		result += '"kursartNeu" : ' + ((obj.kursartNeu === null) ? 'null' : JSON.stringify(obj.kursartNeu)) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<LehrerUnterrichtKursartRequest>): string {
		let result = '{';
		if (obj.idLehrer !== undefined) {
			result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		}
		if (obj.idKlasse !== undefined) {
			result += '"idKlasse" : ' + obj.idKlasse.toString() + ',';
		}
		if (obj.idFach !== undefined) {
			result += '"idFach" : ' + obj.idFach.toString() + ',';
		}
		if (obj.kursart !== undefined) {
			result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		}
		if (obj.kursartNeu !== undefined) {
			result += '"kursartNeu" : ' + ((obj.kursartNeu === null) ? 'null' : JSON.stringify(obj.kursartNeu)) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_lehrer_LehrerUnterrichtKursartRequest(obj: unknown): LehrerUnterrichtKursartRequest {
	return obj as LehrerUnterrichtKursartRequest;
}
