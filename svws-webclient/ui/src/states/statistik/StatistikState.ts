import type { InjectionKey } from "vue";

import type { SchuelerLernabschnittsdaten } from "@core/asd/data/schueler/SchuelerLernabschnittsdaten";
import type { SchuelerStatistikGesamt } from "@core/asd/data/statistik/SchuelerStatistikGesamt";
import type { StatistikGesamt } from "@core/asd/data/statistik/StatistikGesamt";
import type { ZusatzerhebungenStatistikGesamt } from "@core/asd/data/statistik/ZusatzerhebungenStatistikGesamt";
import type { ValidatorGesamt } from "@core/asd/validate/ValidatorGesamt";
import type { OperationResponse } from "@core/core/data/OperationResponse";
import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { AppContext } from "@ui/AppContext";

/**
 * Die Schnittstelle für den Zustand der Statistikprüfung
 */
/** Die Auswahl der Schülermenge, deren Fehler in der Statistik angezeigt werden */
export enum StatistikSchuelerFilter {
	ALLE = "Alle",
	AKTIVE = "Aktiv (mit Extern, Beurlaubt)",
	ABGAENGER = "Abgänger (mit Abschluss)"
}

export interface StatistikState {

	/**
	 * Gibt zurück, ob die Statistikdaten derzeit über reload aktualisiert werden.
	 *
	 * @returns true, wenn das Aktualisieren läuft
	 */
	get hasPendingReload(): boolean;

	/**
	 * Gibt die Gesamtstatistik zurück
	 *
	 * @returns die Gesamtstatistik
	 */
	get statistikGesamt(): StatistikGesamt;

	/**
	 * Gibt den Gesamtvalidator zurück
	 *
	 * @returns den Gesamtvalidator
	 */
	get validatorGesamt(): ValidatorGesamt;

	/**
	 * Lädt die Daten für den Lehrer
	 *
	 * @param id   die ID des ausgewählten Lehrers
	 *
	 * @returns ein leeres Promise
	 */
	setLehrer: (id: number) => Promise<void>;

	/**
	 * Lädt die Daten für den Schüler
	 *
	 * @param id   die ID des ausgewählten Schülers
	 *
	 * @returns ein leeres Promise
	 */
	setSchueler: (id: number) => Promise<void>;

	/**
	 * Lädt die Daten für den Kurs
	 *
	 * @param id   die ID des ausgewählten Kurses
	 *
	 * @returns ein leeres Promise
	 */
	setKurs: (id: number) => Promise<void>;

	/**
	 * Lädt die Daten für die Klasse
	 *
	 * @param id   die ID der ausgewählten Klasse
	 *
	 * @returns ein leeres Promise
	 */
	setKlasse: (id: number) => Promise<void>;

	/**
	 * Lädt die Statistikdaten neu und führt die Validierung damit aus
	 *
	 * @returns ein leeres Promise
	 */
	reload(): Promise<void>;

	get mapSchueler(): Map<number, SchuelerListeEintrag>;
	get mapSchuelerStatistik(): Map<number, SchuelerStatistikGesamt>;

	/**
	 * Gibt die Auswahl der Schülermenge zurück, deren Fehler angezeigt werden. Beim Betreten der Statistik ist dies „Alle“.
	 *
	 * @returns die Auswahl der Schülermenge
	 */
	get schuelerFilter(): StatistikSchuelerFilter;

	/**
	 * Setzt die Auswahl der Schülermenge, deren Fehler angezeigt werden.
	 *
	 * @param value   die Auswahl der Schülermenge
	 */
	set schuelerFilter(value: StatistikSchuelerFilter);

	/**
	 * Gibt die Schüler der Statistik in deren Reihenfolge zurück, die zur Auswahl der Schülermenge passen.
	 *
	 * @returns die gefilterten Schüler
	 */
	get schuelerGefiltert(): SchuelerStatistikGesamt[];

	gotoTab: (name: string) => Promise<void>;

	/**
	 * Lädt die Lernabschnitte des ausgewählten Schülers, wählt darin den aktuellen Lernabschnitt der Statistik aus und lädt
	 * den vorigen Lernabschnitt der Statistik (letzte Versetzung), sofern vorhanden. Bei einem Wechsel des Schülers über
	 * {@link setSchueler} geschieht dies erneut, bis {@link unloadSchuelerLernabschnitte} aufgerufen wird.
	 *
	 * @returns ein leeres Promise
	 */
	loadSchuelerLernabschnitte: () => Promise<void>;

	/**
	 * Verwirft die Lernabschnitte des ausgewählten Schülers und den vorigen Lernabschnitt.
	 *
	 * @returns ein leeres Promise
	 */
	unloadSchuelerLernabschnitte: () => Promise<void>;

	/**
	 * Gibt die Daten des vorigen Lernabschnitts (letzte Versetzung) des ausgewählten Schülers laut Statistik zurück.
	 *
	 * @returns die Daten des vorigen Lernabschnitts oder null, wenn er nicht geladen ist oder der Schüler keinen hat
	 */
	get schuelerLernabschnittVorher(): SchuelerLernabschnittsdaten | null;

	/**
	 * Patcht die Daten der Zusatzerhebungen für den Schuljahresabschnitt der Statistik und übernimmt
	 * die vom Server zurückgegebenen Daten in die Gesamtstatistik.
	 *
	 * @param data   die zu ändernden Daten
	 *
	 * @returns true, wenn der Patch erfolgreich war
	 */
	patchZusatzerhebungen: (data: Partial<ZusatzerhebungenStatistikGesamt>) => Promise<boolean>;

	/**
	 * Sendet die Statistik an IT.NRW. Auch ein Fehler beim Senden wird als Ergebnis zurückgegeben und nicht geworfen.
	 *
	 * @returns das Ergebnis der Übermittlung mit den Meldungen des Servers
	 */
	sendStatistik: () => Promise<OperationResponse>;
}

export const StatistikStateKey: InjectionKey<StatistikState> = Symbol('StatistikState');

export function useStatistikState(): StatistikState {
	const state = AppContext.instance.inject(StatistikStateKey);
	if (state === undefined) {
		throw new DeveloperNotificationException("Es wurden keine Informationen des StatistikState über provide in der main.ts eingebunden");
	}
	return state;
}
