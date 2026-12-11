import type { InjectionKey } from "vue";

import type { SchuldateiInfo } from "@core/core/data/schule/SchuldateiInfo";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import type { List } from "@core/java/util/List";
import type { SchuldateiIssue } from "@core/schulen/v1/data/SchuldateiIssue";
import type { SchuldateiKatalogManager } from "@core/schulen/v1/utils/SchuldateiKatalogManager";
import type { SchuldateiManager } from "@core/schulen/v1/utils/SchuldateiManager";
import type { SchuldateiOrganisationseinheitAdressManager } from "@core/schulen/v1/utils/SchuldateiOrganisationseinheitAdressManager";
import type { SchuldateiOrganisationseinheitManager } from "@core/schulen/v1/utils/SchuldateiOrganisationseinheitManager";
import { AppContext } from "@ui/AppContext";

/**
 * Die Schnittstelle für den Zustand der Schuldatei, welche für die Schule gilt, und ihrer API-Methoden.
 * Dies ist entweder die mit dem Server ausgelieferte Schuldatei oder ein von der Schule abgerufener bzw. hochgeladener Stand.
 */
export interface SchuldateiState {

	/** Der Datenstand der Schuldatei, welcher für die Schule gilt */
	get info(): SchuldateiInfo;

	/** Gibt an, ob gerade eine Operation (Abruf, Upload oder Zurücksetzen) ausgeführt wird */
	get isBusy(): boolean;

	/**
	 * Die Befunde der letzten Prüfung der Schuldatei oder null, wenn der aktuelle Stand noch nicht geprüft wurde. Ein Befund bedeutet nicht
	 * notwendigerweise einen Fehler in der Schuldatei, sondern kann auch auf eine zu strenge Prüfung hinweisen. Nach einem Abruf, Upload oder
	 * Zurücksetzen sind die Befunde null, da sie zum vorherigen Stand gehören.
	 */
	get issues(): List<SchuldateiIssue> | null;

	/** Gibt an, ob gerade die Schuldatei geprüft wird */
	get isChecking(): boolean;

	/**
	 * Gibt den SchuldateiManager mit der Organisationseinheit der eigenen Schule und den Katalogen zurück.
	 * Dieser ist nur geladen, solange der Reiter Schuldatei unter den Stammdaten der Schule angezeigt wird.
	 *
	 * @returns der SchuldateiManager
	 */
	get schuldateiManager(): SchuldateiManager;

	/**
	 * Gibt den Manager für die Organisationseinheit der eigenen Schule aus dem geladenen SchuldateiManager zurück.
	 *
	 * @returns der Manager für die Organisationseinheit der eigenen Schule
	 */
	get organisationseinheitManager(): SchuldateiOrganisationseinheitManager;

	/**
	 * Lädt die Organisationseinheit der eigenen Schule anhand ihrer Schulnummer sowie die Kataloge und erstellt daraus den SchuldateiManager.
	 */
	loadSchuldateiManager(): Promise<void>;

	/**
	 * Verwirft den geladenen SchuldateiManager.
	 */
	unloadSchuldateiManager(): void;

	/**
	 * Gibt die Bezeichnung des Katalog-Eintrags mit dem angegebenen Wert im angegebenen Schuljahr zurück.
	 *
	 * @param katalog      der Katalog
	 * @param schuljahr    das Schuljahr
	 * @param wert         der Wert des Eintrags
	 * @param optional     gibt an, ob der Wert fehlen darf: Ist er im Katalog unbekannt, wird dann ein Strich statt eines Hinweises zurückgegeben
	 *
	 * @returns die Bezeichnung oder ein Hinweis auf einen fehlerhaften Eintrag
	 */
	getKatalogBezeichnung(katalog: SchuldateiKatalogManager, schuljahr: number, wert: string, optional?: boolean): string;

	/**
	 * Gibt die Manager für die im angegebenen Schuljahr gültigen Adressen der eigenen Schule zurück.
	 *
	 * @param schuljahr    das Schuljahr
	 *
	 * @returns die Manager der Adressen, eine leere Liste, wenn es im Schuljahr keine Adresse gibt
	 */
	getAdressen(schuljahr: number): List<SchuldateiOrganisationseinheitAdressManager>;

	/** Lädt den Datenstand der Schuldatei vom Server. Fehler werden nicht abgefangen, sodass sie in der globalen Fehleranzeige erscheinen. Hat sich der Stand geändert, werden die Befunde verworfen. */
	updateInfo(): Promise<void>;

	/**
	 * Lädt die Konten und Kataloge der Schuldatei, die für die Schule gelten, und prüft sie. Das Ergebnis liegt danach in den Befunden vor.
	 * Das Laden und Prüfen der Schuldatei (ca. 30 MB) kann einige Sekunden dauern. Schlägt das Laden fehl, wird eine Fehlermeldung
	 * als Notification angezeigt, statt den Fehler zu werfen.
	 *
	 * @returns true, wenn die Prüfung durchgeführt werden konnte (unabhängig davon, ob es Befunde gibt), false bei einem Fehler oder wenn gerade
	 *          eine andere Operation oder Prüfung läuft und daher nichts gestartet wurde
	 */
	checkIssues(): Promise<boolean>;

	/**
	 * Ruft die Schuldatei beim Webservice des Landes NRW ab und speichert sie als Stand der Schule.
	 * Schlägt der Abruf fehl, wird eine Fehlermeldung als Notification angezeigt, statt den Fehler zu werfen.
	 *
	 * @param force   true, wenn die Mindestwartezeit seit dem letzten Abruf bewusst umgangen werden soll
	 *
	 * @returns true, wenn der Abruf erfolgreich war, false bei einem Fehler oder wenn gerade eine andere Operation oder Prüfung läuft und daher
	 *          nichts gestartet wurde
	 */
	fetch(force: boolean): Promise<boolean>;

	/**
	 * Lädt die beiden JSON-Dateien der Schuldatei hoch und speichert sie als Stand der Schule. Die Daten werden mit gzip komprimiert gesendet.
	 * Schlägt der Upload fehl, wird eine Fehlermeldung als Notification angezeigt, statt den Fehler zu werfen.
	 *
	 * @param timestamp   der Abrufzeitpunkt der Dateien beim Webservice (UTC, Format yyyy-MM-dd HH:mm:ss.SSS)
	 * @param konten      die JSON-Datei mit den Konten (Export konten des Webservices)
	 * @param katalog     die JSON-Datei mit den Katalogen (Export katalog des Webservices)
	 *
	 * @returns true, wenn der Upload erfolgreich war, false bei einem Fehler oder wenn gerade eine andere Operation oder Prüfung läuft und daher
	 *          nichts gestartet wurde
	 */
	upload(timestamp: string, konten: Blob, katalog: Blob): Promise<boolean>;

	/**
	 * Setzt die Schuldatei der Schule auf die mit dem Server ausgelieferte Schuldatei zurück (nicht zu verwechseln mit dem
	 * Zurücksetzen des States beim Abmelden).
	 * Schlägt das Zurücksetzen fehl, wird eine Fehlermeldung als Notification angezeigt, statt den Fehler zu werfen.
	 *
	 * @returns true, wenn das Zurücksetzen erfolgreich war, false bei einem Fehler oder wenn gerade eine andere Operation oder Prüfung läuft und
	 *          daher nichts gestartet wurde
	 */
	resetToResources(): Promise<boolean>;

}

export const SchuldateiStateKey: InjectionKey<SchuldateiState> = Symbol('SchuldateiState');

export function useSchuldateiState(): SchuldateiState {
	const state = AppContext.instance.inject(SchuldateiStateKey);
	if (state === undefined) {
		throw new DeveloperNotificationException("Es wurde keine Instanz des SchuldateiState über provide in der main.ts eingebunden");
	}
	return state;
}
