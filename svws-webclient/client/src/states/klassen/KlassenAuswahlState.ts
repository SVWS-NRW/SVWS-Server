import { type InjectionKey } from "vue";

import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";
import type { KlassenDatenMinimal } from "@core/asd/data/klassen/KlassenDatenMinimal";
import type { KlassenListeEintrag } from "@core/asd/data/klassen/KlassenListeEintrag";
import type { Schueler } from "@core/asd/data/schueler/Schueler";
import type { Schuljahresabschnitt } from "@core/asd/data/schule/Schuljahresabschnitt";
import type { KlassenStatistikGesamt } from "@core/asd/data/statistik/KlassenStatistikGesamt";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { StundentafelTransferResponse } from "@core/core/data/jahrgang/StundentafelTransferResponse";
import type { LehrerListeEintrag } from "@core/core/data/lehrer/LehrerListeEintrag";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import type { Teilstandort } from "@core/core/data/schule/Teilstandort";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import type { JavaSet } from "@core/java/util/JavaSet";
import type { List } from "@core/java/util/List";
import { AppContext } from "@ui/AppContext";

import type { AuswahlKatalog } from "../AuswahlKatalog";
import type { AuswahlStateMitStundenplaenen } from "../AuswahlStateMitStundenplaenen";
import type { GenericAuswahlState } from "../GenericAuswahlState";
import type { SchuelerStatusFilter } from "../SchuelerStatusFilter";
import type { StundentafelnListeState } from "../StundentafelnListeState";

import type { KlassenAuswahlFilter } from "./KlassenAuswahlFilter";
import type { KlassenStammdatenState } from "./KlassenStammdatenState";
import type { KlassenUnterrichtsdatenState } from "./KlassenUnterrichtsdatenState";

/** Die Zuweisung einer Stundentafel zu einer Klasse im Gruppenprozess */
export interface StundentafelKlasseAssignment {
	/** Die ID der Klasse */
	idKlasse: number;
	/** Das Kürzel der Klasse für das Protokoll */
	kuerzel: string;
	/** Die ID der Stundentafel */
	idStundentafel: number;
	/** Die Bezeichnung der Stundentafel für das Protokoll */
	bezeichnung: string;
}

/**
 * Das Interface für den State für die Auswahlliste der Klassen
 */
export interface KlassenAuswahlState extends GenericAuswahlState<KlassenListeEintrag, KlassenDaten>, AuswahlStateMitStundenplaenen {

	/**
	 * Gibt den Filter der Auswahlliste zurück.
	 *
	 * @returns der Filter
	 */
	get filter(): KlassenAuswahlFilter;

	/**
	 * Gibt die Jahrgänge zurück.
	 *
	 * @returns die Liste der Jahrgänge
	 */
	get jahrgaenge(): AuswahlKatalog<JahrgangsDaten>;

	/**
	 * Gibt den Fachklassen-Katalog der Schule zurück. Er wird nur geladen, wenn die Schulform Fachklassen hat (siehe mitFachklassen).
	 *
	 * @returns der Katalog der Fachklassen
	 */
	get fachklassen(): AuswahlKatalog<FachklasseEintrag>;

	/**
	 * Gibt zurück, ob bei der Schulform der Schule Fachklassen gepflegt werden. Das ist bei den Schulformen BK, SB und HI der Fall.
	 *
	 * @returns true, wenn Fachklassen gepflegt werden, und ansonsten false
	 */
	get mitFachklassen(): boolean;

	/**
	 * Gibt zurück, ob bei der Schulform der Schule die Parallelität der Klassen gepflegt wird. An den Schulformen BK und SB
	 * wird sie nicht benötigt.
	 *
	 * @returns true, wenn die Parallelität gepflegt wird, und ansonsten false
	 */
	get mitParallelitaet(): boolean;

	/**
	 * Gibt die Teilstandorte der Schule zurück.
	 *
	 * @returns der Katalog der Teilstandorte mit dem Adressmerkmal als ID
	 */
	get teilstandorte(): AuswahlKatalog<Teilstandort, string>;

	/**
	 * Gibt den Text eines Teilstandortes für die Anzeige zurück.
	 *
	 * @param adrMerkmal   das Adressmerkmal des Teilstandortes
	 *
	 * @returns das Adressmerkmal, ggf. mit der Anschrift
	 */
	getTeilstandortText(adrMerkmal: string): string;

	/**
	 * Gibt die Klassen des Vorabschnittes zugeordnet zu deren ID zurück.
	 *
	 * @returns die Map mit den Klassen des Vorabschnittes
	 */
	get klassenByIdVorabschnitt(): AuswahlKatalog<KlassenDatenMinimal>;

	/**
	 * Gibt die Klassen des Folgeabschnittes zugeordnet zu deren ID zurück.
	 *
	 * @returns die Map mit den Klassen des Folgeabschnittes
	 */
	get klassenByIdFolgeAbschnitt(): AuswahlKatalog<KlassenDatenMinimal>;

	/**
	 * Gibt die IDs der Klassen der Mehrfachauswahl zurück, denen Schüler zugeordnet sind.
	 *
	 * @returns die Menge der IDs der Klassen mit Schülern
	 */
	getKlassenIDsMitSchuelern(): JavaSet<number>;

	/**
	 * Gibt die IDs der Schüler zurück, die den Klassen der Mehrfachauswahl zugeordnet sind. Eine Filterung nach
	 * dem Schüler-Status erfolgt hier nicht, diese übernimmt ggf. das Reporting.
	 *
	 * @returns die Liste der IDs der Schüler
	 */
	getSchuelerIDsDerAuswahl(): List<number>;

	/**
	 * Gibt den Schuljahresabschnitt der gewählten Klasse zurück. Dieser kann vom Schuljahresabschnitt der Auswahlliste abweichen.
	 *
	 * @throws DeveloperNotificationException   wenn keine Klasse gewählt ist oder der Schuljahresabschnitt fehlt
	 */
	get schuljahresabschnitt(): Schuljahresabschnitt;

	/**
	 * Gibt den State für die Stammdaten der Klassen zurück.
	 *
	 * @returns der State für die Stammdaten
	 */
	get stammdaten(): KlassenStammdatenState;

	/**
	 * Gibt den State für die Lehrer des Schuljahresabschnittes zurück.
	 *
	 * @returns der State für die Lehrer
	 */
	get lehrer(): AuswahlKatalog<LehrerListeEintrag>;

	/**
	 * Gibt den Filter nach dem Schüler-Status für die Schülerliste in den Daten zurück.
	 *
	 * @returns der Filter
	 */
	get schuelerstatus(): SchuelerStatusFilter;

	/**
	 * Gibt den Teil-State für die Stundentafeln zurück, welche den Klassen zugewiesen werden können.
	 *
	 * @returns der Teil-State für die Stundentafeln
	 */
	get stundentafeln(): StundentafelnListeState;

	/**
	 * Gibt den State für den Unterricht der ausgewählten Klasse zurück.
	 *
	 * @returns der State für den Unterricht
	 */
	get unterrichtsdaten(): KlassenUnterrichtsdatenState;

	/**
	 * Lädt die Unterrichtsdaten der ausgewählten Klasse.
	 */
	loadUnterrichtsdaten(): Promise<void>;

	/**
	 * Verwirft die Unterrichtsdaten, der State folgt der Auswahl dann nicht mehr.
	 */
	unloadUnterrichtsdaten(): void;

	/**
	 * Übernimmt die Fächer der Stundentafel in die Leistungsdaten der Schüler der ausgewählten Klasse (Lernabschnitt mit Wechselnummer 0).
	 * Ist der Unterricht der Klasse geladen, so wird er danach aktualisiert.
	 *
	 * @param idStundentafel   die ID der Stundentafel
	 *
	 * @returns das Ergebnis der Übernahme
	 */
	assignStundentafel(idStundentafel: number): Promise<StundentafelTransferResponse>;

	/**
	 * Weist den Klassen jeweils ihre Stundentafel zu, d.h. übernimmt die Fächer in die Leistungsdaten der Schüler der Klasse
	 * (Lernabschnitt mit Wechselnummer 0). Die Klassen werden je Stundentafel zusammengefasst und in einem Aufruf übernommen.
	 * Scheitert die Übernahme für eine Klasse, so wird sie für alle Klassen dieser Stundentafel verworfen, die Übernahme der
	 * anderen Stundentafeln ist davon nicht betroffen.
	 *
	 * @param assignments              die Zuweisungen je Klasse
	 * @param idSchuljahresabschnitt   die ID des Schuljahresabschnitts der Klassen
	 *
	 * @returns ob alle Zuweisungen erfolgreich waren und das Protokoll mit einer Zeile je Stundentafel
	 */
	assignStundentafeln(assignments: StundentafelKlasseAssignment[], idSchuljahresabschnitt: number): Promise<[boolean, List<string>]>;

	/**
	 * Setzt bei der Klassenliste die default-Sortierung
	 *
	 * @returns eine leere Promise
	 */
	setzeDefaultSortierung(): Promise<void>;

	/**
	 * Fügt eine neue Klasse hinzu
	 *
	 * @param partialKlasse   die Daten zum Anlegen der neuen Klasse
	 *
	 * @returns eine leere Promise
	 */
	add(partialKlasse: Partial<KlassenDaten>): Promise<void>;

	/**
	 * Triggert das Routing zu den Daten des übergebenen Schülers
	 *
	 * @param eintrag   der Schüler, zu dem geroutet werden soll
	 *
	 * @returns eine leere Promise
	 */
	gotoSchueler(eintrag: Schueler): Promise<void>;

	/**
	 * Triggert das Routing zu den Daten des übergebenen Lehrers
	 *
	 * @param eintrag   der Lehrer, zu dem geroutet werden soll
	 *
	 * @returns eine leere Promise
	 */
	gotoLehrer(eintrag: LehrerListeEintrag): Promise<void>;

	/**
	 * Triggert das Routing zu den Daten der übergebenen Klasse
	 *
	 * @param eintrag   die Klasse, zu der geroutet werden soll
	 *
	 * @returns eine leere Promise
	 */
	gotoKlasse(eintrag: KlassenStatistikGesamt | KlassenListeEintrag): Promise<void>;

}

export const KlassenAuswahlStateKey: InjectionKey<KlassenAuswahlState> = Symbol('KlassenAuswahlState');

export function useKlassenAuswahlState(): KlassenAuswahlState {
	const state = AppContext.instance.inject(KlassenAuswahlStateKey);
	if (state === undefined) {
		throw new DeveloperNotificationException("Es wurde keine Instanz des KlassenState über provide in der main.ts eingebunden");
	}
	return state;
}
