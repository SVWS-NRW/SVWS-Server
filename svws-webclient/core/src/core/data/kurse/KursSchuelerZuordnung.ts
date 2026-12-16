import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { KursSchuelerZuordnungEintrag } from '../../../core/data/kurse/KursSchuelerZuordnungEintrag';

export class KursSchuelerZuordnung extends JavaObject {

	/**
	 * Die ID des Kurses.
	 */
	public idKurs: number = -1;

	/**
	 * Gibt an, ob es sich um einen Kurs der gymnasialen Oberstufe handelt, bei dem die Fachwahlen berücksichtigt werden.
	 */
	public istGost: boolean = false;

	/**
	 * Gibt an, ob der Kurs ein Differenzierungskurs ist (allgemeine Kursart DK), dessen Schüler die Kursart E oder G haben.
	 */
	public istDifferenzierungskurs: boolean = false;

	/**
	 * Die Schüler des Kurses.
	 */
	public schueler: List<KursSchuelerZuordnungEintrag> = new ArrayList<KursSchuelerZuordnungEintrag>();

	/**
	 * Die Schüler, die nicht im Kurs sind und ihm zugeordnet werden können.
	 */
	public kandidaten: List<KursSchuelerZuordnungEintrag> = new ArrayList<KursSchuelerZuordnungEintrag>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.kurse.KursSchuelerZuordnung';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.kurse.KursSchuelerZuordnung'].includes(name);
	}

	public static readonly class = new Class<KursSchuelerZuordnung>('de.svws_nrw.core.data.kurse.KursSchuelerZuordnung');

	public static transpilerFromJSON(json: string): KursSchuelerZuordnung {
		const obj = JSON.parse(json) as Partial<KursSchuelerZuordnung>;
		const result = new KursSchuelerZuordnung();
		if (obj.idKurs === undefined)
			throw new Error('invalid json format, missing attribute idKurs');
		result.idKurs = obj.idKurs;
		if (obj.istGost === undefined)
			throw new Error('invalid json format, missing attribute istGost');
		result.istGost = obj.istGost;
		if (obj.istDifferenzierungskurs === undefined)
			throw new Error('invalid json format, missing attribute istDifferenzierungskurs');
		result.istDifferenzierungskurs = obj.istDifferenzierungskurs;
		if (obj.schueler !== undefined) {
			for (const elem of obj.schueler) {
				result.schueler.add(KursSchuelerZuordnungEintrag.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.kandidaten !== undefined) {
			for (const elem of obj.kandidaten) {
				result.kandidaten.add(KursSchuelerZuordnungEintrag.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: KursSchuelerZuordnung): string {
		let result = '{';
		result += '"idKurs" : ' + obj.idKurs.toString() + ',';
		result += '"istGost" : ' + obj.istGost.toString() + ',';
		result += '"istDifferenzierungskurs" : ' + obj.istDifferenzierungskurs.toString() + ',';
		result += '"schueler" : [ ';
		for (let i = 0; i < obj.schueler.size(); i++) {
			const elem = obj.schueler.get(i);
			result += KursSchuelerZuordnungEintrag.transpilerToJSON(elem);
			if (i < obj.schueler.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"kandidaten" : [ ';
		for (let i = 0; i < obj.kandidaten.size(); i++) {
			const elem = obj.kandidaten.get(i);
			result += KursSchuelerZuordnungEintrag.transpilerToJSON(elem);
			if (i < obj.kandidaten.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<KursSchuelerZuordnung>): string {
		let result = '{';
		if (obj.idKurs !== undefined) {
			result += '"idKurs" : ' + obj.idKurs.toString() + ',';
		}
		if (obj.istGost !== undefined) {
			result += '"istGost" : ' + obj.istGost.toString() + ',';
		}
		if (obj.istDifferenzierungskurs !== undefined) {
			result += '"istDifferenzierungskurs" : ' + obj.istDifferenzierungskurs.toString() + ',';
		}
		if (obj.schueler !== undefined) {
			result += '"schueler" : [ ';
			for (let i = 0; i < obj.schueler.size(); i++) {
				const elem = obj.schueler.get(i);
				result += KursSchuelerZuordnungEintrag.transpilerToJSON(elem);
				if (i < obj.schueler.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.kandidaten !== undefined) {
			result += '"kandidaten" : [ ';
			for (let i = 0; i < obj.kandidaten.size(); i++) {
				const elem = obj.kandidaten.get(i);
				result += KursSchuelerZuordnungEintrag.transpilerToJSON(elem);
				if (i < obj.kandidaten.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_kurse_KursSchuelerZuordnung(obj: unknown): KursSchuelerZuordnung {
	return obj as KursSchuelerZuordnung;
}
