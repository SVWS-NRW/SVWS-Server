import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import { GruppenprozessListe } from "../GruppenprozessListe";

/** Ein Wert aus einer Liste eines Kurses, z.B. die ID eines Jahrgangs */
interface KursWert {

	/** Die ID des Kurses */
	idKurs: number;

	/** Der Wert */
	wert: number;

}

/** Die Konfiguration einer {@link KursWerteListe} */
interface KursWerteListeConfiguration {

	/** Die Bezeichnung der Liste */
	bezeichnung: string;

	/** Das Attribut des Kurses mit den Werten */
	attr: "idJahrgaenge" | "schienen";

	/** Liefert die Kurse der Mehrfachauswahl */
	getKurse: () => Iterable<KursDaten>;

	/** Bestimmt den Text eines Wertes für die Anzeige */
	getText: (wert: number) => string;

	/** Bestimmt die Reihenfolge der Werte (Default: nach ihrem Text) */
	compare?: (a: number, b: number) => number;

	/** Bestimmt die Bezeichnung eines Kurses für die Anzeige */
	bezeichnungDatensatz: (id: number) => string;

}

/**
 * Die ausstehenden Änderungen an den Jahrgängen oder Schienen der Kurse der Mehrfachauswahl. Die Werte sind Teil der
 * Kursdaten und werden daher nicht einzeln gespeichert, sondern über {@link getPatch} zusammen mit diesen.
 */
export class KursWerteListe extends GruppenprozessListe<KursWert> {

	/** Das Attribut des Kurses mit den Werten */
	private readonly _attr: "idJahrgaenge" | "schienen";

	/** Die Werte werden nicht einzeln gespeichert */
	private static async rejectSave(): Promise<never> {
		throw new DeveloperNotificationException("Die Werte werden zusammen mit den Daten der Kurse gespeichert.");
	}

	/**
	 * Erzeugt eine Liste ohne ausstehende Änderungen.
	 *
	 * @param config   die Konfiguration
	 */
	public constructor(config: KursWerteListeConfiguration) {
		super({
			bezeichnung: config.bezeichnung,
			data: () => new Map([...config.getKurse()].map(kurs => [kurs.id, ArrayList.of(...[...kurs[config.attr]].map(wert => ({ idKurs: kurs.id, wert })))])),
			commit: () => undefined,
			getIdDatensatz: eintrag => eintrag.idKurs,
			getIdKatalog: eintrag => eintrag.wert,
			getText: config.getText,
			compare: config.compare,
			defaultValues: {},
			bezeichnungDatensatz: config.bezeichnungDatensatz,
			remove: async () => await KursWerteListe.rejectSave(),
			create: async () => await KursWerteListe.rejectSave(),
		});
		this._attr = config.attr;
	}

	/**
	 * Bestimmt die Änderung für einen Kurs.
	 *
	 * @param kurs   der Kurs
	 *
	 * @returns das Attribut mit den neuen Werten oder ein leeres Objekt, wenn sich bei dem Kurs nichts ändert
	 */
	public getPatch(kurs: KursDaten): Partial<KursDaten> {
		const before = [...kurs[this._attr]];
		const added = this.rows.filter(row => (this.getPendingType(row.idKatalog) === "add") && !before.includes(row.idKatalog)).map(row => row.idKatalog);
		const remaining = before.filter(wert => this.getPendingType(wert) !== "remove");
		if ((added.length === 0) && (remaining.length === before.length)) {
			return {};
		}
		const werte: List<number> = ArrayList.of(...remaining, ...added);
		return { [this._attr]: werte };
	}

}
