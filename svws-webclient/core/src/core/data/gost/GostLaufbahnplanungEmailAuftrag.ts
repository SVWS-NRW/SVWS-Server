import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class GostLaufbahnplanungEmailAuftrag extends JavaObject {

	/**
	 * Die IDs der Schüler, die ihre Laufbahnplanungs-Datei erhalten.
	 */
	public idsSchueler: List<number> = new ArrayList<number>();

	/**
	 * Der Betreff der E-Mail.
	 */
	public betreff: string = "";

	/**
	 * Der Text der E-Mail als reiner Text.
	 */
	public text: string = "";


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.gost.GostLaufbahnplanungEmailAuftrag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.gost.GostLaufbahnplanungEmailAuftrag'].includes(name);
	}

	public static readonly class = new Class<GostLaufbahnplanungEmailAuftrag>('de.svws_nrw.core.data.gost.GostLaufbahnplanungEmailAuftrag');

	public static transpilerFromJSON(json: string): GostLaufbahnplanungEmailAuftrag {
		const obj = JSON.parse(json) as Partial<GostLaufbahnplanungEmailAuftrag>;
		const result = new GostLaufbahnplanungEmailAuftrag();
		if (obj.idsSchueler !== undefined) {
			for (const elem of obj.idsSchueler) {
				result.idsSchueler.add(elem);
			}
		}
		if (obj.betreff === undefined)
			throw new Error('invalid json format, missing attribute betreff');
		result.betreff = obj.betreff;
		if (obj.text === undefined)
			throw new Error('invalid json format, missing attribute text');
		result.text = obj.text;
		return result;
	}

	public static transpilerToJSON(obj: GostLaufbahnplanungEmailAuftrag): string {
		let result = '{';
		result += '"idsSchueler" : [ ';
		for (let i = 0; i < obj.idsSchueler.size(); i++) {
			const elem = obj.idsSchueler.get(i);
			result += elem.toString();
			if (i < obj.idsSchueler.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"betreff" : ' + JSON.stringify(obj.betreff) + ',';
		result += '"text" : ' + JSON.stringify(obj.text) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<GostLaufbahnplanungEmailAuftrag>): string {
		let result = '{';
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
		if (obj.betreff !== undefined) {
			result += '"betreff" : ' + JSON.stringify(obj.betreff) + ',';
		}
		if (obj.text !== undefined) {
			result += '"text" : ' + JSON.stringify(obj.text) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_gost_GostLaufbahnplanungEmailAuftrag(obj: unknown): GostLaufbahnplanungEmailAuftrag {
	return obj as GostLaufbahnplanungEmailAuftrag;
}
