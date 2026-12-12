import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class LehrerUnterrichtDeleteResponse extends JavaObject {

	/**
	 * Die IDs der Leistungsdaten des Unterrichts, welche entfernt werden bzw. wurden.
	 */
	public idsLeistungsdaten: List<number> = new ArrayList<number>();

	/**
	 *  Die IDs der Schüler, bei denen in den Leistungsdaten des Unterrichts bereits Daten erfasst sind (Note, Quartalsnote, Note des
	 *  Berufsabschlusses, benotete Teilleistungen, fachbezogene Bemerkungen, Mahnung oder Fehlstunden). Ist die Liste nicht leer, so
	 *  kann der Unterricht nicht entfernt werden.
	 */
	public idsSchuelerMitNoten: List<number> = new ArrayList<number>();

	/**
	 * Gibt an, ob mit dem Unterricht auch der Kurs entfernt wird bzw. wurde.
	 */
	public istKursEntfernt: boolean = false;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteResponse';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteResponse'].includes(name);
	}

	public static readonly class = new Class<LehrerUnterrichtDeleteResponse>('de.svws_nrw.core.data.lehrer.LehrerUnterrichtDeleteResponse');

	public static transpilerFromJSON(json: string): LehrerUnterrichtDeleteResponse {
		const obj = JSON.parse(json) as Partial<LehrerUnterrichtDeleteResponse>;
		const result = new LehrerUnterrichtDeleteResponse();
		if (obj.idsLeistungsdaten !== undefined) {
			for (const elem of obj.idsLeistungsdaten) {
				result.idsLeistungsdaten.add(elem);
			}
		}
		if (obj.idsSchuelerMitNoten !== undefined) {
			for (const elem of obj.idsSchuelerMitNoten) {
				result.idsSchuelerMitNoten.add(elem);
			}
		}
		if (obj.istKursEntfernt === undefined)
			throw new Error('invalid json format, missing attribute istKursEntfernt');
		result.istKursEntfernt = obj.istKursEntfernt;
		return result;
	}

	public static transpilerToJSON(obj: LehrerUnterrichtDeleteResponse): string {
		let result = '{';
		result += '"idsLeistungsdaten" : [ ';
		for (let i = 0; i < obj.idsLeistungsdaten.size(); i++) {
			const elem = obj.idsLeistungsdaten.get(i);
			result += elem.toString();
			if (i < obj.idsLeistungsdaten.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"idsSchuelerMitNoten" : [ ';
		for (let i = 0; i < obj.idsSchuelerMitNoten.size(); i++) {
			const elem = obj.idsSchuelerMitNoten.get(i);
			result += elem.toString();
			if (i < obj.idsSchuelerMitNoten.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"istKursEntfernt" : ' + obj.istKursEntfernt.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<LehrerUnterrichtDeleteResponse>): string {
		let result = '{';
		if (obj.idsLeistungsdaten !== undefined) {
			result += '"idsLeistungsdaten" : [ ';
			for (let i = 0; i < obj.idsLeistungsdaten.size(); i++) {
				const elem = obj.idsLeistungsdaten.get(i);
				result += elem.toString();
				if (i < obj.idsLeistungsdaten.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.idsSchuelerMitNoten !== undefined) {
			result += '"idsSchuelerMitNoten" : [ ';
			for (let i = 0; i < obj.idsSchuelerMitNoten.size(); i++) {
				const elem = obj.idsSchuelerMitNoten.get(i);
				result += elem.toString();
				if (i < obj.idsSchuelerMitNoten.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.istKursEntfernt !== undefined) {
			result += '"istKursEntfernt" : ' + obj.istKursEntfernt.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_lehrer_LehrerUnterrichtDeleteResponse(obj: unknown): LehrerUnterrichtDeleteResponse {
	return obj as LehrerUnterrichtDeleteResponse;
}
