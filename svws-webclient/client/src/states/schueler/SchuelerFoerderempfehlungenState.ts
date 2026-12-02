import type { SchuelerFoerderempfehlung } from "@core/asd/data/schueler/SchuelerFoerderempfehlung";
import type { List } from "@core/java/util/List";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Der State für die Förderempfehlungen eines Lernabschnitts. Die Förderempfehlungen gehören zu dem ausgewählten Lernabschnitt
 * (siehe {@link SchuelerLernabschnitteState}) und werden nur geladen, solange die zugehörige Ansicht aktiv ist.
 */
export class SchuelerFoerderempfehlungenState extends GenericDetailListStateImpl<SchuelerFoerderempfehlung, string> {

	/** Die Funktion, welche die ID des ausgewählten Lernabschnitts liefert */
	private readonly _idLernabschnitt: () => number;

	/**
	 * Erzeugt einen neuen State für die Förderempfehlungen.
	 *
	 * @param idLernabschnitt   die Funktion, welche die ID des ausgewählten Lernabschnitts liefert
	 */
	public constructor(idLernabschnitt: () => number) {
		super(foerderempfehlung => foerderempfehlung.guid ?? "");
		this._idLernabschnitt = idLernabschnitt;
	}

	protected async loadEntries(idLernabschnitt: number): Promise<List<SchuelerFoerderempfehlung>> {
		return await api.server.getFoerderempfehlungenByIdLernabschnittsdaten(api.schema, idLernabschnitt);
	}

	/**
	 * Fügt dem ausgewählten Lernabschnitt eine Förderempfehlung hinzu.
	 *
	 * @param eintrag   die Daten der Förderempfehlung
	 */
	public add = async (eintrag: Partial<SchuelerFoerderempfehlung>): Promise<void> => {
		eintrag.idLernabschnitt = this._idLernabschnitt();
		this.applyAdd(await api.server.addFoerderempfehlung(eintrag, api.schema));
	};

	/**
	 * Passt die Förderempfehlung mit der GUID an.
	 *
	 * @param patch   die Änderungen
	 * @param guid    die GUID der Förderempfehlung
	 *
	 * @returns true
	 */
	public patch = async (patch: Partial<SchuelerFoerderempfehlung>, guid: string): Promise<boolean> => {
		const patched = await api.server.patchFoerderempfehlung(patch, api.schema, guid);
		this.applyPatch(guid, patched);
		return true;
	};

	/**
	 * Entfernt die Förderempfehlungen mit den GUIDs. Aus der Liste werden nur die Förderempfehlungen entfernt, die der Server
	 * erfolgreich gelöscht hat. Die Zuordnung erfolgt über die ID der Antworten.
	 *
	 * @param guids   die GUIDs der Förderempfehlungen
	 */
	public remove = async (guids: List<string>): Promise<void> => {
		const responses = await api.server.deleteFoerderempfehlungen(guids, api.schema);
		const deletedGuids = new Set<string>();
		for (const response of responses) {
			if (response.success && (response.id !== null)) {
				deletedGuids.add(response.id);
			}
		}
		this.applyRemove(deletedGuids);
	};

}
