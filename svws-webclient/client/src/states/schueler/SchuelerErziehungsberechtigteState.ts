import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDetailHostStateImpl } from "../GenericDetailHostStateImpl";

import { SchuelerErziehungsberechtigteListState } from "./SchuelerErziehungsberechtigteListState";

/**
 * Der State für die Erziehungsberechtigten des ausgewählten Schülers. Sie werden nur geladen, solange die zugehörige Ansicht aktiv
 * ist (siehe {@link activate}).
 */
export class SchuelerErziehungsberechtigteState extends GenericDetailHostStateImpl<SchuelerListeEintrag> {

	/** Die Erziehungsberechtigten des Schülers */
	public readonly liste = new SchuelerErziehungsberechtigteListState(() => this.idOrException());

	/**
	 * Erzeugt einen neuen State für die Erziehungsberechtigten.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>) {
		super(auswahl);
		this.registerChild(this.liste);
	}

}
