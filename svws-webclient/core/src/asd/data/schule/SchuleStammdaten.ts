import { JavaObject } from '../../../java/lang/JavaObject';
import { SchuleAbschnitte } from '../../../asd/data/schule/SchuleAbschnitte';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { SchuleSchulgliederung } from '../../../asd/data/schule/SchuleSchulgliederung';
import { Schuljahresabschnitt } from '../../../asd/data/schule/Schuljahresabschnitt';

export class SchuleStammdaten extends JavaObject {

	/**
	 * Die eindeutige Schulnummer der Schule
	 */
	public schulNr: number = 0;

	/**
	 * Die Schulform der Schule
	 */
	public schulform: string = "";

	/**
	 * Der erste Teil (von dreien) der Bezeichnung der Schule
	 */
	public bezeichnung1: string = "";

	/**
	 * Der zweite Teil (von dreien) der Bezeichnung der Schule
	 */
	public bezeichnung2: string | null = null;

	/**
	 * Der dritte Teil (von dreien) der Bezeichnung der Schule
	 */
	public bezeichnung3: string | null = null;

	/**
	 * Der Straßenname der Straße in der die Schule liegt.
	 */
	public strassenname: string | null = null;

	/**
	 * Die Hausnummer zur Straße in der die Schule liegt.
	 */
	public hausnummer: string | null = null;

	/**
	 * Ggf. der Hausnummerzusatz zur Straße in der die Schule liegt.
	 */
	public hausnummerZusatz: string | null = null;

	/**
	 * Die Postleitzahl des Gebietes in dem die Schule liegt.
	 */
	public plz: string | null = null;

	/**
	 * Der Ort in dem die Schule liegt.
	 */
	public ort: string | null = null;

	/**
	 * Die Telefonnummer der Schule.
	 */
	public telefon: string | null = null;

	/**
	 * Die Faxnummer der Schule.
	 */
	public fax: string | null = null;

	/**
	 * Die Mailadresse der Schule.
	 */
	public email: string | null = null;

	/**
	 * Die Adresse der Homepage der Schule (Domain-Name)
	 */
	public webAdresse: string | null = null;

	/**
	 * Die ID des Schuljahresabschnittes, in welchem sich die Schule befindet.
	 */
	public idSchuljahresabschnitt: number = 0;

	/**
	 * Die Anzahl der Abschnitte pro Jahrgangsstufe.
	 */
	public anzJGS_Jahr: number = 0;

	/**
	 * Die Informationen zu den Abschnitten pro Jahr. (meist Halbjahre (2) oder Quartale (4)
	 */
	public schuleAbschnitte: SchuleAbschnitte = new SchuleAbschnitte();

	/**
	 * Die Dauer einer Unterrichtseinheit in Minuten.
	 */
	public dauerUnterrichtseinheit: number = 0;

	/**
	 * Die ID der Form des gebundenen Ganztags
	 */
	public idGebundenerGanztag: number = 0;

	/**
	 * Gibt an, ob ein offener Ganztag angeboten wird
	 */
	public istOffenerGanztag: boolean = false;

	/**
	 * Die ID der Form des offenen Ganztags
	 */
	public idFormOffenerGanztag: number = 0;

	/**
	 * Gibt an, ob die Schule in einer Justizvollzugsanstalt unterrichtet
	 */
	public istJva: boolean = false;

	/**
	 * Die ID der Form des bilingualen Unterrichts
	 */
	public idBilingualerUnterricht: number = 0;

	/**
	 * Gibt an, ob eine Realschule einen Hauptschulbildungsgang anbietet
	 */
	public hatRealschuleHauptschulbildungsgang: boolean = false;

	/**
	 * Gibt an, ob an der Schule eine konfessionelle Kooperation vorhanden ist
	 */
	public hatKonfessionelleKooperation: boolean = false;

	/**
	 * Die ID der Form der Talentschule
	 */
	public idTalentschule: number = 0;

	/**
	 * Die ID der Art der Reformpädagogik, nach der an der Schule unterrichtet wird
	 */
	public idReformpaedagogik: number = 0;

	/**
	 * Die Liste der Schuljahresabschnitte, welche an der Schule definiert sind.
	 */
	public readonly abschnitte: List<Schuljahresabschnitt> = new ArrayList<Schuljahresabschnitt>();

	/**
	 * Die Liste der Schulgliederungen, welche an der Schule vorhanden sind.
	 */
	public readonly schulgliederungen: List<SchuleSchulgliederung> = new ArrayList<SchuleSchulgliederung>();


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.asd.data.schule.SchuleStammdaten';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.asd.data.schule.SchuleStammdaten'].includes(name);
	}

	public static readonly class = new Class<SchuleStammdaten>('de.svws_nrw.asd.data.schule.SchuleStammdaten');

	public static transpilerFromJSON(json: string): SchuleStammdaten {
		const obj = JSON.parse(json) as Partial<SchuleStammdaten>;
		const result = new SchuleStammdaten();
		if (obj.schulNr === undefined)
			throw new Error('invalid json format, missing attribute schulNr');
		result.schulNr = obj.schulNr;
		if (obj.schulform === undefined)
			throw new Error('invalid json format, missing attribute schulform');
		result.schulform = obj.schulform;
		if (obj.bezeichnung1 === undefined)
			throw new Error('invalid json format, missing attribute bezeichnung1');
		result.bezeichnung1 = obj.bezeichnung1;
		result.bezeichnung2 = (obj.bezeichnung2 === undefined) ? null : obj.bezeichnung2 === null ? null : obj.bezeichnung2;
		result.bezeichnung3 = (obj.bezeichnung3 === undefined) ? null : obj.bezeichnung3 === null ? null : obj.bezeichnung3;
		result.strassenname = (obj.strassenname === undefined) ? null : obj.strassenname === null ? null : obj.strassenname;
		result.hausnummer = (obj.hausnummer === undefined) ? null : obj.hausnummer === null ? null : obj.hausnummer;
		result.hausnummerZusatz = (obj.hausnummerZusatz === undefined) ? null : obj.hausnummerZusatz === null ? null : obj.hausnummerZusatz;
		result.plz = (obj.plz === undefined) ? null : obj.plz === null ? null : obj.plz;
		result.ort = (obj.ort === undefined) ? null : obj.ort === null ? null : obj.ort;
		result.telefon = (obj.telefon === undefined) ? null : obj.telefon === null ? null : obj.telefon;
		result.fax = (obj.fax === undefined) ? null : obj.fax === null ? null : obj.fax;
		result.email = (obj.email === undefined) ? null : obj.email === null ? null : obj.email;
		result.webAdresse = (obj.webAdresse === undefined) ? null : obj.webAdresse === null ? null : obj.webAdresse;
		if (obj.idSchuljahresabschnitt === undefined)
			throw new Error('invalid json format, missing attribute idSchuljahresabschnitt');
		result.idSchuljahresabschnitt = obj.idSchuljahresabschnitt;
		if (obj.anzJGS_Jahr === undefined)
			throw new Error('invalid json format, missing attribute anzJGS_Jahr');
		result.anzJGS_Jahr = obj.anzJGS_Jahr;
		if (obj.schuleAbschnitte === undefined)
			throw new Error('invalid json format, missing attribute schuleAbschnitte');
		result.schuleAbschnitte = SchuleAbschnitte.transpilerFromJSON(JSON.stringify(obj.schuleAbschnitte));
		if (obj.dauerUnterrichtseinheit === undefined)
			throw new Error('invalid json format, missing attribute dauerUnterrichtseinheit');
		result.dauerUnterrichtseinheit = obj.dauerUnterrichtseinheit;
		if (obj.idGebundenerGanztag === undefined)
			throw new Error('invalid json format, missing attribute idGebundenerGanztag');
		result.idGebundenerGanztag = obj.idGebundenerGanztag;
		if (obj.istOffenerGanztag === undefined)
			throw new Error('invalid json format, missing attribute istOffenerGanztag');
		result.istOffenerGanztag = obj.istOffenerGanztag;
		if (obj.idFormOffenerGanztag === undefined)
			throw new Error('invalid json format, missing attribute idFormOffenerGanztag');
		result.idFormOffenerGanztag = obj.idFormOffenerGanztag;
		if (obj.istJva === undefined)
			throw new Error('invalid json format, missing attribute istJva');
		result.istJva = obj.istJva;
		if (obj.idBilingualerUnterricht === undefined)
			throw new Error('invalid json format, missing attribute idBilingualerUnterricht');
		result.idBilingualerUnterricht = obj.idBilingualerUnterricht;
		if (obj.hatRealschuleHauptschulbildungsgang === undefined)
			throw new Error('invalid json format, missing attribute hatRealschuleHauptschulbildungsgang');
		result.hatRealschuleHauptschulbildungsgang = obj.hatRealschuleHauptschulbildungsgang;
		if (obj.hatKonfessionelleKooperation === undefined)
			throw new Error('invalid json format, missing attribute hatKonfessionelleKooperation');
		result.hatKonfessionelleKooperation = obj.hatKonfessionelleKooperation;
		if (obj.idTalentschule === undefined)
			throw new Error('invalid json format, missing attribute idTalentschule');
		result.idTalentschule = obj.idTalentschule;
		if (obj.idReformpaedagogik === undefined)
			throw new Error('invalid json format, missing attribute idReformpaedagogik');
		result.idReformpaedagogik = obj.idReformpaedagogik;
		if (obj.abschnitte !== undefined) {
			for (const elem of obj.abschnitte) {
				result.abschnitte.add(Schuljahresabschnitt.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		if (obj.schulgliederungen !== undefined) {
			for (const elem of obj.schulgliederungen) {
				result.schulgliederungen.add(SchuleSchulgliederung.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: SchuleStammdaten): string {
		let result = '{';
		result += '"schulNr" : ' + obj.schulNr.toString() + ',';
		result += '"schulform" : ' + JSON.stringify(obj.schulform) + ',';
		result += '"bezeichnung1" : ' + JSON.stringify(obj.bezeichnung1) + ',';
		result += '"bezeichnung2" : ' + ((obj.bezeichnung2 === null) ? 'null' : JSON.stringify(obj.bezeichnung2)) + ',';
		result += '"bezeichnung3" : ' + ((obj.bezeichnung3 === null) ? 'null' : JSON.stringify(obj.bezeichnung3)) + ',';
		result += '"strassenname" : ' + ((obj.strassenname === null) ? 'null' : JSON.stringify(obj.strassenname)) + ',';
		result += '"hausnummer" : ' + ((obj.hausnummer === null) ? 'null' : JSON.stringify(obj.hausnummer)) + ',';
		result += '"hausnummerZusatz" : ' + ((obj.hausnummerZusatz === null) ? 'null' : JSON.stringify(obj.hausnummerZusatz)) + ',';
		result += '"plz" : ' + ((obj.plz === null) ? 'null' : JSON.stringify(obj.plz)) + ',';
		result += '"ort" : ' + ((obj.ort === null) ? 'null' : JSON.stringify(obj.ort)) + ',';
		result += '"telefon" : ' + ((obj.telefon === null) ? 'null' : JSON.stringify(obj.telefon)) + ',';
		result += '"fax" : ' + ((obj.fax === null) ? 'null' : JSON.stringify(obj.fax)) + ',';
		result += '"email" : ' + ((obj.email === null) ? 'null' : JSON.stringify(obj.email)) + ',';
		result += '"webAdresse" : ' + ((obj.webAdresse === null) ? 'null' : JSON.stringify(obj.webAdresse)) + ',';
		result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		result += '"anzJGS_Jahr" : ' + obj.anzJGS_Jahr.toString() + ',';
		result += '"schuleAbschnitte" : ' + SchuleAbschnitte.transpilerToJSON(obj.schuleAbschnitte) + ',';
		result += '"dauerUnterrichtseinheit" : ' + obj.dauerUnterrichtseinheit.toString() + ',';
		result += '"idGebundenerGanztag" : ' + obj.idGebundenerGanztag.toString() + ',';
		result += '"istOffenerGanztag" : ' + obj.istOffenerGanztag.toString() + ',';
		result += '"idFormOffenerGanztag" : ' + obj.idFormOffenerGanztag.toString() + ',';
		result += '"istJva" : ' + obj.istJva.toString() + ',';
		result += '"idBilingualerUnterricht" : ' + obj.idBilingualerUnterricht.toString() + ',';
		result += '"hatRealschuleHauptschulbildungsgang" : ' + obj.hatRealschuleHauptschulbildungsgang.toString() + ',';
		result += '"hatKonfessionelleKooperation" : ' + obj.hatKonfessionelleKooperation.toString() + ',';
		result += '"idTalentschule" : ' + obj.idTalentschule.toString() + ',';
		result += '"idReformpaedagogik" : ' + obj.idReformpaedagogik.toString() + ',';
		result += '"abschnitte" : [ ';
		for (let i = 0; i < obj.abschnitte.size(); i++) {
			const elem = obj.abschnitte.get(i);
			result += Schuljahresabschnitt.transpilerToJSON(elem);
			if (i < obj.abschnitte.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result += '"schulgliederungen" : [ ';
		for (let i = 0; i < obj.schulgliederungen.size(); i++) {
			const elem = obj.schulgliederungen.get(i);
			result += SchuleSchulgliederung.transpilerToJSON(elem);
			if (i < obj.schulgliederungen.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<SchuleStammdaten>): string {
		let result = '{';
		if (obj.schulNr !== undefined) {
			result += '"schulNr" : ' + obj.schulNr.toString() + ',';
		}
		if (obj.schulform !== undefined) {
			result += '"schulform" : ' + JSON.stringify(obj.schulform) + ',';
		}
		if (obj.bezeichnung1 !== undefined) {
			result += '"bezeichnung1" : ' + JSON.stringify(obj.bezeichnung1) + ',';
		}
		if (obj.bezeichnung2 !== undefined) {
			result += '"bezeichnung2" : ' + ((obj.bezeichnung2 === null) ? 'null' : JSON.stringify(obj.bezeichnung2)) + ',';
		}
		if (obj.bezeichnung3 !== undefined) {
			result += '"bezeichnung3" : ' + ((obj.bezeichnung3 === null) ? 'null' : JSON.stringify(obj.bezeichnung3)) + ',';
		}
		if (obj.strassenname !== undefined) {
			result += '"strassenname" : ' + ((obj.strassenname === null) ? 'null' : JSON.stringify(obj.strassenname)) + ',';
		}
		if (obj.hausnummer !== undefined) {
			result += '"hausnummer" : ' + ((obj.hausnummer === null) ? 'null' : JSON.stringify(obj.hausnummer)) + ',';
		}
		if (obj.hausnummerZusatz !== undefined) {
			result += '"hausnummerZusatz" : ' + ((obj.hausnummerZusatz === null) ? 'null' : JSON.stringify(obj.hausnummerZusatz)) + ',';
		}
		if (obj.plz !== undefined) {
			result += '"plz" : ' + ((obj.plz === null) ? 'null' : JSON.stringify(obj.plz)) + ',';
		}
		if (obj.ort !== undefined) {
			result += '"ort" : ' + ((obj.ort === null) ? 'null' : JSON.stringify(obj.ort)) + ',';
		}
		if (obj.telefon !== undefined) {
			result += '"telefon" : ' + ((obj.telefon === null) ? 'null' : JSON.stringify(obj.telefon)) + ',';
		}
		if (obj.fax !== undefined) {
			result += '"fax" : ' + ((obj.fax === null) ? 'null' : JSON.stringify(obj.fax)) + ',';
		}
		if (obj.email !== undefined) {
			result += '"email" : ' + ((obj.email === null) ? 'null' : JSON.stringify(obj.email)) + ',';
		}
		if (obj.webAdresse !== undefined) {
			result += '"webAdresse" : ' + ((obj.webAdresse === null) ? 'null' : JSON.stringify(obj.webAdresse)) + ',';
		}
		if (obj.idSchuljahresabschnitt !== undefined) {
			result += '"idSchuljahresabschnitt" : ' + obj.idSchuljahresabschnitt.toString() + ',';
		}
		if (obj.anzJGS_Jahr !== undefined) {
			result += '"anzJGS_Jahr" : ' + obj.anzJGS_Jahr.toString() + ',';
		}
		if (obj.schuleAbschnitte !== undefined) {
			result += '"schuleAbschnitte" : ' + SchuleAbschnitte.transpilerToJSON(obj.schuleAbschnitte) + ',';
		}
		if (obj.dauerUnterrichtseinheit !== undefined) {
			result += '"dauerUnterrichtseinheit" : ' + obj.dauerUnterrichtseinheit.toString() + ',';
		}
		if (obj.idGebundenerGanztag !== undefined) {
			result += '"idGebundenerGanztag" : ' + obj.idGebundenerGanztag.toString() + ',';
		}
		if (obj.istOffenerGanztag !== undefined) {
			result += '"istOffenerGanztag" : ' + obj.istOffenerGanztag.toString() + ',';
		}
		if (obj.idFormOffenerGanztag !== undefined) {
			result += '"idFormOffenerGanztag" : ' + obj.idFormOffenerGanztag.toString() + ',';
		}
		if (obj.istJva !== undefined) {
			result += '"istJva" : ' + obj.istJva.toString() + ',';
		}
		if (obj.idBilingualerUnterricht !== undefined) {
			result += '"idBilingualerUnterricht" : ' + obj.idBilingualerUnterricht.toString() + ',';
		}
		if (obj.hatRealschuleHauptschulbildungsgang !== undefined) {
			result += '"hatRealschuleHauptschulbildungsgang" : ' + obj.hatRealschuleHauptschulbildungsgang.toString() + ',';
		}
		if (obj.hatKonfessionelleKooperation !== undefined) {
			result += '"hatKonfessionelleKooperation" : ' + obj.hatKonfessionelleKooperation.toString() + ',';
		}
		if (obj.idTalentschule !== undefined) {
			result += '"idTalentschule" : ' + obj.idTalentschule.toString() + ',';
		}
		if (obj.idReformpaedagogik !== undefined) {
			result += '"idReformpaedagogik" : ' + obj.idReformpaedagogik.toString() + ',';
		}
		if (obj.abschnitte !== undefined) {
			result += '"abschnitte" : [ ';
			for (let i = 0; i < obj.abschnitte.size(); i++) {
				const elem = obj.abschnitte.get(i);
				result += Schuljahresabschnitt.transpilerToJSON(elem);
				if (i < obj.abschnitte.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		if (obj.schulgliederungen !== undefined) {
			result += '"schulgliederungen" : [ ';
			for (let i = 0; i < obj.schulgliederungen.size(); i++) {
				const elem = obj.schulgliederungen.get(i);
				result += SchuleSchulgliederung.transpilerToJSON(elem);
				if (i < obj.schulgliederungen.size() - 1)
					result += ',';
			}
			result += ' ]' + ',';
		}
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

}

export function cast_de_svws_nrw_asd_data_schule_SchuleStammdaten(obj: unknown): SchuleStammdaten {
	return obj as SchuleStammdaten;
}
