import { JavaObject } from '../../../java/lang/JavaObject';
import { KursDaten } from '../../../asd/data/kurse/KursDaten';
import { Schueler } from '../../../asd/data/schueler/Schueler';
import { ArrayList } from '../../../java/util/ArrayList';
import { KlassenUnterrichtLeistungsdaten } from '../../../core/data/klassen/KlassenUnterrichtLeistungsdaten';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class KlassenUnterrichtsdaten extends JavaObject {

	/**
	 * Die ID der Klasse.
	 */
	public idKlasse: number = -1;

	/**
	 * Die ID des Schuljahresabschnitts der Klasse.
	 */
	public idSchuljahresabschnitt: number = -1;

	/**
	 * Die Schüler, welche mit ihrem aktuellen Lernabschnitt (Wechselnummer 0) zu der Klasse gehören, ohne gelöschte Schüler.
	 */
	public schueler: List<Schueler> = new ArrayList<Schueler>();

	/**
	 * Die Angaben zum Unterricht aus den Leistungsdaten dieser Schüler.
	 */
	public leistungsdaten: List<KlassenUnterrichtLeistungsdaten> = new ArrayList<KlassenUnterrichtLeistungsdaten>();

	/**
	 * Die Kurse dieser Leistungsdaten mit allen Schülern der Kurse, auch denen anderer Klassen.
	 */
	public kurse: List<KursDaten> = new ArrayList<KursDaten>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.klassen.KlassenUnterrichtsdaten';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.klassen.KlassenUnterrichtsdaten'].includes(name);
	}

	public static readonly class = new Class<KlassenUnterrichtsdaten>('de.svws_nrw.core.data.klassen.KlassenUnterrichtsdaten');

	public static transpilerFromJSON(json: string): KlassenUnterrichtsdaten {
		const obj = JSON.parse(json) as Partial<KlassenUnterrichtsdaten>;
		const result = new KlassenUnterrichtsdaten();
		if (obj.idKlasse === undefined)
			throw new Error('invalid json format, missing attribute idKlasse');
		result.idKlasse = obj.idKlasse;
		if (obj.idSchuljahresabschnitt === undefined)
			throw new Error('invalid json format, missing attribute idSchuljahresabschnitt');
		result.idSchuljahresabschnitt = obj.idSchuljahresabschnitt;
		if (obj.schueler !== undefined) {
			for (const elem of obj.schueler) {
				result.schueler.add(Schueler.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.leistungsdaten !== undefined) {
			for (const elem of obj.leistungsdaten) {
				result.leistungsdaten.add(KlassenUnterrichtLeistungsdaten.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.kurse !== undefined) {
			for (const elem of obj.kurse) {
				result.kurse.add(KursDaten.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: KlassenUnterrichtsdaten): string {
		let result = '{';
		result += '"idKlasse" : ' + obj.idKlasse.toString() + ',';
		result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		result += '"schueler" : [ ';
		for (let i = 0; i < obj.schueler.size(); i++) {
			const elem = obj.schueler.get(i);
			result += Schueler.transpilerToJSON(elem);
			if (i < obj.schueler.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"leistungsdaten" : [ ';
		for (let i = 0; i < obj.leistungsdaten.size(); i++) {
			const elem = obj.leistungsdaten.get(i);
			result += KlassenUnterrichtLeistungsdaten.transpilerToJSON(elem);
			if (i < obj.leistungsdaten.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"kurse" : [ ';
		for (let i = 0; i < obj.kurse.size(); i++) {
			const elem = obj.kurse.get(i);
			result += KursDaten.transpilerToJSON(elem);
			if (i < obj.kurse.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<KlassenUnterrichtsdaten>): string {
		let result = '{';
		if (obj.idKlasse !== undefined) {
			result += '"idKlasse" : ' + obj.idKlasse.toString() + ',';
		}
		if (obj.idSchuljahresabschnitt !== undefined) {
			result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		}
		if (obj.schueler !== undefined) {
			result += '"schueler" : [ ';
			for (let i = 0; i < obj.schueler.size(); i++) {
				const elem = obj.schueler.get(i);
				result += Schueler.transpilerToJSON(elem);
				if (i < obj.schueler.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.leistungsdaten !== undefined) {
			result += '"leistungsdaten" : [ ';
			for (let i = 0; i < obj.leistungsdaten.size(); i++) {
				const elem = obj.leistungsdaten.get(i);
				result += KlassenUnterrichtLeistungsdaten.transpilerToJSON(elem);
				if (i < obj.leistungsdaten.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.kurse !== undefined) {
			result += '"kurse" : [ ';
			for (let i = 0; i < obj.kurse.size(); i++) {
				const elem = obj.kurse.get(i);
				result += KursDaten.transpilerToJSON(elem);
				if (i < obj.kurse.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_klassen_KlassenUnterrichtsdaten(obj: unknown): KlassenUnterrichtsdaten {
	return obj as KlassenUnterrichtsdaten;
}
