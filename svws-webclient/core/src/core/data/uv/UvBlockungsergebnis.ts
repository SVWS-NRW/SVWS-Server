import { JavaObject } from '../../../java/lang/JavaObject';
import { UvLerngruppenLehrer } from '../../../core/data/uv/UvLerngruppenLehrer';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { UvKlassenLehrer } from '../../../core/data/uv/UvKlassenLehrer';
import { Class } from '../../../java/lang/Class';
import { UvBlockungsergebnisBewertung } from '../../../core/data/uv/UvBlockungsergebnisBewertung';

export class UvBlockungsergebnis extends JavaObject {

	/**
	 * Die ID des Ergebnisses; -1, solange es nicht persistiert ist.
	 */
	public id: number = -1;

	/**
	 * Die ID der Stundenplankonfiguration, zu der das Ergebnis gehört.
	 */
	public idStundenplanKonfiguration: number = -1;

	/**
	 * Der Name des Ergebnisses.
	 */
	public name: string = "Blockung";

	/**
	 * Die Bewertung des Ergebnisses.
	 */
	public bewertung: UvBlockungsergebnisBewertung = new UvBlockungsergebnisBewertung();

	/**
	 * Die Lehrerzuordnungen des Ergebnisses.
	 */
	public lerngruppenLehrer: List<UvLerngruppenLehrer> = new ArrayList<UvLerngruppenLehrer>();

	/**
	 * Die Klassenleitungen des Ergebnisses.
	 */
	public klassenLehrer: List<UvKlassenLehrer> = new ArrayList<UvKlassenLehrer>();


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.uv.UvBlockungsergebnis';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.uv.UvBlockungsergebnis'].includes(name);
	}

	public static readonly class = new Class<UvBlockungsergebnis>('de.svws_nrw.core.data.uv.UvBlockungsergebnis');

	public static transpilerFromJSON(json: string): UvBlockungsergebnis {
		const obj = JSON.parse(json) as Partial<UvBlockungsergebnis>;
		const result = new UvBlockungsergebnis();
		if (obj.id === undefined)
			throw new Error('invalid json format, missing attribute id');
		result.id = obj.id;
		if (obj.idStundenplanKonfiguration === undefined)
			throw new Error('invalid json format, missing attribute idStundenplanKonfiguration');
		result.idStundenplanKonfiguration = obj.idStundenplanKonfiguration;
		if (obj.name === undefined)
			throw new Error('invalid json format, missing attribute name');
		result.name = obj.name;
		if (obj.bewertung === undefined)
			throw new Error('invalid json format, missing attribute bewertung');
		result.bewertung = UvBlockungsergebnisBewertung.transpilerFromJSON(JSON.stringify(obj.bewertung));
		if (obj.lerngruppenLehrer !== undefined) {
			for (const elem of obj.lerngruppenLehrer) {
				result.lerngruppenLehrer.add(UvLerngruppenLehrer.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.klassenLehrer !== undefined) {
			for (const elem of obj.klassenLehrer) {
				result.klassenLehrer.add(UvKlassenLehrer.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: UvBlockungsergebnis): string {
		let result = '{';
		result += '"id" : ' + obj.id.toString() + ',';
		result += '"idStundenplanKonfiguration" : ' + obj.idStundenplanKonfiguration.toString() + ',';
		result += '"name" : ' + JSON.stringify(obj.name) + ',';
		result += '"bewertung" : ' + UvBlockungsergebnisBewertung.transpilerToJSON(obj.bewertung) + ',';
		result += '"lerngruppenLehrer" : [ ';
		for (let i = 0; i < obj.lerngruppenLehrer.size(); i++) {
			const elem = obj.lerngruppenLehrer.get(i);
			result += UvLerngruppenLehrer.transpilerToJSON(elem);
			if (i < obj.lerngruppenLehrer.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"klassenLehrer" : [ ';
		for (let i = 0; i < obj.klassenLehrer.size(); i++) {
			const elem = obj.klassenLehrer.get(i);
			result += UvKlassenLehrer.transpilerToJSON(elem);
			if (i < obj.klassenLehrer.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<UvBlockungsergebnis>): string {
		let result = '{';
		if (obj.id !== undefined) {
			result += '"id" : ' + obj.id.toString() + ',';
		}
		if (obj.idStundenplanKonfiguration !== undefined) {
			result += '"idStundenplanKonfiguration" : ' + obj.idStundenplanKonfiguration.toString() + ',';
		}
		if (obj.name !== undefined) {
			result += '"name" : ' + JSON.stringify(obj.name) + ',';
		}
		if (obj.bewertung !== undefined) {
			result += '"bewertung" : ' + UvBlockungsergebnisBewertung.transpilerToJSON(obj.bewertung) + ',';
		}
		if (obj.lerngruppenLehrer !== undefined) {
			result += '"lerngruppenLehrer" : [ ';
			for (let i = 0; i < obj.lerngruppenLehrer.size(); i++) {
				const elem = obj.lerngruppenLehrer.get(i);
				result += UvLerngruppenLehrer.transpilerToJSON(elem);
				if (i < obj.lerngruppenLehrer.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.klassenLehrer !== undefined) {
			result += '"klassenLehrer" : [ ';
			for (let i = 0; i < obj.klassenLehrer.size(); i++) {
				const elem = obj.klassenLehrer.get(i);
				result += UvKlassenLehrer.transpilerToJSON(elem);
				if (i < obj.klassenLehrer.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_uv_UvBlockungsergebnis(obj: unknown): UvBlockungsergebnis {
	return obj as UvBlockungsergebnis;
}
