import type { ShallowRef } from "vue";
import { shallowRef } from "vue";

import type { KursDaten } from "@core/asd/data/kurse/KursDaten";
import { ArrayList } from "@core/java/util/ArrayList";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { api } from "~/router/Api";

/** Die Attribute eines Kurses, deren Änderung der Server auch in die Leistungsdaten der Schüler übernimmt */
type KursFolgeaenderungAttribut = "idFach" | "kursartAllg" | "idLehrer" | "schulnummer";

/** Die Angaben zu den Folgeänderungen, die das Modal anzeigt */
export interface KursFolgeaenderungenInfo {

	/** Die Bezeichnungen der Attribute, die in die Leistungsdaten übernommen werden */
	attribute: string[];

	/** Die Anzahl der Kurse mit Schülern, die geändert werden */
	countKurse: number;

	/** Die Anzahl der Schüler in diesen Kursen */
	countSchueler: number;

	/** Gibt an, ob sich die Kursart ändert und damit ggf. auch das Abiturfach */
	isKursartChanged: boolean;

	/** Die Namen der Schüler, die das neue Fach danach mehrfach haben */
	schuelerDoppeltesFach: string[];

}

/**
 * Die Abfrage, ob eine Änderung an Kursen durchgeführt werden soll, die der Server auch in die Leistungsdaten der Schüler
 * übernimmt. Sie verbindet das Speichern (das auf die Antwort wartet) mit dem Modal (das die Antwort vom Benutzer einholt).
 */
export class KursFolgeaenderungenQuery {

	/** Die Bezeichnungen der Attribute, die der Server in die Leistungsdaten übernimmt */
	private static readonly ATTRIBUTE: { attr: KursFolgeaenderungAttribut, bezeichnung: string }[] = [
		{ attr: "idFach", bezeichnung: "Fach" }, { attr: "kursartAllg", bezeichnung: "Kursart" }, { attr: "idLehrer", bezeichnung: "Lehrkraft" },
		{ attr: "schulnummer", bezeichnung: "Schulnummer" },
	];

	/** Die Angaben der offenen Abfrage oder null, wenn keine Abfrage offen ist */
	private readonly _info: ShallowRef<KursFolgeaenderungenInfo | null> = shallowRef(null);

	/** Löst die Promise der offenen Abfrage auf */
	private _reply: ((isConfirmed: boolean) => void) | null = null;

	/** Die Nummer der letzten Abfrage, damit eine beim Laden bereits beantwortete Abfrage nicht mehr geöffnet wird */
	private _number = 0;

	/** Bestimmt, ob sich ein Attribut des Kurses durch den Patch ändert */
	private static isChanged(kurs: KursDaten, patch: Partial<KursDaten>, attr: KursFolgeaenderungAttribut): boolean {
		return (patch[attr] !== undefined) && (patch[attr] !== kurs[attr]);
	}

	/** Bestimmt die Namen der Schüler, die das neue Fach nach der Änderung der Kurse mehrfach haben */
	private static async loadSchuelerDoppeltesFach(kurse: KursDaten[], patch: Partial<KursDaten>): Promise<string[]> {
		const ids = kurse.filter(kurs => KursFolgeaenderungenQuery.isChanged(kurs, patch, "idFach")).map(kurs => kurs.id);
		const idFach = patch.idFach;
		if ((idFach === undefined) || (ids.length === 0)) {
			return [];
		}
		const schueler = await useApiStatusState().call(async () => await api.server.getKurseSchuelerMitDoppeltemFach(ArrayList.of(...ids), api.schema, idFach));
		return [...schueler].map(s => `${s.nachname}, ${s.vorname}`);
	}

	/**
	 * Gibt die Angaben der offenen Abfrage zurück.
	 *
	 * @returns die Angaben oder null, wenn keine Abfrage offen ist
	 */
	public get info(): KursFolgeaenderungenInfo | null {
		return this._info.value;
	}

	/**
	 * Fragt den Benutzer, ob die Änderung durchgeführt werden soll. Ändert sich dadurch bei keinem Kurs mit Schülern ein
	 * Attribut, das in die Leistungsdaten übernommen wird, so ist keine Abfrage nötig. Eine bereits offene Abfrage wird
	 * abgebrochen, damit nie zwei Abfragen gleichzeitig auf eine Antwort warten.
	 *
	 * @param kurse   die Kurse mit den bisherigen Werten
	 * @param patch   die Änderungen, die für alle Kurse gelten
	 *
	 * @returns true, wenn die Änderung durchgeführt werden soll
	 */
	public async confirm(kurse: Iterable<KursDaten>, patch: Partial<KursDaten>): Promise<boolean> {
		this.reply(false);
		const attribute = KursFolgeaenderungenQuery.ATTRIBUTE;
		const affected = [...kurse].filter(kurs => !kurs.schueler.isEmpty() && attribute.some(({ attr }) => KursFolgeaenderungenQuery.isChanged(kurs, patch, attr)));
		if (affected.length === 0) {
			return true;
		}
		const number = this._number;
		const schuelerDoppeltesFach = await KursFolgeaenderungenQuery.loadSchuelerDoppeltesFach(affected, patch);
		if (number !== this._number) {
			return false;
		}
		const info = {
			attribute: attribute.filter(({ attr }) => affected.some(kurs => KursFolgeaenderungenQuery.isChanged(kurs, patch, attr))).map(({ bezeichnung }) => bezeichnung),
			countKurse: affected.length,
			countSchueler: new Set(affected.flatMap(kurs => [...kurs.schueler].map(schueler => schueler.id))).size,
			isKursartChanged: affected.some(kurs => KursFolgeaenderungenQuery.isChanged(kurs, patch, "kursartAllg")),
			schuelerDoppeltesFach,
		};
		return await new Promise<boolean>(resolve => {
			this._reply = resolve;
			this._info.value = info;
		});
	}

	/**
	 * Beantwortet die Abfrage und schließt sie. Werden noch Daten für sie geladen, so wird sie abgebrochen.
	 *
	 * @param isConfirmed   true, wenn die Änderung durchgeführt werden soll
	 */
	public reply(isConfirmed: boolean): void {
		const resolve = this._reply;
		this._number++;
		this._reply = null;
		this._info.value = null;
		resolve?.(isConfirmed);
	}

}
