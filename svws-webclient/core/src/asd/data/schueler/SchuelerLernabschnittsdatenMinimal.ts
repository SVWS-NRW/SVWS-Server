import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class SchuelerLernabschnittsdatenMinimal extends JavaObject {

	/**
	 * ID des Lernabschnitts.
	 */
	public id: number = -1;

	/**
	 * ID des Schülers.
	 */
	public schuelerID: number = -1;

	/**
	 * ID des Schuljahresabschnitts.
	 */
	public schuljahresabschnitt: number = -1;

	/**
	 * Aktueller Stand (0) oder Nummer eines früheren Wechselstands.
	 */
	public wechselNr: number = 0;

	/**
	 * ID des Jahrgangs.
	 */
	public jahrgangID: number | null = null;

	/**
	 * ID der Klasse.
	 */
	public klassenID: number | null = null;

	/**
	 * ID der individuellen Folgeklasse des Schülers.
	 */
	public folgeklassenID: number | null = null;

	/**
	 * ID des Versetzungsvermerks im Schuljahr des Abschnitts oder -1 bei fehlendem oder unbekanntem Vermerk.
	 */
	public idVersetzungsvermerk: number = -1;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdatenMinimal';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdatenMinimal'].includes(name);
	}

	public static readonly class = new Class<SchuelerLernabschnittsdatenMinimal>('de.svws_nrw.asd.data.schueler.SchuelerLernabschnittsdatenMinimal');

	public static transpilerFromJSON(json: string): SchuelerLernabschnittsdatenMinimal {
		const obj = JSON.parse(json) as Partial<SchuelerLernabschnittsdatenMinimal>;
		const result = new SchuelerLernabschnittsdatenMinimal();
		if (obj.id === undefined)
			throw new Error('invalid json format, missing attribute id');
		result.id = obj.id;
		if (obj.schuelerID === undefined)
			throw new Error('invalid json format, missing attribute schuelerID');
		result.schuelerID = obj.schuelerID;
		if (obj.schuljahresabschnitt === undefined)
			throw new Error('invalid json format, missing attribute schuljahresabschnitt');
		result.schuljahresabschnitt = obj.schuljahresabschnitt;
		if (obj.wechselNr === undefined)
			throw new Error('invalid json format, missing attribute wechselNr');
		result.wechselNr = obj.wechselNr;
		result.jahrgangID = (obj.jahrgangID === undefined) ? null : obj.jahrgangID === null ? null : obj.jahrgangID;
		result.klassenID = (obj.klassenID === undefined) ? null : obj.klassenID === null ? null : obj.klassenID;
		result.folgeklassenID = (obj.folgeklassenID === undefined) ? null : obj.folgeklassenID === null ? null : obj.folgeklassenID;
		if (obj.idVersetzungsvermerk === undefined)
			throw new Error('invalid json format, missing attribute idVersetzungsvermerk');
		result.idVersetzungsvermerk = obj.idVersetzungsvermerk;
		return result;
	}

	public static transpilerToJSON(obj: SchuelerLernabschnittsdatenMinimal): string {
		let result = '{';
		result += '"id" : ' + obj.id.toString() + ',';
		result += '"schuelerID" : ' + obj.schuelerID.toString() + ',';
		result += '"schuljahresabschnitt" : ' + obj.schuljahresabschnitt.toString() + ',';
		result += '"wechselNr" : ' + obj.wechselNr.toString() + ',';
		result += '"jahrgangID" : ' + ((obj.jahrgangID === null) ? 'null' : obj.jahrgangID.toString()) + ',';
		result += '"klassenID" : ' + ((obj.klassenID === null) ? 'null' : obj.klassenID.toString()) + ',';
		result += '"folgeklassenID" : ' + ((obj.folgeklassenID === null) ? 'null' : obj.folgeklassenID.toString()) + ',';
		result += '"idVersetzungsvermerk" : ' + obj.idVersetzungsvermerk.toString() + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuelerLernabschnittsdatenMinimal>): string {
		let result = '{';
		if (obj.id !== undefined) {
			result += '"id" : ' + obj.id.toString() + ',';
		}
		if (obj.schuelerID !== undefined) {
			result += '"schuelerID" : ' + obj.schuelerID.toString() + ',';
		}
		if (obj.schuljahresabschnitt !== undefined) {
			result += '"schuljahresabschnitt" : ' + obj.schuljahresabschnitt.toString() + ',';
		}
		if (obj.wechselNr !== undefined) {
			result += '"wechselNr" : ' + obj.wechselNr.toString() + ',';
		}
		if (obj.jahrgangID !== undefined) {
			result += '"jahrgangID" : ' + ((obj.jahrgangID === null) ? 'null' : obj.jahrgangID.toString()) + ',';
		}
		if (obj.klassenID !== undefined) {
			result += '"klassenID" : ' + ((obj.klassenID === null) ? 'null' : obj.klassenID.toString()) + ',';
		}
		if (obj.folgeklassenID !== undefined) {
			result += '"folgeklassenID" : ' + ((obj.folgeklassenID === null) ? 'null' : obj.folgeklassenID.toString()) + ',';
		}
		if (obj.idVersetzungsvermerk !== undefined) {
			result += '"idVersetzungsvermerk" : ' + obj.idVersetzungsvermerk.toString() + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_asd_data_schueler_SchuelerLernabschnittsdatenMinimal(obj: unknown): SchuelerLernabschnittsdatenMinimal {
	return obj as SchuelerLernabschnittsdatenMinimal;
}
