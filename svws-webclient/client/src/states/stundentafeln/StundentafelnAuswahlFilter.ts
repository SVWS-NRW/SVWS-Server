import { Schulgliederung } from "@core/asd/types/schule/Schulgliederung";
import type { JahrgangsDaten } from "@core/core/data/jahrgang/JahrgangsDaten";
import type { Stundentafel } from "@core/core/data/jahrgang/Stundentafel";
import type { FachklasseEintrag } from "@core/core/data/schule/FachklasseEintrag";
import { JahrgaengeUtils } from "@core/core/utils/kataloge/jahrgaenge/JahrgaengeUtils";
import { StundentafelUtils } from "@core/core/utils/kataloge/jahrgaenge/StundentafelUtils";
import { HashSet } from "@core/java/util/HashSet";
import type { JavaSet } from "@core/java/util/JavaSet";
import type { List } from "@core/java/util/List";
import type { SchuleState } from "@ui/states/SchuleState";

import type { AuswahlKatalog } from "../AuswahlKatalog";
import { getSchulgliederungen } from "../AuswahlKatalogUtils";
import { GenericAuswahlFilter } from "../GenericAuswahlFilter";

/** Die Filterwerte der Auswahlliste der Stundentafeln */
export interface StundentafelnAuswahlFilterValues {
	/** Die IDs der gewählten Jahrgänge, für die jahrgangsübergreifenden Stundentafeln die ID des Eintrags JU */
	jahrgaenge: JavaSet<number>;
	/** Die Kürzel der gewählten Schulgliederungen */
	schulgliederungen: JavaSet<string>;
	/** Die IDs der gewählten Fachklassen */
	fachklassen: JavaSet<number>;
	/** Gibt an, ob nur sichtbare Stundentafeln angezeigt werden */
	nurSichtbar: boolean;
}

/** Die Optionen der Filterfelder der Auswahlliste der Stundentafeln */
export interface StundentafelnAuswahlFilterOptions {
	/** Der Eintrag JU und die Jahrgänge der Schule */
	jahrgaenge: JahrgangsDaten[];
	schulgliederungen: List<Schulgliederung>;
	fachklassen: List<FachklasseEintrag>;
	/** Das Schuljahr, für welches die Kürzel der Schulgliederungen bestimmt werden */
	schuljahr: number;
}

/** Die Quellen, aus denen der Filter der Stundentafeln seine Optionen erzeugt */
export interface StundentafelnAuswahlFilterSources {
	/** Der State der Schule mit Schulform und Schuljahr */
	schule: SchuleState;
	/** Der Eintrag für jahrgangsübergreifende Stundentafeln (JU) */
	jahrgangsuebergreifend: JahrgangsDaten;
	/** Der Katalog der Jahrgänge */
	jahrgaenge: AuswahlKatalog<JahrgangsDaten>;
	/** Der Katalog der Fachklassen */
	fachklassen: AuswahlKatalog<FachklasseEintrag>;
}

/**
 * Der Filter für die Auswahlliste der Stundentafeln
 */
export class StundentafelnAuswahlFilter extends GenericAuswahlFilter<Stundentafel, StundentafelnAuswahlFilterValues, StundentafelnAuswahlFilterOptions> {

	/** Die Quellen für die Optionen der Filterfelder */
	private readonly _sources: StundentafelnAuswahlFilterSources;

	/** Das Model für das Auswahlfeld jahrgaenge */
	private readonly _jahrgaengeModel = this.selectionModel("jahrgaenge", () => this.options.jahrgaenge, j => j.id);

	/** Das Model für das Auswahlfeld schulgliederungen */
	private readonly _schulgliederungenModel = this.selectionModel("schulgliederungen", () => this.options.schulgliederungen,
		sg => sg.daten(this.options.schuljahr)?.kuerzel ?? null);

	/** Das Model für das Auswahlfeld fachklassen */
	private readonly _fachklassenModel = this.selectionModel("fachklassen", () => this.options.fachklassen, f => f.id);

	/** Das Model für das Auswahlfeld nurSichtbar */
	private readonly _nurSichtbarModel = this.valueModel("nurSichtbar");

	/**
	 * Erzeugt einen neuen Filter für die Stundentafeln.
	 *
	 * @param entries      die Funktion, welche die Einträge der Auswahlliste liefert
	 * @param idSelected   die Funktion, welche die ID der aktuell gewählten Stundentafel oder null liefert
	 * @param sources      die Quellen für die Optionen der Filterfelder
	 */
	public constructor(entries: () => Iterable<Stundentafel>, idSelected: () => number | null, sources: StundentafelnAuswahlFilterSources) {
		super({ jahrgaenge: new HashSet<number>(), schulgliederungen: new HashSet<string>(), fachklassen: new HashSet<number>(), nurSichtbar: true }, entries, idSelected);
		this._sources = sources;
	}

	/** Das Model für das Auswahlfeld der Oberfläche: jahrgaenge */
	public get jahrgaengeModel(): JahrgangsDaten[] {
		return this._jahrgaengeModel.value;
	}

	public set jahrgaengeModel(value: JahrgangsDaten[]) {
		this._jahrgaengeModel.value = value;
	}

	/** Das Model für das Auswahlfeld der Oberfläche: schulgliederungen */
	public get schulgliederungenModel(): Schulgliederung[] {
		return this._schulgliederungenModel.value;
	}

	public set schulgliederungenModel(value: Schulgliederung[]) {
		this._schulgliederungenModel.value = value;
	}

	/** Das Model für das Auswahlfeld der Oberfläche: fachklassen */
	public get fachklassenModel(): FachklasseEintrag[] {
		return this._fachklassenModel.value;
	}

	public set fachklassenModel(value: FachklasseEintrag[]) {
		this._fachklassenModel.value = value;
	}

	/** Das Model für das Auswahlfeld der Oberfläche: nurSichtbar */
	public get nurSichtbarModel(): boolean {
		return this._nurSichtbarModel.value;
	}

	public set nurSichtbarModel(value: boolean) {
		this._nurSichtbarModel.value = value;
	}

	protected createOptions(): StundentafelnAuswahlFilterOptions {
		const { schulform, schuljahr } = this._sources.schule;
		return {
			jahrgaenge: [this._sources.jahrgangsuebergreifend, ...this._sources.jahrgaenge.list()],
			schulgliederungen: getSchulgliederungen(schulform, schuljahr),
			fachklassen: this._sources.fachklassen.list(),
			schuljahr,
		};
	}

	protected checkPassFilter(entry: Stundentafel, values: StundentafelnAuswahlFilterValues): boolean {
		if (values.nurSichtbar && !entry.istSichtbar) {
			return false;
		}
		if (!values.jahrgaenge.isEmpty() && !values.jahrgaenge.contains(entry.idJahrgang ?? this._sources.jahrgangsuebergreifend.id)) {
			return false;
		}
		if (!values.schulgliederungen.isEmpty()) {
			const kuerzel = (entry.idSchulgliederung === null) ? null : (Schulgliederung.data().getEintragByID(entry.idSchulgliederung)?.kuerzel ?? null);
			if ((kuerzel === null) || !values.schulgliederungen.contains(kuerzel)) {
				return false;
			}
		}
		return values.fachklassen.isEmpty() || ((entry.idFachklasse !== null) && values.fachklassen.contains(entry.idFachklasse));
	}

	protected checkPassSearch(entry: Stundentafel, search: string): boolean {
		return entry.bezeichnung.toLocaleLowerCase().includes(search.toLocaleLowerCase());
	}

	// Zuerst die Stundentafeln der Jahrgänge in der Reihenfolge der Jahrgänge, danach die jahrgangsübergreifenden
	protected compare(a: Stundentafel, b: Stundentafel): number {
		if (a.idJahrgang !== b.idJahrgang) {
			const jahrgangA = (a.idJahrgang === null) ? null : this._sources.jahrgaenge.get(a.idJahrgang);
			const jahrgangB = (b.idJahrgang === null) ? null : this._sources.jahrgaenge.get(b.idJahrgang);
			if ((jahrgangA !== null) && (jahrgangB !== null)) {
				return JahrgaengeUtils.comparator.compare(jahrgangA, jahrgangB);
			}
			if (jahrgangA !== jahrgangB) {
				return (jahrgangA === null) ? 1 : -1;
			}
		}
		return StundentafelUtils.comparator.compare(a, b);
	}

	protected hasFilter(values: StundentafelnAuswahlFilterValues): boolean {
		return !values.jahrgaenge.isEmpty() || !values.schulgliederungen.isEmpty() || !values.fachklassen.isEmpty();
	}

	protected cleanValues(values: StundentafelnAuswahlFilterValues, options: StundentafelnAuswahlFilterOptions): StundentafelnAuswahlFilterValues {
		const jahrgaenge = new HashSet<number>();
		for (const j of options.jahrgaenge) {
			if (values.jahrgaenge.contains(j.id)) {
				jahrgaenge.add(j.id);
			}
		}
		const schulgliederungen = new HashSet<string>();
		for (const sg of options.schulgliederungen) {
			const kuerzel = sg.daten(options.schuljahr)?.kuerzel ?? null;
			if ((kuerzel !== null) && values.schulgliederungen.contains(kuerzel)) {
				schulgliederungen.add(kuerzel);
			}
		}
		const fachklassen = new HashSet<number>();
		for (const f of options.fachklassen) {
			if (values.fachklassen.contains(f.id)) {
				fachklassen.add(f.id);
			}
		}
		return { jahrgaenge, schulgliederungen, fachklassen, nurSichtbar: values.nurSichtbar };
	}

}
