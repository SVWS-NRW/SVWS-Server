import type { Sprachbelegung } from "@core/asd/data/schueler/Sprachbelegung";
import { JavaInteger } from "@core/java/lang/JavaInteger";
import { ArrayList } from "@core/java/util/ArrayList";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die Sprachbelegungen (Sprachenfolge) des ausgewählten Schülers, je Sprache ein Eintrag, beim Laden nach der Reihenfolge
 * sortiert.
 */
export class SchuelerSprachbelegungenListState extends GenericDetailListStateImpl<Sprachbelegung, string> {

	/** Die Funktion, welche die ID des Schülers liefert, zu dem die Sprachbelegungen geladen sind */
	private readonly getIdSchueler: () => number;

	/**
	 * Erzeugt einen neuen State für die Sprachbelegungen.
	 *
	 * @param getIdSchueler   die Funktion, welche die ID des Schülers liefert, zu dem die Sprachbelegungen geladen sind
	 */
	public constructor(getIdSchueler: () => number) {
		super(belegung => belegung.sprache);
		this.getIdSchueler = getIdSchueler;
	}

	protected async loadEntries(idSchueler: number): Promise<List<Sprachbelegung>> {
		const belegungen = await api.server.getSchuelerSprachbelegungen(api.schema, idSchueler);
		belegungen.sort({ compare(n1: Sprachbelegung, n2: Sprachbelegung) {
			return JavaInteger.compare(n1.reihenfolge ?? 0, n2.reihenfolge ?? 0);
		} });
		return belegungen;
	}

	/**
	 * Gibt die Sprachbelegung zu der Sprache zurück.
	 *
	 * @param sprache   das Kürzel der Sprache
	 *
	 * @returns die Sprachbelegung oder null, wenn keine Sprache angegeben ist oder die Sprache nicht belegt ist
	 */
	private getBelegung(sprache: string | undefined): Sprachbelegung | null {
		if ((sprache !== undefined) && (sprache !== "")) {
			for (const b of this.entries) {
				if (b.sprache === sprache) {
					return b;
				}
			}
		}
		return null;
	}

	/**
	 * Ändert die Sprachbelegung zu der Sprache. Ist die Sprache nicht belegt, so geschieht nichts.
	 *
	 * @param data      die Änderungen
	 * @param sprache   das Kürzel der Sprache
	 */
	public async patch(data: Partial<Sprachbelegung>, sprache: string): Promise<void> {
		if (this.getBelegung(sprache) === null) {
			return;
		}
		const idSchueler = this.getIdSchueler();
		await useApiStatusState().call(async () => {
			const aktualisiert = await api.server.patchSchuelerSprachbelegung(data, api.schema, idSchueler, sprache);
			this.applyPatch(sprache, aktualisiert);
		});
	}

	/**
	 * Fügt dem Schüler eine Sprachbelegung hinzu. Ist die Sprache bereits belegt, so geschieht nichts.
	 *
	 * @param data   die Daten der Sprachbelegung
	 *
	 * @returns die neue Sprachbelegung oder null, wenn die Sprache bereits belegt ist
	 */
	public async add(data: Partial<Sprachbelegung>): Promise<Sprachbelegung | null> {
		if (this.getBelegung(data.sprache) !== null) {
			return null;
		}
		const idSchueler = this.getIdSchueler();
		return await useApiStatusState().call(async () => {
			const belegung = await api.server.addSchuelerSprachbelegung(data, api.schema, idSchueler);
			this.applyAdd(belegung);
			return belegung;
		});
	}

	/**
	 * Entfernt die Sprachbelegungen des Schülers mit einem Aufruf. Aus der Liste entfernt werden nur die Sprachbelegungen,
	 * die der Server gelöscht hat. Die Antworten werden über die ID zugeordnet.
	 *
	 * @param belegungen   die zu entfernenden Sprachbelegungen
	 */
	public async remove(belegungen: Sprachbelegung[]): Promise<void> {
		if (belegungen.length === 0) {
			return;
		}
		const ids = new ArrayList<number>();
		for (const belegung of belegungen) {
			ids.add(belegung.id);
		}
		await useApiStatusState().call(async () => {
			const responses = await api.server.deleteSchuelerSprachbelegungen(ids, api.schema);
			const geloeschteIDs = new Set<number>();
			for (const response of responses) {
				if (response.success && (response.id !== null)) {
					geloeschteIDs.add(response.id);
				}
			}
			const geloeschteSprachen: string[] = [];
			for (const belegung of this.entries) {
				if (geloeschteIDs.has(belegung.id)) {
					geloeschteSprachen.push(belegung.sprache);
				}
			}
			this.applyRemove(geloeschteSprachen);
		});
	}

}
