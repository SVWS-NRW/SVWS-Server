import { JavaObject } from '../../../../java/lang/JavaObject';
import { ArrayList } from '../../../../java/util/ArrayList';
import type { List } from '../../../../java/util/List';
import { UvSchuelerSyncZielzuordnung } from '../../../../core/data/uv/schueler/UvSchuelerSyncZielzuordnung';
import { Class } from '../../../../java/lang/Class';
import { UvSchuelerSyncKlassenanlage } from '../../../../core/data/uv/schueler/UvSchuelerSyncKlassenanlage';

export class UvSchuelerSyncAenderungen extends JavaObject {

	/**
	 * Die neu anzulegenden Schülerzuordnungen.
	 */
	public anlagen: List<UvSchuelerSyncZielzuordnung> = new ArrayList<UvSchuelerSyncZielzuordnung>();

	/**
	 * Die vollständigen Zielwerte der zu aktualisierenden Schülerzuordnungen im Assistenten.
	 */
	public aenderungen: List<UvSchuelerSyncZielzuordnung> = new ArrayList<UvSchuelerSyncZielzuordnung>();

	/**
	 * Die IDs der aus dem UV-Plan zu entfernenden Schüler.
	 */
	public idsZuEntfernen: List<number> = new ArrayList<number>();

	/**
	 * Neue Klassen, auf die sich die Zielzuordnungen beziehen.
	 */
	public neueKlassen: List<UvSchuelerSyncKlassenanlage> = new ArrayList<UvSchuelerSyncKlassenanlage>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncAenderungen';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncAenderungen'].includes(name);
	}

	public static readonly class = new Class<UvSchuelerSyncAenderungen>('de.svws_nrw.core.data.uv.schueler.UvSchuelerSyncAenderungen');

	public static transpilerFromJSON(json: string): UvSchuelerSyncAenderungen {
		const obj = JSON.parse(json) as Partial<UvSchuelerSyncAenderungen>;
		const result = new UvSchuelerSyncAenderungen();
		if (obj.anlagen !== undefined) {
			for (const elem of obj.anlagen) {
				result.anlagen.add(UvSchuelerSyncZielzuordnung.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.aenderungen !== undefined) {
			for (const elem of obj.aenderungen) {
				result.aenderungen.add(UvSchuelerSyncZielzuordnung.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.idsZuEntfernen !== undefined) {
			for (const elem of obj.idsZuEntfernen) {
				result.idsZuEntfernen.add(elem);
			}
		}
		if (obj.neueKlassen !== undefined) {
			for (const elem of obj.neueKlassen) {
				result.neueKlassen.add(UvSchuelerSyncKlassenanlage.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: UvSchuelerSyncAenderungen): string {
		let result = '{';
		result += '"anlagen" : [ ';
		for (let i = 0; i < obj.anlagen.size(); i++) {
			const elem = obj.anlagen.get(i);
			result += UvSchuelerSyncZielzuordnung.transpilerToJSON(elem);
			if (i < obj.anlagen.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"aenderungen" : [ ';
		for (let i = 0; i < obj.aenderungen.size(); i++) {
			const elem = obj.aenderungen.get(i);
			result += UvSchuelerSyncZielzuordnung.transpilerToJSON(elem);
			if (i < obj.aenderungen.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"idsZuEntfernen" : [ ';
		for (let i = 0; i < obj.idsZuEntfernen.size(); i++) {
			const elem = obj.idsZuEntfernen.get(i);
			result += elem.toString();
			if (i < obj.idsZuEntfernen.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"neueKlassen" : [ ';
		for (let i = 0; i < obj.neueKlassen.size(); i++) {
			const elem = obj.neueKlassen.get(i);
			result += UvSchuelerSyncKlassenanlage.transpilerToJSON(elem);
			if (i < obj.neueKlassen.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<UvSchuelerSyncAenderungen>): string {
		let result = '{';
		if (obj.anlagen !== undefined) {
			result += '"anlagen" : [ ';
			for (let i = 0; i < obj.anlagen.size(); i++) {
				const elem = obj.anlagen.get(i);
				result += UvSchuelerSyncZielzuordnung.transpilerToJSON(elem);
				if (i < obj.anlagen.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.aenderungen !== undefined) {
			result += '"aenderungen" : [ ';
			for (let i = 0; i < obj.aenderungen.size(); i++) {
				const elem = obj.aenderungen.get(i);
				result += UvSchuelerSyncZielzuordnung.transpilerToJSON(elem);
				if (i < obj.aenderungen.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.idsZuEntfernen !== undefined) {
			result += '"idsZuEntfernen" : [ ';
			for (let i = 0; i < obj.idsZuEntfernen.size(); i++) {
				const elem = obj.idsZuEntfernen.get(i);
				result += elem.toString();
				if (i < obj.idsZuEntfernen.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.neueKlassen !== undefined) {
			result += '"neueKlassen" : [ ';
			for (let i = 0; i < obj.neueKlassen.size(); i++) {
				const elem = obj.neueKlassen.get(i);
				result += UvSchuelerSyncKlassenanlage.transpilerToJSON(elem);
				if (i < obj.neueKlassen.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_uv_schueler_UvSchuelerSyncAenderungen(obj: unknown): UvSchuelerSyncAenderungen {
	return obj as UvSchuelerSyncAenderungen;
}
