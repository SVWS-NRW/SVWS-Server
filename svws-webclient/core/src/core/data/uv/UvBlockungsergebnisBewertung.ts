import { JavaObject } from '../../../java/lang/JavaObject';
import { UvBlockungRegelPrioritaet } from '../../../core/data/uv/regel/UvBlockungRegelPrioritaet';
import { Class } from '../../../java/lang/Class';

export class UvBlockungsergebnisBewertung extends JavaObject {

	/**
	 *  Der Malus je Prioritätsstufe. Das Array hat für jeden Wert von
	 *  {@link UvBlockungRegelPrioritaet} einen Eintrag. Der Index entspricht dem Wert von
	 *  {@link UvBlockungRegelPrioritaet#nr}. Am Index von {@link UvBlockungRegelPrioritaet#DEAKTIVIERT}
	 *  steht immer der Wert 0.
	 */
	public malusByPrioritaet: Array<number> = Array(UvBlockungRegelPrioritaet.values().length).fill(0);


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.uv.UvBlockungsergebnisBewertung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.uv.UvBlockungsergebnisBewertung'].includes(name);
	}

	public static readonly class = new Class<UvBlockungsergebnisBewertung>('de.svws_nrw.core.data.uv.UvBlockungsergebnisBewertung');

	public static transpilerFromJSON(json: string): UvBlockungsergebnisBewertung {
		const obj = JSON.parse(json) as Partial<UvBlockungsergebnisBewertung>;
		const result = new UvBlockungsergebnisBewertung();
		if (obj.malusByPrioritaet !== undefined) {
			for (let i = 0; i < obj.malusByPrioritaet.length; i++) {
				result.malusByPrioritaet[i] = obj.malusByPrioritaet[i];
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: UvBlockungsergebnisBewertung): string {
		let result = '{';
		result += '"malusByPrioritaet" : [ ';
		for (let i = 0; i < obj.malusByPrioritaet.length; i++) {
			const elem = obj.malusByPrioritaet[i];
			result += JSON.stringify(elem);
			if (i < obj.malusByPrioritaet.length - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<UvBlockungsergebnisBewertung>): string {
		let result = '{';
		if (obj.malusByPrioritaet !== undefined) {
			const a = obj.malusByPrioritaet;
			result += '"malusByPrioritaet" : [ ';
			for (let i = 0; i < a.length; i++) {
				const elem = a[i];
				result += JSON.stringify(elem);
				if (i < a.length - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_uv_UvBlockungsergebnisBewertung(obj: unknown): UvBlockungsergebnisBewertung {
	return obj as UvBlockungsergebnisBewertung;
}
