import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class AbschlussFach extends JavaObject {

	/**
	 *  Das Kürzel, unter dem das Fach in der Abschlussberechnung gewertet wird. Dies ist in der Regel das Statistikkürzel. Das Fach des
	 *  Wahlpflichtunterrichts wird unabhängig von dem Fach als WP (Gesamtschule) bzw. WP1 (Realschule) angegeben, die Lernbereichsnoten
	 *  als LBNW und LBAL.
	 */
	public kuerzel: string = "";

	/**
	 * Das Kürzel, unter dem das Fach an der Schule geführt wird, oder null, wenn dies nicht bekannt ist
	 */
	public kuerzelSchule: string | null = null;

	/**
	 * Das Statistikkürzel des Faches oder null, wenn dies nicht bekannt ist
	 */
	public kuerzelStatistik: string | null = null;

	/**
	 * Die Bezeichnung des Faches
	 */
	public bezeichnung: string | null = null;

	/**
	 * Die Note, die in dem Fach erteilt wurde
	 */
	public note: number = -1;

	/**
	 * Gibt an, ob das Fach eine Fremdsprache ist oder nicht
	 */
	public istFremdsprache: boolean | null = false;

	/**
	 * Die Position der Fremdsprache in der Sprachenfolge des Schülers (z.B. 2 für die zweite Fremdsprache) oder null, wenn keine bekannt ist
	 */
	public positionSprachenfolge: number | null = null;

	/**
	 *  Die Kursart des Faches. An der Gesamtschule ist dies die Art der Leistungsdifferenzierung (E-Kurs, G-Kurs oder leer bei sonstigen
	 *  Kursen), an der Realschule das Kürzel der zulässigen Kursart (z.B. PUK oder WP1NT).
	 */
	public kursart: string | null = "";

	/**
	 * Gibt an, ob eine nicht ausreichende Leistung gemahnt wurde (§ 50 Abs. 4 SchulG) oder null, wenn dies nicht bekannt ist
	 */
	public istGemahnt: boolean | null = null;

	/**
	 * Die Note des Faches im Halbjahreszeugnis desselben Schuljahres oder null, wenn keine angegeben ist
	 */
	public noteHalbjahr: number | null = null;

	/**
	 * Gibt an, ob das Fach als Ausgleich genutzt wurde oder nicht.
	 */
	public ausgleich: boolean | null = false;

	/**
	 * Gibt an, ob in diesem Fach ein Defizit ausgeglichen wurde.
	 */
	public ausgeglichen: boolean | null = false;


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.abschluss.AbschlussFach';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.abschluss.AbschlussFach'].includes(name);
	}

	public static readonly class = new Class<AbschlussFach>('de.svws_nrw.core.data.abschluss.AbschlussFach');

	public static transpilerFromJSON(json: string): AbschlussFach {
		const obj = JSON.parse(json) as Partial<AbschlussFach>;
		const result = new AbschlussFach();
		if (obj.kuerzel === undefined)
			throw new Error('invalid json format, missing attribute kuerzel');
		result.kuerzel = obj.kuerzel;
		result.kuerzelSchule = (obj.kuerzelSchule === undefined) ? null : obj.kuerzelSchule === null ? null : obj.kuerzelSchule;
		result.kuerzelStatistik = (obj.kuerzelStatistik === undefined) ? null : obj.kuerzelStatistik === null ? null : obj.kuerzelStatistik;
		result.bezeichnung = (obj.bezeichnung === undefined) ? null : obj.bezeichnung === null ? null : obj.bezeichnung;
		if (obj.note === undefined)
			throw new Error('invalid json format, missing attribute note');
		result.note = obj.note;
		result.istFremdsprache = (obj.istFremdsprache === undefined) ? null : obj.istFremdsprache === null ? null : obj.istFremdsprache;
		result.positionSprachenfolge = (obj.positionSprachenfolge === undefined) ? null : obj.positionSprachenfolge === null ? null : obj.positionSprachenfolge;
		result.kursart = (obj.kursart === undefined) ? null : obj.kursart === null ? null : obj.kursart;
		result.istGemahnt = (obj.istGemahnt === undefined) ? null : obj.istGemahnt === null ? null : obj.istGemahnt;
		result.noteHalbjahr = (obj.noteHalbjahr === undefined) ? null : obj.noteHalbjahr === null ? null : obj.noteHalbjahr;
		result.ausgleich = (obj.ausgleich === undefined) ? null : obj.ausgleich === null ? null : obj.ausgleich;
		result.ausgeglichen = (obj.ausgeglichen === undefined) ? null : obj.ausgeglichen === null ? null : obj.ausgeglichen;
		return result;
	}

	public static transpilerToJSON(obj: AbschlussFach): string {
		let result = '{';
		result += '"kuerzel" : ' + JSON.stringify(obj.kuerzel) + ',';
		result += '"kuerzelSchule" : ' + ((obj.kuerzelSchule === null) ? 'null' : JSON.stringify(obj.kuerzelSchule)) + ',';
		result += '"kuerzelStatistik" : ' + ((obj.kuerzelStatistik === null) ? 'null' : JSON.stringify(obj.kuerzelStatistik)) + ',';
		result += '"bezeichnung" : ' + ((obj.bezeichnung === null) ? 'null' : JSON.stringify(obj.bezeichnung)) + ',';
		result += '"note" : ' + obj.note.toString() + ',';
		result += '"istFremdsprache" : ' + ((obj.istFremdsprache === null) ? 'null' : obj.istFremdsprache.toString()) + ',';
		result += '"positionSprachenfolge" : ' + ((obj.positionSprachenfolge === null) ? 'null' : obj.positionSprachenfolge.toString()) + ',';
		result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		result += '"istGemahnt" : ' + ((obj.istGemahnt === null) ? 'null' : obj.istGemahnt.toString()) + ',';
		result += '"noteHalbjahr" : ' + ((obj.noteHalbjahr === null) ? 'null' : obj.noteHalbjahr.toString()) + ',';
		result += '"ausgleich" : ' + ((obj.ausgleich === null) ? 'null' : obj.ausgleich.toString()) + ',';
		result += '"ausgeglichen" : ' + ((obj.ausgeglichen === null) ? 'null' : obj.ausgeglichen.toString()) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<AbschlussFach>): string {
		let result = '{';
		if (obj.kuerzel !== undefined) {
			result += '"kuerzel" : ' + JSON.stringify(obj.kuerzel) + ',';
		}
		if (obj.kuerzelSchule !== undefined) {
			result += '"kuerzelSchule" : ' + ((obj.kuerzelSchule === null) ? 'null' : JSON.stringify(obj.kuerzelSchule)) + ',';
		}
		if (obj.kuerzelStatistik !== undefined) {
			result += '"kuerzelStatistik" : ' + ((obj.kuerzelStatistik === null) ? 'null' : JSON.stringify(obj.kuerzelStatistik)) + ',';
		}
		if (obj.bezeichnung !== undefined) {
			result += '"bezeichnung" : ' + ((obj.bezeichnung === null) ? 'null' : JSON.stringify(obj.bezeichnung)) + ',';
		}
		if (obj.note !== undefined) {
			result += '"note" : ' + obj.note.toString() + ',';
		}
		if (obj.istFremdsprache !== undefined) {
			result += '"istFremdsprache" : ' + ((obj.istFremdsprache === null) ? 'null' : obj.istFremdsprache.toString()) + ',';
		}
		if (obj.positionSprachenfolge !== undefined) {
			result += '"positionSprachenfolge" : ' + ((obj.positionSprachenfolge === null) ? 'null' : obj.positionSprachenfolge.toString()) + ',';
		}
		if (obj.kursart !== undefined) {
			result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		}
		if (obj.istGemahnt !== undefined) {
			result += '"istGemahnt" : ' + ((obj.istGemahnt === null) ? 'null' : obj.istGemahnt.toString()) + ',';
		}
		if (obj.noteHalbjahr !== undefined) {
			result += '"noteHalbjahr" : ' + ((obj.noteHalbjahr === null) ? 'null' : obj.noteHalbjahr.toString()) + ',';
		}
		if (obj.ausgleich !== undefined) {
			result += '"ausgleich" : ' + ((obj.ausgleich === null) ? 'null' : obj.ausgleich.toString()) + ',';
		}
		if (obj.ausgeglichen !== undefined) {
			result += '"ausgeglichen" : ' + ((obj.ausgeglichen === null) ? 'null' : obj.ausgeglichen.toString()) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_abschluss_AbschlussFach(obj: unknown): AbschlussFach {
	return obj as AbschlussFach;
}
