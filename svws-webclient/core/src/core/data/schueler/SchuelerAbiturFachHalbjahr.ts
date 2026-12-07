import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class SchuelerAbiturFachHalbjahr extends JavaObject {

	/**
	 * Das Kürzel des Halbjahres (EF.1 bis Q2.2), am Weiterbildungskolleg für das erste bis sechste Semester.
	 */
	public halbjahr: string | null = null;

	/**
	 * Die Art der Belegung (M: mündlich, S: schriftlich).
	 */
	public belegungsart: string | null = null;

	/**
	 * Die Notenpunkte von 00 bis 15 oder AT (Attest).
	 */
	public notenpunkte: string | null = null;

	/**
	 * Die Wochenstunden (nur Qualifikationsphase).
	 */
	public wochenstunden: number | null = null;

	/**
	 * Die Markierung für Block I (+: gewertet, -: nicht gewertet, /: nicht auf dem Zeugnis; nur Qualifikationsphase).
	 */
	public markierung: string | null = null;


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.schueler.SchuelerAbiturFachHalbjahr';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.schueler.SchuelerAbiturFachHalbjahr'].includes(name);
	}

	public static readonly class = new Class<SchuelerAbiturFachHalbjahr>('de.svws_nrw.core.data.schueler.SchuelerAbiturFachHalbjahr');

	public static transpilerFromJSON(json: string): SchuelerAbiturFachHalbjahr {
		const obj = JSON.parse(json) as Partial<SchuelerAbiturFachHalbjahr>;
		const result = new SchuelerAbiturFachHalbjahr();
		result.halbjahr = (obj.halbjahr === undefined) ? null : obj.halbjahr === null ? null : obj.halbjahr;
		result.belegungsart = (obj.belegungsart === undefined) ? null : obj.belegungsart === null ? null : obj.belegungsart;
		result.notenpunkte = (obj.notenpunkte === undefined) ? null : obj.notenpunkte === null ? null : obj.notenpunkte;
		result.wochenstunden = (obj.wochenstunden === undefined) ? null : obj.wochenstunden === null ? null : obj.wochenstunden;
		result.markierung = (obj.markierung === undefined) ? null : obj.markierung === null ? null : obj.markierung;
		return result;
	}

	public static transpilerToJSON(obj: SchuelerAbiturFachHalbjahr): string {
		let result = '{';
		result += '"halbjahr" : ' + ((obj.halbjahr === null) ? 'null' : JSON.stringify(obj.halbjahr)) + ',';
		result += '"belegungsart" : ' + ((obj.belegungsart === null) ? 'null' : JSON.stringify(obj.belegungsart)) + ',';
		result += '"notenpunkte" : ' + ((obj.notenpunkte === null) ? 'null' : JSON.stringify(obj.notenpunkte)) + ',';
		result += '"wochenstunden" : ' + ((obj.wochenstunden === null) ? 'null' : obj.wochenstunden.toString()) + ',';
		result += '"markierung" : ' + ((obj.markierung === null) ? 'null' : JSON.stringify(obj.markierung)) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuelerAbiturFachHalbjahr>): string {
		let result = '{';
		if (obj.halbjahr !== undefined) {
			result += '"halbjahr" : ' + ((obj.halbjahr === null) ? 'null' : JSON.stringify(obj.halbjahr)) + ',';
		}
		if (obj.belegungsart !== undefined) {
			result += '"belegungsart" : ' + ((obj.belegungsart === null) ? 'null' : JSON.stringify(obj.belegungsart)) + ',';
		}
		if (obj.notenpunkte !== undefined) {
			result += '"notenpunkte" : ' + ((obj.notenpunkte === null) ? 'null' : JSON.stringify(obj.notenpunkte)) + ',';
		}
		if (obj.wochenstunden !== undefined) {
			result += '"wochenstunden" : ' + ((obj.wochenstunden === null) ? 'null' : obj.wochenstunden.toString()) + ',';
		}
		if (obj.markierung !== undefined) {
			result += '"markierung" : ' + ((obj.markierung === null) ? 'null' : JSON.stringify(obj.markierung)) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_schueler_SchuelerAbiturFachHalbjahr(obj: unknown): SchuelerAbiturFachHalbjahr {
	return obj as SchuelerAbiturFachHalbjahr;
}
