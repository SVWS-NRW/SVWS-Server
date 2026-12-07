import { JavaObject } from '../../../java/lang/JavaObject';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { SchuelerAbiturFach } from '../../../core/data/schueler/SchuelerAbiturFach';

export class SchuelerAbitur extends JavaObject {

	/**
	 * Die ID des Schülers.
	 */
	public idSchueler: number = -1;

	/**
	 * Die ID des Schuljahresabschnitts, in dem die Abiturprüfung stattfindet.
	 */
	public idSchuljahresabschnitt: number | null = null;

	/**
	 * Die Summe der Fehlstunden.
	 */
	public fehlstundenSumme: number | null = null;

	/**
	 * Die Summe der unentschuldigten Fehlstunden.
	 */
	public fehlstundenSummeUnentschuldigt: number | null = null;

	/**
	 * Das Fach der Facharbeit (nur Berufliches Gymnasium).
	 */
	public facharbeitFach: string | null = null;

	/**
	 * Die Notenpunkte der Facharbeit (nur Berufliches Gymnasium).
	 */
	public facharbeitNotenpunkte: number | null = null;

	/**
	 * Das Thema des Projektkurses, am Beruflichen Gymnasium das Thema der Facharbeit.
	 */
	public projektkursThema: string | null = null;

	/**
	 * Gibt an, ob die zweite Fremdsprache aus der Sekundarstufe I manuell geprüft wurde.
	 */
	public fremdspracheSekIManuellGeprueft: boolean | null = null;

	/**
	 * Block I: die Anzahl der eingebrachten Kurse.
	 */
	public block1AnzahlKurse: number | null = null;

	/**
	 * Block I: die Anzahl der eingebrachten Defizite.
	 */
	public block1DefiziteGesamt: number | null = null;

	/**
	 * Block I: die Anzahl der Defizite in den Leistungskursen.
	 */
	public block1DefiziteLK: number | null = null;

	/**
	 * Block I: die Anzahl der Kurse mit 0 Punkten.
	 */
	public block1Defizite0Punkte: number | null = null;

	/**
	 * Block I: die normierte Punktsumme.
	 */
	public block1PunktSummeNormiert: number | null = null;

	/**
	 * Block I: der Notenpunktdurchschnitt der eingebrachten Kurse.
	 */
	public block1NotenpunkteDurchschnitt: number | null = null;

	/**
	 * Block I: die Summe der Notenpunkte aus den Grundkursen.
	 */
	public block1PunktSummeGK: number | null = null;

	/**
	 * Block I: die Summe der Notenpunkte aus den Leistungskursen.
	 */
	public block1PunktSummeLK: number | null = null;

	/**
	 * Block I: die Zulassung zur Abiturprüfung (+: zugelassen, -: nicht zugelassen, R: freiwilliger Rücktritt).
	 */
	public block1Zulassung: string | null = null;

	/**
	 * Die Art der besonderen Lernleistung (K: keine, P: Projektkurs, E: extern).
	 */
	public besondereLernleistungArt: string | null = null;

	/**
	 * Die Notenpunkte der besonderen Lernleistung in einfacher Wertung.
	 */
	public besondereLernleistungNotenpunkte: number | null = null;

	/**
	 * Das Thema der besonderen Lernleistung.
	 */
	public besondereLernleistungThema: string | null = null;

	/**
	 * Block II: die Punktsumme aus den Abiturprüfungen.
	 */
	public block2PunktSumme: number | null = null;

	/**
	 * Block II: die Anzahl der Defizite.
	 */
	public block2DefiziteGesamt: number | null = null;

	/**
	 * Block II: die Anzahl der Defizite in den Leistungskursfächern.
	 */
	public block2DefiziteLK: number | null = null;

	/**
	 * Gibt an, ob die Abiturprüfung bestanden wurde.
	 */
	public hatBestanden: boolean | null = null;

	/**
	 * Die Abiturnote.
	 */
	public note: string | null = null;

	/**
	 * Die Gesamtpunktzahl aus beiden Blöcken.
	 */
	public gesamtPunkte: number | null = null;

	/**
	 * Die Gesamtpunktzahl, ab der eine bessere Note erreicht würde.
	 */
	public verbesserungAbPunktzahl: number | null = null;

	/**
	 * Die Anzahl der Punkte, die zur nächstbesseren Note fehlen.
	 */
	public verbesserungBenoetigtePunkte: number | null = null;

	/**
	 * Die Fächer der Oberstufe mit den Abiturdaten.
	 */
	public faecher: List<SchuelerAbiturFach> = new ArrayList<SchuelerAbiturFach>();


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.schueler.SchuelerAbitur';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.schueler.SchuelerAbitur'].includes(name);
	}

	public static readonly class = new Class<SchuelerAbitur>('de.svws_nrw.core.data.schueler.SchuelerAbitur');

	public static transpilerFromJSON(json: string): SchuelerAbitur {
		const obj = JSON.parse(json) as Partial<SchuelerAbitur>;
		const result = new SchuelerAbitur();
		if (obj.idSchueler === undefined)
			throw new Error('invalid json format, missing attribute idSchueler');
		result.idSchueler = obj.idSchueler;
		result.idSchuljahresabschnitt = (obj.idSchuljahresabschnitt === undefined) ? null : obj.idSchuljahresabschnitt === null ? null : obj.idSchuljahresabschnitt;
		result.fehlstundenSumme = (obj.fehlstundenSumme === undefined) ? null : obj.fehlstundenSumme === null ? null : obj.fehlstundenSumme;
		result.fehlstundenSummeUnentschuldigt = (obj.fehlstundenSummeUnentschuldigt === undefined) ? null : obj.fehlstundenSummeUnentschuldigt === null ? null : obj.fehlstundenSummeUnentschuldigt;
		result.facharbeitFach = (obj.facharbeitFach === undefined) ? null : obj.facharbeitFach === null ? null : obj.facharbeitFach;
		result.facharbeitNotenpunkte = (obj.facharbeitNotenpunkte === undefined) ? null : obj.facharbeitNotenpunkte === null ? null : obj.facharbeitNotenpunkte;
		result.projektkursThema = (obj.projektkursThema === undefined) ? null : obj.projektkursThema === null ? null : obj.projektkursThema;
		result.fremdspracheSekIManuellGeprueft = (obj.fremdspracheSekIManuellGeprueft === undefined) ? null : obj.fremdspracheSekIManuellGeprueft === null ? null : obj.fremdspracheSekIManuellGeprueft;
		result.block1AnzahlKurse = (obj.block1AnzahlKurse === undefined) ? null : obj.block1AnzahlKurse === null ? null : obj.block1AnzahlKurse;
		result.block1DefiziteGesamt = (obj.block1DefiziteGesamt === undefined) ? null : obj.block1DefiziteGesamt === null ? null : obj.block1DefiziteGesamt;
		result.block1DefiziteLK = (obj.block1DefiziteLK === undefined) ? null : obj.block1DefiziteLK === null ? null : obj.block1DefiziteLK;
		result.block1Defizite0Punkte = (obj.block1Defizite0Punkte === undefined) ? null : obj.block1Defizite0Punkte === null ? null : obj.block1Defizite0Punkte;
		result.block1PunktSummeNormiert = (obj.block1PunktSummeNormiert === undefined) ? null : obj.block1PunktSummeNormiert === null ? null : obj.block1PunktSummeNormiert;
		result.block1NotenpunkteDurchschnitt = (obj.block1NotenpunkteDurchschnitt === undefined) ? null : obj.block1NotenpunkteDurchschnitt === null ? null : obj.block1NotenpunkteDurchschnitt;
		result.block1PunktSummeGK = (obj.block1PunktSummeGK === undefined) ? null : obj.block1PunktSummeGK === null ? null : obj.block1PunktSummeGK;
		result.block1PunktSummeLK = (obj.block1PunktSummeLK === undefined) ? null : obj.block1PunktSummeLK === null ? null : obj.block1PunktSummeLK;
		result.block1Zulassung = (obj.block1Zulassung === undefined) ? null : obj.block1Zulassung === null ? null : obj.block1Zulassung;
		result.besondereLernleistungArt = (obj.besondereLernleistungArt === undefined) ? null : obj.besondereLernleistungArt === null ? null : obj.besondereLernleistungArt;
		result.besondereLernleistungNotenpunkte = (obj.besondereLernleistungNotenpunkte === undefined) ? null : obj.besondereLernleistungNotenpunkte === null ? null : obj.besondereLernleistungNotenpunkte;
		result.besondereLernleistungThema = (obj.besondereLernleistungThema === undefined) ? null : obj.besondereLernleistungThema === null ? null : obj.besondereLernleistungThema;
		result.block2PunktSumme = (obj.block2PunktSumme === undefined) ? null : obj.block2PunktSumme === null ? null : obj.block2PunktSumme;
		result.block2DefiziteGesamt = (obj.block2DefiziteGesamt === undefined) ? null : obj.block2DefiziteGesamt === null ? null : obj.block2DefiziteGesamt;
		result.block2DefiziteLK = (obj.block2DefiziteLK === undefined) ? null : obj.block2DefiziteLK === null ? null : obj.block2DefiziteLK;
		result.hatBestanden = (obj.hatBestanden === undefined) ? null : obj.hatBestanden === null ? null : obj.hatBestanden;
		result.note = (obj.note === undefined) ? null : obj.note === null ? null : obj.note;
		result.gesamtPunkte = (obj.gesamtPunkte === undefined) ? null : obj.gesamtPunkte === null ? null : obj.gesamtPunkte;
		result.verbesserungAbPunktzahl = (obj.verbesserungAbPunktzahl === undefined) ? null : obj.verbesserungAbPunktzahl === null ? null : obj.verbesserungAbPunktzahl;
		result.verbesserungBenoetigtePunkte = (obj.verbesserungBenoetigtePunkte === undefined) ? null : obj.verbesserungBenoetigtePunkte === null ? null : obj.verbesserungBenoetigtePunkte;
		if (obj.faecher !== undefined) {
			for (const elem of obj.faecher) {
				result.faecher.add(SchuelerAbiturFach.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: SchuelerAbitur): string {
		let result = '{';
		result += '"idSchueler" : ' + obj.idSchueler.toString() + ',';
		result += '"idSchuljahresabschnitt" : ' + ((obj.idSchuljahresabschnitt === null) ? 'null' : obj.idSchuljahresabschnitt.toString()) + ',';
		result += '"fehlstundenSumme" : ' + ((obj.fehlstundenSumme === null) ? 'null' : obj.fehlstundenSumme.toString()) + ',';
		result += '"fehlstundenSummeUnentschuldigt" : ' + ((obj.fehlstundenSummeUnentschuldigt === null) ? 'null' : obj.fehlstundenSummeUnentschuldigt.toString()) + ',';
		result += '"facharbeitFach" : ' + ((obj.facharbeitFach === null) ? 'null' : JSON.stringify(obj.facharbeitFach)) + ',';
		result += '"facharbeitNotenpunkte" : ' + ((obj.facharbeitNotenpunkte === null) ? 'null' : obj.facharbeitNotenpunkte.toString()) + ',';
		result += '"projektkursThema" : ' + ((obj.projektkursThema === null) ? 'null' : JSON.stringify(obj.projektkursThema)) + ',';
		result += '"fremdspracheSekIManuellGeprueft" : ' + ((obj.fremdspracheSekIManuellGeprueft === null) ? 'null' : obj.fremdspracheSekIManuellGeprueft.toString()) + ',';
		result += '"block1AnzahlKurse" : ' + ((obj.block1AnzahlKurse === null) ? 'null' : obj.block1AnzahlKurse.toString()) + ',';
		result += '"block1DefiziteGesamt" : ' + ((obj.block1DefiziteGesamt === null) ? 'null' : obj.block1DefiziteGesamt.toString()) + ',';
		result += '"block1DefiziteLK" : ' + ((obj.block1DefiziteLK === null) ? 'null' : obj.block1DefiziteLK.toString()) + ',';
		result += '"block1Defizite0Punkte" : ' + ((obj.block1Defizite0Punkte === null) ? 'null' : obj.block1Defizite0Punkte.toString()) + ',';
		result += '"block1PunktSummeNormiert" : ' + ((obj.block1PunktSummeNormiert === null) ? 'null' : obj.block1PunktSummeNormiert.toString()) + ',';
		result += '"block1NotenpunkteDurchschnitt" : ' + ((obj.block1NotenpunkteDurchschnitt === null) ? 'null' : obj.block1NotenpunkteDurchschnitt.toString()) + ',';
		result += '"block1PunktSummeGK" : ' + ((obj.block1PunktSummeGK === null) ? 'null' : obj.block1PunktSummeGK.toString()) + ',';
		result += '"block1PunktSummeLK" : ' + ((obj.block1PunktSummeLK === null) ? 'null' : obj.block1PunktSummeLK.toString()) + ',';
		result += '"block1Zulassung" : ' + ((obj.block1Zulassung === null) ? 'null' : JSON.stringify(obj.block1Zulassung)) + ',';
		result += '"besondereLernleistungArt" : ' + ((obj.besondereLernleistungArt === null) ? 'null' : JSON.stringify(obj.besondereLernleistungArt)) + ',';
		result += '"besondereLernleistungNotenpunkte" : ' + ((obj.besondereLernleistungNotenpunkte === null) ? 'null' : obj.besondereLernleistungNotenpunkte.toString()) + ',';
		result += '"besondereLernleistungThema" : ' + ((obj.besondereLernleistungThema === null) ? 'null' : JSON.stringify(obj.besondereLernleistungThema)) + ',';
		result += '"block2PunktSumme" : ' + ((obj.block2PunktSumme === null) ? 'null' : obj.block2PunktSumme.toString()) + ',';
		result += '"block2DefiziteGesamt" : ' + ((obj.block2DefiziteGesamt === null) ? 'null' : obj.block2DefiziteGesamt.toString()) + ',';
		result += '"block2DefiziteLK" : ' + ((obj.block2DefiziteLK === null) ? 'null' : obj.block2DefiziteLK.toString()) + ',';
		result += '"hatBestanden" : ' + ((obj.hatBestanden === null) ? 'null' : obj.hatBestanden.toString()) + ',';
		result += '"note" : ' + ((obj.note === null) ? 'null' : JSON.stringify(obj.note)) + ',';
		result += '"gesamtPunkte" : ' + ((obj.gesamtPunkte === null) ? 'null' : obj.gesamtPunkte.toString()) + ',';
		result += '"verbesserungAbPunktzahl" : ' + ((obj.verbesserungAbPunktzahl === null) ? 'null' : obj.verbesserungAbPunktzahl.toString()) + ',';
		result += '"verbesserungBenoetigtePunkte" : ' + ((obj.verbesserungBenoetigtePunkte === null) ? 'null' : obj.verbesserungBenoetigtePunkte.toString()) + ',';
		result += '"faecher" : [ ';
		for (let i = 0; i < obj.faecher.size(); i++) {
			const elem = obj.faecher.get(i);
			result += SchuelerAbiturFach.transpilerToJSON(elem);
			if (i < obj.faecher.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuelerAbitur>): string {
		let result = '{';
		if (obj.idSchueler !== undefined) {
			result += '"idSchueler" : ' + obj.idSchueler.toString() + ',';
		}
		if (obj.idSchuljahresabschnitt !== undefined) {
			result += '"idSchuljahresabschnitt" : ' + ((obj.idSchuljahresabschnitt === null) ? 'null' : obj.idSchuljahresabschnitt.toString()) + ',';
		}
		if (obj.fehlstundenSumme !== undefined) {
			result += '"fehlstundenSumme" : ' + ((obj.fehlstundenSumme === null) ? 'null' : obj.fehlstundenSumme.toString()) + ',';
		}
		if (obj.fehlstundenSummeUnentschuldigt !== undefined) {
			result += '"fehlstundenSummeUnentschuldigt" : ' + ((obj.fehlstundenSummeUnentschuldigt === null) ? 'null' : obj.fehlstundenSummeUnentschuldigt.toString()) + ',';
		}
		if (obj.facharbeitFach !== undefined) {
			result += '"facharbeitFach" : ' + ((obj.facharbeitFach === null) ? 'null' : JSON.stringify(obj.facharbeitFach)) + ',';
		}
		if (obj.facharbeitNotenpunkte !== undefined) {
			result += '"facharbeitNotenpunkte" : ' + ((obj.facharbeitNotenpunkte === null) ? 'null' : obj.facharbeitNotenpunkte.toString()) + ',';
		}
		if (obj.projektkursThema !== undefined) {
			result += '"projektkursThema" : ' + ((obj.projektkursThema === null) ? 'null' : JSON.stringify(obj.projektkursThema)) + ',';
		}
		if (obj.fremdspracheSekIManuellGeprueft !== undefined) {
			result += '"fremdspracheSekIManuellGeprueft" : ' + ((obj.fremdspracheSekIManuellGeprueft === null) ? 'null' : obj.fremdspracheSekIManuellGeprueft.toString()) + ',';
		}
		if (obj.block1AnzahlKurse !== undefined) {
			result += '"block1AnzahlKurse" : ' + ((obj.block1AnzahlKurse === null) ? 'null' : obj.block1AnzahlKurse.toString()) + ',';
		}
		if (obj.block1DefiziteGesamt !== undefined) {
			result += '"block1DefiziteGesamt" : ' + ((obj.block1DefiziteGesamt === null) ? 'null' : obj.block1DefiziteGesamt.toString()) + ',';
		}
		if (obj.block1DefiziteLK !== undefined) {
			result += '"block1DefiziteLK" : ' + ((obj.block1DefiziteLK === null) ? 'null' : obj.block1DefiziteLK.toString()) + ',';
		}
		if (obj.block1Defizite0Punkte !== undefined) {
			result += '"block1Defizite0Punkte" : ' + ((obj.block1Defizite0Punkte === null) ? 'null' : obj.block1Defizite0Punkte.toString()) + ',';
		}
		if (obj.block1PunktSummeNormiert !== undefined) {
			result += '"block1PunktSummeNormiert" : ' + ((obj.block1PunktSummeNormiert === null) ? 'null' : obj.block1PunktSummeNormiert.toString()) + ',';
		}
		if (obj.block1NotenpunkteDurchschnitt !== undefined) {
			result += '"block1NotenpunkteDurchschnitt" : ' + ((obj.block1NotenpunkteDurchschnitt === null) ? 'null' : obj.block1NotenpunkteDurchschnitt.toString()) + ',';
		}
		if (obj.block1PunktSummeGK !== undefined) {
			result += '"block1PunktSummeGK" : ' + ((obj.block1PunktSummeGK === null) ? 'null' : obj.block1PunktSummeGK.toString()) + ',';
		}
		if (obj.block1PunktSummeLK !== undefined) {
			result += '"block1PunktSummeLK" : ' + ((obj.block1PunktSummeLK === null) ? 'null' : obj.block1PunktSummeLK.toString()) + ',';
		}
		if (obj.block1Zulassung !== undefined) {
			result += '"block1Zulassung" : ' + ((obj.block1Zulassung === null) ? 'null' : JSON.stringify(obj.block1Zulassung)) + ',';
		}
		if (obj.besondereLernleistungArt !== undefined) {
			result += '"besondereLernleistungArt" : ' + ((obj.besondereLernleistungArt === null) ? 'null' : JSON.stringify(obj.besondereLernleistungArt)) + ',';
		}
		if (obj.besondereLernleistungNotenpunkte !== undefined) {
			result += '"besondereLernleistungNotenpunkte" : ' + ((obj.besondereLernleistungNotenpunkte === null) ? 'null' : obj.besondereLernleistungNotenpunkte.toString()) + ',';
		}
		if (obj.besondereLernleistungThema !== undefined) {
			result += '"besondereLernleistungThema" : ' + ((obj.besondereLernleistungThema === null) ? 'null' : JSON.stringify(obj.besondereLernleistungThema)) + ',';
		}
		if (obj.block2PunktSumme !== undefined) {
			result += '"block2PunktSumme" : ' + ((obj.block2PunktSumme === null) ? 'null' : obj.block2PunktSumme.toString()) + ',';
		}
		if (obj.block2DefiziteGesamt !== undefined) {
			result += '"block2DefiziteGesamt" : ' + ((obj.block2DefiziteGesamt === null) ? 'null' : obj.block2DefiziteGesamt.toString()) + ',';
		}
		if (obj.block2DefiziteLK !== undefined) {
			result += '"block2DefiziteLK" : ' + ((obj.block2DefiziteLK === null) ? 'null' : obj.block2DefiziteLK.toString()) + ',';
		}
		if (obj.hatBestanden !== undefined) {
			result += '"hatBestanden" : ' + ((obj.hatBestanden === null) ? 'null' : obj.hatBestanden.toString()) + ',';
		}
		if (obj.note !== undefined) {
			result += '"note" : ' + ((obj.note === null) ? 'null' : JSON.stringify(obj.note)) + ',';
		}
		if (obj.gesamtPunkte !== undefined) {
			result += '"gesamtPunkte" : ' + ((obj.gesamtPunkte === null) ? 'null' : obj.gesamtPunkte.toString()) + ',';
		}
		if (obj.verbesserungAbPunktzahl !== undefined) {
			result += '"verbesserungAbPunktzahl" : ' + ((obj.verbesserungAbPunktzahl === null) ? 'null' : obj.verbesserungAbPunktzahl.toString()) + ',';
		}
		if (obj.verbesserungBenoetigtePunkte !== undefined) {
			result += '"verbesserungBenoetigtePunkte" : ' + ((obj.verbesserungBenoetigtePunkte === null) ? 'null' : obj.verbesserungBenoetigtePunkte.toString()) + ',';
		}
		if (obj.faecher !== undefined) {
			result += '"faecher" : [ ';
			for (let i = 0; i < obj.faecher.size(); i++) {
				const elem = obj.faecher.get(i);
				result += SchuelerAbiturFach.transpilerToJSON(elem);
				if (i < obj.faecher.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_schueler_SchuelerAbitur(obj: unknown): SchuelerAbitur {
	return obj as SchuelerAbitur;
}
