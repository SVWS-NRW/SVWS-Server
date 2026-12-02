import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDetailHostStateImpl } from "../GenericDetailHostStateImpl";
import { configStateImpl } from "~/states/ConfigStateImpl";

import { SchuelerVermerkeListState } from "./SchuelerVermerkeListState";

/**
 * Der State für die Vermerke des ausgewählten Schülers. Sie werden nur geladen, solange die zugehörige Ansicht aktiv
 * ist (siehe {@link activate}).
 */
export class SchuelerVermerkeState extends GenericDetailHostStateImpl<SchuelerListeEintrag> {

	/** Die Vermerke des Schülers */
	public readonly liste = new SchuelerVermerkeListState(() => this.idOrException());

	/**
	 * Erzeugt einen neuen State für die Vermerke.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>) {
		super(auswahl);
		this.registerChild(this.liste);
	}

	/**
	 * Gibt aus der Benutzerkonfiguration zurück, ob nur Vermerke mit sichtbarer Vermerkart angezeigt werden.
	 *
	 * @returns true, wenn nur Vermerke mit sichtbarer Vermerkart angezeigt werden
	 */
	public get filterNurSichtbare(): boolean {
		return configStateImpl.config.getValue("schueler.vermerke.filterNurSichtbare") === 'true';
	}

	/**
	 * Setzt in der Benutzerkonfiguration, ob nur Vermerke mit sichtbarer Vermerkart angezeigt werden.
	 *
	 * @param value   true, wenn nur Vermerke mit sichtbarer Vermerkart angezeigt werden
	 */
	public async setFilterNurSichtbare(value: boolean): Promise<void> {
		await configStateImpl.config.setValue('schueler.vermerke.filterNurSichtbare', value ? "true" : "false");
	}

}
