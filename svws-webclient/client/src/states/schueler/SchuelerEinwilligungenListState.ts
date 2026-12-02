import type { SchuelerEinwilligung } from "@core/core/data/schueler/SchuelerEinwilligung";
import type { List } from "@core/java/util/List";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die Einwilligungen des ausgewählten Schülers, je Einwilligungsart ein Eintrag.
 */
export class SchuelerEinwilligungenListState extends GenericDetailListStateImpl<SchuelerEinwilligung> {

	/** Die Funktion, welche die ID des Schülers liefert, zu dem die Einwilligungen geladen sind */
	private readonly getIdSchueler: () => number;

	/**
	 * Erzeugt einen neuen State für die Einwilligungen.
	 *
	 * @param getIdSchueler   die Funktion, welche die ID des Schülers liefert, zu dem die Einwilligungen geladen sind
	 */
	public constructor(getIdSchueler: () => number) {
		super(einwilligung => einwilligung.idEinwilligungsart);
		this.getIdSchueler = getIdSchueler;
	}

	protected async loadEntries(idSchueler: number): Promise<List<SchuelerEinwilligung>> {
		return await api.server.getSchuelerEinwilligungen(api.schema, idSchueler);
	}

	/**
	 * Ändert die Einwilligung des Schülers zu der Einwilligungsart.
	 *
	 * @param data                 die Änderungen
	 * @param idEinwilligungsart   die ID der Einwilligungsart
	 *
	 * @returns true bei Erfolg
	 */
	public async patch(data: Partial<SchuelerEinwilligung>, idEinwilligungsart: number): Promise<boolean> {
		await api.server.patchSchuelerEinwilligung(data, api.schema, this.getIdSchueler(), idEinwilligungsart);
		this.applyPatch(idEinwilligungsart, data);
		return true;
	}

}
