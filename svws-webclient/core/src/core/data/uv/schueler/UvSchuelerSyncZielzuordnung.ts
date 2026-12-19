import { JavaObject } from '../../../../java/lang/JavaObject';
import { Class } from '../../../../java/lang/Class';

export class UvSchuelerSyncZielzuordnung extends JavaObject {

	/**
	 * Die ID des UV-Planungsabschnitts.
	 */
	public idPlanungsabschnitt: number = -1;

	/**
	 * Die ID des Schülers.
	 */
	public idSchueler: number = -1;

	/**
	 * Die ID des Zieljahrgangs.
	 */
	public idJahrgang: number = -1;

	/**
	 * ID einer vorhandenen Klasse oder negative Referenz auf eine neue Klasse. Null entfernt die Klassenzuordnung.
	 */
	public idKlasse: number | null = null;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncZielzuordnung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncZielzuordnung'].includes(name);
	}

	public static readonly class = new Class<UvSchuelerSyncZielzuordnung>('de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncZielzuordnung');

	public static transpilerFromJSON(json: string): UvSchuelerSyncZielzuordnung {
		const obj = JSON.parse(json) as Partial<UvSchuelerSyncZielzuordnung>;
		const result = new UvSchuelerSyncZielzuordnung();
		if (obj.idPlanungsabschnitt === undefined)
			throw new Error('invalid json format, missing attribute idPlanungsabschnitt');
		result.idPlanungsabschnitt = obj.idPlanungsabschnitt;
		if (obj.idSchueler === undefined)
			throw new Error('invalid json format, missing attribute idSchueler');
		result.idSchueler = obj.idSchueler;
		if (obj.idJahrgang === undefined)
			throw new Error('invalid json format, missing attribute idJahrgang');
		result.idJahrgang = obj.idJahrgang;
		result.idKlasse = (obj.idKlasse === undefined) ? null : obj.idKlasse === null ? null : obj.idKlasse;
		return result;
	}

	public static transpilerToJSON(obj: UvSchuelerSyncZielzuordnung): string {
		let result = '{';
		result += '"idPlanungsabschnitt" : ' + obj.idPlanungsabschnitt.toString() + ',';
		result += '"idSchueler" : ' + obj.idSchueler.toString() + ',';
		result += '"idJahrgang" : ' + obj.idJahrgang.toString() + ',';
		result += '"idKlasse" : ' + ((obj.idKlasse === null) ? 'null' : obj.idKlasse.toString()) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<UvSchuelerSyncZielzuordnung>): string {
		let result = '{';
		if (obj.idPlanungsabschnitt !== undefined) {
			result += '"idPlanungsabschnitt" : ' + obj.idPlanungsabschnitt.toString() + ',';
		}
		if (obj.idSchueler !== undefined) {
			result += '"idSchueler" : ' + obj.idSchueler.toString() + ',';
		}
		if (obj.idJahrgang !== undefined) {
			result += '"idJahrgang" : ' + obj.idJahrgang.toString() + ',';
		}
		if (obj.idKlasse !== undefined) {
			result += '"idKlasse" : ' + ((obj.idKlasse === null) ? 'null' : obj.idKlasse.toString()) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_uv_schueler_UvSchuelerSyncZielzuordnung(obj: unknown): UvSchuelerSyncZielzuordnung {
	return obj as UvSchuelerSyncZielzuordnung;
}
