import type { InjectionKey } from "vue";

import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { AppContext } from "@ui/AppContext";

/**
 * Die Schnittstelle für den reaktiven Status der API-Zugriffe eines Clients.
 *
 * Der Status besteht aus einem anwendungsweiten Schalter (pending), der anzeigt, dass gerade ein API-Zugriff
 * oder ein Routing-Vorgang läuft, und aus benannten Vorgängen, mit denen sich einzelne Abläufe unabhängig von
 * diesem Schalter sperren lassen.
 */
export interface ApiStatusState {

	/**
	 * Gibt zurück, ob derzeit ein API-Aufruf am Laufen ist.
	 *
	 * @returns true, wenn derzeit ein API-Aufruf am Laufen ist
	 */
	get pending(): boolean;

	/**
	 * Setzt ohne Namen den Schalter pending und mit Namen nur den benannten Vorgang. Der jeweils andere Status
	 * bleibt unberührt.
	 *
	 * @param name   der eindeutige Name des Vorgangs oder null für den Schalter pending
	 *
	 * @returns true, falls der Status gesetzt wurde, und false, falls er bereits gesetzt war
	 */
	start(name?: string | null): boolean;

	/**
	 * Beendet ohne Namen den Schalter pending und mit Namen nur den benannten Vorgang. Der jeweils andere Status
	 * bleibt unberührt.
	 *
	 * @param name   der eindeutige Name des Vorgangs oder null für den Schalter pending
	 *
	 * @returns true, falls der Status gesetzt war, und false, falls nicht
	 */
	stop(name?: string | null): boolean;

	/**
	 * Führt die übergebene Funktion als API-Zugriff aus. Der Status (ohne Namen der Schalter pending, mit Namen der
	 * benannte Vorgang) wird davor gestartet und danach – auch im Fehlerfall – wieder beendet. War der Status bereits
	 * gesetzt, so bleibt er auch danach bestehen. Die Funktion wird in jedem Fall ausgeführt: Soll sie bei einem bereits
	 * laufenden Vorgang nicht erneut ausgeführt werden, so muss der Aufrufer dies vorher prüfen.
	 *
	 * @param func   die auszuführende Funktion
	 * @param name   der eindeutige Name des Vorgangs oder null für den Schalter pending
	 *
	 * @returns die Rückgabe der Funktion
	 */
	call<T>(func: () => Promise<T>, name?: string | null): Promise<T>;

	/**
	 * Gibt zurück, ob der Vorgang mit dem übergebenen Namen derzeit läuft.
	 *
	 * @param name   der eindeutige Name des Vorgangs
	 *
	 * @returns true, wenn der Vorgang läuft
	 */
	isPending(name: string): boolean;

	/**
	 * Setzt den Status auf den Ausgangszustand zurück.
	 */
	reset(): void;

}

export const ApiStatusStateKey: InjectionKey<ApiStatusState> = Symbol('ApiStatusState');

export function useApiStatusState(): ApiStatusState {
	const state = AppContext.instance.inject(ApiStatusStateKey);
	if (state === undefined) {
		throw new DeveloperNotificationException("Es wurde keine Instanz des ApiStatusState über provide in der main.ts eingebunden");
	}
	return state;
}
