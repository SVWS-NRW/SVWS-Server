import { JavaObject } from '../../../java/lang/JavaObject';
import { KursDaten } from '../../../asd/data/kurse/KursDaten';
import { KlassenDaten } from '../../../asd/data/klassen/KlassenDaten';
import { SchuelerLeistungsdaten } from '../../../asd/data/schueler/SchuelerLeistungsdaten';
import { Abteilung } from '../../../core/data/schule/Abteilung';
import { Schulleitung } from '../../../asd/data/schule/Schulleitung';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { SchuelerLernabschnittListeEintrag } from '../../../core/data/schueler/SchuelerLernabschnittListeEintrag';

export class LehrerUnterrichtsdaten extends JavaObject {

	/**
	 * Die ID des Schuljahresabschnitts.
	 */
	public idSchuljahresabschnitt: number = -1;

	/**
	 * Die IDs der Lehrkräfte, zu denen die Daten zusammengestellt wurden.
	 */
	public idsLehrer: List<number> = new ArrayList<number>();

	/**
	 *  Die Klassen mit ihren Schülern, in denen eine der Lehrkräfte laut den Leistungsdaten Unterricht ohne Kurs erteilt
	 *  oder deren Klassenleitung sie ist.
	 */
	public klassen: List<KlassenDaten> = new ArrayList<KlassenDaten>();

	/**
	 *  Die Kurse mit ihren Schülern, in denen eine der Lehrkräfte Kursleitung oder weitere Lehrkraft ist oder auf die
	 *  Leistungsdaten der Lehrkräfte verweisen.
	 */
	public kurse: List<KursDaten> = new ArrayList<KursDaten>();

	/**
	 * Die Lernabschnitte (nur Wechselnummer 0) der Schüler dieser Klassen und Kurse.
	 */
	public lernabschnitte: List<SchuelerLernabschnittListeEintrag> = new ArrayList<SchuelerLernabschnittListeEintrag>();

	/**
	 *  Die Leistungsdaten dieser Lernabschnitte, bei denen eine der Lehrkräfte Fachlehrer oder Zusatzkraft ist, die zu
	 *  einem der Kurse gehören oder die ohne Kurs in einem Fach einer Klasse liegen, das eine der Lehrkräfte dort unterrichtet.
	 */
	public leistungsdaten: List<SchuelerLeistungsdaten> = new ArrayList<SchuelerLeistungsdaten>();

	/**
	 * Die Abteilungen des Schuljahresabschnitts, deren Abteilungsleitung eine der Lehrkräfte ist (ohne Klassenzuordnungen).
	 */
	public abteilungen: List<Abteilung> = new ArrayList<Abteilung>();

	/**
	 * Die Schulleitungsfunktionen der Lehrkräfte.
	 */
	public schulleitung: List<Schulleitung> = new ArrayList<Schulleitung>();


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.lehrer.LehrerUnterrichtsdaten';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.lehrer.LehrerUnterrichtsdaten'].includes(name);
	}

	public static readonly class = new Class<LehrerUnterrichtsdaten>('de.svws_nrw.core.data.lehrer.LehrerUnterrichtsdaten');

	public static transpilerFromJSON(json: string): LehrerUnterrichtsdaten {
		const obj = JSON.parse(json) as Partial<LehrerUnterrichtsdaten>;
		const result = new LehrerUnterrichtsdaten();
		if (obj.idSchuljahresabschnitt === undefined)
			throw new Error('invalid json format, missing attribute idSchuljahresabschnitt');
		result.idSchuljahresabschnitt = obj.idSchuljahresabschnitt;
		if (obj.idsLehrer !== undefined) {
			for (const elem of obj.idsLehrer) {
				result.idsLehrer.add(elem);
			}
		}
		if (obj.klassen !== undefined) {
			for (const elem of obj.klassen) {
				result.klassen.add(KlassenDaten.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.kurse !== undefined) {
			for (const elem of obj.kurse) {
				result.kurse.add(KursDaten.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.lernabschnitte !== undefined) {
			for (const elem of obj.lernabschnitte) {
				result.lernabschnitte.add(SchuelerLernabschnittListeEintrag.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.leistungsdaten !== undefined) {
			for (const elem of obj.leistungsdaten) {
				result.leistungsdaten.add(SchuelerLeistungsdaten.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.abteilungen !== undefined) {
			for (const elem of obj.abteilungen) {
				result.abteilungen.add(Abteilung.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.schulleitung !== undefined) {
			for (const elem of obj.schulleitung) {
				result.schulleitung.add(Schulleitung.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: LehrerUnterrichtsdaten): string {
		let result = '{';
		result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		result += '"idsLehrer" : [ ';
		for (let i = 0; i < obj.idsLehrer.size(); i++) {
			const elem = obj.idsLehrer.get(i);
			result += elem.toString();
			if (i < obj.idsLehrer.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"klassen" : [ ';
		for (let i = 0; i < obj.klassen.size(); i++) {
			const elem = obj.klassen.get(i);
			result += KlassenDaten.transpilerToJSON(elem);
			if (i < obj.klassen.size() - 1)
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
		result += '"lernabschnitte" : [ ';
		for (let i = 0; i < obj.lernabschnitte.size(); i++) {
			const elem = obj.lernabschnitte.get(i);
			result += SchuelerLernabschnittListeEintrag.transpilerToJSON(elem);
			if (i < obj.lernabschnitte.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"leistungsdaten" : [ ';
		for (let i = 0; i < obj.leistungsdaten.size(); i++) {
			const elem = obj.leistungsdaten.get(i);
			result += SchuelerLeistungsdaten.transpilerToJSON(elem);
			if (i < obj.leistungsdaten.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"abteilungen" : [ ';
		for (let i = 0; i < obj.abteilungen.size(); i++) {
			const elem = obj.abteilungen.get(i);
			result += Abteilung.transpilerToJSON(elem);
			if (i < obj.abteilungen.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"schulleitung" : [ ';
		for (let i = 0; i < obj.schulleitung.size(); i++) {
			const elem = obj.schulleitung.get(i);
			result += Schulleitung.transpilerToJSON(elem);
			if (i < obj.schulleitung.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<LehrerUnterrichtsdaten>): string {
		let result = '{';
		if (obj.idSchuljahresabschnitt !== undefined) {
			result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		}
		if (obj.idsLehrer !== undefined) {
			result += '"idsLehrer" : [ ';
			for (let i = 0; i < obj.idsLehrer.size(); i++) {
				const elem = obj.idsLehrer.get(i);
				result += elem.toString();
				if (i < obj.idsLehrer.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.klassen !== undefined) {
			result += '"klassen" : [ ';
			for (let i = 0; i < obj.klassen.size(); i++) {
				const elem = obj.klassen.get(i);
				result += KlassenDaten.transpilerToJSON(elem);
				if (i < obj.klassen.size() - 1)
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
		if (obj.lernabschnitte !== undefined) {
			result += '"lernabschnitte" : [ ';
			for (let i = 0; i < obj.lernabschnitte.size(); i++) {
				const elem = obj.lernabschnitte.get(i);
				result += SchuelerLernabschnittListeEintrag.transpilerToJSON(elem);
				if (i < obj.lernabschnitte.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.leistungsdaten !== undefined) {
			result += '"leistungsdaten" : [ ';
			for (let i = 0; i < obj.leistungsdaten.size(); i++) {
				const elem = obj.leistungsdaten.get(i);
				result += SchuelerLeistungsdaten.transpilerToJSON(elem);
				if (i < obj.leistungsdaten.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.abteilungen !== undefined) {
			result += '"abteilungen" : [ ';
			for (let i = 0; i < obj.abteilungen.size(); i++) {
				const elem = obj.abteilungen.get(i);
				result += Abteilung.transpilerToJSON(elem);
				if (i < obj.abteilungen.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.schulleitung !== undefined) {
			result += '"schulleitung" : [ ';
			for (let i = 0; i < obj.schulleitung.size(); i++) {
				const elem = obj.schulleitung.get(i);
				result += Schulleitung.transpilerToJSON(elem);
				if (i < obj.schulleitung.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_lehrer_LehrerUnterrichtsdaten(obj: unknown): LehrerUnterrichtsdaten {
	return obj as LehrerUnterrichtsdaten;
}
