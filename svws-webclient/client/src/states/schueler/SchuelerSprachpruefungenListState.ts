import type { Sprachpruefung } from "@core/asd/data/schueler/Sprachpruefung";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die Sprachprüfungen (herkunftssprachlicher Unterricht und Feststellungsprüfungen) des ausgewählten Schülers.
 */
export class SchuelerSprachpruefungenListState extends GenericDetailListStateImpl<Sprachpruefung> {

	/** Die Funktion, welche die ID des Schülers liefert, zu dem die Sprachprüfungen geladen sind */
	private readonly getIdSchueler: () => number;

	/**
	 * Erzeugt einen neuen State für die Sprachprüfungen.
	 *
	 * @param getIdSchueler   die Funktion, welche die ID des Schülers liefert, zu dem die Sprachprüfungen geladen sind
	 */
	public constructor(getIdSchueler: () => number) {
		super(pruefung => pruefung.id);
		this.getIdSchueler = getIdSchueler;
	}

	protected async loadEntries(idSchueler: number): Promise<List<Sprachpruefung>> {
		return await api.server.getSchuelerSprachpruefungen(api.schema, idSchueler);
	}

	/**
	 * Gibt die Sprachprüfung zu der ID zurück.
	 *
	 * @param id   die ID der Sprachprüfung
	 *
	 * @returns die Sprachprüfung oder null
	 */
	private getPruefung(id: number | undefined): Sprachpruefung | null {
		for (const p of this.entries) {
			if (p.id === id) {
				return p;
			}
		}
		return null;
	}

	/**
	 * Ändert die Sprachprüfung. Existiert sie nicht, so geschieht nichts.
	 *
	 * @param data   die Änderungen
	 * @param id     die ID der Sprachprüfung
	 */
	public async patch(data: Partial<Sprachpruefung>, id: number): Promise<void> {
		if (this.getPruefung(id) === null) {
			return;
		}
		const idSchueler = this.getIdSchueler();
		await useApiStatusState().call(async () => {
			const aktualisiert = await api.server.patchSchuelerSprachpruefung(data, api.schema, idSchueler, id);
			this.applyPatch(id, aktualisiert);
		});
	}

	/**
	 * Fügt dem Schüler eine Sprachprüfung hinzu.
	 *
	 * @param data   die Daten der Sprachprüfung
	 *
	 * @returns die neue Sprachprüfung
	 */
	public async add(data: Partial<Sprachpruefung>): Promise<Sprachpruefung | null> {
		const idSchueler = this.getIdSchueler();
		return await useApiStatusState().call(async () => {
			const pruefung = await api.server.addSchuelerSprachpruefung(data, api.schema, idSchueler);
			this.applyAdd(pruefung);
			return pruefung;
		});
	}

	/**
	 * Entfernt die Sprachprüfungen des Schülers mit einem Aufruf. Aus der Liste entfernt werden nur die Sprachprüfungen,
	 * die der Server gelöscht hat. Die Antworten werden über die ID zugeordnet.
	 *
	 * @param pruefungen   die zu entfernenden Sprachprüfungen
	 */
	public async remove(pruefungen: Sprachpruefung[]): Promise<void> {
		if (pruefungen.length === 0) {
			return;
		}
		const ids = new ArrayList<number>();
		for (const pruefung of pruefungen) {
			ids.add(pruefung.id);
		}
		await useApiStatusState().call(async () => {
			const responses = await api.server.deleteSchuelerSprachpruefungen(ids, api.schema);
			const geloeschteIDs: number[] = [];
			for (const response of responses) {
				if (response.success && (response.id !== null)) {
					geloeschteIDs.push(response.id);
				}
			}
			this.applyRemove(geloeschteIDs);
		});
	}

}
