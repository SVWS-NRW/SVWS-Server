import { type InjectionKey } from "vue";

import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import type { List } from "@core/java/util/List";
import { AppContext } from "@ui/AppContext";

/**
 * Die Schnittstelle für den Zustand des aktuell ausgewählten Abschnitts und der Liste der möglichen Schuljahresabschnitte
 */
export interface AbschnittState {

	/**
	 * Wechselt über das Routing in den angegebenen Schuljahresabschnitt. Die Auswahl ändert sich erst,
	 * wenn das Routing erfolgreich war, und bleibt z. B. bei einem abgebrochenen Wechsel unverändert.
	 *
	 * @param id   die ID des Schuljahresabschnittes
	 */
	gotoAbschnitt(id: number): Promise<void>;

	/**
	 * Übernimmt den Schuljahresabschnitt der Route als Auswahl. Wird nur beim Routing aufgerufen, damit die Auswahl
	 * immer dem Abschnitt der zuletzt erfolgreich betretenen Route entspricht. Für einen Wechsel aus der Oberfläche
	 * ist {@link gotoAbschnitt} zu verwenden.
	 *
	 * @param id   die ID des Schuljahresabschnittes aus der Route
	 */
	setAuswahlFromRoute(id: number): void;

	/**
	 * Die Methode zum Holen eines Schuljahresabschnittes
	 *
	 * @param id   die ID des zu setzenden Schuljahresabschnittes
	 *
	 * @returns der Schuljahresabschnitt, wenn erfolgreich, ansonsten null
	 */
	getOrNull(id: number): Schuljahresabschnitt | null;

	/**
	 * Die Methode zum Holen eines Schuljahresabschnittes
	 *
	 * @param id   die ID des zu setzenden Schuljahresabschnittes
	 *
	 * @returns der Schuljahresabschnitt
	 */
	get(id: number): Schuljahresabschnitt;

	/**
	 * Der Getter zum Holen des aktuellen Schuljahresabschnittes
	 *
	 * @returns der Schuljahresabschnitt
	 */
	get auswahl(): Schuljahresabschnitt;

	/**
	 * Der Getter zum Holen der verfügbaren Schuljahresabschnittes
	 *
	 * @returns der Iterable der Schuljahresabschnitte
	 */
	get alle(): List<Schuljahresabschnitt>;

	/**
	 * Bestimmt den Schuljahresabschnitt anhand des übergebenen Schuljahres und dem Abschnitt.
	 *
	 * @param schuljahr das Schuljahr
	 * @param halbjahr der Abschnitt
	 *
	 * @returns der Schuljahresabschnitt
	 */
	getBySchuljahrUndHalbjahr(schuljahr: number, halbjahr: number): Schuljahresabschnitt | null;

	/**
	 * Gibt zurück, ob der Schuljahresabschnitt der Auswahl mit dem aktuellen
	 * Schuljahresabschnitt der Schule übereinstimmt.
	 *
	 * @return true, wenn die Schuljahresabschnitte übereinstimmen
	 */
	istSchuljahresabschnittAktuell(): boolean;

	/**
	 * Gibt zurück, ob sich bei dem Schuljahresabschnitt der Auswahl um einen Abschnitt in Planung handelt,
	 * d.h. ob der Schuljahresabschnitt der Auswahl nach dem aktuellen Schuljahresabschnitt der Schule liegt.
	 *
	 * @return true, wenn der Schuljahresabschnitt der Auswahl ein Planungsabschnitt ist
	 */
	istSchuljahresabschnittPlanung(): boolean;

	/**
	 * Gibt zurück, ob sich bei dem Schuljahresabschnitt der Auswahl um einen
	 * Abschnitt in der Vergangengheit handelt, d.h. ob der Schuljahresabschnitt
	 * der Auswahl vor dem aktuellen Schuljahresabschnitt der Schule liegt.
	 *
	 * @return true, wenn der Schuljahresabschnitt der Auswahl ein vergangener Abschnitt ist
	 */
	istSchuljahresabschnittVergangenheit(): boolean;
}

export const AbschnittStateKey: InjectionKey<AbschnittState> = Symbol('AbschnittState');

export function useAbschnittState(): AbschnittState {
	const state = AppContext.instance.inject(AbschnittStateKey);
	if (state === undefined) {
		throw new DeveloperNotificationException("Es wurde keine Instanz des AbschnittState über provide in der main.ts eingebunden");
	}
	return state;
}
