import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import { JahrgaengeUtils } from "@core/core/utils/kataloge/jahrgaenge/JahrgaengeUtils";

import { GenericAuswahlFilter } from "../GenericAuswahlFilter";

/** Die Filterwerte der Auswahlliste der Jahrgänge */
export interface JahrgaengeAuswahlFilterValues {
	/** Gibt an, ob nur sichtbare Jahrgänge angezeigt werden */
	nurSichtbar: boolean;
}

/**
 * Der Filter für die Auswahlliste der Jahrgänge
 */
export class JahrgaengeAuswahlFilter extends GenericAuswahlFilter<JahrgangsDaten, JahrgaengeAuswahlFilterValues, object> {

	/** Das Model für das Auswahlfeld nurSichtbar */
	private readonly _nurSichtbarModel = this.valueModel("nurSichtbar");

	/**
	 * Erzeugt einen neuen Filter für die Jahrgänge.
	 *
	 * @param entries      die Funktion, welche die Einträge der Jahrgangsliste liefert
	 * @param idSelected   die Funktion, welche die ID des aktuell gewählten Jahrgangs oder null liefert
	 */
	public constructor(entries: () => Iterable<JahrgangsDaten>, idSelected: () => number | null) {
		super({ nurSichtbar: true }, entries, idSelected);
	}

	/** Das Model für das Auswahlfeld der Oberfläche: nurSichtbar */
	public get nurSichtbarModel(): boolean {
		return this._nurSichtbarModel.value;
	}

	public set nurSichtbarModel(value: boolean) {
		this._nurSichtbarModel.value = value;
	}

	protected createOptions(): object {
		return {};
	}

	protected checkPassFilter(entry: JahrgangsDaten, values: JahrgaengeAuswahlFilterValues): boolean {
		return !values.nurSichtbar || entry.istSichtbar;
	}

	protected checkPassSearch(entry: JahrgangsDaten, search: string): boolean {
		const searchLower = search.toLocaleLowerCase();
		return ((entry.kuerzel !== null) && entry.kuerzel.toLocaleLowerCase().includes(searchLower))
			|| ((entry.bezeichnung !== null) && entry.bezeichnung.toLocaleLowerCase().includes(searchLower));
	}

	protected compare(a: JahrgangsDaten, b: JahrgangsDaten): number {
		return JahrgaengeUtils.comparator.compare(a, b);
	}

	protected hasFilter(values: JahrgaengeAuswahlFilterValues): boolean {
		return false;
	}

	protected cleanValues(values: JahrgaengeAuswahlFilterValues): JahrgaengeAuswahlFilterValues {
		return { nurSichtbar: values.nurSichtbar };
	}

}
