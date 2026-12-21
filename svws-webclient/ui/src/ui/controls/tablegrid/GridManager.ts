import type { ComponentPublicInstance, Ref, ShallowRef, WritableComputedRef } from "vue";
import { ref, shallowRef, triggerRef } from "vue";

import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { Collection } from "@core/java/util/Collection";
import { HashMap } from "@core/java/util/HashMap";
import type { JavaMap } from "@core/java/util/JavaMap";
import type { List } from "@core/java/util/List";

import type { GridInput } from "./GridInput";
import { GridInputAbiturNotenpunkte } from "./GridInputAbiturNotenpunkte";
import { GridInputAbiturPruefungsreihenfolge } from "./GridInputAbiturPruefungsreihenfolge";
import { GridInputIntegerDiv } from "./GridInputIntegerDiv";
import type { ZulaessigeKursartWerte } from "./GridInputKurszuweisung";
import { GridInputKurszuweisung } from "./GridInputKurszuweisung";
import { GridInputNote } from "./GridInputNote";
import { GridInputNumberFixed } from "./GridInputNumberFixed";
import { GridInputToggle } from "./GridInputToggle";

/** Der Typ des Elements, welches als Grid-Input-Element in den Manager übergeben werden kann */
type GridElementType = Element | ComponentPublicInstance<unknown> | null;

/**
 * Die Definition und der aktuelle Zustand einer Spalte im Grid
 */
export interface GridColumn<DATA> {
	/** Das eindeutige Kürzel der Spalte. Wird zur Anzeige genutzt und muss eindeutig sein. */
	kuerzel: string,
	/** Der längere Name der Spalte. Wird, sofern gesetzt und abweichend als Erläuterung zu dem Kurztext des Kürzels in einem Tooltip genutzt */
	name: string,
	/** Der Name des Attributes in einer Zeile, sofern die Spalte direkt mit einem Attribut verknüpft ist */
	attribute?: keyof DATA,
	/** Die Breite der Spalte. Ist diese nicht gesetzt, so wird ein Default-Wert von 4rem genutzt. */
	width?: string,
	/** Gibt an, on die Spalte auch versteckt werden darf oder nicht. Der Default-Wert ist false */
	hideable?: boolean,
}

function isArray<DATA>(list: Collection<DATA> | DATA[]): list is DATA[] {
	return Array.isArray(list);
}

/**
 * Das Konfigurationsobjekt für die initiale Konfiguration eines Grid-Managers.
 */
export interface GridManagerConfig<KEY, DATA, LIST extends Collection<DATA> | DATA[]> {

	/** Die Daten für die Zeilen, die mit dem Grid-Manager verwaltet werden */
	daten: Ref<LIST>,

	/** Die Methode, um den eindeutigen Key für eine Datenzeile zu bestimmen. */
	getRowKey: (row: DATA) => KEY,

	/** Die Spaltendefinition für das Grid, sofern diese über den Konstruktor vorgenommen werden soll */
	columns?: Array<GridColumn<DATA>>,

	/** Eine beschreibbare Referenz auf eine Map, um ggf. die Sichtbarkeit der Spalten außerhalb des Managers zu verwalten. */
	colsVisible?: WritableComputedRef<Map<string, boolean | null>>,

	/** Erlaube die Selektion von Zeilen eines Grids ohne Inputs */
	allowEmptyRowSelection?: boolean,

	/** Blockiert den Fokuswechsel innerhalb des Grids. Solange `true`, ist kein Fokuswechsel möglich. */
	locked?: Ref<boolean>,
}


/**
 * Ein Manager, um die Daten und die Inputs in einem UiTableGrid zu Verwalten.
 */
export class GridManager<KEY, DATA, LIST extends Collection<DATA> | DATA[]> {

	/** Gibt an, ob die Informationen zum State aktuell sind oder nicht. */
	private _stateUpToDate: boolean = false;

	/** Eine Map mit der Zuordnung aller Inputs dieses Grids zu ihrem eindeutigen Schlüssel. */
	private readonly mapInputs: Map<KEY, GridInput<KEY, any>> = new Map();

	/** Alle Inputs dieses Grid in Arrays, ggf. sortiert nach der Zeile. Diese Listen sind der jeweigen Spalte im äußeren Array zugeordnet. */
	private gridInputsCols = new Array<{ sorted: boolean, rows: Array<GridInput<KEY, any>> } | undefined>();
	/** Alle Inputs dieses Grid in Arrays, ggf. sortiert nach der Spalte. Diese Listen sind der jeweigen Zeile im äußeren Array zugeordnet. */
	private gridInputsRows = new Array<{ sorted: boolean, cols: Array<GridInput<KEY, any>> } | undefined>();

	/** Das aktuell fokussierte Input im Grid. */
	private readonly _focusInput = shallowRef<GridInput<KEY, any> | null>(null);

	/** Der Schlüssel des zuletzt fokussierten Inputs im Grid. (Hier ist der Schlüssel gespeichert, da das Input evtl. nicht mehr im Grid vorhanden ist) */
	private readonly _focusLastKey = shallowRef<KEY | null>(null);

	/** Der Spalte des zuletzt fokussierten Inputs im Grid. (berechnet und evtl. null, da das Input evtl. nicht mehr im Grid vorhanden ist) */
	private readonly _focusLastColumn = shallowRef<number | null>(null);

	/** Der Spalte des zuletzt fokussierten Inputs im Grid. (berechnet und evtl. null, da das Input evtl. nicht mehr im Grid vorhanden ist) */
	private readonly _focusLastRow = shallowRef<number | null>(null);

	/** Eine vue-Ref, welche verwendet wird, um auf die aktuellen Daten zuzugreifen. */
	private readonly _daten: Ref<LIST>;

	/** Die Liste der Spalten-Definitionen im Grid. */
	private readonly _cols: ShallowRef<JavaMap<string, GridColumn<DATA>>>;

	/** Die Liste der Spalten-Definitionen im Grid anhand ihres Index */
	private readonly _colsByIndex: ShallowRef<JavaMap<number, GridColumn<DATA>>>;

	/** Eine Map, um ggf. die Sichtbarkeit der Spalten zu verwalten. */
	private readonly _colsVisible: Ref<Map<string, boolean | null>>;

	/** Gibt an, ob in dem Grid eine Spalte existiert, die ausblendbar ist. */
	private readonly _hideableColumns = shallowRef<List<GridColumn<DATA>>>(new ArrayList<GridColumn<DATA>>);

	/** Die Methode, zum Bestimmen des Schlüssels zu einer Datenzeile */
	private readonly _getRowKey: (row: DATA) => KEY;

	/** Ein Handler, der jedes mal aufgerufen wird, wenn ein input ausgewählt wird */
	private _onFocusInputHandler: ((input: GridInput<any, any> | null) => void) | null = null;

	/** Gibt an, ob eine Zeile ausgewählt werden darf, wenn keinbe Inputs vorhanden sind */
	private readonly _allowEmptyRowSelection: boolean = false;

	/** Blockiert den Fokuswechsel innerhalb des Grids. Solange `true`, ist kein Fokuswechsel möglich. */
	private readonly _locked: Ref<boolean>;


	/**
	 * Erstellt einen neuen Grid-Manager.
	 *
	 * @param getRowKey   der Handler, welcher zu einer Daten-Zeile den Schlüssel der Datenzeile liefert.
	 */
	constructor(config: GridManagerConfig<KEY, DATA, LIST>) {
		this._daten = config.daten;
		this._getRowKey = config.getRowKey;
		this._cols = shallowRef(new HashMap<string, GridColumn<DATA>>());
		this._colsByIndex = shallowRef(new HashMap<number, GridColumn<DATA>>());
		if (config.columns !== undefined) {
			this.setColumns(config.columns);
		}
		if (config.colsVisible === undefined) {
			this._colsVisible = ref(new Map<string, boolean | null>());
		} else {
			this._colsVisible = config.colsVisible;
		}
		this._allowEmptyRowSelection = config.allowEmptyRowSelection === true;
		this._locked = config.locked ?? ref(false);
	}


	/**
	 * Gibt die Map mit den Spaltendefinitionen in Abhängigkeit des Kürzels zurück.
	 *
	 * @returns die Map mit den Spaltendefinitionen
	 */
	public get cols(): JavaMap<string, GridColumn<DATA>> {
		return this._cols.value;
	}


	/**
	 * Setzt die Informationen zu allen Spalten im Grid.
	 *
	 * @param columns   die Spaltendefinition für das Grid
	 */
	public setColumns(columns: Array<GridColumn<DATA>> | null) {
		this._cols.value.clear();
		this._colsByIndex.value.clear();
		const hideableColumns = new ArrayList<GridColumn<DATA>>;
		if (columns !== null) {
			let index = 0;
			for (const col of columns) {
				col.hideable ??= false;
				if (col.hideable) {
					hideableColumns.add(col);
				}
				col.width ??= '4rem';
				this._cols.value.put(col.kuerzel, col);
				this._colsByIndex.value.put(index, col);
				index++;
			}
		}
		triggerRef(this._cols);
		triggerRef(this._colsByIndex);
		this._hideableColumns.value = hideableColumns;
	}


	/**
	 * Gibt die Sichtbarkeit der Spalte zurück. Ist diese bisher nicht festgelegt, so ist
	 * die Spalte als Default sichtbar.
	 *
	 * @param kuerzel   das Kürzel der Spalte
	 *
	 * @returns true, falls die Spalte sichtbar ist und ansonsten false
	 */
	public isColVisible(kuerzel: string) {
		return this._colsVisible.value.get(kuerzel) ?? true;
	}


	/**
	 * Gibt die Sichtbarkeit der nach Index zurück. Ist diese bisher nicht festgelegt, so ist
	 * die Spalte als Default sichtbar.
	 *
	 * @param index   die Spalte nach Index
	 *
	 * @returns true, falls die Spalte sichtbar ist und ansonsten false
	 */
	public isColVisibleByIndex(index: number) {
		const col = this._colsByIndex.value.get(index);
		return col === null ? false : this.isColVisible(col.kuerzel);
	}


	/**
	 * Gibt zurück, ob in dem Grid eine Spalte existiert, welche ausblendbar ist.
	 *
	 * @return true, wenn eine Spalte ausblendbar ist, und ansonsten false
	 */
	public get hasHideableColumn(): boolean {
		return !this._hideableColumns.value.isEmpty();
	}


	/**
	 * Gibt zurück, ob eine Spalte existiert, die derzeit ausgeblendet ist.
	 *
	 * @return true, wenn aktuell eine Spalte ausgeblendet ist, und ansonsten false
	 */
	public get hasHiddenColumn(): boolean {
		for (const visible of this._colsVisible.value.values()) {
			if (visible === false) {
				return true;
			}
		}
		return false;
	}


	/**
	 * Gibt die Liste der ausblendbaren Spalten zurück.
	 *
	 * @returns die Liste der ausblendbaren Spalten
	 */
	public get hideableColumns(): List<GridColumn<DATA>> {
		return this._hideableColumns.value;
	}


	/**
	 * Setzt die Sichtbarkeit der Spalte mit dem übergebenen Kürzel auf den übergebenen Wert. Existiert
	 * keine Spalte mit dem Kürzel oder ist die Spalte nicht auf hideable gesetzt, so wird eine
	 * DeveloperNotificationException generiert.
	 *
	 * @param kuerzel   das Kürzel der Spalte
	 * @param value     true, wenn die Spalte sichtbar sein soll, und ansonsten false
	 */
	public setColVisibility(kuerzel: string, value: boolean) {
		const col = this._cols.value.get(kuerzel);
		if (col?.hideable !== true) {
			throw new DeveloperNotificationException("Die Spalte mit dem Kürzel '" + kuerzel + "' ist in der Spalten-Definition nicht auf hideable gesetzt.");
		}
		if (value === this.isColVisible(kuerzel)) {
			return;
		}
		const cols = this._colsVisible.value;
		cols.set(kuerzel, value);
		this._colsVisible.value = cols;
	}


	/**
	 * Gibt die Spaltenbreiten für das CSS-Grid, welches mit diesem Manager verwaltet wird, anhand der
	 * definierten Spalten zurück.
	 *
	 * @returns die Spaltenbreiten für das CSS-Grid
	 */
	public getGridTemplateColumns(): string {
		const cols = this._cols.value.values();
		let isFirst = true;
		let result = "";
		for (const col of cols) {
			if (!this.isColVisible(col.kuerzel)) {
				continue;
			}
			if (isFirst) {
				isFirst = false;
			} else {
				result += " ";
			}
			result += col.width;
		}
		return result;
	}


	/**
	 * Gibt für die ersten sichtbaren Spalten, die beim horizontalen Scrollen fest stehen bleiben sollen, die Abstände
	 * vom linken Rand der Tabelle zurück. Diese ergeben sich aus den Breiten der vorigen Spalten, welche daher fest
	 * sein müssen, z. B. 2rem oder 100px.
	 *
	 * @param count   die Anzahl der festen Spalten
	 *
	 * @returns die Abstände als CSS-Werte
	 */
	public getFixedColumnOffsets(count: number): string[] {
		const result: string[] = [];
		const widths: string[] = [];
		for (const col of this._cols.value.values()) {
			if (result.length >= count) {
				break;
			}
			if (!this.isColVisible(col.kuerzel)) {
				continue;
			}
			const width = col.width ?? "4rem";
			if (!/^\d+(\.\d+)?(px|rem|em)$/.test(width)) {
				throw new DeveloperNotificationException("Die feste Spalte mit dem Kürzel '" + col.kuerzel + "' benötigt eine feste Breite, nicht '" + width + "'.");
			}
			result.push((widths.length === 0) ? "0px" : (widths.length === 1) ? widths[0] : "calc(" + widths.join(" + ") + ")");
			widths.push(width);
		}
		return result;
	}


	/**
	 * Gibt die Daten zurück, die von diesem Manager verwaltet werden.
	 *
	 * @returns die Daten
	 */
	public get daten(): LIST {
		return this._daten.value;
	}


	/**
	 * Gibt den eindeutigen Key für die Daten einer Zeile zurück. Dieser Key wird für
	 * das v-for für die einzelnen Datenzeilen verwendet.
	 *
	 * @param row   die Datenzeile
	 *
	 * @returns der Key für die Datenzeile
	 */
	public getRowKey(row: DATA): KEY {
		return this._getRowKey(row);
	}


	/**
	 * Gibt das Input für den übergebenen Key zurück.
	 *
	 * @param key   der Key
	 *
	 * @returns das INput für den Key oder null, falls der Key ungültig ist
	 */
	public getInputByKey(key: KEY): GridInput<KEY, any> | null {
		return this.mapInputs.get(key) ?? null;
	}

	/**
	 * Gibt zu den angegebenen Zeilen- und Spaltennumer das Gridinput zurück, sofern es vorhanden ist.
	 *
	 * @param row   die Zeilennummer oder null
	 * @param col   die Spaltennummer oder null
	 *
	 * @returns das Gridinput oder null
	 */
	public getInputByPosition(row: number | null, col: number | null): GridInput<KEY, any> | null {
		if ((row === null) || (col === null)) {
			return null;
		}
		if (!(row in this.gridInputsRows)) {
			return null;
		}
		const gridInputsRow = this.gridInputsRows[row];
		if (gridInputsRow === undefined) {
			return null;
		}
		for (const input of gridInputsRow.cols) {
			if (input.col === col) {
				return input;
			}
		}
		return null;
	}

	/**
	 * Fügt das Input mit seiner Position ein.
	 *
	 * @param input   das input, dessen Position hinzugefügt werden soll.
	 */
	private addInputPosition(input: GridInput<KEY, any>) {
		// Aktualisiere die Datenstruktur für die Spalten
		if (!(input.col in this.gridInputsCols)) {
			this.gridInputsCols[input.col] = { sorted: true, rows: new Array<GridInput<KEY, any>>() };
		}
		this.gridInputsCols[input.col]!.rows.push(input);
		this.gridInputsCols[input.col]!.sorted = false;
		// Aktualisiere die Datenstruktur für die Zeilen
		if (!(input.row in this.gridInputsRows)) {
			this.gridInputsRows[input.row] = { sorted: true, cols: new Array<GridInput<KEY, any>>() };
		}
		this.gridInputsRows[input.row]!.cols.push(input);
		this.gridInputsRows[input.row]!.sorted = false;
		// Der interne State des Grid-Manager wurde verändert und muss dann bei Bedarf aktualisiert werden...
		this._stateUpToDate = false;
	}

	/**
	 * Entfernt das Input aus seiner Position.
	 *
	 * @param input   das input, dessen Position entfernt werden soll.
	 */
	private removeInputPosition(input: GridInput<KEY, any>) {
		let changed = false;
		// korrigiere die Datenstruktur für die Spalten und
		if (input.col in this.gridInputsCols) {
			const index = this.gridInputsCols[input.col]!.rows.indexOf(input);
			if (index >= 0) {
				this.gridInputsCols[input.col]!.rows.splice(index, 1);
				this.gridInputsCols[input.col]!.sorted = false;
				changed = true;
			}
		}
		// korrigiere die Datenstruktur für die Zeilen
		if (input.row in this.gridInputsRows) {
			const index = this.gridInputsRows[input.row]!.cols.indexOf(input);
			if (index >= 0) {
				this.gridInputsRows[input.row]!.cols.splice(index, 1);
				this.gridInputsRows[input.row]!.sorted = false;
				changed = true;
			}
		}
		if (changed) {
			this._stateUpToDate = false;
		}
	}

	/**
	 * Registriert ein neuen Input im Grid.
	 *
	 * @param input   der Input-Manager
	 *
	 * @returns der Input-Manager
	 */
	private register<T extends GridInput<KEY, any>>(input: T): T {
		this._stateUpToDate = false;
		// Entferne ggf. ein Input, der zuvor dem Schlüssel zugewiesen war
		if (this.mapInputs.get(input.key) !== undefined) {
			this.unregister(input.key);
		}
		// Setze die Position des Inputs
		this.addInputPosition(input);
		// Aktualisiere die Map mit den Inputs
		this.mapInputs.set(input.key, input);
		return input;
	}

	/**
	 * Aktualisiert die Registierung ggf. durch Anpassung der Position des Inputs im Grid.
	 *
	 * @param key   der Schlüssel zur eindeutigen Identifikation des Inputs
	 * @param col   die neue Spalte
	 * @param row   die neue Zeile
	 */
	private updateRegistration(key: KEY, col: number, row: number): void {
		// Bestimme zunächst das Input, welches ggf. angepasst werden muss
		const input = this.mapInputs.get(key);
		if (input === undefined) {
			return;
		}
		// Prüfe, ob die Position angepasst werden muss
		if ((col === input.col) && (row === input.row)) {
			return;
		}
		// Entferne das Input aus der alten Position
		this.removeInputPosition(input);
		// Setze die neue Position
		input.setCol(col);
		input.setRow(row);
		// Ggf. auch wenn dieses das zuletzt fokussierte Input ist...
		if (this._focusLastKey.value === input.key) {
			this._focusLastColumn.value = col;
			this._focusLastRow.value = row;
		}
		// Füge das Input in der neuen Position hinzu
		this.addInputPosition(input);
	}

	/**
	 * Entfernt die Registrierung des Inputs mit dem angegebenen Schlüssel im Grid.
	 *
	 * @param key   der Key des Input-Managers
	 */
	private unregister(key: KEY): void {
		// Prüfe, ob ein Input-Manager mit dem Key überhaupt registiert ist...
		const input = this.mapInputs.get(key);
		if (input === undefined) {
			return;
		}
		this._stateUpToDate = false;
		// Wenn ja, dann entferne ihn aus der Map mit den Inputs,
		this.mapInputs.delete(key);
		// Und entferne ggf. die Information zum zuletzt fokussierten Elemen
		if (this._focusLastKey.value === key) {
			this._focusLastKey.value = null;
			this._focusLastColumn.value = null;
			this._focusLastRow.value = null;
		}
		// Entferne das Input aus seiner Position
		this.removeInputPosition(input);
	}


	/**
	 * Aktualisiert den internen State, nachdem eine Registrierung von Inputs stattgefunden hat oder
	 * diese angepasst wurden.
	 */
	private updateState() {
		// Prüfe, ob der State nicht bereits aktuell ist
		if (this._stateUpToDate) {
			return;
		}
		// Führt eine Aktualisierung der Sortierung in this.gridInputsRows und this.gridInputsCols aus.
		for (const row of this.gridInputsRows) {
			if (row === undefined) {
				continue;
			}
			if (!row.sorted) {
				row.cols.sort((a, b) => a.col - b.col);
				row.sorted = true;
			}
		}
		for (const col of this.gridInputsCols) {
			if (col === undefined) {
				continue;
			}
			if (!col.sorted) {
				col.rows.sort((a, b) => a.row - b.row);
				col.sorted = true;
			}
		}
		// Aktualisiert die Informationen zur letzen Fokussierung (Spalte und Zeile)
		const input = this.mapInputs.get(this._focusLastKey.value);
		if (input === undefined) {
			this._focusLastKey.value = null;
		}
		this._focusLastRow.value = (input === undefined) ? null : input.row;
		this._focusLastColumn.value = (input === undefined) ? null : input.col;
		// Und der State ist dann wieder aktuell
		this._stateUpToDate = true;
	}

	/**
	 * Fokussiert das in den Zeilen vorherige Input-Element ausgehend von dem übergebenen Input,
	 * sofern eines vorhanden ist. Ist keines vorhanden, so passiert nichts.
	 *
	 * @param input   das Input, von dem ausgegangen wird
	 */
	public focusPrevRowElement(input: GridInput<KEY, any>): void {
		this.updateState();
		const index = this.gridInputsCols[input.col]!.rows.indexOf(input);
		if (index < 1) {
			return;
		}
		this.gridInputsCols[input.col]!.rows[index - 1].element.focus();
	}

	/**
	 * Fokussiert das in den Zeilen nächste Input-Element ausgehend von dem übergebenen Input,
	 * sofern eines vorhanden ist. Ist keines vorhanden, so passiert nichts.
	 *
	 * @param input   das Input, von dem ausgegangen wird
	 */
	public focusNextRowElement(input: GridInput<KEY, any>): void {
		this.updateState();
		const index = this.gridInputsCols[input.col]!.rows.indexOf(input);
		if ((index < 0) || (index >= this.gridInputsCols[input.col]!.rows.length - 1)) {
			return;
		}
		this.gridInputsCols[input.col]!.rows[index + 1].element.focus();
	}

	/**
	 * Hilfsmethode zum Bestimmen des tbody-HTMLElemnt ausgehend von dem übergebenen Input.
	 *
	 * @param input   das Grid-Input
	 *
	 * @returns das tbody-HTMLElement
	 */
	private getTBody(input: GridInput<KEY, any>): HTMLElement {
		let cur: HTMLElement | null = input.element;
		while (cur.parentElement !== null) {
			cur = cur.parentElement;
			const computedStyle = globalThis.getComputedStyle(cur);
			if ((cur.tagName === 'TBODY') && ((computedStyle.overflowY === 'auto') || (computedStyle.overflowY === 'scroll'))) {
				return cur;
			}
		}
		throw new DeveloperNotificationException("Konnte den Body der Tabelle nicht bestimmen.");
	}

	/**
	 * Hilfsmethode zum Bestimmen, ob das Input im Overflow-Bereich oben in Bezug auf das
	 * tbody-HTMLElement liegt oder nicht.
	 *
	 * @param input   das Grid-Input
	 * @param tbody   das tbody-HTMLElement
	 *
	 * @returns true, wenn das Input in dem Overflow-Bereich liegt, und ansonsten false
	 */
	private isOverflowTop(input: GridInput<KEY, any>, tbody: HTMLElement): boolean {
		const scrollBound = tbody.getBoundingClientRect();
		const elemBound = input.element.getBoundingClientRect();
		return (elemBound.top < scrollBound.top);
	}

	/**
	 * Hilfsmethode zum Bestimmen, der vorigen Inputs, welches im Overflow-Bereich oben in
	 * Bezug auf das tbody-HTMLElement liegt.
	 *
	 * @param input   das Grid-Input
	 * @param tbody   das tbody-HTMLElement
	 *
	 * @returns das Input im Overflow-Bereich oder das erste Element. Der Spezialfall null kommt nicht vor.
	 */
	private getPrevOverflowTopInput(input: GridInput<KEY, any>, tbody: HTMLElement): GridInput<KEY, any> | null {
		let index = this.gridInputsCols[input.col]!.rows.indexOf(input);
		if (index > this.gridInputsCols[input.col]!.rows.length - 1) {
			return this.gridInputsCols[input.col]!.rows[this.gridInputsCols[input.col]!.rows.length - 1] ?? null;
		}
		let cur = input;
		while (!this.isOverflowTop(cur, tbody)) {
			if (index <= 0) {
				return this.gridInputsCols[input.col]!.rows[0] ?? null;
			}
			index--;
			cur = this.gridInputsCols[input.col]!.rows[index];
		}
		return cur;
	}

	/**
	 * Fokussiert das Element eine Seite in der Darstellung oberhalb von dem übergebenen Input.
	 *
	 * @param input   das Grid-Input
	 */
	public focusPrevRowElementPageUp(input: GridInput<KEY, any>): void {
		const tbody = this.getTBody(input);
		this.updateState();
		this.getPrevOverflowTopInput(input, tbody)?.element.focus();
	}

	/**
	 * Hilfsmethode zum Bestimmen, ob das Input im Overflow-Bereich unten in Bezug auf das
	 * tbody-HTMLElement liegt oder nicht.
	 *
	 * @param input   das Grid-Input
	 * @param tbody   das tbody-HTMLElement
	 *
	 * @returns true, wenn das Input in dem Overflow-Bereich liegt, und ansonsten false
	 */
	private isOverflowBottom(input: GridInput<KEY, any>, tbody: HTMLElement): boolean {
		const scrollBound = tbody.getBoundingClientRect();
		const elemBound = input.element.getBoundingClientRect();
		return (elemBound.bottom > scrollBound.bottom);
	}

	/**
	 * Hilfsmethode zum Bestimmen, der nächsten Inputs, welches im Overflow-Bereich unten in
	 * Bezug auf das tbody-HTMLElement liegt.
	 *
	 * @param input   das Grid-Input
	 * @param tbody   das tbody-HTMLElement
	 *
	 * @returns das Input im Overflow-Bereich oder das letzte Element. Der Spezialfall null kommt nicht vor.
	 */
	private getNextOverflowBottomInput(input: GridInput<KEY, any>, tbody: HTMLElement): GridInput<KEY, any> | null {
		let index = this.gridInputsCols[input.col]!.rows.indexOf(input);
		if (index < 0) {
			return this.gridInputsCols[input.col]!.rows[0];
		}
		let cur = input;
		while (!this.isOverflowBottom(cur, tbody)) {
			if (index >= this.gridInputsCols[input.col]!.rows.length - 1) {
				return this.gridInputsCols[input.col]!.rows[this.gridInputsCols[input.col]!.rows.length - 1];
			}
			index++;
			cur = this.gridInputsCols[input.col]!.rows[index];
		}
		return cur;
	}

	/**
	 * Fokussiert das Element eine Seite in der Darstellung unterhalb von dem übergebenen Input.
	 *
	 * @param input   das Grid-Input
	 */
	public focusNextRowElementPageDown(input: GridInput<KEY, any>): void {
		const tbody = this.getTBody(input);
		this.updateState();
		this.getNextOverflowBottomInput(input, tbody)?.element.focus();
	}


	/**
	 * Fokussiert das oberste Element in der Spalte über dem übergebenen Input.
	 *
	 * @param input   das Grid-Input
	 */
	public focusTopElement(input: GridInput<KEY, any>): void {
		this.updateState();
		this.gridInputsCols[input.col]!.rows[0].element.focus();
	}


	/**
	 * Fokussiert das unterste Element in der Spalte unter dem übergebenen Input.
	 *
	 * @param input   das Grid-Input
	 */
	public focusBottomElement(input: GridInput<KEY, any>): void {
		this.updateState();
		this.gridInputsCols[input.col]!.rows[this.gridInputsCols[input.col]!.rows.length - 1].element.focus();
	}

	/**
	 * Fokussiert das in den Spalten vorige Input-Element ausgehend von dem übergebenen Input,
	 * sofern eines vorhanden ist. Ist keines vorhanden, so passiert nichts.
	 *
	 * @param input   das Input, von dem ausgegangen wird
	 */
	public focusPrevColElement(input: GridInput<KEY, any>): void {
		this.updateState();
		const index = this.gridInputsRows[input.row]!.cols.indexOf(input);
		if (index < 1) {
			return;
		}
		this.gridInputsRows[input.row]!.cols[index - 1].element.focus();
	}

	/**
	 * Fokussiert das in den Spalten nächste Input-Element ausgehend von dem übergebenen Input,
	 * sofern eines vorhanden ist. Ist keines vorhanden, so passiert nichts.
	 *
	 * @param input   das Input, von dem ausgegangen wird
	 */
	public focusNextColElement(input: GridInput<KEY, any>): void {
		this.updateState();
		const index = this.gridInputsRows[input.row]!.cols.indexOf(input);
		if ((index < 0) || (index >= this.gridInputsRows[input.row]!.cols.length - 1)) {
			return;
		}
		this.gridInputsRows[input.row]!.cols[index + 1].element.focus();
	}

	/**
	 * Aktualisiert die Daten des Inputs mit dem übergeben Key.
	 *
	 * @param key    der key des Grid-Inputs
	 * @param data   die Daten, mit denen das Grid-Input aktualisiert wird
	 */
	public update(key: KEY, data: unknown): void {
		const manager = this.mapInputs.get(key);
		if (manager === undefined) {
			return;
		}
		manager.update(data);
	}


	/**
	 * Fügt oder entfernt ein HTML-Element für den übergebenen Schlüssel hinzu. Zum Erstellen konkreter Inputs wird der Parameter
	 * getInput aufgerufen.
	 *
	 * @param key        der Schlüssel, welcher den Input-Manager identifiziert
	 * @param col        die Nummer der Spalte im Grid
	 * @param row        die Nummer der Zeile im Grid
	 * @param elem       das HTML-Element, welches zum Manager hinzugefügt werden soll, oder null, falls es entfernt werden soll
	 * @param getInput   Die Methode zum Erstellen des Inputs
	 *
	 * @returns das Input oder null
	 */
	private applyInput<T extends GridInput<KEY, any>>(key: KEY, col: number, row: number, elem: GridElementType, getInput: (e: HTMLElement) => T): T | null {
		// Wenn elem null ist, dann entferne das Element
		if (elem === null) {
			this.unregister(key);
			return null;
		}
		// Registriere das HTMLElement, sofern nicht bereits ein Grid-Input mit dem gleichen Schlüssel registriert ist
		if (!(elem instanceof HTMLElement)) {
			throw new DeveloperNotificationException("Der Grid-Input für einen Toggle erfordert ein HTMLElement");
		}
		if (this.mapInputs.has(key)) {
			this.updateRegistration(key, col, row);
			return null;
		}
		return this.register(getInput(elem));
	}


	/**
	 * Fügt oder entfernt ein HTML-Element für den übergebenen Schlüssel hinzu
	 *
	 * @param key      der Schlüssel, welcher den Input-Manager identifiziert
	 * @param col      die Nummer der Spalte im Grid
	 * @param row      die Nummer der Zeile im Grid
	 * @param elem     das HTML-Element, welches zum Manager hinzugefügt werden soll, oder null, falls es entfernt werden soll
	 * @param setter   ein Setter für das Speichern der Daten des Input-Managers
	 *
	 * @returns das Input oder null
	 */
	public applyInputToggle(key: KEY, col: number, row: number, elem: GridElementType, setter: (value: boolean) => void): GridInputToggle<KEY> | null {
		return this.applyInput(key, col, row, elem, e => new GridInputToggle(this, key, col, row, e, setter));
	}


	/**
	 * Fügt oder entfernt ein HTML-Element für den übergebenen Schlüssel hinzu
	 *
	 * @param key         der Schlüssel, welcher den Input-Manager identifiziert
	 * @param col         die Nummer der Spalte im Grid
	 * @param row         die Nummer der Zeile im Grid
	 * @param elem        das HTML-Element, welches zum Manager hinzugefügt werden soll, oder null, falls es entfernt werden soll
	 * @param max         die maximale Zahl, die erlaubt ist
	 * @param setter      ein Setter für das Speichern der Daten des Input-Managers
	 *
	 * @returns das Input oder null
	 */
	public applyInputIntegerDiv(key: KEY, col: number, row: number, elem: GridElementType, max: number | null,
		setter: (value: number | null) => void): GridInputIntegerDiv<KEY> | null {
		return this.applyInput(key, col, row, elem, e => new GridInputIntegerDiv(this, key, col, row, e, max, setter));
	}


	/**
	 * Fügt oder entfernt ein HTML-Element für den übergebenen Schlüssel hinzu
	 *
	 * @param key         der Schlüssel, welcher den Input-Manager identifiziert
	 * @param col         die Nummer der Spalte im Grid
	 * @param row         die Nummer der Zeile im Grid
	 * @param elem        das HTML-Element, welches zum Manager hinzugefügt werden soll, oder null, falls es entfernt werden soll
	 * @param max         die maximale Zahl, die erlaubt ist
	 * @param dp          die Anzahl der zulässigen Nachkommastellen (decimal places)
	 * @param setter      ein Setter für das Speichern der Daten des Input-Managers
	 *
	 * @returns das Input oder null
	 */
	public applyInputNumberFixed(key: KEY, col: number, row: number, elem: GridElementType, max: number | null,
		dp: number, setter: (value: number | null) => void): GridInputNumberFixed<KEY> | null {
		return this.applyInput(key, col, row, elem, e => new GridInputNumberFixed(this, key, col, row, e, max, dp, setter));
	}


	/**
	 * Fügt oder entfernt ein HTML-Element für den übergebenen Schlüssel hinzu
	 *
	 * @param key         der Schlüssel, welcher den Input-Manager identifiziert
	 * @param col         die Nummer der Spalte im Grid
	 * @param row         die Nummer der Zeile im Grid
	 * @param elem        das HTML-Element, welches zum Manager hinzugefügt werden soll, oder null, falls es entfernt werden soll
	 * @param setter      ein Setter für das Speichern der Daten des Input-Managers
	 * @param schuljahr   das Schuljahr, in dem das Abitur stattfindet
	 *
	 * @returns das Input oder null
	 */
	public applyInputNote(key: KEY, col: number, row: number, elem: GridElementType,
		setter: (value: string | null) => void, schuljahr: number): GridInputNote<KEY> | null {
		return this.applyInput(key, col, row, elem, e => new GridInputNote(this, key, col, row, e, setter, schuljahr));
	}


	/**
	 * Fügt oder entfernt ein HTML-Element für den übergebenen Schlüssel hinzu
	 *
	 * @param key         der Schlüssel, welcher den Input-Manager identifiziert
	 * @param col         die Nummer der Spalte im Grid
	 * @param row         die Nummer der Zeile im Grid
	 * @param elem        das HTML-Element, welches zum Manager hinzugefügt werden soll, oder null, falls es entfernt werden soll
	 * @param setter      ein Setter für das Speichern der Daten des Input-Managers
	 * @param schuljahr   das Schuljahr, in dem das Abitur stattfindet
	 *
	 * @returns das Input oder null
	 */
	public applyInputAbiturNotenpunkte(key: KEY, col: number, row: number, elem: GridElementType,
		setter: (value: string | null) => void, schuljahr: number): GridInputAbiturNotenpunkte<KEY> | null {
		return this.applyInput(key, col, row, elem, e => new GridInputAbiturNotenpunkte(this, key, col, row, e, setter, schuljahr));
	}

	/**
	 * Fügt oder entfernt ein HTML-Element für den übergebenen Schlüssel hinzu
	 *
	 * @param key      der Schlüssel, welcher den Input-Manager identifiziert
	 * @param col      die Nummer der Spalte im Grid
	 * @param row      die Nummer der Zeile im Grid
	 * @param elem     das HTML-Element, welches zum Manager hinzugefügt werden soll, oder null, falls es entfernt werden soll
	 * @param setter   ein Setter für das Speichern der Daten des Input-Managers
	 *
	 * @returns das Input oder null
	 */
	public applyInputAbiturPruefungsreihenfolge(key: KEY, col: number, row: number, elem: GridElementType,
		setter: (value: number | null) => void): GridInputAbiturPruefungsreihenfolge<KEY> | null {
		return this.applyInput(key, col, row, elem, e => new GridInputAbiturPruefungsreihenfolge(this, key, col, row, e, setter));
	}

	/**
	 * Fügt oder entfernt ein HTML-Element für den übergebenen Schlüssel hinzu
	 *
	 * @param key      der Schlüssel, welcher den Input-Manager identifiziert
	 * @param col      die Nummer der Spalte im Grid
	 * @param row      die Nummer der Zeile im Grid
	 * @param elem     das HTML-Element, welches zum Manager hinzugefügt werden soll, oder null, falls es entfernt werden soll
	 * @param setter   ein Setter für das Speichern der Daten des Input-Managers
	 *
	 * @returns das Input oder null
	 */
	public applyInputZuweisungKursart(key: KEY, col: number, row: number, elem: GridElementType,
		setter: (value: ZulaessigeKursartWerte) => void): GridInputKurszuweisung<KEY> | null {
		return this.applyInput(key, col, row, elem, e => new GridInputKurszuweisung(this, key, col, row, e, setter));
	}


	/**
	 * Setzt einen Handler, der jedes mal aufegrufen wird, wenn ein Input den Fokus bekommt oder verliert.
	 */
	public set onFocusInput(handler: ((input: GridInput<any, any> | null) => void) | null) {
		this._onFocusInputHandler = handler;
	}


	/**
	 * Setzt die Information zum aktuell fokussierten Input-Element des Grids,
	 * führt aber keine Fokussierung durch.
	 *
	 * @param input   das aktuell fokussierte Input-Element oder null
	 */
	public set focusInput(input: GridInput<KEY, any> | null) {
		// wenn das Grid blockiert ist, keine Fokussierung durchführen
		if (this._locked.value) {
			return;
		}
		if (input !== null) {
			this._focusLastKey.value = input.key;
			this._stateUpToDate = false;
		}
		this._focusInput.value = input;
		if (this._onFocusInputHandler !== null) {
			this._onFocusInputHandler(input);
		}
	}


	/**
	 * Gibt das aktuell fokussierte Input-Element des Grids zurück, sofern eines
	 * fokussiert ist.
	 *
	 * @returns das aktuell fokussierte Input-Element oder null
	 */
	public get focus(): GridInput<KEY, any> | null {
		return this._focusInput.value;
	}

	/**
	 * Gibt die Spaltennummer des aktuell fokussierten Input-Elements des Grids zurück, sofern eines
	 * fokussiert ist.
	 *
	 * @returns die Spaltennummer oder null
	 */
	public get focusColumn(): number | null {
		return (this._focusInput.value === null) ? null : this._focusInput.value.col;
	}

	/**
	 * Gibt die Zeilennummer des aktuell fokussierten Input-Elements des Grids zurück, sofern eines
	 * fokussiert ist.
	 *
	 * @returns die Zeilennummer oder null
	 */
	public get focusRow(): number | null {
		if (this._focusInput.value !== null) {
			return this._focusInput.value.row;
		}
		return (this._allowEmptyRowSelection) ? this._focusLastRow.value : null;
	}

	/**
	 * Gibt die Spaltennummer des zuletzt fokussierten Input-Elements des Grids zurück.
	 *
	 * @returns die Spaltennummer oder null
	 */
	public get focusColumnLast(): number | null {
		this.updateState();
		return this._focusLastColumn.value;
	}

	/**
	 * Gibt die Zeilennummer des zuletzt fokussierten Input-Elements des Grids zurück.
	 *
	 * @returns die Zeilennummer oder null
	 */
	public get focusRowLast(): number | null {
		this.updateState();
		const lastKey = this._focusLastKey.value;
		if (lastKey === null) {
			return null;
		}
		const input = this.mapInputs.get(lastKey);
		if (input === undefined) {
			return null;
		}
		return this._focusLastRow.value;
	}

	/**
	 * Setzt die fokussierte Zeile auf den übergebenen Wert, sofern für die angegebene Zeile in der Spalte, die zuletzt fokussiert war,
	 * ein Input existiert.
	 *
	 * @param row   die Zeilennummer oder null
	 */
	public set focusRowLast(row: number | null) {
		const daten = this._daten.value;
		const datenLength = isArray(daten) ? daten.length : daten.size();

		if ((row === null) || (row < 0) || (row >= datenLength)) {
			return;
		}
		const input = this.getInputByPosition(row, this.focusColumnLast);
		if (input === null) {
			return;
		}
		this._focusLastKey.value = input.key;
		this._focusLastRow.value = row;
	}

	/**
	 * Gib das erste gültige Input zurück
	 *
	 * @returns entweder das Input oder null
	 */
	private getFirstInput(): GridInput<KEY, any> | null {
		if (!(0 in this.gridInputsRows)) {
			return null;
		}
		const tempRow = this.gridInputsRows[0];
		if ((tempRow === undefined) || !(0 in tempRow.cols)) {
			return null;
		}
		for (let c = 0; c < tempRow.cols.length; c++) {
			if (!(c in tempRow.cols)) {
				continue;
			}
			if (this.isColVisibleByIndex(c)) {
				return tempRow.cols[c];
			}
		}
		return null;
	}

	/**
	 * Gibt zurück, ob das über Spalte und Zeile übergebene Input das zuetzt fokussierte war.
	 *
	 * @param col   der Spalten-Index
	 * @param row   der Zeilenindex
	 * @returns true, wenn das zuletzt fokussierte Input übergeben wurde
	 */
	public isFocusLast(col: number, row: number): boolean {
		const lastRow = this.focusRowLast;
		const lastCol = this.focusColumnLast;
		const column = this._colsByIndex.value.get(col);
		if ((column === null) || !this.isColVisible(column.kuerzel)) {
			return false;
		}
		if ((lastCol === null) || (lastRow === null)) {
			const firstInput = this.getFirstInput();
			if (firstInput === null) {
				return false;
			}
			return (firstInput.col === col) && (firstInput.row === row);
		}
		return (lastCol === col) && (lastRow === row);
	}

	/**
	 * Fokussiert das Grid, d.h. ein Input im Grid. Ist restore auf false gesetzt,
	 * so wird einfach das erste Input im Grid fokussiert. Ist restore auf true
	 * gesetzt, so wird vorher versucht die Position der letzten Fokussierung
	 * wiederherzustellen.
	 *
	 * @param restore   gibt an, ob die letzte Fokussierung wiederhergestellt werden soll.
	 */
	public doFocus(restore: boolean): void {
		// Stelle ggf. die Fokussierung wieder her
		if (restore && (this._focusLastKey.value !== null)) {
			const input = this.mapInputs.get(this._focusLastKey.value);
			if (input !== undefined) {
				input.element.focus();
				return;
			}
		}
		// Bestimme das erste Input in der obersten Zeile mit Inputs und fokussiere dieses
		let row = Number.POSITIVE_INFINITY;
		let col = Number.POSITIVE_INFINITY;
		let found: GridInput<KEY, any> | null = null;
		for (const input of this.mapInputs.values()) {
			if ((input.row < row) || ((input.row === row) && (input.col < col))) {
				row = input.row;
				col = input.col;
				found = input;
			}
		}
		found?.element.focus();
	}

	/**
	 * Fokussiert das Grid-Input mit Hilfe des übergebenen Keys, sofern dieser vorhanden ist.
	 *
	 * @param key   der Key des Grid-Inputs
	 */
	public doFocusByKey(key: KEY): void {
		const input = this.mapInputs.get(key);
		if (input === undefined) {
			return;
		}
		this._focusLastKey.value = input.key;
		this._focusLastColumn.value = input.col;
		this._focusLastRow.value = input.row;
		this._focusInput.value = input;
		input.element.focus();
	}

	/**
	 * Fokussiert ein Input in der Zeile, sofern zuvor kein Input fokussiert ist.
	 * War zuvor schonmal ein Input im Grid fokussiert, so wird versucht die Spalte dieses Inputs zu verwenden.
	 * Ist dies nicht der Fall, so wird das erste Input in der Zeile markiert, sofern ein Input in der Zeile
	 * vorhanden ist.
	 * Ist auch dies nicht der Fall, so passiert nichts.
	 *
	 * @param row   die Zeile
	 */
	public doFocusRowIfNotFocussed(row: number): void {
		// Prüfe, ob auf eine Zelle mit Input geklickt wurde, dann wurde diese zuvor automatisch fokussiert
		if (this.focus !== null) {
			return;
		}
		// Prüfe, on in der Zeile überhaupt Inputs vorhanden sind, wenn nicht, dann kann auch nichts fokussiert werden
		if (!(row in this.gridInputsRows)) {
			if (this._allowEmptyRowSelection) {
				this._focusLastRow.value = row;
				this._focusLastColumn.value = null;
			}
			return;
		}
		// Bestimme die Inputs in der Zeile
		this.updateState();
		const inputs = this.gridInputsRows[row]!.cols;
		if (inputs.length === 0) {
			return;
		}
		// Wenn zuvor keine Spalte fokussiert war, dann fokussiere einfach das erste Input in der Zeile
		if (this.focusColumnLast === null) {
			inputs[0].element.focus();
			return;
		}
		// Ansonsten suche das Input mit der Spaltennummer des zuletzt fokussierten Inputs...
		let input = inputs[0];
		for (let i = 1; (i < inputs.length) && (input.col !== this.focusColumnLast); i++) {
			if (input.col > this.focusColumnLast) {
				break;
			}
			input = inputs[i];
		}
		input.element.focus();
	}

	/**
	 * Setzt, on bei dem Grid-Input mit dem übergeben Key eine Navigation in Anschluss auf das Drücken
	 * der ENTER-Taste erfolgen soll und wenn ja, in welche Richtung.
	 *
	 * @param key               der Key des Grid-Input
	 * @param navigateOnEnter   null, wenn keine Navigation stattfinden soll und 'DOWN' für unten und 'RIGHT' für rechts
	 */
	public setNavigationOnEnter(key: KEY, navigateOnEnter: null | 'DOWN' | 'RIGHT'): void {
		const input = this.mapInputs.get(key);
		if (input === undefined) {
			return;
		}
		input.navigateOnEnter = navigateOnEnter;
	}

}

