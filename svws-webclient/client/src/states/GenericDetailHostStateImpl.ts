import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { StateManager } from "@ui/ui/StateManager";

import type { GenericAuswahlHost, GenericAuswahlSelectCallback } from "./GenericAuswahlState";
import type { GenericDetailState } from "./GenericDetailState";

/** Der reaktive State des Rahmens */
export interface GenericDetailHostReactiveState {
	/** Die ID des Eintrags der Auswahlliste, zu dem die Detail-States geladen sind, oder null */
	id: number | null;
}

/**
 * Die abstrakte Basisklasse für einen Rahmen um Detail-States (z.B. die Einwilligungen eines Schülers), die nur geladen
 * werden, solange die zugehörige Ansicht aktiv ist. Der Rahmen lädt erst nach {@link activate} und folgt dann der Auswahl,
 * bis er mit {@link deactivate} wieder deaktiviert wird. Er hat keine eigenen Daten außer der ID des Eintrags der
 * Auswahlliste, zu dem die Detail-States geladen sind. Die Detail-States meldet die Unterklasse mit {@link registerChild}
 * an. Sie werden zusammen geladen, gemeinsam übernommen und mit dem Rahmen zurückgesetzt.
 *
 * @typeParam TEintrag   der Typ der Einträge der Auswahlliste
 */
export abstract class GenericDetailHostStateImpl<TEintrag extends { id: number }> extends StateManager<GenericDetailHostReactiveState> {

	/** Die Detail-States, die mit dem Rahmen geladen und zurückgesetzt werden */
	private readonly _children: GenericDetailState[] = [];

	/** Der Auswahl-State, an den sich der Rahmen nach der Aktivierung anhängt */
	private readonly _auswahl: GenericAuswahlHost<TEintrag>;

	/** Der Callback, mit dem sich der Rahmen bei der Auswahl angehängt hat */
	private readonly _selectCallback: GenericAuswahlSelectCallback = async idAuswahl => await this.loadForSelection(idAuswahl);

	/** Die Funktion, welche den Callback bei der Auswahl wieder entfernt, oder null, wenn der Rahmen nicht angehängt ist */
	private _removeSelectCallback: (() => void) | null = null;

	/**
	 * Erzeugt einen neuen Rahmen für Detail-States.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der Rahmen nach der Aktivierung anhängt
	 */
	protected constructor(auswahl: GenericAuswahlHost<TEintrag>) {
		super({ id: null });
		this._auswahl = auswahl;
	}

	/**
	 * Meldet einen Detail-State an, der mit dem Rahmen geladen, übernommen und zurückgesetzt wird.
	 *
	 * @param child   der Detail-State
	 */
	protected registerChild(child: GenericDetailState): void {
		this._children.push(child);
	}

	/**
	 * Diese Methode kann überschrieben werden und gibt zurück, ob der angemeldete Benutzer die Berechtigung zum Laden der
	 * Detail-States hat. Ohne Berechtigung wird nichts geladen und der Rahmen nicht aktiviert.
	 *
	 * @returns true, wenn geladen werden darf (Standard)
	 */
	protected hasPermission(): boolean {
		return true;
	}

	/**
	 * Gibt die ID des Eintrags der Auswahlliste zurück, zu dem die Detail-States geladen sind, oder null.
	 *
	 * @returns die ID oder null
	 */
	public get id(): number | null {
		return this._state.value.id;
	}

	/**
	 * Gibt die ID des Eintrags der Auswahlliste zurück, zu dem die Detail-States geladen sind.
	 *
	 * @returns die ID
	 *
	 * @throws DeveloperNotificationException   wenn keine Detail-States geladen sind
	 */
	public idOrException(): number {
		const id = this._state.value.id;
		if (id === null) {
			throw new DeveloperNotificationException("Es sind derzeit keine Daten zu einer Auswahl geladen.");
		}
		return id;
	}

	/**
	 * Gibt zurück, ob die Detail-States zu einem Eintrag der Auswahlliste geladen sind.
	 *
	 * @returns true, wenn geladen
	 */
	public get hasDaten(): boolean {
		return this._state.value.id !== null;
	}

	/**
	 * Gibt zurück, ob der Rahmen an die Auswahl angehängt ist und deren Änderungen folgt.
	 *
	 * @returns true, wenn der Rahmen aktiv ist
	 */
	public get isActive(): boolean {
		return this._removeSelectCallback !== null;
	}

	/**
	 * Lädt die Detail-States zu der ID, übernimmt sie und hängt den Rahmen an die Auswahl an, bis er mit {@link deactivate}
	 * deaktiviert wird. Ist der Rahmen bereits aktiv, so wird neu geladen. Scheitert das Laden, so bleibt der Zustand
	 * unverändert. Fehlt die Berechtigung (siehe {@link hasPermission}), so geschieht nichts.
	 *
	 * @param id   die ID des Eintrags der Auswahlliste
	 */
	public async activate(id: number): Promise<void> {
		if (!this.hasPermission()) {
			return;
		}
		const apply = await this.loadForSelection(id);
		apply();
		if (this._removeSelectCallback === null) {
			this._removeSelectCallback = this._auswahl.onSelect(this._selectCallback);
		}
	}

	/**
	 * Hängt den Rahmen von der Auswahl ab und setzt ihn und die Detail-States zurück.
	 */
	public deactivate(): void {
		this._removeSelectCallback?.();
		this._removeSelectCallback = null;
		this.reset();
	}

	/**
	 * Setzt den Rahmen und die Detail-States zurück. Ein aktiver Rahmen bleibt an die Auswahl angehängt.
	 */
	public override reset(): void {
		this.setDefaultState();
		this._children.forEach(child => child.reset());
	}

	/**
	 * Lädt die Detail-States zu der Auswahl, ohne sie zu übernehmen. So wird erst übernommen, wenn alles geladen wurde.
	 *
	 * @param idAuswahl   die ID des gewählten Eintrags oder null, wenn die Auswahl entfernt wurde
	 *
	 * @returns eine Promise mit der Funktion, welche die geladenen Daten übernimmt
	 */
	private async loadForSelection(idAuswahl: number | null): Promise<() => void> {
		if ((idAuswahl === null) || !this.hasPermission()) {
			return () => this.reset();
		}
		const applies = await Promise.all(this._children.map(child => child.loadForSelection(idAuswahl)));
		return () => {
			this.setPatchedState({ id: idAuswahl });
			applies.forEach(apply => apply());
		};
	}

}
