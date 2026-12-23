import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class StundentafelFach extends JavaObject {

	/**
	 * Die ID des Faches in der Stundentafel.
	 */
	public id: number = -1;

	/**
	 * Die ID der Stundentafel.
	 */
	public idStundentafel: number = -1;

	/**
	 * Die ID des Faches.
	 */
	public idFach: number = -1;

	/**
	 * Das Kürzel der allgemeinen Kursart (z. B. GK, LK oder auch E und G) oder null.
	 */
	public kursartAllg: string | null = null;

	/**
	 * Die Wochenstunden des Faches.
	 */
	public wochenstunden: number = 0;

	/**
	 * Die ID der Lehrkraft, die als Fachlehrer eingetragen wird, oder null.
	 */
	public idLehrer: number | null = null;

	/**
	 * Gibt an, ob das Fach epochal unterrichtet wird.
	 */
	public istEpochal: boolean = false;

	/**
	 * Die Gewichtung für den allgemeinbildenden Teil (nur bei den Schulformen BK, SB und HI).
	 */
	public gewichtungAllgemeinbildend: number = 1;

	/**
	 * Gibt an, ob das Fach sichtbar ist. Nicht sichtbare Fächer werden nicht in die Leistungsdaten übernommen.
	 */
	public istSichtbar: boolean = true;

	/**
	 * Die Sortierung des Faches in der Stundentafel.
	 */
	public sortierung: number = 32000;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.jahrgang.StundentafelFach';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.jahrgang.StundentafelFach'].includes(name);
	}

	public static readonly class = new Class<StundentafelFach>('de.svws_nrw.core.data.jahrgang.StundentafelFach');

	public static transpilerFromJSON(json: string): StundentafelFach {
		const obj = JSON.parse(json) as Partial<StundentafelFach>;
		const result = new StundentafelFach();
		if (obj.id === undefined)
			throw new Error('invalid json format, missing attribute id');
		result.id = obj.id;
		if (obj.idStundentafel === undefined)
			throw new Error('invalid json format, missing attribute idStundentafel');
		result.idStundentafel = obj.idStundentafel;
		if (obj.idFach === undefined)
			throw new Error('invalid json format, missing attribute idFach');
		result.idFach = obj.idFach;
		result.kursartAllg = (obj.kursartAllg === undefined) ? null : obj.kursartAllg === null ? null : obj.kursartAllg;
		if (obj.wochenstunden === undefined)
			throw new Error('invalid json format, missing attribute wochenstunden');
		result.wochenstunden = obj.wochenstunden;
		result.idLehrer = (obj.idLehrer === undefined) ? null : obj.idLehrer === null ? null : obj.idLehrer;
		if (obj.istEpochal === undefined)
			throw new Error('invalid json format, missing attribute istEpochal');
		result.istEpochal = obj.istEpochal;
		if (obj.gewichtungAllgemeinbildend === undefined)
			throw new Error('invalid json format, missing attribute gewichtungAllgemeinbildend');
		result.gewichtungAllgemeinbildend = obj.gewichtungAllgemeinbildend;
		if (obj.istSichtbar === undefined)
			throw new Error('invalid json format, missing attribute istSichtbar');
		result.istSichtbar = obj.istSichtbar;
		if (obj.sortierung === undefined)
			throw new Error('invalid json format, missing attribute sortierung');
		result.sortierung = obj.sortierung;
		return result;
	}

	public static transpilerToJSON(obj: StundentafelFach): string {
		let result = '{';
		result += '"id" : ' + obj.id.toString() + ',';
		result += '"idStundentafel" : ' + obj.idStundentafel.toString() + ',';
		result += '"idFach" : ' + obj.idFach.toString() + ',';
		result += '"kursartAllg" : ' + ((obj.kursartAllg === null) ? 'null' : JSON.stringify(obj.kursartAllg)) + ',';
		result += '"wochenstunden" : ' + obj.wochenstunden.toString() + ',';
		result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		result += '"istEpochal" : ' + obj.istEpochal.toString() + ',';
		result += '"gewichtungAllgemeinbildend" : ' + obj.gewichtungAllgemeinbildend.toString() + ',';
		result += '"istSichtbar" : ' + obj.istSichtbar.toString() + ',';
		result += '"sortierung" : ' + obj.sortierung.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<StundentafelFach>): string {
		let result = '{';
		if (obj.id !== undefined) {
			result += '"id" : ' + obj.id.toString() + ',';
		}
		if (obj.idStundentafel !== undefined) {
			result += '"idStundentafel" : ' + obj.idStundentafel.toString() + ',';
		}
		if (obj.idFach !== undefined) {
			result += '"idFach" : ' + obj.idFach.toString() + ',';
		}
		if (obj.kursartAllg !== undefined) {
			result += '"kursartAllg" : ' + ((obj.kursartAllg === null) ? 'null' : JSON.stringify(obj.kursartAllg)) + ',';
		}
		if (obj.wochenstunden !== undefined) {
			result += '"wochenstunden" : ' + obj.wochenstunden.toString() + ',';
		}
		if (obj.idLehrer !== undefined) {
			result += '"idLehrer" : ' + ((obj.idLehrer === null) ? 'null' : obj.idLehrer.toString()) + ',';
		}
		if (obj.istEpochal !== undefined) {
			result += '"istEpochal" : ' + obj.istEpochal.toString() + ',';
		}
		if (obj.gewichtungAllgemeinbildend !== undefined) {
			result += '"gewichtungAllgemeinbildend" : ' + obj.gewichtungAllgemeinbildend.toString() + ',';
		}
		if (obj.istSichtbar !== undefined) {
			result += '"istSichtbar" : ' + obj.istSichtbar.toString() + ',';
		}
		if (obj.sortierung !== undefined) {
			result += '"sortierung" : ' + obj.sortierung.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_jahrgang_StundentafelFach(obj: unknown): StundentafelFach {
	return obj as StundentafelFach;
}
