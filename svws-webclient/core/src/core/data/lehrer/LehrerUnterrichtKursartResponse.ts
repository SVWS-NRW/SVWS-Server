import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class LehrerUnterrichtKursartResponse extends JavaObject {

	/**
	 * Die IDs der Schüler, bei denen die Kursart geändert wird bzw. wurde.
	 */
	public idsSchuelerGeaendert: List<number> = new ArrayList<number>();

	/**
	 *  Die IDs der Schüler, die übersprungen werden bzw. wurden, da sie das Fach bereits in anderen Leistungsdaten mit der neuen Kursart
	 *  oder der gleichen allgemeinen Kursart belegt haben. Sie behalten die bisherige Kursart.
	 */
	public idsSchuelerFachBelegt: List<number> = new ArrayList<number>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartResponse';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartResponse'].includes(name);
	}

	public static readonly class = new Class<LehrerUnterrichtKursartResponse>('de.svws_nrw.core.data.lehrer.LehrerUnterrichtKursartResponse');

	public static transpilerFromJSON(json: string): LehrerUnterrichtKursartResponse {
		const obj = JSON.parse(json) as Partial<LehrerUnterrichtKursartResponse>;
		const result = new LehrerUnterrichtKursartResponse();
		if (obj.idsSchuelerGeaendert !== undefined) {
			for (const elem of obj.idsSchuelerGeaendert) {
				result.idsSchuelerGeaendert.add(elem);
			}
		}
		if (obj.idsSchuelerFachBelegt !== undefined) {
			for (const elem of obj.idsSchuelerFachBelegt) {
				result.idsSchuelerFachBelegt.add(elem);
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: LehrerUnterrichtKursartResponse): string {
		let result = '{';
		result += '"idsSchuelerGeaendert" : [ ';
		for (let i = 0; i < obj.idsSchuelerGeaendert.size(); i++) {
			const elem = obj.idsSchuelerGeaendert.get(i);
			result += elem.toString();
			if (i < obj.idsSchuelerGeaendert.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"idsSchuelerFachBelegt" : [ ';
		for (let i = 0; i < obj.idsSchuelerFachBelegt.size(); i++) {
			const elem = obj.idsSchuelerFachBelegt.get(i);
			result += elem.toString();
			if (i < obj.idsSchuelerFachBelegt.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<LehrerUnterrichtKursartResponse>): string {
		let result = '{';
		if (obj.idsSchuelerGeaendert !== undefined) {
			result += '"idsSchuelerGeaendert" : [ ';
			for (let i = 0; i < obj.idsSchuelerGeaendert.size(); i++) {
				const elem = obj.idsSchuelerGeaendert.get(i);
				result += elem.toString();
				if (i < obj.idsSchuelerGeaendert.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.idsSchuelerFachBelegt !== undefined) {
			result += '"idsSchuelerFachBelegt" : [ ';
			for (let i = 0; i < obj.idsSchuelerFachBelegt.size(); i++) {
				const elem = obj.idsSchuelerFachBelegt.get(i);
				result += elem.toString();
				if (i < obj.idsSchuelerFachBelegt.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_lehrer_LehrerUnterrichtKursartResponse(obj: unknown): LehrerUnterrichtKursartResponse {
	return obj as LehrerUnterrichtKursartResponse;
}
