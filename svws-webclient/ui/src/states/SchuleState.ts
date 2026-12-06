import type { InjectionKey } from "vue";

import type { SchuleSchulgliederung } from "@core/asd/data/schule/SchuleSchulgliederung";
import type { SchuleStammdaten } from "@core/asd/data/schule/SchuleStammdaten";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import type { Schulform } from "@core/asd/types/schule/Schulform";
import type { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import type { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import type { List } from "@core/java/util/List";
import { AppContext } from "@ui/AppContext";

/**
 * Die Schnittstelle für die Daten der Schule inkl. des aktuellen Abschnitts der Schule
 */
export interface SchuleState {

	/**
	 * Gibt die Stammdaten der Schule zurück, sofern bereits ein Login stattgefunden hat.
	 *
	 * @returns die Stammdaten
	 */
	get stammdaten(): SchuleStammdaten;

	/**
	 * Gibt den Validator-Kontext für die Validierung von Statistik-relevanten Daten zurück.
	 *
	 * @returns der Validator-Kontext
	 */
	get validatorKontext(): ValidatorKontext;

	/**
	 * Gibt die Schulform der Schule zurück, wo der Benutzer angemeldet ist.
	 *
	 * @returns die Schulform
	 */
	get schulform(): Schulform;

	/**
	 * Gibt die zulässigen Schulgliederungen für die Schule zurück, wo der
	 * Benutzer angemeldet ist.
	 *
	 * @returns eine Liste mit den Schulgliederungen
	 */
	get schulgliederungen(): List<Schulgliederung>;


	/**
	 * Gibt die Schulform der Schule zurück, wo der Benutzer angemeldet ist.
	 *
	 * @returns die Schulform
	 */
	get schuljahr(): number;


	/**
	 * Gibt den aktuellen Schulabschnitt zurück, in dem sich die Schule befindet.
	 *
	 * @returns der aktuelle Schulabschnitt
	 */
	get abschnitt(): Schuljahresabschnitt;

	/**
	 * Fügt der Schule eine Schulgliederung hinzu und ergänzt sie in den Stammdaten.
	 *
	 * @param data   die Daten der Schulgliederung
	 */
	addSchulgliederung(data: Partial<SchuleSchulgliederung>): Promise<void>;

	/**
	 * Ändert die Schulgliederung der Schule mit der angegebenen ID und übernimmt die Änderung in die Stammdaten.
	 *
	 * @param data   die zu ändernden Daten
	 * @param id     die ID der Schulgliederung
	 *
	 * @returns true, wenn die Änderung erfolgreich war
	 */
	patchSchulgliederung(data: Partial<SchuleSchulgliederung>, id: number): Promise<boolean>;

	/**
	 * Entfernt die Schulgliederungen der Schule mit den angegebenen IDs. Aus den Stammdaten werden nur die
	 * Schulgliederungen entfernt, deren Löschung erfolgreich war.
	 *
	 * @param ids   die IDs der Schulgliederungen
	 */
	deleteSchulgliederungen(ids: List<number>): Promise<void>;

}

export const SchuleStateKey: InjectionKey<SchuleState> = Symbol('SchuleState');

export function useSchuleState(): SchuleState {
	const state = AppContext.instance.inject(SchuleStateKey);
	if (state === undefined) {
		throw new DeveloperNotificationException("Es wurde keine Instanz des SchuleState über provide in der main.ts eingebunden");
	}
	return state;
}
