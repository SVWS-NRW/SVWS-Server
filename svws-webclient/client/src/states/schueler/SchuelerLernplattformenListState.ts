import type { SchuelerLernplattform } from "@core/core/data/schueler/SchuelerLernplattform";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die Lernplattformen des ausgewählten Schülers, je Lernplattform ein Eintrag.
 */
export class SchuelerLernplattformenListState extends GenericDetailListStateImpl<SchuelerLernplattform> {

	/** Die Funktion, welche die ID des Schülers liefert, zu dem die Lernplattformen geladen sind */
	private readonly getIdSchueler: () => number;

	/**
	 * Erzeugt einen neuen State für die Lernplattformen.
	 *
	 * @param getIdSchueler   die Funktion, welche die ID des Schülers liefert, zu dem die Lernplattformen geladen sind
	 */
	public constructor(getIdSchueler: () => number) {
		super(lernplattform => lernplattform.idLernplattform);
		this.getIdSchueler = getIdSchueler;
	}

	protected async loadEntries(idSchueler: number): Promise<List<SchuelerLernplattform>> {
		return await api.server.getSchuelerLernplattformen(api.schema, idSchueler);
	}

	/**
	 * Ändert die Daten des Schülers zu der Lernplattform.
	 *
	 * @param data              die Änderungen
	 * @param idLernplattform   die ID der Lernplattform
	 *
	 * @returns true bei Erfolg
	 */
	public async patch(data: Partial<SchuelerLernplattform>, idLernplattform: number): Promise<boolean> {
		const idSchueler = this.getIdSchueler();
		await useApiStatusState().call(async () => {
			await api.server.patchSchuelerLernplattform(data, api.schema, idSchueler, idLernplattform);
			this.applyPatch(idLernplattform, data);
		});
		return true;
	}

}
