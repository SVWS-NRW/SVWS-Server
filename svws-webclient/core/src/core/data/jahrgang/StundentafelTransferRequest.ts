import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class StundentafelTransferRequest extends JavaObject {

	/**
	 * Die ID der Stundentafel.
	 */
	public idStundentafel: number = -1;

	/**
	 * Die IDs der Klassen im Schuljahresabschnitt.
	 */
	public idsKlassen: List<number> = new ArrayList<number>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.jahrgang.StundentafelTransferRequest';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.jahrgang.StundentafelTransferRequest'].includes(name);
	}

	public static readonly class = new Class<StundentafelTransferRequest>('de.svws_nrw.core.data.jahrgang.StundentafelTransferRequest');

	public static transpilerFromJSON(json: string): StundentafelTransferRequest {
		const obj = JSON.parse(json) as Partial<StundentafelTransferRequest>;
		const result = new StundentafelTransferRequest();
		if (obj.idStundentafel === undefined)
			throw new Error('invalid json format, missing attribute idStundentafel');
		result.idStundentafel = obj.idStundentafel;
		if (obj.idsKlassen !== undefined) {
			for (const elem of obj.idsKlassen) {
				result.idsKlassen.add(elem);
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: StundentafelTransferRequest): string {
		let result = '{';
		result += '"idStundentafel" : ' + obj.idStundentafel.toString() + ',';
		result += '"idsKlassen" : [ ';
		for (let i = 0; i < obj.idsKlassen.size(); i++) {
			const elem = obj.idsKlassen.get(i);
			result += elem.toString();
			if (i < obj.idsKlassen.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<StundentafelTransferRequest>): string {
		let result = '{';
		if (obj.idStundentafel !== undefined) {
			result += '"idStundentafel" : ' + obj.idStundentafel.toString() + ',';
		}
		if (obj.idsKlassen !== undefined) {
			result += '"idsKlassen" : [ ';
			for (let i = 0; i < obj.idsKlassen.size(); i++) {
				const elem = obj.idsKlassen.get(i);
				result += elem.toString();
				if (i < obj.idsKlassen.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_jahrgang_StundentafelTransferRequest(obj: unknown): StundentafelTransferRequest {
	return obj as StundentafelTransferRequest;
}
