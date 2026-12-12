import { JavaObject } from '../../../java/lang/JavaObject';
import { SchuelerLeistungsdaten } from '../../../asd/data/schueler/SchuelerLeistungsdaten';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class LehrerUnterrichtCreateResponse extends JavaObject {

	/**
	 * Die IDs der Schüler, für die Leistungsdaten angelegt werden bzw. bei einer Prüfung angelegt würden.
	 */
	public idsSchuelerAnzulegen: List<number> = new ArrayList<number>();

	/**
	 *  Die IDs der Schüler, die bereits Leistungsdaten zu diesem Unterricht haben und daher übersprungen werden: bei Kursunterricht
	 *  zu dem Kurs, bei Klassenunterricht in dem Fach ohne Kurs mit der gleichen allgemeinen Kursart.
	 */
	public idsSchuelerVorhanden: List<number> = new ArrayList<number>();

	/**
	 *  Die IDs der Schüler, die das Fach bereits so belegt haben, dass der Unterricht nicht zusätzlich angelegt werden kann, und
	 *  daher übersprungen werden: mit der gleichen allgemeinen Kursart (z.B. GK oder DK) oder in der gymnasialen Oberstufe mit
	 *  einer Kursart der Laufbahn, wenn auch der Unterricht eine solche Kursart hat.
	 */
	public idsSchuelerFachBelegt: List<number> = new ArrayList<number>();

	/**
	 *  Die IDs der Schüler aus {@link #idsSchuelerAnzulegen}, die das Fach bereits belegt haben, bei denen der Unterricht aber
	 *  zusätzlich angelegt werden kann, z.B. mit einer anderen Kursart oder einer Kursart ohne allgemeine Kursart wie AG (Hinweis).
	 */
	public idsSchuelerFachBelegtHinweis: List<number> = new ArrayList<number>();

	/**
	 * Die IDs der Schüler ohne Lernabschnitt (Wechselnummer 0) im Schuljahresabschnitt, die daher übersprungen werden.
	 */
	public idsSchuelerOhneLernabschnitt: List<number> = new ArrayList<number>();

	/**
	 * Die angelegten Leistungsdaten (bei einer Prüfung leer).
	 */
	public leistungsdaten: List<SchuelerLeistungsdaten> = new ArrayList<SchuelerLeistungsdaten>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateResponse';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateResponse'].includes(name);
	}

	public static readonly class = new Class<LehrerUnterrichtCreateResponse>('de.svws_nrw.core.data.lehrer.LehrerUnterrichtCreateResponse');

	public static transpilerFromJSON(json: string): LehrerUnterrichtCreateResponse {
		const obj = JSON.parse(json) as Partial<LehrerUnterrichtCreateResponse>;
		const result = new LehrerUnterrichtCreateResponse();
		if (obj.idsSchuelerAnzulegen !== undefined) {
			for (const elem of obj.idsSchuelerAnzulegen) {
				result.idsSchuelerAnzulegen.add(elem);
			}
		}
		if (obj.idsSchuelerVorhanden !== undefined) {
			for (const elem of obj.idsSchuelerVorhanden) {
				result.idsSchuelerVorhanden.add(elem);
			}
		}
		if (obj.idsSchuelerFachBelegt !== undefined) {
			for (const elem of obj.idsSchuelerFachBelegt) {
				result.idsSchuelerFachBelegt.add(elem);
			}
		}
		if (obj.idsSchuelerFachBelegtHinweis !== undefined) {
			for (const elem of obj.idsSchuelerFachBelegtHinweis) {
				result.idsSchuelerFachBelegtHinweis.add(elem);
			}
		}
		if (obj.idsSchuelerOhneLernabschnitt !== undefined) {
			for (const elem of obj.idsSchuelerOhneLernabschnitt) {
				result.idsSchuelerOhneLernabschnitt.add(elem);
			}
		}
		if (obj.leistungsdaten !== undefined) {
			for (const elem of obj.leistungsdaten) {
				result.leistungsdaten.add(SchuelerLeistungsdaten.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: LehrerUnterrichtCreateResponse): string {
		let result = '{';
		result += '"idsSchuelerAnzulegen" : [ ';
		for (let i = 0; i < obj.idsSchuelerAnzulegen.size(); i++) {
			const elem = obj.idsSchuelerAnzulegen.get(i);
			result += elem.toString();
			if (i < obj.idsSchuelerAnzulegen.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"idsSchuelerVorhanden" : [ ';
		for (let i = 0; i < obj.idsSchuelerVorhanden.size(); i++) {
			const elem = obj.idsSchuelerVorhanden.get(i);
			result += elem.toString();
			if (i < obj.idsSchuelerVorhanden.size() - 1)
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
		result += '"idsSchuelerFachBelegtHinweis" : [ ';
		for (let i = 0; i < obj.idsSchuelerFachBelegtHinweis.size(); i++) {
			const elem = obj.idsSchuelerFachBelegtHinweis.get(i);
			result += elem.toString();
			if (i < obj.idsSchuelerFachBelegtHinweis.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"idsSchuelerOhneLernabschnitt" : [ ';
		for (let i = 0; i < obj.idsSchuelerOhneLernabschnitt.size(); i++) {
			const elem = obj.idsSchuelerOhneLernabschnitt.get(i);
			result += elem.toString();
			if (i < obj.idsSchuelerOhneLernabschnitt.size() - 1)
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

	public static transpilerToJSONPatch(obj: Partial<LehrerUnterrichtCreateResponse>): string {
		let result = '{';
		if (obj.idsSchuelerAnzulegen !== undefined) {
			result += '"idsSchuelerAnzulegen" : [ ';
			for (let i = 0; i < obj.idsSchuelerAnzulegen.size(); i++) {
				const elem = obj.idsSchuelerAnzulegen.get(i);
				result += elem.toString();
				if (i < obj.idsSchuelerAnzulegen.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.idsSchuelerVorhanden !== undefined) {
			result += '"idsSchuelerVorhanden" : [ ';
			for (let i = 0; i < obj.idsSchuelerVorhanden.size(); i++) {
				const elem = obj.idsSchuelerVorhanden.get(i);
				result += elem.toString();
				if (i < obj.idsSchuelerVorhanden.size() - 1)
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
		if (obj.idsSchuelerFachBelegtHinweis !== undefined) {
			result += '"idsSchuelerFachBelegtHinweis" : [ ';
			for (let i = 0; i < obj.idsSchuelerFachBelegtHinweis.size(); i++) {
				const elem = obj.idsSchuelerFachBelegtHinweis.get(i);
				result += elem.toString();
				if (i < obj.idsSchuelerFachBelegtHinweis.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.idsSchuelerOhneLernabschnitt !== undefined) {
			result += '"idsSchuelerOhneLernabschnitt" : [ ';
			for (let i = 0; i < obj.idsSchuelerOhneLernabschnitt.size(); i++) {
				const elem = obj.idsSchuelerOhneLernabschnitt.get(i);
				result += elem.toString();
				if (i < obj.idsSchuelerOhneLernabschnitt.size() - 1)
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

export function cast_de_svws_nrw_core_data_lehrer_LehrerUnterrichtCreateResponse(obj: unknown): LehrerUnterrichtCreateResponse {
	return obj as LehrerUnterrichtCreateResponse;
}
