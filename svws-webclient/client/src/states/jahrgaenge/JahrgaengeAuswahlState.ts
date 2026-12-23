import type { InjectionKey } from "vue";

import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { AppContext } from "@ui/AppContext";

import type { GenericAuswahlState } from "../GenericAuswahlState";

import type { JahrgaengeAuswahlFilter } from "./JahrgaengeAuswahlFilter";
import type { JahrgaengeStammdatenState } from "./JahrgaengeStammdatenState";
import type { JahrgaengeStundentafelState } from "./JahrgaengeStundentafelState";

/**
 * Das Interface für den State der Auswahlliste der Jahrgänge
 */
export interface JahrgaengeAuswahlState extends GenericAuswahlState<JahrgangsDaten, JahrgangsDaten> {

	/**
	 * Gibt den Filter der Auswahlliste zurück.
	 *
	 * @returns der Filter
	 */
	get filter(): JahrgaengeAuswahlFilter;

	/**
	 * Gibt den State für die Daten des gewählten Jahrgangs zurück.
	 *
	 * @returns der State für die Daten
	 */
	get stammdaten(): JahrgaengeStammdatenState;

	/**
	 * Legt einen neuen Jahrgang an und wählt diesen aus.
	 *
	 * @param data   die Daten des neuen Jahrgangs
	 *
	 * @returns eine leere Promise
	 */
	add(data: Partial<JahrgangsDaten>): Promise<void>;

	/**
	 * Prüft, ob die Jahrgänge der Mehrfachauswahl gelöscht werden dürfen.
	 *
	 * @returns das Ergebnis der Prüfung und die Meldungen, warum nicht gelöscht werden darf
	 */
	deleteCheck(): { success: boolean, logs: Iterable<string> };

	/**
	 * Lädt die für die Gruppenprozesse benötigten Daten, d.h. die Anzahl der Stundentafeln je Jahrgang.
	 *
	 * @returns eine leere Promise
	 */
	loadGruppenprozesse(): Promise<void>;

	/**
	 * Gibt einen Hinweis auf die Stundentafeln zurück, die mit den Jahrgängen der Mehrfachauswahl gelöscht werden.
	 *
	 * @returns der Hinweis oder null, wenn keine Stundentafeln mitgelöscht werden
	 */
	get deleteHint(): string | null;

	/**
	 * Gibt den State für die Stundentafeln des gewählten Jahrgangs zurück.
	 *
	 * @returns der State für die Stundentafeln
	 */
	get stundentafel(): JahrgaengeStundentafelState;

	/**
	 * Aktiviert den State für die Stundentafeln und lädt sie für den gewählten Jahrgang.
	 *
	 * @returns eine leere Promise
	 */
	loadStundentafel(): Promise<void>;

	/**
	 * Deaktiviert den State für die Stundentafeln und verwirft dessen Daten.
	 */
	unloadStundentafel(): void;

}

export const JahrgaengeAuswahlStateKey: InjectionKey<JahrgaengeAuswahlState> = Symbol('JahrgaengeAuswahlState');

export function useJahrgaengeAuswahlState(): JahrgaengeAuswahlState {
	const state = AppContext.instance.inject(JahrgaengeAuswahlStateKey);
	if (state === undefined) {
		throw new DeveloperNotificationException("Es wurde keine Instanz des JahrgaengeAuswahlState über provide in der main.ts eingebunden");
	}
	return state;
}
