import type { BetriebeAnsprechpartner } from "@core/core/data/schule/BetriebeAnsprechpartner";
import type { List } from "@core/java/util/List";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die Ansprechpartner aller Betriebe der Schule. Sie werden zusammen mit den Betrieben des Schülers geladen, damit
 * die Ansicht immer den aktuellen Stand anzeigt.
 */
export class SchuelerBetriebeAnsprechpartnerListState extends GenericDetailListStateImpl<BetriebeAnsprechpartner> {

	/**
	 * Erzeugt einen neuen State für die Ansprechpartner der Betriebe.
	 */
	public constructor() {
		super(ansprechpartner => ansprechpartner.id);
	}

	protected async loadEntries(_idSchueler: number): Promise<List<BetriebeAnsprechpartner>> {
		return await api.server.getBetriebAnsprechpartner(api.schema);
	}

	/**
	 * Gibt den Ansprechpartner mit der ID zurück.
	 *
	 * @param id   die ID des Ansprechpartners
	 *
	 * @returns der Ansprechpartner oder null, wenn es keinen mit der ID gibt
	 */
	public get(id: number): BetriebeAnsprechpartner | null {
		for (const ansprechpartner of this.entries) {
			if (ansprechpartner.id === id) {
				return ansprechpartner;
			}
		}
		return null;
	}

}
