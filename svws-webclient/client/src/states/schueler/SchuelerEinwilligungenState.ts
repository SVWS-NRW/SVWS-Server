import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDetailHostStateImpl } from "../GenericDetailHostStateImpl";

import { SchuelerEinwilligungenListState } from "./SchuelerEinwilligungenListState";

/**
 * Der State für die Einwilligungen des ausgewählten Schülers. Sie werden nur geladen, solange die zugehörige Ansicht aktiv
 * ist (siehe {@link activate}).
 */
export class SchuelerEinwilligungenState extends GenericDetailHostStateImpl<SchuelerListeEintrag> {

	/** Die Einwilligungen des Schülers */
	public readonly liste = new SchuelerEinwilligungenListState(() => this.idOrException());

	/**
	 * Erzeugt einen neuen State für die Einwilligungen.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>) {
		super(auswahl);
		this.registerChild(this.liste);
	}

}
