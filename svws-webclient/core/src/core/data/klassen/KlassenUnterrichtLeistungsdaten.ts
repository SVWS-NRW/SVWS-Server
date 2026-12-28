import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class KlassenUnterrichtLeistungsdaten extends JavaObject {

	/**
	 * Die ID der Leistungsdaten.
	 */
	public id: number = -1;

	/**
	 * Die ID des Schülers.
	 */
	public idSchueler: number = -1;

	/**
	 * Die ID des Faches.
	 */
	public idFach: number = -1;

	/**
	 * Die ID des Kurses oder null bei Klassenunterricht.
	 */
	public idKurs: number | null = null;

	/**
	 * Das Kürzel der Kursart oder null.
	 */
	public kursart: string | null = null;

	/**
	 * Das Kürzel der allgemeinen Kursart oder null.
	 */
	public kursartAllg: string | null = null;

	/**
	 * Die ID der Lehrkraft oder null, wenn keine eingetragen ist.
	 */
	public idLehrer: number | null = null;

	/**
	 * Die Wochenstunden.
	 */
	public wochenstunden: number = 0;

	/**
	 * Die ID der Zusatzkraft oder null, wenn keine eingetragen ist.
	 */
	public idZusatzkraft: number | null = null;

	/**
	 * Die Wochenstunden der Zusatzkraft.
	 */
	public wochenstundenZusatzkraft: number = 0;

	/**
	 * Gibt an, ob das Fach epochal unterrichtet wird.
	 */
	public istEpochal: boolean = false;

	/**
	 * Die Gewichtung für den allgemeinbildenden Teil.
	 */
	public gewichtungAllgemeinbildend: number = 1;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.klassen.KlassenUnterrichtLeistungsdaten';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.klassen.KlassenUnterrichtLeistungsdaten'].includes(name);
	}

	public static readonly class = new Class<KlassenUnterrichtLeistungsdaten>('de.svws_nrw.core.data.klassen.KlassenUnterrichtLeistungsdaten');

	public static transpilerFromJSON(json: string): KlassenUnterrichtLeistungsdaten {
		const obj = JSON.parse(json) as Partial<KlassenUnterrichtLeistungsdaten>;
		const result = new KlassenUnterrichtLeistungsdaten();
		if (obj.id === undefined)
			throw new Error('invalid json format, missing attribute id');
		result.id = obj.id;
		if (obj.idSchueler === undefined)
			throw new Error('invalid json format, missing attribute idSchueler');
		result.idSchueler = obj.idSchueler;
		if (obj.idFach === undefined)
			throw new Error('invalid json format, missing attribute idFach');
		result.idFach = obj.idFach;
		result.idKurs = (obj.idKurs === undefined) ? null : obj.idKurs === null ? null : obj.idKurs;
		result.kursart = (obj.kursart === undefined) ? null : obj.kursart === null ? null : obj.kursart;
		result.kursartAllg = (obj.kursartAllg === undefined) ? null : obj.kursartAllg === null ? null : obj.kursartAllg;
		result.idLehrer = (obj.idLehrer === undefined) ? null : obj.idLehrer === null ? null : obj.idLehrer;
		if (obj.wochenstunden === undefined)
			throw new Error('invalid json format, missing attribute wochenstunden');
		result.wochenstunden = obj.wochenstunden;
		result.idZusatzkraft = (obj.idZusatzkraft === undefined) ? null : obj.idZusatzkraft === null ? null : obj.idZusatzkraft;
		if (obj.wochenstundenZusatzkraft === undefined)
			throw new Error('invalid json format, missing attribute wochenstundenZusatzkraft');
		result.wochenstundenZusatzkraft = obj.wochenstundenZusatzkraft;
		if (obj.istEpochal === undefined)
			throw new Error('invalid json format, missing attribute istEpochal');
		result.istEpochal = obj.istEpochal;
		if (obj.gewichtungAllgemeinbildend === undefined)
			throw new Error('invalid json format, missing attribute gewichtungAllgemeinbildend');
		result.gewichtungAllgemeinbildend = obj.gewichtungAllgemeinbildend;
		return result;
	}

	public static transpilerToJSON(obj: KlassenUnterrichtLeistungsdaten): string {
		let result = '{';
		result += '"id" : ' + obj.id.toString() + ',';
		result += '"idSchueler" : ' + obj.idSchueler.toString() + ',';
		result += '"idFach" : ' + obj.idFach.toString() + ',';
		result += '"idKurs" : ' + ((obj.idKurs === null) ? 'null' : obj.idKurs.toString()) + ',';
		result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		result += '"kursartAllg" : ' + ((obj.kursartAllg === null) ? 'null' : JSON.stringify(obj.kursartAllg)) + ',';
		result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		result += '"wochenstunden" : ' + obj.wochenstunden.toString() + ',';
		result += '"idZusatzkraft" : ' + ((obj.idZusatzkraft === null) ? 'null' : obj.idZusatzkraft.toString()) + ',';
		result += '"wochenstundenZusatzkraft" : ' + obj.wochenstundenZusatzkraft.toString() + ',';
		result += '"istEpochal" : ' + obj.istEpochal.toString() + ',';
		result += '"gewichtungAllgemeinbildend" : ' + obj.gewichtungAllgemeinbildend.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<KlassenUnterrichtLeistungsdaten>): string {
		let result = '{';
		if (obj.id !== undefined) {
			result += '"id" : ' + obj.id.toString() + ',';
		}
		if (obj.idSchueler !== undefined) {
			result += '"idSchueler" : ' + obj.idSchueler.toString() + ',';
		}
		if (obj.idFach !== undefined) {
			result += '"idFach" : ' + obj.idFach.toString() + ',';
		}
		if (obj.idKurs !== undefined) {
			result += '"idKurs" : ' + ((obj.idKurs === null) ? 'null' : obj.idKurs.toString()) + ',';
		}
		if (obj.kursart !== undefined) {
			result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		}
		if (obj.kursartAllg !== undefined) {
			result += '"kursartAllg" : ' + ((obj.kursartAllg === null) ? 'null' : JSON.stringify(obj.kursartAllg)) + ',';
		}
		if (obj.idLehrer !== undefined) {
			result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		}
		if (obj.wochenstunden !== undefined) {
			result += '"wochenstunden" : ' + obj.wochenstunden.toString() + ',';
		}
		if (obj.idZusatzkraft !== undefined) {
			result += '"idZusatzkraft" : ' + ((obj.idZusatzkraft === null) ? 'null' : obj.idZusatzkraft.toString()) + ',';
		}
		if (obj.wochenstundenZusatzkraft !== undefined) {
			result += '"wochenstundenZusatzkraft" : ' + obj.wochenstundenZusatzkraft.toString() + ',';
		}
		if (obj.istEpochal !== undefined) {
			result += '"istEpochal" : ' + obj.istEpochal.toString() + ',';
		}
		if (obj.gewichtungAllgemeinbildend !== undefined) {
			result += '"gewichtungAllgemeinbildend" : ' + obj.gewichtungAllgemeinbildend.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_klassen_KlassenUnterrichtLeistungsdaten(obj: unknown): KlassenUnterrichtLeistungsdaten {
	return obj as KlassenUnterrichtLeistungsdaten;
}
