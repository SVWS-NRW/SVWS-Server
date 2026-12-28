import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class KursSchuelerZuordnungRequest extends JavaObject {

	/**
	 *  Die ID des Kurses, wenn mehrere Kurse gemeinsam geändert werden. Bei den Endpunkten für einen einzelnen Kurs wird stattdessen
	 *  die ID aus dem Pfad verwendet.
	 */
	public idKurs: number = -1;

	/**
	 * Die IDs der Schüler.
	 */
	public idsSchueler: List<number> = new ArrayList<number>();

	/**
	 *  Zuordnen: Gibt an, ob ein Schüler, der das Fach in einem anderen Kurs hat, den Kurs wechselt (true). Sonst werden zusätzliche
	 *  Leistungsdaten im Fach angelegt.
	 */
	public kurswechsel: boolean = true;

	/**
	 *  Zuordnen: Die IDs der Kurse, die mit dem Kurs mindestens eine Schiene gemeinsam haben und aus denen die Schüler beim Zuordnen
	 *  entfernt werden, damit kein Schienenkonflikt entsteht. Im selben Fach wechselt der Schüler den Kurs, in einem anderen Fach werden
	 *  die Leistungsdaten gelöscht, sofern keine Daten erfasst sind, sonst wird nur der Kurs gelöst bzw. bei Sperre nichts geändert.
	 *  Ist die Liste leer, so werden keine Schienenkonflikte aufgelöst.
	 */
	public idsKurseSchienenkonflikt: List<number> = new ArrayList<number>();

	/**
	 * Zuordnen: Gibt an, ob in der gymnasialen Oberstufe nur Schüler mit passender Fachwahl zugeordnet werden dürfen.
	 */
	public nurMitFachwahl: boolean = true;

	/**
	 * Entfernen: Gibt an, ob das Entfernen bei bereits erfassten Daten (Noten, Bemerkungen, Mahnungen, Fehlstunden) gesperrt ist.
	 */
	public sperreBeiErfasstenDaten: boolean = true;

	/**
	 *  Entfernen: Gibt an, ob die Leistungsdaten der Schüler im Kurs gelöscht werden (true). Das ist bei bereits erfassten Daten immer
	 *  gesperrt. Sonst bleiben die Leistungsdaten erhalten und es wird nur der Kurs gelöst.
	 */
	public leistungsdatenLoeschen: boolean = false;

	/**
	 *  Kursart setzen: die Kursart, die gesetzt wird. Zuordnen: die Kursart, welche die Schüler im Kurs erhalten, oder null, wenn sie
	 *  wie bisher bestimmt wird. Zulässig sind die Kursarten, zwischen denen beim Kurs gewechselt werden kann (siehe
	 *  {@link KursSchuelerZuordnung#kursarten}).
	 */
	public kursart: string | null = null;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest'].includes(name);
	}

	public static readonly class = new Class<KursSchuelerZuordnungRequest>('de.svws_nrw.core.data.kurse.KursSchuelerZuordnungRequest');

	public static transpilerFromJSON(json: string): KursSchuelerZuordnungRequest {
		const obj = JSON.parse(json) as Partial<KursSchuelerZuordnungRequest>;
		const result = new KursSchuelerZuordnungRequest();
		if (obj.idKurs === undefined)
			throw new Error('invalid json format, missing attribute idKurs');
		result.idKurs = obj.idKurs;
		if (obj.idsSchueler !== undefined) {
			for (const elem of obj.idsSchueler) {
				result.idsSchueler.add(elem);
			}
		}
		if (obj.kurswechsel === undefined)
			throw new Error('invalid json format, missing attribute kurswechsel');
		result.kurswechsel = obj.kurswechsel;
		if (obj.idsKurseSchienenkonflikt !== undefined) {
			for (const elem of obj.idsKurseSchienenkonflikt) {
				result.idsKurseSchienenkonflikt.add(elem);
			}
		}
		if (obj.nurMitFachwahl === undefined)
			throw new Error('invalid json format, missing attribute nurMitFachwahl');
		result.nurMitFachwahl = obj.nurMitFachwahl;
		if (obj.sperreBeiErfasstenDaten === undefined)
			throw new Error('invalid json format, missing attribute sperreBeiErfasstenDaten');
		result.sperreBeiErfasstenDaten = obj.sperreBeiErfasstenDaten;
		if (obj.leistungsdatenLoeschen === undefined)
			throw new Error('invalid json format, missing attribute leistungsdatenLoeschen');
		result.leistungsdatenLoeschen = obj.leistungsdatenLoeschen;
		result.kursart = (obj.kursart === undefined) ? null : obj.kursart === null ? null : obj.kursart;
		return result;
	}

	public static transpilerToJSON(obj: KursSchuelerZuordnungRequest): string {
		let result = '{';
		result += '"idKurs" : ' + obj.idKurs.toString() + ',';
		result += '"idsSchueler" : [ ';
		for (let i = 0; i < obj.idsSchueler.size(); i++) {
			const elem = obj.idsSchueler.get(i);
			result += elem.toString();
			if (i < obj.idsSchueler.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"kurswechsel" : ' + obj.kurswechsel.toString() + ',';
		result += '"idsKurseSchienenkonflikt" : [ ';
		for (let i = 0; i < obj.idsKurseSchienenkonflikt.size(); i++) {
			const elem = obj.idsKurseSchienenkonflikt.get(i);
			result += elem.toString();
			if (i < obj.idsKurseSchienenkonflikt.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"nurMitFachwahl" : ' + obj.nurMitFachwahl.toString() + ',';
		result += '"sperreBeiErfasstenDaten" : ' + obj.sperreBeiErfasstenDaten.toString() + ',';
		result += '"leistungsdatenLoeschen" : ' + obj.leistungsdatenLoeschen.toString() + ',';
		result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<KursSchuelerZuordnungRequest>): string {
		let result = '{';
		if (obj.idKurs !== undefined) {
			result += '"idKurs" : ' + obj.idKurs.toString() + ',';
		}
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
		if (obj.kurswechsel !== undefined) {
			result += '"kurswechsel" : ' + obj.kurswechsel.toString() + ',';
		}
		if (obj.idsKurseSchienenkonflikt !== undefined) {
			result += '"idsKurseSchienenkonflikt" : [ ';
			for (let i = 0; i < obj.idsKurseSchienenkonflikt.size(); i++) {
				const elem = obj.idsKurseSchienenkonflikt.get(i);
				result += elem.toString();
				if (i < obj.idsKurseSchienenkonflikt.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.nurMitFachwahl !== undefined) {
			result += '"nurMitFachwahl" : ' + obj.nurMitFachwahl.toString() + ',';
		}
		if (obj.sperreBeiErfasstenDaten !== undefined) {
			result += '"sperreBeiErfasstenDaten" : ' + obj.sperreBeiErfasstenDaten.toString() + ',';
		}
		if (obj.leistungsdatenLoeschen !== undefined) {
			result += '"leistungsdatenLoeschen" : ' + obj.leistungsdatenLoeschen.toString() + ',';
		}
		if (obj.kursart !== undefined) {
			result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_kurse_KursSchuelerZuordnungRequest(obj: unknown): KursSchuelerZuordnungRequest {
	return obj as KursSchuelerZuordnungRequest;
}
