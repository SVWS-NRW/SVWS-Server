import { JavaObject } from '../../../../java/lang/JavaObject';
import { ArrayList } from '../../../../java/util/ArrayList';
import type { List } from '../../../../java/util/List';
import { Class } from '../../../../java/lang/Class';

export class UvSchuelerSyncKlassenanlage extends JavaObject {

	/**
	 * Negative Referenz, über die Schüler im selben Auftrag dieser Klasse zugeordnet werden.
	 */
	public id: number = 0;

	/**
	 * Die ID des Schuljahresabschnitts der Zielklasse.
	 */
	public idSchuljahresabschnitt: number = -1;

	/**
	 * Das Kürzel der Zielklasse.
	 */
	public kuerzel: string = "";

	/**
	 * Alle Jahrgänge der Klasse aus der Vorschau, auch bei Teilimporten. Eine leere Liste erlaubt alle Jahrgänge.
	 */
	public idsJahrgaengeErlaubt: List<number> = new ArrayList<number>();

	/**
	 * Die optionale ID der Klasse, aus der ergänzende Stammdaten übernommen werden.
	 */
	public idVorlagenklasse: number | null = null;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncKlassenanlage';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncKlassenanlage'].includes(name);
	}

	public static readonly class = new Class<UvSchuelerSyncKlassenanlage>('de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncKlassenanlage');

	public static transpilerFromJSON(json: string): UvSchuelerSyncKlassenanlage {
		const obj = JSON.parse(json) as Partial<UvSchuelerSyncKlassenanlage>;
		const result = new UvSchuelerSyncKlassenanlage();
		if (obj.id === undefined)
			throw new Error('invalid json format, missing attribute id');
		result.id = obj.id;
		if (obj.idSchuljahresabschnitt === undefined)
			throw new Error('invalid json format, missing attribute idSchuljahresabschnitt');
		result.idSchuljahresabschnitt = obj.idSchuljahresabschnitt;
		if (obj.kuerzel === undefined)
			throw new Error('invalid json format, missing attribute kuerzel');
		result.kuerzel = obj.kuerzel;
		if (obj.idsJahrgaengeErlaubt !== undefined) {
			for (const elem of obj.idsJahrgaengeErlaubt) {
				result.idsJahrgaengeErlaubt.add(elem);
			}
		}
		result.idVorlagenklasse = (obj.idVorlagenklasse === undefined) ? null : obj.idVorlagenklasse === null ? null : obj.idVorlagenklasse;
		return result;
	}

	public static transpilerToJSON(obj: UvSchuelerSyncKlassenanlage): string {
		let result = '{';
		result += '"id" : ' + obj.id.toString() + ',';
		result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		result += '"kuerzel" : ' + JSON.stringify(obj.kuerzel) + ',';
		result += '"idsJahrgaengeErlaubt" : [ ';
		for (let i = 0; i < obj.idsJahrgaengeErlaubt.size(); i++) {
			const elem = obj.idsJahrgaengeErlaubt.get(i);
			result += elem.toString();
			if (i < obj.idsJahrgaengeErlaubt.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"idVorlagenklasse" : ' + ((obj.idVorlagenklasse === null) ? 'null' : obj.idVorlagenklasse.toString()) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<UvSchuelerSyncKlassenanlage>): string {
		let result = '{';
		if (obj.id !== undefined) {
			result += '"id" : ' + obj.id.toString() + ',';
		}
		if (obj.idSchuljahresabschnitt !== undefined) {
			result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		}
		if (obj.kuerzel !== undefined) {
			result += '"kuerzel" : ' + JSON.stringify(obj.kuerzel) + ',';
		}
		if (obj.idsJahrgaengeErlaubt !== undefined) {
			result += '"idsJahrgaengeErlaubt" : [ ';
			for (let i = 0; i < obj.idsJahrgaengeErlaubt.size(); i++) {
				const elem = obj.idsJahrgaengeErlaubt.get(i);
				result += elem.toString();
				if (i < obj.idsJahrgaengeErlaubt.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.idVorlagenklasse !== undefined) {
			result += '"idVorlagenklasse" : ' + ((obj.idVorlagenklasse === null) ? 'null' : obj.idVorlagenklasse.toString()) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_uv_schueler_UvSchuelerSyncKlassenanlage(obj: unknown): UvSchuelerSyncKlassenanlage {
	return obj as UvSchuelerSyncKlassenanlage;
}
