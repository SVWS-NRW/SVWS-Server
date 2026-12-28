import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class LehrerUnterrichtCreateRequest extends JavaObject {

	/**
	 * Die ID der Lehrkraft, welche als Fachlehrer eingetragen wird, oder null ohne Lehrkraft (bei Kursunterricht bestimmt der Kurs den Fachlehrer).
	 */
	public idLehrer: number | null = null;

	/**
	 * Die ID des Faches (bei Kursunterricht bestimmt der Kurs das Fach).
	 */
	public idFach: number = -1;

	/**
	 * Die ID des Kurses bei Kursunterricht oder null bei Klassenunterricht.
	 */
	public idKurs: number | null = null;

	/**
	 * Gibt an, ob es sich bei einer Prüfung ohne Kurs um Kursunterricht für einen noch nicht angelegten Kurs handelt.
	 */
	public istKursunterricht: boolean = false;

	/**
	 * Die Kursart oder null, falls sie aus dem Kurs bestimmt wird (bei einem noch nicht angelegten Kurs die allgemeine Kursart des Kurses).
	 */
	public kursart: string | null = null;

	/**
	 * Die Wochenstunden des Unterrichts.
	 */
	public wochenstunden: number = 0;

	/**
	 * Die IDs der Schüler, für die der Unterricht angelegt werden soll.
	 */
	public idsSchueler: List<number> = new ArrayList<number>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest'].includes(name);
	}

	public static readonly class = new Class<LehrerUnterrichtCreateRequest>('de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateRequest');

	public static transpilerFromJSON(json: string): LehrerUnterrichtCreateRequest {
		const obj = JSON.parse(json) as Partial<LehrerUnterrichtCreateRequest>;
		const result = new LehrerUnterrichtCreateRequest();
		result.idLehrer = (obj.idLehrer === undefined) ? null : obj.idLehrer === null ? null : obj.idLehrer;
		if (obj.idFach === undefined)
			throw new Error('invalid json format, missing attribute idFach');
		result.idFach = obj.idFach;
		result.idKurs = (obj.idKurs === undefined) ? null : obj.idKurs === null ? null : obj.idKurs;
		if (obj.istKursunterricht === undefined)
			throw new Error('invalid json format, missing attribute istKursunterricht');
		result.istKursunterricht = obj.istKursunterricht;
		result.kursart = (obj.kursart === undefined) ? null : obj.kursart === null ? null : obj.kursart;
		if (obj.wochenstunden === undefined)
			throw new Error('invalid json format, missing attribute wochenstunden');
		result.wochenstunden = obj.wochenstunden;
		if (obj.idsSchueler !== undefined) {
			for (const elem of obj.idsSchueler) {
				result.idsSchueler.add(elem);
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: LehrerUnterrichtCreateRequest): string {
		let result = '{';
		result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		result += '"idFach" : ' + obj.idFach.toString() + ',';
		result += '"idKurs" : ' + ((obj.idKurs === null) ? 'null' : obj.idKurs.toString()) + ',';
		result += '"istKursunterricht" : ' + obj.istKursunterricht.toString() + ',';
		result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		result += '"wochenstunden" : ' + obj.wochenstunden.toString() + ',';
		result += '"idsSchueler" : [ ';
		for (let i = 0; i < obj.idsSchueler.size(); i++) {
			const elem = obj.idsSchueler.get(i);
			result += elem.toString();
			if (i < obj.idsSchueler.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<LehrerUnterrichtCreateRequest>): string {
		let result = '{';
		if (obj.idLehrer !== undefined) {
			result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		}
		if (obj.idFach !== undefined) {
			result += '"idFach" : ' + obj.idFach.toString() + ',';
		}
		if (obj.idKurs !== undefined) {
			result += '"idKurs" : ' + ((obj.idKurs === null) ? 'null' : obj.idKurs.toString()) + ',';
		}
		if (obj.istKursunterricht !== undefined) {
			result += '"istKursunterricht" : ' + obj.istKursunterricht.toString() + ',';
		}
		if (obj.kursart !== undefined) {
			result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		}
		if (obj.wochenstunden !== undefined) {
			result += '"wochenstunden" : ' + obj.wochenstunden.toString() + ',';
		}
		if (obj.idsSchueler !== undefined) {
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

}

export function cast_de_svws_nrw_core_data_lehrer_LehrerUnterrichtCreateRequest(obj: unknown): LehrerUnterrichtCreateRequest {
	return obj as LehrerUnterrichtCreateRequest;
}
