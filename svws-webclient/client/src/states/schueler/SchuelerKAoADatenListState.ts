import type { SchuelerKAoADaten } from "@core/core/data/schueler/SchuelerKAoADaten";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import type { List } from "@core/java/util/List";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die KAoA-Daten des ausgewählten Schülers.
 */
export class SchuelerKAoADatenListState extends GenericDetailListStateImpl<SchuelerKAoADaten> {

	/** Die Funktion, welche die ID des Schülers liefert, zu dem die KAoA-Daten geladen sind */
	private readonly getIdSchueler: () => number;

	/**
	 * Erzeugt einen neuen State für die KAoA-Daten.
	 *
	 * @param getIdSchueler   die Funktion, welche die ID des Schülers liefert, zu dem die KAoA-Daten geladen sind
	 */
	public constructor(getIdSchueler: () => number) {
		super(kaoa => kaoa.id);
		this.getIdSchueler = getIdSchueler;
	}

	protected async loadEntries(idSchueler: number): Promise<List<SchuelerKAoADaten>> {
		try {
			return await api.server.getKAoAdaten(api.schema, idSchueler);
		} catch {
			throw new DeveloperNotificationException("Die KAoA-Daten konnten nicht eingeholt werden, sind für diesen Schüler KAoA-Daten möglich?");
		}
	}

	/**
	 * Legt einen neuen KAoA-Eintrag beim Schüler an und hängt ihn an die Liste an.
	 *
	 * @param data   die Daten des neuen Eintrags
	 */
	public async add(data: Partial<SchuelerKAoADaten>): Promise<void> {
		const result = await api.server.addKAoAdaten(data, api.schema, this.getIdSchueler());
		this.applyAdd(result);
	}

	/**
	 * Ändert den KAoA-Eintrag des Schülers und übernimmt den vom Server zurückgegebenen Eintrag.
	 *
	 * @param data          die Änderungen
	 * @param idKaoaEntry   die ID des KAoA-Eintrags
	 *
	 * @returns true bei Erfolg
	 */
	public async patch(data: Partial<SchuelerKAoADaten>, idKaoaEntry: number): Promise<boolean> {
		const result = await api.server.patchKAoADaten(data, api.schema, this.getIdSchueler(), idKaoaEntry);
		this.applyPatch(idKaoaEntry, result);
		return true;
	}

	/**
	 * Entfernt den KAoA-Eintrag des Schülers.
	 *
	 * @param idKaoaEntry   die ID des KAoA-Eintrags
	 */
	public async remove(idKaoaEntry: number): Promise<void> {
		await api.server.deleteKAoAdaten(api.schema, this.getIdSchueler(), idKaoaEntry);
		this.applyRemove([idKaoaEntry]);
	}

}
