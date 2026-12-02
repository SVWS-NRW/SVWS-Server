import type { SchuelerBetrieb } from "@core/asd/data/schueler/SchuelerBetrieb";
import type { List } from "@core/java/util/List";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die Betriebe des ausgewählten Schülers.
 */
export class SchuelerBetriebeListState extends GenericDetailListStateImpl<SchuelerBetrieb> {

	/**
	 * Erzeugt einen neuen State für die Betriebe des Schülers.
	 */
	public constructor() {
		super(betrieb => betrieb.id);
	}

	protected async loadEntries(idSchueler: number): Promise<List<SchuelerBetrieb>> {
		return await api.server.getSchuelerBetriebe(api.schema, idSchueler);
	}

	/**
	 * Legt einen neuen Betrieb beim Schüler an und hängt ihn an die Liste an.
	 *
	 * @param data   die Daten des neuen Betriebes, einschließlich der ID des Schülers
	 *
	 * @returns der neu angelegte Betrieb
	 */
	public async add(data: Partial<SchuelerBetrieb>): Promise<SchuelerBetrieb> {
		const result = await api.server.addSchuelerBetrieb(data, api.schema);
		this.applyAdd(result);
		return result;
	}

	/**
	 * Ändert den Betrieb des Schülers.
	 *
	 * @param idSchuelerBetrieb   die ID des Betriebes beim Schüler
	 * @param data                die Änderungen
	 *
	 * @returns true bei Erfolg
	 */
	public async patch(idSchuelerBetrieb: number, data: Partial<SchuelerBetrieb>): Promise<boolean> {
		await api.server.patchSchuelerBetrieb(data, api.schema, idSchuelerBetrieb);
		this.applyPatch(idSchuelerBetrieb, data);
		return true;
	}

	/**
	 * Entfernt die Betriebe des Schülers.
	 *
	 * @param idsSchuelerBetriebe   die IDs der Betriebe beim Schüler
	 *
	 * @returns true bei Erfolg
	 */
	public async remove(idsSchuelerBetriebe: List<number>): Promise<boolean> {
		await api.server.deleteSchuelerBetriebe(idsSchuelerBetriebe, api.schema);
		this.applyRemove(idsSchuelerBetriebe);
		return true;
	}

}
