import type { InjectionKey } from "vue";

import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { AppContext } from "@ui/AppContext";

import type { AuswahlKatalog } from "../AuswahlKatalog";
import type { GenericAuswahlState } from "../GenericAuswahlState";

import type { StundentafelnAuswahlFilter } from "./StundentafelnAuswahlFilter";
import type { StundentafelnStammdatenState } from "./StundentafelnStammdatenState";

/** Die Klassen eines Jahrgangs, in die eine Stundentafel übernommen werden kann */
export interface StundentafelKlassenJahrgang {
	/** Der Jahrgang oder der Eintrag JU bei jahrgangsübergreifenden Klassen */
	jahrgang: JahrgangsDaten;
	/** Die Klassen, sortiert nach dem Kürzel */
	klassen: KlassenDatenMinimal[];
}

/**
 * Das Interface für den State der Auswahlliste der Stundentafeln
 */
export interface StundentafelnAuswahlState extends GenericAuswahlState<Stundentafel, Stundentafel> {

	/** Der Filter der Auswahlliste */
	readonly filter: StundentafelnAuswahlFilter;

	/** Der State für die Daten und die Fächer der gewählten Stundentafel */
	readonly stammdaten: StundentafelnStammdatenState;

	/** Der Eintrag für jahrgangsübergreifende Stundentafeln (JU), bei denen kein Jahrgang gesetzt ist */
	readonly jahrgangsuebergreifend: JahrgangsDaten;

	/** Der Katalog der Jahrgänge der Schule */
	readonly jahrgaenge: AuswahlKatalog<JahrgangsDaten>;

	/** Der Katalog der Fachklassen der Schule (nur bei den Schulformen BK, SB und HI) */
	readonly fachklassen: AuswahlKatalog<FachklasseEintrag>;

	/**
	 * Gibt den Jahrgang einer Stundentafel zurück.
	 *
	 * @param idJahrgang   die ID des Jahrgangs oder null
	 *
	 * @returns der Jahrgang, der Eintrag JU bei null oder null, wenn es keinen Jahrgang mit der ID gibt
	 */
	getJahrgang(idJahrgang: number | null): JahrgangsDaten | null;

	/** Gibt an, ob Gewichtung und Fachklasse angezeigt werden, d.h. ob die Schulform BK, SB oder HI ist */
	readonly hasGewichtungAndFachklasse: boolean;

	/** Gibt an, ob der Benutzer die Stundentafeln ändern darf */
	readonly hasUpdateKompetenz: boolean;

	/** Gibt an, ob der Benutzer Stundentafeln löschen darf */
	readonly hasDeleteKompetenz: boolean;

	/** Gibt an, ob der Benutzer Fächer einer Stundentafel in die Leistungsdaten übernehmen darf */
	readonly hasTransferKompetenz: boolean;

	/**
	 * Gibt an, ob der Benutzer die Leistungsdaten der Schüler der Klasse ändern und die Stundentafel damit in sie übernehmen darf.
	 *
	 * @param idKlasse   die ID der Klasse
	 *
	 * @returns true, wenn der Benutzer die Kompetenz für die Klasse hat
	 */
	hatKompetenzKlasse(idKlasse: number): boolean;

	/**
	 * Der Grund, warum die gewählte Stundentafel nicht in die Leistungsdaten übernommen werden kann, oder null. Wie beim
	 * Zuweisen in Klassen und Lernabschnitten können nur sichtbare Stundentafeln übernommen werden. Jahrgang, Schulgliederung
	 * und Fachklasse werden bei den angebotenen Klassen berücksichtigt (siehe {@link klassen}).
	 */
	readonly transferBlockReason: string | null;

	/**
	 * Die Klassen im ausgewählten Schuljahresabschnitt, in die die gewählte Stundentafel übernommen werden kann, je Jahrgang. Das
	 * sind die Klassen des Jahrgangs der Stundentafel. Eine jahrgangsübergreifende Stundentafel passt zu den Klassen aller Jahrgänge,
	 * bei gesetzter Schulgliederung nur zu den Klassen dieser Schulgliederung. Gilt die Stundentafel für eine Fachklasse, so sind es
	 * nur die Klassen dieser Fachklasse.
	 */
	readonly klassen: StundentafelKlassenJahrgang[];

	/**
	 * Legt eine neue Stundentafel an und wählt sie aus. Bei einer Stundentafel eines Jahrgangs ergibt sich die Schulgliederung aus dem Jahrgang.
	 *
	 * @param data   die Daten der Stundentafel, ohne Jahrgang wird eine jahrgangsübergreifende Stundentafel angelegt
	 */
	add(data: Partial<Stundentafel>): Promise<void>;

	/**
	 * Prüft, ob die Stundentafeln der Mehrfachauswahl gelöscht werden dürfen.
	 *
	 * @returns das Ergebnis der Prüfung und die Meldungen, warum nicht gelöscht werden darf
	 */
	deleteCheck(): { success: boolean, logs: Iterable<string> };

	/**
	 * Überträgt die sichtbaren Fächer der gewählten Stundentafel in die Leistungsdaten der Schüler der
	 * angegebenen Klassen im ausgewählten Schuljahresabschnitt.
	 *
	 * @param idsKlassen   die IDs der Klassen
	 *
	 * @returns das Ergebnis der Übernahme
	 */
	transfer(idsKlassen: number[]): Promise<StundentafelTransferResponse>;

}

export const StundentafelnAuswahlStateKey: InjectionKey<StundentafelnAuswahlState> = Symbol('StundentafelnAuswahlState');

export function useStundentafelnAuswahlState(): StundentafelnAuswahlState {
	const state = AppContext.instance.inject(StundentafelnAuswahlStateKey);
	if (state === undefined) {
		throw new DeveloperNotificationException("Es wurde keine Instanz des StundentafelnAuswahlState über provide in der main.ts eingebunden");
	}
	return state;
}
