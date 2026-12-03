import type { SchuelerVermerke } from "@core/core/data/schueler/SchuelerVermerke";
import { JavaLong } from "@core/java/lang/JavaLong";
import { JavaString } from "@core/java/lang/JavaString";
import { ArrayList } from "@core/java/util/ArrayList";
import type { Comparator } from "@core/java/util/Comparator";
import type { List } from "@core/java/util/List";
import { useApiStatusState } from "@ui/states/ApiStatusState";

import { GenericDetailListStateImpl } from "../GenericDetailListStateImpl";
import { api } from "~/router/Api";

/**
 * Die Vermerke des ausgewählten Schülers, absteigend nach Datum sortiert.
 */
export class SchuelerVermerkeListState extends GenericDetailListStateImpl<SchuelerVermerke> {

	/** Sortiert die Vermerke absteigend nach dem Datum und bei gleichem Datum absteigend nach der ID */
	private static readonly comparatorDatumDesc: Comparator<SchuelerVermerke> = {
		compare: (a: SchuelerVermerke, b: SchuelerVermerke) => {
			let cmp;
			if ((a.datum !== null) && (b.datum !== null)) {
				cmp = JavaString.compareTo(b.datum, a.datum);
				if (cmp !== 0) {
					return cmp;
				}
			}
			return JavaLong.compare(b.id, a.id);
		},
	};

	/** Die Funktion, welche die ID des Schülers liefert, zu dem die Vermerke geladen sind */
	private readonly getIdSchueler: () => number;

	/**
	 * Erzeugt einen neuen State für die Vermerke.
	 *
	 * @param getIdSchueler   die Funktion, welche die ID des Schülers liefert, zu dem die Vermerke geladen sind
	 */
	public constructor(getIdSchueler: () => number) {
		super(vermerk => vermerk.id);
		this.getIdSchueler = getIdSchueler;
	}

	protected async loadEntries(idSchueler: number): Promise<List<SchuelerVermerke>> {
		const vermerke = await api.server.getVermerkdaten(api.schema, idSchueler);
		vermerke.sort(SchuelerVermerkeListState.comparatorDatumDesc);
		return vermerke;
	}

	/**
	 * Ändert den Vermerk. Die Liste wird dabei nicht neu sortiert.
	 *
	 * @param data        die Änderungen
	 * @param idVermerk   die ID des Vermerks
	 *
	 * @returns true bei Erfolg
	 */
	public async patch(data: Partial<SchuelerVermerke>, idVermerk: number): Promise<boolean> {
		await useApiStatusState().call(async () => {
			await api.server.patchSchuelerVermerke(data, api.schema, idVermerk);
			this.applyPatch(idVermerk, data);
		});
		return true;
	}

	/**
	 * Fügt dem Schüler einen neuen, leeren Vermerk hinzu und sortiert die Liste neu.
	 */
	public async add(): Promise<void> {
		const idSchueler = this.getIdSchueler();
		await useApiStatusState().call(async () => {
			const vermerk = await api.server.addVermerk({ idSchueler }, api.schema);
			const entries = new ArrayList<SchuelerVermerke>(this.entries);
			entries.add(vermerk);
			entries.sort(SchuelerVermerkeListState.comparatorDatumDesc);
			this.setPatchedState({ entries });
		});
	}

	/**
	 * Entfernt den Vermerk des Schülers.
	 *
	 * @param idVermerk   die ID des Vermerks
	 */
	public async remove(idVermerk: number): Promise<void> {
		const idSchueler = this.getIdSchueler();
		await useApiStatusState().call(async () => {
			await api.server.deleteSchuelerVermerk(api.schema, idSchueler, idVermerk);
			this.applyRemove([idVermerk]);
		});
	}

}
