import type { ShallowRef } from "vue";
import { shallowRef } from "vue";

import type { KlassenDaten } from "@core/asd/data/klassen/KlassenDaten";

/** Die Attribute einer Klasse, deren Änderung der Server auch in die Lernabschnitte der Schüler übernimmt */
type KlassenFolgeaenderungAttribut = "idJahrgang" | "idSchulgliederung" | "idFachklasse" | "idKlassenart" | "idAllgemeinbildendOrganisationsform"
	| "idBerufsbildendOrganisationsform" | "idWeiterbildungOrganisationsform" | "istReformpaedagogik" | "pruefungsordnung";

/** Die Angaben zu den Folgeänderungen, die das Modal anzeigt */
export interface KlassenFolgeaenderungenInfo {

	/** Die Bezeichnungen der Attribute, die in die Lernabschnitte übernommen werden */
	attribute: string[];

	/** Die Anzahl der Klassen mit Schülern, die geändert werden */
	countKlassen: number;

	/** Die Anzahl der Schüler in diesen Klassen */
	countSchueler: number;

}

/**
 * Die Abfrage, ob eine Änderung an Klassen durchgeführt werden soll, die der Server auch in die Lernabschnitte der Schüler
 * übernimmt. Sie verbindet das Speichern (das auf die Antwort wartet) mit dem Modal (das die Antwort vom Benutzer einholt).
 */
export class KlassenFolgeaenderungenQuery {

	/** Die Bezeichnungen der Attribute, die der Server in die Lernabschnitte übernimmt */
	private static readonly ATTRIBUTE: { attr: KlassenFolgeaenderungAttribut, bezeichnung: string }[] = [
		{ attr: "idJahrgang", bezeichnung: "Jahrgang" }, { attr: "idSchulgliederung", bezeichnung: "Schulgliederung" }, { attr: "idFachklasse", bezeichnung: "Fachklasse" },
		{ attr: "idKlassenart", bezeichnung: "Klassenart" }, { attr: "idAllgemeinbildendOrganisationsform", bezeichnung: "Organisationsform" },
		{ attr: "idBerufsbildendOrganisationsform", bezeichnung: "Organisationsform" }, { attr: "idWeiterbildungOrganisationsform", bezeichnung: "Organisationsform" },
		{ attr: "istReformpaedagogik", bezeichnung: "Reformpädagogik" }, { attr: "pruefungsordnung", bezeichnung: "Prüfungsordnung" },
	];

	/** Die Angaben der offenen Abfrage oder null, wenn keine Abfrage offen ist */
	private readonly _info: ShallowRef<KlassenFolgeaenderungenInfo | null> = shallowRef(null);

	/** Löst die Promise der offenen Abfrage auf */
	private _reply: ((isConfirmed: boolean) => void) | null = null;

	/** Bestimmt, ob sich ein Attribut der Klasse durch den Patch ändert und übernommen wird. In einer jahrgangsübergreifenden Klasse behalten die Schüler ihren Jahrgang */
	private static isChanged(klasse: KlassenDaten, patch: Partial<KlassenDaten>, attr: KlassenFolgeaenderungAttribut): boolean {
		return (patch[attr] !== undefined) && (patch[attr] !== klasse[attr]) && ((attr !== "idJahrgang") || (patch.idJahrgang !== null));
	}

	/**
	 * Gibt die Angaben der offenen Abfrage zurück.
	 *
	 * @returns die Angaben oder null, wenn keine Abfrage offen ist
	 */
	public get info(): KlassenFolgeaenderungenInfo | null {
		return this._info.value;
	}

	/**
	 * Fragt den Benutzer, ob die Änderung durchgeführt werden soll. Ändert sich dadurch bei keiner Klasse mit Schülern ein
	 * Attribut, das in die Lernabschnitte übernommen wird, so ist keine Abfrage nötig. Eine bereits offene Abfrage wird
	 * abgebrochen, damit nie zwei Abfragen gleichzeitig auf eine Antwort warten.
	 *
	 * @param klassen   die Klassen mit den bisherigen Werten
	 * @param patch     die Änderungen, die für alle Klassen gelten
	 *
	 * @returns true, wenn die Änderung durchgeführt werden soll
	 */
	public async confirm(klassen: Iterable<KlassenDaten>, patch: Partial<KlassenDaten>): Promise<boolean> {
		this.reply(false);
		const attribute = KlassenFolgeaenderungenQuery.ATTRIBUTE;
		const affected = [...klassen].filter(klasse => !klasse.schueler.isEmpty() && attribute.some(({ attr }) => KlassenFolgeaenderungenQuery.isChanged(klasse, patch, attr)));
		if (affected.length === 0) {
			return true;
		}
		return await new Promise<boolean>(resolve => {
			this._reply = resolve;
			this._info.value = {
				attribute: attribute.filter(({ attr }) => affected.some(klasse => KlassenFolgeaenderungenQuery.isChanged(klasse, patch, attr))).map(({ bezeichnung }) => bezeichnung),
				countKlassen: affected.length,
				countSchueler: new Set(affected.flatMap(klasse => [...klasse.schueler].map(schueler => schueler.id))).size,
			};
		});
	}

	/**
	 * Beantwortet die offene Abfrage und schließt sie.
	 *
	 * @param isConfirmed   true, wenn die Änderung durchgeführt werden soll
	 */
	public reply(isConfirmed: boolean): void {
		const resolve = this._reply;
		this._reply = null;
		this._info.value = null;
		resolve?.(isConfirmed);
	}

}
