import type { SchuelerSchulbesuchMerkmal } from "@core/asd/data/schueler/SchuelerSchulbesuchMerkmal";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";

import { api } from "~/router/Api";

import type { SchuelerSchulbesuchState } from "./SchuelerSchulbesuchState";

/**
 * Die Operationen für die Merkmale in den Schulbesuchsdaten eines Lehrers
 */
export class SchuelerSchulbesuchMerkmaleOperationen {

	private readonly _schulbesuch: SchuelerSchulbesuchState;

	/**
	 * Erzeugt die Operationen für die Merkmale.
	 *
	 * @param schulbesuch   der State mit den Schulbesuchsdaten
	 */
	public constructor(schulbesuch: SchuelerSchulbesuchState) {
		this._schulbesuch = schulbesuch;
	}

	/**
	 * Fügt ein Merkmal hinzu.
	 *
	 * @param eintrag   die Daten des Merkmals
	 */
	public async add(eintrag: Partial<SchuelerSchulbesuchMerkmal>): Promise<void> {
		if (!this._schulbesuch.hasDaten) {
			throw new DeveloperNotificationException("Merkmale können nur hinzugefügt werden, wenn gültige Schulbesuchsdaten geladen sind.");
		}
		const result = await api.server.addSchuelerMerkmal(eintrag, api.schema);
		this._schulbesuch.manager.addMerkmal(result);
		this._schulbesuch.commit();
	}

	/**
	 * Entfernt Merkmale.
	 *
	 * @param eintraege   die zu entfernenden Merkmale
	 */
	public async remove(eintraege: Iterable<SchuelerSchulbesuchMerkmal>): Promise<void> {
		if (!this._schulbesuch.hasDaten) {
			throw new DeveloperNotificationException("Merkmale können nur entfernt werden, wenn gültige Schulbesuchsdaten geladen sind.");
		}
		const ids: List<number> = new ArrayList();
		for (const eintrag of eintraege) {
			ids.add(eintrag.id);
		}
		await api.server.deleteSchuelerMerkmale(ids, api.schema);
		for (const id of ids) {
			this._schulbesuch.manager.deleteMerkmal(id);
		}
		this._schulbesuch.commit();
	}

	/**
	 * Passt ein Merkmal an.
	 *
	 * @param eintrag   das Merkmal
	 * @param patch     die Änderungen
	 *
	 * @returns true
	 */
	public async patch(eintrag: SchuelerSchulbesuchMerkmal, patch: Partial<SchuelerSchulbesuchMerkmal>): Promise<boolean> {
		if (!this._schulbesuch.hasDaten) {
			throw new DeveloperNotificationException("Beim Aufruf der Patch-Methode sind keine gültigen Daten geladen.");
		}
		await api.server.patchSchuelerMerkmal(eintrag, api.schema, eintrag.id);
		this._schulbesuch.manager.patchMerkmalById(eintrag.id, eintrag);
		this._schulbesuch.commit();
		return true;
	}

}
