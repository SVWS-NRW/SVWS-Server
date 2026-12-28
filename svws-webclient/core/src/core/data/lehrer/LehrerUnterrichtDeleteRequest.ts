import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class LehrerUnterrichtDeleteRequest extends JavaObject {

	/**
	 * Die ID der Lehrkraft, welche Fachlehrer bzw. Kursleitung des Unterrichts ist, oder null, wenn dort keine Lehrkraft eingetragen ist.
	 */
	public idLehrer: number | null = null;

	/**
	 * Die ID des Kurses bei Kursunterricht oder null bei Klassenunterricht.
	 */
	public idKurs: number | null = null;

	/**
	 *  Die ID der Klasse bei Klassenunterricht. Ist sie bei Kursunterricht angegeben, so wird der Kurs nur entfernt, wenn alle seine
	 *  Schüler zu dieser Klasse gehören.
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
	 * Die IDs der Schüler, bei denen der Klassenunterricht entfernt werden soll, oder null für alle Schüler mit diesem Unterricht.
	 */
	public idsSchueler: List<number> | null = null;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteRequest';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteRequest'].includes(name);
	}

	public static readonly class = new Class<LehrerUnterrichtDeleteRequest>('de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteRequest');

	public static transpilerFromJSON(json: string): LehrerUnterrichtDeleteRequest {
		const obj = JSON.parse(json) as Partial<LehrerUnterrichtDeleteRequest>;
		const result = new LehrerUnterrichtDeleteRequest();
		result.idLehrer = (obj.idLehrer === undefined) ? null : obj.idLehrer === null ? null : obj.idLehrer;
		result.idKurs = (obj.idKurs === undefined) ? null : obj.idKurs === null ? null : obj.idKurs;
		result.idKlasse = (obj.idKlasse === undefined) ? null : obj.idKlasse === null ? null : obj.idKlasse;
		if (obj.idFach === undefined)
			throw new Error('invalid json format, missing attribute idFach');
		result.idFach = obj.idFach;
		result.kursart = (obj.kursart === undefined) ? null : obj.kursart === null ? null : obj.kursart;
		if ((obj.idsSchueler !== undefined) && (obj.idsSchueler !== null)) {
			result.idsSchueler = new ArrayList();
			for (const elem of obj.idsSchueler) {
				result.idsSchueler.add(elem);
			}
		} else {
			result.idsSchueler = null;
		}
		return result;
	}

	public static transpilerToJSON(obj: LehrerUnterrichtDeleteRequest): string {
		let result = '{';
		result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		result += '"idKurs" : ' + ((obj.idKurs === null) ? 'null' : obj.idKurs.toString()) + ',';
		result += '"idKlasse" : ' + ((obj.idKlasse === null) ? 'null' : obj.idKlasse.toString()) + ',';
		result += '"idFach" : ' + obj.idFach.toString() + ',';
		result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		if (!obj.idsSchueler) {
			result += '"idsSchueler" : null' + ',';
		} else {
			result += '"idsSchueler" : [ ';
			for (let i = 0; i < obj.idsSchueler.size(); i++) {
				const elem = obj.idsSchueler.get(i);
				result += elem.toString();
				if (i < obj.idsSchueler.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<LehrerUnterrichtDeleteRequest>): string {
		let result = '{';
		if (obj.idLehrer !== undefined) {
			result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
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
		if (obj.idsSchueler !== undefined) {
			if (!obj.idsSchueler) {
				result += '"idsSchueler" : null' + ',';
			} else {
				result += '"idsSchueler" : [ ';
				for (let i = 0; i < obj.idsSchueler.size(); i++) {
					const elem = obj.idsSchueler.get(i);
					result += elem.toString();
					if (i < obj.idsSchueler.size() - 1)
						result += ',';
				}
				result += ' ]' + ',';
			}
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_lehrer_LehrerUnterrichtDeleteRequest(obj: unknown): LehrerUnterrichtDeleteRequest {
	return obj as LehrerUnterrichtDeleteRequest;
}
