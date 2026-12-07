import { JavaObject } from '../../../java/lang/JavaObject';
import { SchuelerAbiturFachHalbjahr } from '../../../core/data/schueler/SchuelerAbiturFachHalbjahr';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class SchuelerAbiturFach extends JavaObject {

	/**
	 * Die ID des Faches.
	 */
	public idFach: number = -1;

	/**
	 * Die Nummer des Abiturfaches oder null, wenn das Fach kein Prüfungsfach ist.
	 */
	public abiturFach: number | null = null;

	/**
	 * Das Kürzel der allgemeinen Kursart.
	 */
	public kursart: string | null = null;

	/**
	 * Die ID des zuletzt belegten Kurses.
	 */
	public idKurs: number | null = null;

	/**
	 * Die ID des letzten Fachlehrers bzw. des Prüfers.
	 */
	public idFachlehrer: number | null = null;

	/**
	 * Die Notenpunkte der in diesem Fach eingebrachten Facharbeit (nur Berufliches Gymnasium).
	 */
	public facharbeitNotenpunkte: number | null = null;

	/**
	 * Gibt an, ob die Facharbeit in die Berechnung eingeht (nur Berufliches Gymnasium).
	 */
	public facharbeitFuerBerechnung: boolean | null = null;

	/**
	 * Block I: die Punktsumme des Faches.
	 */
	public block1PunktSumme: number | null = null;

	/**
	 * Block I: der Notenpunktdurchschnitt des Faches.
	 */
	public block1NotenpunkteDurchschnitt: number | null = null;

	/**
	 * Block II: die Notenpunkte der Abiturprüfung.
	 */
	public block2Notenpunkte: number | null = null;

	/**
	 * Block II: die gewichteten Punkte ohne eine zusätzliche mündliche Prüfung.
	 */
	public block2PunkteZwischenstand: number | null = null;

	/**
	 * Block II: gibt an, ob eine mündliche Abweichungsprüfung nötig ist.
	 */
	public block2MuendlichePruefungAbweichung: boolean | null = null;

	/**
	 * Block II: gibt an, ob eine mündliche Bestehensprüfung nötig ist.
	 */
	public block2MuendlichePruefungBestehen: boolean | null = null;

	/**
	 * Block II: gibt an, ob eine freiwillige mündliche Prüfung stattfindet.
	 */
	public block2MuendlichePruefungFreiwillig: boolean | null = null;

	/**
	 * Block II: die Reihenfolge der zusätzlichen mündlichen Prüfungen.
	 */
	public block2MuendlichePruefungReihenfolge: number | null = null;

	/**
	 * Block II: die Notenpunkte der zusätzlichen mündlichen Prüfung.
	 */
	public block2MuendlichePruefungNotenpunkte: number | null = null;

	/**
	 * Block II: die gewichteten Punkte einschließlich einer zusätzlichen mündlichen Prüfung.
	 */
	public block2Punkte: number | null = null;

	/**
	 * Die belegten Halbjahre des Faches.
	 */
	public halbjahre: List<SchuelerAbiturFachHalbjahr> = new ArrayList<SchuelerAbiturFachHalbjahr>();


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.schueler.SchuelerAbiturFach';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.schueler.SchuelerAbiturFach'].includes(name);
	}

	public static readonly class = new Class<SchuelerAbiturFach>('de.svws_nrw.core.data.schueler.SchuelerAbiturFach');

	public static transpilerFromJSON(json: string): SchuelerAbiturFach {
		const obj = JSON.parse(json) as Partial<SchuelerAbiturFach>;
		const result = new SchuelerAbiturFach();
		if (obj.idFach === undefined)
			throw new Error('invalid json format, missing attribute idFach');
		result.idFach = obj.idFach;
		result.abiturFach = (obj.abiturFach === undefined) ? null : obj.abiturFach === null ? null : obj.abiturFach;
		result.kursart = (obj.kursart === undefined) ? null : obj.kursart === null ? null : obj.kursart;
		result.idKurs = (obj.idKurs === undefined) ? null : obj.idKurs === null ? null : obj.idKurs;
		result.idFachlehrer = (obj.idFachlehrer === undefined) ? null : obj.idFachlehrer === null ? null : obj.idFachlehrer;
		result.facharbeitNotenpunkte = (obj.facharbeitNotenpunkte === undefined) ? null : obj.facharbeitNotenpunkte === null ? null : obj.facharbeitNotenpunkte;
		result.facharbeitFuerBerechnung = (obj.facharbeitFuerBerechnung === undefined) ? null : obj.facharbeitFuerBerechnung === null ? null : obj.facharbeitFuerBerechnung;
		result.block1PunktSumme = (obj.block1PunktSumme === undefined) ? null : obj.block1PunktSumme === null ? null : obj.block1PunktSumme;
		result.block1NotenpunkteDurchschnitt = (obj.block1NotenpunkteDurchschnitt === undefined) ? null : obj.block1NotenpunkteDurchschnitt === null ? null : obj.block1NotenpunkteDurchschnitt;
		result.block2Notenpunkte = (obj.block2Notenpunkte === undefined) ? null : obj.block2Notenpunkte === null ? null : obj.block2Notenpunkte;
		result.block2PunkteZwischenstand = (obj.block2PunkteZwischenstand === undefined) ? null : obj.block2PunkteZwischenstand === null ? null : obj.block2PunkteZwischenstand;
		result.block2MuendlichePruefungAbweichung = (obj.block2MuendlichePruefungAbweichung === undefined) ? null : obj.block2MuendlichePruefungAbweichung === null ? null : obj.block2MuendlichePruefungAbweichung;
		result.block2MuendlichePruefungBestehen = (obj.block2MuendlichePruefungBestehen === undefined) ? null : obj.block2MuendlichePruefungBestehen === null ? null : obj.block2MuendlichePruefungBestehen;
		result.block2MuendlichePruefungFreiwillig = (obj.block2MuendlichePruefungFreiwillig === undefined) ? null : obj.block2MuendlichePruefungFreiwillig === null ? null : obj.block2MuendlichePruefungFreiwillig;
		result.block2MuendlichePruefungReihenfolge = (obj.block2MuendlichePruefungReihenfolge === undefined) ? null : obj.block2MuendlichePruefungReihenfolge === null ? null : obj.block2MuendlichePruefungReihenfolge;
		result.block2MuendlichePruefungNotenpunkte = (obj.block2MuendlichePruefungNotenpunkte === undefined) ? null : obj.block2MuendlichePruefungNotenpunkte === null ? null : obj.block2MuendlichePruefungNotenpunkte;
		result.block2Punkte = (obj.block2Punkte === undefined) ? null : obj.block2Punkte === null ? null : obj.block2Punkte;
		if (obj.halbjahre !== undefined) {
			for (const elem of obj.halbjahre) {
				result.halbjahre.add(SchuelerAbiturFachHalbjahr.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: SchuelerAbiturFach): string {
		let result = '{';
		result += '"idFach" : ' + obj.idFach.toString() + ',';
		result += '"abiturFach" : ' + ((obj.abiturFach === null) ? 'null' : obj.abiturFach.toString()) + ',';
		result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		result += '"idKurs" : ' + ((obj.idKurs === null) ? 'null' : obj.idKurs.toString()) + ',';
		result += '"idFachlehrer" : ' + ((obj.idFachlehrer === null) ? 'null' : obj.idFachlehrer.toString()) + ',';
		result += '"facharbeitNotenpunkte" : ' + ((obj.facharbeitNotenpunkte === null) ? 'null' : obj.facharbeitNotenpunkte.toString()) + ',';
		result += '"facharbeitFuerBerechnung" : ' + ((obj.facharbeitFuerBerechnung === null) ? 'null' : obj.facharbeitFuerBerechnung.toString()) + ',';
		result += '"block1PunktSumme" : ' + ((obj.block1PunktSumme === null) ? 'null' : obj.block1PunktSumme.toString()) + ',';
		result += '"block1NotenpunkteDurchschnitt" : ' + ((obj.block1NotenpunkteDurchschnitt === null) ? 'null' : obj.block1NotenpunkteDurchschnitt.toString()) + ',';
		result += '"block2Notenpunkte" : ' + ((obj.block2Notenpunkte === null) ? 'null' : obj.block2Notenpunkte.toString()) + ',';
		result += '"block2PunkteZwischenstand" : ' + ((obj.block2PunkteZwischenstand === null) ? 'null' : obj.block2PunkteZwischenstand.toString()) + ',';
		result += '"block2MuendlichePruefungAbweichung" : ' + ((obj.block2MuendlichePruefungAbweichung === null) ? 'null' : obj.block2MuendlichePruefungAbweichung.toString()) + ',';
		result += '"block2MuendlichePruefungBestehen" : ' + ((obj.block2MuendlichePruefungBestehen === null) ? 'null' : obj.block2MuendlichePruefungBestehen.toString()) + ',';
		result += '"block2MuendlichePruefungFreiwillig" : ' + ((obj.block2MuendlichePruefungFreiwillig === null) ? 'null' : obj.block2MuendlichePruefungFreiwillig.toString()) + ',';
		result += '"block2MuendlichePruefungReihenfolge" : ' + ((obj.block2MuendlichePruefungReihenfolge === null) ? 'null' : obj.block2MuendlichePruefungReihenfolge.toString()) + ',';
		result += '"block2MuendlichePruefungNotenpunkte" : ' + ((obj.block2MuendlichePruefungNotenpunkte === null) ? 'null' : obj.block2MuendlichePruefungNotenpunkte.toString()) + ',';
		result += '"block2Punkte" : ' + ((obj.block2Punkte === null) ? 'null' : obj.block2Punkte.toString()) + ',';
		result += '"halbjahre" : [ ';
		for (let i = 0; i < obj.halbjahre.size(); i++) {
			const elem = obj.halbjahre.get(i);
			result += SchuelerAbiturFachHalbjahr.transpilerToJSON(elem);
			if (i < obj.halbjahre.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuelerAbiturFach>): string {
		let result = '{';
		if (obj.idFach !== undefined) {
			result += '"idFach" : ' + obj.idFach.toString() + ',';
		}
		if (obj.abiturFach !== undefined) {
			result += '"abiturFach" : ' + ((obj.abiturFach === null) ? 'null' : obj.abiturFach.toString()) + ',';
		}
		if (obj.kursart !== undefined) {
			result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		}
		if (obj.idKurs !== undefined) {
			result += '"idKurs" : ' + ((obj.idKurs === null) ? 'null' : obj.idKurs.toString()) + ',';
		}
		if (obj.idFachlehrer !== undefined) {
			result += '"idFachlehrer" : ' + ((obj.idFachlehrer === null) ? 'null' : obj.idFachlehrer.toString()) + ',';
		}
		if (obj.facharbeitNotenpunkte !== undefined) {
			result += '"facharbeitNotenpunkte" : ' + ((obj.facharbeitNotenpunkte === null) ? 'null' : obj.facharbeitNotenpunkte.toString()) + ',';
		}
		if (obj.facharbeitFuerBerechnung !== undefined) {
			result += '"facharbeitFuerBerechnung" : ' + ((obj.facharbeitFuerBerechnung === null) ? 'null' : obj.facharbeitFuerBerechnung.toString()) + ',';
		}
		if (obj.block1PunktSumme !== undefined) {
			result += '"block1PunktSumme" : ' + ((obj.block1PunktSumme === null) ? 'null' : obj.block1PunktSumme.toString()) + ',';
		}
		if (obj.block1NotenpunkteDurchschnitt !== undefined) {
			result += '"block1NotenpunkteDurchschnitt" : ' + ((obj.block1NotenpunkteDurchschnitt === null) ? 'null' : obj.block1NotenpunkteDurchschnitt.toString()) + ',';
		}
		if (obj.block2Notenpunkte !== undefined) {
			result += '"block2Notenpunkte" : ' + ((obj.block2Notenpunkte === null) ? 'null' : obj.block2Notenpunkte.toString()) + ',';
		}
		if (obj.block2PunkteZwischenstand !== undefined) {
			result += '"block2PunkteZwischenstand" : ' + ((obj.block2PunkteZwischenstand === null) ? 'null' : obj.block2PunkteZwischenstand.toString()) + ',';
		}
		if (obj.block2MuendlichePruefungAbweichung !== undefined) {
			result += '"block2MuendlichePruefungAbweichung" : ' + ((obj.block2MuendlichePruefungAbweichung === null) ? 'null' : obj.block2MuendlichePruefungAbweichung.toString()) + ',';
		}
		if (obj.block2MuendlichePruefungBestehen !== undefined) {
			result += '"block2MuendlichePruefungBestehen" : ' + ((obj.block2MuendlichePruefungBestehen === null) ? 'null' : obj.block2MuendlichePruefungBestehen.toString()) + ',';
		}
		if (obj.block2MuendlichePruefungFreiwillig !== undefined) {
			result += '"block2MuendlichePruefungFreiwillig" : ' + ((obj.block2MuendlichePruefungFreiwillig === null) ? 'null' : obj.block2MuendlichePruefungFreiwillig.toString()) + ',';
		}
		if (obj.block2MuendlichePruefungReihenfolge !== undefined) {
			result += '"block2MuendlichePruefungReihenfolge" : ' + ((obj.block2MuendlichePruefungReihenfolge === null) ? 'null' : obj.block2MuendlichePruefungReihenfolge.toString()) + ',';
		}
		if (obj.block2MuendlichePruefungNotenpunkte !== undefined) {
			result += '"block2MuendlichePruefungNotenpunkte" : ' + ((obj.block2MuendlichePruefungNotenpunkte === null) ? 'null' : obj.block2MuendlichePruefungNotenpunkte.toString()) + ',';
		}
		if (obj.block2Punkte !== undefined) {
			result += '"block2Punkte" : ' + ((obj.block2Punkte === null) ? 'null' : obj.block2Punkte.toString()) + ',';
		}
		if (obj.halbjahre !== undefined) {
			result += '"halbjahre" : [ ';
			for (let i = 0; i < obj.halbjahre.size(); i++) {
				const elem = obj.halbjahre.get(i);
				result += SchuelerAbiturFachHalbjahr.transpilerToJSON(elem);
				if (i < obj.halbjahre.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_schueler_SchuelerAbiturFach(obj: unknown): SchuelerAbiturFach {
	return obj as SchuelerAbiturFach;
}
