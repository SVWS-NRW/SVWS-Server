import type { Sprachpruefung } from "@core/asd/data/schueler/Sprachpruefung";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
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
			await api.server.patchSchuelerSprachpruefung(data, api.schema, idSchueler, id);
			this.applyPatch(id, data);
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
	 * Entfernt die Sprachprüfung des Schülers.
	 *
	 * @param data   die Sprachprüfung
	 *
	 * @returns die entfernte Sprachprüfung
	 *
	 * @throws DeveloperNotificationException   wenn die Sprachprüfung nicht existiert
	 */
	public async remove(data: Sprachpruefung): Promise<Sprachpruefung> {
		const pruefung = this.getPruefung(data.id);
		if (pruefung === null) {
			throw new DeveloperNotificationException("Die zu löschende Sprachpruefung existiert nicht.");
		}
		const idSchueler = this.getIdSchueler();
		return await useApiStatusState().call(async () => {
			const result = await api.server.deleteSchuelerSprachpruefung(api.schema, idSchueler, pruefung.id);
			this.applyRemove([pruefung.id]);
			return result;
		});
	}

}
