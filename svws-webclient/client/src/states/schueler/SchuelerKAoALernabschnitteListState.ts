import type { SchuelerLernabschnittListeEintrag } from "@core/core/data/schueler/SchuelerLernabschnittListeEintrag";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import type { List } from "@core/java/util/List";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die Lernabschnitte des ausgewählten Schülers, aus denen sich die Schuljahresabschnitte und Jahrgänge für die
 * KAoA-Daten ergeben.
 */
export class SchuelerKAoALernabschnitteListState extends GenericDetailListStateImpl<SchuelerLernabschnittListeEintrag> {

	/**
	 * Erzeugt einen neuen State für die Lernabschnitte.
	 */
	public constructor() {
		super(lernabschnitt => lernabschnitt.id);
	}

	protected async loadEntries(idSchueler: number): Promise<List<SchuelerLernabschnittListeEintrag>> {
		try {
			return await api.server.getSchuelerLernabschnittsliste(api.schema, idSchueler);
		} catch {
			throw new DeveloperNotificationException("Die KAoA-Daten konnten nicht eingeholt werden, sind für diesen Schüler KAoA-Daten möglich?");
		}
	}

}
