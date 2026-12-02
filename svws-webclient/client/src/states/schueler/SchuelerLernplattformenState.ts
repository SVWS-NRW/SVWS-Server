import type { SchuelerListeEintrag } from "@core/core/data/schueler/SchuelerListeEintrag";

import type { GenericAuswahlHost } from "../GenericAuswahlState";
import { GenericDetailHostStateImpl } from "../GenericDetailHostStateImpl";

import { SchuelerLernplattformenListState } from "./SchuelerLernplattformenListState";

/**
 * Der State für die Lernplattformen des ausgewählten Schülers. Sie werden nur geladen, solange die zugehörige Ansicht aktiv
 * ist (siehe {@link activate}).
 */
export class SchuelerLernplattformenState extends GenericDetailHostStateImpl<SchuelerListeEintrag> {

	/** Die Lernplattformen des Schülers */
	public readonly liste = new SchuelerLernplattformenListState(() => this.idOrException());

	/**
	 * Erzeugt einen neuen State für die Lernplattformen.
	 *
	 * @param auswahl   der Auswahl-State, an den sich der State nach der Aktivierung anhängt
	 */
	public constructor(auswahl: GenericAuswahlHost<SchuelerListeEintrag>) {
		super(auswahl);
		this.registerChild(this.liste);
	}

}
