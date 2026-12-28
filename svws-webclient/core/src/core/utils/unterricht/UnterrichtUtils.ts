import { JavaObject } from '../../../java/lang/JavaObject';
import { IllegalStateException } from '../../../java/lang/IllegalStateException';
import { Fach } from '../../../asd/types/fach/Fach';
import { SchuelerStatusKatalogEintrag } from '../../../asd/data/schueler/SchuelerStatusKatalogEintrag';
import { HashMap } from '../../../java/util/HashMap';
import { Schulform } from '../../../asd/types/schule/Schulform';
import { ArrayList } from '../../../java/util/ArrayList';
import { JahrgangsDaten } from '../../../core/data/jahrgang/JahrgangsDaten';
import { ZulaessigeKursart } from '../../../asd/types/kurse/ZulaessigeKursart';
import { JavaString } from '../../../java/lang/JavaString';
import { SchuelerStatus } from '../../../asd/types/schueler/SchuelerStatus';
import type { Comparator } from '../../../java/util/Comparator';
import { KursDaten } from '../../../asd/data/kurse/KursDaten';
import { JavaInteger } from '../../../java/lang/JavaInteger';
import { Jahrgaenge } from '../../../asd/types/jahrgang/Jahrgaenge';
import { Schueler } from '../../../asd/data/schueler/Schueler';
import { FachDaten } from '../../../core/data/fach/FachDaten';
import { ZulaessigeKursartKatalogEintrag } from '../../../asd/data/kurse/ZulaessigeKursartKatalogEintrag';
import { SchulformKatalogEintrag } from '../../../asd/data/schule/SchulformKatalogEintrag';
import { JavaLong } from '../../../java/lang/JavaLong';
import type { List } from '../../../java/util/List';
import { Class } from '../../../java/lang/Class';
import { KursUtils } from '../../../core/utils/kurse/KursUtils';
import type { JavaMap } from '../../../java/util/JavaMap';

export class UnterrichtUtils extends JavaObject {

	/**
	 * Ein Comparator für den Vergleich von Schülern nach Nachname, Vorname und ID.
	 */
	public static readonly comparatorSchueler: Comparator<Schueler> = { compare: (a: Schueler, b: Schueler) => {
		let cmp: number = JavaString.compareTo(a.nachname, b.nachname);
		if (cmp !== 0) {
			return cmp;
		}
		cmp = JavaString.compareTo(a.vorname, b.vorname);
		return (cmp === 0) ? JavaLong.compare(a.id, b.id) : cmp;
	} };


	private constructor() {
		super();
		throw new IllegalStateException("Instantiation not allowed");
	}

	/**
	 * Erstellt einen Comparator für den Vergleich von Kursen nach dem Jahrgang und im Jahrgang wie in der Kursverwaltung. Kurse ohne
	 * eindeutigen Jahrgang stehen am Ende.
	 *
	 * @param jahrgaenge   die Jahrgänge der Schule
	 *
	 * @return der Comparator
	 */
	public static createComparatorKurse(jahrgaenge: List<JahrgangsDaten>): Comparator<KursDaten> {
		const jahrgaengeById: JavaMap<number, JahrgangsDaten> = new HashMap<number, JahrgangsDaten>();
		for (const jahrgang of jahrgaenge) {
			jahrgaengeById.put(jahrgang.id, jahrgang);
		}
		return { compare: (a: KursDaten, b: KursDaten) => {
			const cmp: number = JavaInteger.compare(UnterrichtUtils.getSortierungJahrgang(a, jahrgaengeById), UnterrichtUtils.getSortierungJahrgang(b, jahrgaengeById));
			return (cmp === 0) ? KursUtils.comparator.compare(a, b) : cmp;
		} };
	}

	/**
	 * Gibt die Sortierung des Jahrgangs zurück, dem der Kurs zugeordnet ist.
	 *
	 * @param kurs             der Kurs
	 * @param jahrgaengeById   die Jahrgänge der Schule nach ihrer ID
	 *
	 * @return die Sortierung, der größte Wert bei Kursen ohne eindeutigen oder mit einem unbekannten Jahrgang
	 */
	private static getSortierungJahrgang(kurs: KursDaten, jahrgaengeById: JavaMap<number, JahrgangsDaten>): number {
		const jahrgang: JahrgangsDaten | null = (kurs.idJahrgaenge.size() === 1) ? jahrgaengeById.get(kurs.idJahrgaenge.get(0)) : null;
		return (jahrgang === null) ? JavaInteger.MAX_VALUE : jahrgang.sortierung;
	}

	/**
	 * Gibt die sichtbaren Fächer nach ihrer Sortierung zurück, deren Statistik-Fach im Schuljahr an der Schulform zulässig ist.
	 * Nur diese werden für neuen Unterricht angeboten.
	 *
	 * @param faecher     die Fächer der Schule
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 *
	 * @return die Fächer
	 */
	public static getFaecherUnterricht(faecher: List<FachDaten>, schuljahr: number, schulform: Schulform): List<FachDaten> {
		const result: List<FachDaten> = new ArrayList<FachDaten>();
		for (const fachDaten of faecher) {
			const fach: Fach | null = Fach.data().getWertBySchluessel(fachDaten.kuerzelStatistik);
			if (fachDaten.istSichtbar && (fach !== null) && (fach.daten(schuljahr) !== null) && Fach.data().hatSchulform(schuljahr, schulform, fach)) {
				result.add(fachDaten);
			}
		}
		result.sort({ compare: (a: FachDaten, b: FachDaten) => JavaInteger.compare(a.sortierung, b.sortierung) });
		return result;
	}

	/**
	 * Gibt an, ob der Jahrgang zur gymnasialen Oberstufe gehört. In der Oberstufe werden die Leistungsdaten in der Regel
	 * über die Laufbahnplanung und die Kursplanung erzeugt.
	 *
	 * @param jahrgang   der Jahrgang oder null
	 *
	 * @return true, wenn der Jahrgang zur gymnasialen Oberstufe gehört
	 */
	public static isOberstufe(jahrgang: JahrgangsDaten | null): boolean {
		if ((jahrgang === null) || (jahrgang.idJahrgangStatistik === null)) {
			return false;
		}
		const statistikJahrgang: Jahrgaenge | null = Jahrgaenge.data().getWertByIDOrNull(jahrgang.idJahrgangStatistik);
		return (statistikJahrgang !== null) && statistikJahrgang.istGymOb();
	}

	/**
	 * Gibt die Kursarten zurück, die für einen Klassenunterricht in einer Klasse des Jahrgangs zulässig sind: die Kursarten der
	 * Schulform im Schuljahr, in der gymnasialen Oberstufe davon nur die Kursarten der Oberstufe. Bei Schulformen mit gymnasialer
	 * Oberstufe entfallen außerhalb der Oberstufe die Kursarten, die nur dort verwendet werden (z.B. GKM, LK1). An
	 * Berufs- und Weiterbildungskollegs bleiben sie erhalten, da es dort Bildungsgänge mit Abitur ohne die Jahrgänge
	 * der gymnasialen Oberstufe gibt.
	 *
	 * @param jahrgang    der Jahrgang der Klasse oder null
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 *
	 * @return die zulässigen Kursarten
	 */
	public static getKursartenKlassenunterricht(jahrgang: JahrgangsDaten | null, schuljahr: number, schulform: Schulform): List<ZulaessigeKursart> {
		const oberstufe: boolean = UnterrichtUtils.isOberstufe(jahrgang);
		const schulformEintrag: SchulformKatalogEintrag | null = schulform.daten(schuljahr);
		const ohneOberstufenkursarten: boolean = !oberstufe && (schulformEintrag !== null) && schulformEintrag.hatGymOb;
		const result: List<ZulaessigeKursart> = new ArrayList<ZulaessigeKursart>();
		for (const kursart of ZulaessigeKursart.getListBySchuljahrAndSchulform(schuljahr, schulform)) {
			const eintrag: ZulaessigeKursartKatalogEintrag | null = kursart.daten(schuljahr);
			if (eintrag === null) {
				continue;
			}
			const istNurOberstufe: boolean = eintrag.erlaubtGOSt && (eintrag.kuerzelAllg !== null);
			if (oberstufe ? eintrag.erlaubtGOSt : (!ohneOberstufenkursarten || !istNurOberstufe)) {
				result.add(kursart);
			}
		}
		return result;
	}

	/**
	 * Gibt die Kursart zurück, die für einen Klassenunterricht vorbelegt wird: Unterricht im Klassenverband (PUK), falls
	 * diese in einer Klasse des Jahrgangs zulässig ist.
	 *
	 * @param jahrgang    der Jahrgang der Klasse oder null
	 * @param schuljahr   das Schuljahr
	 * @param schulform   die Schulform
	 *
	 * @return die Kursart oder null, falls keine vorbelegt wird
	 */
	public static getKursartStandard(jahrgang: JahrgangsDaten | null, schuljahr: number, schulform: Schulform): ZulaessigeKursart | null {
		return UnterrichtUtils.getKursartenKlassenunterricht(jahrgang, schuljahr, schulform).contains(ZulaessigeKursart.PUK) ? ZulaessigeKursart.PUK : null;
	}

	/**
	 * Gibt an, ob ein Schüler mit dem Status in der Regel Unterricht hat. Das ist nur beim Status aktiv oder extern der Fall.
	 *
	 * @param idStatus   die ID des Status
	 *
	 * @return true, wenn der Schüler in der Regel Unterricht hat
	 */
	public static needsUnterricht(idStatus: number): boolean {
		const status: SchuelerStatus | null = SchuelerStatus.data().getWertByIDOrNull(idStatus);
		return (status as unknown === SchuelerStatus.AKTIV as unknown) || (status as unknown === SchuelerStatus.EXTERN as unknown);
	}

	/**
	 * Gibt die Bezeichnung des Status als Hinweis zurück, wenn ein Schüler mit diesem Status in der Regel keinen Unterricht hat.
	 *
	 * @param idStatus    die ID des Status
	 * @param schuljahr   das Schuljahr
	 *
	 * @return die Bezeichnung des Status oder null, wenn kein Hinweis nötig ist
	 */
	public static getHinweisStatus(idStatus: number, schuljahr: number): string | null {
		if (UnterrichtUtils.needsUnterricht(idStatus)) {
			return null;
		}
		const status: SchuelerStatus | null = SchuelerStatus.data().getWertByIDOrNull(idStatus);
		const eintrag: SchuelerStatusKatalogEintrag | null = (status === null) ? null : status.daten(schuljahr);
		return (eintrag === null) ? "Unbekannter Status" : eintrag.text;
	}

	transpilerCanonicalName(): string {
		return 'de.svws_nrw.core.utils.unterricht.UnterrichtUtils';
	}

	isTranspiledInstanceOf(name: string): boolean {
		return ['de.svws_nrw.core.utils.unterricht.UnterrichtUtils'].includes(name);
	}

	public static readonly class = new Class<UnterrichtUtils>('de.svws_nrw.core.utils.unterricht.UnterrichtUtils');

}

export function cast_de_svws_nrw_core_utils_unterricht_UnterrichtUtils(obj: unknown): UnterrichtUtils {
	return obj as UnterrichtUtils;
}
