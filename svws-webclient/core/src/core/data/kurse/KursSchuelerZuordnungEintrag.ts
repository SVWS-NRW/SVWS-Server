import { JavaObject } from '../../../java/lang/JavaObject';
import { Class } from '../../../java/lang/Class';

export class KursSchuelerZuordnungEintrag extends JavaObject {

	/**
	 * Die ID des Schülers.
	 */
	public idSchueler: number = -1;

	/**
	 * Der Nachname des Schülers.
	 */
	public nachname: string = "";

	/**
	 * Der Vorname des Schülers.
	 */
	public vorname: string = "";

	/**
	 * Die ID des Status des Schülers.
	 */
	public status: number = -1;

	/**
	 * Die ID des aktuellen Lernabschnitts des Schülers.
	 */
	public idLernabschnitt: number = -1;

	/**
	 * Die ID der Klasse des Lernabschnitts oder null.
	 */
	public idKlasse: number | null = null;

	/**
	 * Das Kürzel der Klasse des Lernabschnitts oder null.
	 */
	public klasse: string | null = null;

	/**
	 * Die ID des Jahrgangs des Lernabschnitts oder null.
	 */
	public idJahrgang: number | null = null;

	/**
	 * Das Kürzel des Jahrgangs des Lernabschnitts oder null.
	 */
	public jahrgang: string | null = null;

	/**
	 *  Die ID der Leistungsdaten im Fach des Kurses: bei einem Schüler des Kurses die Leistungsdaten im Kurs, sonst die Leistungsdaten
	 *  im Fach ohne Kurs bzw. in einem anderen Kurs, sofern vorhanden.
	 */
	public idLeistungsdaten: number | null = null;

	/**
	 * Die Kursart der Leistungsdaten im Fach des Kurses (z.B. E oder G bei einem Differenzierungskurs) oder null.
	 */
	public kursart: string | null = null;

	/**
	 * Das Abiturfach der Leistungsdaten bzw. der Fachwahl in der gymnasialen Oberstufe oder null.
	 */
	public abiturfach: string | null = null;

	/**
	 * Die ID eines anderen Kurses, in dem der Schüler das Fach des Kurses hat, oder null.
	 */
	public idAndererKurs: number | null = null;

	/**
	 * Das Kürzel eines anderen Kurses, in dem der Schüler das Fach des Kurses hat, oder null.
	 */
	public andererKurs: string | null = null;

	/**
	 * Gibt an, ob der Schüler Leistungsdaten im Fach des Kurses ohne Kurs hat.
	 */
	public hatFachOhneKurs: boolean = false;

	/**
	 *  Gibt an, ob in den Leistungsdaten bereits Daten erfasst sind (Note, Quartalsnote, Note des Berufsabschlusses, benotete
	 *  Teilleistungen, fachbezogene Bemerkungen, Mahnung oder Fehlstunden): bei Schülern im Kurs in den Leistungsdaten im Kurs, bei den
	 *  übrigen Schülern in den Leistungsdaten des anderen Kurses im Fach, die beim Zuordnen mit Kurswechsel den Kurs wechseln würden.
	 */
	public hatErfassteDaten: boolean = false;

	/**
	 *  Gibt in der gymnasialen Oberstufe an, ob die Fachwahl der Laufbahnplanung im Halbjahr des Lernabschnitts zum Kurs passt.
	 *  Außerhalb der gymnasialen Oberstufe ist der Wert null.
	 */
	public hatFachwahl: boolean | null = null;

	/**
	 *  Die Kursart, die sich in der gymnasialen Oberstufe aus der passenden Fachwahl ergibt (z.B. GKS oder AB3 bei einem Grundkurs,
	 *  LK1 oder LK2 bei einem Leistungskurs). Ohne passende Fachwahl oder bei Kursen, deren Kursart sich nicht umschalten lässt, ist der
	 *  Wert null.
	 */
	public kursartFachwahl: string | null = null;

	/**
	 * Die Kursart E oder G im Fach des Kurses im Vorjahr bei einem Differenzierungskurs, sonst null.
	 */
	public kursartVorjahr: string | null = null;


	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.kurse.KursSchuelerZuordnungEintrag';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.kurse.KursSchuelerZuordnungEintrag'].includes(name);
	}

	public static readonly class = new Class<KursSchuelerZuordnungEintrag>('de.svws_nrw.core.data.kurse.KursSchuelerZuordnungEintrag');

	public static transpilerFromJSON(json: string): KursSchuelerZuordnungEintrag {
		const obj = JSON.parse(json) as Partial<KursSchuelerZuordnungEintrag>;
		const result = new KursSchuelerZuordnungEintrag();
		if (obj.idSchueler === undefined)
			throw new Error('invalid json format, missing attribute idSchueler');
		result.idSchueler = obj.idSchueler;
		if (obj.nachname === undefined)
			throw new Error('invalid json format, missing attribute nachname');
		result.nachname = obj.nachname;
		if (obj.vorname === undefined)
			throw new Error('invalid json format, missing attribute vorname');
		result.vorname = obj.vorname;
		if (obj.status === undefined)
			throw new Error('invalid json format, missing attribute status');
		result.status = obj.status;
		if (obj.idLernabschnitt === undefined)
			throw new Error('invalid json format, missing attribute idLernabschnitt');
		result.idLernabschnitt = obj.idLernabschnitt;
		result.idKlasse = (obj.idKlasse === undefined) ? null : obj.idKlasse === null ? null : obj.idKlasse;
		result.klasse = (obj.klasse === undefined) ? null : obj.klasse === null ? null : obj.klasse;
		result.idJahrgang = (obj.idJahrgang === undefined) ? null : obj.idJahrgang === null ? null : obj.idJahrgang;
		result.jahrgang = (obj.jahrgang === undefined) ? null : obj.jahrgang === null ? null : obj.jahrgang;
		result.idLeistungsdaten = (obj.idLeistungsdaten === undefined) ? null : obj.idLeistungsdaten === null ? null : obj.idLeistungsdaten;
		result.kursart = (obj.kursart === undefined) ? null : obj.kursart === null ? null : obj.kursart;
		result.abiturfach = (obj.abiturfach === undefined) ? null : obj.abiturfach === null ? null : obj.abiturfach;
		result.idAndererKurs = (obj.idAndererKurs === undefined) ? null : obj.idAndererKurs === null ? null : obj.idAndererKurs;
		result.andererKurs = (obj.andererKurs === undefined) ? null : obj.andererKurs === null ? null : obj.andererKurs;
		if (obj.hatFachOhneKurs === undefined)
			throw new Error('invalid json format, missing attribute hatFachOhneKurs');
		result.hatFachOhneKurs = obj.hatFachOhneKurs;
		if (obj.hatErfassteDaten === undefined)
			throw new Error('invalid json format, missing attribute hatErfassteDaten');
		result.hatErfassteDaten = obj.hatErfassteDaten;
		result.hatFachwahl = (obj.hatFachwahl === undefined) ? null : obj.hatFachwahl === null ? null : obj.hatFachwahl;
		result.kursartFachwahl = (obj.kursartFachwahl === undefined) ? null : obj.kursartFachwahl === null ? null : obj.kursartFachwahl;
		result.kursartVorjahr = (obj.kursartVorjahr === undefined) ? null : obj.kursartVorjahr === null ? null : obj.kursartVorjahr;
		return result;
	}

	public static transpilerToJSON(obj: KursSchuelerZuordnungEintrag): string {
		let result = '{';
		result += '"idSchueler" : ' + obj.idSchueler.toString() + ',';
		result += '"nachname" : ' + JSON.stringify(obj.nachname) + ',';
		result += '"vorname" : ' + JSON.stringify(obj.vorname) + ',';
		result += '"status" : ' + obj.status.toString() + ',';
		result += '"idLernabschnitt" : ' + obj.idLernabschnitt.toString() + ',';
		result += '"idKlasse" : ' + ((obj.idKlasse === null) ? 'null' : obj.idKlasse.toString()) + ',';
		result += '"klasse" : ' + ((obj.klasse === null) ? 'null' : JSON.stringify(obj.klasse)) + ',';
		result += '"idJahrgang" : ' + ((obj.idJahrgang === null) ? 'null' : obj.idJahrgang.toString()) + ',';
		result += '"jahrgang" : ' + ((obj.jahrgang === null) ? 'null' : JSON.stringify(obj.jahrgang)) + ',';
		result += '"idLeistungsdaten" : ' + ((obj.idLeistungsdaten === null) ? 'null' : obj.idLeistungsdaten.toString()) + ',';
		result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		result += '"abiturfach" : ' + ((obj.abiturfach === null) ? 'null' : JSON.stringify(obj.abiturfach)) + ',';
		result += '"idAndererKurs" : ' + ((obj.idAndererKurs === null) ? 'null' : obj.idAndererKurs.toString()) + ',';
		result += '"andererKurs" : ' + ((obj.andererKurs === null) ? 'null' : JSON.stringify(obj.andererKurs)) + ',';
		result += '"hatFachOhneKurs" : ' + obj.hatFachOhneKurs.toString() + ',';
		result += '"hatErfassteDaten" : ' + obj.hatErfassteDaten.toString() + ',';
		result += '"hatFachwahl" : ' + ((obj.hatFachwahl === null) ? 'null' : obj.hatFachwahl.toString()) + ',';
		result += '"kursartFachwahl" : ' + ((obj.kursartFachwahl === null) ? 'null' : JSON.stringify(obj.kursartFachwahl)) + ',';
		result += '"kursartVorjahr" : ' + ((obj.kursartVorjahr === null) ? 'null' : JSON.stringify(obj.kursartVorjahr)) + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<KursSchuelerZuordnungEintrag>): string {
		let result = '{';
		if (obj.idSchueler !== undefined) {
			result += '"idSchueler" : ' + obj.idSchueler.toString() + ',';
		}
		if (obj.nachname !== undefined) {
			result += '"nachname" : ' + JSON.stringify(obj.nachname) + ',';
		}
		if (obj.vorname !== undefined) {
			result += '"vorname" : ' + JSON.stringify(obj.vorname) + ',';
		}
		if (obj.status !== undefined) {
			result += '"status" : ' + obj.status.toString() + ',';
		}
		if (obj.idLernabschnitt !== undefined) {
			result += '"idLernabschnitt" : ' + obj.idLernabschnitt.toString() + ',';
		}
		if (obj.idKlasse !== undefined) {
			result += '"idKlasse" : ' + ((obj.idKlasse === null) ? 'null' : obj.idKlasse.toString()) + ',';
		}
		if (obj.klasse !== undefined) {
			result += '"klasse" : ' + ((obj.klasse === null) ? 'null' : JSON.stringify(obj.klasse)) + ',';
		}
		if (obj.idJahrgang !== undefined) {
			result += '"idJahrgang" : ' + ((obj.idJahrgang === null) ? 'null' : obj.idJahrgang.toString()) + ',';
		}
		if (obj.jahrgang !== undefined) {
			result += '"jahrgang" : ' + ((obj.jahrgang === null) ? 'null' : JSON.stringify(obj.jahrgang)) + ',';
		}
		if (obj.idLeistungsdaten !== undefined) {
			result += '"idLeistungsdaten" : ' + ((obj.idLeistungsdaten === null) ? 'null' : obj.idLeistungsdaten.toString()) + ',';
		}
		if (obj.kursart !== undefined) {
			result += '"kursart" : ' + ((obj.kursart === null) ? 'null' : JSON.stringify(obj.kursart)) + ',';
		}
		if (obj.abiturfach !== undefined) {
			result += '"abiturfach" : ' + ((obj.abiturfach === null) ? 'null' : JSON.stringify(obj.abiturfach)) + ',';
		}
		if (obj.idAndererKurs !== undefined) {
			result += '"idAndererKurs" : ' + ((obj.idAndererKurs === null) ? 'null' : obj.idAndererKurs.toString()) + ',';
		}
		if (obj.andererKurs !== undefined) {
			result += '"andererKurs" : ' + ((obj.andererKurs === null) ? 'null' : JSON.stringify(obj.andererKurs)) + ',';
		}
		if (obj.hatFachOhneKurs !== undefined) {
			result += '"hatFachOhneKurs" : ' + obj.hatFachOhneKurs.toString() + ',';
		}
		if (obj.hatErfassteDaten !== undefined) {
			result += '"hatErfassteDaten" : ' + obj.hatErfassteDaten.toString() + ',';
		}
		if (obj.hatFachwahl !== undefined) {
			result += '"hatFachwahl" : ' + ((obj.hatFachwahl === null) ? 'null' : obj.hatFachwahl.toString()) + ',';
		}
		if (obj.kursartFachwahl !== undefined) {
			result += '"kursartFachwahl" : ' + ((obj.kursartFachwahl === null) ? 'null' : JSON.stringify(obj.kursartFachwahl)) + ',';
		}
		if (obj.kursartVorjahr !== undefined) {
			result += '"kursartVorjahr" : ' + ((obj.kursartVorjahr === null) ? 'null' : JSON.stringify(obj.kursartVorjahr)) + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_core_data_kurse_KursSchuelerZuordnungEintrag(obj: unknown): KursSchuelerZuordnungEintrag {
	return obj as KursSchuelerZuordnungEintrag;
}
