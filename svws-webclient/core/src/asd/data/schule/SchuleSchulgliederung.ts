import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class SchuleSchulgliederung extends JavaObject {

	/**
	 * Die ID des Eintrags.
	 */
	public id: number = -1;

	/**
	 * Die ID des Historieneintrags im Core-Type Schulgliederung, der für das Schuljahr der Schule gilt.
	 */
	public idSchulgliederung: number = -1;

	/**
	 * Gibt an, ob die Schulgliederung am Berufskolleg mit einer Doppelqualifikation abgeschlossen werden kann.
	 */
	public istDoppelqualifikation: boolean = false;

	/**
	 * Die Position in der Sortierreihenfolge.
	 */
	public sortierung: number = 32000;

	/**
	 * Gibt an, ob der Eintrag sichtbar ist.
	 */
	public istSichtbar: boolean = true;

	/**
	 * Gibt an, ob der Eintrag in anderen Datenbanktabellen referenziert ist oder nicht.
	 */
	public referenziertInAnderenTabellen: boolean = false;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.data.schule.SchuleSchulgliederung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.data.schule.SchuleSchulgliederung'].includes(name);
	}

	public static readonly class = new Class<SchuleSchulgliederung>('de.svws_nrw.asd.data.schule.SchuleSchulgliederung');

	public static transpilerFromJSON(json: string): SchuleSchulgliederung {
		const obj = JSON.parse(json) as Partial<SchuleSchulgliederung>;
		const result = new SchuleSchulgliederung();
		if (obj.id === undefined)
			throw new Error('invalid json format, missing attribute id');
		result.id = obj.id;
		if (obj.idSchulgliederung === undefined)
			throw new Error('invalid json format, missing attribute idSchulgliederung');
		result.idSchulgliederung = obj.idSchulgliederung;
		if (obj.istDoppelqualifikation === undefined)
			throw new Error('invalid json format, missing attribute istDoppelqualifikation');
		result.istDoppelqualifikation = obj.istDoppelqualifikation;
		if (obj.sortierung === undefined)
			throw new Error('invalid json format, missing attribute sortierung');
		result.sortierung = obj.sortierung;
		if (obj.istSichtbar === undefined)
			throw new Error('invalid json format, missing attribute istSichtbar');
		result.istSichtbar = obj.istSichtbar;
		if (obj.referenziertInAnderenTabellen === undefined)
			throw new Error('invalid json format, missing attribute referenziertInAnderenTabellen');
		result.referenziertInAnderenTabellen = obj.referenziertInAnderenTabellen;
		return result;
	}

	public static transpilerToJSON(obj: SchuleSchulgliederung): string {
		let result = '{';
		result += '"id" : ' + obj.id.toString() + ',';
		result += '"idSchulgliederung" : ' + obj.idSchulgliederung.toString() + ',';
		result += '"istDoppelqualifikation" : ' + obj.istDoppelqualifikation.toString() + ',';
		result += '"sortierung" : ' + obj.sortierung.toString() + ',';
		result += '"istSichtbar" : ' + obj.istSichtbar.toString() + ',';
		result += '"referenziertInAnderenTabellen" : ' + obj.referenziertInAnderenTabellen.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuleSchulgliederung>): string {
		let result = '{';
		if (obj.id !== undefined) {
			result += '"id" : ' + obj.id.toString() + ',';
		}
		if (obj.idSchulgliederung !== undefined) {
			result += '"idSchulgliederung" : ' + obj.idSchulgliederung.toString() + ',';
		}
		if (obj.istDoppelqualifikation !== undefined) {
			result += '"istDoppelqualifikation" : ' + obj.istDoppelqualifikation.toString() + ',';
		}
		if (obj.sortierung !== undefined) {
			result += '"sortierung" : ' + obj.sortierung.toString() + ',';
		}
		if (obj.istSichtbar !== undefined) {
			result += '"istSichtbar" : ' + obj.istSichtbar.toString() + ',';
		}
		if (obj.referenziertInAnderenTabellen !== undefined) {
			result += '"referenziertInAnderenTabellen" : ' + obj.referenziertInAnderenTabellen.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_asd_data_schule_SchuleSchulgliederung(obj: unknown): SchuleSchulgliederung {
	return obj as SchuleSchulgliederung;
}
