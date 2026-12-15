import { CoreTypeDataNurSchulformen } from '../../../asd/data/CoreTypeDataNurSchulformen';
import { Class } from '../../../java/lang/Class';

export class PruefungsordnungKatalogEintrag extends CoreTypeDataNurSchulformen {

	/**
	 * Gesetz- und Verordnungsblatt: Das Jahr, in dem die Verordnung veröffentlicht wurde
	 */
	public gvJahr: number | null = null;

	/**
	 * Gesetz- und Verordnungsblatt: Die Nummer der Ausgabe im Jahr der Veröffentlichung
	 */
	public gvNr: string = "";

	/**
	 * Gesetz- und Verordnungsblatt: Die Seitenangaben, ggf. mit Berichtigungen
	 */
	public gvSeiten: string = "";

	/**
	 * Ein Link zu einer Fassung der Verordnung oder ein leerer String
	 */
	public link: string = "";


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.data.schule.PruefungsordnungKatalogEintrag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.data.CoreTypeData', 'de.svws_nrw.asd.data.schule.PruefungsordnungKatalogEintrag', 'de.svws_nrw.asd.data.CoreTypeDataNurSchulformen'].includes(name);
	}

	public static readonly class = new Class<PruefungsordnungKatalogEintrag>('de.svws_nrw.asd.data.schule.PruefungsordnungKatalogEintrag');

	public static transpilerFromJSON(json: string): PruefungsordnungKatalogEintrag {
		const obj = JSON.parse(json) as Partial<PruefungsordnungKatalogEintrag>;
		const result = new PruefungsordnungKatalogEintrag();
		if (obj.schulformen !== undefined) {
			for (const elem of obj.schulformen) {
				result.schulformen.add(elem);
			}
		}
		if (obj.id === undefined)
			throw new Error('invalid json format, missing attribute id');
		result.id = obj.id;
		if (obj.schluessel === undefined)
			throw new Error('invalid json format, missing attribute schluessel');
		result.schluessel = obj.schluessel;
		if (obj.kuerzel === undefined)
			throw new Error('invalid json format, missing attribute kuerzel');
		result.kuerzel = obj.kuerzel;
		if (obj.text === undefined)
			throw new Error('invalid json format, missing attribute text');
		result.text = obj.text;
		result.gueltigVon = (obj.gueltigVon === undefined) ? null : obj.gueltigVon === null ? null : obj.gueltigVon;
		result.gueltigBis = (obj.gueltigBis === undefined) ? null : obj.gueltigBis === null ? null : obj.gueltigBis;
		if (obj.auslaufdauer === undefined)
			throw new Error('invalid json format, missing attribute auslaufdauer');
		result.auslaufdauer = obj.auslaufdauer;
		result.gvJahr = (obj.gvJahr === undefined) ? null : obj.gvJahr === null ? null : obj.gvJahr;
		if (obj.gvNr === undefined)
			throw new Error('invalid json format, missing attribute gvNr');
		result.gvNr = obj.gvNr;
		if (obj.gvSeiten === undefined)
			throw new Error('invalid json format, missing attribute gvSeiten');
		result.gvSeiten = obj.gvSeiten;
		if (obj.link === undefined)
			throw new Error('invalid json format, missing attribute link');
		result.link = obj.link;
		return result;
	}

	public static transpilerToJSON(obj: PruefungsordnungKatalogEintrag): string {
		let result = '{';
		result += '"schulformen" : [ ';
		for (let i = 0; i < obj.schulformen.size(); i++) {
			const elem = obj.schulformen.get(i);
			result += JSON.stringify(elem);
			if (i < obj.schulformen.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"id" : ' + obj.id.toString() + ',';
		result += '"schluessel" : ' + JSON.stringify(obj.schluessel) + ',';
		result += '"kuerzel" : ' + JSON.stringify(obj.kuerzel) + ',';
		result += '"text" : ' + JSON.stringify(obj.text) + ',';
		result += '"gueltigVon" : ' + ((obj.gueltigVon === null) ? 'null' : obj.gueltigVon.toString()) + ',';
		result += '"gueltigBis" : ' + ((obj.gueltigBis === null) ? 'null' : obj.gueltigBis.toString()) + ',';
		result += '"auslaufdauer" : ' + obj.auslaufdauer.toString() + ',';
		result += '"gvJahr" : ' + ((obj.gvJahr === null) ? 'null' : obj.gvJahr.toString()) + ',';
		result += '"gvNr" : ' + JSON.stringify(obj.gvNr) + ',';
		result += '"gvSeiten" : ' + JSON.stringify(obj.gvSeiten) + ',';
		result += '"link" : ' + JSON.stringify(obj.link) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<PruefungsordnungKatalogEintrag>): string {
		let result = '{';
		if (obj.schulformen !== undefined) {
			result += '"schulformen" : [ ';
			for (let i = 0; i < obj.schulformen.size(); i++) {
				const elem = obj.schulformen.get(i);
				result += JSON.stringify(elem);
				if (i < obj.schulformen.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.id !== undefined) {
			result += '"id" : ' + obj.id.toString() + ',';
		}
		if (obj.schluessel !== undefined) {
			result += '"schluessel" : ' + JSON.stringify(obj.schluessel) + ',';
		}
		if (obj.kuerzel !== undefined) {
			result += '"kuerzel" : ' + JSON.stringify(obj.kuerzel) + ',';
		}
		if (obj.text !== undefined) {
			result += '"text" : ' + JSON.stringify(obj.text) + ',';
		}
		if (obj.gueltigVon !== undefined) {
			result += '"gueltigVon" : ' + ((obj.gueltigVon === null) ? 'null' : obj.gueltigVon.toString()) + ',';
		}
		if (obj.gueltigBis !== undefined) {
			result += '"gueltigBis" : ' + ((obj.gueltigBis === null) ? 'null' : obj.gueltigBis.toString()) + ',';
		}
		if (obj.auslaufdauer !== undefined) {
			result += '"auslaufdauer" : ' + obj.auslaufdauer.toString() + ',';
		}
		if (obj.gvJahr !== undefined) {
			result += '"gvJahr" : ' + ((obj.gvJahr === null) ? 'null' : obj.gvJahr.toString()) + ',';
		}
		if (obj.gvNr !== undefined) {
			result += '"gvNr" : ' + JSON.stringify(obj.gvNr) + ',';
		}
		if (obj.gvSeiten !== undefined) {
			result += '"gvSeiten" : ' + JSON.stringify(obj.gvSeiten) + ',';
		}
		if (obj.link !== undefined) {
			result += '"link" : ' + JSON.stringify(obj.link) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_asd_data_schule_PruefungsordnungKatalogEintrag(obj: unknown): PruefungsordnungKatalogEintrag {
	return obj as PruefungsordnungKatalogEintrag;
}
