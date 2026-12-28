import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import type { Schueler } from "@core/asd/data/schueler/Schueler";
import { Fach } from "@core/asd/types/fach/Fach";
import { Fachgruppe } from "@core/asd/types/fach/Fachgruppe";
import { ZulaessigeKursart } from "@core/asd/types/kurse/ZulaessigeKursart";
import type { KlassenUnterrichtLeistungsdaten } from "@core/core/data/klassen/KlassenUnterrichtLeistungsdaten";
import type { KlassenUnterrichtsdaten } from "@core/core/data/klassen/KlassenUnterrichtsdaten";
import { UnterrichtUtils } from "@core/core/utils/unterricht/UnterrichtUtils";
import { useFaecherState } from "@ui/states/kataloge/FaecherState";
import { useJahrgaengeState } from "@ui/states/kataloge/JahrgaengeState";
import { ValidationResult } from "@ui/validation/ValidationResult";

import { ValidatorKlassenKursgruppe } from "./ValidatorKlassenKursgruppe";

/** Eine Gruppe von Kursen mit Schülern der Klasse, von denen jeder Schüler in der Regel einen besucht */
export interface KlassenKursgruppe {
	/** Der eindeutige Schlüssel der Gruppe */
	key: string;
	/** Die Bezeichnung der Gruppe, z.B. „Religion / Praktische Philosophie“ oder „Schiene 3“ */
	bezeichnung: string;
	/** Die Schiene oder null, wenn die Kurse keiner Schiene zugeordnet sind und die Gruppe nach dem Fach oder der Kursart gebildet ist */
	schiene: number | null;
	/** Die Kurse der Gruppe mit Schülern der Klasse, sortiert wie in der Kursauswahl */
	kurse: KursDaten[];
	/** Die Schüler der Klasse ohne einen Kurs oder entsprechenden Klassenunterricht der Gruppe, nach Namen sortiert */
	schuelerOhneKurs: Schueler[];
	/** Das Ergebnis der Validierung */
	validation: ValidationResult;
}

/** Eine Gruppe, die nach dem Fach oder der Kursart gebildet ist */
interface Themengruppe {
	/** Der eindeutige Schlüssel der Gruppe */
	key: string;
	/** Die Position in der Sortierung der Gruppen */
	sortierung: number;
	/** Die Bezeichnung der Gruppe */
	bezeichnung: string;
}

/**
 * Bildet zu den Unterrichtsdaten einer Klasse die Gruppen von Kursen, von denen jeder Schüler in der Regel einen besucht, und ermittelt
 * die Schüler ohne einen solchen Kurs. Kurse mit Schienen werden je Schiene zusammengefasst, die übrigen nach Fach und Kursart. Ist kein
 * Schüler der Klasse in einem Kurs einer Gruppe, so gibt es diese Gruppe nicht.
 */
export class KlassenKursgruppenBuilder {

	/** Die Kursarten der Fachleistungsdifferenzierung. E und G werden auch als allgemeine Kursarten verwendet */
	private static readonly KURSARTEN_LEISTUNGSDIFFERENZIERUNG = new Set(["E", "G", "DK", "E_H", "G_H"]);

	/** Die Kursarten, mit denen eine Fremdsprache als zweite Fremdsprache in Kursen unterrichtet wird */
	private static readonly KURSARTEN_FREMDSPRACHE = new Set(["PUT", "WPIGY"]);

	/** Die Kursarten des Wahlpflichtbereichs II */
	private static readonly KURSARTEN_WP2 = new Set(["WPII", "FS3"]);

	/** Die Kursarten des übrigen Wahlpflichtunterrichts */
	private static readonly KURSARTEN_WP = new Set(["WP", "WPF", "WPU"]);

	/** Der Schlüssel der Gruppe der zweiten Fremdsprache */
	private static readonly KEY_FREMDSPRACHE = "FS2";

	/** Die Unterrichtsdaten */
	private readonly daten: KlassenUnterrichtsdaten;

	/** Das Schuljahr */
	private readonly schuljahr: number;

	/** Die Schüler, bei denen auf einen fehlenden Kurs hingewiesen wird, nach Namen sortiert */
	private readonly schueler: Schueler[];

	/** Die Leistungsdaten zu der ID des Schülers */
	private readonly leistungenBySchueler = new Map<number, KlassenUnterrichtLeistungsdaten[]>();

	/** Die Themengruppen der Kurse mit Schülern der Klasse zu der ID des Kurses */
	private readonly themengruppeByKurs = new Map<number, Themengruppe>();

	/**
	 * Erzeugt einen neuen Builder.
	 *
	 * @param daten       die Unterrichtsdaten der Klasse
	 * @param schueler    die Schüler, bei denen auf einen fehlenden Kurs hingewiesen wird
	 * @param schuljahr   das Schuljahr, in dem die Fächer der Statistik bestimmt werden
	 */
	public constructor(daten: KlassenUnterrichtsdaten, schueler: Schueler[], schuljahr: number) {
		this.daten = daten;
		this.schuljahr = schuljahr;
		this.schueler = [...schueler].sort((a, b) => UnterrichtUtils.comparatorSchueler.compare(a, b));
		for (const ld of daten.leistungsdaten) {
			this.leistungenBySchueler.set(ld.idSchueler, [...this.leistungenBySchueler.get(ld.idSchueler) ?? [], ld]);
		}
		for (const kurs of daten.kurse) {
			const themengruppe = KlassenKursgruppenBuilder.getThemengruppe(kurs.idFach, [kurs.kursartAllg], schuljahr);
			if (themengruppe !== null) {
				this.themengruppeByKurs.set(kurs.id, themengruppe);
			}
		}
	}

	/**
	 * Gibt den Schlüssel der Gruppe zurück, zu welcher der Kurs nach Fach und Kursart gehört, unabhängig von seinen Schienen.
	 *
	 * @param kurs        der Kurs
	 * @param schuljahr   das Schuljahr
	 *
	 * @returns der Schlüssel (siehe {@link KlassenKursgruppe.key}) oder null, falls der Kurs zu keiner Gruppe gehört
	 */
	public static getKeyByKurs(kurs: KursDaten, schuljahr: number): string | null {
		return KlassenKursgruppenBuilder.getThemengruppe(kurs.idFach, [kurs.kursartAllg], schuljahr)?.key ?? null;
	}

	/**
	 * Bildet die Gruppen: erst die Gruppen nach Fach und Kursart, dann die Schienen.
	 *
	 * @returns die sortierten Gruppen
	 */
	public build(): KlassenKursgruppe[] {
		const comparatorKurse = UnterrichtUtils.createComparatorKurse(useJahrgaengeState().jahrgaenge.list);
		const kurse = [...this.daten.kurse].sort((a, b) => comparatorKurse.compare(a, b));
		const kurseByThemengruppe = new Map<string, KursDaten[]>();
		const kurseBySchiene = new Map<number, KursDaten[]>();
		for (const kurs of kurse) {
			for (const schiene of kurs.schienen) {
				kurseBySchiene.set(schiene, [...kurseBySchiene.get(schiene) ?? [], kurs]);
			}
			const themengruppe = this.themengruppeByKurs.get(kurs.id);
			if (kurs.schienen.isEmpty() && (themengruppe !== undefined)) {
				kurseByThemengruppe.set(themengruppe.key, [...kurseByThemengruppe.get(themengruppe.key) ?? [], kurs]);
			}
		}
		const themengruppen = new Map([...this.themengruppeByKurs.values()].map(g => [g.key, g]));
		const result: KlassenKursgruppe[] = [];
		for (const gruppe of [...themengruppen.values()].sort((a, b) => KlassenKursgruppenBuilder.compareThemengruppen(a, b))) {
			const kurseGruppe = kurseByThemengruppe.get(gruppe.key);
			if (kurseGruppe !== undefined) {
				result.push(this.createGruppe(gruppe.key, gruppe.bezeichnung, null, kurseGruppe, ld => this.isInThemengruppe(ld, gruppe.key)));
			}
		}
		for (const [schiene, kurseSchiene] of [...kurseBySchiene.entries()].sort(([a], [b]) => a - b)) {
			const idsKurse = new Set(kurseSchiene.map(k => k.id));
			const keys = new Set(kurseSchiene.map(k => this.themengruppeByKurs.get(k.id)?.key).filter(key => key !== undefined));
			// Statt eines Kurses in der Schiene genügt auch Klassenunterricht, der zum Thema eines der Kurse gehört
			result.push(this.createGruppe(`SCHIENE_${schiene}`, `Schiene ${schiene}`, schiene, kurseSchiene, ld => (ld.idKurs === null)
				? [...keys].some(key => this.isInThemengruppe(ld, key)) : idsKurse.has(ld.idKurs)));
		}
		return result;
	}

	/**
	 * Erstellt eine Gruppe und ermittelt die Schüler, bei denen keiner der Leistungsdatensätze zu der Gruppe gehört.
	 *
	 * @param key             der Schlüssel der Gruppe
	 * @param bezeichnung     die Bezeichnung der Gruppe
	 * @param schiene         die Schiene oder null
	 * @param kurse           die Kurse der Gruppe
	 * @param isInGruppe      gibt zu Leistungsdaten an, ob sie zu der Gruppe gehören
	 *
	 * @returns die Gruppe
	 */
	private createGruppe(key: string, bezeichnung: string, schiene: number | null, kurse: KursDaten[],
		isInGruppe: (ld: KlassenUnterrichtLeistungsdaten) => boolean): KlassenKursgruppe {
		const schuelerOhneKurs = this.schueler.filter(s => !(this.leistungenBySchueler.get(s.id) ?? []).some(isInGruppe));
		const validation = new ValidationResult(new ValidatorKlassenKursgruppe(() => schuelerOhneKurs.length).getFehler());
		return { key, bezeichnung, schiene, kurse, schuelerOhneKurs, validation };
	}

	/**
	 * Gibt an, ob die Leistungsdaten zu der Themengruppe gehören. Ein Kurs der Gruppe zählt auch dann, wenn die Kursart in den
	 * Leistungsdaten von der des Kurses abweicht. Bei der zweiten Fremdsprache und bei E- und G-Kursen genügt auch
	 * Pflichtunterricht im Klassenverband (PUK) in einem Fach, das in einem Kurs der Gruppe unterrichtet wird.
	 *
	 * @param ld    die Leistungsdaten
	 * @param key   der Schlüssel der Themengruppe
	 *
	 * @returns true, wenn die Leistungsdaten zu der Themengruppe gehören
	 */
	private isInThemengruppe(ld: KlassenUnterrichtLeistungsdaten, key: string): boolean {
		if ((ld.idKurs !== null) && (this.themengruppeByKurs.get(ld.idKurs)?.key === key)) {
			return true;
		}
		if (KlassenKursgruppenBuilder.getThemengruppe(ld.idFach, [ld.kursart, ld.kursartAllg], this.schuljahr)?.key === key) {
			return true;
		}
		const istImKlassenverband = (ld.idKurs === null) && (ld.kursart === ZulaessigeKursart.PUK.name());
		return istImKlassenverband && ((key === KlassenKursgruppenBuilder.getKeyLeistungsdifferenzierung(ld.idFach))
			|| ((key === KlassenKursgruppenBuilder.KEY_FREMDSPRACHE)
				&& [...this.daten.kurse].some(k => (k.idFach === ld.idFach) && (this.themengruppeByKurs.get(k.id)?.key === key))));
	}

	/**
	 * Vergleicht zwei Themengruppen nach Sortierung und Bezeichnung.
	 *
	 * @param a   die erste Themengruppe
	 * @param b   die zweite Themengruppe
	 *
	 * @returns das Ergebnis des Vergleichs
	 */
	private static compareThemengruppen(a: Themengruppe, b: Themengruppe): number {
		const cmp = a.sortierung - b.sortierung;
		return (cmp === 0) ? a.bezeichnung.localeCompare(b.bezeichnung, "de-DE") : cmp;
	}

	/**
	 * Gibt den Schlüssel der Gruppe der E- und G-Kurse eines Faches zurück.
	 *
	 * @param idFach   die ID des Faches
	 *
	 * @returns der Schlüssel
	 */
	private static getKeyLeistungsdifferenzierung(idFach: number): string {
		return `EG_${idFach}`;
	}

	/**
	 * Bestimmt die Themengruppe zu Fach und Kursart. Das Fach wird über das Fach der Statistik bestimmt, da die Kürzel der Fächer an den
	 * Schulen frei gewählt werden.
	 *
	 * @param idFach      die ID des Faches
	 * @param kursarten   die Kursarten (speziell und allgemein)
	 * @param schuljahr   das Schuljahr, in dem das Fach der Statistik bestimmt wird
	 *
	 * @returns die Themengruppe oder null, falls Fach und Kursart zu keiner gehören
	 */
	private static getThemengruppe(idFach: number, kursarten: (string | null)[], schuljahr: number): Themengruppe | null {
		const daten = useFaecherState().faecher.byId.get(idFach);
		const fach = (daten === undefined) ? null : Fach.data().getWertBySchluessel(daten.kuerzelStatistik);
		const hasKursart = (menge: Set<string>) => kursarten.some(k => (k !== null) && menge.has(k));
		if ((fach !== null) && ((fach === Fach.PP) || (fach.getFachgruppe(schuljahr) === Fachgruppe.FG_RE))) {
			return { key: "REL", sortierung: 1, bezeichnung: "Religion / Praktische Philosophie" };
		}
		if (hasKursart(KlassenKursgruppenBuilder.KURSARTEN_LEISTUNGSDIFFERENZIERUNG)) {
			return { key: KlassenKursgruppenBuilder.getKeyLeistungsdifferenzierung(idFach), sortierung: 6, bezeichnung: `E-/G-Kurse ${daten?.kuerzel ?? ""}` };
		}
		if (kursarten.includes("EF2")
			|| (hasKursart(KlassenKursgruppenBuilder.KURSARTEN_FREMDSPRACHE) && (fach?.daten(schuljahr)?.istFremdsprache ?? false))) {
			return { key: KlassenKursgruppenBuilder.KEY_FREMDSPRACHE, sortierung: 2, bezeichnung: "Zweite Fremdsprache" };
		}
		if (kursarten.some(k => (k !== null) && ((k === "WPI") || k.startsWith("WP1")))) {
			return { key: "WP1", sortierung: 3, bezeichnung: "Wahlpflichtbereich I" };
		}
		if (hasKursart(KlassenKursgruppenBuilder.KURSARTEN_WP2)) {
			return { key: "WP2", sortierung: 4, bezeichnung: "Wahlpflichtbereich II" };
		}
		if (hasKursart(KlassenKursgruppenBuilder.KURSARTEN_WP)) {
			return { key: "WP", sortierung: 5, bezeichnung: "Wahlpflichtunterricht" };
		}
		return null;
	}

}
