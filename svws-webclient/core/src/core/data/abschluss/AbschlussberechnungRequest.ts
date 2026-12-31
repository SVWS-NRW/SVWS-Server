import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class AbschlussberechnungRequest extends JavaObject {

	/**
	 * Die IDs der Schüler
	 */
	public idsSchueler: List<number> = new ArrayList<number>();

	/**
	 * Gibt an, ob bei der Versetzung nicht gemahnte Leistungen unberücksichtigt bleiben können (§ 7 Abs. 4 APO-S I, § 50 Abs. 4 SchulG).
	 */
	public mahnungenBeruecksichtigen: boolean = true;


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.abschluss.AbschlussberechnungRequest';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.abschluss.AbschlussberechnungRequest'].includes(name);
	}

	public static readonly class = new Class<AbschlussberechnungRequest>('de.svws_nrw.core.data.abschluss.AbschlussberechnungRequest');

	public static transpilerFromJSON(json: string): AbschlussberechnungRequest {
		const obj = JSON.parse(json) as Partial<AbschlussberechnungRequest>;
		const result = new AbschlussberechnungRequest();
		if (obj.idsSchueler !== undefined) {
			for (const elem of obj.idsSchueler) {
				result.idsSchueler.add(elem);
			}
		}
		if (obj.mahnungenBeruecksichtigen === undefined)
			throw new Error('invalid json format, missing attribute mahnungenBeruecksichtigen');
		result.mahnungenBeruecksichtigen = obj.mahnungenBeruecksichtigen;
		return result;
	}

	public static transpilerToJSON(obj: AbschlussberechnungRequest): string {
		let result = '{';
		result += '"idsSchueler" : [ ';
		for (let i = 0; i < obj.idsSchueler.size(); i++) {
			const elem = obj.idsSchueler.get(i);
			result += elem.toString();
			if (i < obj.idsSchueler.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"mahnungenBeruecksichtigen" : ' + obj.mahnungenBeruecksichtigen.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<AbschlussberechnungRequest>): string {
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
		if (obj.mahnungenBeruecksichtigen !== undefined) {
			result += '"mahnungenBeruecksichtigen" : ' + obj.mahnungenBeruecksichtigen.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_abschluss_AbschlussberechnungRequest(obj: unknown): AbschlussberechnungRequest {
	return obj as AbschlussberechnungRequest;
}
