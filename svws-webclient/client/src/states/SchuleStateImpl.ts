import type { SchuleSchulgliederung } from "@core/asd/data/schule/SchuleSchulgliederung";
import type { SchuleStammdaten } from "@core/asd/data/schule/SchuleStammdaten";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import { Schulform } from "@core/asd/types/schule/Schulform";
import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import { ValidatorKontext } from "@core/asd/validate/ValidatorKontext";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import type { List } from "@core/java/util/List";
import type { SchuleState } from "@ui/states/SchuleState";
import { StateManager } from "@ui/ui/StateManager";

import { api } from "~/router/Api";

import { abschnittStateImpl } from "./AbschnittStateImpl";

interface SchuleReactiveState {
	// Die Stammdaten der Schule, sofern ein Login stattgefunden hat
	stammdaten: SchuleStammdaten | null;
	kontext: ValidatorKontext | null;
	abschnitt: Schuljahresabschnitt | null;
}

/**
 * Die Schnittstelle für die Daten der Schule und des aktuellen Abschnitts der Schule
 */
export class SchuleStateImpl extends StateManager<SchuleReactiveState> implements SchuleState {

	public constructor() {
		super(() => ({
			stammdaten: null,
			kontext: null,
			abschnitt: null,
		}));
	}

	/**
	 * Initialisiert die Daten, die beim Login geladen werden sollen
	 *
	 * @returns {Promise<boolean>} true beim erfolgreichen Laden der Daten und ansonsten false
	 */
	public async init(): Promise<void> {
		try {
			const stammdaten = await api.server.getSchuleStammdaten(api.schema);
			const schulform = Schulform.data().getWertByKuerzelOrException(stammdaten.schulform);
			const kontext = new ValidatorKontext(stammdaten.schulNr, schulform, stammdaten.abschnitte, stammdaten.idSchuljahresabschnitt, false);
			let abschnitt = null;
			for (const a of stammdaten.abschnitte) {
				if (stammdaten.idSchuljahresabschnitt === a.id) {
					abschnitt = a;
					break;
				}
			}
			this.setPatchedDefaultState({ stammdaten, kontext, abschnitt });
			abschnittStateImpl.init(stammdaten);
		} catch {
			this.reset();
			abschnittStateImpl.reset();
			throw new DeveloperNotificationException("Es konnte kein State für die Stammdaten der Schule erzeugt werden");
		}
	}

	public async patchStammdaten(patch: Partial<SchuleStammdaten>): Promise<void> {
		await api.server.patchSchuleStammdaten(patch, api.schema);
		Object.assign(this.stammdaten, patch);
		this.commit();
	}

	public async addSchulgliederung(data: Partial<SchuleSchulgliederung>): Promise<void> {
		const schulgliederung = await api.server.addSchuleSchulgliederung(data, api.schema);
		this.stammdaten.schulgliederungen.add(schulgliederung);
		this.commit();
	}

	public async patchSchulgliederung(data: Partial<SchuleSchulgliederung>, id: number): Promise<boolean> {
		const result = await api.server.patchSchuleSchulgliederung(data, api.schema, id);
		for (const schulgliederung of this.stammdaten.schulgliederungen) {
			if (schulgliederung.id === id) {
				Object.assign(schulgliederung, result);
				break;
			}
		}
		this.commit();
		return true;
	}

	public async deleteSchulgliederungen(ids: List<number>): Promise<void> {
		const responses = await api.server.deleteSchuleSchulgliederungen(ids, api.schema);
		const geloescht = new Set<number>();
		for (const response of responses) {
			if (response.success && (response.id !== null)) {
				geloescht.add(response.id);
			}
		}
		const schulgliederungen = this.stammdaten.schulgliederungen;
		for (let i = schulgliederungen.size() - 1; i >= 0; i--) {
			if (geloescht.has(schulgliederungen.get(i).id)) {
				schulgliederungen.removeElementAt(i);
			}
		}
		this.commit();
	}

	/**
	 * Gibt die Stammdaten der Schule zurück, sofern bereits ein Login stattgefunden hat.
	 *
	 * @returns die Stammdaten
	 */
	public get stammdaten(): SchuleStammdaten {
		if (this.state.stammdaten === null) {
			throw new DeveloperNotificationException("Der Benutzer muss angemeldet und die Stammdaten der Schule erfolgreich geladen sein.");
		}
		return this.state.stammdaten;
	}

	/**
	 * Gibt den Validator-Kontext für die Validierung von Statistik-relevanten Daten zurück.
	 *
	 * @returns der Validator-Kontext
	 */
	public get validatorKontext(): ValidatorKontext {
		if (this.state.kontext === null) {
			throw new DeveloperNotificationException("Der Benutzer muss angemeldet und der Validator-Kontext erfolgreich erstellt sein.");
		}
		return this.state.kontext;
	}

	/**
	 * Gibt die Schulform der Schule zurück, wo der Benutzer angemeldet ist.
	 *
	 * @returns die Schulform
	 */
	public get schulform(): Schulform {
		const schulform = Schulform.data().getWertByKuerzel(this.stammdaten.schulform);
		if (schulform === null) {
			throw new DeveloperNotificationException("In den Stammdaten der Schule ist eine ungültige Schulform eingetragen.");
		}
		return schulform;
	}

	/**
	 * Gibt die zulässigen Schulgliederungen für die Schule zurück, wo der
	 * Benutzer angemeldet ist.
	 *
	 * @returns eine Liste mit den Schulgliederungen
	 */
	public get schulgliederungen(): List<Schulgliederung> {
		return Schulgliederung.getBySchuljahrAndSchulform(abschnittStateImpl.auswahl.schuljahr, this.schulform);
	}

	/**
	 * Gibt das aktuelle Schuljahr zurück, in dem sich die Schule befindet.
	 *
	 * @returns das Schuljahr
	 */
	public get schuljahr(): number {
		return this.abschnitt.schuljahr;

	}

	/**
	 * Gibt den aktuellen Schulabschnitt zurück, in dem sich die Schule befindet.
	 *
	 * @returns der aktuelle Schulabschnitt
	 */
	get abschnitt(): Schuljahresabschnitt {
		if (this.state.abschnitt === null) {
			throw new DeveloperNotificationException("In den Stammdaten der Schule ist kein gültiger Schulabschnitt eingetragen.");
		}
		return this.state.abschnitt;
	}

}

export const schuleStateImpl = new SchuleStateImpl();
