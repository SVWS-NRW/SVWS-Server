import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import type { FachDaten } from "@core/core/data/fach/FachDaten";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import type { StundentafelFach } from "@core/core/data/jahrgang/StundentafelFach";
import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";

/** Die Daten des States der Stundentafeln zu einem Jahrgang */
export interface JahrgaengeStundentafelDaten {
	/** Die ID des Jahrgangs */
	idJahrgang: number;
	/** Alle Stundentafeln der Schule, sortiert nach der Sortierung */
	stundentafeln: Stundentafel[];
	/** Die ID der ausgewählten Stundentafel oder null */
	idStundentafel: number | null;
	/** Die sichtbaren Lehrkräfte der Schule, sortiert nach dem Kürzel */
	lehrer: LehrerListeEintrag[];
	/** Die Fachklassen der Schule (nur bei den Schulformen BK, SB und HI) */
	fachklassen: FachklasseEintrag[];
	/** Die Klassen des Jahrgangs im ausgewählten Schuljahresabschnitt, sortiert nach dem Kürzel */
	klassen: KlassenDatenMinimal[];
}

/**
 * Das Interface für den State der Stundentafeln eines Jahrgangs. Neben den Stundentafeln des Jahrgangs werden auch die
 * allgemeinen Stundentafeln ohne Jahrgang angezeigt, die zur Schulgliederung des Jahrgangs passen. Der State hängt
 * am Auswahl-State der Jahrgänge und lädt seine Daten erst, wenn er für den Reiter Stundentafel aktiviert wird.
 */
export interface JahrgaengeStundentafelState {

	/** Gibt an, ob die Stundentafeln zu einem Jahrgang geladen sind */
	readonly hasDaten: boolean;

	/** Die ID des Jahrgangs, dessen Stundentafeln geladen sind, oder null */
	readonly idJahrgang: number | null;

	/**
	 * Die Stundentafeln des Jahrgangs und danach die allgemeinen Stundentafeln, deren Schulgliederung leer ist oder zum
	 * Jahrgang passt, jeweils sortiert nach der Sortierung
	 */
	readonly stundentafeln: Stundentafel[];

	/** Die ausgewählte Stundentafel oder null */
	readonly stundentafel: Stundentafel | null;

	/** Die Fächer der ausgewählten Stundentafel, sortiert nach der Sortierung */
	readonly faecher: StundentafelFach[];

	/** Die Fächer der Schule, die einer Stundentafel zugeordnet werden können */
	readonly selectableFaecher: FachDaten[];

	/** Die sichtbaren Lehrkräfte der Schule, die einem Fach neu zugeordnet werden können */
	readonly lehrer: LehrerListeEintrag[];

	/**
	 * Gibt die Lehrkraft mit der ID zurück, auch wenn sie nicht sichtbar ist, damit bereits zugeordnete Lehrkräfte angezeigt werden.
	 *
	 * @param id   die ID der Lehrkraft oder null
	 *
	 * @returns die Lehrkraft oder null, wenn es keine Lehrkraft mit der ID gibt
	 */
	getLehrer(id: number | null): LehrerListeEintrag | null;

	/** Die Fachklassen der Schule (nur bei den Schulformen BK, SB und HI) */
	readonly fachklassen: FachklasseEintrag[];

	/**
	 * Die an der Schulform im Schuljahr der Schule zulässigen allgemeinen Kursarten (Kürzel → Bezeichnung), nach Kürzel sortiert.
	 * Wie bei den Kursen sind das die allgemeinen Kursarten (z. B. GK, LK, DK) und die Kursarten ohne allgemeine Kursart sowie
	 * E und G. Zusätzlich ist PUK enthalten. Spezielle Kursarten wie GKM oder LK1 sind nicht enthalten.
	 */
	readonly kursarten: Map<string, string>;

	/** Die Kursart, mit der neue Fächer der Stundentafel vorbelegt werden: PUK, sofern an der Schulform zulässig, sonst null */
	readonly defaultKursart: string | null;

	/**
	 * Der Grund, warum die ausgewählte Stundentafel nicht in die Leistungsdaten übernommen werden kann, oder null. Wie beim
	 * Zuweisen in Klassen und Lernabschnitten können nur sichtbare Stundentafeln übernommen werden. Schulgliederung und
	 * Fachklasse werden bei den angebotenen Klassen berücksichtigt (siehe klassen).
	 */
	readonly transferBlockReason: string | null;

	/**
	 * Die Klassen des Jahrgangs im ausgewählten Schuljahresabschnitt, in die die ausgewählte Stundentafel übernommen werden kann.
	 * Gilt die Stundentafel für eine Fachklasse, so sind es nur die Klassen dieser Fachklasse. Gilt eine allgemeine Stundentafel
	 * für eine Schulgliederung, so sind es nur die Klassen dieser Schulgliederung.
	 */
	readonly klassen: KlassenDatenMinimal[];

	/**
	 * Gibt an, ob der Benutzer die Leistungsdaten der Schüler der Klasse ändern und die Stundentafel damit in sie übernehmen darf.
	 *
	 * @param idKlasse   die ID der Klasse
	 *
	 * @returns true, wenn der Benutzer die Kompetenz für die Klasse hat
	 */
	hatKompetenzKlasse(idKlasse: number): boolean;

	/** Gibt an, ob Gewichtung und Fachklasse angezeigt werden, d.h. ob die Schulform BK, SB oder HI ist */
	readonly hasGewichtungAndFachklasse: boolean;

	/** Gibt an, ob der Benutzer die Stundentafeln ändern darf */
	readonly hasUpdateKompetenz: boolean;

	/** Gibt an, ob der Benutzer Stundentafeln löschen darf */
	readonly hasDeleteKompetenz: boolean;

	/** Gibt an, ob der Benutzer Fächer einer Stundentafel in die Leistungsdaten übernehmen darf */
	readonly hasTransferKompetenz: boolean;

	/**
	 * Gibt den Anzeigetext der Stundentafel zurück, bei allgemeinen Stundentafeln mit dem Zusatz „(allgemein)“.
	 *
	 * @param stundentafel   die Stundentafel
	 *
	 * @returns der Text
	 */
	getStundentafelText(stundentafel: Stundentafel): string;

	/**
	 * Wählt eine Stundentafel aus.
	 *
	 * @param id   die ID der Stundentafel oder null
	 */
	select(id: number | null): void;

	/**
	 * Legt eine neue Stundentafel für den Jahrgang oder eine allgemeine Stundentafel an und wählt sie aus. Bei einer
	 * Stundentafel des Jahrgangs ergibt sich die Schulgliederung aus dem Jahrgang.
	 *
	 * @param data        die Daten der Stundentafel
	 * @param allgemein   true für eine allgemeine Stundentafel ohne Jahrgang
	 */
	add(data: Partial<Stundentafel>, allgemein: boolean): Promise<void>;

	/**
	 * Ändert die ausgewählte Stundentafel.
	 *
	 * @param data   die zu ändernden Daten
	 */
	patchStundentafel(data: Partial<Stundentafel>): Promise<void>;

	/**
	 * Löscht die ausgewählte Stundentafel mit ihren Fächern.
	 */
	remove(): Promise<void>;

	/**
	 * Fügt der ausgewählten Stundentafel ein Fach hinzu.
	 *
	 * @param data   die Daten des Faches
	 */
	addFach(data: Partial<StundentafelFach>): Promise<void>;

	/**
	 * Ändert ein Fach der ausgewählten Stundentafel.
	 *
	 * @param id     die ID des Fach-Eintrags
	 * @param data   die zu ändernden Daten
	 */
	patchFach(id: number, data: Partial<StundentafelFach>): Promise<void>;

	/**
	 * Entfernt Fächer aus der ausgewählten Stundentafel.
	 *
	 * @param ids   die IDs der Fach-Einträge
	 */
	removeFaecher(ids: number[]): Promise<void>;

	/**
	 * Überträgt die sichtbaren Fächer der ausgewählten Stundentafel in die Leistungsdaten der Schüler der
	 * angegebenen Klassen im ausgewählten Schuljahresabschnitt.
	 *
	 * @param idsKlassen   die IDs der Klassen
	 *
	 * @returns das Ergebnis der Übernahme
	 */
	transfer(idsKlassen: number[]): Promise<StundentafelTransferResponse>;

}
