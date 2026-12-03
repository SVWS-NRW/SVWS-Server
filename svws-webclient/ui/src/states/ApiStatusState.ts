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
	 * Gibt zurück, ob beim letzten API-Aufruf ein Fehler gemeldet wurde.
	 *
	 * @returns true, wenn ein Fehler vorliegt
	 */
	get hasError(): boolean;

	/**
	 * Gibt den beim letzten API-Aufruf gemeldeten Fehler zurück.
	 *
	 * @returns der Fehler oder undefined, wenn kein Fehler aufgetreten ist
	 */
	get error(): Error | undefined;

	/**
	 * Setzt, dass derzeit ein API-Aufruf läuft.
	 *
	 * @returns true, falls der Status gesetzt werden konnte, und false, falls bereits ein API-Aufruf läuft
	 */
	start(): boolean;

	/**
	 * Setzt, dass der API-Aufruf beendet wurde, und merkt sich ggf. den aufgetretenen Fehler.
	 *
	 * @param error   ggf. der Fehler, der beim API-Aufruf aufgetreten ist
	 *
	 * @returns true, falls ein API-Aufruf am Laufen war, und false, falls kein API-Aufruf aktiv war
	 */
	stop(error?: Error): boolean;

	/**
	 * Führt die übergebene Funktion als API-Zugriff aus. Der API-Status wird davor gestartet und danach – auch im
	 * Fehlerfall – wieder beendet.
	 *
	 * @param func   die auszuführende Funktion
	 *
	 * @returns die Rückgabe der Funktion
	 */
	call<T>(func: () => Promise<T>): Promise<T>;

	/**
	 * Startet den Vorgang mit dem übergebenen Namen. Der Schalter pending bleibt davon unberührt.
	 *
	 * @param name   der eindeutige Name des Vorgangs
	 *
	 * @returns true, falls der Vorgang gestartet wurde, und false, falls er bereits läuft
	 */
	startOperation(name: string): boolean;

	/**
	 * Beendet den Vorgang mit dem übergebenen Namen.
	 *
	 * @param name   der eindeutige Name des Vorgangs
	 *
	 * @returns true, falls der Vorgang lief, und false, falls er nicht lief
	 */
	stopOperation(name: string): boolean;

	/**
	 * Gibt zurück, ob der Vorgang mit dem übergebenen Namen derzeit läuft.
	 *
	 * @param name   der eindeutige Name des Vorgangs
	 *
	 * @returns true, wenn der Vorgang läuft
	 */
	isOperationPending(name: string): boolean;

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
