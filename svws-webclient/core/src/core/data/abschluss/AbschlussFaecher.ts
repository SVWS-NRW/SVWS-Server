import { JavaObject } from '../../../java/lang/JavaObject';
import { AbschlussFach } from '../../../core/data/abschluss/AbschlussFach';
import { ArrayList } from '../../../java/util/ArrayList';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';

export class AbschlussFaecher extends JavaObject {

	/**
	 * Die ID des Schülers oder null, wenn die Daten keinem Schüler zugeordnet sind
	 */
	public idSchueler: number | null = null;

	/**
	 * Gibt das Schuljahr an, in welchem die Abschlussberechnung durchgeführt werden soll.
	 */
	public schuljahr: number = 0;

	/**
	 * Gibt den Abschnitt in des Schuljahres an, in welchem die Abschlussberechnung durchgeführt werden soll.
	 */
	public abschnitt: number = 0;

	/**
	 * Gibt den Jahrgang an, für den die Abschlussberechnung durchgeführt werden soll.
	 */
	public jahrgang: string | null = null;

	/**
	 * Das Kürzel der Schulgliederung, welche den Bildungsgang des Schülers angibt (z.B. H, R, GY, GR, ER, GY8, GY9), oder null, wenn keine angegeben ist
	 */
	public schulgliederung: string | null = null;

	/**
	 * Gibt an, ob der Schüler zieldifferent unterrichtet wird, oder null, wenn dies nicht bekannt ist
	 */
	public istZieldifferent: boolean | null = null;

	/**
	 * Der Typ der Klasse 10 an der Hauptschule (A oder B, § 14 Abs. 3 APO-S I) oder null, wenn dieser nicht bekannt ist oder es keinen gibt
	 */
	public typKlasse10: string | null = null;

	/**
	 * Gibt an, ob der Jahrgang wiederholt wird, oder null, wenn dies nicht bekannt ist
	 */
	public istWiederholung: boolean | null = null;

	/**
	 * Gibt an, ob der Schüler volljährig ist, oder null, wenn dies nicht bekannt ist
	 */
	public istVolljaehrig: boolean | null = null;

	/**
	 * Die ID des höchsten allgemeinbildenden Abschlusses, der bereits vor diesem Lernabschnitt erworben wurde, oder null, wenn keiner bekannt ist
	 */
	public idAbschlussBisher: number | null = null;

	/**
	 * Eine Liste der einzelnen Fächer, die für die Abschlussberechnung genutzt werden sollen.
	 */
	public faecher: List<AbschlussFach> = new ArrayList<AbschlussFach>();


	/**
	 * Leerer Standardkonstruktor.
	 */
	public constructor() {
		super();
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.data.abschluss.AbschlussFaecher';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.data.abschluss.AbschlussFaecher'].includes(name);
	}

	public static readonly class = new Class<AbschlussFaecher>('de.svws_nrw.core.data.abschluss.AbschlussFaecher');

	public static transpilerFromJSON(json: string): AbschlussFaecher {
		const obj = JSON.parse(json) as Partial<AbschlussFaecher>;
		const result = new AbschlussFaecher();
		result.idSchueler = (obj.idSchueler === undefined) ? null : obj.idSchueler === null ? null : obj.idSchueler;
		if (obj.schuljahr === undefined)
			throw new Error('invalid json format, missing attribute schuljahr');
		result.schuljahr = obj.schuljahr;
		if (obj.abschnitt === undefined)
			throw new Error('invalid json format, missing attribute abschnitt');
		result.abschnitt = obj.abschnitt;
		result.jahrgang = (obj.jahrgang === undefined) ? null : obj.jahrgang === null ? null : obj.jahrgang;
		result.schulgliederung = (obj.schulgliederung === undefined) ? null : obj.schulgliederung === null ? null : obj.schulgliederung;
		result.istZieldifferent = (obj.istZieldifferent === undefined) ? null : obj.istZieldifferent === null ? null : obj.istZieldifferent;
		result.typKlasse10 = (obj.typKlasse10 === undefined) ? null : obj.typKlasse10 === null ? null : obj.typKlasse10;
		result.istWiederholung = (obj.istWiederholung === undefined) ? null : obj.istWiederholung === null ? null : obj.istWiederholung;
		result.istVolljaehrig = (obj.istVolljaehrig === undefined) ? null : obj.istVolljaehrig === null ? null : obj.istVolljaehrig;
		result.idAbschlussBisher = (obj.idAbschlussBisher === undefined) ? null : obj.idAbschlussBisher === null ? null : obj.idAbschlussBisher;
		if (obj.faecher !== undefined) {
			for (const elem of obj.faecher) {
				result.faecher.add(AbschlussFach.transpilerFromJSON(JSON.stringify(elem)));
			}
		}
		return result;
	}

	public static transpilerToJSON(obj: AbschlussFaecher): string {
		let result = '{';
		result += '"idSchueler" : ' + ((obj.idSchueler === null) ? 'null' : obj.idSchueler.toString()) + ',';
		result += '"schuljahr" : ' + obj.schuljahr.toString() + ',';
		result += '"abschnitt" : ' + obj.abschnitt.toString() + ',';
		result += '"jahrgang" : ' + ((obj.jahrgang === null) ? 'null' : JSON.stringify(obj.jahrgang)) + ',';
		result += '"schulgliederung" : ' + ((obj.schulgliederung === null) ? 'null' : JSON.stringify(obj.schulgliederung)) + ',';
		result += '"istZieldifferent" : ' + ((obj.istZieldifferent === null) ? 'null' : obj.istZieldifferent.toString()) + ',';
		result += '"typKlasse10" : ' + ((obj.typKlasse10 === null) ? 'null' : JSON.stringify(obj.typKlasse10)) + ',';
		result += '"istWiederholung" : ' + ((obj.istWiederholung === null) ? 'null' : obj.istWiederholung.toString()) + ',';
		result += '"istVolljaehrig" : ' + ((obj.istVolljaehrig === null) ? 'null' : obj.istVolljaehrig.toString()) + ',';
		result += '"idAbschlussBisher" : ' + ((obj.idAbschlussBisher === null) ? 'null' : obj.idAbschlussBisher.toString()) + ',';
		result += '"faecher" : [ ';
		for (let i = 0; i < obj.faecher.size(); i++) {
			const elem = obj.faecher.get(i);
			result += AbschlussFach.transpilerToJSON(elem);
			if (i < obj.faecher.size() - 1)
				result += ',';
		}
		result += ' ]' + ',';
		result = result.slice(0, -1);
		result += '}';
		return result;
	}

	public static transpilerToJSONPatch(obj: Partial<AbschlussFaecher>): string {
		let result = '{';
		if (obj.idSchueler !== undefined) {
			result += '"idSchueler" : ' + ((obj.idSchueler === null) ? 'null' : obj.idSchueler.toString()) + ',';
		}
		if (obj.schuljahr !== undefined) {
			result += '"schuljahr" : ' + obj.schuljahr.toString() + ',';
		}
		if (obj.abschnitt !== undefined) {
			result += '"abschnitt" : ' + obj.abschnitt.toString() + ',';
		}
		if (obj.jahrgang !== undefined) {
			result += '"jahrgang" : ' + ((obj.jahrgang === null) ? 'null' : JSON.stringify(obj.jahrgang)) + ',';
		}
		if (obj.schulgliederung !== undefined) {
			result += '"schulgliederung" : ' + ((obj.schulgliederung === null) ? 'null' : JSON.stringify(obj.schulgliederung)) + ',';
		}
		if (obj.istZieldifferent !== undefined) {
			result += '"istZieldifferent" : ' + ((obj.istZieldifferent === null) ? 'null' : obj.istZieldifferent.toString()) + ',';
		}
		if (obj.typKlasse10 !== undefined) {
			result += '"typKlasse10" : ' + ((obj.typKlasse10 === null) ? 'null' : JSON.stringify(obj.typKlasse10)) + ',';
		}
		if (obj.istWiederholung !== undefined) {
			result += '"istWiederholung" : ' + ((obj.istWiederholung === null) ? 'null' : obj.istWiederholung.toString()) + ',';
		}
		if (obj.istVolljaehrig !== undefined) {
			result += '"istVolljaehrig" : ' + ((obj.istVolljaehrig === null) ? 'null' : obj.istVolljaehrig.toString()) + ',';
		}
		if (obj.idAbschlussBisher !== undefined) {
			result += '"idAbschlussBisher" : ' + ((obj.idAbschlussBisher === null) ? 'null' : obj.idAbschlussBisher.toString()) + ',';
		}
		if (obj.faecher !== undefined) {
			result += '"faecher" : [ ';
			for (let i = 0; i < obj.faecher.size(); i++) {
				const elem = obj.faecher.get(i);
				result += AbschlussFach.transpilerToJSON(elem);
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

export function cast_de_svws_nrw_core_data_abschluss_AbschlussFaecher(obj: unknown): AbschlussFaecher {
	return obj as AbschlussFaecher;
}
