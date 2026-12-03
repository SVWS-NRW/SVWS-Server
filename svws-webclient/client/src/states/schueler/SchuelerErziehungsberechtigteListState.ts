import type { ErzieherStammdaten } from "@core/core/data/erzieher/ErzieherStammdaten";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die Erziehungsberechtigten des ausgewählten Schülers. Nach jeder Änderung wird die Liste vom Server neu geladen, da
 * der Server die Positionen der Erziehungsberechtigten vergibt.
 */
export class SchuelerErziehungsberechtigteListState extends GenericDetailListStateImpl<ErzieherStammdaten> {

	/** Die Funktion, welche die ID des Schülers liefert, zu dem die Erziehungsberechtigten geladen sind */
	private readonly getIdSchueler: () => number;

	/**
	 * Erzeugt einen neuen State für die Erziehungsberechtigten.
	 *
	 * @param getIdSchueler   die Funktion, welche die ID des Schülers liefert, zu dem die Erziehungsberechtigten geladen sind
	 */
	public constructor(getIdSchueler: () => number) {
		super(erzieher => erzieher.id);
		this.getIdSchueler = getIdSchueler;
	}

	protected async loadEntries(idSchueler: number): Promise<List<ErzieherStammdaten>> {
		return await api.server.getSchuelerErzieher(api.schema, idSchueler);
	}

	/**
	 * Ändert die Daten des Erziehungsberechtigten und lädt die Liste neu.
	 *
	 * @param data   die Änderungen
	 * @param id     die ID des Erziehungsberechtigten
	 *
	 * @returns true bei Erfolg
	 */
	public async patchErzieher(data: Partial<ErzieherStammdaten>, id: number): Promise<boolean> {
		const idSchueler = this.getIdSchueler();
		await api.server.patchErzieherStammdaten(data, api.schema, id);
		await this.load(idSchueler);
		return true;
	}

	/**
	 * Ändert die Daten der zweiten Person zu dem Erziehungsberechtigten und lädt die Liste neu.
	 *
	 * @param data   die Änderungen
	 * @param id     die ID des Erziehungsberechtigten
	 * @param pos    die Position der Person beim Erziehungsberechtigten
	 *
	 * @returns true bei Erfolg
	 */
	public async patchErzieherAnPosition(data: Partial<ErzieherStammdaten>, id: number, pos: number): Promise<boolean> {
		const idSchueler = this.getIdSchueler();
		await api.server.patchErzieherStammdatenZweitePosition(data, api.schema, id, pos);
		await this.load(idSchueler);
		return true;
	}

	/**
	 * Fügt dem Schüler einen Erziehungsberechtigten an der Position hinzu und lädt die Liste neu.
	 *
	 * @param data   die Daten des Erziehungsberechtigten
	 * @param pos    die Position
	 *
	 * @returns der neue Erziehungsberechtigte
	 */
	public async addErzieher(data: Partial<ErzieherStammdaten>, pos: number): Promise<ErzieherStammdaten> {
		const idSchueler = this.getIdSchueler();
		const neu = await api.server.addSchuelerErzieher(data, api.schema, idSchueler, pos);
		await this.load(idSchueler);
		return neu;
	}

	/**
	 * Entfernt die Erziehungsberechtigten und lädt die Liste neu.
	 *
	 * @param ids   die IDs der Erziehungsberechtigten
	 *
	 * @returns true bei Erfolg
	 */
	public async deleteErzieher(ids: List<number>): Promise<boolean> {
		const idSchueler = this.getIdSchueler();
		await useApiStatusState().call(async () => {
			await api.server.deleteErzieherStammdaten(ids, api.schema);
			await this.load(idSchueler);
		});
		return true;
	}

}
