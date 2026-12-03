import type { Sprachbelegung } from "@core/asd/data/schueler/Sprachbelegung";
import { DeveloperNotificationException } from "@core/core/exceptions/DeveloperNotificationException";
import { JavaInteger } from "@core/java/lang/JavaInteger";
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
			await api.server.patchSchuelerSprachbelegung(data, api.schema, idSchueler, sprache);
			this.applyPatch(sprache, data);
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
	 * Entfernt die Sprachbelegung des Schülers.
	 *
	 * @param data   die Sprachbelegung
	 *
	 * @returns die entfernte Sprachbelegung
	 *
	 * @throws DeveloperNotificationException   wenn die Sprache nicht belegt ist
	 */
	public async remove(data: Sprachbelegung): Promise<Sprachbelegung> {
		const belegung = this.getBelegung(data.sprache);
		if (belegung === null) {
			throw new DeveloperNotificationException("Die zu löschende Sprachbelegung existiert nicht.");
		}
		const idSchueler = this.getIdSchueler();
		return await useApiStatusState().call(async () => {
			const result = await api.server.deleteSchuelerSprachbelegung(api.schema, idSchueler, belegung.sprache);
			this.applyRemove([belegung.sprache]);
			return result;
		});
	}

}
