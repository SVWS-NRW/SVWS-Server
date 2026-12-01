import type { SchuelerSchulbesuchSchule } from "@core/asd/data/schueler/SchuelerSchulbesuchSchule";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import { api } from "~/router/Api";

import type { SchuelerSchulbesuchState } from "./SchuelerSchulbesuchState";


/**
 * Die Operationen für die Schulen in den Schulbesuchsdaten eines Schülers
 */
export class SchuelerSchulbesuchSchulenOperationen {

	private readonly _schulbesuch: SchuelerSchulbesuchState;

	/**
	 * Erzeugt die Operationen für die Schulen.
	 *
	 * @param schulbesuch   der State mit den Schulbesuchsdaten
	 */
	public constructor(schulbesuch: SchuelerSchulbesuchState) {
		this._schulbesuch = schulbesuch;
	}

	/**
	 * Fügt eine Schule hinzu.
	 *
	 * @param eintrag   die Daten der Schule
	 */
	public async add(eintrag: Partial<SchuelerSchulbesuchSchule>): Promise<void> {
		if (!this._schulbesuch.hasDaten) {
			throw new DeveloperNotificationException("Schulen können nur hinzugefügt werden, wenn gültige Schulbesuchsdaten geladen sind.");
		}
		const result = await api.server.addBisherigeSchule(eintrag, api.schema);
		this._schulbesuch.datenOrException().bisherBesuchteSchulen.add(result);
		this._schulbesuch.commit();
	}

	/**
	 * Entfernt Schulen.
	 *
	 * @param eintraege   die zu entfernenden Schulen
	 */
	public async remove(eintraege: Iterable<SchuelerSchulbesuchSchule>): Promise<void> {
		if (!this._schulbesuch.hasDaten) {
			throw new DeveloperNotificationException("Schulen können nur entfernt werden, wenn gültige Schulbesuchsdaten geladen sind.");
		}
		const ids: List<number> = new ArrayList();
		for (const eintrag of eintraege) {
			ids.add(eintrag.id);
		}
		await api.server.deleteBisherigeSchulen(ids, api.schema);
		const liste = this._schulbesuch.datenOrException().bisherBesuchteSchulen;
		for (let i = liste.size() - 1; i >= 0; i--) {
			if (ids.contains(liste.get(i).id)) {
				liste.removeElementAt(i);
			}
		}
		this._schulbesuch.commit();
	}

	/**
	 * Passt eine Schule an.
	 *
	 * @param id      die ID der Schule
	 * @param patch   die Änderungen
	 *
	 * @returns true
	 */
	public async patch(id: number, patch: Partial<SchuelerSchulbesuchSchule>): Promise<boolean> {
		if (!this._schulbesuch.hasDaten) {
			throw new DeveloperNotificationException("Beim Aufruf der Patch-Methode sind keine gültigen Daten geladen.");
		}
		await api.server.patchBisherigeSchule(patch, api.schema, id);
		for (const eintrag of this._schulbesuch.datenOrException().bisherBesuchteSchulen) {
			if (eintrag.id === id) {
				Object.assign(eintrag, patch);
			}
		}
		this._schulbesuch.commit();
		return true;
	}

}

