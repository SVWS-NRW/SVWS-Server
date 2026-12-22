import { computed, type ComputedRef, type Ref, ref } from "vue";

import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { Jahrgaenge } from "@core/asd/types/jahrgang/Jahrgaenge";
import { SchuelerStatus } from "@core/asd/types/schueler/SchuelerStatus";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { KursSchuelerZuordnung } from "@core/core/data/kurse/KursSchuelerZuordnung";
import type { KursSchuelerZuordnungEintrag } from "@core/core/data/kurse/KursSchuelerZuordnungEintrag";
import { KursSchuelerZuordnungRequest } from "@core/core/data/kurse/KursSchuelerZuordnungRequest";
import { KursUtils } from "@core/core/utils/kurse/KursUtils";
import { JavaString } from "@core/java/lang/JavaString";
import { ArrayList } from "@core/java/util/ArrayList";
import { HashMap } from "@core/java/util/HashMap";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GruppenprozessBereich, GruppenprozessBereichSchluessel } from "../GruppenprozessBereich";
import { SchuelerStatusFilter } from "../SchuelerStatusFilter";
import { api } from "~/router/Api";
import { routeSchuelerLernabschnittLeistungen } from "~/router/apps/schueler/lernabschnitte/RouteSchuelerLernabschnittLeistungen";
import { RouteManager } from "~/router/RouteManager";

import { useKurseAuswahlState } from "./KurseAuswahlState";
import type { KursSchuelerZuordnungHinweis, KursSchuelerZuordnungSetting } from "./KursSchuelerZuordnungState";

/** Eine Spalte der Matrix: ein Kurs bzw. bei umschaltbaren Kursarten eine Kursart des Kurses */
export interface KurseSchuelerZuordnungColumn {
	/** Der Schlüssel der Spalte */
	key: string;
	/** Der Kurs */
	kurs: KursDaten;
	/** Die Schülerzuordnung des Kurses */
	zuordnung: KursSchuelerZuordnung;
	/** Die Kursart der Spalte oder null, wenn der Kurs nur eine Spalte hat */
	kursart: string | null;
	/** Gibt an, ob die Spalte die erste des Kurses ist */
	isFirst: boolean;
	/** Die Anzahl der Spalten des Kurses */
	count: number;
	/** Gibt an, ob die Spalte im Schienenmodus die letzte einer Gruppe benachbarter Spalten mit denselben Schienen ist */
	isLastInSchienenGroup: boolean;
	/** Gibt an, ob die Spalte die letzte des Kurses ist, bei mehreren Kursarten also die der letzten Kursart */
	isLastInKursGroup: boolean;
}

/** Eine Zeile der Matrix: ein Schüler */
export interface KurseSchuelerZuordnungRow {
	/** Die ID des Schülers */
	idSchueler: number;
	/** Der Nachname */
	nachname: string;
	/** Der Vorname */
	vorname: string;
	/** Das Kürzel der Klasse oder null */
	klasse: string | null;
	/** Die ID des Status des Schülers */
	status: number;
	/** Die ID des Jahrgangs oder null */
	idJahrgang: number | null;
}

/** Eine Matrix der Schülerzuordnung für einen Jahrgang */
export interface KurseSchuelerZuordnungMatrix {
	/** Der Schlüssel der Matrix */
	key: string;
	/** Die ID des Jahrgangs oder null für die Schüler ohne Jahrgang */
	idJahrgang: number | null;
	/** Die Bezeichnung der Matrix */
	label: string;
	/** Gibt an, ob der Jahrgang zur gymnasialen Oberstufe gehört */
	isGost: boolean;
	/** Die Spalten */
	columns: KurseSchuelerZuordnungColumn[];
	/** Die Zeilen nach Anwendung des Filters */
	rows: KurseSchuelerZuordnungRow[];
}

/** Eine Gruppe benachbarter Spalten mit denselben Schienen für die Kopfzeile der Schienen */
export interface KurseSchuelerZuordnungSchienenGroup {
	/** Der Schlüssel der Gruppe: die Schienen, kommagetrennt */
	key: string;
	/** Die Beschriftung, z. B. „S1+2“, oder „—“ für Kurse ohne Schiene */
	label: string;
	/** Die Anzahl der Spalten der Gruppe */
	count: number;
}

/** Eine Zeile der Matrix bei der Gruppierung nach Klassen: die Zeile einer Klasse oder eines Schülers */
export type KurseSchuelerZuordnungGroupedRow =
	| { type: "klasse", key: string, klasse: string | null, idsSchueler: number[] }
	| { type: "schueler", key: string, row: KurseSchuelerZuordnungRow };

/** Die Aktion beim Klick auf eine Zelle */
export type KurseSchuelerZuordnungAction = "assign" | "remove" | "kursart";

/** Eine Zelle der Matrix */
export interface KurseSchuelerZuordnungCell {
	/** Gibt an, ob der Schüler dem Kurs mit der Kursart der Spalte zugeordnet ist */
	isChecked: boolean;
	/** Die Aktion beim Klick oder null, wenn der Schüler dem Kurs nicht zugeordnet werden kann */
	action: KurseSchuelerZuordnungAction | null;
	/** Der Grund, weshalb die Aktion gesperrt ist, oder null */
	lockReason: string | null;
	/** Die Beschreibung der Aktion */
	title: string;
}

/** Die Schüler, auf die eine Gruppenaktion in einer Spalte wirkt */
export interface KurseSchuelerZuordnungGroupAction {
	/** Die IDs der Schüler, die zugeordnet werden bzw. die Kursart der Spalte erhalten oder aus dem Kurs entfernt werden */
	idsSchueler: number[];
	/** Gibt an, ob die Aktion für mindestens einen der Schüler gesperrt ist */
	isLocked: boolean;
}

/** Der gemeinsame Filter aller Matrizen */
export interface KurseSchuelerZuordnungMatrixFilter {
	/** Der Suchtext für Nachname und Vorname */
	search: string;
	/** Die Klassen, eine leere Liste für alle Klassen */
	klassen: string[];
	/** Gibt an, ob nur Schüler gezeigt werden, die keinem der Kurse der Matrix zugeordnet sind */
	onlyWithoutKurs: boolean;
	/** Gibt an, ob im Schienenmodus nur Schüler mit einer freien Schiene oder einem Schienenkonflikt gezeigt werden */
	onlyFreeSchieneOrSchienenkonflikt: boolean;
}

/** Ein gewählter Kurs mit seiner Schülerzuordnung und den Einträgen nach Schüler-ID für schnelle Zugriffe */
interface KurseSchuelerZuordnungKurs {
	/** Der Kurs */
	kurs: KursDaten;
	/** Die Schülerzuordnung des Kurses */
	zuordnung: KursSchuelerZuordnung;
	/** Die Einträge der Schüler im Kurs nach Schüler-ID */
	schueler: Map<number, KursSchuelerZuordnungEintrag>;
	/** Die Einträge der Kandidaten nach Schüler-ID */
	kandidaten: Map<number, KursSchuelerZuordnungEintrag>;
}

/** Die gewählten Kurse mit ihren Schülerzuordnungen, nachgeschlagen nach Kurs und nach Schüler */
interface KurseSchuelerZuordnungIndex {
	/** Die Kurse, sortiert wie die Kursauswahl */
	kurse: KurseSchuelerZuordnungKurs[];
	/** Die Kurse nach Kurs-ID */
	byKurs: Map<number, KurseSchuelerZuordnungKurs>;
	/** Die Kurse, denen ein Schüler zugeordnet ist, nach Schüler-ID, sortiert wie die Kursauswahl */
	bySchueler: Map<number, KurseSchuelerZuordnungKurs[]>;
}

/**
 * Der Bereich der Gruppenprozesse der Kurse für die Schülerzuordnung mehrerer Kurse. Er zeigt je Jahrgang eine Matrix mit den
 * Schülern in den Zeilen und den gewählten Kursen in den Spalten, bei umschaltbaren Kursarten (E/G, GKM/GKS/AB3/AB4, LK1/LK2) mit
 * einer Spalte je Kursart. Änderungen werden sofort an den Server übertragen; ausstehende Änderungen gibt es nicht. Die Einstellungen
 * (Kurswechsel, Fachwahl, erfasste Daten) teilt der Bereich mit der Schülerzuordnung eines einzelnen Kurses.
 */
export class KurseSchuelerZuordnungBereich extends GruppenprozessBereich<KursDaten, KursSchuelerZuordnung, null> {

	/** Der Schlüssel, unter dem der Bereich bei den Gruppenprozessen angemeldet ist */
	public static readonly SCHLUESSEL = new GruppenprozessBereichSchluessel<KurseSchuelerZuordnungBereich>("Gruppenprozesse der Kurse: Schülerzuordnung");

	/** Der Name des Vorgangs beim Ändern der Schülerzuordnung im ApiStatusState */
	private static readonly PENDING_CHANGE = "kurse.gruppenprozesse.schuelerzuordnung:Change";

	/** Die Kursarten für das dritte bis fünfte Abiturfach, die es erst in der Q2 gibt */
	private static readonly KURSARTEN_ONLY_IN_Q2: ReadonlySet<string> = new Set(["AB3", "AB4", "AB5"]);

	/** Die Bezeichnung des Bereiches */
	public readonly bezeichnung = "Schülerzuordnung";

	/** Gibt an, ob die vorliegenden Daten durch eine Änderung überholt sind und daher auch bei gleicher Auswahl neu geladen werden */
	private _isOutdated = false;

	/** Der Filter nach dem Schüler-Status für die Schüler, die keinem der Kurse zugeordnet sind */
	private readonly _statusFilter = new SchuelerStatusFilter([SchuelerStatus.AKTIV, SchuelerStatus.EXTERN]);

	/** Der gemeinsame Filter aller Matrizen */
	private readonly _filter: Ref<KurseSchuelerZuordnungMatrixFilter> = ref(KurseSchuelerZuordnungBereich.createFilter());

	/** Die gewählten Kurse mit ihren Schülerzuordnungen, damit Zellen, Hinweise und Filter nicht alle Kurse und Einträge durchsuchen */
	private readonly _index: ComputedRef<KurseSchuelerZuordnungIndex>;

	/** Die Matrizen je Jahrgang vor Anwendung des Filters */
	private readonly _matricesUnfiltered: ComputedRef<KurseSchuelerZuordnungMatrix[]>;

	/** Die Matrizen je Jahrgang nach Anwendung des Filters, ohne Matrizen ohne Treffer */
	private readonly _matrices: ComputedRef<KurseSchuelerZuordnungMatrix[]>;

	/**
	 * Erzeugt den Bereich.
	 */
	public constructor() {
		super(daten => daten.idKurs, "idKurs");
		this._index = computed(() => this.createIndex());
		this._matricesUnfiltered = computed(() => this.createMatrices());
		this._matrices = computed(() => this._matricesUnfiltered.value
			.map(matrix => ({ ...matrix, rows: this.filterRows(matrix) }))
			.filter(matrix => matrix.rows.length > 0));
	}

	public get schluessel(): GruppenprozessBereichSchluessel<KurseSchuelerZuordnungBereich> {
		return KurseSchuelerZuordnungBereich.SCHLUESSEL;
	}

	protected async ladeDatenMultiple(ids: List<number>): Promise<Iterable<KursSchuelerZuordnung>> {
		return await api.server.getKurseSchuelerZuordnung(ids, api.schema);
	}

	protected createModel(): null {
		return null;
	}

	/**
	 * Erzeugt den Filter ohne Einschränkungen.
	 *
	 * @returns der Filter
	 */
	private static createFilter(): KurseSchuelerZuordnungMatrixFilter {
		return { search: "", klassen: [], onlyWithoutKurs: false, onlyFreeSchieneOrSchienenkonflikt: false };
	}

	/**
	 * Vergleicht zwei Zeilen wie die Schülerauswahl: nach Nachname, Vorname und ID.
	 *
	 * @param a   die erste Zeile
	 * @param b   die zweite Zeile
	 *
	 * @returns das Ergebnis des Vergleichs
	 */
	private static compareRows(a: KurseSchuelerZuordnungRow, b: KurseSchuelerZuordnungRow): number {
		let cmp = JavaString.compareTo(a.nachname, b.nachname);
		if (cmp !== 0) {
			return cmp;
		}
		cmp = JavaString.compareTo(a.vorname, b.vorname);
		return (cmp !== 0) ? cmp : (a.idSchueler - b.idSchueler);
	}

	/**
	 * Erzeugt den Index der gewählten Kurse mit ihren Schülerzuordnungen, sortiert wie die Kursauswahl.
	 *
	 * @returns der Index
	 */
	private createIndex(): KurseSchuelerZuordnungIndex {
		const kurse: KurseSchuelerZuordnungKurs[] = [];
		for (const zuordnung of this.mapDaten.values()) {
			const kurs = this.istAngemeldet ? this.auswahlOrException.getEntry(zuordnung.idKurs) : null;
			if (kurs !== null) {
				kurse.push({ kurs, zuordnung, schueler: new Map([...zuordnung.schueler].map(e => [e.idSchueler, e])),
					kandidaten: new Map([...zuordnung.kandidaten].map(e => [e.idSchueler, e])) });
			}
		}
		const schienen = this.getSetting("schienenkonflikte");
		kurse.sort((a, b) => {
			const cmp = schienen ? (KurseSchuelerZuordnungBereich.getMinSchiene(a.kurs) - KurseSchuelerZuordnungBereich.getMinSchiene(b.kurs)) : 0;
			return (cmp !== 0) ? cmp : KursUtils.comparator.compare(a.kurs, b.kurs);
		});
		const byKurs = new Map<number, KurseSchuelerZuordnungKurs>();
		const bySchueler = new Map<number, KurseSchuelerZuordnungKurs[]>();
		for (const k of kurse) {
			byKurs.set(k.kurs.id, k);
			for (const idSchueler of k.schueler.keys()) {
				const kurseSchueler = bySchueler.get(idSchueler) ?? [];
				bySchueler.set(idSchueler, kurseSchueler);
				kurseSchueler.push(k);
			}
		}
		return { kurse, byKurs, bySchueler };
	}

	/**
	 * Gibt die Schülerzuordnungen der gewählten Kurse mit ihren Kursen zurück, sortiert wie die Kursauswahl.
	 *
	 * @returns die Kurse mit ihren Schülerzuordnungen
	 */
	private getKurse(): KurseSchuelerZuordnungKurs[] {
		return this._index.value.kurse;
	}

	/**
	 * Gibt die kleinste Schiene des Kurses zurück, bei einem Kurs ohne Schiene den größten Wert, damit er zuletzt einsortiert wird.
	 *
	 * @param kurs   der Kurs
	 *
	 * @returns die kleinste Schiene
	 */
	private static getMinSchiene(kurs: KursDaten): number {
		return kurs.schienen.isEmpty() ? Number.MAX_SAFE_INTEGER : Math.min(...kurs.schienen);
	}

	/**
	 * Gibt zurück, ob zwei Kurse in einer gemeinsamen Schiene liegen. Ein Kurs ohne Schiene liegt in einer eigenen Schiene.
	 *
	 * @param a   der erste Kurs
	 * @param b   der zweite Kurs
	 *
	 * @returns true, wenn die Kurse eine gemeinsame Schiene haben
	 */
	private static sharesSchiene(a: KursDaten, b: KursDaten): boolean {
		return (a.id !== b.id) && [...a.schienen].some(schiene => b.schienen.contains(schiene));
	}

	/**
	 * Gibt die Schienen des Kurses sortiert zurück.
	 *
	 * @param kurs   der Kurs
	 *
	 * @returns die Schienen
	 */
	private static getSchienenSorted(kurs: KursDaten): number[] {
		return [...kurs.schienen].sort((a, b) => a - b);
	}

	/**
	 * Gibt die Gruppen benachbarter Spalten mit denselben Schienen für die Kopfzeile der Schienen zurück. Ohne Schienenmodus gibt es
	 * keine Kopfzeile der Schienen.
	 *
	 * @param matrix   die Matrix
	 *
	 * @returns die Gruppen der Spalten
	 */
	public getSchienenGroups(matrix: KurseSchuelerZuordnungMatrix): KurseSchuelerZuordnungSchienenGroup[] {
		if (!this.getSetting("schienenkonflikte")) {
			return [];
		}
		const result: KurseSchuelerZuordnungSchienenGroup[] = [];
		for (const column of matrix.columns) {
			const schienen = KurseSchuelerZuordnungBereich.getSchienenSorted(column.kurs);
			const key = schienen.join(",");
			const last = result.at(-1);
			if (last?.key === key) {
				last.count++;
			} else {
				result.push({ key, label: (schienen.length === 0) ? "—" : `S${schienen.join("+")}`, count: 1 });
			}
		}
		return result;
	}

	/**
	 * Gibt die gewählten Kurse zurück, die im Schienenmodus mit dem Kurs in Konflikt stehen und denen der Schüler zugeordnet ist.
	 * Beim Zuordnen zum Kurs verlässt der Schüler diese Kurse.
	 *
	 * @param kurs         der Kurs
	 * @param idSchueler   die ID des Schülers
	 *
	 * @returns die Kurse mit dem Eintrag des Schülers, leer ohne Schienenmodus
	 */
	private getSchienenkonflikte(kurs: KursDaten, idSchueler: number): { kurs: KursDaten, entry: KursSchuelerZuordnungEintrag }[] {
		if (!this.getSetting("schienenkonflikte")) {
			return [];
		}
		const result: { kurs: KursDaten, entry: KursSchuelerZuordnungEintrag }[] = [];
		for (const k of this._index.value.bySchueler.get(idSchueler) ?? []) {
			const entry = k.schueler.get(idSchueler);
			if ((entry !== undefined) && KurseSchuelerZuordnungBereich.sharesSchiene(kurs, k.kurs)) {
				result.push({ kurs: k.kurs, entry });
			}
		}
		return result;
	}

	/**
	 * Ermittelt für einen Schüler im Schienenmodus die Paare von Kursen der Matrix in gemeinsamer Schiene, denen er zugeordnet ist, und
	 * die Schienen der Kurse der Matrix, in denen er keinem Kurs zugeordnet ist.
	 *
	 * @param row     die Zeile des Schülers
	 * @param columns   die Spalten der Matrix
	 *
	 * @returns die Kürzel der Kurse je Konflikt und die freien Schienen, leer ohne Schienenmodus
	 */
	private getSchienenStatus(row: KurseSchuelerZuordnungRow, columns: KurseSchuelerZuordnungColumn[]): { schienenkonflikte: string[][], freeSchienen: number[] } {
		if (!this.getSetting("schienenkonflikte")) {
			return { schienenkonflikte: [], freeSchienen: [] };
		}
		const kurse = columns.filter(s => s.isFirst).map(s => s.kurs);
		const idsKurseSchueler = new Set((this._index.value.bySchueler.get(row.idSchueler) ?? []).map(k => k.kurs.id));
		const occupied = kurse.filter(k => idsKurseSchueler.has(k.id));
		const schienenkonflikte: string[][] = [];
		occupied.forEach((a, i) => occupied.slice(i + 1).filter(b => KurseSchuelerZuordnungBereich.sharesSchiene(a, b))
			.forEach(b => schienenkonflikte.push([a.kuerzel, b.kuerzel])));
		const occupiedSchienen = new Set(occupied.flatMap(k => [...k.schienen]));
		const freeSchienen = [...new Set(kurse.flatMap(k => [...k.schienen]))].filter(schiene => !occupiedSchienen.has(schiene)).sort((a, b) => a - b);
		return { schienenkonflikte, freeSchienen };
	}

	/**
	 * Erzeugt die Spalten der Kurse: eine Spalte je Kurs bzw. je umschaltbarer Kursart. Die Kursarten AB3 bis AB5 entfallen außerhalb
	 * der Q2, auch wenn ein Kurs sie wegen seiner Schüler der Q2 anbietet.
	 *
	 * @param kurse             die Kurse mit ihren Schülerzuordnungen
	 * @param isQ2              gibt an, ob die Spalten für die Q2 sind
	 * @param isSchienenmodus   gibt an, ob der Schienenmodus aktiv ist und die Spalten nach Schienen gruppiert sind
	 *
	 * @returns die Spalten
	 */
	private static createColumns(kurse: { kurs: KursDaten, zuordnung: KursSchuelerZuordnung }[], isQ2: boolean,
		isSchienenmodus: boolean): KurseSchuelerZuordnungColumn[] {
		const result: KurseSchuelerZuordnungColumn[] = [];
		const schienen = kurse.map(({ kurs }) => KurseSchuelerZuordnungBereich.getSchienenSorted(kurs).join(","));
		kurse.forEach(({ kurs, zuordnung }, indexKurs) => {
			const kursarten: (string | null)[] = zuordnung.kursarten.isEmpty() ? [null]
				: [...zuordnung.kursarten].filter(k => isQ2 || !KurseSchuelerZuordnungBereich.KURSARTEN_ONLY_IN_Q2.has(k));
			const isLastKurs = isSchienenmodus && (schienen[indexKurs] !== schienen.at(indexKurs + 1));
			kursarten.forEach((kursart, index) => result.push({ key: `${kurs.id}-${kursart ?? ""}`, kurs, zuordnung, kursart,
				isFirst: index === 0, count: kursarten.length, isLastInSchienenGroup: isLastKurs && (index === kursarten.length - 1), isLastInKursGroup: index === kursarten.length - 1 }));
		});
		return result;
	}

	/**
	 * Erzeugt die Matrizen je Jahrgang. Eine Matrix enthält die Schüler des Jahrgangs, die einem der Kurse zugeordnet sind oder
	 * zugeordnet werden können, und die Kurse, in denen das für mindestens einen Schüler des Jahrgangs zutrifft. Die Matrizen sind wie
	 * der Jahrgangskatalog sortiert, die Schüler ohne Jahrgang folgen am Ende.
	 *
	 * @returns die Matrizen
	 */
	private createMatrices(): KurseSchuelerZuordnungMatrix[] {
		const kurseAuswahlState = useKurseAuswahlState();
		const kurse = this.getKurse();
		const rowsByJahrgang = new Map<number | null, Map<number, KurseSchuelerZuordnungRow>>();
		const kurseByJahrgang = new Map<number | null, Set<number>>();
		for (const { kurs, zuordnung } of kurse) {
			for (const entries of [zuordnung.schueler, zuordnung.kandidaten]) {
				for (const e of entries) {
					const rows = rowsByJahrgang.get(e.idJahrgang) ?? new Map<number, KurseSchuelerZuordnungRow>();
					rowsByJahrgang.set(e.idJahrgang, rows);
					if (!rows.has(e.idSchueler)) {
						rows.set(e.idSchueler, { idSchueler: e.idSchueler, nachname: e.nachname, vorname: e.vorname, klasse: e.klasse, status: e.status,
							idJahrgang: e.idJahrgang });
					}
					const idsKurse = kurseByJahrgang.get(e.idJahrgang) ?? new Set<number>();
					kurseByJahrgang.set(e.idJahrgang, idsKurse.add(kurs.id));
				}
			}
		}
		const order = new Map<number, number>();
		let index = 0;
		for (const jahrgang of kurseAuswahlState.jahrgaenge.list()) {
			order.set(jahrgang.id, index++);
		}
		const idsJahrgaenge = [...rowsByJahrgang.keys()].sort((a, b) =>
			((a === null) ? Number.MAX_SAFE_INTEGER : (order.get(a) ?? Number.MAX_SAFE_INTEGER - 1))
			- ((b === null) ? Number.MAX_SAFE_INTEGER : (order.get(b) ?? Number.MAX_SAFE_INTEGER - 1)));
		return idsJahrgaenge.map(idJahrgang => {
			const jahrgang = (idJahrgang === null) ? null : kurseAuswahlState.jahrgaenge.get(idJahrgang);
			const idsKurse = kurseByJahrgang.get(idJahrgang) ?? new Set<number>();
			return {
				key: `jahrgang-${idJahrgang ?? "ohne"}`,
				idJahrgang,
				label: KurseSchuelerZuordnungBereich.getMatrixLabel(idJahrgang, jahrgang),
				isGost: KurseSchuelerZuordnungBereich.isGost(jahrgang),
				columns: KurseSchuelerZuordnungBereich.createColumns(kurse.filter(k => idsKurse.has(k.kurs.id)),
					KurseSchuelerZuordnungBereich.getJahrgangStatistik(jahrgang) === Jahrgaenge.Q2, this.getSetting("schienenkonflikte")),
				rows: [...(rowsByJahrgang.get(idJahrgang)?.values() ?? [])].sort((a, b) => KurseSchuelerZuordnungBereich.compareRows(a, b)),
			};
		});
	}

	/**
	 * Gibt die Bezeichnung der Matrix eines Jahrgangs zurück.
	 *
	 * @param idJahrgang   die ID des Jahrgangs oder null
	 * @param jahrgang     der Jahrgang aus dem Katalog oder null
	 *
	 * @returns die Bezeichnung
	 */
	private static getMatrixLabel(idJahrgang: number | null, jahrgang: JahrgangsDaten | null): string {
		if (idJahrgang === null) {
			return "Ohne Jahrgang";
		}
		if (jahrgang === null) {
			return "Jahrgang";
		}
		return ((jahrgang.bezeichnung !== null) && (jahrgang.bezeichnung !== "")) ? jahrgang.bezeichnung : `Jahrgang ${jahrgang.kuerzel ?? ""}`;
	}

	/**
	 * Gibt zurück, ob der Jahrgang zur gymnasialen Oberstufe gehört (EF, Q1 oder Q2).
	 *
	 * @param jahrgang   der Jahrgang oder null
	 *
	 * @returns true bei einem Jahrgang der gymnasialen Oberstufe
	 */
	private static isGost(jahrgang: JahrgangsDaten | null): boolean {
		const asd = KurseSchuelerZuordnungBereich.getJahrgangStatistik(jahrgang);
		return (asd === Jahrgaenge.EF) || (asd === Jahrgaenge.Q1) || (asd === Jahrgaenge.Q2);
	}

	private static getJahrgangStatistik(jahrgang: JahrgangsDaten | null): Jahrgaenge | null {
		return ((jahrgang === null) || (jahrgang.idJahrgangStatistik === null)) ? null : Jahrgaenge.data().getWertByIDOrNull(jahrgang.idJahrgangStatistik);
	}

	/**
	 * Gibt zurück, ob der Schüler einem der Kurse der Spalten zugeordnet ist.
	 *
	 * @param row    die Zeile des Schülers
	 * @param columns  die Spalten
	 *
	 * @returns true, wenn der Schüler einem der Kurse zugeordnet ist
	 */
	private isInAnyKurs(row: KurseSchuelerZuordnungRow, columns: KurseSchuelerZuordnungColumn[]): boolean {
		return columns.some(column => this.getEntryInKurs(column, row.idSchueler) !== null);
	}

	/**
	 * Filtert die Zeilen einer Matrix. Schüler, die einem der Kurse zugeordnet sind, werden unabhängig vom Status gezeigt, die übrigen
	 * nur mit einem Status des Status-Filters.
	 *
	 * @param matrix   die Matrix
	 *
	 * @returns die gefilterten Zeilen
	 */
	private filterRows(matrix: KurseSchuelerZuordnungMatrix): KurseSchuelerZuordnungRow[] {
		const filter = this._filter.value;
		const search = filter.search.trim().toLocaleLowerCase("de-DE");
		const withStatus = new Set(this._statusFilter.filter(matrix.rows));
		return matrix.rows.filter(row => {
			const inKurs = this.isInAnyKurs(row, matrix.columns);
			return (inKurs || withStatus.has(row))
				&& (!filter.onlyWithoutKurs || !inKurs)
				&& (!filter.onlyFreeSchieneOrSchienenkonflikt || this.hasFreeSchieneOrSchienenkonflikt(row, matrix.columns))
				&& ((filter.klassen.length === 0) || ((row.klasse !== null) && filter.klassen.includes(row.klasse)))
				&& ((search === "") || `${row.nachname}, ${row.vorname}`.toLocaleLowerCase("de-DE").includes(search));
		});
	}

	/**
	 * Gibt zurück, ob der Schüler im Schienenmodus eine freie Schiene oder einen Schienenkonflikt hat. Ohne Schienenmodus trifft das
	 * auf alle Schüler zu, damit der Filter dann nicht greift.
	 *
	 * @param row     die Zeile des Schülers
	 * @param columns   die Spalten der Matrix
	 *
	 * @returns true bei einer freien Schiene oder einem Schienenkonflikt
	 */
	private hasFreeSchieneOrSchienenkonflikt(row: KurseSchuelerZuordnungRow, columns: KurseSchuelerZuordnungColumn[]): boolean {
		if (!this.getSetting("schienenkonflikte")) {
			return true;
		}
		const status = this.getSchienenStatus(row, columns);
		return (status.schienenkonflikte.length > 0) || (status.freeSchienen.length > 0);
	}

	/**
	 * Gibt die Zeilen der Matrix zurück, bei aktivierter Gruppierung nach Klassen mit einer Zeile je Klasse vor ihren Schülern. Die
	 * Klassen sind sortiert, Schüler ohne Klasse folgen am Ende.
	 *
	 * @param matrix   die Matrix
	 *
	 * @returns die Zeilen
	 */
	public getGroupedRows(matrix: KurseSchuelerZuordnungMatrix): KurseSchuelerZuordnungGroupedRow[] {
		const schueler = (row: KurseSchuelerZuordnungRow): KurseSchuelerZuordnungGroupedRow => ({ type: "schueler", key: `s${row.idSchueler}`, row });
		if (!this.getSetting("gruppierungKlassen")) {
			return matrix.rows.map(schueler);
		}
		const byKlasse = new Map<string | null, KurseSchuelerZuordnungRow[]>();
		for (const row of matrix.rows) {
			const klasse = ((row.klasse === null) || (row.klasse === "")) ? null : row.klasse;
			byKlasse.set(klasse, [...(byKlasse.get(klasse) ?? []), row]);
		}
		const klassen = [...byKlasse.keys()].sort((a, b) => (a === null) ? 1 : ((b === null) ? -1 : a.localeCompare(b, "de-DE", { numeric: true })));
		return klassen.flatMap(klasse => {
			const rows = byKlasse.get(klasse) ?? [];
			return [{ type: "klasse" as const, key: `k${klasse ?? ""}`, klasse, idsSchueler: rows.map(z => z.idSchueler) }, ...rows.map(schueler)];
		});
	}

	/**
	 * Gibt die Matrizen je Jahrgang nach Anwendung des Filters zurück, ohne Matrizen ohne Treffer.
	 *
	 * @returns die Matrizen
	 */
	public get matrices(): KurseSchuelerZuordnungMatrix[] {
		return this._matrices.value;
	}

	/**
	 * Gibt zurück, ob einer der gewählten Kurse zur gymnasialen Oberstufe gehört, unabhängig vom Filter.
	 *
	 * @returns true, wenn einer der Kurse zur gymnasialen Oberstufe gehört
	 */
	public get hasGost(): boolean {
		return [...this.mapDaten.values()].some(z => z.istGost);
	}

	/**
	 * Gibt den Filter nach dem Schüler-Status zurück. Er gilt für die Schüler, die keinem der Kurse zugeordnet sind.
	 *
	 * @returns der Filter
	 */
	public get statusFilter(): SchuelerStatusFilter {
		return this._statusFilter;
	}

	/**
	 * Gibt den gemeinsamen Filter aller Matrizen zurück.
	 *
	 * @returns der Filter
	 */
	public get filter(): KurseSchuelerZuordnungMatrixFilter {
		return this._filter.value;
	}

	/**
	 * Setzt den gemeinsamen Filter aller Matrizen.
	 *
	 * @param filter   die geänderten Werte des Filters
	 */
	public setFilter(filter: Partial<KurseSchuelerZuordnungMatrixFilter>): void {
		this._filter.value = { ...this._filter.value, ...filter };
	}

	/**
	 * Gibt die Klassen aller Schüler der Matrizen für den Filter zurück.
	 *
	 * @returns die Klassen, sortiert
	 */
	public get klassen(): string[] {
		const klassen = new Set<string>();
		for (const matrix of this._matricesUnfiltered.value) {
			for (const row of matrix.rows) {
				if ((row.klasse !== null) && (row.klasse !== "")) {
					klassen.add(row.klasse);
				}
			}
		}
		return [...klassen].sort((a, b) => a.localeCompare(b, "de-DE", { numeric: true }));
	}

	/**
	 * Gibt den Wert einer Einstellung zurück. Die Einstellungen gelten auch für die Schülerzuordnung eines einzelnen Kurses.
	 *
	 * @param setting   die Einstellung
	 *
	 * @returns der Wert
	 */
	public getSetting(setting: KursSchuelerZuordnungSetting): boolean {
		return useKurseAuswahlState().schuelerzuordnung.getSetting(setting);
	}

	/**
	 * Setzt den Wert einer Einstellung für die Dauer der Sitzung, auch für die Schülerzuordnung eines einzelnen Kurses.
	 *
	 * @param setting   die Einstellung
	 * @param value     der neue Wert
	 */
	public async setSetting(setting: KursSchuelerZuordnungSetting, value: boolean): Promise<void> {
		await useKurseAuswahlState().schuelerzuordnung.setSetting(setting, value);
	}

	/**
	 * Gibt an, ob der Benutzer die Schülerzuordnung ändern darf.
	 *
	 * @returns true, wenn der Benutzer die Schülerzuordnung ändern darf
	 */
	public get hatKompetenzUpdate(): boolean {
		return useKurseAuswahlState().schuelerzuordnung.hatKompetenzUpdate;
	}

	/**
	 * Gibt den Eintrag des Schülers im Kurs der Spalte zurück.
	 *
	 * @param column       die Spalte
	 * @param idSchueler   die ID des Schülers
	 *
	 * @returns der Eintrag oder null, wenn der Schüler nicht im Kurs ist
	 */
	public getEntryInKurs(column: KurseSchuelerZuordnungColumn, idSchueler: number): KursSchuelerZuordnungEintrag | null {
		return this._index.value.byKurs.get(column.kurs.id)?.schueler.get(idSchueler) ?? null;
	}

	/**
	 * Gibt den Eintrag des Schülers als Kandidat des Kurses der Spalte zurück.
	 *
	 * @param column       die Spalte
	 * @param idSchueler   die ID des Schülers
	 *
	 * @returns der Eintrag oder null, wenn der Schüler dem Kurs nicht zugeordnet werden kann
	 */
	private getKandidat(column: KurseSchuelerZuordnungColumn, idSchueler: number): KursSchuelerZuordnungEintrag | null {
		return this._index.value.byKurs.get(column.kurs.id)?.kandidaten.get(idSchueler) ?? null;
	}

	/**
	 * Gibt zurück, ob der Schüler im Kurs in der Spalte angezeigt wird. Passt seine Kursart zu keiner Spalte, so wird er in keiner
	 * angezeigt, sondern erhält einen Hinweis (siehe {@link getHinweise}).
	 *
	 * @param column    die Spalte
	 * @param entry   der Eintrag des Schülers im Kurs
	 *
	 * @returns true, wenn der Schüler in der Spalte angezeigt wird
	 */
	private static isInColumn(column: KurseSchuelerZuordnungColumn, entry: KursSchuelerZuordnungEintrag): boolean {
		return (column.kursart === null) || (column.kursart === entry.kursart);
	}

	/**
	 * Gibt den Grund zurück, weshalb die Kursart der Spalte wegen der Fachwahl gesperrt ist: in der gymnasialen Oberstufe, wenn nur im
	 * Rahmen der Fachwahl zugeordnet werden darf und die Kursart nicht der Fachwahl entspricht.
	 *
	 * @param column    die Spalte
	 * @param entry   der Eintrag des Schülers
	 *
	 * @returns der Grund oder null
	 */
	private getFachwahlLock(column: KurseSchuelerZuordnungColumn, entry: KursSchuelerZuordnungEintrag): string | null {
		if (!column.zuordnung.istGost || !this.getSetting("nurMitFachwahl") || (entry.hatFachwahl === null)) {
			return null;
		}
		if (entry.hatFachwahl === false) {
			return "Gesperrt: Keine passende Fachwahl in der Laufbahnplanung.";
		}
		if ((column.kursart !== null) && (entry.kursartFachwahl !== column.kursart)) {
			return `Gesperrt: Laut Fachwahl in der Laufbahnplanung ist die Kursart ${entry.kursartFachwahl ?? "eine andere"}.`;
		}
		return null;
	}

	/**
	 * Gibt die Zelle des Schülers in der Spalte zurück: ob er dort zugeordnet ist, welche Aktion ein Klick auslöst und ob sie gesperrt
	 * ist. Die Sperren entsprechen den Prüfungen des Servers.
	 *
	 * @param row    die Zeile des Schülers
	 * @param column   die Spalte
	 *
	 * @returns die Zelle
	 */
	public getCell(row: KurseSchuelerZuordnungRow, column: KurseSchuelerZuordnungColumn): KurseSchuelerZuordnungCell {
		const kuerzel = column.kurs.kuerzel;
		const entryInKurs = this.getEntryInKurs(column, row.idSchueler);
		if (entryInKurs !== null) {
			if (KurseSchuelerZuordnungBereich.isInColumn(column, entryInKurs)) {
				const lockReason = (entryInKurs.hatErfassteDaten && this.getSetting("sperreBeiErfasstenDaten"))
					? "Entfernen gesperrt: Es sind bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst." : null;
				return { isChecked: true, action: "remove", lockReason, title: `Aus dem Kurs ${kuerzel} entfernen` };
			}
			return { isChecked: false, action: "kursart", lockReason: this.getFachwahlLock(column, entryInKurs),
				title: `Im Kurs ${kuerzel} auf die Kursart ${column.kursart ?? ""} setzen` };
		}
		const kandidat = this.getKandidat(column, row.idSchueler);
		if (kandidat === null) {
			return { isChecked: false, action: null, lockReason: null, title: "" };
		}
		let title = `Dem Kurs ${kuerzel} zuordnen` + ((column.kursart === null) ? "" : ` (Kursart ${column.kursart})`);
		const kurswechsel = (kandidat.andererKurs !== null) && this.getSetting("kurswechsel");
		if (kurswechsel) {
			title += ` – Kurswechsel aus ${kandidat.andererKurs}`;
		}
		// Den anderen Kurs im Fach verlässt der Schüler schon durch den Kurswechsel
		const schienenkonflikte = this.getSchienenkonflikte(column.kurs, row.idSchueler).filter(k => !kurswechsel || (k.kurs.id !== kandidat.idAndererKurs));
		if (schienenkonflikte.length > 0) {
			title += ` – verlässt ${schienenkonflikte.map(k => k.kurs.kuerzel).join(", ")}`;
		}
		let lockReason = this.getFachwahlLock(column, kandidat);
		if ((lockReason === null) && kurswechsel && kandidat.hatErfassteDaten && this.getSetting("sperreBeiErfasstenDaten")) {
			lockReason = `Kurswechsel gesperrt: Im Kurs ${kandidat.andererKurs} sind bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst.`;
		}
		const conflictWithData = schienenkonflikte.find(k => k.entry.hatErfassteDaten);
		if ((lockReason === null) && (conflictWithData !== undefined) && this.getSetting("sperreBeiErfasstenDaten")) {
			lockReason = `Schienenkonflikt gesperrt: Im Kurs ${conflictWithData.kurs.kuerzel} sind bereits Noten, Teilleistungen, Mahnungen, Bemerkungen oder Fehlstunden erfasst.`;
		}
		return { isChecked: false, action: "assign", lockReason, title };
	}

	/**
	 * Gibt die Hinweise zu einem Schüler in einer Matrix zurück: als Warnung, wenn er mehreren Kursen desselben Fachs zugeordnet ist,
	 * wenn seine Kursart in einem Kurs zu keiner Spalte passt oder im Schienenmodus Kursen in einer gemeinsamen Schiene, und im Schienenmodus die Schienen, in denen er keinem Kurs zugeordnet ist.
	 *
	 * @param row    die Zeile des Schülers
	 * @param matrix   die Matrix
	 *
	 * @returns die Hinweise
	 */
	public getHinweise(row: KurseSchuelerZuordnungRow, matrix: KurseSchuelerZuordnungMatrix): KursSchuelerZuordnungHinweis[] {
		const kurseByFach = new Map<number, string[]>();
		for (const column of matrix.columns) {
			if (column.isFirst && (this.getEntryInKurs(column, row.idSchueler) !== null)) {
				kurseByFach.set(column.kurs.idFach, [...(kurseByFach.get(column.kurs.idFach) ?? []), column.kurs.kuerzel]);
			}
		}
		const result: KursSchuelerZuordnungHinweis[] = [];
		for (const kurse of kurseByFach.values()) {
			if (kurse.length > 1) {
				result.push({ text: `Fach mehrfach: ${kurse.join(", ")}`, description: "Der Schüler ist mehreren Kursen desselben Fachs zugeordnet.",
					isWarning: true });
			}
		}
		for (const { kurs, kursart } of this.getKurseWithInvalidKursart(row, matrix.columns)) {
			result.push({ text: `${kurs.kuerzel}: ${(kursart === null) ? "ohne Kursart" : `Kursart ${kursart}`}`,
				description: `Der Schüler ist dem Kurs ${kurs.kuerzel} zugeordnet, seine Kursart ist dort aber nicht zulässig. Ein Klick auf eine der Kursarten setzt sie neu.`,
				isWarning: true });
		}
		const status = this.getSchienenStatus(row, matrix.columns);
		for (const [a, b] of status.schienenkonflikte) {
			result.push({ text: `Schienenkonflikt: ${a} und ${b}`, description: `Die Kurse ${a} und ${b} liegen in einer gemeinsamen Schiene.`, isWarning: true });
		}
		if (status.freeSchienen.length > 0) {
			const schienen = status.freeSchienen.join(", ");
			result.push({ text: (status.freeSchienen.length === 1) ? `Schiene ${schienen} frei` : `Schienen ${schienen} frei`,
				description: "In diesen Schienen ist der Schüler keinem der Kurse zugeordnet.", isWarning: false });
		}
		return result;
	}

	/**
	 * Gibt die Kurse des Schülers zurück, in denen seine Kursart zu keiner der Spalten des Kurses passt.
	 *
	 * @param row       die Zeile des Schülers
	 * @param columns   die Spalten der Matrix
	 *
	 * @returns die Kurse mit der Kursart des Schülers
	 */
	private getKurseWithInvalidKursart(row: KurseSchuelerZuordnungRow, columns: KurseSchuelerZuordnungColumn[]): { kurs: KursDaten, kursart: string | null }[] {
		const result: { kurs: KursDaten, kursart: string | null }[] = [];
		for (const column of columns) {
			const entry = column.isFirst ? this.getEntryInKurs(column, row.idSchueler) : null;
			if ((entry !== null) && !columns.some(c => (c.kurs.id === column.kurs.id) && KurseSchuelerZuordnungBereich.isInColumn(c, entry))) {
				result.push({ kurs: column.kurs, kursart: entry.kursart });
			}
		}
		return result;
	}

	/**
	 * Gibt die Schüler zurück, auf die das Zuordnen der markierten Schüler zur Spalte wirkt: Schüler, die dem Kurs zugeordnet werden
	 * können oder im Kurs eine andere Kursart haben.
	 *
	 * @param column        die Spalte
	 * @param idsSchueler   die IDs der markierten Schüler
	 *
	 * @returns die betroffenen Schüler und ob die Aktion für einen von ihnen gesperrt ist
	 */
	public getGroupActionAssign(column: KurseSchuelerZuordnungColumn, idsSchueler: Iterable<number>): KurseSchuelerZuordnungGroupAction {
		return this.getGroupAction(column, idsSchueler, cell => (cell.action === "assign") || (cell.action === "kursart"));
	}

	/**
	 * Gibt die Schüler zurück, auf die das Entfernen der markierten Schüler aus der Spalte wirkt: Schüler, die dem Kurs mit der Kursart
	 * der Spalte zugeordnet sind.
	 *
	 * @param column        die Spalte
	 * @param idsSchueler   die IDs der markierten Schüler
	 *
	 * @returns die betroffenen Schüler und ob die Aktion für einen von ihnen gesperrt ist
	 */
	public getGroupActionRemove(column: KurseSchuelerZuordnungColumn, idsSchueler: Iterable<number>): KurseSchuelerZuordnungGroupAction {
		return this.getGroupAction(column, idsSchueler, cell => cell.action === "remove");
	}

	private getGroupAction(column: KurseSchuelerZuordnungColumn, idsSchueler: Iterable<number>,
		isBetroffen: (cell: KurseSchuelerZuordnungCell) => boolean): KurseSchuelerZuordnungGroupAction {
		const result: KurseSchuelerZuordnungGroupAction = { idsSchueler: [], isLocked: false };
		for (const idSchueler of idsSchueler) {
			const cell = this.getCell({ idSchueler, nachname: "", vorname: "", klasse: null, status: -1, idJahrgang: null }, column);
			if (isBetroffen(cell)) {
				result.idsSchueler.push(idSchueler);
				result.isLocked ||= (cell.lockReason !== null);
			}
		}
		return result;
	}

	/**
	 * Führt die Aktion der Zelle aus.
	 *
	 * @param row    die Zeile des Schülers
	 * @param column   die Spalte
	 */
	public async executeCellAction(row: KurseSchuelerZuordnungRow, column: KurseSchuelerZuordnungColumn): Promise<void> {
		const cell = this.getCell(row, column);
		if ((cell.action === null) || (cell.lockReason !== null)) {
			return;
		}
		if (cell.action === "remove") {
			await this.remove(column, [row.idSchueler]);
		} else {
			await this.assign(column, [row.idSchueler]);
		}
	}

	/**
	 * Ordnet die Schüler dem Kurs der Spalte mit der Kursart der Spalte zu. Schüler, die bereits im Kurs sind, erhalten die Kursart der
	 * Spalte. Im Schienenmodus verlassen die Schüler die gewählten Kurse, die eine gemeinsame Schiene mit dem Kurs haben.
	 *
	 * @param column        die Spalte
	 * @param idsSchueler   die IDs der Schüler
	 */
	public async assign(column: KurseSchuelerZuordnungColumn, idsSchueler: number[]): Promise<void> {
		const idsInKurs = idsSchueler.filter(id => this.getEntryInKurs(column, id) !== null);
		const idsNew = idsSchueler.filter(id => this.getEntryInKurs(column, id) === null);
		await this.applyChange(async () => {
			if (idsNew.length > 0) {
				const request = this.createRequest(column, idsNew);
				const idsSchienenkonflikte = new Set(idsNew.flatMap(id => this.getSchienenkonflikte(column.kurs, id).map(k => k.kurs.id)));
				request.idsKurseSchienenkonflikt.addAll(ArrayList.of(...idsSchienenkonflikte));
				await api.server.assignKurseSchueler(ArrayList.of(request), api.schema);
			}
			if (idsInKurs.length > 0) {
				await api.server.setKurseSchuelerKursart(ArrayList.of(this.createRequest(column, idsInKurs)), api.schema);
			}
		});
	}

	/**
	 * Entfernt die Schüler aus dem Kurs der Spalte. Die Leistungsdaten bleiben erhalten, nur der Kurs wird gelöst.
	 *
	 * @param column        die Spalte
	 * @param idsSchueler   die IDs der Schüler
	 */
	public async remove(column: KurseSchuelerZuordnungColumn, idsSchueler: number[]): Promise<void> {
		await this.applyChange(async () => {
			await api.server.removeKurseSchueler(ArrayList.of(this.createRequest(column, idsSchueler)), api.schema);
		});
	}

	/**
	 * Erstellt die Anfrage für den Kurs der Spalte mit den Schülern, der Kursart der Spalte und den Einstellungen der Sitzung.
	 *
	 * @param column        die Spalte
	 * @param idsSchueler   die IDs der Schüler
	 *
	 * @returns die Anfrage
	 */
	protected createRequest(column: KurseSchuelerZuordnungColumn, idsSchueler: number[]): KursSchuelerZuordnungRequest {
		const request = new KursSchuelerZuordnungRequest();
		request.idKurs = column.kurs.id;
		request.idsSchueler.addAll(ArrayList.of(...idsSchueler));
		request.kursart = column.kursart;
		request.kurswechsel = this.getSetting("kurswechsel");
		request.nurMitFachwahl = this.getSetting("nurMitFachwahl");
		request.sperreBeiErfasstenDaten = this.getSetting("sperreBeiErfasstenDaten");
		return request;
	}

	/**
	 * Gibt zurück, ob gerade eine Änderung der Schülerzuordnung läuft, einschließlich des anschließenden Neuladens.
	 *
	 * @returns true, wenn eine Änderung läuft
	 */
	public get hasPendingChange(): boolean {
		return useApiStatusState().isPending(KurseSchuelerZuordnungBereich.PENDING_CHANGE);
	}

	/**
	 * Lädt die Daten der Mehrfachauswahl. Nach einer Änderung werden die Daten aller Kurse neu geladen, nicht nur die fehlenden.
	 *
	 * @param idsAuswahl   die IDs der Kurse der Mehrfachauswahl
	 *
	 * @returns eine Promise mit der Funktion, welche die geladenen Daten übernimmt
	 */
	public override async loadForMultiSelection(idsAuswahl: List<number>): Promise<() => void> {
		if (!this._isOutdated) {
			return await super.loadForMultiSelection(idsAuswahl);
		}
		const mapDaten = new HashMap<number, KursSchuelerZuordnung>();
		for (const zuordnung of idsAuswahl.isEmpty() ? [] : await this.ladeDatenMultiple(idsAuswahl)) {
			mapDaten.put(zuordnung.idKurs, zuordnung);
		}
		return () => {
			this._isOutdated = false;
			this.setPatchedState({ mapDaten });
		};
	}

	/**
	 * Führt eine Änderung aus und lädt anschließend die Schülerzuordnungen aller gewählten Kurse neu, da eine Änderung auch andere
	 * Kurse betreffen kann (Kurswechsel). In den Einträgen der Kursliste werden die Schüler der geänderten Kurse aktualisiert. Läuft
	 * bereits eine Änderung, so wird keine weitere ausgeführt.
	 *
	 * @param change   die Änderung
	 */
	private async applyChange(change: () => Promise<void>): Promise<void> {
		if (this.hasPendingChange) {
			return;
		}
		await useApiStatusState().call(async () => {
			const before = new Map([...this.mapDaten.values()].map(z => [z.idKurs, KurseSchuelerZuordnungBereich.getIdsSchueler(z)]));
			try {
				await change();
			} finally {
				await this.reload();
				await this.updateKurse(before);
			}
		}, KurseSchuelerZuordnungBereich.PENDING_CHANGE);
	}

	/** Gibt zurück, ob die Daten durch eine Änderung überholt sind und neu geladen werden müssen */
	private get needsReload(): boolean {
		return this._isOutdated && this.istAngemeldet;
	}

	/**
	 * Lädt die Schülerzuordnungen der aktuell gewählten Kurse neu. Das Laden läuft über den Orchestrator der Gruppenprozesse, damit Daten,
	 * die vor der Änderung angefordert wurden und erst danach eintreffen, nicht mehr übernommen werden. Ändert sich währenddessen die
	 * Auswahl, so wird erneut geladen.
	 */
	private async reload(): Promise<void> {
		const auswahl = useKurseAuswahlState();
		this._isOutdated = true;
		while (this.needsReload) {
			const apply = await auswahl.gruppenprozesse.loadForMultiSelection(auswahl.getMultiSelection());
			apply();
		}
	}

	/**
	 * Aktualisiert in den Einträgen der Kursliste die Schüler der Kurse, deren Schüler sich geändert haben. Kurse, die nicht mehr in der
	 * Kursliste sind (z. B. nach einem Wechsel des Schuljahresabschnitts), entfallen.
	 *
	 * @param before   die IDs der Schüler vor der Änderung, zugeordnet zur ID des Kurses
	 */
	private async updateKurse(before: Map<number, string>): Promise<void> {
		const auswahl = useKurseAuswahlState();
		const ids = auswahl.isAvailable ? [...before.keys()].filter(id => auswahl.getEntry(id) !== null) : [];
		// Für inzwischen abgewählte Kurse liegen keine neuen Daten vor
		const deselected = ids.filter(id => !this.mapDaten.containsKey(id));
		const zuordnungen = [
			...ids.map(id => this.mapDaten.get(id)).filter(z => z !== null),
			...((deselected.length === 0) ? [] : await this.ladeDatenMultiple(ArrayList.of(...deselected))),
		];
		const changed = zuordnungen.filter(z => KurseSchuelerZuordnungBereich.getIdsSchueler(z) !== before.get(z.idKurs)).map(z => z.idKurs);
		const kurse = await Promise.all(changed.map(async id => await api.server.getKurs(api.schema, id)));
		for (const kurs of kurse) {
			const eintrag = auswahl.isAvailable ? auswahl.getEntry(kurs.id) : null;
			if (eintrag !== null) {
				eintrag.schueler = kurs.schueler;
			}
		}
		if (kurse.length > 0) {
			auswahl.commit();
		}
	}

	/**
	 * Gibt die IDs der Schüler im Kurs als sortierte, kommagetrennte Zeichenkette zurück, um Änderungen zu erkennen.
	 *
	 * @param zuordnung   die Schülerzuordnung
	 *
	 * @returns die IDs der Schüler
	 */
	private static getIdsSchueler(zuordnung: KursSchuelerZuordnung): string {
		return [...zuordnung.schueler].map(e => e.idSchueler).sort((a, b) => a - b).join(",");
	}

	/**
	 * Navigiert zu den Leistungsdaten des Schülers im Lernabschnitt, den auch die Schülerzuordnung verwendet: der Lernabschnitt mit
	 * der Wechselnummer 0 im Schuljahresabschnitt der Kurse.
	 *
	 * @param row   die Zeile des Schülers
	 */
	public async gotoLeistungsdaten(row: KurseSchuelerZuordnungRow): Promise<void> {
		await RouteManager.doRoute(routeSchuelerLernabschnittLeistungen.getRoute({
			id: row.idSchueler, abschnitt: useKurseAuswahlState().schuljahresabschnitt.id, wechselNr: 0,
		}));
	}

	public override abmelden(): void {
		super.abmelden();
		this._isOutdated = false;
		this._statusFilter.reset();
		this._filter.value = KurseSchuelerZuordnungBereich.createFilter();
	}

}
