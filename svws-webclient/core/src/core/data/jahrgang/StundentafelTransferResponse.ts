import { JavaObject } from '../../../java/lang/JavaObject';
import { SchuelerLeistungsdaten } from '../../../asd/data/schueler/SchuelerLeistungsdaten';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class StundentafelTransferResponse extends JavaObject {

	/**
	 * Die IDs der Schüler der Klassen mit einem Lernabschnitt (Wechselnummer 0) im Schuljahresabschnitt.
	 */
	public idsSchueler: List<number> = new ArrayList<number>();

	/**
	 * Die IDs der Schüler, bei denen mindestens ein Fach übersprungen wurde, weil sie es bereits in den Leistungsdaten haben.
	 */
	public idsSchuelerFachVorhanden: List<number> = new ArrayList<number>();

	/**
	 * Die angelegten Leistungsdaten.
	 */
	public leistungsdaten: List<SchuelerLeistungsdaten> = new ArrayList<SchuelerLeistungsdaten>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.jahrgang.StundentafelTransferResponse';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.jahrgang.StundentafelTransferResponse'].includes(name);
	}

	public static readonly class = new Class<StundentafelTransferResponse>('de.svws_nrw.core.data.jahrgang.StundentafelTransferResponse');

	public static transpilerFromJSON(json: string): StundentafelTransferResponse {
		const obj = JSON.parse(json) as Partial<StundentafelTransferResponse>;
		const result = new StundentafelTransferResponse();
		if (obj.idsSchueler !== undefined) {
			for (const elem of obj.idsSchueler) {
				result.idsSchueler.add(elem);
			}
		}
		if (obj.idsSchuelerFachVorhanden !== undefined) {
			for (const elem of obj.idsSchuelerFachVorhanden) {
				result.idsSchuelerFachVorhanden.add(elem);
			}
		}
		if (obj.leistungsdaten !== undefined) {
			for (const elem of obj.leistungsdaten) {
				result.leistungsdaten.add(SchuelerLeistungsdaten.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: StundentafelTransferResponse): string {
		let result = '{';
		result += '"idsSchueler" : [ ';
		for (let i = 0; i < obj.idsSchueler.size(); i++) {
			const elem = obj.idsSchueler.get(i);
			result += elem.toString();
			if (i < obj.idsSchueler.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"idsSchuelerFachVorhanden" : [ ';
		for (let i = 0; i < obj.idsSchuelerFachVorhanden.size(); i++) {
			const elem = obj.idsSchuelerFachVorhanden.get(i);
			result += elem.toString();
			if (i < obj.idsSchuelerFachVorhanden.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"leistungsdaten" : [ ';
		for (let i = 0; i < obj.leistungsdaten.size(); i++) {
			const elem = obj.leistungsdaten.get(i);
			result += SchuelerLeistungsdaten.transpilerToJSON(elem);
			if (i < obj.leistungsdaten.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<StundentafelTransferResponse>): string {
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
		if (obj.idsSchuelerFachVorhanden !== undefined) {
			result += '"idsSchuelerFachVorhanden" : [ ';
			for (let i = 0; i < obj.idsSchuelerFachVorhanden.size(); i++) {
				const elem = obj.idsSchuelerFachVorhanden.get(i);
				result += elem.toString();
				if (i < obj.idsSchuelerFachVorhanden.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.leistungsdaten !== undefined) {
			result += '"leistungsdaten" : [ ';
			for (let i = 0; i < obj.leistungsdaten.size(); i++) {
				const elem = obj.leistungsdaten.get(i);
				result += SchuelerLeistungsdaten.transpilerToJSON(elem);
				if (i < obj.leistungsdaten.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_jahrgang_StundentafelTransferResponse(obj: unknown): StundentafelTransferResponse {
	return obj as StundentafelTransferResponse;
}
