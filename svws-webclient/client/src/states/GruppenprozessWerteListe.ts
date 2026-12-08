import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import { GruppenprozessListe } from "./GruppenprozessListe";

/** Die Attribute eines Datensatzes, die eine Liste von Werten enthalten, z.B. die IDs der Jahrgänge eines Kurses */
type WerteAttribut<TDaten> = { [K in keyof TDaten]: TDaten[K] extends List<number> ? K : never }[keyof TDaten];

/** Ein Wert aus einer Liste eines Datensatzes, z.B. die ID eines Jahrgangs */
interface GruppenprozessWert {

	/** Die ID des Datensatzes */
	idDatensatz: number;

	/** Der Wert */
	wert: number;

}

/** Die Konfiguration einer {@link GruppenprozessWerteListe} */
interface GruppenprozessWerteListeConfiguration<TDaten> {

	/** Die Bezeichnung der Liste */
	bezeichnung: string;

	/** Das Attribut des Datensatzes mit den Werten */
	attr: WerteAttribut<TDaten>;

	/** Liefert die Datensätze der Mehrfachauswahl */
	getDaten: () => Iterable<TDaten>;

	/** Bestimmt den Text eines Wertes für die Anzeige */
	getText: (wert: number) => string;

	/** Bestimmt die Reihenfolge der Werte (Default: nach ihrem Text) */
	compare?: (a: number, b: number) => number;

	/** Bestimmt die Bezeichnung eines Datensatzes für die Anzeige */
	bezeichnungDatensatz: (id: number) => string;

}

/**
 * Die ausstehenden Änderungen an einer Liste von Werten (z.B. den Jahrgängen der Kurse oder den Klassenleitungen der Klassen) der
 * Datensätze der Mehrfachauswahl. Die Werte sind Teil der Datensätze und werden daher nicht einzeln gespeichert, sondern über
 * {@link getPatch} zusammen mit diesen.
 *
 * @typeParam TDaten   der Typ der Datensätze
 */
export class GruppenprozessWerteListe<TDaten extends { id: number }> extends GruppenprozessListe<GruppenprozessWert> {

	/** Das Attribut des Datensatzes mit den Werten */
	private readonly _attr: WerteAttribut<TDaten>;

	/** Die Werte werden nicht einzeln gespeichert */
	private static async rejectSave(): Promise<never> {
		throw new DeveloperNotificationException("Die Werte werden zusammen mit den Datensätzen gespeichert.");
	}

	/** Bestimmt die Werte eines Datensatzes */
	private static getWerte<TDaten>(daten: TDaten, attr: WerteAttribut<TDaten>): number[] {
		return [...(daten[attr] as List<number>)];
	}

	/**
	 * Erzeugt eine Liste ohne ausstehende Änderungen.
	 *
	 * @param config   die Konfiguration
	 */
	public constructor(config: GruppenprozessWerteListeConfiguration<TDaten>) {
		super({
			bezeichnung: config.bezeichnung,
			data: () => new Map([...config.getDaten()].map(daten =>
				[daten.id, ArrayList.of(...GruppenprozessWerteListe.getWerte(daten, config.attr).map(wert => ({ idDatensatz: daten.id, wert })))])),
			commit: () => undefined,
			getIdDatensatz: eintrag => eintrag.idDatensatz,
			getIdKatalog: eintrag => eintrag.wert,
			getText: config.getText,
			compare: config.compare,
			defaultValues: {},
			bezeichnungDatensatz: config.bezeichnungDatensatz,
			remove: async () => await GruppenprozessWerteListe.rejectSave(),
			create: async () => await GruppenprozessWerteListe.rejectSave(),
		});
		this._attr = config.attr;
	}

	/**
	 * Bestimmt die Änderung für einen Datensatz. Die Reihenfolge der vorhandenen Werte bleibt erhalten, neue werden angehängt.
	 *
	 * @param daten   der Datensatz
	 *
	 * @returns das Attribut mit den neuen Werten oder ein leeres Objekt, wenn sich bei dem Datensatz nichts ändert
	 */
	public getPatch(daten: TDaten): Partial<TDaten> {
		const before = GruppenprozessWerteListe.getWerte(daten, this._attr);
		const added = this.rows.filter(row => (this.getPendingType(row.idKatalog) === "add") && !before.includes(row.idKatalog)).map(row => row.idKatalog);
		const remaining = before.filter(wert => this.getPendingType(wert) !== "remove");
		if ((added.length === 0) && (remaining.length === before.length)) {
			return {};
		}
		const werte: List<number> = ArrayList.of(...remaining, ...added);
		return { [this._attr]: werte } as unknown as Partial<TDaten>;
	}

}
